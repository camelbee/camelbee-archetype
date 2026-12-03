#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
---
description: Adds a new producer backend (outgoing call) to this microservice by generating a reference project via the CamelBee MCP server and copying the relevant pieces.
argument-hint: <TECHNOLOGY> e.g. SQL, KAFKA, MONGODB
---

${symbol_pound} Add Backend: ${symbol_dollar}ARGUMENTS

You are adding a new **producer backend** (outgoing call) to this CamelBee microservice.

${symbol_pound}${symbol_pound} Important

Adding a new backend is complex — it involves producer routes, infra models, mappers, pom.xml plugins, Docker services, TestContainers config, test data producers, WireMock stubs, init scripts, and more. **Do NOT try to build it from scratch.** Instead, use the CamelBee MCP server to generate a reference project that includes the new technology, then copy the relevant pieces.

${symbol_pound}${symbol_pound} Step 0: Is `${symbol_dollar}ARGUMENTS` actually in CamelBee's supported list?

Check the Backends list in this project's CLAUDE.md. If it's NOT there (e.g. a specific SaaS API, payment gateway, or vendor product with no CamelBee support), **don't stop** — generate/copy the closest-*shaped* supported backend instead, then swap in the real technology at Step 6. Match by architectural shape, not by name:

| You need... | Shape | Use this backend instead |
|---|---|---|
| Any REST/SaaS API call, payment gateway, call-and-wait HTTP integration | Sync request/response | `REST` |
| A WSDL/SOAP-only system | Sync request/response, XML-typed | `SOAP` |
| A point-to-point durable queue | Async point-to-point | `JMS` or `AWSSQS` |
| A pub/sub broadcast | Pub/sub broadcast | `KAFKA` |
| A fire-and-forget outbound notification (SMS, push, outbound webhook) | Notify, no response | `AWSSNS` |
| A relational/SQL-like store | Structured query | `SQL` or `JPA` |
| A flexible-schema document store | Document store | `MONGODB` |
| A key-value store or simple embedding cache | Key-value | `CACHE` |
| Blob/object storage on any cloud | Object storage | `AWSS3` |

If `${symbol_dollar}ARGUMENTS` IS in the supported list, skip this and proceed to Step 1 as normal.

${symbol_pound}${symbol_pound} Step 1: Generate a Reference Project via CamelBee MCP Server

Use the CamelBee MCP server (registered in `.mcp.json` — the open-source, self-hosted [CamelBee Generator](https://github.com/camelbee/camelbee-generator); no API key needed. If it isn't running, generate the reference project with `mvn archetype:generate` using the same properties instead) to generate a reference project. Call the MCP server with parameters that include BOTH the existing backends AND the new one you want to add. The MCP server will generate a complete microservice with the new technology included — copy it to a temporary folder (e.g., `/tmp/reference-project/`) for inspection.

**Key steps:**
1. Call the CamelBee MCP server to generate a project with the same framework, service name, existing backends + the new backend, and same interfaces
2. Save the generated project to a temporary directory
3. Inspect the generated code to understand what the new backend requires: producer routes, infra models, mappers, central route wiring, config, Docker services, tests

${symbol_pound}${symbol_pound} Step 2: Identify What's New

Compare the reference project with the current project to find all files related to the new backend:

```bash
diff -rq reference-project/ . --exclude=target --exclude=.git --exclude=.claude
```

${symbol_pound}${symbol_pound} Step 3: Copy from Reference Project

Use the checklist below to copy all pieces from the reference project into the current project. **Copy exactly as generated — do not modify the patterns.**

${symbol_pound}${symbol_pound}${symbol_pound} 3a. Maven Dependencies & Plugins
- [ ] Compare `pom.xml` — add any new dependencies for the backend technology
- [ ] Add any new code generation plugin executions (Protobuf, Avro, CXF, Maven Replacer for new XML classes)
- [ ] Run `./mvnw generate-sources` to verify generation works

${symbol_pound}${symbol_pound}${symbol_pound} 3b. Producer Route
- [ ] Copy `routes/producer/{technology}/` from the reference project
- [ ] Verify it has `camelBeeRouteConfigurer.configureRoute(this)` first
- [ ] Verify it has `errorHandler(noErrorHandler())`
- [ ] Verify `.routeId()` on every route

${symbol_pound}${symbol_pound}${symbol_pound} 3c. Infrastructure Models & Mappers
- [ ] Copy new models in `model/infra/{technology}/`
- [ ] Copy new mapper in `mapper/infra/{Technology}PurchaseMapper.java`
- [ ] Copy mapper test in `src/test/java/**/mapper/infra/`

${symbol_pound}${symbol_pound}${symbol_pound} 3d. Wire into Central Routes
- [ ] Compare central routes — add `.to("direct:{operation}{Technology}").id("{operation}{Technology}Endpoint")` for the new backend
- [ ] The `.id()` is critical — it enables AdviceWith mocking in unit tests

${symbol_pound}${symbol_pound}${symbol_pound} 3e. Configuration
- [ ] Merge new properties from reference `application.yml` into current `application.yml`
- [ ] Add Docker service in `docker-compose.yml`
- [ ] Add Docker service in `src/integration-test/resources/compose-backends.yml`
- [ ] Add Docker service in `src/black-box-test/resources/compose-blackbox.yml`
- [ ] Copy any Docker init scripts from `src/integration-test/resources/docker/{technology}/`
- [ ] Copy any WireMock stubs from `src/integration-test/resources/docker/wiremock/` (for REST/SOAP/gRPC backends)

${symbol_pound}${symbol_pound}${symbol_pound} 3f. TestContainers & Test Infrastructure
- [ ] Compare `TestContainerConfiguration.java` — add new container setup
- [ ] Compare `IntegrationTest.java` base class — add new mock capture endpoints (`weaveAddLast` with `mock:capture{Operation}{Technology}`)
- [ ] Copy test data producer from `src/integration-test/java/**/utils/testdata/`
- [ ] Copy test data files from `src/integration-test/resources/data/inttest/infra/{format}/`

${symbol_pound}${symbol_pound}${symbol_pound} 3g. Unit Tests
- [ ] Compare `Central*RouteUnitTest.java` — add `weaveById("{operation}{Technology}Endpoint")` mocks for the new backend
- [ ] Copy mapper test

${symbol_pound}${symbol_pound}${symbol_pound} 3h. Integration Tests
- [ ] Compare existing integration test files — add backend data verification assertions
- [ ] For databases: verify data with `FluentProducerTemplate` queries
- [ ] For messaging: verify with `consumerTemplate.receive()`
- [ ] For REST/SOAP/gRPC: verify with WireMock `verify()`

${symbol_pound}${symbol_pound}${symbol_pound} 3i. Black-box Tests
- [ ] Compare black-box test files — add backend verification using data verifiers
- [ ] Compare black-box `TestContainerConfiguration.java` for new service setup

${symbol_pound}${symbol_pound}${symbol_pound} 3j. Adapt to Current Domain
- [ ] Replace the reference Order/Purchase domain references with the current project's domain
- [ ] Update mapper method names and model types to match

${symbol_pound}${symbol_pound} Step 4: Verify

- [ ] `./mvnw test` — all unit tests pass
- [ ] `./mvnw jacoco:prepare-agent failsafe:integration-test failsafe:verify` — all integration tests pass
- [ ] `./mvnw verify -Pblack-box-test` — all black-box tests pass

${symbol_pound}${symbol_pound} Step 5: Clean Up

- [ ] Delete the reference project — it was only needed as a guide

${symbol_pound}${symbol_pound} Step 6: Swap In the Real Technology (only if Step 0 substituted a closest match)

If you generated/copied a stand-in backend at Step 0, this project now has a working-but-wrong backend. Replace:
- [ ] The Camel endpoint URI in the producer route — use the real Camel component if one exists ([camel.apache.org/components](https://camel.apache.org/components/next/)), else `camel-http`/a plain SDK call in a `.process()`
- [ ] The infra model fields — match the real technology's actual request/response shape
- [ ] The `application.yml` connection block — real credentials/config keys
- [ ] The Docker service — the real service's container if one exists, else a WireMock stub

**Do NOT touch**: route ID conventions, `camelBeeRouteConfigurer.configureRoute(this)`, `errorHandler(noErrorHandler())`, the central-route wiring `.id()`s, or the test scaffolding shape — only the technology-specific internals change. Re-run all three test levels (Step 4) after swapping.