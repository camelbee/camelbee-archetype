#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
---
paths:
  - "src/main/resources/application.yml"
  - "src/main/resources/logback-spring.xml"
  - "src/main/java/**/exception/**"
  - "src/main/java/**/config/**"
  - "src/main/java/**/routes/**"
---
${symbol_pound} Observability, Logging & Error Framework

This file documents how a CamelBee microservice surfaces what's happening internally — tracing, the debugger UI, MDC correlation, logging, and the error handler framework. These pieces work together; changing one in isolation usually breaks another.

---

${symbol_pound}${symbol_pound} CamelBee Tracer

The tracer intercepts every route step and stores messages for the debugger UI. Control it via `application.yml`:

```yaml
camelbee:
  context-enabled: true        # master switch — enables CamelBee integration at all
  tracer-enabled: true          # captures messages for the UI
  notifier-enabled: true        # emits lifecycle events
  logging-enabled: true         # structured log on every route step
  tracer-max-idle-time: 60000   # auto-disable after N ms of inactivity (default 60s)
  tracer-max-messages-count: 10000  # ring buffer size per route
  tracer-max-body-length: 100000  # Characters kept of each traced or logged body (0 = all)
  tracer-max-total-size: 50MB   # Memory for all traced messages together (0 = no limit)
```

${symbol_pound}${symbol_pound}${symbol_pound} Env var overrides

All of these accept env vars for production:

```bash
CAMELBEE_CONTEXT_ENABLED=true
CAMELBEE_TRACER_ENABLED=false        # disable in prod by default — perf overhead
CAMELBEE_TRACER_MAX_IDLE_TIME=30000
CAMELBEE_USERNAME=camelbee           # UI login name
CAMELBEE_PASSWORD=…                  # unset ⇒ generated per start and logged (see below)
```

${symbol_pound}${symbol_pound}${symbol_pound} Lifecycle

- Auto-disables after `tracer-max-idle-time` to limit memory growth — re-enable by hitting the route again
- Ring buffer: oldest messages evicted when count exceeds `tracer-max-messages-count`
- **Requires** `camelBeeRouteConfigurer.configureRoute(this)` as the first line of every route's `configure()` — skipping this means the route is invisible to the tracer even if it runs

---

${symbol_pound}${symbol_pound} Debugger UI

Available at `http://localhost:8080/camelbee/index.html` when the app is running and `context-enabled: true`.

${symbol_pound}${symbol_pound}${symbol_pound} The UI asks for a login, and the password is in the log

The UI and every `/camelbee` REST endpoint sit behind a login (`camelbee.auth-enabled`, default `true`). This is not optional polish: the API is not read-only — `POST /camelbee/tracer/status` turns tracing **on**, so an unauthenticated caller does not have to wait for someone else to start a session before reading message bodies.

**The local debug stack is the one exception.** `docker-compose.yml` and `docker-compose-native.yml` set `CAMELBEE_AUTH_ENABLED=false`, so the UI opens directly when you run the stack — that file already carries dev credentials and test doubles and is not a deployment artifact. `application.yml` keeps the gate **on**, so nothing built or deployed from this project inherits the exception. A login prompt therefore means the app is running on the host, or auth was re-enabled.

`application.yml` ships **no password on purpose** — a default printed in a README protects nobody. With none configured the application generates one at every start and logs it as a WARN:

```text
WARN  CamelBee UI is protected. Generated password for user 'camelbee': f1d4a6a2-4478-49a9-90e7-…
```

| Property | Default | Meaning |
|---|---|---|
| `camelbee.auth-enabled` | `true` | Require a login. `false` logs a warning at startup and opens the UI to anything that can reach the port. |
| `camelbee.username` | `camelbee` | Login name. Not a secret — it lives in `application.yml` and in `k8s/configmap.yaml`. |
| `camelbee.password` | *(generated)* | Unset means generated-per-start and logged. |
| `camelbee.session-timeout` | `120000` | Idle window in ms; each request re-issues the token, so an active session never expires. |

**Getting in:**

```bash
curl -s http://localhost:8080/camelbee/auth/status                   # unauthenticated: {"authEnabled":true}
docker compose logs ${artifactId} 2>&1 | grep "Generated password"   # dockerized stack
export CAMELBEE_PASSWORD=my-local-secret                                # or pin one and restart
```

#if($framework.equals("SPRINGBOOT"))**When the line is written:** during startup, on the `main` thread, before the Camel context finishes starting. It is there as soon as the application is up.#{else}**When the line is written:** on Quarkus the auth bean is created **lazily**, so the WARN does not appear at startup — it is written the first time anything touches a `/camelbee` endpoint. Grepping the log of a freshly started app finds nothing; run the `auth/status` curl above (or open the UI once) first.#end


`docker-compose.yml` passes `CAMELBEE_PASSWORD` straight through, so pinning one needs no file edit.

**Rules when touching this:**

- Never commit a password into `application.yml` / `application-quarkus.yml`. Leave the `password:` line commented; `CAMELBEE_PASSWORD` binds from the environment regardless.
- Never "fix" a login prompt by editing `camelbee.auth-enabled` in `application.yml`. That file ships, so the change would follow the service into every environment — the compose exception above is scoped to a file that never leaves the laptop. For a host-run app, pass `-Dcamelbee.auth-enabled=false` for that run or export `CAMELBEE_AUTH_ENABLED=false`; otherwise fetch the generated password from the log.
- **A multi-replica deployment must configure a password** (`k8s/secret.yaml` has the empty `CAMELBEE_PASSWORD` key for it). Each replica generates its own otherwise, so polling requests land on a pod that does not recognise the token and the user is logged out at random.
- Credentials travel in the clear without TLS, and the login is defence in depth, not a licence to publish `/camelbee` through a public ingress. Keep it on an internal address or a port-forward.

${symbol_pound}${symbol_pound}${symbol_pound} Features

- **Topology** — visual graph of routes and endpoint connections
- **Message tracing** — inspect request/response bodies and headers per step
- **Stream playback** — replay captured exchanges
- **Health + metrics** — reads `/health` on port 8080 (#if($framework.equals("SPRINGBOOT"))remapped from `/actuator/health` by `management.endpoints.web.base-path: /` in `application.yml`#{else}remapped from `/q/health` by `quarkus.smallrye-health.root-path: /health` in `application-quarkus.yml`; liveness is `/health/live`, readiness `/health/ready`#end)

Use `/cb-debug` to trigger a request through the UI and verify message flow visually — especially after editing a route.

${symbol_pound}${symbol_pound}${symbol_pound} Two ways to run the stack for debugging

| Mode | Backends | Microservice |
|---|---|---|
| **Dockerized (what `/cb-debug` does)** | `docker compose up --build -d` — the root `docker-compose.yml` starts the app container AND `include`s `src/integration-test/resources/compose-backends.yml`, so all backend services come up in the same stack | Runs in Docker; UI served by the app container |
| **Host-run app (hot reload / IDE debugging)** | Start only the backends: `docker compose -f src/integration-test/resources/compose-backends.yml up -d` | Run on the host with #if($framework.equals("SPRINGBOOT"))`./mvnw spring-boot:run`#else`./mvnw quarkus:dev`#end — `application.yml` defaults already point at `localhost:<published-port>` |

In both modes the debugger UI is at `http://localhost:8080/camelbee/index.html`, and in both modes the backends come from the **same `compose-backends.yml`** that the integration-test `DockerComposeContainer` boots. One backend definition is shared by runtime debugging, integration tests, and black-box tests — which is exactly why replacing the compose-based test setup with backend-specific TestContainers classes is forbidden (see `test-patterns.md`): it would make the test environment diverge from the debug/runtime environment.

---

${symbol_pound}${symbol_pound} MDC correlation

Every log line carries correlation fields so you can trace one request across multiple log events:

| MDC key | Source | Used for |
|---|---|---|
| `businessTransactionId` | `transactionId` request header, or `UuidResolver.resolveUuid(exchange)` if absent | Single end-to-end trace ID for one request |
| `tx_request_uri` | HTTP request URI | Correlates across multi-backend fan-out |
| `tx_routeId` | Route's `.routeId()` | Which route emitted the log line |
| `tx_content_type` | `Content-Type` header | Quick filter by format when debugging multi-format flows |

${symbol_pound}${symbol_pound}${symbol_pound} UuidResolver pattern

`UuidResolver` is **not a class in this project** — it lives at `org.camelbee.utils.UuidResolver`
inside the CamelBee core dependency. There is no `src/main/java/**/utils/UuidResolver.java` to
open or edit; import it and call the static method.

Always use `UuidResolver.resolveUuid(exchange)` at the first consumer route to obtain the transaction ID. It:
1. Reads the `transactionId` header if present
2. Generates a UUID if absent
3. Sets both the header AND MDC

Do **not** generate UUIDs ad-hoc in downstream routes — that breaks correlation.

---

${symbol_pound}${symbol_pound} Logging configuration

#if($framework.equals("SPRINGBOOT"))
${symbol_pound}${symbol_pound}${symbol_pound} Logback (`logback-spring.xml`)

Spring profiles switch format:

| Profile | Appender | Format |
|---|---|---|
| `dev`, `test`, `itest` | Console | Human-readable with color |
| `prod` | Console + Logstash JSON | Structured JSON for log aggregation (ELK, Loki, Datadog) |

Per-logger levels:
- `io.camelbee` — DEBUG in dev, INFO in prod
- `org.apache.camel` — DEBUG in dev, WARN in prod
- `root` — INFO in dev, WARN in prod

${symbol_pound}${symbol_pound}${symbol_pound} Adding a new log field

Add to `%mdc{newField}` in the pattern, and set via `exchange.getIn().setHeader("newField", value)` + MDC.put("newField", value) in a processor. Don't skip the MDC.put — Logback reads MDC, not headers.
#elseif($framework.equals("QUARKUS"))
${symbol_pound}${symbol_pound}${symbol_pound} Quarkus logging

Configured in `application.yml` under `quarkus.log.*`:

```yaml
quarkus:
  log:
    level: INFO
    category:
      "io.camelbee":
        level: DEBUG
      "org.apache.camel":
        level: INFO
    console:
      format: "%d{yyyy-MM-dd HH:mm:ss,SSS} %-5p [%c{3.}] (%t) [${symbol_dollar}{businessTransactionId:-}] %s%e%n"
```

For JSON logging in prod, enable `quarkus.log.console.json`. See `application.yml` for active config.
#end

---

${symbol_pound}${symbol_pound} Error handler framework

${symbol_pound}${symbol_pound}${symbol_pound} The `GenericExceptionHandler`

Single CDI/Spring bean that defines the dead-letter strategy used by every consumer route:

```java
public class GenericExceptionHandler {
  public ExceptionBuilderConfigurer appErrorHandler() {
    return deadLetterChannel("direct:error")
        .useOriginalMessage()
        .logRetryAttempted(true)
        .maximumRedeliveries(0);
  }
}
```

Wired into consumers via `errorHandler(genericExceptionHandler.appErrorHandler())`. Never use this in central or producer routes — they use `errorHandler(noErrorHandler())` so exceptions propagate upward.

${symbol_pound}${symbol_pound}${symbol_pound} The `ErrorMetaResolver` classification

Any exception that hits `direct:error` is inspected by `ErrorMetaResolver` and classified into an `ErrorMeta` record:

```java
public record ErrorMeta(String code, String message, int httpStatus) {}
```

The resolver maps Java exception types → `ErrorMeta`. For example:
- `JsonParseException` → `ERROR-JSON-001 / 400`
- `ConstraintViolationException` → `ERROR-VALIDATION-001 / 400`
- `InsufficientPrivilegesException` → `ERROR-AUTH010 / 403`
- anything else → `ERROR-UNKNOWN-001 / 500`

**Add a new error type:** extend `CamelbeeException`, add a new `ErrorCode`, handle it in `ErrorMetaResolver`.

${symbol_pound}${symbol_pound}${symbol_pound} ResponseFormatter interface

Each interface protocol has its own formatter that converts `ErrorMeta` into the protocol's error shape:

| Interface | Formatter | Output shape |
|---|---|---|
#if($interfaces.contains("REST"))
| REST | `RestErrorResponseFormatter` | JSON body `{code, message}` + HTTP status |
#end
#if($interfaces.contains("SOAP"))
| SOAP | `SoapErrorResponseFormatter` | SOAP Fault element |
#end
#if($interfaces.contains("GRPC"))
| gRPC | `GrpcErrorResponseFormatter` | `StatusRuntimeException` with gRPC Status code |
#end
#if($interfaces.contains("GRAPHQL"))
| GraphQL | `GraphqlErrorResponseFormatter` | GraphQL `errors` array |
#end
#if($interfaces.contains("WEBSOCKET"))
| WebSocket | `WebsocketErrorResponseFormatter` | Text frame with JSON error payload |
#end
#if($interfaces.contains("MCP"))
| MCP | `McpErrorResponseFormatter` | MCP error response per the MCP spec |
#end

The right formatter is selected by reading `Constants.ORIGINAL_INTERFACE_TYPE` (set by the consumer route) and dispatching accordingly.

${symbol_pound}${symbol_pound}${symbol_pound} Adding a new response formatter

1. Implement `ResponseFormatter` (single `format(Exchange, ErrorMeta)` method)
2. Register as `@Component` (Spring) / `@ApplicationScoped` (Quarkus)
3. Update `direct:error` route to dispatch to it by interface type
4. Add an error-scenario test per existing formatter

---

${symbol_pound}${symbol_pound} Exchange properties you can't skip

The tracer and debugger UI expect these properties to be set at known points — skipping any of them produces "empty" messages in the UI:

| Property (from `Constants`) | Set where | Why |
|---|---|---|
| `ORIGINAL_BODY` | First consumer step (before unmarshal) | UI shows the raw incoming body |
| `ORIGINAL_CONTENT_TYPE` | First consumer step | Multi-format routing + debugger display |
| `ORIGINAL_ACCEPT_CONTENT_TYPE` | First consumer step | Response marshaling target |
| `ACTUAL_RESPONSE_BODY` | End of producer route | UI shows backend response pre-marshaling |
| `ORIGINAL_INTERFACE_TYPE` | First consumer step | Error formatter dispatch |

These are set by `camelBeeRouteConfigurer.configureRoute(this)` + the standard consumer processor chain. If you're writing a new consumer from scratch, do NOT skip this initialization.

---

${symbol_pound}${symbol_pound} `@ToString` is required on all model classes

The CamelBee tracer captures exchange bodies at every route step by calling `toString()`. If `toString()` is not implemented, the debugger UI and structured logs display unreadable object references (`ClassName@abc123`) instead of actual field values — making the debugger useless for that message type.

This applies to all three model layers:

| Layer | Package | Examples |
|-------|---------|---------|
| API models | `model/api/` | JSON/XML POJOs, event wrappers (`OrderEvent`), CSV records |
| Domain models | `model/domain/` | `Order`, `OrderItem`, `Error`, messaging event types |
| Infra models | `model/infra/` | `Purchase`, `PurchaseItem` (for every backend: SQL, JPA, MongoDB, Cassandra, DynamoDB, cache, messaging, SSE, CSV) |

**Generated templates already include `@ToString`.** The rule applies when you add a new model class manually:

```java
${symbol_pound} Safe: no bidirectional references
@ToString
public class Order { ... }

${symbol_pound} JPA bidirectional — exclude the @ManyToOne back-reference from the child side
${symbol_pound} to avoid infinite recursion (PurchaseItem -> Purchase -> items -> PurchaseItem -> ...)
@ToString(exclude = "purchase")
public class PurchaseItem { ... }

${symbol_pound} JPA parent side — optionally exclude the @OneToMany collection for brevity
@ToString(exclude = "items")
public class Purchase { ... }
```

**Maven-generated models** (OpenAPI Generator, Protobuf, Avro, JAXB, CXF Codegen) already have `toString()` from their respective generators — no action needed for those.

**Quick diagnostic:** if you see `ClassName@abc123` in the CamelBee UI, grep the class name — the Lombok `@ToString` annotation (or a manual `toString()` override) is missing from that class.

---

${symbol_pound}${symbol_pound} Anti-patterns

| Wrong | Right |
|---|---|
| Generating UUID in every processor | Call `UuidResolver.resolveUuid(exchange)` at the first consumer step only |
| `log.info("processed " + order.getId())` in a hot path | `log.info("processed {}", order.getId())` — SLF4J placeholder |
| Writing to stdout/stderr directly | Always use SLF4J logger |
| `errorHandler(genericExceptionHandler.appErrorHandler())` in a central or producer route | `errorHandler(noErrorHandler())` — exceptions must propagate to the consumer's dead letter |
| Swallowing exceptions in `doTry/doCatch` without rethrowing in gRPC/WebSocket routes | Rethrow as `StatusRuntimeException` (gRPC) or send a text frame with the error (WebSocket) |
| Disabling the tracer in dev profile | Keep it on in dev — it's the fastest way to see what's happening |
| Enabling the tracer in prod without thinking | It costs memory + a small CPU hit per exchange — disable or reduce `tracer-max-messages-count` in high-throughput prod |