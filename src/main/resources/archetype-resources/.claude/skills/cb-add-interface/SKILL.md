#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
---
description: Adds a new consumer interface (entry point) to this microservice by generating a reference project via the CamelBee MCP server and copying the relevant pieces.
argument-hint: <TECHNOLOGY> e.g. KAFKA, REST, MQTT
---

${symbol_pound} Add Interface: ${symbol_dollar}ARGUMENTS

You are adding a new **consumer interface** (entry point) to this CamelBee microservice.

${symbol_pound}${symbol_pound} Important

Adding a new interface is complex — it involves routes, models, mappers, pom.xml plugins, Docker services, TestContainers config, test data producers, and more. **Do NOT try to build it from scratch.** Instead, use the CamelBee MCP server to generate a reference project that includes the new technology, then copy the relevant pieces.

${symbol_pound}${symbol_pound} Step 0: Is `${symbol_dollar}ARGUMENTS` actually in CamelBee's supported list?

Check the Interfaces list in this project's CLAUDE.md. If it's NOT there (e.g. a specific chat platform, webhook-style integration, or vendor product with no CamelBee support), **don't stop** — generate/copy the closest-*shaped* supported interface instead, then swap in the real technology at Step 6. Match by architectural shape, not by name:

| You need... | Shape | Use this interface instead |
|---|---|---|
| An inbound REST/webhook-style API, any call-and-wait HTTP trigger | Sync request/response | `REST` |
| A WSDL/SOAP-only inbound integration | Sync request/response, XML-typed | `SOAP` |
| A point-to-point durable inbound queue | Async point-to-point | `JMS` or `AWSSQS` |
| An inbound pub/sub broadcast (multiple producers/topics) | Pub/sub broadcast | `KAFKA` |
| Polling a folder/inbox for files to ingest | Batch/poll ingestion | `FILE` |
| A bidirectional streaming or chat-style channel | Persistent bidirectional connection | `WEBSOCKET` |
| A document-store change feed | Document store | `MONGODB` |

If `${symbol_dollar}ARGUMENTS` IS in the supported list, skip this and proceed to Step 1 as normal.

${symbol_pound}${symbol_pound} Step 1: Generate a Reference Project via CamelBee MCP Server

Use the CamelBee MCP server (registered in `.mcp.json` — the open-source, self-hosted [CamelBee Generator](https://github.com/camelbee/camelbee-generator); no API key needed. If it isn't running, generate the reference project with `mvn archetype:generate` using the same properties instead) to generate a reference project. Call the MCP server with parameters that include BOTH the existing interfaces AND the new one you want to add. The MCP server will generate a complete microservice with the new technology included — copy it to a temporary folder (e.g., `/tmp/reference-project/`) for inspection.

**Key steps:**
1. Call the CamelBee MCP server to generate a project with the same framework, service name, existing interfaces + the new interface, and same backends
2. Save the generated project to a temporary directory
3. Inspect the generated code to understand what the new interface requires: consumer routes, models, mappers, config, Docker services, tests

${symbol_pound}${symbol_pound} Step 2: Identify What's New

Compare the reference project with the current project to find all files related to the new interface:

```bash
diff -rq reference-project/ . --exclude=target --exclude=.git --exclude=.claude
```

${symbol_pound}${symbol_pound} Step 3: Copy from Reference Project

Use the checklist below to copy all pieces from the reference project into the current project. **Copy exactly as generated — do not modify the patterns.**

${symbol_pound}${symbol_pound}${symbol_pound} 3a. Maven Dependencies & Plugins
- [ ] Compare `pom.xml` — add any new dependencies for the interface technology
- [ ] Add any new code generation plugin executions (OpenAPI, Protobuf, Avro, XJC, CXF, Maven Replacer)
- [ ] Run `./mvnw generate-sources` to verify generation works

${symbol_pound}${symbol_pound}${symbol_pound} 3b. Consumer Route
- [ ] Copy `routes/consumer/{technology}/` from the reference project
- [ ] Verify it has `camelBeeRouteConfigurer.configureRoute(this)` first
- [ ] Verify it has `errorHandler(genericExceptionHandler.appErrorHandler())`
- [ ] Verify `.routeId()` on every route

${symbol_pound}${symbol_pound}${symbol_pound} 3c. API Models & Mappers
- [ ] Copy new models in `model/api/{format}/` (or spec files for generated models)
- [ ] Copy new mapper in `mapper/api/{Format}OrderMapper.java`
- [ ] Copy mapper test in `src/test/java/**/mapper/api/`

${symbol_pound}${symbol_pound}${symbol_pound} 3d. Configuration
- [ ] Merge new properties from reference `application.yml` into current `application.yml`
- [ ] Add Docker service in `docker-compose.yml`
- [ ] Add Docker service in `src/integration-test/resources/compose-backends.yml`
- [ ] Add Docker service in `src/black-box-test/resources/compose-blackbox.yml`
- [ ] Copy any Docker init scripts from `src/integration-test/resources/docker/{technology}/`

${symbol_pound}${symbol_pound}${symbol_pound} 3e. TestContainers
- [ ] Compare `TestContainerConfiguration.java` — add new container setup for the interface
- [ ] Compare `IntegrationTest.java` base class — add new mock capture endpoints and test infrastructure

${symbol_pound}${symbol_pound}${symbol_pound} 3f. Integration Tests
- [ ] Copy test class from `src/integration-test/java/**/itest/{technology}/`
- [ ] Copy test data files from `src/integration-test/resources/data/`
- [ ] Copy test data producer from `src/integration-test/java/**/utils/testdata/`

${symbol_pound}${symbol_pound}${symbol_pound} 3g. Black-box Tests
- [ ] Copy test class from `src/black-box-test/java/**/bbtest/{technology}/`
- [ ] Compare black-box `TestContainerConfiguration.java` for new service setup

${symbol_pound}${symbol_pound}${symbol_pound} 3h. Adapt to Current Domain
- [ ] Replace the reference Order/Purchase domain references with the current project's domain
- [ ] Update mapper method names and model types to match

${symbol_pound}${symbol_pound} Step 4: Verify

- [ ] `./mvnw test` — all unit tests pass
- [ ] `./mvnw jacoco:prepare-agent failsafe:integration-test failsafe:verify` — all integration tests pass
- [ ] `./mvnw verify -Pblack-box-test` — all black-box tests pass

${symbol_pound}${symbol_pound} Step 5: Clean Up

- [ ] Delete the reference project — it was only needed as a guide

${symbol_pound}${symbol_pound} Step 6: Swap In the Real Technology (only if Step 0 substituted a closest match)

If you generated/copied a stand-in interface at Step 0, this project now has a working-but-wrong interface. Replace:
- [ ] The Camel endpoint URI in the consumer route — use the real Camel component if one exists ([camel.apache.org/components](https://camel.apache.org/components/next/)), else `camel-http`/`camel-servlet` wrapping the real trigger mechanism
- [ ] The API model fields — match the real technology's actual inbound payload shape
- [ ] The `application.yml` connection/credentials block
- [ ] The Docker service — the real service's container if one exists, else a WireMock stub

**Do NOT touch**: route ID conventions, `camelBeeRouteConfigurer.configureRoute(this)`, `errorHandler(genericExceptionHandler.appErrorHandler())`, the exchange properties the tracer relies on (`ORIGINAL_BODY`, `ORIGINAL_ACCEPT_CONTENT_TYPE`, `ORIGINAL_INTERFACE_TYPE`), or the test scaffolding shape — only the technology-specific internals change. Re-run all three test levels (Step 4) after swapping.