# CamelBee Archetype — Development Guide

> **This file is the guide for working ON the archetype itself**, not the generated microservice.
> The generated microservice has its own CLAUDE.md at `src/main/resources/archetype-resources/CLAUDE.md`.

---

## What This Project Is

`camelbee-archetype` is a **Maven Archetype** that generates production-ready Apache Camel microservices in either **SpringBoot** or **Quarkus**. A single `mvn archetype:generate` command produces a fully working microservice with consumers, central orchestration, producers, models, mappers, tests at 3 levels, Docker Compose, and observability — configured to the user's selected mix of interfaces and backends.

- **Current version:** `5.0.0` (see `pom.xml`)
- **Archetype GAV:** `io.camelbee:camelbee-archetype:5.0.0`
- **Java:** 21
- **Generation templating:** Velocity (`.vm`) + Groovy post-generate cleanup
- **MCP server:** self-hosted [camelbee-generator](https://github.com/camelbee/camelbee-generator) at `http://localhost:8090/mcp` — generates reference projects on demand

---

## Repo Structure

```
camelbee-archetype/
├── pom.xml                                         # Archetype pom (version 5.0.0)
├── CLAUDE.md                                       # This file
├── README.md
├── CHANGELOG.md
├── validate-bbtest.sh                              # Quick install + generate + compile validation
├── archetypeTest/                                  # Combinatorial scenario testing
│   ├── generate_scenarios.sh
│   ├── run_and_test.sh
│   ├── run_and_test_full.sh
│   ├── run_parallel_scenarios.sh
│   └── scenario2..9/
├── archetypeClaudeCodeTests/                       # Manual / Claude Code test outputs
│   ├── camelbee-test-minimal/
│   ├── camelbee-test-springboot/
│   ├── camelbee-test-quarkus/
│   └── camelbee-test-awssqs/
└── src/main/resources/
    ├── META-INF/
    │   ├── archetype-post-generate.groovy          # Post-generation cleanup logic
    │   └── maven/archetype-metadata.xml            # Archetype property declarations
    ├── __backend_details_operations.vm             # Macros for backend details/operations
    ├── __backend_details_operations_helper.vm      # Pre-declares `$backend{Tech}Operations` vars
    ├── __interface_details_operations.vm           # Macros for interface details/operations
    ├── __interface_details_operations_helper.vm    # Pre-declares `$interface{Tech}Operations` vars
    ├── __dbvendor_variables.vm                     # Multi-vendor DB resolver
    ├── __docker_compose_helper.vm                  # Docker compose service flags
    ├── __pipeline_flags.vm                         # CI/CD provider flags from $pipelines
    ├── __deployment_flags.vm                       # Deployment-target flags from $deployment
    └── archetype-resources/                        # Templates copied into generated project
        ├── pom.xml                                 # SpringBoot pom template
        ├── pom-quarkus.xml                         # Quarkus pom template
        ├── CLAUDE.md                               # Generated project's CLAUDE.md
        ├── docker-compose.yml                      # Runtime compose
        ├── .mcp.json                               # Registers CamelBee MCP server
        ├── .claude/rules/                          # Path-scoped rules for AI tools
        └── src/
            ├── main/java/                          # Route / model / mapper templates
            ├── main/resources/                     # application.yml, application-quarkus.yml, specs
            ├── test/                               # Unit tests
            ├── integration-test/                   # Integration tests (TestContainers)
            └── black-box-test/                     # End-to-end tests (Docker Compose)
```

---

## How the Archetype Works

Generation flow when a user runs `mvn archetype:generate`:

1. **Maven Archetype plugin** reads `archetype-metadata.xml` to prompt for / validate properties.
2. **Velocity templating** processes every file under `archetype-resources/` — `#if`, `#set`, `#parse` directives expand based on `$framework`, `$interfaces`, `$backends`, etc.
3. **`archetype-post-generate.groovy`** runs AFTER templating — deletes directories/files not relevant to the selected configuration (the "cleanup" pass).
4. **Output**: a project tailored to the exact combination of interfaces, backends, operations, formats, and framework the user requested.

Every template file starts with these Velocity boilerplate lines so the generated output doesn't contain them:
```velocity
#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
```

---

## Key Template Files

| File | Purpose |
|---|---|
| `archetype-metadata.xml` | Declares all `requiredProperties` (framework, interfaces, backends, cacheVendor, etc.) and `fileSets` |
| `archetype-post-generate.groovy` | Cleanup: deletes unused backend/interface routes, models, mappers, Docker services based on selected config |
| `__backend_details_operations_helper.vm` | Pre-declares `$backend{Tech}Operations` and `$backend{Tech}Details` variables for every backend |
| `__interface_details_operations_helper.vm` | Same for interfaces |
| `__docker_compose_helper.vm` | Sets `$hasAnyTestContainerDockerService` flag used by compose templates |
| `__dbvendor_variables.vm` | Computes the default DB vendor when SQL/JPA is selected with multi-vendor details |
| `__pipeline_flags.vm` | Derives `$showGithubPipeline` / `$showGitlabPipeline` / `$showJenkinsPipeline` / `$showAzurePipeline` from the `pipelines` property |
| `__deployment_flags.vm` | Derives `$showKubernetes` / `$showAnyDeployment` from the `deployment` property |

---

## Supported Components (v4.0.1)

### Interfaces (Consumers)
REST, SOAP, FILE, FTP, SFTP, JMS, KAFKA, SQL, JPA, AMQP, MCP, GRAPHQL, WEBSOCKET, GRPC, MQTT, RABBITMQ, AWSSQS, CASSANDRA, MONGODB, AWSDYNAMODB, AWSS3

### Backends (Producers)
REST, SOAP, AMQP, SQL, JPA, JMS, FILE, FTP, SFTP, KAFKA, GRPC, MOCK, MQTT, RABBITMQ, AWSSQS, AWSSNS, CASSANDRA, MONGODB, AWSDYNAMODB, AWSS3, **CACHE**, **LANGCHAIN4JAGENT**, **LANGCHAIN4JEMBEDDING**

### FTP / SFTP (v4.0.1, follow the FILE pattern)
- **Interface (consumer):** polling consumer against a real container (`ftp-server` = `delfer/alpine-ftp-server` (multi-arch vsftpd; the earlier `stilliard/pure-ftpd` is amd64-only and crashes per-session under Rosetta on Apple Silicon), `sftp-server` = `atmoz/sftp`), same filename-prefix dispatch as FILE. Formats: `AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA`. Operations: full FILE-like range (`LSO`/`GEO` excluded — no query semantics).
- **Backend (producer):** same shape as the FILE backend. Operations: `CRO-REO-UPO-DEO` only (no `CRB` — no native batch write, matches the FILE backend's limitation).
- **Connection config:** `${serviceName.toLowerCase()}.ftp.{host,port,username,password,poll.period}` / `...sftp.{...}` in `application.yml` / `application-quarkus.yml`.
- **SFTP is SSH-based, not FTP-over-SSH-tunnel:** no `passiveMode` (FTP-only concept), needs `strictHostKeyChecking=no`; bbtest client code uses JSch (`com.jcraft.jsch`, pulled in transitively by `camel-ftp`), not Commons Net `FTPClient`.
- Both interface+backend routes, config, docker, groovy cleanup, AI docs, integration tests, and black-box tests are done for FTP and SFTP. **Runtime-validated 2026-07-13** (SpringBoot, REST+FTP+SFTP interfaces / FTP+SFTP+MOCK backends): 106/106 integration + 101/101 black-box tests green against the real containers. Key runtime-only lessons baked into the templates: wait on FTP port 21 only (port 20 never listens); test-side FTP/SFTP verify consumers poll — mock resets quiesce first, error scenarios don't pin 0-counts on polling-fed verify mocks, and `clearFtpFiles`/`clearSftpFiles` clear-until-stable; bbtests override `FTP_POLL_PERIOD`/`SFTP_POLL_PERIOD` to 1s.
- **FTP⊂SFTP substring risk:** any `.contains("FTP")` check written for FTP-only logic must use exact-token matching, not plain substring `.contains()` — see the fix in `archetype-post-generate.groovy`'s `techList` loop (`interfacesList.contains(tech)` / `backendsList.contains(tech)`) as the reference pattern. This was the archetype's first colliding token pair.

### In development — NOT yet supported
SSE, NETTY, EMAIL, SCHEDULER have route templates on `dev` but are **not finished**: do not list them in generation commands, and they have no coverage yet in the generated project's AI docs (`.claude/rules/`, `__agent_instructions_body.vm`). Before releasing any of them, complete the "Adding a New Backend" checklist below — including the AI-docs step.

### Operations (codes used in `interfacesOperations` / `backendsOperations`)
| Code | Full name |
|---|---|
| `LSO` | ListOrders |
| `CRO` | CreateOrder |
| `CRB` | CreateOrdersBatch |
| `GEO` | GetOrder |
| `REO` | ReplaceOrder |
| `UPO` | UpdateOrder |
| `DEO` | DeleteOrder |

### Formats (used in `interfacesDetails` / `backendsDetails`)
`JSON`, `XML`, `PROTO`, `AVRO`, `SOAP`, `CSVJ`, `CSVX`, `CSVP`, `CSVA`, plus DB vendors (`POSTGRESQL`, `MYSQL`, `MARIADB`, `ORACLE`, `MSSQL`, `DB2`) and security flavors (`OAUTH_K` for Keycloak, etc.)

### CI/CD pipelines (v4.0.1)
- **Selection:** the `pipelines` property — `none` (default) | `all` | a comma-separated subset of `github`, `gitlab`, `jenkins`, `azure`. Same shape as `aiTools`: `__pipeline_flags.vm` derives the booleans, and `archetype-post-generate.groovy` deletes the files for unselected providers.
- **Generated files:** `.github/workflows/build.yml`, `.gitlab-ci.yml`, `Jenkinsfile`, `azure-pipelines.yml`.
- **Default is `none` deliberately** — a workflow that auto-runs on the developer's first push, before secrets or a sized runner exist, is a bad first impression; and it keeps generated output byte-identical for every existing test scenario.
- **Stages are thin wrappers, never new build logic.** All five map onto what the `io.camelbee:parent` pom already provides: `package -DskipTests`, `test`, `verify -Pquality -DskipTests` (the `quality` profile: Checkstyle, PMD+CPD, SpotBugs, sonar-maven-plugin), `jacoco:prepare-agent failsafe:integration-test failsafe:verify`, and `package -DskipTests` + `verify -Pblack-box-test`. If a stage needs something new, add it to the pom and have every provider call the same command.
- **Velocity escaping is the whole cost of these templates.** Every provider's variable syntax collides with Velocity filtering — `${{ secrets.X }}` (GitHub), `$CI_COMMIT_SHA` (GitLab), `${env.X}` (Jenkins Groovy), `$(Pipeline.Workspace)` (Azure) — so all of it is written as `${symbol_dollar}`. YAML comments must be a single `#` plus a space: a `##` line is eaten as a Velocity comment, and `#if`/`#set`/`#end`/`#stop` with no space after the hash parses as a directive.
- **Azure-specific:** `$(...)` is Azure's *variable macro* syntax, so shell command substitution must be avoided in `script:` blocks (the container-log dump pipes into a `while read` loop instead of using `$(docker ps -aq)`).
- **Jenkins-specific:** stages run sequentially in one workspace (target/ is reused), and only the JUnit plugin is assumed — no `cleanWs`, no `timestamps()`, no coverage plugin steps.
- **Quarkus native black-box:** the generated project already supported `./mvnw verify -Pblack-box-test -Dbbtest.native=true` (`TestContainerConfiguration` switches to `compose-blackbox-native.yml`); the pipelines now expose it as an opt-in three-way choice — `skip` (default) / `build-only` / `build-and-black-box` — via a `workflow_dispatch` input (GitHub), two manual jobs (GitLab), a `NATIVE_MODE` choice param (Jenkins), and a `nativeMode` runtime parameter (Azure). The native compile and the native black-box run must stay in one job: `Dockerfile.native` copies `target/*-runner`.
- **GitLab-specific:** the integration-test and black-box-test jobs ship as `when: manual`. TestContainers starts a compose file that bind-mounts init scripts from the repo, which shared `docker:dind` runners cannot serve; the file's header comment explains the two runner setups that do work.
- **Validation:** `./validate-bbtest.sh` now generates with `-Dpipelines=all` and asserts each file parses (YAML) and contains no leaked `symbol_dollar` / `#if(` / unresolved `${artifactId}` markup. That check is the guard against silent Velocity mangling — run it after touching any pipeline template.

### Kubernetes manifests (v4.0.1)
- **Selection:** the `deployment` property — `none` (default) | `kubernetes` | `all`. Generates `k8s/{deployment,service,configmap,secret}.yaml`. Same shape as `pipelines`/`aiTools`: `__deployment_flags.vm` derives the flags, groovy deletes `k8s/` when unselected.
- **Why it exists:** both generated READMEs already documented `kubectl apply -f k8s/` while no such directory was ever generated — a broken promise shipping since before 4.0.1. The README's Kubernetes section is now gated on `$showKubernetes`, so the default generation no longer makes the claim.
- **Scope is deliberately narrow.** Deployment + Service + ConfigMap + Secret, plain YAML. NO Ingress, HPA, NetworkPolicy, ServiceMonitor, PDB, Helm chart or Kustomize overlay — those are dominated by per-cluster convention and would just be deleted.
- **The value is the generation-time knowledge**, not the YAML: framework-correct probes (SpringBoot `/health` — base-path is `/`, NOT `/actuator/health`; Quarkus `/health/started|live|ready`), interface-conditional ports (8080 always, 8199 gRPC, 8299 WebSocket *SpringBoot-only, matching compose-blackbox's gate*, 8399 MCP), the full conditional env-var set (34 ConfigMap keys on the kitchen sink), and resources matching the black-box memory tuning.
- **ConfigMap mirrors `compose-blackbox.yml` on variable NAMES ONLY, never values.** Compose points at test doubles (WireMock, LocalStack) with dev credentials; the ConfigMap carries placeholders for real Services. Copying compose's values would produce a manifest that looks deployable, points at test doubles, and commits credentials. Every credential lives in `secret.yaml` as an empty `stringData` key — a checklist for a secret manager.
- **`kubectl --dry-run=client` is NOT an offline validator** — it contacts a cluster to fetch the OpenAPI schema and fails with "connection refused" without one. `validate-bbtest.sh` Step 3b therefore runs an offline structural validator (Python) checking: label/selector agreement between Deployment and Service, `targetPort`/probe port names resolving to declared container ports, `envFrom` referencing the generated ConfigMap/Secret, all ConfigMap/Secret values being strings (an unquoted port is an int and Kubernetes rejects it), no populated credential in the ConfigMap, and no non-empty Secret value. All six classes are negative-tested. A server-side dry run is added on top when a cluster happens to be reachable.

### CACHE backend (v3.1.0)
- **Vendor selection:** via `backendsDetails` (same pattern as SQL/JPA DB vendor) — set the CACHE position to `REDIS`, `VALKEY`, `CAFFEINE`, or `INFINISPAN`. One vendor per project.
- **Value format:** JSON only (implicit — no separate format selector for CACHE).
- **Operations:** write-through only — `CRO-CRB-REO-UPO-DEO` (no LSO, no GEO; cache-aside patterns need conditional routing, not fan-out).
- **Docker service:** `redis:7-alpine` / `valkey/valkey:7-alpine` / `quay.io/infinispan/server` (Caffeine is in-JVM, no container).
- **Camel components:** `camel-spring-redis` / `camel-caffeine` / `camel-infinispan`.

### LANGCHAIN4JAGENT backend (v4.0.1, providers expanded 2026-07-15)
- **Provider selection:** via `backendsDetails` — `OPENAI`, `ANTHROPIC`, `MISTRALAI`, or `OLLAMA`, plus an optional additive `MCP` token (e.g. `OPENAI-MCP`) that wires MCP tool-calling against a remote MCP server (`transportType=streamableHttp`). ANTHROPIC and MISTRALAI were added because they're plain REST + API-key providers (same WireMock-mockable shape as OPENAI) — Azure OpenAI/Bedrock/Vertex-style SDK-auth providers were deliberately not added for this reason.
- **Operations:** `CRO` only — an agent invocation is a stateless request→response; the CRO path is the scaffold users repurpose for real chat/enrichment flows.
- **RAG:** automatic when LANGCHAIN4JEMBEDDING is also selected — `LangChain4jAgentConfig` wires a `RetrievalAugmentor` from the embedding backend's beans (the archetype's one deliberate cross-backend conditional).
- **Config:** `${serviceName.toLowerCase()}.langchain4jagent.*` in application ymls. Each cloud provider's `base-url` default points at its own WireMock stub path (`localhost:8091/openai/v1`, `/anthropic/v1`, `/mistralai/v1`) per the local-dev-defaults convention; production sets `LANGCHAIN4JAGENT_{PROVIDER}_BASE_URL`/`_API_KEY`.
- **Test doubles:** OPENAI/ANTHROPIC/MISTRALAI → static WireMock mapping files under `docker/wiremock/mappings/langchain4jagent/` (Velocity-templated, loaded by the container, shared by itest + bbtest + manual `docker compose up` debugging; two stateless content-matched stubs when MCP is active, proving the tool loop ran — Anthropic's tool result travels as a `tool_result` content block in a user-role message, not a `role=tool` message like the other two, since Anthropic has no tool role; groovy deletes the toolcall stub when no MCP and the whole dir for OLLAMA/no-agent); OLLAMA → real `ollama/ollama` container pulling `llama3.2:1b`; MCP → standalone Node.js MCP mock (`src/integration-test/resources/docker/mcp/`, zero npm deps) — deliberately NOT the app's own MCP interface (hosting vs. calling are opposite directions). (Migrated from programmatic `wireMock.register(...)` calls 2026-07-16.)
- **API contracts verified against the actual 1.15.1 jars** (`javap` on `AnthropicChatModel$Builder`/`MistralAiChatModel$Builder` and their internal client classes), not prose docs — default base URLs (`https://api.anthropic.com/v1/`, `https://api.mistral.ai/v1`), endpoint paths (`messages`, `chat/completions`), auth headers (`x-api-key`+`anthropic-version` vs `Authorization: Bearer`), and response shapes were all confirmed this way per the LangChain4j "verify against the jar, not docs" lesson from the original OPENAI/OLLAMA implementation.

### LANGCHAIN4JEMBEDDING backend (v4.0.1)
- **Vendor selection:** via `backendsDetails` — `QDRANT`, `WEAVIATE`, `PGVECTOR`, or `INMEMORY` (in-JVM, no container, mirrors CAFFEINE). PINECONE was removed 2026-07-16: its LangChain4j client is cloud-only (API-key, no endpoint override), so generated tests could never verify it — bbtest helpers degraded to no-op stubs and itests would have hit the real cloud with an empty key. Cloud-only stores are handled as a documented swap recipe instead (generate with INMEMORY, replace the `EmbeddingStore` bean — see the generated `camel-dsl-patterns.md`); same principle that kept Azure OpenAI/Bedrock/Vertex out of LANGCHAIN4JAGENT.
- **Embedding model:** always the bundled `AllMiniLmL6V2` ONNX model (384 dims, no API key), regardless of vendor.
- **Operations:** full 7-op set built from the component's only three actions (`ADD`/`SEARCH`/`REMOVE`); domain identity via an `orderId` metadata field (store-internal ids are not caller-controlled). GEO throws `DataNotFoundException` when absent; GEO/LSO return id-only `Order` projections (last-wins caveat if this is the final fan-out backend).
- **Docker services:** `qdrant/qdrant` (+ one-shot `qdrant-init` creating the 384-dim collection), `semitechnologies/weaviate` (host port 8087 + one-shot `weaviate-init` pre-creating the `Purchase` class with `text`/`orderId`/`salesChannel` AND the `_metadata` object property (nested orderId/salesChannel) — the langchain4j store nests metadata under `_metadata` and its SEARCH always requests it, so a search before the first write fails on an undeclared `_metadata`; image pinned to 1.38.3), `pgvector/pgvector:pg16` (host port 5433 + `init-pgvector.sql` provisioning extension AND table — the app uses `createTable(false)` so the store bean opens no DB connection at startup, keeping unit tests container-free).
- **Tests:** itests verify via the injected `EmbeddingStore`/`EmbeddingModel` beans (works for ALL vendors incl. INMEMORY); bbtests verify via vendor REST/JDBC in `DataVerifier` and seed ids 1–3 in `DataSeeder.resetEmbeddingStoreData()` (GEO/LSO scenarios need the store populated).

---

## Development Workflow

### 1. Modify templates
Edit files under `src/main/resources/archetype-resources/` or the VM helpers in `src/main/resources/`.

### 2. Validate the change (quick)
```bash
./validate-bbtest.sh
```
This script: installs the archetype locally (`mvn install`), generates a full-featured project into `archetypeClaudeCodeTests/camelbee-bbtest-validate-<timestamp>/`, and compiles it. Catches most signature / Velocity mismatch errors.

### 3. Run the full combinatorial test (slow)
```bash
cd archetypeTest
./generate_scenarios.sh       # Produces ./generated_scripts/*.sh
./run_and_test.sh             # Runs each, captures pass/fail
# or for everything end-to-end:
./run_and_test_full.sh
# or in parallel:
./run_parallel_scenarios.sh
```
Results land in `archetypeTest/generated_microservices/test_results/{success,failure,detailed_errors}.log`.

### 4. Manual end-to-end test
Use the full `mvn archetype:generate` commands below to create a project in `archetypeClaudeCodeTests/`, then:
```bash
cd archetypeClaudeCodeTests/<project>
./mvnw test                                                            # unit
./mvnw jacoco:prepare-agent failsafe:integration-test failsafe:verify  # integration
./mvnw verify -Pblack-box-test                                         # black-box
docker compose up --build                                              # run the service
```

> **MANDATORY when running integration or black-box tests:** ALWAYS tail Docker container logs while the test is running — do NOT passively wait for Maven to finish.
> - Within ~30s of starting the test: `docker ps --format "table {{.Names}}\t{{.Status}}"` to see what came up and whether anything is `health: starting` / `unhealthy`.
> - For every container the test brought up (Infinispan, Postgres, WireMock, Mongo, Localstack, the app for bbtests, etc.): `docker logs <container> 2>&1 | tail -50` and grep for `error|fail|exception|caused by`.
> - Container config errors (bad XML, missing user, port collision) surface in the logs in seconds; Maven will otherwise block 5–10 minutes on a health probe with no visible feedback. If a container is stuck `health: starting`, that's the bug — read its logs, don't keep waiting.
```

### 5. Commit
Keep archetype version in `pom.xml` and all scripts in sync. Currently **5.0.0**.

---

## Adding a New Backend — Mandatory Test-Coverage Checklist

When adding a new backend (or interface) template, **the integration-test and black-box-test templates must be updated to match the level of coverage the existing sibling backends already have**. Skipping these is a common regression: the templates compile, the tests "pass," but the new backend is silently unverified (expectations never set or never asserted). CACHE shipped in 3.1.0 with exactly this gap — see `archetypeTest/scenario{1,2}/generated_microservices/test_results/*.log` for what that looked like.

For every new backend added to `backends` in `archetype-metadata.xml`, replicate the pattern from a comparable existing backend (REST/SQL for synchronous, Kafka/AMQP for messaging, AwsS3 for blob, CACHE for key-value) in **every** file below. Pick the existing sibling that behaves most like the new backend and grep for its name to find every touchpoint.

### Integration tests (`src/integration-test/java/itest/`)

Each of the four operation files (`CreateOrderIntegrationTest.java`, `ReplaceOrderIntegrationTest.java`, `UpdateOrderIntegrationTest.java`, `DeleteOrderIntegrationTest.java`) needs:

1. **`@EndpointInject` mock declarations** for `capture{Op}{Backend}` and, where the backend receives bodies, `verify{Op}{Backend}`.
2. **Mock lists** — add the new capture mock to the `captureMockEndpoints` and `verifyMockEndpoints` list builders so `resetAllMockedEndpoints()` picks it up.
3. **AdviceWith hook** — append `mock:capture{Op}{Backend}` via `weaveAddLast` on the new producer route.
4. **Success setup** (`setup{Op}SuccessScenario`): set `capture{Op}{Backend}.expectedMessageCount(1)` AND, if the backend has a queryable store, call the corresponding `clear{Backend}Tables()` helper so each test starts from a clean backend state.
5. **Success validator** (`validate{Op}SuccessScenario`): call `capture{Op}{Backend}.assertIsSatisfied()` and, where possible, hit the real backend via a Camel `direct:query{Backend}` route to verify the data actually landed.
6. **Error setups** (all 5–6 error scenarios: bad-request-interface, bad-request-cxf, rest-backend-error, soap-fault, grpc-error, plus any op-specific ones): `capture{Op}{Backend}.expectedMessageCount(0)`.
7. **Error validators**: `capture{Op}{Backend}.assertIsSatisfied()` — **without this, `expectedMessageCount(0)` is a silent no-op.**
8. **Base classes** (`IntegrationTest.java` AND `IntegrationTest-quarkus.java`): add the `clear{Backend}Tables()` helper plus any `direct:query{Backend}` / `direct:clear{Backend}` route definitions the helper relies on.

### Black-box tests (`src/black-box-test/java/bbtest/`)

Each of the four operation files (`CreateOrderBlackBoxTest.java`, …) needs:

1. **Success setup** clears backend state (call the appropriate `dataVerifier.clear{Backend}...()` helper). `DataSeeder.resetData()` does NOT clear every backend — re-verify which ones it covers before relying on it.
2. **Success validator** queries the real backend via `dataVerifier.{count,get}...()` to confirm the data landed.
3. **`DataVerifier.java`** gains `clear{Backend}...()`, `is{Backend}Reachable()`, and a `count` or `get` method for the backend.
4. **`DataSeeder.resetData()`** is updated if the backend requires pre-seeded data (as SQL/JPA/Cassandra/Mongo/DynamoDB do) — otherwise a setup-time `clear` is sufficient.
5. **`compose-blackbox.yml`** gets the backend's Docker service + healthcheck.

### AI docs (generated project's assistant instructions)

The generated project ships instruction files for AI coding tools; a new backend/interface that isn't documented there is invisible to them (this is exactly how SSE/NETTY/LANGCHAIN4JAGENT/LANGCHAIN4JEMBEDDING templates ended up with zero rule coverage). Replicate the sibling backend's `#if($backends.contains("..."))` sections in **each** of:

1. **`src/main/resources/__agent_instructions_body.vm`** — Tech Stack line if the backend needs config/vendor notes (see the CACHE line as the model), plus any conditional entries in "Generated Code", "Configuration", "Key Files", and the rules/skills lists.
2. **`.claude/rules/camel-dsl-patterns.md`** — consumer and/or producer DSL example sections.
3. **`.claude/rules/route-architecture.md`** — producer (and consumer) pattern subsection.
4. **`.claude/rules/test-patterns.md`** — integration/bbtest pattern sections + the per-backend credential-alignment matrix.
5. **`.claude/rules/observability-patterns.md`** — only if the tech adds a `ResponseFormatter` (keep the formatter table in sync with `exception/response/`).
6. **`.claude/rules/db-migration-patterns.md`** — only for data stores with init/reset scripts.
7. **`.github/copilot-instructions.md`** — only if a "non-negotiable rule" changes.

`.cursor/rules/*.mdc` and `.opencode/command/*.md` are generated from the Claude files by `archetype-post-generate.groovy` — never edit them directly.

### Sanity check before committing

- Grep a sibling backend name across `src/integration-test/` and `src/black-box-test/` and diff the hit count against the new backend — the counts should match.
- Grep the sibling backend name across `src/main/resources/archetype-resources/.claude/` and `__agent_instructions_body.vm` too — the new backend should show up in the same rule files.
- Run `./validate-bbtest.sh` to confirm templates still render.
- Run a small combinatorial slice from `archetypeTest/` that exercises the new backend alongside CRO + REO + UPO + DEO + CRB.

If any of these steps feel tedious, they're catching the exact class of silent-gap bug that shipped with CACHE in 3.1.0.

---

## Testing Scripts

| Script | Location | Purpose |
|---|---|---|
| `validate-bbtest.sh` | repo root | Quick sanity check — install + generate full-featured project + compile |
| `generate_scenarios.sh` | `archetypeTest/` | Produces N scenario shell scripts with varying interface/backend combinations |
| `run_and_test.sh` | `archetypeTest/` | Runs generated scenario scripts, compiles each, logs results |
| `run_and_test_full.sh` | `archetypeTest/` | Same as above but also runs tests |
| `run_parallel_scenarios.sh` | `archetypeTest/` | Parallelized variant |
| `archetypeTest/scenario{2..9}/` | `archetypeTest/` | Pre-built scenario groupings |
| `archetypeClaudeCodeTests/` | repo root | Manual / AI-driven test project outputs (gitignored) |

### Scenario 12 — client-returning interfaces → JMS-only backend (full tests)
`generate_scenarios_v2.sh` scenario 12 generates ONE project per framework (2 total) with REST, SOAP, MCP, GRAPHQL, WEBSOCKET and GRPC → JMS only (`AVRO`), ops `CRO-CRB-REO-UPO-DEO` (JMS can't serve LSO/GEO), run with the full runner (unit + integration + black-box). Purpose: the fire-and-forget backend returns no order body, so every interface that answers the caller must cope. No other full-test scenario covers this (S8 = REST only, S9 = MOCK, which echoes an order). Not in `run_parallel_scenarios.sh` (hardcodes 1-9) — run manually: `cd archetypeTest/scenario12 && bash run_and_test.sh`. Both frameworks passed all levels 2026-09-25 and again on 4.2.0 on 2026-11-13.

- **MCP tools must never return null.** quarkus-mcp-server 2.x throws an NPE (`ToolEncoderResultMapper`) on a null tool result. In `McpTools{QUARKUS,SPRINGBOOT}.java` the `#else` branches (no backend implements the op) of CRO/CRB/REO/UPO fall back to the input (`body != null ? body : order`/`orders`). GEO/LSO are left alone; the `#if` "backend supports it" branches can still return null on an empty body.
- **WEBSOCKET is single-format in S12 (`JSON`).** The WebSocket itest `callTestRoute` templates only render valid Java for one format at a time (each format opens an `if (setTransactionId) {` closed once, so multi-format leaves unclosed blocks and `impsort` fails in the quality step). Known, unfixed template gap; S9 also tests WebSocket one format per project, and S11 (multi-format subsets) skips WEBSOCKET entirely via `s11_skip_interface` in `generate_scenarios_v2.sh` (all 8 S11 WebSocket projects failed impsort on 2026-11-18 before the skip). Fix the templates before giving WEBSOCKET a multi-format detail in any scenario that runs the quality step.

### Release verification — recommended scenario order
Use this when a new CamelBee version (new starters / framework / Camel bumps) or template changes need verifying. Fail-fast first, then runtime coverage; running more compile-only combinations adds little.

| # | Scenario | Checks | Why at this position |
|---|---|---|---|
| 1 | **S12** — 6 client interfaces → JMS (full) | REST, SOAP, MCP, GRAPHQL, WEBSOCKET, GRPC end-to-end | Fastest full-stack smoke test (2 projects, all levels, ~10 min) |
| 2 | **S7** — kitchen sink (compile + `-Pquality`) | Every interface + backend compiles together | Catches checkstyle / formatter / dependency bumps quickly |
| 3 | **S10** — sampled interface × backend pairs (full) | Every interface and every backend at runtime at least once | Broadest runtime coverage per minute |
| 4 | **S8** — REST → each backend × format / DB vendor (full) | All backends and DB vendors | DataSource / health-indicator / backend changes |
| 5 | **S9** — each interface → MOCK, all format / OAuth variants (full) | Formats, OAuth, the Avro trap | Has caught real breakage before (Avro 1.12.2) |
| 6 | **Login check** — one generated project per framework (manual, see below) | CamelBee login, UI and API protection | Generated projects have the login on by default, and no scenario is dedicated to it |
| optional | S11, S1, S3 | Compile level | If time allows |
| skip | S2, S4, S5, S6 | Huge combinatorial compile-only sets (S6 ≈ 22k scripts) | Only when format / operation templates themselves changed |

When only the CamelBee version changed and the templates did not, S8 can be skipped and S9 reduced to its OAuth projects (REST, GRAPHQL, MCP, WEBSOCKET). Run S8 anyway if S10 shows a backend problem.

**Login check.** Generate one Quarkus and one Spring Boot project, start each with `CAMELBEE_PASSWORD` set, and check that:
- the UI at `/camelbee/index.html` loads, and logging in with the right password shows the routes
- `/camelbee/routes` and `/camelbee/messages` answer 401 without a token, also when the path is spelled differently (`//camelbee/routes`, `/camelbee;x=1/routes`, `/%63amelbee/routes`); 400 or 404 is fine too, data never is
- five wrong passwords block logins from that address for a minute (HTTP 429, since 4.2.2)

Before running:
- **Install the archetype first** — `mvn clean install` at repo root. The scripts use `-DarchetypeVersion=<current>`, which is not on Maven Central before release; re-install after every template change.
- **Regenerate the scripts** with `./generate_scenarios_v2.sh` after a version bump (the scripts in `scenarioN/generated_scripts/` carry the archetype version).
- **The CamelBee starters must be in `~/.m2`** — `mvn clean install` the `camelbee` repo for the matching version.
- **Docker must be running** for S8, S9, S10 and S12 (Testcontainers / docker-compose).
- Run one scenario: `cd archetypeTest/scenarioN && bash run_and_test.sh`. `run_parallel_scenarios.sh` covers S1–S9 only.

**Framework-conditional workarounds:** CamelBee holds every runtime to the Camel version the Quarkus platform ships, but a template may still carry an `#if( $framework.equals("SPRINGBOOT"))` workaround written while Spring Boot was ahead. When a failure is Quarkus-only after a Camel/Quarkus bump, check for such a block first. Example (2026-11-13): `GrpcConsumerRoute` set `muteException=false` for Spring Boot only (camel-grpc 4.22.1 mutes exception messages by default). When Quarkus 3.40.1.2 moved to Camel 4.22.1, the five Quarkus gRPC "bad request" itests failed with `INTERNAL: Exchange processing failed`; the flag now applies to both frameworks.

---

## Full Generation Commands

These commands include **every** interface, backend, and operation — useful for maximum-coverage validation. Adjust the lists to a smaller subset for real usage.

### QUARKUS

```
mvn  archetype:generate  -DarchetypeGroupId=io.camelbee  -DarchetypeArtifactId=camelbee-archetype  -DarchetypeVersion=5.0.0 -DgroupId=com.example -DartifactId=camelbee-test-rest1622 -Dversion=1.0-SNAPSHOT  -Dpackage=com.mycompany -Dframework=QUARKUS -DserviceName=myservice -Dinterfaces=REST,SOAP,FILE,FTP,SFTP,JMS,SQL,JPA,AMQP,KAFKA,GRAPHQL,MCP,WEBSOCKET,GRPC,MQTT,RABBITMQ,AWSSQS,CASSANDRA,MONGODB,AWSDYNAMODB,AWSS3   -DinterfacesDetails=OAUTH_K-AVRO-JSON-PROTO-XML,SOAP,AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA,AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA,AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA,AVRO-JSON-PROTO-XML,POSTGRESQL-AVRO-JSON-PROTO-XML,POSTGRESQL-AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,OAUTH_K-GRAPHQL,OAUTH_K-MCP,XML,GRPC,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA -DinterfacesOperations=LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO  -Dbackends=REST,SOAP,AMQP,SQL,JPA,JMS,FILE,FTP,SFTP,KAFKA,GRPC,MOCK,MQTT,RABBITMQ,AWSSQS,CASSANDRA,MONGODB,AWSDYNAMODB,AWSS3,AWSSNS,CACHE,LANGCHAIN4JAGENT,LANGCHAIN4JEMBEDDING   -DbackendsDetails=JSON,SOAP,XML,POSTGRESQL,POSTGRESQL,AVRO,JSON,JSON,JSON,PROTO,GRPC,MOCK,JSON,JSON,JSON,JSON,JSON,JSON,JSON,JSON,REDIS,OPENAI-MCP,QDRANT -DbackendsOperations=LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-REO-UPO-DEO,CRO-REO-UPO-DEO,CRO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO,LSO-CRO-CRB-GEO-REO-UPO-DEO -Dpipelines=all -Ddeployment=kubernetes
```

### SPRINGBOOT

```
mvn  archetype:generate  -DarchetypeGroupId=io.camelbee  -DarchetypeArtifactId=camelbee-archetype  -DarchetypeVersion=5.0.0 -DgroupId=com.example -DartifactId=camelbee-test-rest1622 -Dversion=1.0-SNAPSHOT  -Dpackage=com.mycompany -Dframework=SPRINGBOOT -DserviceName=myservice -Dinterfaces=REST,SOAP,FILE,FTP,SFTP,JMS,SQL,JPA,AMQP,KAFKA,GRAPHQL,MCP,WEBSOCKET,GRPC,MQTT,RABBITMQ,AWSSQS,CASSANDRA,MONGODB,AWSDYNAMODB,AWSS3   -DinterfacesDetails=OAUTH_K-AVRO-JSON-PROTO-XML,SOAP,AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA,AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA,AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA,AVRO-JSON-PROTO-XML,POSTGRESQL-AVRO-JSON-PROTO-XML,POSTGRESQL-AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,OAUTH_K-GRAPHQL,OAUTH_K-MCP,XML,GRPC,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA -DinterfacesOperations=LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO  -Dbackends=REST,SOAP,AMQP,SQL,JPA,JMS,FILE,FTP,SFTP,KAFKA,GRPC,MOCK,MQTT,RABBITMQ,AWSSQS,CASSANDRA,MONGODB,AWSDYNAMODB,AWSS3,AWSSNS,CACHE,LANGCHAIN4JAGENT,LANGCHAIN4JEMBEDDING   -DbackendsDetails=JSON,SOAP,XML,POSTGRESQL,POSTGRESQL,AVRO,JSON,JSON,JSON,PROTO,GRPC,MOCK,JSON,JSON,JSON,JSON,JSON,JSON,JSON,JSON,REDIS,OPENAI-MCP,QDRANT -DbackendsOperations=LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-REO-UPO-DEO,CRO-REO-UPO-DEO,CRO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO,LSO-CRO-CRB-GEO-REO-UPO-DEO -Dpipelines=all -Ddeployment=kubernetes
```

Generate these under `archetypeClaudeCodeTests/`, then if compilation or tests fail, fix the templates and regenerate.

### Alignment rules for the lists

`backends`, `backendsDetails`, and `backendsOperations` must have the **same number of comma-separated items**. Item at index `i` of `backendsDetails` describes the backend at index `i` of `backends`. Same for `interfaces`.

`pipelines` and `deployment` are independent of these lists — standalone `none`/`all`/subset properties, not per-index lists.

For CACHE:
- `backendsDetails` item: the vendor — one of `REDIS`, `VALKEY`, `CAFFEINE`, `INFINISPAN` (same pattern as SQL/JPA DB vendor selection)
- `backendsOperations` item: `CRO-CRB-REO-UPO-DEO` (no LSO, no GEO — write-through only)
- Value format is JSON (implicit)

For LANGCHAIN4JAGENT:
- `backendsDetails` item: the provider — `OPENAI`, `ANTHROPIC`, `MISTRALAI`, or `OLLAMA`, optionally with the additive `MCP` flag (e.g. `OPENAI-MCP`)
- `backendsOperations` item: `CRO` (agent calls are stateless request→response — no other op is meaningful)

For LANGCHAIN4JEMBEDDING:
- `backendsDetails` item: the vector-store vendor — one of `QDRANT`, `WEAVIATE`, `PGVECTOR`, `INMEMORY` (PINECONE removed 2026-07-16 — cloud-only, unverifiable in tests; use the INMEMORY-then-swap recipe)
- `backendsOperations` item: full `LSO-CRO-CRB-GEO-REO-UPO-DEO` set

---

## CamelBee MCP Server

Generated projects register the open-source [CamelBee Generator](https://github.com/camelbee/camelbee-generator) MCP server at `http://localhost:8090/mcp` via `.mcp.json`, `opencode.json`, `.codex/config.toml` and `.cursor/mcp.json` (self-hosted, no API key). Enables `/cb-add-interface` and `/cb-add-backend` skills to generate reference projects on demand instead of requiring a local `mvn archetype:generate`.
