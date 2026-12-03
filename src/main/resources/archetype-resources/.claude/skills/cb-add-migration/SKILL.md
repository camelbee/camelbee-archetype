#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#parse("/__dbvendor_variables.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
---
description: Adds a new Flyway migration (V{n}__{description}.sql) for every active SQL/JPA vendor directory. Pays attention to per-vendor syntax.
argument-hint: <Description_With_Underscores> e.g. Add_Index_On_CustomerId
---

${symbol_pound} Add Flyway Migration: ${symbol_dollar}ARGUMENTS

#if($backendsDetails.contains("POSTGRESQL") || $backendsDetails.contains("MYSQL") || $backendsDetails.contains("ORACLE") || $backendsDetails.contains("MSSQL") || $backendsDetails.contains("MARIADB") || $backendsDetails.contains("DB2") || $interfacesDetails.contains("POSTGRESQL") || $interfacesDetails.contains("MYSQL") || $interfacesDetails.contains("ORACLE") || $interfacesDetails.contains("MSSQL") || $interfacesDetails.contains("MARIADB") || $interfacesDetails.contains("DB2"))
Creates a new versioned migration file in every vendor directory this project ships. You'll then edit each file to apply vendor-specific SQL.
#else
_This microservice doesn't use SQL or JPA backends, so this skill is a no-op._
#end

#if($backendsDetails.contains("POSTGRESQL") || $backendsDetails.contains("MYSQL") || $backendsDetails.contains("ORACLE") || $backendsDetails.contains("MSSQL") || $backendsDetails.contains("MARIADB") || $backendsDetails.contains("DB2") || $interfacesDetails.contains("POSTGRESQL") || $interfacesDetails.contains("MYSQL") || $interfacesDetails.contains("ORACLE") || $interfacesDetails.contains("MSSQL") || $interfacesDetails.contains("MARIADB") || $interfacesDetails.contains("DB2"))

---

${symbol_pound}${symbol_pound} Active vendor directories

Only the vendors this project ships will have migration dirs — check which exist:

```bash
ls src/integration-test/resources/docker/jdbc/
```

Expected:
#if($backendsDetails.contains("POSTGRESQL") || $interfacesDetails.contains("POSTGRESQL"))
- `postgresql/`
#end
#if($backendsDetails.contains("MYSQL") || $interfacesDetails.contains("MYSQL"))
- `mysql/`
#end
#if($backendsDetails.contains("MARIADB") || $interfacesDetails.contains("MARIADB"))
- `mariadb/`
#end
#if($backendsDetails.contains("ORACLE") || $interfacesDetails.contains("ORACLE"))
- `oracle/`
#end
#if($backendsDetails.contains("MSSQL") || $interfacesDetails.contains("MSSQL"))
- `mssql/`
#end
#if($backendsDetails.contains("DB2") || $interfacesDetails.contains("DB2"))
- `db2/`
#end

---

${symbol_pound}${symbol_pound} Steps

${symbol_pound}${symbol_pound}${symbol_pound} 1. Find the next version number

```bash
ls src/integration-test/resources/docker/jdbc/postgresql/ | grep -E '^V' | sort -V | tail -1
```

Pick the next integer (or decimal, e.g. `V2_1__`).

${symbol_pound}${symbol_pound}${symbol_pound} 2. Create the file in every vendor directory

Create `V{n}__{Description_With_Underscores}.sql` in each vendor dir with a stub body.

```bash
VERSION=3  ${symbol_pound} replace with your chosen number
DESC="${symbol_dollar}ARGUMENTS"    ${symbol_pound} e.g. Add_Index_On_CustomerId

for vendor in postgresql mysql mariadb oracle mssql db2; do
  DIR="src/integration-test/resources/docker/jdbc/${symbol_dollar}vendor"
  [ -d "${symbol_dollar}DIR" ] && cat > "${symbol_dollar}DIR/V${symbol_dollar}{VERSION}__${symbol_dollar}{DESC}.sql" <<EOF
-- Migration V${symbol_dollar}{VERSION}: ${symbol_dollar}{DESC} (${symbol_dollar}{vendor})
-- Edit this file with ${symbol_dollar}{vendor}-specific SQL.

EOF
done
```

${symbol_pound}${symbol_pound}${symbol_pound} 3. Write vendor-appropriate SQL in each

See `.claude/rules/db-migration-patterns.md` for per-vendor quirks. Common cases:

#if($backendsDetails.contains("POSTGRESQL") || $interfacesDetails.contains("POSTGRESQL"))
**postgresql/** — standard ANSI SQL works; `SERIAL` for auto-increment; `RETURNING id` on INSERT.
#end
#if($backendsDetails.contains("MYSQL") || $interfacesDetails.contains("MYSQL"))
**mysql/** — `AUTO_INCREMENT` instead of `SERIAL`; `LAST_INSERT_ID()` instead of `RETURNING`.
#end
#if($backendsDetails.contains("MARIADB") || $interfacesDetails.contains("MARIADB"))
**mariadb/** — near-MySQL syntax; recent versions support `RETURNING` too.
#end
#if($backendsDetails.contains("ORACLE") || $interfacesDetails.contains("ORACLE"))
**oracle/** — sequences, not auto-increment: `CREATE SEQUENCE x_seq START WITH 1`; use `x_seq.NEXTVAL` on INSERT.
#end
#if($backendsDetails.contains("MSSQL") || $interfacesDetails.contains("MSSQL"))
**mssql/** — `IDENTITY(1,1)`, `OUTPUT INSERTED.id` to return new IDs, `NVARCHAR` instead of `VARCHAR` for unicode.
#end
#if($backendsDetails.contains("DB2") || $interfacesDetails.contains("DB2"))
**db2/** — `GENERATED ALWAYS AS IDENTITY` or sequences; schema must be `CAMELBEE_USER`.
#end

${symbol_pound}${symbol_pound}${symbol_pound} 4. Update reset scripts (if the migration changes seed data columns)

For each vendor, edit `src/integration-test/resources/backend/sql/reset-{vendor}.sql` to include the new columns in the seed `INSERT`s and the `TRUNCATE`s at the top.

${symbol_pound}${symbol_pound}${symbol_pound} 5. Update JPA entities (if JPA is used)

If you added a column, add the corresponding `@Column` / field to the JPA entity under `src/main/java/**/model/infra/jpa/{vendor}/*.java`.

${symbol_pound}${symbol_pound}${symbol_pound} 6. Update `DataVerifier` / `DataSeeder` helpers (if needed)

If tests need to assert on new columns, add helpers in `src/black-box-test/java/**/utils/DataVerifier.java` (count/get) and `DataSeeder.java` (seed).

${symbol_pound}${symbol_pound}${symbol_pound} 7. Verify migrations apply cleanly

```bash
${symbol_pound} Integration tests run Flyway migrations during container startup
./mvnw jacoco:prepare-agent failsafe:integration-test failsafe:verify

${symbol_pound} Black-box tests too
./mvnw verify -Pblack-box-test
```

If integration tests hang on "starting flyway-{vendor}", check Docker logs: `docker logs flyway-{vendor}`. Flyway prints per-migration status on stdout.

---

${symbol_pound}${symbol_pound} Flyway rules you can't break

| Rule | Consequence |
|---|---|
| **Never edit an existing versioned migration** | Flyway tracks checksums — altered migrations abort startup with `FlywayValidateException`. Create `V{n+1}__Fix_X.sql` instead. |
| **Version numbers must be unique per vendor** | Two `V1__*` files fail to apply |
| **Use `_` as separator, not space** | `V1__Add Index.sql` → invalid |
| **Test-only seed data goes in `reset-*.sql`, not `V*__*.sql`** | Otherwise prod databases get fixtures |
| **`R__*.sql` for repeatables** — re-runs on checksum change | Useful for views, triggers, reference-data tables |

---

${symbol_pound}${symbol_pound} See also

- `.claude/rules/db-migration-patterns.md` — full per-vendor reference, reset mechanics, `DataSourceConfig`
- `.claude/rules/test-patterns.md` § "Backend credential & connection alignment" — credentials must match across four touchpoints including the Flyway container
#end