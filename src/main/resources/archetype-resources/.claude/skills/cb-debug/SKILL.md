#parse("/__ftp_flags_helper.vm")
#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
## True when post-generate keeps at least one src/black-box-test/**/utils/clients helper.
## Must stay in sync with bbtestTriggerClients in archetype-post-generate.groovy.
#set($hasTriggerClient = ($interfaces.contains("KAFKA") || $interfaces.contains("JMS") || $interfaces.contains("AMQP") || $interfaces.contains("RABBITMQ") || $interfaces.contains("MQTT") || $interfaces.contains("AWSSQS") || $interfaces.contains("SQL") || $interfaces.contains("JPA") || $interfaces.contains("CASSANDRA") || $interfaces.contains("MONGODB") || $interfaces.contains("AWSDYNAMODB") || $interfaces.contains("FILE") || $hasFtpInterface || $interfaces.contains("SFTP") || $interfaces.contains("AWSS3") || $interfaces.contains("MCP") || $interfaces.contains("GRPC") || $interfaces.contains("WEBSOCKET")))
---
description: Checks whether the microservice and backend containers are running; if not, builds with ./mvnw clean package -DskipTests and starts with docker compose up --build; then triggers a request and opens the CamelBee debugger UI (the compose stack disables the UI login; if one is asked for, reports the credentials — the password is generated at startup and logged unless CAMELBEE_PASSWORD is set).
argument-hint: [interface] e.g. REST, KAFKA, MONGODB
---

${symbol_pound} CamelBee Debug: ${symbol_dollar}ARGUMENTS

Trigger a request to the running microservice and let the developer observe the message flow in the CamelBee debugger UI.

${symbol_pound}${symbol_pound} Step 1 — Check whether the stack is already running

Run the following command to see which containers are currently up:

```bash
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
```

Look for:
- The **microservice container** (usually named after `${serviceName}` or the `artifactId`)
- All **backend containers** referenced in `docker-compose.yml` (databases, brokers, localstack, wiremock, etc.)

${symbol_pound}${symbol_pound}${symbol_pound} If ALL required containers are running and healthy → skip to Step 3

${symbol_pound}${symbol_pound}${symbol_pound} If any container is missing, stopped, or unhealthy → proceed to Step 2

${symbol_pound}${symbol_pound} Step 2 — Build and start the stack

First, build the application JAR (skip tests for speed):

```bash
./mvnw clean package -DskipTests
```

Wait for the build to succeed. If the build fails, report the Maven error to the developer and stop.

Then start all services with Docker Compose:

```bash
docker compose up --build -d
```

> **How the stack is composed:** the root `docker-compose.yml` starts the microservice container and `include`s `src/integration-test/resources/compose-backends.yml` — the **same** backend services (and credentials/ports) that the integration-test and black-box-test `DockerComposeContainer` boots. Never start backends by any other mechanism; one compose definition is shared by runtime debugging and all test levels.
>
> **Alternative for hot reload / IDE debugging:** start only the backends with `docker compose -f src/integration-test/resources/compose-backends.yml up -d`, then run the app on the host with #if($framework.equals("SPRINGBOOT"))`./mvnw spring-boot:run`#else`./mvnw quarkus:dev`#end — `application.yml` defaults already point at the published `localhost` ports. The debugger UI is at the same URL either way.

After starting, wait ~15 seconds and then verify the containers came up healthy:

```bash
docker ps --format "table {{.Names}}\t{{.Status}}"
```

If any container shows `unhealthy` or `Exited`, immediately fetch its logs and report the error to the developer:

```bash
docker logs <container-name> 2>&1 | tail -60
```

Do NOT proceed to Step 3 until the microservice container is running and healthy.

${symbol_pound}${symbol_pound}${symbol_pound} Wait for the service to answer

`docker ps` reporting `healthy` is the container's own check; poll the HTTP health endpoint until it
returns `200` before triggering anything. It is on port 8080 at **`/health`** — #if($framework.equals("SPRINGBOOT"))`application.yml` remaps it there with `management.endpoints.web.base-path: /`, so it is **not** at Spring Boot's default `/actuator/health`#{else}`application-quarkus.yml` sets `quarkus.smallrye-health.root-path: /health`, so it is **not** at Quarkus's default `/q/health`#end.

```bash
#if($framework.equals("SPRINGBOOT"))
curl -fsS http://localhost:8080/health        ${symbol_pound} aggregate status — poll until HTTP 200
#{else}
curl -fsS http://localhost:8080/health/live   ${symbol_pound} liveness — poll until HTTP 200
#end
```

#if($framework.equals("SPRINGBOOT"))
`/health` is the aggregate status and is safe to poll — Spring Boot runs health indicators on their
own thread pool. Hit `/health/{indicator}` to see which check is `DOWN`. Liveness/readiness probe
groups are not configured, so `/health/liveness` and `/health/readiness` are not exposed.
#{else}
Poll **`/health/live`**, not `/health` or `/health/ready`. The readiness check includes Camel route
health, which on Quarkus runs on the vert.x event loop — a polling route (e.g. a Kafka lock) can
block it, so `/health/ready` may hang even when startup succeeded. `/health/live` is a plain
"HTTP server is up" check with no Camel involvement.
#end

${symbol_pound}${symbol_pound} Step 3 — Confirm the debugger UI is reachable

The CamelBee debugger UI is available at: `http://localhost:8080/camelbee/index.html`

Tell the developer to open that URL in a browser now that the service is running.

${symbol_pound}${symbol_pound} If the UI asks for a username and password

The CamelBee UI and its `/camelbee` REST API are protected by default (`camelbee.auth-enabled` defaults to `true` — the API is not read-only, so anyone who can reach the port could otherwise switch tracing on and read message bodies).

**The dockerized stack Step 2 starts sets `CAMELBEE_AUTH_ENABLED=false`**, so the UI normally opens with no login. That is scoped to `docker-compose.yml` — the local debug stack, which already runs on dev credentials and is not a deployment artifact. `application.yml` keeps auth **on**, so anything deployed from this project stays protected.

A login prompt therefore means one of: the app is running on the host (`#if($framework.equals("SPRINGBOOT"))./mvnw spring-boot:run#{else}./mvnw quarkus:dev#end`) instead of in compose, or someone re-enabled it. Work out which, then fetch the credential and include it in your message — do not leave the developer at a login form.

**Check whether a login is required at all** (needs no credentials)#if($framework.equals("QUARKUS")) — and on Quarkus this call matters for a second reason: the auth bean is created lazily, so **nothing is logged until something touches a `/camelbee` endpoint**, and this is what makes the password line appear at all#end:

```bash
curl -s http://localhost:8080/camelbee/auth/status
```

`{"authEnabled":false}` — no login, open the UI. `{"authEnabled":true}` — fetch the password below.

**Username:** `camelbee` (unless `CAMELBEE_USERNAME` / `camelbee.username` is set to something else — check `application.yml` and `docker-compose.yml`).

`application.yml` deliberately configures **no password**: with none set, the application **generates one at every start and writes it to its own log**.

**Password — dockerized stack (only when auth was re-enabled there):**

```bash
docker compose logs ${artifactId} 2>&1 | grep "Generated password"
```

**Password — host-run app (#if($framework.equals("SPRINGBOOT"))`./mvnw spring-boot:run`#else`./mvnw quarkus:dev`#end):**

```bash
grep "Generated password" <the console output or log file of the running app>
```

The line looks like this:

```text
WARN  CamelBee UI is protected. Generated password for user 'camelbee': f1d4a6a2-4478-49a9-90e7-…
```

Report the username and the password value to the developer alongside the URL.

${symbol_pound}${symbol_pound}${symbol_pound} If the grep finds nothing

- The app may not have logged it yet. #if($framework.equals("SPRINGBOOT"))The line is written during startup on the `main` thread, so wait for the application to finish booting and retry.#{else}On Quarkus the line is written the first time a `/camelbee` endpoint is touched, not at startup — run the `curl .../camelbee/auth/status` above (or open the UI once) and grep again.#end

- A password may already be pinned. Check for `CAMELBEE_PASSWORD` in the environment (`docker compose config | grep CAMELBEE_PASSWORD`, or `echo ${symbol_dollar}CAMELBEE_PASSWORD` on the host) and for an uncommented `camelbee.password` in `application.yml`. When one is set, nothing is generated and nothing is logged — that configured value **is** the password.
- `camelbee.auth-enabled` may be `false` (the compose default), in which case there is no login at all and the UI opens straight up.

${symbol_pound}${symbol_pound}${symbol_pound} Making the password stable instead

For a host-run app, a generated password changes on every restart, which gets old fast during a debugging session. Offer the developer the alternative: export a password once and restart —

```bash
export CAMELBEE_PASSWORD=my-local-secret
```

`docker-compose.yml` already passes `CAMELBEE_PASSWORD` through to the container, so no file has to be edited there either.

${symbol_pound}${symbol_pound}${symbol_pound} Two things never to do here

- **Never edit `application.yml` to set `camelbee.auth-enabled: false`.** That file is what ships: the value would be committed and would disable the gate in every environment built from this repo, not just on this laptop. The local debug stack is already open via `docker-compose.yml`; if the developer is running the app on the host and wants the same, they pass `-Dcamelbee.auth-enabled=false` for that run, or export `CAMELBEE_AUTH_ENABLED=false` in their shell.
- **Never hard-code a password into `application.yml`.** Same reason — it becomes the credential for every environment. Keep it in the environment or a secret manager.

> **Important:** To see messages flowing through the routes, the developer must click the **"Start Tracing"** button in the UI before triggering a request. Without it, the route topology is visible but no message details will be captured or animated.

> **If message bodies show as `ClassName@abc123`:** The domain or infra model class is missing a `toString()` implementation. Generated models use Lombok — add `@ToString` (or `@ToString(exclude = "fieldName")` for classes with bidirectional JPA relationships) to the affected class and rebuild.

${symbol_pound}${symbol_pound} CamelBee Debugger UI Features

- **Route topology** — interactive graph showing all routes and their connections
- **Message tracing** — see messages flow through routes with animated visualization
- **Request/response inspection** — headers + body at every processing step
- **Health & metrics** — JVM memory, CPU, GC, thread counts, route exchange counts
- **Built-in trigger** — fire requests directly from the UI to test routes

${symbol_pound}${symbol_pound} Configuration (in `application.yml`)

```yaml
camelbee:
  notifier-enabled: true       ${symbol_pound} Event notification
  tracer-enabled: true          ${symbol_pound} Message tracing
  tracer-max-idle-time: 60000   ${symbol_pound} Idle timeout (ms)
  tracer-max-messages-count: 10000  ${symbol_pound} Message buffer size
  tracer-max-body-length: 100000  ${symbol_pound} Characters kept of each traced or logged body (0 = all)
  tracer-max-total-size: 50MB   ${symbol_pound} Memory for all traced messages together (0 = no limit)
  auth-enabled: true            ${symbol_pound} UI + REST API require a login
  username: camelbee            ${symbol_pound} Login name (not a secret)
  ${symbol_pound} password:                    Intentionally unset — generated per start and logged
  session-timeout: 120000       ${symbol_pound} Idle window (ms); refreshed on every request
```

${symbol_pound}${symbol_pound} Triggering this service

#if($hasTriggerClient)
**Start with the clients that already exist.** `src/black-box-test/java/**/utils/clients/` ships a
trigger helper for each non-HTTP interface this service exposes — `MessageClient`
(AMQP/SQS/JMS/Kafka/MQTT/RabbitMQ), `DatabaseClient` (SQL/JPA/Cassandra/MongoDB/DynamoDB),
`FileClient` (FILE/FTP/SFTP/S3), `GrpcClient`, `McpTestClient`, `WebSocketClient`. Helpers for
interfaces this service does not expose are deleted at generation time, so whatever is in that
folder is what this service really uses.

Copy the call from the interface's own `{Tech}Interface{Operation}BlackBoxTest` rather than
inventing a topic, queue, eventType or fixture path. The clients already carry the connection
settings, the `transactionId` correlation header and the binary serialization for Proto and Avro —
which **no container CLI tool can produce**, so a `kafka-console-producer` one-liner cannot trigger
a Proto or Avro route at all.

Fixtures are on the test classpath under `/data/inttest/api/{format}/{operation}/`; take the exact
filename from the sibling test, as scenario names are not uniform across operations.

The compose stack from Step 2 is already up, so the cheapest trigger is to replay an existing
black-box test against it in **manual mode** — it skips TestContainers and talks to that stack:

```bash
./mvnw verify -Pblack-box-test -Dbbtest.manual=true -Dbbtest.host=localhost -Dbbtest.port=8080 ${symbol_escape}
  -Dit.test=<the {Tech}Interface{Operation}BlackBoxTest you picked>
```

If a client genuinely does not cover the case, say what was missing and write the smallest thing
that does — the rule is to not hand-roll a producer *alongside* one that already works.
#{else}
Every interface this service exposes is HTTP-based, so `curl` from the table below is all you need —
no `utils/clients/` trigger helpers are generated for an HTTP-only service. For a request body,
reuse a fixture from `/data/inttest/api/{format}/{operation}/` rather than typing one out, and for a
binary format point `curl --data-binary @<fixture>` at the file.
#end

${symbol_pound}${symbol_pound} Trigger Commands by Interface (CLI shortcuts)

For **text payloads**, the CLI tools already available in the Docker containers are a quicker
one-liner. The developer can watch the route topology light up in the debugger UI.#if($hasTriggerClient) They cannot send Proto or Avro — for those use a client from the section above.#end

| Interface | How to trigger |
|-----------|---------------|
#if($interfaces.contains("REST"))
| REST | `curl -s 'http://localhost:8080/camelbee-service/orders?salesChannel=ONLINE'` |
#end
#if($interfaces.contains("GRAPHQL"))
| GraphQL | `curl -s -X POST http://localhost:8080/graphql -H 'Content-Type: application/json' -d '{"query":"{ listOrders(salesChannel: ONLINE) { id } }"}'` |
#end
#if($interfaces.contains("SOAP"))
| SOAP | `curl -s -X POST http://localhost:8080/soap/order-soap-service/v1 -H 'Content-Type: text/xml' -d @test-data.xml` |
#end
#if($interfaces.contains("GRPC"))
| gRPC | `grpcurl -plaintext localhost:8199 describe` (requires grpcurl installed) |
#end
#if($interfaces.contains("MCP"))
| MCP | Trigger via MCP client or CamelBee debugger UI built-in trigger |
#end
#if($interfaces.contains("KAFKA"))
| Kafka | `docker compose exec kafka kafka-console-producer --broker-list localhost:9092 --topic ${serviceName.toLowerCase()}-northbound-createorder-topic-json < test-data.json` |
#end
#if($interfaces.contains("AMQP"))
| AMQP | Send message to queue via AMQP broker management UI or CLI |
#end
#if($interfaces.contains("JMS"))
| JMS | Send message via Artemis console at `http://localhost:8161/console` |
#end
#if($interfaces.contains("MQTT"))
| MQTT | `docker compose exec mqtt mosquitto_pub -t '${serviceName.toLowerCase()}-northbound-createorder-topic-json' -f test-data.json` |
#end
#if($interfaces.contains("RABBITMQ"))
| RabbitMQ | Send message via RabbitMQ management UI at `http://localhost:15672` |
#end
#if($interfaces.contains("AWSSQS"))
| AWS SQS | `docker compose exec localstack awslocal sqs send-message --queue-url http://localhost:4566/000000000000/${serviceName.toLowerCase()}-northbound-createorder-queue-json --message-body file://test-data.json` |
#end
#if($interfaces.contains("SQL"))
| SQL | `docker compose exec db psql -U user -d mydb -c "INSERT INTO order_events (status, sales_channel) VALUES ('READY', 'ONLINE')"` |
#end
#if($interfaces.contains("JPA"))
| JPA | Insert record via database CLI (same as SQL) |
#end
#if($interfaces.contains("MONGODB"))
| MongoDB | `docker compose exec mongodb mongosh --eval 'db.order_events.insertOne({status:"READY", salesChannel:"ONLINE"})'` |
#end
#if($interfaces.contains("CASSANDRA"))
| Cassandra | `docker compose exec cassandra cqlsh -e "INSERT INTO order_events (id, status, sales_channel) VALUES (uuid(), 'READY', 'ONLINE')"` |
#end
#if($interfaces.contains("AWSDYNAMODB"))
| DynamoDB | `docker compose exec localstack awslocal dynamodb put-item --table-name order_events --item '{"id":{"S":"test-1"},"status":{"S":"READY"},"salesChannel":{"S":"ONLINE"}}'` |
#end
#if($interfaces.contains("FILE"))
| File | Copy a test data file to the watched input directory |
#end
#if($hasFtpInterface)
| FTP | Upload a test data file to the FTP watched directory |
#end
#if($interfaces.contains("AWSS3"))
| AWS S3 | `docker compose exec localstack awslocal s3 cp test-data.json s3://${serviceName.toLowerCase()}-northbound-events-bucket/json/` |
#end
#set($webSocketDetails = "#getInterfaceDetails('WEBSOCKET')")
#set($webSocketLogin = "")
#if($webSocketDetails.contains("OAUTH"))
#set($webSocketLogin = ", send `Bearer <access token>` first, wait for `connected.`")
#end
#if($interfaces.contains("WEBSOCKET"))
#if($framework.equals("QUARKUS"))
| WebSocket | Connect via `wscat -c ws://localhost:8080/camelbee`$webSocketLogin and send an order event; for Proto and Avro use the `WebSocketClient` of the black-box tests |
#else
| WebSocket | Connect via `wscat -c ws://localhost:8299/camelbee`$webSocketLogin and send an order event; for Proto and Avro use the `WebSocketClient` of the black-box tests |
#end
#end
#if($interfaces.contains("SSE"))
| SSE | Trigger via SSE client or `curl` to the SSE endpoint |
#end

${symbol_pound}${symbol_pound} Step 4 — Trigger a request

1. If the argument specifies an interface (e.g., `REST`), trigger that one.
2. If no argument is given, use the first available HTTP-based interface (REST > GraphQL > SOAP > gRPC).
3. **Check `src/black-box-test/java/**/utils/clients/` before writing any trigger code.** For a non-HTTP interface, or for any binary payload (Proto/Avro), use a client from there — copy the call from that interface's own `{Tech}Interface{Operation}BlackBoxTest`. Use the CLI table only for HTTP interfaces and text payloads.
4. Run the trigger and show the output to the developer.
5. For non-HTTP interfaces (Kafka, MQTT, databases), tell the developer to watch the debugger UI while you execute the command — the consumer will poll and process the message shortly.
6. Remind the developer to observe the route topology lighting up at `http://localhost:8080/camelbee/index.html`.