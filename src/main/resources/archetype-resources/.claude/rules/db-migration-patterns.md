#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#parse("/__dbvendor_variables.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
## $hasSqlJpaStore / $hasFlywaySkill gate the SQL-only half of this file. Without them the
## Flyway, DataSourceConfig and walkthrough sections render in full for a generation with no
## SQL/JPA store at all (AWSS3-only, Cassandra-only, ...) - which archetype-post-generate.groovy
## deliberately KEEPS this file for - and they cite /cb-add-migration, a skill the same script
## prunes for exactly those generations. $hasFlywaySkill must stay identical to the gate inside
## .claude/skills/cb-add-migration/SKILL.md, which is what decides whether that skill survives.
#set($hasSqlJpaStore = ($backends.contains("SQL") || $backends.contains("JPA") || $interfaces.contains("SQL") || $interfaces.contains("JPA")))
## Every store with a reset entry below. AWSS3 has an init script but no reset script, so an
## S3-only generation would otherwise render "Reset scripts" as a heading with nothing under it.
#set($hasResettableStore = ($backends.contains("SQL") || $backends.contains("JPA") || $interfaces.contains("SQL") || $interfaces.contains("JPA") || $backends.contains("CASSANDRA") || $interfaces.contains("CASSANDRA") || $backends.contains("MONGODB") || $interfaces.contains("MONGODB") || $backends.contains("AWSDYNAMODB") || $interfaces.contains("AWSDYNAMODB")))
#set($hasFlywaySkill = ($backendsDetails.contains("POSTGRESQL") || $backendsDetails.contains("MYSQL") || $backendsDetails.contains("ORACLE") || $backendsDetails.contains("MSSQL") || $backendsDetails.contains("MARIADB") || $backendsDetails.contains("DB2") || $interfacesDetails.contains("POSTGRESQL") || $interfacesDetails.contains("MYSQL") || $interfacesDetails.contains("ORACLE") || $interfacesDetails.contains("MSSQL") || $interfacesDetails.contains("MARIADB") || $interfacesDetails.contains("DB2")))
---
paths:
#if($backends.contains("SQL") || $backends.contains("JPA") || $interfaces.contains("SQL") || $interfaces.contains("JPA"))
  - "src/integration-test/resources/docker/jdbc/**"
#if($detectedVendors.size() > 1)
  - "src/main/java/**/config/*DataSource*.java"
#end
#end
#if($backends.contains("CASSANDRA") || $interfaces.contains("CASSANDRA"))
  - "src/integration-test/resources/docker/cassandra/**"
#end
#if($backends.contains("MONGODB") || $interfaces.contains("MONGODB"))
  - "src/integration-test/resources/docker/mongodb/**"
#end
#if($backends.contains("AWSDYNAMODB") || $interfaces.contains("AWSDYNAMODB") || $backends.contains("AWSS3") || $interfaces.contains("AWSS3"))
  - "src/integration-test/resources/docker/localstack/**"
#end
#if($hasResettableStore)
  - "src/integration-test/resources/backend/**"
#end
  - "src/black-box-test/java/**/DataSeeder.java"
  - "src/main/resources/application.yml"
---
${symbol_pound} Database Migrations & Seed Data

This file covers #if($hasSqlJpaStore)Flyway migrations (SQL/JPA), #{end}init + reset scripts per data store, DataSeeder / DataVerifier mechanics#if($hasSqlJpaStore), and multi-vendor configuration#end. When you add a new backend or change a schema, there are multiple files to touch — the patterns here are what keeps them consistent.

---

${symbol_pound}${symbol_pound} Which data stores live where

| Data store | Schema init location | Reset script | Used by (test level) |
|---|---|---|---|
#if($backends.contains("SQL") || $backends.contains("JPA") || $interfaces.contains("SQL") || $interfaces.contains("JPA"))
| SQL / JPA | `src/integration-test/resources/docker/jdbc/{vendor}/V*__*.sql` (Flyway) | `src/integration-test/resources/backend/sql/reset-{vendor}.sql` | Integration + BB |
#end
#if($backends.contains("CASSANDRA") || $interfaces.contains("CASSANDRA"))
| Cassandra | `src/integration-test/resources/docker/cassandra/init-cassandra.cql` | `src/integration-test/resources/backend/cassandra/reset-cassandra.cql` | Integration + BB |
#end
#if($backends.contains("MONGODB") || $interfaces.contains("MONGODB"))
| MongoDB | `src/integration-test/resources/docker/mongodb/init-mongo.js` | `src/integration-test/resources/backend/mongodb/reset-mongodb.json` | Integration + BB |
#end
#if($backends.contains("AWSDYNAMODB") || $interfaces.contains("AWSDYNAMODB") || $backends.contains("AWSS3") || $interfaces.contains("AWSS3"))
| AWS (DynamoDB / SQS / SNS / S3) | `src/integration-test/resources/docker/localstack/init-aws.sh` | #if($backends.contains("AWSDYNAMODB") || $interfaces.contains("AWSDYNAMODB"))`src/integration-test/resources/backend/awsdynamodb/reset-awsdynamodb.json`#{else}— (none; S3 objects are cleared by `MessageVerifier.clearS3Objects`)#end | Integration + BB |
#end

#if($hasSqlJpaStore)
---

${symbol_pound}${symbol_pound} Flyway migrations (SQL / JPA)

${symbol_pound}${symbol_pound}${symbol_pound} File naming

```
V{version}__{description}.sql        — versioned migration, runs once
R__{description}.sql                  — repeatable migration, runs whenever checksum changes
```

- `version` is numeric with underscores as separators: `V1__`, `V1_1__`, `V2__`, `V2_1__`
- Migrations run in version order, each exactly once per vendor
- Repeatable migrations run after all versioned ones, in alphabetical order, whenever the file content changes

${symbol_pound}${symbol_pound}${symbol_pound} Per-vendor subdirectories

Flyway reads a **separate** migration history per vendor:

```
src/integration-test/resources/docker/jdbc/
├── postgresql/
│   ├── V1__Create_User.sql
│   ├── V2__Create_Tables.sql
│   └── R__Verify_Ready.sql
├── mysql/
├── mariadb/
├── oracle/
├── mssql/
└── db2/
```

When you add a new migration, **add it to every vendor directory you're shipping** — Flyway doesn't automatically translate SQL across vendors. Pay attention to per-vendor syntax (see "Per-vendor quirks" below).

${symbol_pound}${symbol_pound}${symbol_pound} Running migrations

Flyway runs inside its own Docker service (`flyway-{vendor}`) that depends on the DB container being healthy. On integration test + bbtest startup:

1. DB container starts → health check passes
2. Flyway container runs `migrate` → exits with status 0
3. App container starts (depends on `flyway-*: condition: service_completed_successfully`)

If you see the app starting before migration, the `depends_on` condition is wrong.

#if($hasFlywaySkill)
${symbol_pound}${symbol_pound}${symbol_pound} Use `/cb-add-migration`

The skill generates the `V{n+1}__{description}.sql` file in every active vendor directory with a shared stub. Edit each to apply the vendor-specific syntax.
#end

---

${symbol_pound}${symbol_pound} Per-vendor quirks

#if($backendsDetails.contains("POSTGRESQL") || $interfacesDetails.contains("POSTGRESQL"))
${symbol_pound}${symbol_pound}${symbol_pound} PostgreSQL

- Use `RETURNING id` on inserts to get the generated key
- `SERIAL` / `BIGSERIAL` for auto-increment
- Schema default: `public` (no explicit schema in most queries)
- Flyway connects as user `camelbee_user` (see `compose-backends.yml`)
#end

#if($backendsDetails.contains("MYSQL") || $interfacesDetails.contains("MYSQL"))
${symbol_pound}${symbol_pound}${symbol_pound} MySQL

- Use `LAST_INSERT_ID()` for generated keys (not `RETURNING`)
- `AUTO_INCREMENT` for auto-increment
- Default port inside Docker: 3306; published to host as 3307 (to avoid clashing with local MySQL) — see `compose-backends.yml`
- App inside Docker uses `mysql:3306` (internal); app running on host uses `localhost:3307` (published)
#end

#if($backendsDetails.contains("MARIADB") || $interfacesDetails.contains("MARIADB"))
${symbol_pound}${symbol_pound}${symbol_pound} MariaDB

- Syntactically near-identical to MySQL but with `RETURNING` supported on recent versions
- Hikari pool is tuned: `maximum-pool-size=25`, `data-source-properties.prepStmtCacheSize=250`
- Connection URL may need `?useUnicode=true&characterEncoding=UTF-8` for proper UTF-8 handling
#end

#if($backendsDetails.contains("ORACLE") || $interfacesDetails.contains("ORACLE"))
${symbol_pound}${symbol_pound}${symbol_pound} Oracle

- Uses sequences, not auto-increment: `CREATE SEQUENCE purchase_seq START WITH 1`
- INSERTs get ID via `purchase_seq.NEXTVAL`
- JDBC URL format: `jdbc:oracle:thin:@//host:port/FREEPDB1` (note the `//` after `@`)
- Long startup time — health check waits 3+ minutes
#end

#if($backendsDetails.contains("MSSQL") || $interfacesDetails.contains("MSSQL"))
${symbol_pound}${symbol_pound}${symbol_pound} MSSQL

- Use `OUTPUT INSERTED.id` on inserts
- `IDENTITY(1,1)` for auto-increment columns
- Requires `encrypt=false` in connection string for dev (`;encrypt=false;ansiWarnings=true`)
- `SA_PASSWORD` must meet complexity rules (uppercase, lowercase, digit, special char)
#end

#if($backendsDetails.contains("DB2") || $interfacesDetails.contains("DB2"))
${symbol_pound}${symbol_pound}${symbol_pound} DB2

- Uses `IDENTITY` columns or sequences
- Flyway needs `-schemas=CAMELBEE_USER -defaultSchema=CAMELBEE_USER` args
- Custom Dockerfile (`DockerfileDb2`) + custom Flyway image (`DockerfileFlyway`) because DB2's image quirks
- Slow startup (2 to 4 minutes) — `withStartupTimeout(Duration.ofMinutes(6))` in the TestContainer wait
- DB2 restarts once at the end of its setup, so Flyway waits for the healthcheck (`condition: service_healthy`)
- Quarkus 4 needs DB2 12.1 or newer for JPA
#end
#end

#if($hasResettableStore)
---

${symbol_pound}${symbol_pound} Reset scripts — what `DataSeeder` / `@BeforeEach` do

Black-box and integration tests need a known state before each test. Each data store has a reset mechanism:

#if($backends.contains("SQL") || $backends.contains("JPA") || $interfaces.contains("SQL") || $interfaces.contains("JPA"))
${symbol_pound}${symbol_pound}${symbol_pound} SQL / JPA

- `DataSeeder.executeSqlScript(jdbcUrl, user, password, "reset-{vendor}.sql")` in bbtests
- `resetPersistenceLayers()` helper in `IntegrationTest.java` for integration tests (executes the same script via `FluentProducerTemplate`)
- The script typically `TRUNCATE`s tables then `INSERT`s seed data
#end

#if($backends.contains("CASSANDRA") || $interfaces.contains("CASSANDRA"))
${symbol_pound}${symbol_pound}${symbol_pound} Cassandra

- `resetCassandraData()` in `IntegrationTest.java` / `DataSeeder.java`
- Executes `reset-cassandra.cql` line by line via the Cassandra driver
- TRUNCATEs all keyspace tables and re-INSERTs seed data
- Note: `TRUNCATE` in Cassandra is expensive — it's OK for tests but never use it in production code
#end

#if($backends.contains("MONGODB") || $interfaces.contains("MONGODB"))
${symbol_pound}${symbol_pound}${symbol_pound} MongoDB

- `resetMongodbData()` in `IntegrationTest.java` / `DataSeeder.java`
- Reads `reset-mongodb.json` (BSON extended JSON) and `deleteMany({}) + insertMany(...)`
- Capped `order_events` collection auto-evicts — for that one, `deleteMany` is often unnecessary (but keep it for determinism)
#end

#if($backends.contains("AWSDYNAMODB") || $interfaces.contains("AWSDYNAMODB"))
${symbol_pound}${symbol_pound}${symbol_pound} DynamoDB

- `resetDynamoDbData()` scans the table and `DeleteItem`s each entry (DynamoDB has no truncate)
- Then loads `reset-awsdynamodb.json` and `PutItem`s seed data
- Use sparingly in bbtests — scan + per-item delete is O(n) and slow
#end
#end

#if($hasSqlJpaStore)
---

${symbol_pound}${symbol_pound} `DataSourceConfig` — multi-vendor routing

**`DataSourceConfig.java` is only generated for multi-vendor projects.** With a single DB vendor the framework's own auto-configuration handles the datasource and this file does not exist — that is expected, not a missing file. If your service talks to multiple SQL/JPA backends (e.g. same service with both Postgres and Oracle), `DataSourceConfig.java` creates **multiple datasources**, one per unique vendor detected at generation time. The runtime picks between them via `DB_VENDOR` env var (e.g. `DB_VENDOR=postgresql`).

SpringBoot auto-configuration is **disabled** when multiple datasources exist — `DataSourceConfig` defines beans manually, including the `EntityManagerFactory` and `TransactionManager` per vendor.

**Do not** add `@EnableAutoConfiguration` hints that re-enable Spring's datasource auto-config — you'll end up with phantom datasources that never get wired to anything.

---

${symbol_pound}${symbol_pound} Adding a new SQL migration (walkthrough)

1. Pick the next version number — look at `src/integration-test/resources/docker/jdbc/postgresql/` and find the highest `V{n}__*.sql`
2. Create `V{n+1}__{Description_With_Underscores}.sql` in **every** vendor directory you ship
3. Write vendor-appropriate SQL in each (see "Per-vendor quirks")
4. Update the Java entity / JSON/XML/PROTO model if the schema change affects it — run `./mvnw generate-sources` if you edit a spec
5. Update `reset-{vendor}.sql` if new data columns need seeding for tests
6. Update `DataVerifier.java` / `DataSeeder.java` if new columns affect the count/get helpers
7. Run integration tests to verify migration applies cleanly: `./mvnw jacoco:prepare-agent failsafe:integration-test failsafe:verify`
8. Run bbtests: `./mvnw verify -Pblack-box-test`

#if($hasFlywaySkill)
The `/cb-add-migration` skill automates steps 1–2 and leaves you with stubs to edit.
#end
#end

---

${symbol_pound}${symbol_pound} Anti-patterns

| Wrong | Right |
|---|---|
#if($hasSqlJpaStore)
| Editing an existing `V{n}__*.sql` to "fix" a bad migration | Create `V{n+1}__Fix_Previous.sql` — Flyway tracks checksums and refuses to re-run altered migrations |
| Adding a migration to only one vendor dir | Add to **every** vendor you ship — Flyway per-vendor state is independent |
| Using `IDENTITY` columns across all vendors | Oracle wants sequences; MSSQL wants `IDENTITY(1,1)`; PostgreSQL/MariaDB want `SERIAL`/`AUTO_INCREMENT` |
| `TRUNCATE` in production code | Only in test reset scripts — truncate is non-transactional in most vendors |
| Adding seed data in `V*__*.sql` versioned migrations | Seed data belongs in `reset-{vendor}.sql` (test-only) or `R__*.sql` (repeatable) — otherwise production gets test fixtures |
#end
| Forgetting to update `DataSeeder` / `DataVerifier` when schema changes | New columns need matching assertions/helpers; without them bbtests silently under-verify |
| Using `localhost:<port>` inside `application.yml` for Docker-Compose-run app | Use the Docker service name + internal port — see `test-patterns.md` § credential alignment |