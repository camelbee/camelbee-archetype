#parse("/__ftp_flags_helper.vm")
#set($h1 = '#')
#set($h2 = '##')
#set($h3 = '###')
#set($h4 = '####')
#parse("/__dbvendor_variables.vm")
#parse("/__docker_compose_helper.vm")
#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#parse("/__aitools_flags.vm")
#parse("/__pipeline_flags.vm")
#parse("/__deployment_flags.vm")
#set($packagePath = $package.replace(".", "/"))

$h1 ${artifactId}

![Build Status](https://img.shields.io/badge/build-passing-brightgreen)
![Version](https://img.shields.io/badge/version-0.0.1--SNAPSHOT-blue)
![License](https://img.shields.io/badge/license-Apache%202.0-green)

$h2 Table of Contents

- [Overview](#overview)
- [Dependency Management](#dependency-management)
- [Quick Start](#quick-start)
  - [Prerequisites](#prerequisites)
  - [Save the baseline (do this first)](#save-the-baseline-do-this-first)
  - [Run](#run)
  - [Verify](#verify)
- [CamelBee Observability](#camelbee-observability)
  - [CamelBee UI login](#camelbee-ui-login)
  - [Debugging and reviewing with an AI agent](#debugging-and-reviewing-with-an-ai-agent)
#if($showAnyAI)
- [AI Assistant Integration](#ai-assistant-integration)
- [Making This Your Service](#making-this-your-service)
#end
#if($interfaces.contains("REST"))
- [REST API Reference](#rest-api-reference)
  - [Endpoints](#endpoints)
  - [Content Types](#content-types)
  - [Example Request](#example-request)
  - [Error Codes](#error-codes)
#end
#if($interfaces.contains("GRPC"))
- [gRPC Reference](#grpc-reference)
  - [Available Operations](#available-operations)
  - [Test with grpcurl](#test-with-grpcurl)
#end
#if($interfaces.contains("GRAPHQL"))
- [GraphQL Reference](#graphql-reference)
  - [Available Operations](#available-operations-1)
  - [Example Query](#example-query)
#end
#if($interfaces.contains("SOAP"))
- [SOAP Reference](#soap-reference)
  - [Available Operations](#available-operations-2)
#end
#if($interfaces.contains("KAFKA"))
- [Kafka Consumer Reference](#kafka-consumer-reference)
  - [Topics](#topics)
#end
#if($interfaces.contains("JMS"))
- [JMS Reference](#jms-reference)
  - [Queues](#queues)
#end
#if($interfaces.contains("AMQP"))
- [AMQP Reference](#amqp-reference)
  - [Queues](#queues-1)
#end
#if($interfaces.contains("RABBITMQ"))
- [RabbitMQ Reference](#rabbitmq-reference)
  - [Queues](#queues-2)
#end
#if($interfaces.contains("MQTT"))
- [MQTT Reference](#mqtt-reference)
  - [Topics](#topics-1)
#end
#if($interfaces.contains("AWSSQS"))
- [AWS SQS Reference](#aws-sqs-reference)
  - [Queues](#queues-3)
#end
#if($interfaces.contains("AWSSNS"))
- [AWS SNS Reference](#aws-sns-reference)
#end
#if($interfaces.contains("WEBSOCKET"))
- [WebSocket Reference](#websocket-reference)
  - [Allowed websites](#allowed-websites)
  - [Message Format](#message-format)
#end
#if($interfaces.contains("SSE"))
- [SSE Reference](#sse-reference)
#end
#if($interfaces.contains("MCP"))
- [MCP Reference](#mcp-reference)
  - [Available Tools](#available-tools)
#end
#if($interfaces.contains("FILE"))
- [File Consumer Reference](#file-consumer-reference)
#end
#if($hasFtpInterface)
- [FTP Reference](#ftp-reference)
#end
#if($interfaces.contains("AWSS3"))
- [AWS S3 Reference](#aws-s3-reference)
#end
#if($interfaces.contains("EMAIL"))
- [Email Consumer Reference](#email-consumer-reference)
#end
#if($interfaces.contains("SCHEDULAR"))
- [Scheduler Reference](#scheduler-reference)
#end
#if($interfaces.contains("SQL"))
- [SQL Consumer Reference](#sql-consumer-reference)
  - [SQL Scripts](#sql-scripts)
#end
#if($interfaces.contains("JPA"))
- [JPA Consumer Reference](#jpa-consumer-reference)
  - [Entity Model](#entity-model)
#end
#if($interfaces.contains("CASSANDRA"))
- [Cassandra Consumer Reference](#cassandra-consumer-reference)
#end
#if($interfaces.contains("MONGODB"))
- [MongoDB Consumer Reference](#mongodb-consumer-reference)
#end
#if($interfaces.contains("AWSDYNAMODB"))
- [AWS DynamoDB Consumer Reference](#aws-dynamodb-consumer-reference)
#end
#if($backends.contains("REST"))
- [REST Backend Reference](#rest-backend-reference)
  - [Message Format](#message-format-1)
#end
#if($backends.contains("GRPC"))
- [gRPC Backend Reference](#grpc-backend-reference)
  - [Operations](#operations-1)
#end
#if($backends.contains("KAFKA"))
- [Kafka Producer Reference](#kafka-producer-reference)
  - [Message Format](#message-format-2)
  - [Topics](#topics-2)
#end
#if($backends.contains("JMS"))
- [JMS Producer Reference](#jms-producer-reference)
  - [Message Format](#message-format-3)
  - [Queues](#queues-4)
#end
#if($backends.contains("AMQP"))
- [AMQP Producer Reference](#amqp-producer-reference)
  - [Message Format](#message-format-4)
  - [Queues](#queues-5)
#end
#if($backends.contains("RABBITMQ"))
- [RabbitMQ Producer Reference](#rabbitmq-producer-reference)
  - [Message Format](#message-format-5)
  - [Queues](#queues-6)
#end
#if($backends.contains("MQTT"))
- [MQTT Producer Reference](#mqtt-producer-reference)
  - [Message Format](#message-format-6)
  - [Topics](#topics-3)
#end
#if($backends.contains("AWSSQS"))
- [AWS SQS Producer Reference](#aws-sqs-producer-reference)
  - [Message Format](#message-format-7)
  - [Queues](#queues-7)
#end
#if($backends.contains("AWSSNS"))
- [AWS SNS Producer Reference](#aws-sns-producer-reference)
  - [Message Format](#message-format-8)
#end
#if($backends.contains("SQL"))
- [SQL Backend Reference](#sql-backend-reference)
  - [SQL Scripts](#sql-scripts-1)
#end
#if($backends.contains("JPA"))
- [JPA Backend Reference](#jpa-backend-reference)
  - [Operations](#operations-2)
#end
#if($backends.contains("CASSANDRA"))
- [Cassandra Backend Reference](#cassandra-backend-reference)
#end
#if($backends.contains("MONGODB"))
- [MongoDB Backend Reference](#mongodb-backend-reference)
#end
#if($backends.contains("AWSDYNAMODB"))
- [AWS DynamoDB Backend Reference](#aws-dynamodb-backend-reference)
#end
#if($backends.contains("FILE"))
- [File Backend Reference](#file-backend-reference)
#end
#if($hasFtpBackend)
- [FTP Backend Reference](#ftp-backend-reference)
#end
#if($backends.contains("AWSS3"))
- [AWS S3 Backend Reference](#aws-s3-backend-reference)
#end
#if($backends.contains("EMAIL"))
- [Email Backend Reference](#email-backend-reference)
#end
#if($backends.contains("MOCK"))
- [Mock Backend Reference](#mock-backend-reference)
#end
#if($backends.contains("CACHE"))
- [Cache Backend Reference](#cache-backend-reference)
#end
- [Configuration](#configuration)
  - [Key Environment Variables](#key-environment-variables)
  - [Profiles](#profiles)
- [Logging](#logging)
- [Project Structure](#project-structure)
- [Development](#development)
  - [Build](#build)
  - [Run Packaged Application](#run-packaged-application)
  - [Test](#test)
- [Testing](#testing)
  - [Unit Tests](#unit-tests)
  - [Integration Tests](#integration-tests)
#if($backends.contains("REST") || $backends.contains("SOAP") || $backends.contains("GRPC"))
  - [WireMock Stubs](#wiremock-stubs)
#end
  - [Running Integration Tests](#running-integration-tests)
  - [Black-Box Tests](#black-box-tests)
  - [Test Coverage](#test-coverage)
  - [Quality Checks](#quality-checks)
#if($showAnyPipeline)
  - [CI/CD Pipelines](#cicd-pipelines)
#end
- [Deployment](#deployment)
  - [Docker](#docker)
#if($showKubernetes)
  - [Kubernetes](#kubernetes)
#end
- [Monitoring](#monitoring)
  - [Health Checks](#health-checks)
  - [Metrics](#metrics)
  - [CamelBee Debugger](#camelbee-debugger)
  - [Dev UI](#dev-ui)
- [Troubleshooting](#troubleshooting)
- [Links](#links)

$h2 Overview

This microservice was generated by [CamelBee](https://camelbee.io) using Apache Camel and Quarkus.
It acts as a **scalable integration layer** designed to bridge multiple protocols and backends.

**Key Features:**

$h3 Interfaces (Consumers)
#if($interfaces.contains("REST"))
- **REST API** with OpenAPI/Swagger support
#end
#if($interfaces.contains("GRPC"))
- **gRPC Interface** for high-performance RPC communication
#end
#if($interfaces.contains("GRAPHQL"))
- **GraphQL API** with GraphiQL playground
#end
#if($interfaces.contains("SOAP"))
- **SOAP Web Service** with WSDL and Apache CXF
#end
#if($interfaces.contains("KAFKA"))
- **Kafka Consumer** for event-driven processing
#end
#if($interfaces.contains("JMS"))
- **JMS Consumer** with Apache Artemis support
#end
#if($interfaces.contains("AMQP"))
- **AMQP Consumer** with Qpid support
#end
#if($interfaces.contains("MQTT"))
- **MQTT Consumer** for IoT messaging
#end
#if($interfaces.contains("RABBITMQ"))
- **RabbitMQ Consumer** for message queue processing
#end
#if($interfaces.contains("AWSSQS"))
- **AWS SQS Consumer** for cloud messaging
#end
#if($interfaces.contains("AWSSNS"))
- **AWS SNS Consumer** for pub/sub notifications
#end
#if($interfaces.contains("WEBSOCKET"))
- **WebSocket** for real-time bidirectional communication
#end
#if($interfaces.contains("SSE"))
- **Server-Sent Events (SSE)** for real-time streaming
#end
#if($interfaces.contains("FILE"))
- **File Consumer** for file-based integration
#end
#if($hasFtpInterface)
- **FTP Consumer** for file transfer processing
#end
#if($interfaces.contains("AWSS3"))
- **AWS S3 Consumer** for cloud storage events
#end
#if($interfaces.contains("NETTY"))
- **Netty** for low-level TCP/UDP communication
#end
#if($interfaces.contains("EMAIL"))
- **Email Consumer** for incoming mail processing
#end
#if($interfaces.contains("SCHEDULAR"))
- **Scheduler** for time-based job execution
#end
#if($interfaces.contains("CACHE"))
- **Cache Interface** for cached data access
#end
#if($interfaces.contains("SQL"))
- **SQL Consumer** for event sourcing with SQL queries
#end
#if($interfaces.contains("JPA"))
- **JPA Consumer** for entity-based data access
#end
#if($interfaces.contains("MCP"))
- **MCP Tools** for AI agent integration (Model Context Protocol)
#end

$h3 Backends (Producers)
#if($backends.contains("REST"))
- **REST Backend** for external API integration
#end
#if($backends.contains("GRPC"))
- **gRPC Backend** for high-performance service calls
#end
#if($backends.contains("GRAPHQL"))
- **GraphQL Backend** for flexible data queries
#end
#if($backends.contains("SOAP"))
- **SOAP Backend** for enterprise service integration
#end
#if($backends.contains("KAFKA"))
- **Kafka Producer** for event publishing
#end
#if($backends.contains("JMS"))
- **JMS Producer** with Apache Artemis
#end
#if($backends.contains("AMQP"))
- **AMQP Producer** with Qpid
#end
#if($backends.contains("MQTT"))
- **MQTT Producer** for IoT messaging
#end
#if($backends.contains("RABBITMQ"))
- **RabbitMQ Producer** for message publishing
#end
#if($backends.contains("AWSSQS"))
- **AWS SQS Producer** for cloud messaging
#end
#if($backends.contains("AWSSNS"))
- **AWS SNS Producer** for pub/sub notifications
#end
#if($backends.contains("WEBSOCKET"))
- **WebSocket Backend** for real-time communication
#end
#if($backends.contains("SSE"))
- **SSE Backend** for event streaming
#end
#if($backends.contains("FILE"))
- **File Backend** for file output
#end
#if($hasFtpBackend)
- **FTP Backend** for file transfer
#end
#if($backends.contains("AWSS3"))
- **AWS S3 Backend** for cloud storage
#end
#if($backends.contains("NETTY"))
- **Netty Backend** for TCP/UDP communication
#end
#if($backends.contains("EMAIL"))
- **Email Backend** for sending emails
#end
#if($backends.contains("SQL"))
- **SQL Backend** for database queries
#end
#if($backends.contains("JPA"))
- **JPA Backend** with Hibernate ORM
#end
#if($backends.contains("CASSANDRA"))
- **Cassandra Backend** for NoSQL persistence
#end
#if($backends.contains("MONGODB"))
- **MongoDB Backend** for document storage
#end
#if($backends.contains("AWSDYNAMODB"))
- **AWS DynamoDB Backend** for NoSQL persistence
#end
#if($backends.contains("CACHE"))
- **Cache Backend** for caching layer
#end
#if($backends.contains("MOCK"))
- **Mock Backend** for development and testing
#end
#if($backends.contains("MCP"))
- **MCP Backend** for AI tool calls
#end
#if($backends.contains("LANGCHAIN4JAGENT"))
- **LangChain4j Agent Backend** for AI/LLM chat, tool-calling, and RAG
#end
#if($backends.contains("LANGCHAIN4JEMBEDDING"))
- **LangChain4j Embedding Backend** for vector embeddings and similarity search
#end

$h3 Additional Features
#if($interfacesDetails.contains("OAUTH"))
- **OAuth2/JWT Security** with role and scope validation
#end
#if($interfacesDetails.contains("JSON") && $interfacesDetails.contains("XML"))
- **Multi-format** support (JSON, XML)
#end
#if($interfacesDetails.contains("PROTO"))
- **Protocol Buffers** support
#end
#if($interfacesDetails.contains("AVRO"))
- **Apache Avro** support
#end
- **CamelBee Observability** — Built-in route topology UI, debugger, and metrics
- **MapStruct Mapping** — Type-safe object transformations
- **Native Executable** support (GraalVM)
- **Production-Ready** — Health checks, Prometheus metrics, Docker, Kubernetes

$h2 Dependency Management

This microservice inherits from the [CamelBee parent POM](https://github.com/camelbee/camelbee/blob/main/parent/pom.xml) which provides centralized dependency management. All dependency versions are pre-configured, tested, and maintained by CamelBee — no manual version alignment required.

**Benefits:**

- **Zero version conflicts** — All dependencies are tested together for compatibility
- **Simplified pom.xml** — No need to specify versions for common dependencies
- **Easy upgrades** — Update the parent version to get all dependency updates
- **Framework-specific BOMs** — Optimized for Quarkus or Spring Boot

**Dependency Hierarchy:**
```
camelbee/
├── parent/pom.xml                    # Build plugins, quality tools, common config
├── dependencies/pom.xml              # Shared dependencies across frameworks
└── dependencies/quarkus/pom.xml      # Quarkus-specific dependencies & BOM
```

| Module | Purpose | Source |
|--------|---------|--------|
| **Parent POM** | Build plugins, quality tools, compiler settings | [parent/pom.xml](https://github.com/camelbee/camelbee/blob/main/parent/pom.xml) |
| **Dependencies** | Common dependencies shared across frameworks | [dependencies/pom.xml](https://github.com/camelbee/camelbee/blob/main/dependencies/pom.xml) |
| **Quarkus Dependencies** | Quarkus BOM, Camel Quarkus extensions | [dependencies/quarkus/pom.xml](https://github.com/camelbee/camelbee/blob/main/dependencies/quarkus/pom.xml) |

**Pre-configured Dependencies Include:**

- Apache Camel components
- Quarkus extensions
- Testing libraries (JUnit, TestContainers, WireMock)
- Serialization (Jackson, JAXB, Protobuf, Avro)
- Database drivers and ORM
- Messaging clients (Kafka, JMS, AMQP, etc.)
- Observability (Micrometer, OpenTelemetry)

**Your pom.xml Stays Clean:**
```xml
<!-- No version needed - managed by parent -->
<dependency>
  <groupId>org.wiremock</groupId>
  <artifactId>wiremock</artifactId>
</dependency>
```

> **Tip:** To check which versions are being used, run:
> ```bash
> ./mvnw dependency:tree
> ```

$h2 Quick Start

$h3 Prerequisites

- Java 21+
- Maven 3.9+ (or use the included Maven wrapper)
- Docker (optional, for running dependencies)
- GraalVM 25 (optional, for native builds; not needed when you build in a container)

$h3 Save the baseline (do this first)

**Strongly recommended — do this before making any changes to the generated code.**

The project as generated by CamelBee is a complete, fully working microservice (all tests pass, all dependencies are correct). Commit it to git **as-is** and tag the commit so you always have a ground-truth reference to diff against when something breaks later:

```bash
git init
git add -A
git commit -m "chore: initial camelbee scaffold"
git tag -f camelbee-baseline
```

The `camelbee-baseline` tag survives any number of subsequent commits, so months later you can still answer questions like:

| Situation | Command |
|---|---|
| "This test used to pass — what did I change?" | `git diff camelbee-baseline -- src/integration-test/...` |
| "What did the original producer route look like?" | `git show camelbee-baseline:src/main/java/.../producer/.../XyzProducerRoute.java` |
| "Which files have I touched since generation?" | `git diff --stat camelbee-baseline` |
| "Did I break the Docker compose healthchecks?" | `git diff camelbee-baseline -- src/integration-test/resources/compose-backends.yml` |

Do **not** delete this tag. It is the single highest-leverage debugging tool in this repository — any divergence between a broken file and its baseline version is almost certainly the cause.

$h3 Run

#if($hasAnyTestContainerDockerService)
**1. Start backend dependencies**

For local development, start the required backend services:

```bash
docker compose -f src/integration-test/resources/compose-backends.yml up -d
```

**2. Start the application**

```bash
chmod +x mvnw    # first time only
./mvnw quarkus:dev
```
#else
```bash
chmod +x mvnw    # first time only
./mvnw quarkus:dev
```
#end

> **Application:** http://localhost:8080
> **Dev UI:** http://localhost:8080/q/dev/

**Route Visualization with CamelBee UI**

The CamelBee React UI is embedded in the microservice and available at:

> **CamelBee UI:** http://localhost:8080/camelbee/index.html

1. Start your microservice locally
2. Open http://localhost:8080/camelbee/index.html in your browser
3. Click **Debugger** to trace message flows or **Metrics** to view route performance statistics

> **Started with `docker compose up`? No login.** `docker-compose.yml` — the local debug stack —
> sets `CAMELBEE_AUTH_ENABLED=false`, so the UI opens straight up.
>
> **Running the app on the host? It will ask for a password, and it is not in `application.yml`.**
> The UI and its REST API are protected by default there, and no default credential ships with the
> project — a password published in a README protects nobody. With none configured the application
> **generates one at every start** and writes it to its own log:
>
> ```text
> WARN  CamelBee UI is protected. Generated password for user 'camelbee': f1d4a6a2-4478-49a9-90e7-…
> ```
>
> The user is `camelbee`; read the password from the application's console, or pin your own with
> `export CAMELBEE_PASSWORD=my-local-secret`. See [CamelBee UI login](#camelbee-ui-login) for the
> full property list and why the two defaults differ.

#if($hasAnyTestContainerDockerService)
**Backend Services (src/integration-test/resources/compose-backends.yml)**

The `compose-backends.yml` provides all required infrastructure for local development:

| Service | Port | Purpose |
|---------|------|---------|
#if($interfacesDetails.contains("OAUTH") || $backendsDetails.contains("OAUTH"))
| Keycloak | 8085 | OAuth2/JWT authentication |
#end
#if($backends.contains("REST") || $backends.contains("SOAP") || $backends.contains("GRPC"))
| WireMock | 8091 | Mock backend services |
#end
#if($interfacesDetails.contains("POSTGRESQL") || $backendsDetails.contains("POSTGRESQL"))
| PostgreSQL | 5432 | Database |
#end
#if($interfacesDetails.contains("MYSQL") || $backendsDetails.contains("MYSQL"))
| MySQL | 3307 | Database |
#end
#if($interfacesDetails.contains("MARIADB") || $backendsDetails.contains("MARIADB"))
| MariaDB | 3306 | Database |
#end
#if($interfacesDetails.contains("ORACLE") || $backendsDetails.contains("ORACLE"))
| Oracle | 1521 | Database |
#end
#if($interfacesDetails.contains("MSSQL") || $backendsDetails.contains("MSSQL"))
| SQL Server | 1433 | Database |
#end
#if($interfacesDetails.contains("DB2") || $backendsDetails.contains("DB2"))
| DB2 | 50000 | Database |
#end
#if($interfaces.contains("KAFKA") || $backends.contains("KAFKA"))
| Kafka | 9092 | Event streaming |
#end
#if($interfaces.contains("JMS") || $backends.contains("JMS"))
| Artemis | 61616 | JMS messaging |
#end
#if($interfaces.contains("AMQP") || $backends.contains("AMQP"))
| Qpid | 5672 | AMQP messaging |
#end
#if($interfaces.contains("RABBITMQ") || $backends.contains("RABBITMQ"))
| RabbitMQ | 5674, 15672 | Message queue |
#end
#if($interfaces.contains("MQTT") || $backends.contains("MQTT"))
| Mosquitto | 1883 | MQTT broker |
#end
#if($interfaces.contains("MONGODB") || $backends.contains("MONGODB"))
| MongoDB | 27017 | Document database |
#end
#if($interfaces.contains("EMAIL") || $backends.contains("EMAIL"))
| Inbucket | 2500, 9000 | Email testing |
#end
#if($interfaces.contains("AWSS3") || $backends.contains("AWSS3") || $interfaces.contains("AWSSQS") || $backends.contains("AWSSQS") || $interfaces.contains("AWSSNS") || $backends.contains("AWSSNS"))
| LocalStack | 4566 | AWS services (S3, SQS, SNS) |
#end

> **Note:** For integration tests, TestContainers automatically manages these services. Manual startup is only needed for local development.

**Stop backends when done**

```bash
docker compose -f src/integration-test/resources/compose-backends.yml down
```
#end

$h3 Verify

```bash
curl http://localhost:8080/health
```

$h2 CamelBee Observability

This microservice comes with built-in observability features provided by [CamelBee](https://camelbee.io). All backend calls are automatically logged and traced without requiring additional logging statements in your code.

**Automatic Configuration:**

Every route is automatically configured with error handling and observability:
```java
@Override
public void configure() throws Exception {
    camelBeeRouteConfigurer.configureRoute(this);            // Enables tracing, MDC logging, stream caching
    errorHandler(genericExceptionHandler.appErrorHandler()); // Global error handling
    
    // Your route definition...
}
```

**Features:**

| Feature | Description | Source |
|---------|-------------|--------|
| **Event Notifier** | Automatically captures exchange events (created, completed, failed) across all routes | [CamelBeeEventNotifierConfigurer](https://github.com/camelbee/camelbee/blob/main/core/quarkus-core/src/main/java/org/camelbee/config/CamelBeeEventNotifierConfigurer.java) |
| **Route Configurer** | Configures stream caching, MDC logging, and CamelBeeUnitOfWork for all routes | [CamelBeeRouteConfigurer](https://github.com/camelbee/camelbee/blob/main/core/quarkus-core/src/main/java/org/camelbee/config/CamelBeeRouteConfigurer.java) |
| **Tracer** | Intercepts and caches request/response messages for all Camel components | |
| **Global Error Handler** | Centralized exception handling with consistent error responses | |

**Configuration (`application.yaml`):**
```yaml
camelbee:
  # Registers CamelBee event notifier to the Camel context
  notifier-enabled: true
  
  # Configures stream caching, MDC logging and CamelBeeUnitOfWork for routes
  route-configurer-enabled: true
  
  # Allows CamelBee UI to fetch the Camel Context topology
  context-enabled: true
  
  # Intercepts/traces request and responses of all camel components
  tracer-enabled: true
  
  # Maximum idle time before deactivating message tracing (ms)
  tracer-max-idle-time: 60000
  
  # Maximum number of traced messages to cache
  tracer-max-messages-count: 10000

  # Maximum characters kept of each traced or logged body, cut after masking (0 keeps it whole)
  tracer-max-body-length: 100000

  # Maximum memory for all traced messages together (0 = no limit)
  tracer-max-total-size: 50MB
  
  # Logs messages exchanged between endpoints
  logging-enabled: true
```

**What Gets Logged Automatically:**

- All incoming requests (REST, gRPC, GraphQL, SOAP, messaging, etc.)
- All outgoing backend calls (REST, database, messaging, etc.)
- Exchange metadata (headers, properties, timestamps)
- Error details with full stack traces
- Route execution flow and timing

**Visualize with CamelBee UI:**

When `tracer-enabled: true`, you can visualize live message flows at the built-in CamelBee UI:

1. Start your microservice locally
2. Open http://localhost:8080/camelbee/index.html
3. If a login is asked for (host-run app — the compose stack has it disabled), use `camelbee` plus the password from the startup log — see [CamelBee UI login](#camelbee-ui-login)
4. Click **Debugger** to trace message flows in real-time
5. Click **Metrics** to view route performance statistics

> **Tip:** For production, consider setting `tracer-enabled: false` and `logging-enabled: false` to reduce overhead, while keeping `notifier-enabled: true` for metrics collection.

**Disabling Observability:**

To disable specific features, update `application.yaml`:
```yaml
camelbee:
  notifier-enabled: false      # Disable event notifications
  tracer-enabled: false        # Disable message tracing
  logging-enabled: false       # Disable automatic logging
```

$h3 CamelBee UI login

The CamelBee UI at `/camelbee/index.html` and every REST endpoint under `/camelbee` **require a
login** by default. That is not decoration: the API is not read-only. `POST
/camelbee/tracer/status` switches tracing **on**, so without a gate a caller does not have to wait
for someone else to start a session before reading your message bodies.

$h4 Two defaults, on purpose

| Where | Auth | Why |
|---|---|---|
| `application.yml` | **on** | This is the file that ships. Everything built or deployed from this project is gated. |
| `docker-compose.yml`#if($framework.equals("QUARKUS")) + `docker-compose-native.yml`#end | **off** | The local debug stack. It already runs on dev credentials against test doubles and is not a deployment artifact, so the UI opens with no login and debugging stays a single command. |

The split exists so that the convenient thing on your laptop is not also the thing that reaches
production. **Do not move `auth-enabled: false` into `application.yml`** — that value would be
committed and would disable the gate in every environment built from this repository. To run the
host-launched app without a login for one session, pass `-Dcamelbee.auth-enabled=false` or export
`CAMELBEE_AUTH_ENABLED=false` in that shell instead.

To exercise the real login against the compose stack:

```bash
CAMELBEE_AUTH_ENABLED=true CAMELBEE_PASSWORD=my-secret docker compose up -d
```

$h4 There is no default password — one is generated and logged

`application.yml` deliberately leaves `camelbee.password` unset. A published default
(`camelbee/camelbee` in a README) protects nobody, because the value is in the documentation, while
looking as though it does. With none configured the application generates a password **at every
start** and writes it to its own log:

```text
WARN  CamelBee UI is protected. Generated password for user 'camelbee': f1d4a6a2-4478-49a9-90e7-…
WARN  Set camelbee.password (or CAMELBEE_PASSWORD) to use your own. Note that each replica
      generates its own, so a multi-instance deployment must configure one.
```

**On Quarkus the line appears on first use, not at startup.** The auth bean is created lazily, so
nothing is logged until something touches a `/camelbee` endpoint. Poke the unauthenticated status
endpoint first, then read the log:

```bash
curl -s http://localhost:8080/camelbee/auth/status     # {"authEnabled":true} — also forces the log line

# Dockerized stack (docker compose up)
docker compose logs ${artifactId} 2>&1 | grep "Generated password"

# Host-run application — it is on the console; or, if you redirect to a file:
grep "Generated password" app.log
```

Simply opening the UI in a browser has the same effect, so if you already tried to log in, the
password is in the log by now.

$h4 Or pin your own

A generated password changes on every restart. To keep one across restarts, export it before
starting — `docker-compose.yml` already passes `CAMELBEE_PASSWORD` through to the container, so no
file needs editing:

```bash
export CAMELBEE_PASSWORD=my-local-secret
docker compose up -d --force-recreate ${artifactId}
```

**Do not hard-code a password into `application.yml`.** It would be committed, and would then be the
credential for every environment built from this repository. Keep it in the environment, or in a
secret manager.

$h4 Properties

| Property | Environment variable | Default | Meaning |
|---|---|---|---|
| `camelbee.auth-enabled` | `CAMELBEE_AUTH_ENABLED` | `true` | Require a login. `false` logs a warning at startup and leaves the UI and API open to anything that can reach the port. |
| `camelbee.username` | `CAMELBEE_USERNAME` | `camelbee` | The login name. Not a secret. |
| `camelbee.password` | `CAMELBEE_PASSWORD` | *(generated)* | Unset means generated per start and written to the log. |
| `camelbee.session-timeout` | `CAMELBEE_SESSION_TIMEOUT` | `120000` (2 min) | Idle window in ms. Every request re-issues the token, so an active session never expires and an abandoned tab does. |

$h4 Worth knowing before you deploy this

- **A multi-replica deployment must configure a password.** Each replica would otherwise generate its
  own, and the UI polls every couple of seconds — the moment a poll lands on a different pod, the
  token is unrecognised and you are logged out at random. #if($showKubernetes)`k8s/secret.yaml` carries an empty
  `CAMELBEE_PASSWORD` key for exactly this.#end

- **One shared credential is a gate, not an identity.** No per-user audit, no revocation before the
  token expires. That is the right weight for a debugging tool. If you need SSO or an audit trail,
  set `camelbee.auth-enabled=false` and put your own framework security in front of `/camelbee/**`.
- **Use TLS.** The login carries the password and every later request carries a bearer token; both
  are readable in transit over plain HTTP.
- **The UI shell loads without a token** — a browser has to load the application before it can show a
  login form. Every byte of *data* is behind the guard.
- **Still keep `/camelbee` off the public edge.** The login is a second line of defence, not a reason
  to publish a debugging interface. Deny `/camelbee` and `/camelbee/**` at any public ingress and
  reach it over an internal address or a port-forward.
- **To remove the endpoints entirely** in an environment that has no business exposing them, set
  `camelbee.context-enabled=false` (or leave the CamelBee dependency out of the production build).

$h3 Debugging and reviewing with an AI agent

An AI agent such as Claude Code can use the CamelBee debugger of this service. It explains the service to you step by
step, leads you through a review of the code, and finds out why a request failed. Only for development and test: what the
agent reads goes to the company behind its AI model.

#if($showSlashCommands || $showCodex)
Start your agent in the folder of this project and type:

| Agent | Type | The first time |
|---|---|---|
#if($showClaude)
| Claude Code | `/cb-connect` | type `/mcp` and choose **Reconnect** for `camelbee-debugger`, if it asks you to |
#end
#if($showOpencode)
| OpenCode | `/cb-connect` | start `opencode` again when the service runs |
#end
#if($showCodex)
| Codex | `${symbol_dollar}cb-connect` | trust the folder, and start `codex` again when the service runs |
#end
#if($showCursor)
| Cursor | `/cb-connect` | start Cursor from a terminal that has your token; the agent tells you how |
#end

It starts the service with Docker, connects itself, and gives you the login of the UI. Then open
http://localhost:8080/camelbee/index.html and click **Chat**, **Tutorial** or **Review**. Claude Code answers in the chat by
itself; tell another agent "listen to CamelBee" first.

The token and the password are in `.camelbee/agent.env` and `.camelbee/token`. Git ignores these files; don't share them.

**With another agent,** or without the skill:
#end

```bash
export CAMELBEE_MCP_TOKEN=${symbol_dollar}(openssl rand -hex 24)
export CAMELBEE_AUTH_ENABLED=true CAMELBEE_PASSWORD=my-local-secret
export CAMELBEE_MCP_ENABLED=true CAMELBEE_CODE_ENABLED=true
docker compose up -d --build
```

Then connect your agent to the MCP server `http://localhost:8080/camelbee/mcp`, with the header
`Authorization: Bearer <your token>`. Set `CAMELBEE_MCP_TRIGGER_ENABLED=true` too when it may send test messages to your
routes. Everything about it is in the
[CamelBee README](https://github.com/camelbee/camelbee${symbol_pound}debugging-with-an-ai-agent).

#if($showAnyAI)
$h2 AI Assistant Integration

This project ships pre-configured integration for the AI coding assistant(s) selected at generation time. **You do not need to read or learn any of these files to work with the project** — just prompt your AI normally ("add a Kafka consumer", "write tests for this route"), and the AI will pull in the right context automatically. The sections below are for discoverability only.

$h3 Supported AI tools (what this project ships)

| Tool | Root instructions | Path-scoped rules | Slash commands | MCP config |
|---|---|---|---|---|
#if($showClaude)
| [Claude Code](https://claude.com/claude-code) | `CLAUDE.md` | `.claude/rules/*.md` | `.claude/skills/*/SKILL.md` | `.mcp.json` |
#end
#if($showCursor)
| [Cursor](https://cursor.sh) | `AGENTS.md` | `.cursor/rules/*.mdc` | — | `.cursor/mcp.json` |
#end
#if($showOpencode)
| [OpenCode](https://opencode.ai) | `AGENTS.md` | — | `.opencode/command/*.md` | `opencode.json` |
#end
#if($showCodex)
| [Codex CLI](https://github.com/openai/codex) | `AGENTS.md` | — | `.agents/skills/cb-connect` | `.codex/config.toml` |
#end
#if($showCopilot)
| [GitHub Copilot](https://github.com/features/copilot) | `.github/copilot-instructions.md` | — | — | — |
#end

#if($showClaude && ($showCursor || $showOpencode))
Same content everywhere — Cursor and OpenCode files are auto-generated at project-generation time from the Claude source of truth, so there's no drift.
#end

#if($showSlashCommands)
## Name every tool that actually reads these files. $showSlashCommands is true when ANY of
## claude/cursor/opencode ships, so a hard-coded claude/opencode parenthetical renders "()" for
## a cursor-only generation - build the list instead of enumerating the combinations.
#set( $slashTools = [] )
#if($showClaude)#set( $slashToolsAdded = $slashTools.add("Claude Code") )#end
#if($showCursor)#set( $slashToolsAdded = $slashTools.add("Cursor") )#end
#if($showOpencode)#set( $slashToolsAdded = $slashTools.add("OpenCode") )#end
$h3 Optional slash commands (#foreach( $slashTool in $slashTools )$slashTool#if( $foreach.hasNext ) + #end#end)

Shortcuts you can invoke for common tasks. Not required — regular prompting works fine — but they give more deterministic results:

| Command | What it does |
|---|---|
| `/cb-add-interface <TECH>` | Scaffold a new consumer interface via the CamelBee MCP server |
| `/cb-add-backend <TECH>` | Scaffold a new producer backend via the CamelBee MCP server |
| `/cb-add-operation <name>` | Add a new operation beyond the default CRUD set (CRO, LSO, GEO, REO, UPO, DEO, CRB) |
| `/cb-run-tests [level]` | Run unit, integration, black-box, or load tests |
| `/cb-coverage [level]` | Generate + display JaCoCo coverage report |
| `/cb-review [file]` | Review code for CamelBee anti-patterns and missing tests |
| `/cb-debug [interface]` | Trigger a request and verify flow in the CamelBee debugger UI |
| `/cb-connect [tutorial\|review]` | Start the service and connect your AI agent to the CamelBee UI, for chat, a tutorial or a guided review |
| `/cb-load-test [protocol]` | Run k6 load tests from `docs/k6/` against the running service |
| `/cb-native-build` | Build + run the Quarkus native image; troubleshoot common failures |
#if($backendsDetails.contains("POSTGRESQL") || $backendsDetails.contains("MYSQL") || $backendsDetails.contains("ORACLE") || $backendsDetails.contains("MSSQL") || $backendsDetails.contains("MARIADB") || $backendsDetails.contains("DB2") || $interfacesDetails.contains("POSTGRESQL") || $interfacesDetails.contains("MYSQL") || $interfacesDetails.contains("ORACLE") || $interfacesDetails.contains("MSSQL") || $interfacesDetails.contains("MARIADB") || $interfacesDetails.contains("DB2"))
| `/cb-add-migration <description>` | Add a new Flyway migration across every active DB vendor directory |
#end
#end

#if($showPathScopedRules)
$h3 Path-scoped rules (loaded automatically when you edit matching files)

These load silently when the AI reads or edits a matching file — you don't invoke them. They bring CamelBee-specific conventions into the AI's context:

- **`route-architecture`** — 3-layer architecture, model tiers, error handling, protocol patterns
- **`camel-dsl-patterns`** — Camel DSL code examples per technology, marshaling, content negotiation
- **`test-patterns`** — Unit/integration/black-box test patterns, credential alignment matrix
- **`build-plugins`** — Maven code generation pipeline
- **`observability-patterns`** — CamelBee tracer, debugger UI, MDC correlation, logging, error framework
- **`security-patterns`** — OAuth2/JWT, Keycloak, JWKS caching, role/scope checks
#if($backendsDetails.contains("POSTGRESQL") || $backendsDetails.contains("MYSQL") || $backendsDetails.contains("ORACLE") || $backendsDetails.contains("MSSQL") || $backendsDetails.contains("MARIADB") || $backendsDetails.contains("DB2") || $interfaces.contains("CASSANDRA") || $interfaces.contains("MONGODB") || $interfaces.contains("AWSDYNAMODB") || $backends.contains("CASSANDRA") || $backends.contains("MONGODB") || $backends.contains("AWSDYNAMODB"))
- **`db-migration-patterns`** — Flyway migrations, per-vendor quirks, DataSeeder reset scripts
#end
#end

#if($showSubagents)
$h3 Claude Code subagents

- **`code-reviewer`** — independent code review using a different model for perspective
- **`test-writer`** — fills missing tests (unit + integration + black-box) for existing code, following the project's existing patterns

Invoked automatically by the main AI when it decides to delegate, or explicitly: "use the test-writer agent to cover this route."
#end

$h3 Filtering AI files

Generated with `-DaiTools=${aiTools}`. Re-generate with a different value to change the mix — accepted: `all`, `none`, or any comma-separated subset of `claude,cursor,codex,opencode,copilot`.
#end


$h2 Making This Your Service

This project ships an **Order / Purchase** reference domain so every route, test and script works
out of the box. Turning it into your own service is a rename **plus** a field/operation change —
never a rewrite. Every file keeps its existing mechanism: the `rest().openApi()` spec binding, the
MapStruct mappers, the multi-format choice routes.

$h3 Do it first, and in this order

1. **Tag the pristine generation** — `git init && git add -A && git commit -m "Initial CamelBee generation" && git tag camelbee-baseline`. This is what you diff against later to prove a file was renamed rather than rewritten, and what you recover from if something goes wrong.
2. **Confirm the untouched generation is green** — `./mvnw test`, then the integration and black-box levels. Never start on a broken tree.
3. **Count the tests you must preserve** — `find src/test src/integration-test src/black-box-test -name "*Test.java" | wc -l`. The transformation renames tests; it never deletes them. When you finish, each level's count must be equal or higher and all three must pass.
4. **Specs first**, then `./mvnw generate-sources` — the Java models are generated from `src/main/resources/**` (OpenAPI, XSD, `.proto`, `.avsc`, WSDL). Editing generated Java instead of the spec is undone by the next build.
5. **Then work outward** — domain models, hand-written `model/api/*` and `model/infra/*`, mappers, routes and route ids, test-data producers, fixtures, init scripts, config.
6. **Reshape as you go** — your domain is not Order with a new name. Change fields, operations, validation rules and error codes to what your design actually calls for, at the same time as the rename.

Sanity check at any point: `git diff camelbee-baseline -- <file>` should read as a rename, not a rewrite.

$h3 Reference-domain residue

Leftovers named after Order/Purchase **compile and pass every test**, so nothing in the build will
find them for you:

```bash
grep -rin --exclude-dir=target --exclude-dir=.git "order\|purchase" src pom.xml docker-compose.yml docs
```

If your own domain contains "order" or "purchase" that grep cannot separate old from new — use
`git diff --stat camelbee-baseline` instead: any file **unchanged** since the baseline is
untransformed reference code.

These are the places where a leftover changes behaviour without failing anything:

| Location | Why it is silent |
|---|---|
#if($interfacesDetails.contains("XML") || $interfacesDetails.contains("CSVX") || $backendsDetails.contains("XML"))
| `pom.xml` Maven Replacer executions | Each XML root class has a cleanup/add pair hard-coding the generated path and the token (`public class Order`, `@XmlRootElement(name = "order")`). A miss leaves XML marshaling emitting the **old element names** — valid XML, wrong contract |
#end
#if($backends.contains("JMS") || $interfaces.contains("JMS"))
| `docker/artemis/broker.xml` | Queue definitions are named per operation. Miss one and the consumer listens on a queue nobody declared — no error, just no messages |
#end
#if($backends.contains("AMQP") || $interfaces.contains("AMQP"))
| `docker/qpid/default.json` | Same shape as Artemis — undeclared queue, silent no-op |
#end
#if($backends.contains("AWSDYNAMODB") || $backends.contains("AWSSQS") || $backends.contains("AWSSNS") || $backends.contains("AWSS3") || $interfaces.contains("AWSDYNAMODB") || $interfaces.contains("AWSSQS") || $interfaces.contains("AWSS3"))
| `docker/localstack/init-aws.sh` | Creates SQS queues, SNS topics, S3 buckets and DynamoDB tables by name; a rename that does not match `application.yml` fails only at runtime |
#end
| WireMock `__files/` bodies | The `mappings/*.json` filenames are easy to spot; the **response bodies** they serve are not. A stale body returns old-domain JSON that the mapper parses into mostly-null fields |
| Binary fixtures (`.pb` / `.avro`) | Cannot be hand-edited — regenerate them by running `utils/testdata/MultiFormatTestDataGenerator` after the domain producers change. Editing the `.json` sidecar does **not** change the binary the test sends |
| `constants/Constants.java` | The constant *name* and its *string value* are separate renames; renaming only the identifier leaves the old literal on the wire |
| `config/` classes | Collection and table names embedded in `MongoConfig`, `DataSourceConfig` and friends |
#if($framework.equals("QUARKUS"))
| `config/ReflectionConfig.java` | A stale class-name string compiles and passes every JVM test, then fails the **native image at runtime** |
#end
| `application.yml` | Kafka topic, queue and table properties containing the old nouns |
| `@ToString` on the new domain classes | The CamelBee tracer renders message bodies through it — lose it and the debugger UI shows object hashes instead of content |
| `docs/k6`, `docs/postman`, `docs/soap`, `docs/uml` | Never executed by the suite, so they rot without any signal |

## ═══════════════════════════════════════════════════════════════════
## REST INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("REST"))

$h2 REST API Reference

**Base URL:** `http://localhost:8080/camelbee-service/orders`

**OpenAPI Spec:** `src/main/resources/openapi/order-api.yaml`

**Rest Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/rest/RestConsumerRoute.java`

#if($interfaceRestDetails.contains("OAUTH"))
**Authentication:** Bearer token (JWT)

```bash
Authorization: Bearer <your-token>
```
#end

$h3 Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
#if($interfaceRestOperations.contains("CRO"))
| POST | `/` | Create a new order |
#end
#if($interfaceRestOperations.contains("CRB"))
| POST | `/batch` | Create multiple orders |
#end
#if($interfaceRestOperations.contains("GEO"))
| GET | `/{id}` | Get order by ID |
#end
#if($interfaceRestOperations.contains("LSO"))
| GET | `/` | List all orders |
#end
#if($interfaceRestOperations.contains("UPO"))
| PATCH | `/{id}` | Partial update |
#end
#if($interfaceRestOperations.contains("REO"))
| PUT | `/{id}` | Full replacement |
#end
#if($interfaceRestOperations.contains("DEO"))
| DELETE | `/{id}` | Delete order |
#end

$h3 Content Types

| Format | Content-Type |
|--------|--------------|
#if($interfaceRestDetails.contains("JSON"))
| JSON | `application/json` |
#end
#if($interfaceRestDetails.contains("XML"))
| XML | `application/xml` |
#end
#if($interfaceRestDetails.contains("PROTO"))
| Protobuf | `application/x-protobuf` |
#end
#if($interfaceRestDetails.contains("AVRO"))
| Avro | `application/avro` |
#end

$h3 Example Request

#if($interfaceRestOperations.contains("CRO") && $interfaceRestDetails.contains("JSON"))
```bash
#if($interfaceRestDetails.contains("OAUTH"))
TOKEN="your-jwt-token"

#end
curl -X POST http://localhost:8080/camelbee-service/orders \
  -H "Content-Type: application/json" \
#if($interfaceRestDetails.contains("OAUTH"))
  -H "Authorization: Bearer $TOKEN" \
#end
  -d '{"salesChannel": "ONLINE", "status": "Pending", "items": [{"productId": "1000", "productName": "Product1000", "quantity": 1, "price": 10.2}]}'
```
#elseif($interfaceRestOperations.contains("LSO") || $interfaceRestOperations.contains("GEO"))
```bash
#if($interfaceRestDetails.contains("OAUTH"))
TOKEN="your-jwt-token"

#end
#if($interfaceRestOperations.contains("LSO"))
curl "http://localhost:8080/camelbee-service/orders?salesChannel=ONLINE"#if($interfaceRestDetails.contains("OAUTH")) -H "Authorization: Bearer $TOKEN"#end

#else
curl http://localhost:8080/camelbee-service/orders/1#if($interfaceRestDetails.contains("OAUTH")) -H "Authorization: Bearer $TOKEN"#end

#end
```
#else
Ready-made requests for each operation and format are in `src/integration-test/resources/data/inttest/api`.
#end

$h3 Error Codes

| Code | Description |
|------|-------------|
| 400 | Bad Request - Invalid input |
| 401 | Unauthorized - Missing or invalid token |
| 404 | Not Found - Resource doesn't exist |
| 500 | Internal Server Error |

#end
## ═══════════════════════════════════════════════════════════════════
## GRPC INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("GRPC"))

$h2 gRPC Reference

**Port:** `8199` (configurable via `camelbee.grpc-server.port`)

**Proto File:** `src/main/resources/grpc/order-service.proto`

**gRPC Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/grpc/GrpcConsumerRoute.java`

$h3 Available Operations

| Operation | Description |
|-----------|-------------|
#if($interfaceGrpcOperations.contains("CRO"))
| `CreateOrder` | Create a new order |
#end
#if($interfaceGrpcOperations.contains("CRB"))
| `CreateOrdersBatch` | Create multiple orders |
#end
#if($interfaceGrpcOperations.contains("GEO"))
| `GetOrder` | Get order by ID |
#end
#if($interfaceGrpcOperations.contains("LSO"))
| `ListOrders` | List all orders |
#end
#if($interfaceGrpcOperations.contains("UPO"))
| `UpdateOrder` | Partial update |
#end
#if($interfaceGrpcOperations.contains("REO"))
| `ReplaceOrder` | Full replacement |
#end
#if($interfaceGrpcOperations.contains("DEO"))
| `DeleteOrder` | Delete order |
#end

$h3 Test with grpcurl

```bash
# List services
grpcurl -plaintext localhost:8199 list

# Create order
grpcurl -plaintext -d '{"id": "ORD-001"}' \
  localhost:8199 ${package}.OrderService/CreateOrder
```

#end
## ═══════════════════════════════════════════════════════════════════
## GRAPHQL INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("GRAPHQL"))

$h2 GraphQL Reference

**Endpoint:** `http://localhost:8080/graphql`

**GraphQL Schema:** `src/main/resources/graphql/order-service.graphqls`

**GraphiQL Playground:** `http://localhost:8080/q/graphql-ui`

**GraphQL Interface :** `src/main/java/${packagePath}/routes/consumer/graphql/GraphqlController.java`

**GraphQL Interface Route:** `src/main/java/${packagePath}/routes/consumer/graphql/GraphqlConsumerRoute.java`

$h3 Available Operations

**Queries:**
#if($interfaceGraphqlOperations.contains("GEO"))
- `getOrder(id: ID!): Order`
#end
#if($interfaceGraphqlOperations.contains("LSO"))
- `listOrders: [Order]`
#end

**Mutations:**
#if($interfaceGraphqlOperations.contains("CRO"))
- `createOrder(input: OrderInput!): Order`
#end
#if($interfaceGraphqlOperations.contains("CRB"))
- `createOrdersBatch(input: [OrderInput!]!): [Order]`
#end
#if($interfaceGraphqlOperations.contains("UPO"))
- `updateOrder(id: ID!, input: OrderInput!): Order`
#end
#if($interfaceGraphqlOperations.contains("REO"))
- `replaceOrder(id: ID!, input: OrderInput!): Order`
#end
#if($interfaceGraphqlOperations.contains("DEO"))
- `deleteOrder(id: ID!): Boolean`
#end

$h3 Example Query

```graphql
query {
  getOrder(id: "ORD-001") {
    id
    customerId
    status
  }
}
```

#end
## ═══════════════════════════════════════════════════════════════════
## SOAP INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("SOAP"))

$h2 SOAP Reference

**Endpoint:** `http://localhost:8080/soap/order-soap-service`

**WSDL:** `http://localhost:8080/soap/order-soap-service?wsdl`

**WSDL File:** `src/main/resources/wsdl/OrderService.wsdl`

**CXF Config:** `src/main/java/${packagePath}/config/SoapEndpointConfig.java`

**Soap Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/soap/SoapConsumerRoute.java`

$h3 Available Operations

| Operation | Description |
|-----------|-------------|
#if($interfaceSoapOperations.contains("CRO"))
| `createOrder` | Create a new order |
#end
#if($interfaceSoapOperations.contains("CRB"))
| `createOrdersBatch` | Create multiple orders |
#end
#if($interfaceSoapOperations.contains("GEO"))
| `getOrder` | Get order by ID |
#end
#if($interfaceSoapOperations.contains("LSO"))
| `listOrders` | List all orders |
#end
#if($interfaceSoapOperations.contains("UPO"))
| `updateOrder` | Partial update |
#end
#if($interfaceSoapOperations.contains("REO"))
| `replaceOrder` | Full replacement |
#end
#if($interfaceSoapOperations.contains("DEO"))
| `deleteOrder` | Delete order |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## KAFKA INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("KAFKA"))

$h2 Kafka Consumer Reference

**Broker:** `localhost:9092` (configurable via `KAFKA_URL`)

**Kafka Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/kafka/KafkaConsumerRoute.java`

$h3 Topics

| Topic | Operation |
|-------|-----------|
#if($interfaceKafkaOperations.contains("CRO"))
#if($interfaceKafkaDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-createorder-topic-json` | Create order (JSON) |
#end
#if($interfaceKafkaDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-createorder-topic-avro` | Create order (Avro) |
#end
#if($interfaceKafkaDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-createorder-topic-proto` | Create order (Protobuf) |
#end
#if($interfaceKafkaDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-createorder-topic-xml` | Create order (XML) |
#end
#end
#if($interfaceKafkaOperations.contains("CRB"))
#if($interfaceKafkaDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-createordersbatch-topic-json` | Create batch (JSON) |
#end
#if($interfaceKafkaDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-createordersbatch-topic-avro` | Create batch (Avro) |
#end
#if($interfaceKafkaDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-createordersbatch-topic-proto` | Create batch (Protobuf) |
#end
#if($interfaceKafkaDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-createordersbatch-topic-xml` | Create batch (XML) |
#end
#end
#if($interfaceKafkaOperations.contains("UPO"))
#if($interfaceKafkaDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-updateorder-topic-json` | Update order (JSON) |
#end
#if($interfaceKafkaDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-updateorder-topic-avro` | Update order (Avro) |
#end
#if($interfaceKafkaDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-updateorder-topic-proto` | Update order (Protobuf) |
#end
#if($interfaceKafkaDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-updateorder-topic-xml` | Update order (XML) |
#end
#end
#if($interfaceKafkaOperations.contains("REO"))
#if($interfaceKafkaDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-replaceorder-topic-json` | Replace order (JSON) |
#end
#if($interfaceKafkaDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-replaceorder-topic-avro` | Replace order (Avro) |
#end
#if($interfaceKafkaDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-replaceorder-topic-proto` | Replace order (Protobuf) |
#end
#if($interfaceKafkaDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-replaceorder-topic-xml` | Replace order (XML) |
#end
#end
#if($interfaceKafkaOperations.contains("DEO"))
#if($interfaceKafkaDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-deleteorder-topic-json` | Delete order (JSON) |
#end
#if($interfaceKafkaDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-deleteorder-topic-avro` | Delete order (Avro) |
#end
#if($interfaceKafkaDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-deleteorder-topic-proto` | Delete order (Protobuf) |
#end
#if($interfaceKafkaDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-deleteorder-topic-xml` | Delete order (XML) |
#end
#end

#end
## ═══════════════════════════════════════════════════════════════════
## JMS INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("JMS"))

$h2 JMS Reference

**Broker:** `tcp://localhost:61616` (configurable via `JMS_URL`)

**Jms Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/jms/JmsConsumerRoute.java`

$h3 Queues

| Queue | Operation |
|-------|-----------|
#if($interfaceJmsOperations.contains("CRO"))
#if($interfaceJmsDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-createorder-queue-json` | Create order (JSON) |
#end
#if($interfaceJmsDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-createorder-queue-avro` | Create order (Avro) |
#end
#if($interfaceJmsDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-createorder-queue-proto` | Create order (Protobuf) |
#end
#if($interfaceJmsDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-createorder-queue-xml` | Create order (XML) |
#end
#end
#if($interfaceJmsOperations.contains("CRB"))
#if($interfaceJmsDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-createordersbatch-queue-json` | Create batch (JSON) |
#end
#if($interfaceJmsDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-createordersbatch-queue-avro` | Create batch (Avro) |
#end
#if($interfaceJmsDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-createordersbatch-queue-proto` | Create batch (Protobuf) |
#end
#if($interfaceJmsDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-createordersbatch-queue-xml` | Create batch (XML) |
#end
#end
#if($interfaceJmsOperations.contains("UPO"))
#if($interfaceJmsDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-updateorder-queue-json` | Update order (JSON) |
#end
#if($interfaceJmsDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-updateorder-queue-avro` | Update order (Avro) |
#end
#if($interfaceJmsDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-updateorder-queue-proto` | Update order (Protobuf) |
#end
#if($interfaceJmsDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-updateorder-queue-xml` | Update order (XML) |
#end
#end
#if($interfaceJmsOperations.contains("REO"))
#if($interfaceJmsDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-replaceorder-queue-json` | Replace order (JSON) |
#end
#if($interfaceJmsDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-replaceorder-queue-avro` | Replace order (Avro) |
#end
#if($interfaceJmsDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-replaceorder-queue-proto` | Replace order (Protobuf) |
#end
#if($interfaceJmsDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-replaceorder-queue-xml` | Replace order (XML) |
#end
#end
#if($interfaceJmsOperations.contains("DEO"))
#if($interfaceJmsDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-deleteorder-queue-json` | Delete order (JSON) |
#end
#if($interfaceJmsDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-deleteorder-queue-avro` | Delete order (Avro) |
#end
#if($interfaceJmsDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-deleteorder-queue-proto` | Delete order (Protobuf) |
#end
#if($interfaceJmsDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-deleteorder-queue-xml` | Delete order (XML) |
#end
#end

#end
## ═══════════════════════════════════════════════════════════════════
## AMQP INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("AMQP"))

$h2 AMQP Reference

**Broker:** `amqp://localhost:5672` (configurable via `AMQP_URL`)

**Amqp Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/amqp/AmqpConsumerRoute.java`

$h3 Queues

| Queue | Operation |
|-------|-----------|
#if($interfaceAmqpOperations.contains("CRO"))
#if($interfaceAmqpDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-createorder-queue-json` | Create order (JSON) |
#end
#if($interfaceAmqpDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-createorder-queue-avro` | Create order (Avro) |
#end
#if($interfaceAmqpDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-createorder-queue-proto` | Create order (Protobuf) |
#end
#if($interfaceAmqpDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-createorder-queue-xml` | Create order (XML) |
#end
#end
#if($interfaceAmqpOperations.contains("CRB"))
#if($interfaceAmqpDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-createordersbatch-queue-json` | Create batch (JSON) |
#end
#if($interfaceAmqpDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-createordersbatch-queue-avro` | Create batch (Avro) |
#end
#if($interfaceAmqpDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-createordersbatch-queue-proto` | Create batch (Protobuf) |
#end
#if($interfaceAmqpDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-createordersbatch-queue-xml` | Create batch (XML) |
#end
#end
#if($interfaceAmqpOperations.contains("UPO"))
#if($interfaceAmqpDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-updateorder-queue-json` | Update order (JSON) |
#end
#if($interfaceAmqpDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-updateorder-queue-avro` | Update order (Avro) |
#end
#if($interfaceAmqpDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-updateorder-queue-proto` | Update order (Protobuf) |
#end
#if($interfaceAmqpDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-updateorder-queue-xml` | Update order (XML) |
#end
#end
#if($interfaceAmqpOperations.contains("REO"))
#if($interfaceAmqpDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-replaceorder-queue-json` | Replace order (JSON) |
#end
#if($interfaceAmqpDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-replaceorder-queue-avro` | Replace order (Avro) |
#end
#if($interfaceAmqpDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-replaceorder-queue-proto` | Replace order (Protobuf) |
#end
#if($interfaceAmqpDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-replaceorder-queue-xml` | Replace order (XML) |
#end
#end
#if($interfaceAmqpOperations.contains("DEO"))
#if($interfaceAmqpDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-deleteorder-queue-json` | Delete order (JSON) |
#end
#if($interfaceAmqpDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-deleteorder-queue-avro` | Delete order (Avro) |
#end
#if($interfaceAmqpDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-deleteorder-queue-proto` | Delete order (Protobuf) |
#end
#if($interfaceAmqpDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-deleteorder-queue-xml` | Delete order (XML) |
#end
#end

#end
## ═══════════════════════════════════════════════════════════════════
## RABBITMQ INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("RABBITMQ"))

$h2 RabbitMQ Reference

**Broker:** `localhost:5672`

**Management UI:** `http://localhost:15672` (guest/guest)

**RabbitMQ Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/rabbitmq/RabbitMqConsumerRoute.java`

$h3 Queues

| Queue | Operation |
|-------|-----------|
#if($interfaceRabbitmqOperations.contains("CRO"))
#if($interfaceRabbitmqDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-createorder-queue-json` | Create order (JSON) |
#end
#if($interfaceRabbitmqDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-createorder-queue-avro` | Create order (Avro) |
#end
#if($interfaceRabbitmqDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-createorder-queue-proto` | Create order (Protobuf) |
#end
#if($interfaceRabbitmqDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-createorder-queue-xml` | Create order (XML) |
#end
#end
#if($interfaceRabbitmqOperations.contains("CRB"))
#if($interfaceRabbitmqDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-createordersbatch-queue-json` | Create batch (JSON) |
#end
#if($interfaceRabbitmqDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-createordersbatch-queue-avro` | Create batch (Avro) |
#end
#if($interfaceRabbitmqDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-createordersbatch-queue-proto` | Create batch (Protobuf) |
#end
#if($interfaceRabbitmqDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-createordersbatch-queue-xml` | Create batch (XML) |
#end
#end
#if($interfaceRabbitmqOperations.contains("UPO"))
#if($interfaceRabbitmqDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-updateorder-queue-json` | Update order (JSON) |
#end
#if($interfaceRabbitmqDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-updateorder-queue-avro` | Update order (Avro) |
#end
#if($interfaceRabbitmqDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-updateorder-queue-proto` | Update order (Protobuf) |
#end
#if($interfaceRabbitmqDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-updateorder-queue-xml` | Update order (XML) |
#end
#end
#if($interfaceRabbitmqOperations.contains("REO"))
#if($interfaceRabbitmqDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-replaceorder-queue-json` | Replace order (JSON) |
#end
#if($interfaceRabbitmqDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-replaceorder-queue-avro` | Replace order (Avro) |
#end
#if($interfaceRabbitmqDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-replaceorder-queue-proto` | Replace order (Protobuf) |
#end
#if($interfaceRabbitmqDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-replaceorder-queue-xml` | Replace order (XML) |
#end
#end
#if($interfaceRabbitmqOperations.contains("DEO"))
#if($interfaceRabbitmqDetails.contains("JSON"))
| `${serviceName.toLowerCase()}.northbound-deleteorder-queue-json` | Delete order (JSON) |
#end
#if($interfaceRabbitmqDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}.northbound-deleteorder-queue-avro` | Delete order (Avro) |
#end
#if($interfaceRabbitmqDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}.northbound-deleteorder-queue-proto` | Delete order (Protobuf) |
#end
#if($interfaceRabbitmqDetails.contains("XML"))
| `${serviceName.toLowerCase()}.northbound-deleteorder-queue-xml` | Delete order (XML) |
#end
#end

#end
## ═══════════════════════════════════════════════════════════════════
## MQTT INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("MQTT"))

$h2 MQTT Reference

**Broker:** `tcp://localhost:1883`

**Mqtt Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/mqtt/MqttConsumerRoute.java`

$h3 Topics

| Topic | Operation |
|-------|-----------|
#if($interfaceMqttOperations.contains("CRO"))
#if($interfaceMqttDetails.contains("JSON"))
| `${serviceName.toLowerCase()}/northbound/createorder-json` | Create order (JSON) |
#end
#if($interfaceMqttDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}/northbound/createorder-avro` | Create order (Avro) |
#end
#if($interfaceMqttDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}/northbound/createorder-proto` | Create order (Protobuf) |
#end
#if($interfaceMqttDetails.contains("XML"))
| `${serviceName.toLowerCase()}/northbound/createorder-xml` | Create order (XML) |
#end
#end
#if($interfaceMqttOperations.contains("CRB"))
#if($interfaceMqttDetails.contains("JSON"))
| `${serviceName.toLowerCase()}/northbound/createordersbatch-json` | Create batch (JSON) |
#end
#if($interfaceMqttDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}/northbound/createordersbatch-avro` | Create batch (Avro) |
#end
#if($interfaceMqttDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}/northbound/createordersbatch-proto` | Create batch (Protobuf) |
#end
#if($interfaceMqttDetails.contains("XML"))
| `${serviceName.toLowerCase()}/northbound/createordersbatch-xml` | Create batch (XML) |
#end
#end
#if($interfaceMqttOperations.contains("UPO"))
#if($interfaceMqttDetails.contains("JSON"))
| `${serviceName.toLowerCase()}/northbound/updateorder-json` | Update order (JSON) |
#end
#if($interfaceMqttDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}/northbound/updateorder-avro` | Update order (Avro) |
#end
#if($interfaceMqttDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}/northbound/updateorder-proto` | Update order (Protobuf) |
#end
#if($interfaceMqttDetails.contains("XML"))
| `${serviceName.toLowerCase()}/northbound/updateorder-xml` | Update order (XML) |
#end
#end
#if($interfaceMqttOperations.contains("REO"))
#if($interfaceMqttDetails.contains("JSON"))
| `${serviceName.toLowerCase()}/northbound/replaceorder-json` | Replace order (JSON) |
#end
#if($interfaceMqttDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}/northbound/replaceorder-avro` | Replace order (Avro) |
#end
#if($interfaceMqttDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}/northbound/replaceorder-proto` | Replace order (Protobuf) |
#end
#if($interfaceMqttDetails.contains("XML"))
| `${serviceName.toLowerCase()}/northbound/replaceorder-xml` | Replace order (XML) |
#end
#end
#if($interfaceMqttOperations.contains("DEO"))
#if($interfaceMqttDetails.contains("JSON"))
| `${serviceName.toLowerCase()}/northbound/deleteorder-json` | Delete order (JSON) |
#end
#if($interfaceMqttDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}/northbound/deleteorder-avro` | Delete order (Avro) |
#end
#if($interfaceMqttDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}/northbound/deleteorder-proto` | Delete order (Protobuf) |
#end
#if($interfaceMqttDetails.contains("XML"))
| `${serviceName.toLowerCase()}/northbound/deleteorder-xml` | Delete order (XML) |
#end
#end

#end
## ═══════════════════════════════════════════════════════════════════
## AWS SQS INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("AWSSQS"))

$h2 AWS SQS Reference

**Queue URL:** Configurable via `AWS_SQS_QUEUE_URL`

**AwsSqs Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/awssqs/AwsSqsConsumerRoute.java`

$h3 Queues

| Queue | Operation |
|-------|-----------|
#if($interfaceAwssqsOperations.contains("CRO"))
#if($interfaceAwssqsDetails.contains("JSON"))
| `${serviceName.toLowerCase()}-northbound-createorder-queue-json` | Create order (JSON) |
#end
#if($interfaceAwssqsDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}-northbound-createorder-queue-avro` | Create order (Avro) |
#end
#if($interfaceAwssqsDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}-northbound-createorder-queue-proto` | Create order (Protobuf) |
#end
#if($interfaceAwssqsDetails.contains("XML"))
| `${serviceName.toLowerCase()}-northbound-createorder-queue-xml` | Create order (XML) |
#end
#end
#if($interfaceAwssqsOperations.contains("CRB"))
#if($interfaceAwssqsDetails.contains("JSON"))
| `${serviceName.toLowerCase()}-northbound-createordersbatch-queue-json` | Create batch (JSON) |
#end
#if($interfaceAwssqsDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}-northbound-createordersbatch-queue-avro` | Create batch (Avro) |
#end
#if($interfaceAwssqsDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}-northbound-createordersbatch-queue-proto` | Create batch (Protobuf) |
#end
#if($interfaceAwssqsDetails.contains("XML"))
| `${serviceName.toLowerCase()}-northbound-createordersbatch-queue-xml` | Create batch (XML) |
#end
#end
#if($interfaceAwssqsOperations.contains("UPO"))
#if($interfaceAwssqsDetails.contains("JSON"))
| `${serviceName.toLowerCase()}-northbound-updateorder-queue-json` | Update order (JSON) |
#end
#if($interfaceAwssqsDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}-northbound-updateorder-queue-avro` | Update order (Avro) |
#end
#if($interfaceAwssqsDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}-northbound-updateorder-queue-proto` | Update order (Protobuf) |
#end
#if($interfaceAwssqsDetails.contains("XML"))
| `${serviceName.toLowerCase()}-northbound-updateorder-queue-xml` | Update order (XML) |
#end
#end
#if($interfaceAwssqsOperations.contains("DEO"))
#if($interfaceAwssqsDetails.contains("JSON"))
| `${serviceName.toLowerCase()}-northbound-deleteorder-queue-json` | Delete order (JSON) |
#end
#if($interfaceAwssqsDetails.contains("AVRO"))
| `${serviceName.toLowerCase()}-northbound-deleteorder-queue-avro` | Delete order (Avro) |
#end
#if($interfaceAwssqsDetails.contains("PROTO"))
| `${serviceName.toLowerCase()}-northbound-deleteorder-queue-proto` | Delete order (Protobuf) |
#end
#if($interfaceAwssqsDetails.contains("XML"))
| `${serviceName.toLowerCase()}-northbound-deleteorder-queue-xml` | Delete order (XML) |
#end
#end

#end
## ═══════════════════════════════════════════════════════════════════
## AWS SNS INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("AWSSNS"))

$h2 AWS SNS Reference

**Topic ARN:** Configurable via `AWS_SNS_TOPIC_ARN`

**AwsSns Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/awssqs/AwsSnsConsumerRoute.java`

#end
## ═══════════════════════════════════════════════════════════════════
## WEBSOCKET INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("WEBSOCKET"))

$h2 WebSocket Reference

**Endpoint:** `ws://localhost:8080/camelbee`

**WebSocket Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/websocket/WebSocketConsumerRoute.java`

#if($interfaceWebsocketDetails.contains("OAUTH"))
$h3 Login

A client needs a Keycloak token, with the roles of the operations it uses. There are two ways to send it:

1. In the header `Authorization: Bearer <token>` of the request that opens the connection.
2. As the first message, the text `Bearer <token>`. Use this in a browser, which cannot set that header.

Never put the token in the URL: it ends up in logs. The service does not accept it there.

The service answers `connected.` when the login is right. Send your first order event after that answer. It closes the
connection with code `1008` when the token is wrong or has expired, when a message comes before the login, or when there is no login
within 10 seconds (`camelbee.websocket-server.login-timeout`). To stay connected longer than one token lasts, send
`Bearer <new token>` on the same connection before the old one expires.

```javascript
const socket = new WebSocket('ws://localhost:8080/camelbee');
socket.onopen = () => socket.send('Bearer ' + accessToken);
socket.onmessage = (message) => console.log(message.data);
```

#else
> **No login.** Anyone who can reach this WebSocket can use it. Keep it on an internal network, or generate the project with
> `OAUTH_K` for this interface to protect it with Keycloak.

#end
$h3 Allowed websites

By default, every website may open this WebSocket from the browser of a visitor. Set `CAMELBEE_WEBSOCKET_SERVER_ALLOWED_ORIGIN_PATTERN`
to a regular expression with your own websites in production, for example `https://shop\.example\.com`. Other websites get a 403.
Clients that are not a browser usually send no `Origin` header, and are not affected.

$h3 Operations

All operations go over the same connection. The `eventType` of the message says which one it is:

| `eventType` | Operation | Fields it uses |
|-------------|-----------|----------------|
#if($interfaceWebsocketOperations.contains("CRO"))
| `CREATEORDER` | Create order | `order` |
#end
#if($interfaceWebsocketOperations.contains("CRB"))
| `CREATEORDERSBATCH` | Create batch | `orders` |
#end
#if($interfaceWebsocketOperations.contains("GEO"))
| `GETORDER` | Get order | `id`, `salesChannel` |
#end
#if($interfaceWebsocketOperations.contains("LSO"))
| `LISTORDERS` | List orders | `salesChannel`, `page`, `pageSize` |
#end
#if($interfaceWebsocketOperations.contains("UPO"))
| `UPDATEORDER` | Update order | `order` |
#end
#if($interfaceWebsocketOperations.contains("REO"))
| `REPLACEORDER` | Replace order | `order` |
#end
#if($interfaceWebsocketOperations.contains("DEO"))
| `DELETEORDER` | Delete order | `id`, `salesChannel` |
#end

Messages of one client are handled at the same time, so the replies can come in another order. Use the `transactionId` of your
message to find its reply.

$h3 Message Format

#if($interfaceWebsocketDetails.contains("JSON"))
- **JSON** (`application/json`)
#end
#if($interfaceWebsocketDetails.contains("XML"))
- **XML** (`application/xml`)
#end
#if($interfaceWebsocketDetails.contains("PROTO"))
- **Protobuf** (`application/x-protobuf`)
#end
#if($interfaceWebsocketDetails.contains("AVRO"))
- **Avro** (`application/avro`)
#end

#end
## ═══════════════════════════════════════════════════════════════════
## SSE INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("SSE"))

$h2 SSE Reference

**Endpoint:** `http://localhost:8080/sse/orders`

**Sse Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/sse/SseConsumerRoute.java`

```bash
curl -N http://localhost:8080/sse/orders
```

#end
## ═══════════════════════════════════════════════════════════════════
## MCP INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("MCP"))

$h2 MCP Reference

**Mcp Interface :** `src/main/java/${packagePath}/routes/consumer/mcp/McpTools.java`

**Mcp Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/mcp/McpConsumerRoute.java`

MCP (Model Context Protocol) tools are exposed for AI agent integration.

$h3 Available Tools

| Tool | Operation |
|------|-----------|
#if($interfaceMcpOperations.contains("CRO"))
| `createOrder` | Create order |
#end
#if($interfaceMcpOperations.contains("CRB"))
| `createOrdersBatch` | Create batch |
#end
#if($interfaceMcpOperations.contains("GEO"))
| `getOrder` | Get order by ID |
#end
#if($interfaceMcpOperations.contains("LSO"))
| `listOrders` | List orders |
#end
#if($interfaceMcpOperations.contains("UPO"))
| `updateOrder` | Update order |
#end
#if($interfaceMcpOperations.contains("REO"))
| `replaceOrder` | Replace order |
#end
#if($interfaceMcpOperations.contains("DEO"))
| `deleteOrder` | Delete order |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## FILE INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("FILE"))

$h2 File Consumer Reference

**Input Directory:** `data/input/`

**File Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/file/FileConsumerRoute.java`

Place files in the input directory to trigger processing.

#end
## ═══════════════════════════════════════════════════════════════════
## FTP INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($hasFtpInterface)

$h2 FTP Reference

**Host:** `localhost:21`

**Ftp Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/ftp/FtpConsumerRoute.java`

#end
## ═══════════════════════════════════════════════════════════════════
## AWS S3 INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("AWSS3"))

$h2 AWS S3 Reference

**Bucket:** `${serviceName.toLowerCase()}.northbound-events-bucket`

**Endpoint:** Configurable via `BUCKET_ENDPOINT` (for LocalStack)

**Aws S3 Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/awss3/AwsS3ConsumerRoute.java`

#end
## ═══════════════════════════════════════════════════════════════════
## EMAIL INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("EMAIL"))

$h2 Email Consumer Reference

**IMAP/POP3:** Configurable via `EMAIL_HOST`

**Email Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/email/EmailConsumerRoute.java`

#end
## ═══════════════════════════════════════════════════════════════════
## SCHEDULER INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("SCHEDULAR"))

$h2 Scheduler Reference

**Scheduler Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/scheduler/SchedulerConsumerRoute.java`

Cron-based job scheduling for periodic tasks.

#end
## ═══════════════════════════════════════════════════════════════════
## SQL CONSUMER INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("SQL"))

$h2 SQL Consumer Reference

**SQL Scripts:** `src/main/resources/sql/`

**Sql Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/sql/SqlConsumerRoute.java`

SQL-based event sourcing consumer that reads order events from database tables.

$h3 SQL Scripts

| Script | Operation |
|--------|-----------|
#if($interfaceSqlOperations.contains("CRO"))
| `insertOrderEventResult.sql` | Insert processed event result |
#end
#if($interfaceSqlOperations.contains("GEO") || $interfaceSqlOperations.contains("LSO"))
| `getOrderEvents.sql` | Retrieve pending events |
#end
#if($interfaceSqlOperations.contains("DEO"))
| `deleteOrderEvent.sql` | Delete processed event |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## JPA CONSUMER INTERFACE
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("JPA"))

$h2 JPA Consumer Reference

**Jpa Interface (Consumer) Route:** `src/main/java/${packagePath}/routes/consumer/jpa/JpaConsumerRoute.java`

JPA-based consumer for reading order event entities from the database.

$h3 Entity Model

Located in `src/main/java/${packagePath}/model/api/jpa/...`:

$h3 Operations

| Operation | Description |
|-----------|-------------|
#if($interfaceJpaOperations.contains("CRO"))
| Create | Persist new order entity |
#end
#if($interfaceJpaOperations.contains("GEO"))
| Get | Find order by ID |
#end
#if($interfaceJpaOperations.contains("LSO"))
| List | Query all orders |
#end
#if($interfaceJpaOperations.contains("UPO"))
| Update | Merge order changes |
#end
#if($interfaceJpaOperations.contains("DEO"))
| Delete | Remove order entity |
#end


#end
## ═══════════════════════════════════════════════════════════════════
## CASSANDRA CONSUMER
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("CASSANDRA"))

$h2 Cassandra Consumer Reference

**Contact Points:** `localhost:9042` (configurable via `CASSANDRA_CONTACT_POINTS`)

**Keyspace:** `camelbee_database` (configurable via `CASSANDRA_KEYSPACE`)

**Route:** `src/main/java/${packagePath}/routes/consumer/cassandra/CassandraConsumerRoute.java`

Polls the `camelbee_order_events` table for rows with `status='READY'`, updates status to `IN_PROGRESS`, and routes each event to the appropriate central route based on `eventtype`.

| Setting | Value | Description |
|---------|-------|-------------|
| Poll query | `SELECT ... WHERE status='READY' LIMIT 10 ALLOW FILTERING` | Fetches ready events |
| Poll delay | Configurable via `${serviceName.toLowerCase()}.cassandra.poll.period` | Default: 1000ms |
| Status update | `UPDATE ... SET status='IN_PROGRESS'` | Prevents duplicate processing |

| Operation | Event Type |
|-----------|------------|
#if($interfaceCassandraOperations.contains("CRO"))
| Create Order | `createOrder` |
#end
#if($interfaceCassandraOperations.contains("CRB"))
| Create Batch | `createOrdersBatch` |
#end
#if($interfaceCassandraOperations.contains("REO"))
| Replace Order | `replaceOrder` |
#end
#if($interfaceCassandraOperations.contains("UPO"))
| Update Order | `updateOrder` |
#end
#if($interfaceCassandraOperations.contains("DEO"))
| Delete Order | `deleteOrder` |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## MONGODB CONSUMER
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("MONGODB"))

$h2 MongoDB Consumer Reference

**Connection:** `mongodb://root:example@localhost:27017/camelbee?authSource=admin` (configurable via `MONGODB_URI`)

**Database:** `camelbee` (configurable via `MONGODB_DATABASE`)

**Route:** `src/main/java/${packagePath}/routes/consumer/mongodb/MongodbConsumerRoute.java`

Uses a **tailable cursor** on a capped collection (`order_events`) to stream new events as they are inserted. Routes each event to the appropriate central route based on `eventType`.

| Setting | Value | Description |
|---------|-------|-------------|
| Collection | `order_events` (capped) | Tailable cursor requires capped collection |
| Tail tracking | `persistentTailTracking=true` | Remembers position across restarts |
| Tracking ID | `mongodbConsumerTracker` | Stored in `camel_tail_tracking` collection |

| Operation | Event Type |
|-----------|------------|
#if($interfaceMongodbOperations.contains("CRO"))
| Create Order | `createOrder` |
#end
#if($interfaceMongodbOperations.contains("CRB"))
| Create Batch | `createOrdersBatch` |
#end
#if($interfaceMongodbOperations.contains("REO"))
| Replace Order | `replaceOrder` |
#end
#if($interfaceMongodbOperations.contains("UPO"))
| Update Order | `updateOrder` |
#end
#if($interfaceMongodbOperations.contains("DEO"))
| Delete Order | `deleteOrder` |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## AWS DYNAMODB CONSUMER
## ═══════════════════════════════════════════════════════════════════
#if($interfaces.contains("AWSDYNAMODB"))

$h2 AWS DynamoDB Consumer Reference

**Endpoint:** `http://localhost:4566` (configurable via `AWS_DYNAMODB_ENDPOINT_URL` — LocalStack for local dev)

**Table:** `camelbee_order_events` (configurable via `DYNAMODB_ORDER_EVENTS_TABLE`)

**Route:** `src/main/java/${packagePath}/routes/consumer/awsdynamodb/AwsDynamoDbConsumerRoute.java`

Uses a **timer + Scan** pattern (DynamoDB has no native change stream consumer). Polls the events table, filters for `status=READY`, updates status to `IN_PROGRESS`, and routes each event to the appropriate central route.

| Setting | Value | Description |
|---------|-------|-------------|
| Poll method | `timer:dynamodbOrderEventsPoller` | Timer-based polling |
| Poll period | Configurable via `${serviceName.toLowerCase()}.awsdynamodb.poll.period` | Default: 1000ms |
| Scan operation | `aws2-ddb:...?operation=Scan` | Scans for READY events |
| Status update | PutItem with `status=IN_PROGRESS` | Prevents duplicate processing |

| Operation | Event Type |
|-----------|------------|
#if($interfaceAwsDynamoDbOperations.contains("CRO"))
| Create Order | `createOrder` |
#end
#if($interfaceAwsDynamoDbOperations.contains("CRB"))
| Create Batch | `createOrdersBatch` |
#end
#if($interfaceAwsDynamoDbOperations.contains("REO"))
| Replace Order | `replaceOrder` |
#end
#if($interfaceAwsDynamoDbOperations.contains("UPO"))
| Update Order | `updateOrder` |
#end
#if($interfaceAwsDynamoDbOperations.contains("DEO"))
| Delete Order | `deleteOrder` |
#end

#end
## ═══════════════════════════════════════════════════════════════════
##                    BACKEND PRODUCERS
## ═══════════════════════════════════════════════════════════════════

## ═══════════════════════════════════════════════════════════════════
## REST BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("REST"))

$h2 REST Backend Reference

**Base URL:** Configurable via `BACKEND_REST_URL`

**OpenAPI Spec:** `src/main/resources/backends/openapi/purchase-api.yaml`

**Route:** `src/main/java/${packagePath}/routes/producer/rest/RestProducerRoute.java`

$h3 Message Format

#if($backendRestDetails.contains("JSON"))
- **JSON** (`application/json`)
#end
#if($backendRestDetails.contains("XML"))
- **XML** (`application/xml`)
#end
#if($backendRestDetails.contains("PROTO"))
- **Protobuf** (`application/x-protobuf`)
#end
#if($backendRestDetails.contains("AVRO"))
- **Avro** (`application/avro`)
#end

#end
## ═══════════════════════════════════════════════════════════════════
## GRPC BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("GRPC"))

$h2 gRPC Backend Reference

**Host:** Configurable via `BACKEND_GRPC_URL`

**Proto File:** `src/main/resources/backends/grpc/purchase-service.proto`

**Route:** `src/main/java/${packagePath}/routes/producer/grpc/GrpcProducerRoute.java`

$h3 Operations

| Operation | Description |
|-----------|-------------|
#if($backendGrpcOperations.contains("CRO"))
| `CreatePurchase` | Create purchase |
#end
#if($backendGrpcOperations.contains("CRB"))
| `CreatePurchasesBatch` | Create batch |
#end
#if($backendGrpcOperations.contains("GEO"))
| `GetPurchase` | Get purchase by ID |
#end
#if($backendGrpcOperations.contains("LSO"))
| `ListPurchases` | List purchases |
#end
#if($backendGrpcOperations.contains("UPO"))
| `UpdatePurchase` | Update purchase |
#end
#if($backendGrpcOperations.contains("REO"))
| `ReplacePurchase` | Replace purchase |
#end
#if($backendGrpcOperations.contains("DEO"))
| `DeletePurchase` | Delete purchase |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## KAFKA BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("KAFKA"))

$h2 Kafka Producer Reference

**Broker:** `localhost:9092` (configurable via `KAFKA_URL`)

**Route:** `src/main/java/${packagePath}/routes/producer/kafka/KafkaProducerRoute.java`

$h3 Message Format

#if($backendKafkaDetails.contains("JSON"))
**JSON** (`application/json`)
#end
#if($backendKafkaDetails.contains("XML"))
**XML** (`application/xml`)
#end
#if($backendKafkaDetails.contains("PROTO"))
**Protobuf** (`application/x-protobuf`)
#end
#if($backendKafkaDetails.contains("AVRO"))
**Avro** (`application/avro`) — Schema Registry required
#end

$h3 Topics

| Topic | Operation |
|-------|-----------|
#if($backendKafkaOperations.contains("CRO"))
| `${serviceName.toLowerCase()}.southbound-createpurchase-topic` | Create purchase |
#end
#if($backendKafkaOperations.contains("CRB"))
| `${serviceName.toLowerCase()}.southbound-createpurchasesbatch-topic` | Create batch |
#end
#if($backendKafkaOperations.contains("UPO"))
| `${serviceName.toLowerCase()}.southbound-updatepurchase-topic` | Update purchase |
#end
#if($backendKafkaOperations.contains("REO"))
| `${serviceName.toLowerCase()}.southbound-replacepurchase-topic` | Replace purchase |
#end
#if($backendKafkaOperations.contains("DEO"))
| `${serviceName.toLowerCase()}.southbound-deletepurchase-topic` | Delete purchase |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## JMS BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("JMS"))

$h2 JMS Producer Reference

**Broker:** `tcp://localhost:61616` (configurable via `JMS_URL`)

**Route:** `src/main/java/${packagePath}/routes/producer/jms/JmsProducerRoute.java`

$h3 Message Format

#if($backendJmsDetails.contains("JSON"))
**JSON** (`application/json`)
#end
#if($backendJmsDetails.contains("XML"))
**XML** (`application/xml`)
#end
#if($backendJmsDetails.contains("PROTO"))
**Protobuf** (`application/x-protobuf`)
#end
#if($backendJmsDetails.contains("AVRO"))
**Avro** (`application/avro`)
#end

$h3 Queues

| Queue | Operation |
|-------|-----------|
#if($backendJmsOperations.contains("CRO"))
| `${serviceName.toLowerCase()}.southbound-createpurchase-queue` | Create purchase |
#end
#if($backendJmsOperations.contains("CRB"))
| `${serviceName.toLowerCase()}.southbound-createpurchasesbatch-queue` | Create batch |
#end
#if($backendJmsOperations.contains("UPO"))
| `${serviceName.toLowerCase()}.southbound-updatepurchase-queue` | Update purchase |
#end
#if($backendJmsOperations.contains("REO"))
| `${serviceName.toLowerCase()}.southbound-replacepurchase-queue` | Replace purchase |
#end
#if($backendJmsOperations.contains("DEO"))
| `${serviceName.toLowerCase()}.southbound-deletepurchase-queue` | Delete purchase |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## AMQP BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("AMQP"))

$h2 AMQP Producer Reference

**Broker:** `amqp://localhost:5672` (configurable via `AMQP_URL`)

**Route:** `src/main/java/${packagePath}/routes/producer/amqp/AmqpProducerRoute.java`

$h3 Message Format

#if($backendAmqpDetails.contains("JSON"))
**JSON** (`application/json`)
#end
#if($backendAmqpDetails.contains("XML"))
**XML** (`application/xml`)
#end
#if($backendAmqpDetails.contains("PROTO"))
**Protobuf** (`application/x-protobuf`)
#end
#if($backendAmqpDetails.contains("AVRO"))
**Avro** (`application/avro`)
#end

$h3 Queues

| Queue | Operation |
|-------|-----------|
#if($backendAmqpOperations.contains("CRO"))
| `${serviceName.toLowerCase()}.southbound-createpurchase-queue` | Create purchase |
#end
#if($backendAmqpOperations.contains("CRB"))
| `${serviceName.toLowerCase()}.southbound-createpurchasesbatch-queue` | Create batch |
#end
#if($backendAmqpOperations.contains("UPO"))
| `${serviceName.toLowerCase()}.southbound-updatepurchase-queue` | Update purchase |
#end
#if($backendAmqpOperations.contains("REO"))
| `${serviceName.toLowerCase()}.southbound-replacepurchase-queue` | Replace purchase |
#end
#if($backendAmqpOperations.contains("DEO"))
| `${serviceName.toLowerCase()}.southbound-deletepurchase-queue` | Delete purchase |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## RABBITMQ BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("RABBITMQ"))

$h2 RabbitMQ Producer Reference

**Broker:** `localhost:5672`

**Management UI:** `http://localhost:15672` (guest/guest)

**Route:** `src/main/java/${packagePath}/routes/producer/rabbitmq/RabbitMqProducerRoute.java`

$h3 Message Format

#if($backendRabbitMqDetails.contains("JSON"))
**JSON** (`application/json`)
#end
#if($backendRabbitMqDetails.contains("XML"))
**XML** (`application/xml`)
#end
#if($backendRabbitMqDetails.contains("PROTO"))
**Protobuf** (`application/x-protobuf`)
#end
#if($backendRabbitMqDetails.contains("AVRO"))
**Avro** (`application/avro`)
#end

$h3 Queues

| Queue | Operation |
|-------|-----------|
#if($backendRabbitMqOperations.contains("CRO"))
| `${serviceName.toLowerCase()}.southbound-createpurchase-queue` | Create purchase |
#end
#if($backendRabbitMqOperations.contains("CRB"))
| `${serviceName.toLowerCase()}.southbound-createpurchasesbatch-queue` | Create batch |
#end
#if($backendRabbitMqOperations.contains("UPO"))
| `${serviceName.toLowerCase()}.southbound-updatepurchase-queue` | Update purchase |
#end
#if($backendRabbitMqOperations.contains("REO"))
| `${serviceName.toLowerCase()}.southbound-replacepurchase-queue` | Replace purchase |
#end
#if($backendRabbitMqOperations.contains("DEO"))
| `${serviceName.toLowerCase()}.southbound-deletepurchase-queue` | Delete purchase |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## MQTT BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("MQTT"))

$h2 MQTT Producer Reference

**Broker:** `tcp://localhost:1883`

**Route:** `src/main/java/${packagePath}/routes/producer/mqtt/MqttProducerRoute.java`

$h3 Message Format

#if($backendMqttDetails.contains("JSON"))
**JSON** (`application/json`)
#end
#if($backendMqttDetails.contains("XML"))
**XML** (`application/xml`)
#end
#if($backendMqttDetails.contains("PROTO"))
**Protobuf** (`application/x-protobuf`)
#end
#if($backendMqttDetails.contains("AVRO"))
**Avro** (`application/avro`)
#end

$h3 Topics

| Topic | Operation |
|-------|-----------|
#if($backendMqttOperations.contains("CRO"))
| `${serviceName.toLowerCase()}/southbound/createpurchase` | Create purchase |
#end
#if($backendMqttOperations.contains("CRB"))
| `${serviceName.toLowerCase()}/southbound/createpurchasesbatch` | Create batch |
#end
#if($backendMqttOperations.contains("UPO"))
| `${serviceName.toLowerCase()}/southbound/updatepurchase` | Update purchase |
#end
#if($backendMqttOperations.contains("REO"))
| `${serviceName.toLowerCase()}/southbound/replacepurchase` | Replace purchase |
#end
#if($backendMqttOperations.contains("DEO"))
| `${serviceName.toLowerCase()}/southbound/deletepurchase` | Delete purchase |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## AWS SQS BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("AWSSQS"))

$h2 AWS SQS Producer Reference

**Queue URL:** Configurable via `AWS_SQS_QUEUE_URL`

**Route:** `src/main/java/${packagePath}/routes/producer/awssqs/AwsSqsProducerRoute.java`

$h3 Message Format

#if($backendAwssqsDetails.contains("JSON"))
**JSON** (`application/json`)
#end
#if($backendAwssqsDetails.contains("XML"))
**XML** (`application/xml`)
#end
#if($backendAwssqsDetails.contains("PROTO"))
**Protobuf** (`application/x-protobuf`)
#end
#if($backendAwssqsDetails.contains("AVRO"))
**Avro** (`application/avro`)
#end

$h3 Queues

| Queue | Operation |
|-------|-----------|
#if($backendAwsSqsOperations.contains("CRO"))
| `${serviceName.toLowerCase()}-southbound-createpurchase-queue` | Create purchase |
#end
#if($backendAwsSqsOperations.contains("CRB"))
| `${serviceName.toLowerCase()}-southbound-createpurchasesbatch-queue` | Create batch |
#end
#if($backendAwsSqsOperations.contains("UPO"))
| `${serviceName.toLowerCase()}-southbound-updatepurchase-queue` | Update purchase |
#end
#if($backendAwsSqsOperations.contains("DEO"))
| `${serviceName.toLowerCase()}-southbound-deletepurchase-queue` | Delete purchase |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## AWS SNS BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("AWSSNS"))

$h2 AWS SNS Producer Reference

**Topic ARN:** Configurable via `AWS_SNS_TOPIC_ARN`

**Route:** `src/main/java/${packagePath}/routes/producer/awssns/AwsSnsProducerRoute.java`

$h3 Message Format

#if($backendAwssnsDetails.contains("JSON"))
**JSON** (`application/json`)
#end
#if($backendAwssnsDetails.contains("XML"))
**XML** (`application/xml`)
#end
#if($backendAwssnsDetails.contains("PROTO"))
**Protobuf** (`application/x-protobuf`)
#end
#if($backendAwssnsDetails.contains("AVRO"))
**Avro** (`application/avro`)
#end

#end
## ═══════════════════════════════════════════════════════════════════
## SQL BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("SQL"))

$h2 SQL Backend Reference

**SQL Scripts:** `src/main/resources/backends/sql/`

**Route:** `src/main/java/${packagePath}/routes/producer/sql/SqlProducerRoute.java`

$h3 SQL Scripts

| Script | Operation |
|--------|-----------|
#if($backendSqlOperations.contains("CRO"))
| `insert-purchase.sql` | Insert purchase |
#end
#if($backendSqlOperations.contains("GEO"))
| `get-purchase.sql` | Get purchase by ID |
#end
#if($backendSqlOperations.contains("LSO"))
| `list-purchases.sql` | List purchases |
#end
#if($backendSqlOperations.contains("UPO"))
| `update-purchase.sql` | Update purchase |
#end
#if($backendSqlOperations.contains("REO"))
| `replace-purchase.sql` | Replace purchase |
#end
#if($backendSqlOperations.contains("DEO"))
| `delete-purchase.sql` | Delete purchase |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## JPA BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("JPA"))

$h2 JPA Backend Reference

JPA-based backend for database persistence with Hibernate ORM.

**Route:** `src/main/java/${packagePath}/routes/producer/jpa/JpaProducerRoute.java`

$h3 Operations

| Operation | Description |
|-----------|-------------|
#if($backendJpaOperations.contains("CRO"))
| Create | Persist new purchase entity |
#end
#if($backendJpaOperations.contains("GEO"))
| Get | Find purchase by ID |
#end
#if($backendJpaOperations.contains("LSO"))
| List | Query all purchases |
#end
#if($backendJpaOperations.contains("UPO"))
| Update | Merge purchase changes |
#end
#if($backendJpaOperations.contains("REO"))
| Replace | Replace purchase entity |
#end
#if($backendJpaOperations.contains("DEO"))
| Delete | Remove purchase entity |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## CASSANDRA BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("CASSANDRA"))

$h2 Cassandra Backend Reference

**Contact Points:** `localhost:9042` (configurable via `CASSANDRA_CONTACT_POINTS`)

**Keyspace:** `camelbee_database` (configurable via `CASSANDRA_KEYSPACE`)

**Route:** `src/main/java/${packagePath}/routes/producer/cassandra/CassandraProducerRoute.java`

Uses CQL parameterized queries. Purchase items are stored in a separate `camelbee_purchaseitems_table` via split pattern.

| Operation | CQL Operation | Description |
|-----------|--------------|-------------|
#if($backendCassandraOperations.contains("CRO"))
| Create | `INSERT INTO camelbee_purchases_table` + split items INSERT | Create purchase + items |
#end
#if($backendCassandraOperations.contains("LSO"))
| List | `SELECT ... WHERE saleschannel=?` with token-based cursor | Paginated query |
#end
#if($backendCassandraOperations.contains("GEO"))
| Get | `SELECT ... WHERE id=? AND saleschannel=?` | Get by ID |
#end
#if($backendCassandraOperations.contains("UPO"))
| Update | `UPDATE camelbee_purchases_table SET ...` + item UPDATE/INSERT | Partial update |
#end
#if($backendCassandraOperations.contains("REO"))
| Replace | `DELETE items` + `UPDATE purchase` + split items INSERT | Full replacement |
#end
#if($backendCassandraOperations.contains("DEO"))
| Delete | `DELETE FROM camelbee_purchases_table WHERE id=?` | Delete purchase |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## MONGODB BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("MONGODB"))

$h2 MongoDB Backend Reference

**Connection:** `mongodb://root:example@localhost:27017/camelbee?authSource=admin` (configurable via `MONGODB_URI`)

**Database:** `camelbee` (configurable via `MONGODB_DATABASE`)

**Collection:** `camelbee_purchases`

**Route:** `src/main/java/${packagePath}/routes/producer/mongodb/MongoDbProducerRoute.java`

Uses BSON Document operations. Items are stored as an embedded array within the purchase document, pushed via `$push` operator.

| Operation | MongoDB Operation | Description |
|-----------|------------------|-------------|
#if($backendMongoDbOperations.contains("CRO"))
| Create | `insert` + split items `$push` | Insert document + push items |
#end
#if($backendMongoDbOperations.contains("LSO"))
| List | `findAll` with `$gt` cursor + sort + limit | Cursor-based pagination |
#end
#if($backendMongoDbOperations.contains("GEO"))
| Get | `findById` | Get by ObjectId |
#end
#if($backendMongoDbOperations.contains("UPO"))
| Update | `update` with `$set` / `$push` | Update fields + upsert items |
#end
#if($backendMongoDbOperations.contains("REO"))
| Replace | `save` + split items `$push` | Full document replacement |
#end
#if($backendMongoDbOperations.contains("DEO"))
| Delete | `remove` | Delete document |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## AWS DYNAMODB BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("AWSDYNAMODB"))

$h2 AWS DynamoDB Backend Reference

**Endpoint:** `http://localhost:4566` (configurable via `AWS_DYNAMODB_ENDPOINT_URL` — LocalStack for local dev)

**Table:** `camelbee_purchases` (configurable via `DYNAMODB_PURCHASES_TABLE`)

**Route:** `src/main/java/${packagePath}/routes/producer/awsdynamodb/AwsDynamoDbProducerRoute.java`

Uses single-table design with items embedded as a DynamoDB List of Maps within the purchase item. Queries use a Global Secondary Index (`salesChannel-id-index`).

| Operation | DynamoDB Operation | Description |
|-----------|-------------------|-------------|
#if($backendAwsDynamoDbOperations.contains("CRO"))
| Create | `PutItem` | Insert purchase with embedded items |
#end
#if($backendAwsDynamoDbOperations.contains("LSO"))
| List | `Query` on GSI `salesChannel-id-index` | Cursor-based pagination |
#end
#if($backendAwsDynamoDbOperations.contains("GEO"))
| Get | `GetItem` | Get by partition key |
#end
#if($backendAwsDynamoDbOperations.contains("UPO"))
| Update | `PutItem` (full replacement) | Replace entire item |
#end
#if($backendAwsDynamoDbOperations.contains("REO"))
| Replace | `PutItem` (full replacement) | Replace entire item |
#end
#if($backendAwsDynamoDbOperations.contains("DEO"))
| Delete | `DeleteItem` | Delete by key |
#end

| Environment Variable | Default | Description |
|---------------------|---------|-------------|
| `AWS_ACCESS_KEY` | `test` | AWS access key (LocalStack) |
| `AWS_SECRET_KEY` | `test` | AWS secret key (LocalStack) |
| `AWS_REGION` | `us-east-1` | AWS region |
| `AWS_DYNAMODB_ENDPOINT_URL` | `http://localhost:4566` | DynamoDB endpoint |
| `DYNAMODB_PURCHASES_TABLE` | `camelbee_purchases` | Purchases table name |
| `DYNAMODB_ORDER_EVENTS_TABLE` | `camelbee_order_events` | Events table name |

#end
## ═══════════════════════════════════════════════════════════════════
## FILE BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("FILE"))

$h2 File Backend Reference

**Output Directory:** `outputdir/purchase/{operation}/{format}/`

**Route:** `src/main/java/${packagePath}/routes/producer/file/FileProducerRoute.java`

Files are written with a timestamped filename: `purchase-{timestamp}-{transactionId}.{ext}`

| Format | Output Path |
|--------|-------------|
#if($backendFileDetails.contains("JSON"))
| JSON | `outputdir/purchase/{operation}/json/` |
#end
#if($backendFileDetails.contains("XML"))
| XML | `outputdir/purchase/{operation}/xml/` |
#end
#if($backendFileDetails.contains("PROTO"))
| Protobuf | `outputdir/purchase/{operation}/proto/` |
#end
#if($backendFileDetails.contains("AVRO"))
| Avro | `outputdir/purchase/{operation}/avro/` |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## FTP BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($hasFtpBackend)

$h2 FTP Backend Reference

**Host:** Configurable via `FTP_HOST`

**Route:** `src/main/java/${packagePath}/routes/producer/ftp/FtpProducerRoute.java`

#end
## ═══════════════════════════════════════════════════════════════════
## AWS S3 BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("AWSS3"))

$h2 AWS S3 Backend Reference

**Bucket:** Configurable via `${serviceName.toLowerCase()}.southbound-events-bucket`

**Endpoint:** `http://localhost:4566` (configurable via `AWS_S3_ENDPOINT_URL` — LocalStack for local dev)

**Route:** `src/main/java/${packagePath}/routes/producer/awss3/AwsS3ProducerRoute.java`

S3 keys follow the pattern: `purchase/{operation}/{format}/{timestamp}-{transactionId}.{ext}`

| Format | S3 Key Prefix |
|--------|--------------|
#if($backendAwsS3Details.contains("JSON"))
| JSON | `purchase/{operation}/json/` |
#end
#if($backendAwsS3Details.contains("XML"))
| XML | `purchase/{operation}/xml/` |
#end
#if($backendAwsS3Details.contains("PROTO"))
| Protobuf | `purchase/{operation}/proto/` |
#end
#if($backendAwsS3Details.contains("AVRO"))
| Avro | `purchase/{operation}/avro/` |
#end
#if($backendAwsS3Details.contains("CSV"))
| CSV | `purchase/{operation}/csv/` |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## EMAIL BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("EMAIL"))

$h2 Email Backend Reference

**SMTP Host:** Configurable via `SMTP_HOST`

**Route:** `src/main/java/${packagePath}/routes/producer/email/EmailProducerRoute.java`

#end
## ═══════════════════════════════════════════════════════════════════
## MOCK BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("MOCK"))

$h2 Mock Backend Reference

**Route:** `src/main/java/${packagePath}/routes/producer/mock/MockProducerRoute.java`

Mock backend for development and testing. Returns predefined responses without external dependencies.

#end
## ═══════════════════════════════════════════════════════════════════
## CACHE BACKEND
## ═══════════════════════════════════════════════════════════════════
#if($backends.contains("CACHE"))

$h2 Cache Backend Reference

Write-through cache backend — keeps the cache in sync with primary-backend writes.

**Route:** `src/main/java/${packagePath}/routes/producer/cache/CacheProducerRoute.java`

$h3 Vendor

#if($backendCacheDetails.contains("REDIS"))
**Redis** (`camel-spring-redis`) — host/port via `${serviceName.toLowerCase()}.cache.host` / `${serviceName.toLowerCase()}.cache.port`.
#end
#if($backendCacheDetails.contains("VALKEY"))
**Valkey** (Redis-compatible, `camel-spring-redis`) — host/port via `${serviceName.toLowerCase()}.cache.host` / `${serviceName.toLowerCase()}.cache.port`.
#end
#if($backendCacheDetails.contains("CAFFEINE"))
**Caffeine** (in-JVM, `camel-caffeine`) — no external service; max size via `${serviceName.toLowerCase()}.cache.max-size` (default `10000`).
#end
#if($backendCacheDetails.contains("INFINISPAN"))
**Infinispan** (`camel-infinispan`) — hosts/credentials via `${serviceName.toLowerCase()}.cache.hosts`, `${serviceName.toLowerCase()}.cache.username`, `${serviceName.toLowerCase()}.cache.password`.
#end

$h3 Value Format

JSON only. The `Purchase` infra model is serialized to JSON before being stored.

$h3 Cache Key

`${serviceName.toLowerCase()}:purchase:{id}`

$h3 Supported Operations

Write-through only — no `listOrders` (LSO) or `getOrder` (GEO). Read-through / cache-aside patterns require conditional routing, not fan-out.

| Operation | Action |
|-----------|--------|
#if($backendCacheOperations.contains("CRO"))
| Create (CRO) | PUT/SET `${serviceName.toLowerCase()}:purchase:{id}` |
#end
#if($backendCacheOperations.contains("CRB"))
| Create Batch (CRB) | PUT/SET per item |
#end
#if($backendCacheOperations.contains("REO"))
| Replace (REO) | PUT/SET `${serviceName.toLowerCase()}:purchase:{id}` |
#end
#if($backendCacheOperations.contains("UPO"))
| Update (UPO) | PUT/SET `${serviceName.toLowerCase()}:purchase:{id}` |
#end
#if($backendCacheOperations.contains("DEO"))
| Delete (DEO) | DEL/INVALIDATE `${serviceName.toLowerCase()}:purchase:{id}` |
#end

#end
## ═══════════════════════════════════════════════════════════════════
## CONFIGURATION
## ═══════════════════════════════════════════════════════════════════

$h2 Configuration

Full configuration is in `src/main/resources/application.yaml`.

$h3 Key Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | HTTP port | `8080` |
#if($interfaces.contains("SQL") || $backends.contains("SQL") || $interfaces.contains("JPA") || $backends.contains("JPA"))
## Default datasource (always present when SQL/JPA is used)
#if($defaultDatasourceVendor == "POSTGRESQL")
| `JDBC_POSTGRESQL_URL` | PostgreSQL URL (default) | `jdbc:postgresql://localhost:5432/CAMELBEE_DATABASE` |
| `POSTGRESQL_USERNAME` | PostgreSQL username | `camelbee_user` |
| `POSTGRESQL_PASSWORD` | PostgreSQL password | `secret` |
#end
#if($defaultDatasourceVendor == "MYSQL")
| `JDBC_MYSQL_URL` | MySQL URL (default) | `jdbc:mysql://localhost:3307/CAMELBEE_DATABASE` |
| `MYSQL_USERNAME` | MySQL username | `camelbee_user` |
| `MYSQL_PASSWORD` | MySQL password | `secret` |
#end
#if($defaultDatasourceVendor == "MARIADB")
| `JDBC_MARIADB_URL` | MariaDB URL (default) | `jdbc:mariadb://localhost:3306/CAMELBEE_DATABASE` |
| `MARIADB_USERNAME` | MariaDB username | `camelbee_user` |
| `MARIADB_PASSWORD` | MariaDB password | `secret` |
#end
#if($defaultDatasourceVendor == "ORACLE")
| `JDBC_ORACLE_URL` | Oracle URL (default) | `jdbc:oracle:thin:@localhost:1521/FREEPDB1` |
| `ORACLE_USERNAME` | Oracle username | `camelbee_user` |
| `ORACLE_PASSWORD` | Oracle password | `secret` |
#end
#if($defaultDatasourceVendor == "MSSQL")
| `JDBC_MSSQL_URL` | SQL Server URL (default) | `jdbc:sqlserver://localhost:1433;databaseName=CAMELBEE_DATABASE` |
| `MSSQL_USERNAME` | SQL Server username | `camelbee_user` |
| `MSSQL_PASSWORD` | SQL Server password | `secret` |
#end
#if($defaultDatasourceVendor == "DB2")
| `JDBC_DB2_URL` | DB2 URL (default) | `jdbc:db2://localhost:50000/CAMELDB` |
| `DB2_USERNAME` | DB2 username | `camelbee_user` |
| `DB2_PASSWORD` | DB2 password | `secret` |
#end
## Additional datasources (when multiple vendors are configured)
#if($uniqueVendorsCount > 1)
#if($defaultDatasourceVendor != "POSTGRESQL" && (($hasInterfaceSqlVendor && $interfaceSqlVendor == "POSTGRESQL") || ($hasInterfaceJpaVendor && $interfaceJpaVendor == "POSTGRESQL") || ($hasBackendSqlVendor && $backendSqlVendor == "POSTGRESQL") || ($hasBackendJpaVendor && $backendJpaVendor == "POSTGRESQL")))
| `JDBC_POSTGRESQL_URL` | PostgreSQL URL | `jdbc:postgresql://localhost:5432/CAMELBEE_DATABASE` |
| `POSTGRESQL_USERNAME` | PostgreSQL username | `camelbee_user` |
| `POSTGRESQL_PASSWORD` | PostgreSQL password | `secret` |
#end
#if($defaultDatasourceVendor != "MYSQL" && (($hasInterfaceSqlVendor && $interfaceSqlVendor == "MYSQL") || ($hasInterfaceJpaVendor && $interfaceJpaVendor == "MYSQL") || ($hasBackendSqlVendor && $backendSqlVendor == "MYSQL") || ($hasBackendJpaVendor && $backendJpaVendor == "MYSQL")))
| `JDBC_MYSQL_URL` | MySQL URL | `jdbc:mysql://localhost:3307/CAMELBEE_DATABASE` |
| `MYSQL_USERNAME` | MySQL username | `camelbee_user` |
| `MYSQL_PASSWORD` | MySQL password | `secret` |
#end
#if($defaultDatasourceVendor != "MARIADB" && (($hasInterfaceSqlVendor && $interfaceSqlVendor == "MARIADB") || ($hasInterfaceJpaVendor && $interfaceJpaVendor == "MARIADB") || ($hasBackendSqlVendor && $backendSqlVendor == "MARIADB") || ($hasBackendJpaVendor && $backendJpaVendor == "MARIADB")))
| `JDBC_MARIADB_URL` | MariaDB URL | `jdbc:mariadb://localhost:3306/CAMELBEE_DATABASE` |
| `MARIADB_USERNAME` | MariaDB username | `camelbee_user` |
| `MARIADB_PASSWORD` | MariaDB password | `secret` |
#end
#if($defaultDatasourceVendor != "ORACLE" && (($hasInterfaceSqlVendor && $interfaceSqlVendor == "ORACLE") || ($hasInterfaceJpaVendor && $interfaceJpaVendor == "ORACLE") || ($hasBackendSqlVendor && $backendSqlVendor == "ORACLE") || ($hasBackendJpaVendor && $backendJpaVendor == "ORACLE")))
| `JDBC_ORACLE_URL` | Oracle URL | `jdbc:oracle:thin:@localhost:1521/FREEPDB1` |
| `ORACLE_USERNAME` | Oracle username | `camelbee_user` |
| `ORACLE_PASSWORD` | Oracle password | `secret` |
#end
#if($defaultDatasourceVendor != "MSSQL" && (($hasInterfaceSqlVendor && $interfaceSqlVendor == "MSSQL") || ($hasInterfaceJpaVendor && $interfaceJpaVendor == "MSSQL") || ($hasBackendSqlVendor && $backendSqlVendor == "MSSQL") || ($hasBackendJpaVendor && $backendJpaVendor == "MSSQL")))
| `JDBC_MSSQL_URL` | SQL Server URL | `jdbc:sqlserver://localhost:1433;databaseName=CAMELBEE_DATABASE` |
| `MSSQL_USERNAME` | SQL Server username | `camelbee_user` |
| `MSSQL_PASSWORD` | SQL Server password | `secret` |
#end
#if($defaultDatasourceVendor != "DB2" && (($hasInterfaceSqlVendor && $interfaceSqlVendor == "DB2") || ($hasInterfaceJpaVendor && $interfaceJpaVendor == "DB2") || ($hasBackendSqlVendor && $backendSqlVendor == "DB2") || ($hasBackendJpaVendor && $backendJpaVendor == "DB2")))
| `JDBC_DB2_URL` | DB2 URL | `jdbc:db2://localhost:50000/CAMELDB` |
| `DB2_USERNAME` | DB2 username | `camelbee_user` |
| `DB2_PASSWORD` | DB2 password | `secret` |
#end
#end
#end
#if($interfaces.contains("KAFKA") || $backends.contains("KAFKA"))
| `KAFKA_URL` | Kafka brokers | `localhost:9092` |
#end
#if($interfaces.contains("JMS") || $backends.contains("JMS"))
| `JMS_URL` | Artemis broker URL | `tcp://localhost:61616` |
| `JMS_USERNAME` | JMS username | `artemis` |
| `JMS_PASSWORD` | JMS password | `artemis` |
#end
#if($interfaces.contains("AMQP") || $backends.contains("AMQP"))
| `AMQP_URL` | AMQP broker URL | `amqp://localhost:5672` |
| `AMQP_USERNAME` | AMQP username | `camelbee` |
| `AMQP_PASSWORD` | AMQP password | `password` |
#end
#if($interfaces.contains("AWSS3") || $backends.contains("AWSS3"))
| `AWS_ACCESS_KEY_ID` | AWS access key | - |
| `AWS_SECRET_ACCESS_KEY` | AWS secret key | - |
| `AWS_REGION` | AWS region | `us-east-1` |
| `BUCKET_ENDPOINT` | S3 endpoint (LocalStack) | `http://localhost:4566` |
#end
#if($backends.contains("REST"))
| `BACKEND_REST_URL` | Backend REST URL | `http://localhost:8091` |
#end
#if($backends.contains("SOAP"))
| `BACKEND_SOAP_URL` | Backend SOAP URL | `http://localhost:8091` |
#end
#if($backends.contains("GRPC"))
| `BACKEND_GRPC_URL` | Backend gRPC URL | `localhost:8091` |
#end
#if($interfaces.contains("WEBSOCKET"))
| `CAMELBEE_WEBSOCKET_SERVER_ALLOWED_ORIGIN_PATTERN` | Regular expression for the websites that may open the WebSocket | `.*` (every website) |
#if($interfaceWebsocketDetails.contains("OAUTH"))
| `CAMELBEE_WEBSOCKET_SERVER_LOGIN_TIMEOUT` | Seconds a WebSocket client has to log in | `10` |
#end
#end
#if($interfacesDetails.contains("OAUTH"))
| `CAMELBEE_SECURITY_JWT_ISSUER` | OAuth2 issuer URI | `http://localhost:8085/realms/camelbee` |
| `CAMELBEE_SECURITY_JWKS_URL` | JWKS URL | `http://localhost:8085/realms/camelbee/protocol/openid-connect/certs` |
#end
| `CAMELBEE_AUTH_ENABLED` | Require a login for the CamelBee UI / REST API | `true` |
| `CAMELBEE_USERNAME` | CamelBee UI login name | `camelbee` |
| `CAMELBEE_PASSWORD` | CamelBee UI password — unset means one is generated per start and logged | *(generated)* |
| `CAMELBEE_SESSION_TIMEOUT` | CamelBee UI idle window (ms) | `120000` |
| `CAMELBEE_TRACER_MAX_TOTAL_SIZE` | Memory for all traced messages together (`0` = no limit) | `50MB` |
| `CAMELBEE_MCP_ENABLED` | Lets an AI agent use the debugger | `false` |
| `CAMELBEE_MCP_TOKEN` | Token the agent has to send; unset means one is generated per start and logged | *(generated)* |
| `CAMELBEE_MCP_TRIGGER_ENABLED` | Lets the agent send test messages to `direct:` and `seda:` routes | `false` |
| `CAMELBEE_CODE_ENABLED` | Shows the code and settings of the routes in the UI | `false` |
| `CAMELBEE_VOICE_ENABLED` | Lets the chat offer the microphone and reading aloud | `true` |

$h3 Profiles

| Profile | Description |
|---------|-------------|
| `default` | Development settings |
| `test` | Unit test settings |
| `itest` | Integration test settings |

```bash
./mvnw quarkus:dev -Dquarkus.profile=itest
```
$h2 Logging

This microservice uses Quarkus logging with JSON format support for production environments and async logging for performance.

**Log Levels:**

Default log levels are configured in `application.yaml`:
```yaml
quarkus:
  log:
    level: WARN                          # Root log level
    category:
      "io.camelbee":
        level: WARN                      # CamelBee framework logs
      "org.apache.camel":
        level: WARN                      # Apache Camel logs
      "org.apache.camel.component.http":
        level: WARN                      # HTTP component logs
```

**Changing Log Levels:**
```yaml
# For development - more verbose logging
quarkus:
  log:
    level: INFO
    category:
      "com.mycompany":
        level: DEBUG                     # Your application logs
      "org.apache.camel":
        level: INFO
```

Or at runtime via environment variable:
```bash
./mvnw quarkus:dev -Dquarkus.log.level=DEBUG
```

**Async Logging (Performance):**

Async logging is enabled by default to prevent blocking on I/O:
```yaml
quarkus:
  log:
    console:
      async:
        enabled: true                    # Non-blocking log writes
        overflow: discard                # Discard logs if queue is full (don't block)
```

**JSON Log Format:**

JSON logging is pre-configured for production/cloud environments:
```yaml
quarkus:
  log:
    console:
      json:
        enabled: true
        # ELK-compatible field names
        key-overrides: "TIMESTAMP=@timestamp,LOGGER_NAME=logger_name"
        mdc:
          flat-fields: true              # MDC context (correlation IDs, etc.) at root level
        # Left out for cleaner output
        excluded-keys: ndc,threadId,hostName,sequence,processName,processId,loggerClassName,threadName
```

**Sample JSON Log Output:**
```json
{
  "@timestamp": "2024-01-15T10:30:45.123Z",
  "level": "INFO",
  "logger_name": "com.mycompany.routes.consumer.rest.RestConsumerRoute",
  "message": "Processing order ORD-001",
  "camel.breadcrumbId": "abc-123-def",
  "camel.routeId": "rest-create-order",
  "camel.exchangeId": "exchange-456"
}
```

**MDC Context (Automatic):**

CamelBee automatically adds MDC fields to all log entries when `route-configurer-enabled: true`:

| MDC Field | Description |
|-----------|-------------|
| `camel.breadcrumbId` | Unique ID for tracking requests across routes |
| `camel.routeId` | Current route ID |
| `camel.exchangeId` | Camel exchange ID |

**Profile-Specific Logging:**
```yaml
# Test profile - plain text logging for readability
"%test":
  quarkus:
    log:
      level: DEBUG
      json:
        console:
          enable: false                  # Disable JSON in tests

# Integration test profile
"%itest":
  quarkus:
    log:
      level: DEBUG
      json:
        console:
          enable: false
```

**Disabling JSON Logging (Development):**

For local development, you may prefer plain text logs:
```yaml
quarkus:
  log:
    console:
      json:
        enabled: false
```

Or via environment variable:
```bash
./mvnw quarkus:dev -Dquarkus.log.console.json.enabled=false
```

**Log Output Destinations:**

| Destination | Configuration |
|-------------|---------------|
| Console | Enabled by default |
| File | `quarkus.log.file.enable=true` |
| Syslog | `quarkus.log.syslog.enable=true` |

> **Tip:** For production deployments with ELK/Splunk/CloudWatch, keep JSON logging enabled. The `@timestamp` field and flat MDC fields are compatible with most log aggregation systems.


$h2 Project Structure


```
${artifactId}/
├── src/
│   ├── main/
│   │   ├── docker/
│   │   │   ├── Dockerfile.jvm
│   │   │   ├── Dockerfile.legacy-jar
│   │   │   ├── Dockerfile.native
│   │   │   └── Dockerfile.native-micro
│   │   ├── java/${packagePath}/
│   │   │   ├── config/                     # Configuration classes
│   │   │   ├── constants/                  # Constants
│   │   │   ├── exception/                  # Exception handling
#if($interfaces.contains("REST") || $interfaces.contains("GRPC") || $interfaces.contains("GRAPHQL") || $interfaces.contains("MCP") || $interfaces.contains("SOAP") || $interfaces.contains("WEBSOCKET"))
│   │   │   │   ├── response/               # Error response formatter classes
#if($interfaces.contains("REST")) 
│   │   │   │   │    ├── RestErrorResponseFormatter.java      # Rest error response formatter
#end
#if($interfaces.contains("GRPC")) 
│   │   │   │   │    ├── GrpcErrorResponseFormatter.java      # Grpc error response formatter
#end
#if($interfaces.contains("GRAPHQL")) 
│   │   │   │   │    ├── GraphqlErrorResponseFormatter.java   # Graphql error response formatter
#end
#if($interfaces.contains("MCP")) 
│   │   │   │   │    ├── McpErrorResponseFormatter.java       # Mcp error response formatter
#end
#if($interfaces.contains("SOAP")) 
│   │   │   │   │    ├── SoapErrorResponseFormatter.java      # Soap error response formatter
#end
#if($interfaces.contains("WEBSOCKET")) 
│   │   │   │   │    ├── WebsocketErrorResponseFormatter.java # Websocket error response formatter
#end
#end
│   │   │   │   ├── DataNotFoundException.java
│   │   │   │   ├── ErrorMeta.java
│   │   │   │   ├── GenericExceptionHandler.java
│   │   │   │   ├── GlobalErrorProcessor.java
#if($interfaces.contains("GRAPHQL"))
│   │   │   │   ├── GraphQlErrorException.java
#end
│   │   │   │   └── ...
│   │   │   ├── mapper/                     # MapStruct mappers
│   │   │   │   ├── api/                    # API model mappers
│   │   │   │   └── infra/                  # Infrastructure mappers
│   │   │   ├── model/
│   │   │   │   ├── api/                    # API models (per format)
│   │   │   │   ├── domain/                 # Domain models
│   │   │   │   └── infra/                  # Infrastructure models
│   │   │   ├── routes/
│   │   │   │   ├── consumer/               # Interface routes (inbound)
│   │   │   │   ├── central/                # Business logic routes
│   │   │   │   └── producer/               # Backend routes (outbound)
│   │   │   └── utils/                      # Utils
│   │   └── resources/
#if($interfacesDetails.contains("AVRO"))
│   │       ├── avro/
│   │       │   └── order.avsc              # Avro schema (API)
#end
#if(!$backends.equals("MOCK"))
│   │       ├── backends/
#if($backendsDetails.contains("AVRO"))
│   │       │   ├── avro/
│   │       │   │   └── purchase.avsc       # Avro schema (Backend)
#end
#if($backends.contains("GRPC"))
│   │       │   ├── grpc/
│   │       │   │   └── purchase-service.proto  # gRPC proto (Backend)
#end
#if( !$backends.contains("REST") && $backendsDetails.contains("JSON"))
│   │       │   ├── json/
│   │       │   │   └── purchase.yaml      # Json schema (Backend)
#end
#if($backends.contains("REST"))
│   │       │   ├── openapi/
│   │       │   │   └── purchase-api.yaml   # OpenAPI spec (Backend)
#end
#if($backendsDetails.contains("PROTO"))
│   │       │   ├── proto/
│   │       │   │   └── purchase.proto      # Proto schema (Backend)
#end
#if($backends.contains("SQL"))
│   │       │   ├── sql/                    # SQL scripts (Backend)
│   │       │   │   ├── insert-purchase.sql
│   │       │   │   ├── get-purchase.sql
│   │       │   │   ├── list-purchases.sql
│   │       │   │   ├── update-purchase.sql
│   │       │   │   ├── delete-purchase.sql
│   │       │   │   └── ...
#end
#if($backends.contains("SOAP"))
│   │       │   ├── wsdl/
│   │       │   │   └── PurchaseService.wsdl  # WSDL (Backend)
#end
#if($backendsDetails.contains("XML"))
│   │       │   └── xml/
│   │       │       ├── bindings.xjb
│   │       │       └── purchase.xsd
#end
#end
#if($interfaces.contains("GRAPHQL"))
│   │       ├── graphql/
│   │       │   └── order-service.graphqls  # GraphQL schema
#end
#if($interfaces.contains("GRPC"))
│   │       ├── grpc/
│   │       │   └── order-service.proto     # gRPC proto (API)
#end
#if( !$interfaces.contains("REST") && ($interfacesDetails.contains("JSON") || $interfacesDetails.contains("CSVJ")))
│   │       ├── json/
│   │       │   └── order.yaml             # Json schema (API)
#end
#if($interfaces.contains("MCP"))
│   │       ├── mcp/
│   │       │   ├── protocol/resources/     # MCP resources
│   │       │   │   ├── api-guide.md
│   │       │   │   ├── order-model.json
│   │       │   │   ├── status-transitions.json
│   │       │   │   └── tool-examples.json
│   │       │   ├── initialize_response.json
│   │       │   ├── tools_list_response.json
│   │       │   └── order-mcp-api.yaml     # MCP OpenAPI spec (API)
#end
#if( $interfaces.contains("REST"))
│   │       ├── openapi/
│   │       │   └── order-api.yaml          # OpenAPI spec (API)
#end
#if($interfacesDetails.contains("PROTO"))
│   │       ├── proto/
│   │       │   └── order.proto             # Protobuf schema (API)
#end
#if($interfaces.contains("SQL"))
│   │       ├── sql/                        # SQL scripts (API/Consumer)
│   │       │   ├── insertOrderEventResult.sql
│   │       │   ├── getOrderEvents.sql
│   │       │   └── deleteOrderEvent.sql
#end
#if($interfaces.contains("SOAP"))
│   │       ├── wsdl/
│   │       │   ├── bindings.xml
│   │       │   └── OrderService.wsdl       # WSDL (API)
#end
#if($interfacesDetails.contains("XML"))
│   │       ├── xml/
│   │       │   ├── bindings.xjb
│   │       │   └── order.xsd               # XSD schema (API)
#end
│   │       └── application.yaml
│   │
│   ├── test/                               # Unit Tests
│   │   └── java/${packagePath}/
│   │       ├── mapper/                     # Mapper unit tests
│   │       ├── routes/
│   │       │   ├── UnitTest.java           # Base unit test
│   │       │   └── central/                # Central route unit tests
│   │       │       └── Central{OperationName}RouteUnitTest.java
│   │       └── utils/testdata/             # Test data producers
│   │           ├── BaseDomainTestDataProducer.java
#if($interfacesOperations.contains("CRO"))
│   │           ├── CreateOrderDomainTestDataProducer.java
#end
#if($interfacesOperations.contains("CRB"))
│   │           ├── CreateOrdersBatchDomainTestDataProducer.java
#end
#if($interfacesOperations.contains("GEO"))
│   │           ├── GetOrderDomainTestDataProducer.java
#end
#if($interfacesOperations.contains("LSO"))
│   │           ├── ListOrdersDomainTestDataProducer.java
#end
#if($interfacesOperations.contains("REO"))
│   │           ├── ReplaceOrderDomainTestDataProducer.java
#end
#if($interfacesOperations.contains("UPO"))
│   │           ├── UpdateOrderDomainTestDataProducer.java
#end
#if($interfacesOperations.contains("DEO"))
│   │           ├── DeleteOrderDomainTestDataProducer.java
#end
│   │           └── ...
│   │
│   └── integration-test/                   # Integration Tests
│       ├── java/${packagePath}/itest/
#if($interfaces.contains("AMQP"))
│       │   ├── amqp/                       # AMQP integration tests
#end
#if($interfaces.contains("FILE"))
│       │   ├── file/                       # File integration tests
#end
#if($interfaces.contains("GRAPHQL"))
│       │   ├── graphql/                    # GraphQL integration tests
#end
#if($interfaces.contains("GRPC"))
│       │   ├── grpc/                       # gRPC integration tests
#end
#if($interfaces.contains("JMS"))
│       │   ├── jms/                        # JMS integration tests
#end
#if($interfaces.contains("JPA"))
│       │   ├── jpa/                        # JPA integration tests
#end
#if($interfaces.contains("KAFKA"))
│       │   ├── kafka/                      # Kafka integration tests
#end
#if($interfaces.contains("MCP"))
│       │   ├── mcp/                        # MCP integration tests
#end
#if($interfaces.contains("REST"))
│       │   ├── rest/                       # REST integration tests
#end
#if($interfaces.contains("SOAP"))
│       │   ├── soap/                       # SOAP integration tests
#end
#if($interfaces.contains("SQL"))
│       │   ├── sql/                        # SQL integration tests
#end
#if($interfaces.contains("WEBSOCKET"))
│       │   ├── websocket/                  # WebSocket integration tests
#end
│       │   ├── IntegrationTest.java        # Base integration test
│       │   ├── IntegrationTestProfile.java # Test profile
#if($hasAnyTestContainerDockerService)
│       │   ├── TestContainerConfiguration.java
#end
│       │   └── utils/
│       │       └── testdata/               # Test data producers (per format)
│       │           ├── MultiFormatTestDataGenerator.java  # Main util class to produce all the tests data
#if($interfacesDetails.contains("JSON"))
│       │           ├── JsonOrderDataProducerApi.java
#end
#if($backendsDetails.contains("JSON"))
│       │           ├── JsonPurchaseDataProducerApi.java
#end
#if($interfacesDetails.contains("XML"))
│       │           ├── XmlOrderDataProducerApi.java
#end
#if($backendsDetails.contains("XML"))
│       │           ├── XmlPurchaseDataProducerApi.java
#end
#if($interfacesDetails.contains("PROTO"))
│       │           ├── ProtoOrderDataProducerApi.java
#end
#if($backendsDetails.contains("PROTO"))
│       │           ├── ProtoPurchaseDataProducerApi.java
#end
#if($interfacesDetails.contains("AVRO"))
│       │           ├── AvroOrderDataProducerApi.java
#end
#if($backendsDetails.contains("AVRO"))
│       │           ├── AvroPurchaseDataProducerApi.java
#end
#if($interfacesDetails.contains("CSV") || $backendsDetails.contains("CSV"))
│       │           ├── CsvDataProducerApi.java
#end
#if($interfaces.contains("SOAP"))
│       │           ├── SoapOrderDataProducerApi.java
#end
#if($backends.contains("SOAP"))
│       │           ├── SoapPurchaseDataProducerApi.java
#end
#if($interfaces.contains("GRPC"))
│       │           ├── GrpcOrderDataProducerApi.java
#end
#if($backends.contains("GRPC"))
│       │           ├── GrpcPurchaseDataProducerApi.java
#end
#if($interfaces.contains("GRAPHQL"))
│       │           ├── GraphqlOrderDataProducerApi.java
#end
#if($interfaces.contains("MCP"))
│       │           ├── McpOrderDataProducerApi.java
#end
│       │           └── ...
│       └── resources/
#if($hasAnyTestContainerDockerService)
#if( $interfaces.contains("SQL") || $backends.contains("SQL") || $interfaces.contains("JPA") ||  $backends.contains("JPA"))
│           ├── backend.sql/
│           │   └── reset-${dbVendor}.sql    # Database reset script
#end
#end
│           ├── data.inttest/
│           │   ├── api/                    # API test data (per format)
#if($interfacesDetails.contains("AVRO"))
│           │   │   ├── avro/
#end
#if($interfacesDetails.contains("CSV"))
│           │   │   ├── csv/
#end
#if($interfaces.contains("GRAPHQL"))
│           │   │   ├── graphql/
#end
#if($interfaces.contains("GRPC"))
│           │   │   ├── grpc/
#end
#if($interfacesDetails.contains("JSON"))
│           │   │   ├── json/
#end
#if($interfaces.contains("MCP"))
│           │   │   ├── mcp/
#end
#if($interfacesDetails.contains("PROTO"))
│           │   │   ├── proto/
#end
#if($interfaces.contains("SOAP"))
│           │   │   ├── soap/
#end
#if($interfacesDetails.contains("XML"))
│           │   │   └── xml/
#end
│           │   └── infra/                  # Backend test data (per format)
#if($backendsDetails.contains("AVRO"))
│           │       ├── avro/
#end
#if($backends.contains("GRPC"))
│           │       ├── grpc/
#end
#if($backendsDetails.contains("JSON"))
│           │       ├── json/
#end
#if($backendsDetails.contains("PROTO"))
│           │       ├── proto/
#end
#if($backends.contains("SOAP"))
│           │       ├── soap/
#end
#if($backendsDetails.contains("XML"))
│           │       └── xml/
#end
#if($hasAnyTestContainerDockerService)
│           ├── docker/                     # Docker configs for tests
#if($interfaces.contains("JMS") || $backends.contains("JMS"))
│           │   ├── artemis/                # JMS backend
│           │   │   └── broker.xml
#end
#if($interfaces.contains("SQL") || $backends.contains("SQL") || $interfaces.contains("JPA") || $backends.contains("JPA"))
│           │   ├── jdbc.{dbVendor}/        # flyway migration scripts
│           │   │   ├── R__Verify_Ready.sql
│           │   │   ├── V1__Create_User.sql
│           │   │   └── V2__Create_Tables.sql
#end
#if($interfacesDetails.contains("OAUTH"))
│           │   ├── keycloak/                # if OAUTH enabled
│           │   │   └── realm-import.json
#end
#if($interfaces.contains("AMQP") || $backends.contains("AMQP"))
│           │   └── qpid/                   # AMQP backend
│           │       └── default.json
#end
#if($backends.contains("REST") || $backends.contains("SOAP") || $backends.contains("GRPC"))
│           ├── wiremock/                   # WireMock stubs
│           │   ├── __files/                # Response files
#if($backends.contains("GRPC"))
│           │   │   ├── grpc/
#end
#if($backends.contains("REST"))
│           │   │   ├── rest/
#if($backendRestDetails.contains("AVRO"))
│           │   │   │   ├── avro/
#end
#if($backendRestDetails.contains("JSON"))
│           │   │   │   ├── json/
#end
#if($backendRestDetails.contains("PROTO"))
│           │   │   │   ├── proto/
#end
#if($backendRestDetails.contains("XML"))
│           │   │   │   └── xml/
#end
#end
#if($backends.contains("SOAP"))
│           │   │   └── soap/
#end
#if($backends.contains("GRPC"))
│           │   ├── extensions/
│           │   │   └── wiremock-grpc-extension-standalone-0.8.0.jar    # Needed for wiremock to mock gRPC backend
│           │   ├── grpc/
│           │   │   ├── purchase-service.proto                          # Mock gRPC backend
│           │   │   └── services.dsc
#end
│           │   └── mappings/               # WireMock mappings
#if($backends.contains("GRPC"))
│           │       ├── grpc/
#end
#if($backends.contains("REST"))
│           │       ├── rest/
#end
#if($backends.contains("SOAP"))
│           │       └── soap/
#end
#end
│           └── compose-backends.yml        # Docker Compose for test backends
#end
├── pom.xml
├── docker-compose.yml
├── docker-compose-native.yml
└── README.md

```

$h2 Development

$h3 Build
```bash
# Standard JAR (produces quarkus-run.jar in target/quarkus-app/)
./mvnw package

# Über-JAR
./mvnw package -Dquarkus.package.jar.type=uber-jar

# Native executable (requires GraalVM 25)
./mvnw package -Dnative

# Native executable without GraalVM (builds in container)
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

$h3 Run Packaged Application
```bash
# Run standard JAR
java -jar target/quarkus-app/quarkus-run.jar

# Run über-JAR
java -jar target/*-runner.jar
```

$h3 Test
```bash
# Run unit tests only
./mvnw test

# Run integration tests only (with coverage)
./mvnw jacoco:prepare-agent failsafe:integration-test failsafe:verify surefire-report:failsafe-report-only jacoco:report

# Run all tests (unit + integration)
./mvnw verify

# Run all tests with coverage report
./mvnw verify jacoco:report
# Report: target/site/jacoco/index.html
```

> **Note:** `-DskipTests` skips **all** tests (both unit and integration tests). Use it only when you want to build without running any tests.

| Command | Unit Tests | Integration Tests |
|---------|------------|-------------------|
| `./mvnw test` | ✅ | ❌ |
| `./mvnw verify` | ✅ | ✅ |
| `./mvnw verify -DskipTests` | ❌ | ❌ |
| `./mvnw jacoco:prepare-agent failsafe:integration-test ...` | ❌ | ✅ |

$h2 Testing

This project includes comprehensive unit and integration tests.

$h3 Unit Tests

Located in `src/test/java/`, these tests verify individual components in isolation.

| Test                               | Description               |
|------------------------------------|---------------------------|
| `routes/UnitTest.java`             | Base Unit Test class      |
| `routes/central/Central{OperationName}Test.java` | Central route logic tests |
| `mapper/*Test.java`                | MapStruct mapper tests    |

**Test Data Producers:**

| Class | Purpose |
|-------|---------|
| `BaseDomainTestDataProducer` | Base class for test data |
#if($interfacesOperations.contains("CRO"))
| `CreateOrderDomainTestDataProducer` | Create order test data |
#end
#if($interfacesOperations.contains("CRB"))
| `CreateOrdersBatchDomainTestDataProducer` | Create order test data |
#end
#if($interfacesOperations.contains("GEO"))
| `GetOrderDomainTestDataProducer` | Get order test data |
#end
#if($interfacesOperations.contains("LSO"))
| `ListOrdersDomainTestDataProducer` | List orders test data |
#end
#if($interfacesOperations.contains("UPO"))
| `UpdateOrderDomainTestDataProducer` | Update order test data |
#end
#if($interfacesOperations.contains("REO"))
| `ReplaceOrderDomainTestDataProducer` | Replace order test data |
#end
#if($interfacesOperations.contains("DEO"))
| `DeleteOrderDomainTestDataProducer` | Delete order test data |
#end

```bash
# Run unit tests
./mvnw test
```

$h3 Integration Tests

Located in `src/integration-test/java/`, these tests verify end-to-end flows with real dependencies using TestContainers.

**Per-Interface Tests:**

| Interface | Test Class Pattern | Description |
|-----------|-------------------|-------------|
#if($interfaces.contains("REST"))
| REST | `RestInterface{OperationName}IntegrationTest` | REST API end-to-end tests |
#end
#if($interfaces.contains("GRPC"))
| gRPC | `GrpcInterface{OperationName}IntegrationTest` | gRPC service tests |
#end
#if($interfaces.contains("GRAPHQL"))
| GraphQL | `GraphqlInterface{OperationName}IntegrationTest` | GraphQL query/mutation tests |
#end
#if($interfaces.contains("SOAP"))
| SOAP | `SoapInterface{OperationName}IntegrationTest` | SOAP web service tests |
#end
#if($interfaces.contains("KAFKA"))
| Kafka | `KafkaInterface{OperationName}IntegrationTest` | Kafka consumer tests |
#end
#if($interfaces.contains("JMS"))
| JMS | `JmsInterface{OperationName}IntegrationTest` | JMS consumer tests |
#end
#if($interfaces.contains("AMQP"))
| AMQP | `AmqpInterface{OperationName}IntegrationTest` | AMQP consumer tests |
#end
#if($interfaces.contains("WEBSOCKET"))
| WebSocket | `WebSocketInterface{OperationName}IntegrationTest` | WebSocket tests |
#end
#if($interfaces.contains("MCP"))
| MCP | `McpInterface{OperationName}IntegrationTest` | MCP tool tests |
#end
#if($interfaces.contains("SQL"))
| SQL | `SqlInterface{OperationName}IntegrationTest` | SQL consumer tests |
#end
#if($interfaces.contains("JPA"))
| JPA | `JpaInterface{OperationName}IntegrationTest` | JPA consumer tests |
#end
#if($interfaces.contains("FILE"))
| File | `FileInterface{OperationName}IntegrationTest` | File consumer tests |
#end

**Test Infrastructure:**

| Component | Location | Purpose |
|-----------|----------|---------|
#if($hasAnyTestContainerDockerService)
| `TestContainerConfiguration` | `itest/` | TestContainers setup |
#end
| `IntegrationTestProfile` | `itest/` | Quarkus test profile |
| `IntegrationTest` | `itest/` | Base test class |
#if($hasAnyTestContainerDockerService)
| `compose-backends.yml` | `resources/` | Docker Compose for backends |
#end

**Test Data Producers (per format):**

| Format | API Producer | Backend Producer |
|--------|--------------|-----------------|
#if($interfacesDetails.contains("JSON") && $backendsDetails.contains("JSON"))
| JSON | `JsonOrderDataProducerApi` | `JsonPurchaseDataProducerInfra` |
#elseif($interfacesDetails.contains("JSON") && !$backendsDetails.contains("JSON"))
| JSON | `JsonOrderDataProducerApi` | - |
#elseif(!$interfacesDetails.contains("JSON") && $backendsDetails.contains("JSON"))
| JSON | -| `JsonPurchaseDataProducerInfra` |
#end
#if($interfacesDetails.contains("XML") && $backendsDetails.contains("XML"))
| XML | `XmlOrderDataProducerApi` | `XmlPurchaseDataProducerInfra` |
#elseif($interfacesDetails.contains("XML") && !$backendsDetails.contains("XML"))
| XML | `XmlOrderDataProducerApi` | - |
#elseif(!$interfacesDetails.contains("XML") && $backendsDetails.contains("XML"))
| XML | -| `XmlPurchaseDataProducerInfra` |
#end
#if($interfacesDetails.contains("PROTO") && $backendsDetails.contains("PROTO"))
| PROTO | `ProtoOrderDataProducerApi` | `ProtoPurchaseDataProducerInfra` |
#elseif($interfacesDetails.contains("PROTO") && !$backendsDetails.contains("PROTO"))
| PROTO | `ProtoOrderDataProducerApi` | - |
#elseif(!$interfacesDetails.contains("PROTO") && $backendsDetails.contains("PROTO"))
| PROTO | -| `ProtoPurchaseDataProducerInfra` |
#end
#if($interfacesDetails.contains("AVRO") && $backendsDetails.contains("AVRO"))
| AVRO | `AvroOrderDataProducerApi` | `AvroPurchaseDataProducerInfra` |
#elseif($interfacesDetails.contains("AVRO") && !$backendsDetails.contains("AVRO"))
| AVRO | `AvroOrderDataProducerApi` | - |
#elseif(!$interfacesDetails.contains("AVRO") && $backendsDetails.contains("AVRO"))
| AVRO | -| `AvroPurchaseDataProducerInfra` |
#end
#if($interfaces.contains("GRAPHQL"))
| GraphQL | `GraphqlOrderDataProducerApi` | - |
#end
#if($interfaces.contains("GRPC"))
| gRPC | `GrpcOrderDataProducerApi` | `GrpcPurchaseDataProducerInfra` |
#end
#if($interfaces.contains("SOAP"))
| SOAP | `SoapOrderDataProducerApi` | `SoapPurchaseDataProducerInfra` |
#end
#if($interfaces.contains("MCP"))
| MCP | `McpOrderDataProducerApi` | - |
#end
]

- `MultiFormatTestDataGenerator` is the **main entry point** that:
- Detects enabled interfaces and formats
- Invokes all applicable API and backend test data producers
- Ensures consistent test datasets across formats

**SerDe Utilities:**

| Class | Purpose |
|-------|---------|
#if($interfacesDetails.contains("JSON") || $backendsDetails.contains("JSON"))
| `JsonSerDe` | JSON serialization/deserialization |
#end
#if($interfacesDetails.contains("XML") || $backendsDetails.contains("XML"))
| `XmlSerDe` | XML serialization/deserialization |
#end
#if($interfacesDetails.contains("PROTO") || $backendsDetails.contains("PROTO"))
| `ProtobufSerDe` | Protobuf serialization/deserialization |
#end
#if($interfacesDetails.contains("AVRO") || $backendsDetails.contains("AVRO"))
| `AvroSerDe` | Avro serialization/deserialization |
#end

#if($backends.contains("REST") || $backends.contains("SOAP") || $backends.contains("GRPC"))
$h3 WireMock Stubs

Backend services are mocked using [WireMock](http://wiremock.org/). Stubs are located in `src/integration-test/resources/wiremock/`.

| Directory | Purpose                                         |
|-----------|-------------------------------------------------|
| `__files/` | Response body files (JSON, XML, Protobuf, Avro) |
| `mappings/` | Request matchers and response definitions       |
#if($backends.contains("GRPC"))
| `grpc/` | gRPC proto and compiled descriptor files |
| `extensions/` | WireMock gRPC extension JAR |
#end

**Stub Structure:**
```
wiremock/
├── __files/                              # Static response bodies
#if($backends.contains("GRPC"))
│   ├── grpc/                             # gRPC response payloads
│   │   └── ...
#end
#if($backends.contains("REST"))
│   ├── rest/                             # REST response payloads
│   │   └── ...
#end
#if($backends.contains("SOAP"))
│   └── soap/                             # SOAP response envelopes
│       └── ...
#end
#if($backends.contains("GRPC"))
├── extensions/                           # WireMock plugins
│   └── wiremock-grpc-extension-standalone-0.8.0.jar
├── grpc/                                 # gRPC service definitions
│   ├── purchase-service.proto            # Proto source file
│   └── services.dsc                      # Compiled descriptor
#end
└── mappings/                             # Request/response mappings
#if($backends.contains("GRPC"))
    ├── grpc/                             # gRPC method stubs
    │   └── ...
#end
#if($backends.contains("REST"))
    ├── rest/                             # REST endpoint stubs
    │   └── ...
#end
#if($backends.contains("SOAP"))
    └── soap/                             # SOAP operation stubs
        └── ...
#end
```

**Adding New Stubs:**

1. Add response body to `__files/<protocol>/`
2. Add mapping definition to `mappings/<protocol>/`
3. Restart WireMock or tests to pick up changes

**WireMock Admin UI:** `http://localhost:8091/__admin/mappings`

#end
$h3 Running Integration Tests

Integration tests use **TestContainers** which automatically starts all required backend services from `compose-backends.yml`.
```bash
# Run integration tests (TestContainers starts backends automatically)
./mvnw jacoco:prepare-agent failsafe:integration-test failsafe:verify surefire-report:failsafe-report-only jacoco:report
```

> **Note:** Docker must be running. TestContainers will automatically:
> - Start all services defined in `compose-backends.yml`
> - Wait for services to be healthy
> - Run the tests
> - Stop and clean up all containers

**Manual backend startup (optional - for local development/debugging):**

```bash
# Start backends manually for local development
docker compose -f src/integration-test/resources/compose-backends.yml up -d

# Run application in dev mode
./mvnw quarkus:dev

# Stop backends when done
docker compose -f src/integration-test/resources/compose-backends.yml down
```
$h3 Black-Box Tests

Black-box tests validate the fully **dockerized** application end-to-end. Unlike integration tests which embed the application, black-box tests build a Docker image from the application and test it externally via HTTP using RestAssured.

**Prerequisites:**
- Docker must be running
- The application must be packaged first (the Docker image is built from `target/`)

```bash
# Step 1: Build the application jar (JVM mode)
./mvnw package -DskipTests

# Step 2: Run black-box tests (TestContainers builds the Docker image and starts all services)
./mvnw verify -Pblack-box-test
```

**For Quarkus native mode:**

```bash
# Step 1: Build the native executable
./mvnw package -Dnative -DskipTests

or 

./mvnw package -Dnative -DskipTests -Dquarkus.native.container-build=true

# Step 2: Run black-box tests against the native image
./mvnw verify -Pblack-box-test -Dbbtest.native=true

```

> **Note:** The black-box test profile uses TestContainers to:
> - Build the application Docker image from the appropriate Dockerfile (JVM or native)
> - Start all backend services from `compose-backends.yml`
> - Wait for the application health endpoint to be ready
> - Run tests against the dockerized application
> - Stop and clean up all containers

**Memory Tuning (JVM mode):**

The Docker Compose files (`compose-blackbox.yml`, `docker-compose.yml`) include JVM memory settings via `JAVA_OPTS`. If your microservice has many interfaces and backends, you may need to increase these values:

| Setting | Default | Many Technologies |
|---|---|---|
| `MetaspaceSize` | 512m | Increase if OOM Metaspace errors |
| `MaxMetaspaceSize` | 1024m | Increase if OOM Metaspace errors |
| Container `memory` limit | 4G | Increase if needed |

Adjust these in the `environment` and `deploy.resources` sections of the compose files. Native mode does not use JVM metaspace and typically requires less memory.

$h3 Test Coverage

```bash
# Generate coverage report
./mvnw verify jacoco:report

# Report location
open target/site/jacoco/index.html
```

$h3 Quality Checks

This project inherits from the [CamelBee parent POM](https://github.com/camelbee/camelbee/blob/main/parent/pom.xml) which includes pre-configured static code analysis tools.

**Configuration Inheritance:**

The quality tool configurations are centralized in the [io.camelbee:common](https://github.com/camelbee/camelbee/tree/main/common) module:
```
common/
├── config/
│   ├── checkstyle/
│   │   └── google-checks.xml           # Google Java Style rules
│   └── spotbugs/
│       └── exclude.xml                 # SpotBugs exclusion patterns
└── formatter/
    ├── eclipse-java-google-style.xml   # Eclipse formatter config
    └── intellij-java-google-style.xml  # IntelliJ formatter config
```

These configurations are automatically unpacked to `target/` during the build's `validate` phase, ensuring consistent code style across all CamelBee-generated microservices.

**Code Formatting:**

The project uses the [formatter-maven-plugin](https://code.revelc.net/formatter-maven-plugin/) with Google Java Style. Code is automatically formatted during the `validate` phase of every build.
```bash
# Manually format code
./mvnw formatter:format

# Validate formatting without changes
./mvnw formatter:validate
```

**Disabling Formatting for Specific Code Blocks:**

To prevent formatting on specific code sections (e.g., complex SQL strings, DSL builders), use formatter tags:
```java
// @formatter:off
String sql = "SELECT id, name, status " +
             "FROM   orders " +
             "WHERE  status = 'ACTIVE' " +
             "ORDER  BY created_at DESC";
// @formatter:on
```

> **Tip:** The `// @formatter:off` and `// @formatter:on` comments are recognized by both the Maven plugin and most IDEs (IntelliJ, Eclipse, VS Code).

**Available Tools:**

| Tool | Purpose | Official Site |
|------|---------|---------------|
| **Formatter** | Automatically formats Java code according to Google Java Style during build. Ensures consistent code formatting across the team. | [code.revelc.net/formatter-maven-plugin](https://code.revelc.net/formatter-maven-plugin/) |
| **Checkstyle** | Enforces coding style and conventions. Ensures developers write Java code that adheres to a defined coding standard (Google Checks), checking for formatting, naming conventions, and code structure. | [checkstyle.org](https://checkstyle.org/) |
| **PMD** | Detects common programming flaws such as unused variables, empty catch blocks, unnecessary object creation, and copy-paste code (CPD). Works at the source code level. | [pmd.github.io](https://pmd.github.io/) |
| **SpotBugs** | Finds potential bugs in compiled Java bytecode using static analysis. Detects null pointer dereferences, infinite loops, resource leaks, and security vulnerabilities. Successor of FindBugs. | [spotbugs.github.io](https://spotbugs.github.io/) |
| **SonarQube** | Continuous code quality and security analysis platform. Provides a centralized dashboard for tracking code smells, bugs, vulnerabilities, technical debt, and test coverage across projects. | [sonarqube.org](https://www.sonarqube.org/) |

**Run quality checks (local):**
```bash
# Run Checkstyle, PMD, SpotBugs (skip tests for faster feedback)
./mvnw verify -Pquality -DskipTests

# Run individual checks
./mvnw checkstyle:check -Pquality
./mvnw pmd:check -Pquality
./mvnw spotbugs:check -Pquality
```

**SonarQube Analysis (CI/CD):**

SonarQube analysis requires explicitly calling the `sonar:sonar` goal:
```bash
# Run tests with coverage and send to SonarQube
./mvnw clean verify sonar:sonar \
  -Dsonar.host.url=$SONAR_HOST_URL \
  -Dsonar.token=$SONAR_TOKEN

# Run all quality checks + SonarQube analysis
./mvnw clean verify -Pquality sonar:sonar \
  -Dsonar.host.url=$SONAR_HOST_URL \
  -Dsonar.token=$SONAR_TOKEN
```

| Environment Variable | Description | Example |
|---------------------|-------------|---------|
| `SONAR_HOST_URL` | SonarQube server URL | `https://sonarcloud.io` or `http://localhost:9000` |
| `SONAR_TOKEN` | Authentication token | Generated from SonarQube/SonarCloud |

> **Note:** The project is configured with `sonar.qualitygate.wait=true`, which means the build will wait for the Quality Gate status and fail if it doesn't pass.

**Reports:**

After running quality checks, reports are generated in `target/site/`:

| Report | Location |
|--------|----------|
| Checkstyle | `target/site/checkstyle.html` |
| PMD | `target/site/pmd.html` |
| SpotBugs | `target/site/spotbugs.html` |
| JaCoCo Coverage | `target/site/jacoco/index.html` |
```bash
# Generate full site report with all quality reports
./mvnw site
```

**Customizing Quality Rules:**

To override the default configurations, create your own config files in your project:
```
${artifactId}/
├── config/
│   ├── checkstyle/
│   │   └── checkstyle.xml              # Your custom Checkstyle rules
│   ├── spotbugs/
│   │   └── exclude.xml                 # Your custom SpotBugs exclusions
│   ├── pmd/
│   │   └── ruleset.xml                 # Your custom PMD rules
│   └── formatter/
│       └── eclipse-formatter.xml       # Your custom formatter config
└── pom.xml
```

Then add the following to your project's `pom.xml` to override the default configurations:
```xml
<build>
  <plugins>

    <!-- Override Formatter config -->
    <plugin>
      <groupId>net.revelc.code.formatter</groupId>
      <artifactId>formatter-maven-plugin</artifactId>
      <configuration>
        <configFile>${project.basedir}/config/formatter/eclipse-formatter.xml</configFile>
      </configuration>
    </plugin>

  </plugins>
</build>

<profiles>
  <profile>
    <id>quality</id>
    <build>
      <plugins>
        
        <!-- Override Checkstyle config -->
        <plugin>
          <groupId>org.apache.maven.plugins</groupId>
          <artifactId>maven-checkstyle-plugin</artifactId>
          <configuration>
            <configLocation>${project.basedir}/config/checkstyle/checkstyle.xml</configLocation>
          </configuration>
        </plugin>

        <!-- Override SpotBugs exclusions -->
        <plugin>
          <groupId>com.github.spotbugs</groupId>
          <artifactId>spotbugs-maven-plugin</artifactId>
          <configuration>
            <excludeFilterFile>${project.basedir}/config/spotbugs/exclude.xml</excludeFilterFile>
          </configuration>
        </plugin>

        <!-- Override PMD rules -->
        <plugin>
          <groupId>org.apache.maven.plugins</groupId>
          <artifactId>maven-pmd-plugin</artifactId>
          <configuration>
            <rulesets>
              <ruleset>${project.basedir}/config/pmd/ruleset.xml</ruleset>
            </rulesets>
          </configuration>
        </plugin>

      </plugins>
    </build>
  </profile>
</profiles>
```

> **Note:** The formatter plugin override goes in the main `<build>` section (runs during `validate` phase), while Checkstyle, PMD, and SpotBugs overrides go inside the `quality` profile.

> **Tip:** You can export formatter settings from your IDE:
> - **Eclipse:** Preferences → Java → Code Style → Formatter → Export
> - **IntelliJ:** Settings → Editor → Code Style → Java → Export (select "Eclipse XML Profile")

**Suppressing Rules Inline:**

You can also suppress specific rules directly in your code using annotations or comments:

| Tool | Suppression Method |
|------|-------------------|
| Formatter | `// @formatter:off` ... `// @formatter:on` |
| Checkstyle | `@SuppressWarnings("checkstyle:MagicNumber")` |
| SpotBugs | `@SuppressFBWarnings("NP_NULL_ON_SOME_PATH")` |
| PMD | `@SuppressWarnings("PMD.UnusedLocalVariable")` |

#if($showAnyPipeline)

$h3 CI/CD Pipelines

This project ships ready-to-run pipeline definitions:

| Provider | File |
|---|---|
#if($showGithubPipeline)
| GitHub Actions | `.github/workflows/build.yml` |
#end
#if($showGitlabPipeline)
| GitLab CI | `.gitlab-ci.yml` |
#end
#if($showJenkinsPipeline)
| Jenkins | `Jenkinsfile` |
#end
#if($showAzurePipeline)
| Azure Pipelines | `azure-pipelines.yml` |
#end

All of them run the same five stages, each a thin wrapper around a Maven command
documented above — so switching CI providers does not change how the project builds:

| Stage | Command |
|---|---|
| build | `./mvnw clean package -DskipTests` |
| unit-test | `./mvnw test` |
| quality | `./mvnw verify -Pquality -DskipTests` |
| integration-test | `./mvnw jacoco:prepare-agent failsafe:integration-test failsafe:verify` |
| black-box-test | `./mvnw package -DskipTests` + `./mvnw verify -Pblack-box-test` |
#if($framework.equals("QUARKUS"))
| native, `build-only` | `./mvnw package -Dnative -DskipTests -Dquarkus.native.container-build=true` |
| native, `build-and-black-box` | the above, then `./mvnw verify -Pblack-box-test -Dbbtest.native=true` |
#end

**Requirements:**

- **JDK 21** —#if($showGithubPipeline || $showGitlabPipeline || $showAzurePipeline) installed by the pipeline itself#end#if(($showGithubPipeline || $showGitlabPipeline || $showAzurePipeline) && $showJenkinsPipeline);#end#if($showJenkinsPipeline) must already be present on the Jenkins agent (or configured as a `jdk21` tool installation)#end.
- **A Docker daemon** for the `integration-test` and `black-box-test` stages (TestContainers).
  GitHub-hosted and Microsoft-hosted `ubuntu-latest` runners provide one out of the box.
#if($showGitlabPipeline)
- **GitLab only:** those two stages default to `when: manual`. TestContainers here starts a
  compose file that bind-mounts init scripts from the repository, which shared `docker:dind`
  runners cannot serve. Use a runner with the shell executor or with `/var/run/docker.sock`
  bind-mounted, then remove the `when: manual` lines. See the comment block at the top of
  `.gitlab-ci.yml`.
#end
#if($showJenkinsPipeline)
- **Jenkins only:** stages run sequentially in one workspace (so `target/` is reused and
  nothing is recompiled), and only the JUnit plugin is needed beyond Pipeline core.
#end

**Native black-box testing (opt-in):** the native stage is off by default — compiling a
native image takes 15-30 minutes, so it never runs on a normal push. When you do trigger
it you choose one of three modes: `skip`, `build-only` (just prove it compiles), or
`build-and-black-box` (compile it, then run the whole black-box suite against the native
image via `-Dbbtest.native=true`, which swaps in `compose-blackbox-native.yml`). This is
the only way to catch native-only failures — missing reflection registrations, resources
not included in the image, serialization that works on the JVM and not in GraalVM.

How to pick the mode:

| Provider | How |
|---|---|
#if($showGithubPipeline)
| GitHub Actions | Actions tab → Run workflow → `native` input |
#end
#if($showGitlabPipeline)
| GitLab CI | run the manual `native-build` **or** `native-black-box-test` job |
#end
#if($showJenkinsPipeline)
| Jenkins | Build with Parameters → `NATIVE_MODE` |
#end
#if($showAzurePipeline)
| Azure Pipelines | Run pipeline → `Quarkus native image` parameter |
#end

The native build and its black-box run share one job/workspace on purpose:
`Dockerfile.native` copies `target/*-runner`, so they cannot be split apart. On GitLab,
where every job gets a fresh workspace, `native-black-box-test` therefore repeats the
native compile rather than depending on `native-build`.

**Optional SonarQube:** every pipeline has a Sonar step that runs only when a `SONAR_TOKEN`
secret / CI variable is set, and skips silently otherwise. Set `SONAR_HOST_URL` too if you
are not using SonarCloud. The `sonar-maven-plugin` is already part of the `quality` profile.
#end

$h2 Deployment

$h3 Docker

The project includes Docker support with multiple Dockerfile options:

**Available Dockerfiles** (`src/main/docker/`):

| Dockerfile | Description |
|------------|-------------|
| `Dockerfile.jvm` | Standard JVM-based image (default) |
| `Dockerfile.legacy-jar` | Legacy JAR packaging |
| `Dockerfile.native` | Native executable image |
| `Dockerfile.native-micro` | Minimal native image |

**Build and Run:**
```bash
# Build the application JAR first
./mvnw package -DskipTests

# Build and run with Docker Compose (includes all backend services)
docker compose up --build -d

# View logs
docker compose logs -f ${artifactId}

# Stop all services
docker compose down
```

**Docker Compose Configuration:**

The root `docker-compose.yaml` automatically includes all backend services and is configured to use the JVM Dockerfile by default:
```yaml
# Backend services are automatically included
include:
  - path: src/integration-test/resources/compose-backends.yml

services:
  ${artifactId}:
    build:
      context: .
      dockerfile: src/main/docker/Dockerfile.jvm
    image: camelbee/${artifactId}
```

This means running `docker compose up` will start both the microservice and all its dependencies (databases, message brokers, mock servers, etc.).

To use a **native image** instead, use `docker-compose-native.yml`:
```yaml
services:
  ${artifactId}:
    build:
      context: .
      dockerfile: src/main/docker/Dockerfile.native
    image: camelbee/${artifactId}
```

> **Note:** Before using the native Dockerfile, you must first build the native executable:
> ```bash
> ./mvnw package -Dnative -Dquarkus.native.container-build=true -DskipTests
> ```

$h3 Native Container
```bash
# Build native executable in container (no GraalVM required)
./mvnw package -Dnative -Dquarkus.native.container-build=true -DskipTests

# Build native container image
docker build -f src/main/docker/Dockerfile.native -t ${artifactId}:native .

# Or use Docker Compose Native
docker compose -f docker-compose-native.yml up --build -d
```

#if($showKubernetes)
$h3 Kubernetes

Plain manifests live in `k8s/` — Deployment, Service, ConfigMap and Secret, nothing else:

```bash
kubectl apply -f k8s/
kubectl get pods -l app=${artifactId}
kubectl logs -l app=${artifactId} -f
```

| File | Contents |
|---|---|
| `k8s/deployment.yaml` | Deployment: image, ports, probes, resources, `envFrom` the ConfigMap + Secret |
| `k8s/service.yaml` | ClusterIP Service exposing the ports this project actually uses |
| `k8s/configmap.yaml` | Every non-secret environment variable this service reads |
| `k8s/secret.yaml` | Every credential it needs — all values empty, as a checklist |

**Before your first apply:**

1. **Replace the image.** `deployment.yaml` refers to `camelbee/${artifactId}:latest`; build with
   `./mvnw package -DskipTests && docker build -f src/main/docker/Dockerfile.jvm -t <registry>/${artifactId}:<tag> .`,
   push it, and use a real tag rather than `latest`.
2. **Point the ConfigMap at your services.** The values are placeholders shaped like
   Kubernetes Service names — they are deliberately NOT the black-box test values, so
   nothing here accidentally points at WireMock or LocalStack.
3. **Fill the Secret through your secret manager.** Every key is present with an empty
   value so you can see what is required; populate it with External Secrets, Sealed
   Secrets, Vault, or `kubectl create secret generic`. Do not commit real values.
4. **Set `CAMELBEE_PASSWORD` in the Secret if you scale past one replica.** The CamelBee
   UI login is on by default, and an unset password means every pod generates its own —
   the UI polls every couple of seconds, so the first poll routed to a different pod logs
   you out. One replica is fine without it: read the generated password from that pod's
   log (`kubectl logs -l app=${artifactId} | grep "Generated password"`). See
   [CamelBee UI login](#camelbee-ui-login).

**What is deliberately not generated:** Ingress, HPA, NetworkPolicy, ServiceMonitor,
PodDisruptionBudget, and any Helm chart or Kustomize overlay. Those depend on your
ingress controller, metrics stack, and conventions — add them next to these files.

$h4 Ports and probes

The manifests are generated from this project's actual configuration, so they already
match it:

| Port | Exposed when |
|---|---|
| 8080 | always (HTTP + health + metrics) |
#if($interfaces.contains("GRPC"))
| 8199 | gRPC interface |
#end
#if($framework.equals("SPRINGBOOT") && $interfaces.contains("WEBSOCKET"))
| 8299 | WebSocket interface |
#end
#if($interfaces.contains("MCP"))
| 8399 | MCP interface |
#end

#if($framework.equals("QUARKUS"))
Probes use Quarkus SmallRye Health: `/health/started`, `/health/live`, `/health/ready`
(rooted at `/health` by `quarkus.smallrye-health.root-path`).
#else
Probes use Spring Boot Actuator at `/health` — note `management.endpoints.web.base-path`
is `/`, so it is **not** `/actuator/health`. Under Kubernetes, Boot also enables the
probe groups `/health/liveness` and `/health/readiness` if you want readiness to be
distinct from liveness.
#end

$h4 Keeping the ConfigMap honest

`k8s/configmap.yaml` and `src/black-box-test/resources/compose-blackbox.yml` set the same
environment variables — the compose file points them at test doubles, the ConfigMap at
your real services. When you add a backend, update both, or the service will start in
Kubernetes with configuration the tests never exercised.
#end

$h2 Monitoring

$h3 Health Checks

| Endpoint | Description |
|----------|-------------|
| `/health` | Overall health |
| `/health/live` | Liveness probe |
| `/health/ready` | Readiness probe |

$h3 Metrics

Prometheus metrics at `/metrics`

$h3 CamelBee Debugger

This microservice includes the **CamelBee embedded debugger UI** for real-time route visualization and message tracing.

**Access:** `http://localhost:8080/camelbee/index.html` (when the app is running)

**Login:** none when you start the stack with `docker compose up` — `docker-compose.yml` sets
`CAMELBEE_AUTH_ENABLED=false` for local debugging. Running the app on the host keeps the gate on:
user `camelbee`, and a password **generated at every start and written to the log**
(`application.yml` ships none on purpose). Grab it from the console, or pin your own with
`export CAMELBEE_PASSWORD=…` before starting. Full details in
[CamelBee UI login](#camelbee-ui-login).

**Features:**
- **Route topology** — interactive graph showing all routes and their connections
- **Message tracing** — see messages flow through routes with color-coded animated visualization
- **Request/response inspection** — headers + body at every processing step
- **Health monitoring** — context, JVM, GC, route health status
- **Metrics charts** — CPU, memory, threads over time
- **Built-in trigger** — fire requests directly from the UI to initiate tracing sessions

**Configuration** (in `application.yml`):
```yaml
camelbee:
  notifier-enabled: true       # Event notification
  tracer-enabled: true          # Message tracing
  tracer-max-idle-time: 60000   # Idle timeout (ms)
  tracer-max-messages-count: 10000  # Message buffer size
  tracer-max-body-length: 100000  # Characters kept of each traced body (0 = all)
  tracer-max-total-size: 50MB  # Memory for all traced messages (0 = no limit)
  auth-enabled: true            # UI + REST API require a login
  username: camelbee            # Login name (not a secret)
  # password:                     Intentionally unset — generated per start and logged
  session-timeout: 120000       # Idle window (ms), refreshed on every request
```

**Quick start:**
```bash
# 1. Start backends
docker compose -f src/integration-test/resources/compose-backends.yml up -d

# 2. Run the application
./mvnw quarkus:dev

# 3. Open debugger UI
open http://localhost:8080/camelbee/index.html
```

For more information, visit [camelbee.io](https://camelbee.io).

$h3 Dev UI

In dev mode, access `/q/dev/` for:
- Configuration inspection
- Camel route visualization
- Health status
- Extension management

$h2 Troubleshooting

#if($hasAnyTestContainerDockerService)
> **Note:** For integration tests, TestContainers automatically manages all backend services.
> The commands below are for **local development** when running the application manually.

**Backend services not running (local development)**

All required backend services are defined in `compose-backends.yml`:

```bash
# Start all backends
docker compose -f src/integration-test/resources/compose-backends.yml up -d

# Check status
docker compose -f src/integration-test/resources/compose-backends.yml ps

# View logs
docker compose -f src/integration-test/resources/compose-backends.yml logs -f

# Stop all backends
docker compose -f src/integration-test/resources/compose-backends.yml down
```

**Included services:**
#if($interfaces.contains("SQL") || $backends.contains("SQL") || $interfaces.contains("JPA") || $backends.contains("JPA"))
#if($defaultDatasourceVendor == "POSTGRESQL")
- PostgreSQL (port 5432)
  #end
  #if($defaultDatasourceVendor == "MYSQL")
- MySQL (port 3307)
  #end
  #if($defaultDatasourceVendor == "MARIADB")
- MariaDB (port 3306)
  #end
  #if($defaultDatasourceVendor == "ORACLE")
- Oracle (port 1521)
  #end
  #if($defaultDatasourceVendor == "MSSQL")
- SQL Server (port 1433)
  #end
  #if($defaultDatasourceVendor == "DB2")
- DB2 (port 50000)
  #end
  #end
  #if($interfaces.contains("KAFKA") || $backends.contains("KAFKA"))
- Kafka (port 9092)
  #end
  #if($interfaces.contains("JMS") || $backends.contains("JMS"))
- Artemis (port 61616)
  #end
  #if($interfaces.contains("AMQP") || $backends.contains("AMQP"))
- Qpid (port 5672)
  #end
  #if($interfaces.contains("RABBITMQ") || $backends.contains("RABBITMQ"))
- RabbitMQ (ports 5672, 15672)
  #end
  #if($interfacesDetails.contains("OAUTH"))
- Keycloak (port 8085)
  #end
  #if($backends.contains("REST") || $backends.contains("SOAP") || $backends.contains("GRPC"))
- WireMock (port 8091)
  #end

#end
#if($interfacesDetails.contains("OAUTH"))
**401 Unauthorized**

- Verify token is valid and not expired
- Check `CAMELBEE_SECURITY_JWT_ISSUER` matches your auth server
- Ensure required roles/scopes are present
- Default Keycloak: http://localhost:8085 (admin/admin)

#end
#if($interfaces.contains("KAFKA") || $backends.contains("KAFKA"))
**Kafka connection refused**

```bash
# Check Kafka status
docker compose -f src/integration-test/resources/compose-backends.yml ps kafka

# View Kafka logs
docker compose -f src/integration-test/resources/compose-backends.yml logs kafka
```

#end
#if($interfaces.contains("SQL") || $backends.contains("SQL") || $interfaces.contains("JPA") || $backends.contains("JPA"))
**Database connection failed**

```bash
# Check database status
docker compose -f src/integration-test/resources/compose-backends.yml ps

# View database logs
#if($defaultDatasourceVendor == "POSTGRESQL")
docker compose -f src/integration-test/resources/compose-backends.yml logs postgresql
#end
#if($defaultDatasourceVendor == "MYSQL")
docker compose -f src/integration-test/resources/compose-backends.yml logs mysql
#end
#if($defaultDatasourceVendor == "MARIADB")
docker compose -f src/integration-test/resources/compose-backends.yml logs mariadb
#end
#if($defaultDatasourceVendor == "ORACLE")
docker compose -f src/integration-test/resources/compose-backends.yml logs oracle
#end
#if($defaultDatasourceVendor == "MSSQL")
docker compose -f src/integration-test/resources/compose-backends.yml logs mssql
#end
#if($defaultDatasourceVendor == "DB2")
docker compose -f src/integration-test/resources/compose-backends.yml logs db2
#end
```

#end
#if($backends.contains("REST") || $backends.contains("SOAP") || $backends.contains("GRPC"))
**WireMock backend not responding**

```bash
# Check WireMock status
docker compose -f src/integration-test/resources/compose-backends.yml ps wiremock

# View WireMock logs
docker compose -f src/integration-test/resources/compose-backends.yml logs wiremock

# WireMock admin UI
open http://localhost:8091/__admin/mappings
```

#end
**Native build fails**

```bash
# Increase memory
export MAVEN_OPTS="-Xmx4g"

# Build in container
./mvnw package -Dnative \
  -Dquarkus.native.container-build=true \
  -DskipTests
```

$h2 Links

- [CamelBee](https://camelbee.io) - Generate more microservices
- [Apache Camel Quarkus](https://camel.apache.org/camel-quarkus/latest/) - Camel Quarkus docs
- [Quarkus](https://quarkus.io) - Quarkus documentation
- [Quarkus Guides](https://quarkus.io/guides/) - Step-by-step guides
