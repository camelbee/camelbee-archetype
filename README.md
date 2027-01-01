# CamelBee Archetype

A Maven archetype that generates **production-ready Apache Camel microservices** for both SpringBoot and Quarkus frameworks — with a single command.

## Why CamelBee?

### Instant Microservice Generation
A single `mvn archetype:generate` command produces a fully working microservice with:
- **21 interface technologies** — REST, SOAP, GraphQL, gRPC, MCP, WebSocket, messaging, files, databases and AWS services ([full list](#interfaces))
- **23 backend technologies** — everything from REST and SQL to caches, LangChain4j AI agents and vector stores ([full list](#backends))
- **Both SpringBoot and Quarkus** frameworks
- All wired together with proper routes, mappers, models, and configurations

### Centralized Dependency Management
CamelBee parent starters (`camelbee-springboot-starter`, `camelbee-quarkus-starter`) manage all dependencies centrally:
- Version upgrades (Camel, Spring Boot, Quarkus) happen in **one place**
- Teams just bump the parent version — no hunting through individual poms
- Critical for complex version alignment (e.g., protobuf/gRPC native compilation)

### AI-Ready Development
Generated microservices include a detailed **CLAUDE.md** that enables AI-assisted development:
- Claude Code can immediately understand and modify the codebase
- Add new routes, interfaces, backends following established patterns
- Fix bugs knowing which layer to look at
- Value chain: **archetype generates code + CLAUDE.md → Claude Code maintains it → developers move faster**

### Comprehensive Testing Out of the Box
- **Unit tests** — Camel route testing with mocks
- **Integration tests** — TestContainers + Docker Compose for real backend services
- **Black-box tests** — Fully dockerized application tested externally via HTTP
- All generated automatically based on selected technologies and operations

### Production-Ready Infrastructure
- Dockerfiles (JVM + native) for both SpringBoot and Quarkus
- Docker Compose with all backend services pre-configured
- Health checks, Prometheus metrics, structured logging
- OAuth/Keycloak security integration
- Optional CI/CD pipelines for GitHub Actions, GitLab CI, Jenkins and Azure Pipelines (`-Dpipelines`)
- Optional Kubernetes manifests: Deployment, Service, ConfigMap and Secret (`-Ddeployment=kubernetes`)

### Architecture as Code
- **3-layer model architecture:** API → Domain → Infra
- **Consumer routes** (interfaces) → **Central routes** (orchestration) → **Producer routes** (backends)
- MapStruct mappers between layers
- Multi-format serialization (JSON, XML, Avro, Proto, CSV)
- Cursor-based pagination for NoSQL backends

**Teams just write business logic. Everything else is handled by CamelBee.**

---

## Quick Start

### Install the Archetype Locally

```bash
git clone https://github.com/camelbee/camelbee-archetype.git
cd camelbee-archetype
mvn install
```

> Prefer a web UI, a REST API, or generating from an AI assistant over MCP? Run the
> [CamelBee Generator](https://github.com/camelbee/camelbee-generator) — a small self-hosted
> service that wraps this archetype.

### Generate a Microservice

**SpringBoot example** (REST + SQL backend):
```bash
mvn archetype:generate \
  -DarchetypeGroupId=io.camelbee \
  -DarchetypeArtifactId=camelbee-archetype \
  -DarchetypeVersion=5.0.0 \
  -DgroupId=com.mycompany \
  -DartifactId=my-service \
  -Dversion=1.0-SNAPSHOT \
  -Dpackage=com.mycompany \
  -Dframework=SPRINGBOOT \
  -DserviceName=myservice \
  -Dinterfaces=REST \
  -DinterfacesDetails=JSON \
  -DinterfacesOperations=LSO-CRO-GEO-REO-UPO-DEO \
  -Dbackends=SQL \
  -DbackendsDetails=POSTGRESQL \
  -DbackendsOperations=LSO-CRO-GEO-REO-UPO-DEO
```

**Full example** (all technologies):
```bash
mvn archetype:generate \
  -DarchetypeGroupId=io.camelbee \
  -DarchetypeArtifactId=camelbee-archetype \
  -DarchetypeVersion=5.0.0 \
  -DgroupId=com.mycompany \
  -DartifactId=my-service \
  -Dversion=1.0-SNAPSHOT \
  -Dpackage=com.mycompany \
  -Dframework=QUARKUS \
  -DserviceName=myservice \
  -Dinterfaces=REST,SOAP,FILE,FTP,SFTP,JMS,SQL,JPA,AMQP,KAFKA,GRAPHQL,MCP,WEBSOCKET,GRPC,MQTT,RABBITMQ,AWSSQS,CASSANDRA,MONGODB,AWSDYNAMODB,AWSS3 \
  -DinterfacesDetails=OAUTH_K-AVRO-JSON-PROTO-XML,SOAP,AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA,AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA,AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA,AVRO-JSON-PROTO-XML,POSTGRESQL-AVRO-JSON-PROTO-XML,POSTGRESQL-AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,OAUTH_K-GRAPHQL,OAUTH_K-MCP,XML,GRPC,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,JSON-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA \
  -DinterfacesOperations=LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO \
  -Dbackends=REST,SOAP,AMQP,SQL,JPA,JMS,FILE,FTP,SFTP,KAFKA,GRPC,MOCK,MQTT,RABBITMQ,AWSSQS,CASSANDRA,MONGODB,AWSDYNAMODB,AWSS3,AWSSNS,CACHE,LANGCHAIN4JAGENT,LANGCHAIN4JEMBEDDING \
  -DbackendsDetails=JSON,SOAP,XML,POSTGRESQL,POSTGRESQL,AVRO,JSON,JSON,JSON,PROTO,GRPC,MOCK,JSON,JSON,JSON,JSON,JSON,JSON,JSON,JSON,REDIS,OPENAI-MCP,QDRANT \
  -DbackendsOperations=LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-REO-UPO-DEO,CRO-REO-UPO-DEO,CRO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO,LSO-CRO-CRB-GEO-REO-UPO-DEO
```

### Build and Test the Generated Microservice

```bash
cd my-service

# Run unit tests
./mvnw test

# Run integration tests (Docker must be running)
./mvnw jacoco:prepare-agent failsafe:integration-test failsafe:verify

# Run black-box tests (fully dockerized)
./mvnw package -DskipTests
./mvnw verify -Pblack-box-test
```

---

## Archetype Parameters

| Parameter | Description | Example |
|---|---|---|
| `framework` | Target framework | `SPRINGBOOT` or `QUARKUS` |
| `serviceName` | Service name used in routes and configs | `myservice` |
| `interfaces` | Comma-separated interface technologies | `REST,KAFKA,AWSSQS` |
| `interfacesDetails` | Format/config per interface (positional) | `JSON,AVRO-JSON,JSON` |
| `interfacesOperations` | Operations per interface (positional) | `LSO-CRO-GEO,LSO-CRO,LSO` |
| `backends` | Comma-separated backend technologies | `SQL,REST,KAFKA` |
| `backendsDetails` | Format/config per backend (positional) | `POSTGRESQL,JSON,PROTO` |
| `backendsOperations` | Operations per backend (positional) | `LSO-CRO-GEO,LSO-CRO,LSO` |
| `aiTools` | AI assistant files to include: `all` (default), `none`, or a subset of `claude`, `cursor`, `codex`, `opencode`, `copilot` | `claude,cursor` |
| `pipelines` | CI/CD pipelines to include: `none` (default), `all`, or a subset of `github`, `gitlab`, `jenkins`, `azure` | `github,gitlab` |
| `deployment` | Deployment manifests to include: `none` (default), `kubernetes` or `all` | `kubernetes` |

"Positional" means that the first entry describes the first interface or backend, the second entry the second one, and so on. The three lists must have the same number of entries. Inside one entry, separate multiple values with `-`.

### Operations
| Code | Operation |
|---|---|
| `CRO` | Create Order |
| `LSO` | List Orders |
| `GEO` | Get Order |
| `REO` | Replace Order |
| `UPO` | Update Order |
| `DEO` | Delete Order |
| `CRB` | Create Orders Batch |

### Interfaces

Values for `interfaces`, with what you can put in `interfacesDetails` and `interfacesOperations`:

| Interface | Details | Operations |
|---|---|---|
| `REST` | `JSON`, `XML`, `PROTO`, `AVRO`; add `OAUTH_K` for Keycloak | All |
| `SOAP` | `SOAP` | All |
| `GRAPHQL` | `GRAPHQL`; add `OAUTH_K` for Keycloak | All |
| `MCP` | `MCP`; add `OAUTH_K` for Keycloak | All |
| `GRPC` | `GRPC` | All |
| `WEBSOCKET` | One of `JSON`, `XML`, `PROTO`, `AVRO`; add `OAUTH_K` for Keycloak | All |
| `KAFKA` | `JSON`, `XML`, `PROTO`, `AVRO`; add `SCHEMAREGISTRY` to `AVRO` for a [schema registry](#kafka-schema-registry) | All except `LSO`, `GEO` |
| `JMS`, `AMQP`, `MQTT`, `RABBITMQ` | `JSON`, `XML`, `PROTO`, `AVRO` | All except `LSO`, `GEO` |
| `AWSSQS` | `JSON`, `XML` | All except `LSO`, `GEO` |
| `FILE`, `FTP`, `SFTP`, `AWSS3` | `JSON`, `XML`, `PROTO`, `AVRO`, `CSVJ`, `CSVX`, `CSVP`, `CSVA` | All except `LSO`, `GEO` |
| `SQL`, `JPA` | A [database vendor](#database-vendors) plus `JSON`, `XML`, `PROTO`, `AVRO` | All except `LSO`, `GEO` |
| `CASSANDRA`, `MONGODB`, `AWSDYNAMODB` | `JSON`, `XML`, `PROTO`, `AVRO` | All except `LSO`, `GEO` |

An interface can combine several formats, for example `OAUTH_K-JSON-XML` for `REST`. `WEBSOCKET` takes one format per project.

### Backends

Values for `backends`, with what you can put in `backendsDetails` and `backendsOperations`. Pick one format, vendor or provider per backend:

| Backend | Details | Operations |
|---|---|---|
| `REST` | `JSON`, `XML`, `PROTO`, `AVRO` | All |
| `SOAP` | `SOAP` | All |
| `GRPC` | `GRPC` | All |
| `MOCK` | `MOCK` | All |
| `SQL`, `JPA` | A [database vendor](#database-vendors) | All |
| `CASSANDRA`, `MONGODB`, `AWSDYNAMODB` | `JSON`, `XML`, `PROTO`, `AVRO` | All |
| `KAFKA` | `JSON`, `XML`, `PROTO`, `AVRO`; add `SCHEMAREGISTRY` to `AVRO` for a [schema registry](#kafka-schema-registry) | All except `LSO`, `GEO` |
| `JMS`, `AMQP`, `MQTT`, `RABBITMQ` | `JSON`, `XML`, `PROTO`, `AVRO` | All except `LSO`, `GEO` |
| `AWSSQS`, `AWSSNS` | `JSON`, `XML` | All except `LSO`, `GEO` |
| `AWSS3` | `JSON`, `XML`, `PROTO`, `AVRO` | All except `LSO`, `GEO` |
| `FILE`, `FTP`, `SFTP` | `JSON`, `XML`, `PROTO`, `AVRO` | `CRO`, `REO`, `UPO`, `DEO` |
| `CACHE` | `REDIS`, `VALKEY`, `CAFFEINE`, `INFINISPAN` | All except `LSO`, `GEO` (write-through) |
| `LANGCHAIN4JAGENT` | `OPENAI`, `ANTHROPIC`, `MISTRALAI`, `OLLAMA`; add `MCP` for tool calling, e.g. `OPENAI-MCP` | `CRO` |
| `LANGCHAIN4JEMBEDDING` | `QDRANT`, `WEAVIATE`, `PGVECTOR`, `INMEMORY` | All |

Select `LANGCHAIN4JAGENT` together with `LANGCHAIN4JEMBEDDING` and the agent uses the vector store for RAG.

### Database Vendors

`POSTGRESQL`, `MYSQL`, `MARIADB`, `ORACLE`, `MSSQL`, `DB2`

### Kafka Schema Registry

Add `SCHEMAREGISTRY` to the details of a `KAFKA` interface or backend, for example `AVRO-SCHEMAREGISTRY`, to exchange Avro messages through [Apicurio Registry](https://www.apicur.io/registry/). It works only with `AVRO`. The registry is included in the generated Docker Compose files; set `KAFKA_SCHEMA_REGISTRY_URL` to use your own.

---

## Project Structure

```
camelbee-archetype/
|-- pom.xml                                    # Archetype POM
`-- src/main/resources/
    |-- META-INF/
    |   |-- maven/archetype-metadata.xml       # Archetype descriptor
    |   `-- archetype-post-generate.groovy     # Post-generation cleanup script
    |-- archetype-resources/                   # Template files
    |   |-- pom.xml                            # SpringBoot POM template
    |   |-- pom-quarkus.xml                    # Quarkus POM template
    |   |-- docker-compose.yml                 # JVM Docker Compose
    |   |-- docker-compose-native.yml          # Native Docker Compose
    |   `-- src/
    |       |-- main/                          # Application source
    |       |-- test/                          # Unit tests
    |       |-- integration-test/              # Integration tests
    |       `-- black-box-test/                # Black-box tests
    `-- *.vm                                   # Velocity helper templates
```

---

## Testing the Archetype

```bash
# Quick check: install, generate a full-featured project, compile it
./validate-bbtest.sh

# Combinatorial scenarios (slow)
cd archetypeTest
./generate_scenarios_v2.sh
cd scenario12 && bash run_and_test.sh
```

See [CLAUDE.md](CLAUDE.md) for the full development guide.

---

## Related Projects

- [camelbee](https://github.com/camelbee/camelbee) — the CamelBee core library, starters and debugger UI
- [camelbee-generator](https://github.com/camelbee/camelbee-generator) — self-hosted web UI, REST API and MCP server for this archetype
- [camelbee-examples](https://github.com/camelbee/camelbee-examples) — example microservices

---

## License

Copyright 2023 Rahmi Ege Karaosmanoglu — [Apache License 2.0](http://www.apache.org/licenses/LICENSE-2.0)