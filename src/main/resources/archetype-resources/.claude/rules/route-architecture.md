#parse("/__ftp_flags_helper.vm")
---
paths:
  - "src/main/java/**/routes/**"
  - "src/main/java/**/model/**"
  - "src/main/java/**/mapper/**"
---
#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
${symbol_pound} Architecture Standards

CamelBee-generated Apache Camel microservice (**${framework}**).

---

${symbol_pound}${symbol_pound} Quick Reference

| Element | Standard |
|---------|----------|
| Package base | `${package}` |
| Framework | **${framework}** |
| Consumer route class | `{Format}{Technology}ConsumerRoute extends RouteBuilder` |
| Central route class | `Central{Operation}Route extends RouteBuilder` |
| Producer route class | `{Technology}ProducerRoute extends RouteBuilder` |
| API mapper | `{Format}OrderMapper` (MapStruct, API model <-> Domain) |
| Infra mapper | `{Format}PurchaseMapper` (MapStruct, Domain <-> Infra) |
| Error handler | `GenericExceptionHandler` (dead-letter to `direct:error`) |
| Error processor | `GlobalErrorProcessor` (root cause extraction + ResponseFormatter dispatch) |
| Error classifier | `ErrorMetaResolver` (Exception -> ErrorMeta) |
| Config | `SharedMapperConfig` (MapStruct shared config) |

---

${symbol_pound}${symbol_pound} Three-Layer Route Architecture

```
Consumer Routes (Interfaces)  --->  Central Routes (Orchestration)  --->  Producer Routes (Backends)
```

**Interfaces (Consumer Routes):** ${interfaces}

**Backends (Producer Routes):** ${backends}

Each interface has a consumer route that receives requests, unmarshals, and routes to the central route. The central route orchestrates business logic and fans out to all configured backend producer routes.

${symbol_pound}${symbol_pound}${symbol_pound} Layer Responsibilities

| Layer | Directory | Responsibility |
|-------|-----------|----------------|
| **Consumer** | `routes/consumer/{technology}/` | Unmarshal incoming data, validate, map API->Domain, route to central |
| **Central** | `routes/central/` | Business validation, store original body, fan-out to ALL configured backends |
| **Producer** | `routes/producer/{technology}/` | Map Domain->Infra, marshal, call backend, unmarshal response, map back |

${symbol_pound}${symbol_pound}${symbol_pound} Data Flow

```
Incoming Request
    |
    v
[Consumer Route]
    1. Unmarshal (JSON/XML/Proto/Avro/SOAP/CSV)
    2. Bean validation: .to("bean-validator://camelbee")
    3. Map API model -> Domain model (via API mapper)
    4. Store content-type headers (ORIGINAL_ACCEPT_CONTENT_TYPE)
    5. Route to: direct:central{Operation}
    |
    v
[Central Route]
    1. Business validation (e.g., order items not empty)
    2. Store original body: .setProperty(Constants.ORIGINAL_BODY, body())
    3. Fan-out to ALL configured backends:
       .to("direct:{operation}Rest")
       .to("direct:{operation}Kafka")
       .to("direct:{operation}Amqp")
       ... (one per enabled backend)
    4. Set response from ACTUAL_RESPONSE_BODY property
    |
    v
[Producer Route]
    1. Retrieve original body from ORIGINAL_BODY property
    2. Map Domain model -> Infra model (via Infra mapper)
    3. Marshal to backend format
    4. Set headers (Content-Type, HTTP method, auth)
    5. Call backend endpoint
    6. Unmarshal response
    7. Map Infra response -> Domain model
    8. Store in ACTUAL_RESPONSE_BODY property

NOTE: The generated producer routes are independent — each reads
the original incoming request body (ORIGINAL_BODY) and calls its backend.
In real microservices, this flow can be customized:
- A producer can use the RESPONSE from a previous backend call as its input
  (e.g., call REST backend first, then use its response to call Kafka)
- The central route can transform or enrich data between backend calls
- ACTUAL_RESPONSE_BODY can be set by any producer — the last one wins,
  or the central route can merge responses from multiple backends
- ORIGINAL_BODY is a convenience, not a mandate — skip it if not needed
    |
    v
[Consumer Route - Response]
    1. Map Domain model -> API response model
    2. Marshal to client's requested format (content negotiation)
    3. Return response
```

---

${symbol_pound}${symbol_pound} Three-Tier Model Architecture

> **Half of these packages are generated into `target/`, not `src/`.** Formats driven by a
> spec — `json`, `xml`, `proto`, `avro`, `soap`, `mcp`, and the gRPC stubs — are produced by
> Maven plugins into `target/generated-sources/` during `generate-sources`. They are on the
> compile path and you import them normally, but **there is no file under `src/main/java` to
> edit, and anything you change in `target/` is destroyed on the next build.** To change one,
> edit its spec (`openapi/`, `xml/*.xsd`, `proto/`, `avro/*.avsc`, `wsdl/`) and run
> `./mvnw generate-sources`. See `.claude/rules/build-plugins.md`.
>
> | Tier | Hand-written in `src/main/java` | Generated into `target/generated-sources` |
> |---|---|---|
> | `model/api/` | `csv`, `graphql`, `sql`, `jpa`, `cassandra`, `mongodb`, `awsdynamodb` | `json`, `xml`, `proto`, `avro`, `soap`, `mcp`, `grpc` |
> | `model/infra/` | `csv`, `sql`, `jpa`, `cache`, `messaging`, `cassandra`, `mongodb`, `awsdynamodb` | `json`, `xml`, `proto`, `avro`, `soap`, `grpc` |
>
> `model/domain/` is always hand-written — it is the one tier no generator touches.
> (Which of these exist at all depends on the formats and technologies this project was
> generated with; the tree below shows the full set.)


```
model/
+-- api/            <-- API-facing models (format-specific)
#if($interfacesDetails.contains("JSON") || $interfacesDetails.contains("CSVJ"))
|   +-- json/       Order.java, OrderItem.java, Error.java
#end
#if($interfacesDetails.contains("XML") || $interfacesDetails.contains("CSVX") || $interfaces.contains("SOAP"))
|   +-- xml/        Order.java, OrderItem.java, Error.java
#end
#if($interfacesDetails.contains("PROTO") || $interfacesDetails.contains("CSVP"))
|   +-- proto/      (generated from .proto files)
#end
#if($interfacesDetails.contains("AVRO") || $interfacesDetails.contains("CSVA"))
|   +-- avro/       (generated from .avsc files)
#end
#if($interfaces.contains("SOAP"))
|   +-- soap/       (generated from WSDL via JAXB)
#end
#if($interfaces.contains("GRAPHQL"))
|   +-- graphql/    (GraphQL types)
#end
#if($interfaces.contains("GRPC"))
|   +-- grpc/       (generated from gRPC .proto)
#end
#if($interfacesDetails.contains("CSVJ") || $interfacesDetails.contains("CSVX") || $interfacesDetails.contains("CSVP") || $interfacesDetails.contains("CSVA"))
|   +-- csv/        (Bindy-annotated records)
#end
#if($interfaces.contains("CASSANDRA"))
|   +-- cassandra/  (Cassandra event models)
#end
#if($interfaces.contains("MONGODB"))
|   +-- mongodb/    (MongoDB event models)
#end
#if($interfaces.contains("AWSDYNAMODB"))
|   +-- awsdynamodb/ (DynamoDB event models)
#end
#if($interfaces.contains("WEBSOCKET") || $interfaces.contains("AWSSQS"))
|   +-- json/       OrderEvent.java, OrderEventResponse.java (event wrapper)
#end
|
+-- domain/         <-- Core business models (format-agnostic)
|   +-- Order.java
|   +-- OrderItem.java
|   +-- StatusEnum (PENDING, CONFIRMED, PROCESSING, SHIPPED, ...)
|
+-- infra/          <-- Infrastructure models (backend-specific)
#if($backendsDetails.contains("JSON"))
    +-- json/       Purchase.java, PurchaseItem.java
#end
#if($backendsDetails.contains("XML") || $backends.contains("SOAP"))
    +-- xml/        Purchase.java, PurchaseItem.java
#end
#if($backendsDetails.contains("PROTO"))
    +-- proto/      (backend Protobuf models)
#end
#if($backendsDetails.contains("AVRO"))
    +-- avro/       (backend Avro models)
#end
#if($backends.contains("SOAP"))
    +-- soap/       (backend SOAP models)
#end
#if($backends.contains("JPA"))
    +-- jpa/        Purchase.java entity (JPA backend)
#end
#if($backends.contains("SQL"))
    +-- sql/        (SQL result set models)
#end
#if($backends.contains("MONGODB"))
    +-- mongodb/    Purchase.java document
#end
#if($backends.contains("CASSANDRA"))
    +-- cassandra/  Purchase.java (CQL model)
#end
#if($backends.contains("AWSDYNAMODB"))
    +-- dynamodb/   Purchase.java (DynamoDB item)
#end
#if($backends.contains("CACHE"))
    +-- cache/      Purchase.java, PurchaseItem.java (JSON-serialized cache value)
#end
```

${symbol_pound}${symbol_pound}${symbol_pound} `@ToString` requirement for all model classes

Every class in all three layers (`model/api/`, `model/domain/`, `model/infra/`) that is set as an exchange body MUST have a meaningful `toString()`. The CamelBee tracer calls `toString()` at every route step to display message content in the debugger UI and in structured logs. Without it, the debugger shows `ClassName@abc123` for every message in that layer.

**Generated templates already include `@ToString`.** When you create a new model class manually:

```java
${symbol_pound} All non-JPA models: plain @ToString
@ToString
public class MyDomainModel { ... }

${symbol_pound} JPA @OneToMany parent: exclude the collection to avoid loading pressure in logs
@ToString(exclude = "items")
public class Purchase { ... }

${symbol_pound} JPA @ManyToOne child: exclude the back-reference to prevent infinite recursion
@ToString(exclude = "purchase")
public class PurchaseItem { ... }
```

Maven-generated models (OpenAPI, Protobuf, Avro, JAXB) already have `toString()` built in — no action needed for those.

${symbol_pound}${symbol_pound}${symbol_pound} Model Transformation Flow

```
API Model (e.g., json.Order)                       Infra Model (e.g., json.Purchase)
          |                                                    ^
          | API Mapper (JsonOrderMapper)                       | Infra Mapper (JsonPurchaseMapper)
          v                                                    |
       Domain Model (Order)  -------->  Domain Model (Order) --+
```

| Boundary | Mapper Type | Example | Direction |
|----------|-------------|---------|-----------|
| Consumer (inbound) | API mapper | `JsonOrderMapper.jsonToDomainOrder()` | API -> Domain |
| Consumer (response) | API mapper | `JsonOrderMapper.domainToJsonOrder()` | Domain -> API |
| Producer (outbound) | Infra mapper | `JsonPurchaseMapper.domainOrderToJsonPurchase()` | Domain -> Infra |
| Producer (response) | Infra mapper | `JsonPurchaseMapper.jsonPurchaseToDomainOrder()` | Infra -> Domain |

**Key field mapping**: Domain uses `orderDate`, backend infra uses `purchaseDate` — mappers handle the translation.

${symbol_pound}${symbol_pound}${symbol_pound} How `.convertBodyTo()` Works with MapStruct

Routes use `.convertBodyTo(Order.class)` and `.convertBodyTo(Purchase.class)` extensively. This works because:

1. **MapStruct generates implementations** at compile time from `@Mapper` interfaces
2. **Spring/CDI registers them as beans** automatically (`@Component` in SpringBoot, `@Singleton` in Quarkus)
3. **Camel's type conversion** discovers these beans and uses them for `.convertBodyTo()` calls

```
.convertBodyTo(Order.class)  // Camel finds the mapper bean that can convert current body type → Order
```

**No explicit TypeConverter registration is needed.** The `SharedMapperConfig` with `componentModel = "spring"` (or `"cdi"`) makes this automatic.

**When adding a new domain model**, you must:
1. Create the MapStruct mapper interface with `@Mapper(config = SharedMapperConfig.class, ...)`
2. Define both forward and reverse mapping methods
3. Ensure the mapper is in a package scanned by Spring/CDI
4. The `.convertBodyTo()` calls will work automatically after `./mvnw compile` generates the implementations

**Explicit vs implicit mapping**: Routes can also call mappers directly in `.process()` blocks instead of `.convertBodyTo()`. Both patterns are used:
```java
// Implicit (via type conversion) — simpler
.convertBodyTo(Order.class)

// Explicit (in process block) — when you need more control
.process(e -> {
    var purchase = e.getIn().getBody(Purchase.class);
    e.getIn().setBody(jsonPurchaseMapper.jsonPurchaseToDomainOrder(purchase));
})
```

---

${symbol_pound}${symbol_pound} Mapper Architecture

${symbol_pound}${symbol_pound}${symbol_pound} API Mappers (`mapper/api/`)

Map between format-specific API models and the Domain model.

```java
@Mapper(config = SharedMapperConfig.class,
        collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface JsonOrderMapper {

    // Inbound: API -> Domain
    Order jsonToDomainOrder(JsonOrder order);
    OrderItem jsonToDomainOrderItem(JsonOrderItem item);

    // Outbound: Domain -> API
    JsonOrder domainToJsonOrder(Order order);
    JsonOrderItem domainToJsonOrderItem(OrderItem item);

    // Batch
    List<Order> jsonToDomainOrders(List<JsonOrder> orders);
    List<JsonOrder> domainToJsonOrders(List<Order> orders);
}
```

${symbol_pound}${symbol_pound}${symbol_pound} Infrastructure Mappers (`mapper/infra/`)

Map between Domain model and backend-specific infrastructure models.

```java
@Mapper(config = SharedMapperConfig.class,
        collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface JsonPurchaseMapper {

    // Domain -> Backend
    @Mapping(source = "orderDate", target = "purchaseDate")
    Purchase domainOrderToJsonPurchase(Order order);

    // Backend -> Domain
    @Mapping(source = "purchaseDate", target = "orderDate")
    Order jsonPurchaseToDomainOrder(Purchase purchase);

    // Items
    PurchaseItem domainOrderItemToJsonPurchaseItem(OrderItem item);
    OrderItem jsonPurchaseItemToDomainOrderItem(PurchaseItem item);

    // Batch
    List<Order> jsonPurchasesToDomainOrders(List<Purchase> purchases);
}
```

${symbol_pound}${symbol_pound}${symbol_pound} Error Mappers (`mapper/api/{Format}ErrorMapper`)

Convert `ErrorMeta` to format-specific error response models.

| Mapper | Output |
|--------|--------|
| `JsonErrorMapper` | `json.Error` |
| `XmlErrorMapper` | `xml.Error` |
| `ProtoErrorMapper` | `proto.Error` |
| `AvroErrorMapper` | `avro.Error` |
| `SoapErrorMapper` | SOAP Fault |
| `GrpcErrorMapper` | gRPC Status |

${symbol_pound}${symbol_pound}${symbol_pound} SharedMapperConfig

```java
#if( $framework.equals("SPRINGBOOT"))
@MapperConfig(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
#elseif( $framework.equals("QUARKUS"))
@MapperConfig(componentModel = "cdi",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
#end
public interface SharedMapperConfig { }
```

---

${symbol_pound}${symbol_pound} Package Structure

```
${package}/
+-- ${serviceName}Application.java
+-- config/                             (only the ones your selection needs are generated)
|   +-- SharedMapperConfig.java         (always)
|   +-- MonitoringConfig.java           (always)
|   +-- RegisterCustomModuleCustomizer.java (always)
|   +-- DataSourceConfig.java           (SQL/JPA with MULTIPLE db vendors only)
|   +-- JpaComponentConfig.java         (multiple JPA persistence units only)
|   +-- SoapEndpointConfig.java         (if SOAP interface)
|   +-- SoapBackendConfig.java          (if SOAP backend)
|   +-- AmqpConfig.java                 (if AMQP)
|   +-- RabbitmqConfig.java             (Quarkus + RabbitMQ only -- SpringBoot auto-configures it)
|   +-- MongoConfig.java                (if MongoDB)
|   +-- CacheConfig.java                (if CACHE)
|   +-- KafkaSchemaRegistryConfig.java  (if Kafka + Schema Registry)
|   +-- LangChain4jAgentConfig.java     (if LANGCHAIN4JAGENT)
|   +-- LangChain4jEmbeddingConfig.java (if LANGCHAIN4JEMBEDDING)
|   +-- ReflectionConfig.java           (Quarkus only)
|
+-- utils/
|   +-- ExchangeHelper.java
|   +-- ValidationUtils.java
|
+-- constants/
|   +-- Constants.java
|
+-- exception/
|   +-- GenericExceptionHandler.java    (dead-letter channel builder)
|   +-- GlobalErrorProcessor.java       (root cause + dispatch)
|   +-- ErrorMetaResolver.java          (exception classification)
|   +-- ErrorMeta.java                  (record: code, message, status)
|   +-- DataNotFoundException.java
|   +-- GraphQlErrorException.java      (if GraphQL interface)
|   +-- GraphQlExceptionResolver.java   (if GraphQL interface)
|   +-- response/                       (one formatter per generated interface)
|       +-- ResponseFormatter.java      (interface)
|       +-- RestErrorResponseFormatter.java
|       +-- SoapErrorResponseFormatter.java
|       +-- GraphqlErrorResponseFormatter.java
|       +-- GrpcErrorResponseFormatter.java
|       +-- WebsocketErrorResponseFormatter.java
|       +-- McpErrorResponseFormatter.java
|
+-- mapper/
|   +-- api/                            (API <-> Domain)
|   |   +-- JsonOrderMapper.java
|   |   +-- XmlOrderMapper.java
|   |   +-- ProtoOrderMapper.java
|   |   +-- AvroOrderMapper.java
|   |   +-- ...
|   +-- infra/                          (Domain <-> Infrastructure)
|       +-- JsonPurchaseMapper.java
|       +-- XmlPurchaseMapper.java
|       +-- JpaPurchaseMapper.java
|       +-- SqlPurchaseMapper.java
|       +-- ...
|
+-- model/
|   +-- api/                            (format-specific API models)
|   +-- domain/                         (core business models)
|   +-- infra/                          (backend-specific models)
|
+-- routes/
    +-- consumer/                       (interface entry points)
    |   +-- rest/
    |   +-- soap/
    |   +-- kafka/
    |   +-- amqp/
    |   +-- ...
    +-- central/                        (business orchestration)
    |   +-- CentralCreateOrderRoute.java
    |   +-- CentralListOrdersRoute.java
    |   +-- CentralGetOrderRoute.java
    |   +-- CentralReplaceOrderRoute.java
    |   +-- CentralUpdateOrderRoute.java
    |   +-- CentralDeleteOrderRoute.java
    |   +-- CentralCreateOrdersBatchRoute.java
    +-- producer/                       (backend calls)
        +-- rest/
        +-- soap/
        +-- kafka/
        +-- amqp/
        +-- ...
```

---

${symbol_pound}${symbol_pound} Error Handling Architecture

${symbol_pound}${symbol_pound}${symbol_pound} Multi-Interface Error Flow

This microservice supports **multiple interfaces simultaneously**. The error handling system must return errors in the correct protocol and format for each interface.

```
Exception in any route
    |
    v
Dead Letter Channel --> direct:error (GenericExceptionHandler.appErrorHandler())
    |
    v
GlobalErrorProcessor.process(exchange)
    1. Extract root cause (unwrap CamelExchangeException, up to 10 levels)
    2. Handle special case: IOException wrapping real cause
    3. Resolve to ErrorMeta via ErrorMetaResolver
    4. Log: 500+ = ERROR, 400+ = WARN, else DEBUG
    5. Iterate sorted ResponseFormatters (by priority)
    6. First formatter where supports(exchange) == true handles it
    |
    v
ResponseFormatter dispatch (by originating endpoint):
#if($interfaces.contains("REST"))
    +-- REST (platform-http)     --> RestErrorResponseFormatter (priority 10)
#if($interfacesDetails.contains("JSON"))
    |   +-- JSON: marshal json.Error as JSON
#end
#if($interfacesDetails.contains("XML"))
    |   +-- XML: marshal xml.Error as JAXB XML
#end
#if($interfacesDetails.contains("PROTO"))
    |   +-- Proto: marshal proto.Error as Protobuf
#end
#if($interfacesDetails.contains("AVRO"))
    |   +-- Avro: marshal avro.Error as Avro
#end
    |
#end
#if($interfaces.contains("SOAP"))
    +-- SOAP (cxf)               --> SoapErrorResponseFormatter
#end
#if($interfaces.contains("GRAPHQL"))
    +-- GraphQL                  --> GraphqlErrorResponseFormatter
#end
#if($interfaces.contains("GRPC"))
    +-- gRPC                     --> GrpcErrorResponseFormatter
#end
#if($interfaces.contains("WEBSOCKET"))
    +-- WebSocket                --> WebsocketErrorResponseFormatter
#end
#if($interfaces.contains("MCP"))
    +-- MCP                      --> McpErrorResponseFormatter
#end
#if($interfaces.contains("JMS") || $interfaces.contains("AMQP"))
    +-- JMS/AMQP                 --> markRollbackOnly() (transaction rollback)
#end
    +-- no formatter matched     --> NOTHING IS SENT. GlobalErrorProcessor logs
                                     "No matching mapper found for exchange from
                                     endpoint: ..." and returns. There is no default
                                     or fallback formatter -- see the warning below.
```

> **There is no fallback formatter.** `GlobalErrorProcessor` walks the formatters sorted
> by `getPriority()`, uses the first whose `supports(exchange)` returns true, and **stops**.
> If none matches it logs `No matching mapper found for exchange from endpoint: ...` and the
> caller gets no error body at all — the request simply fails with whatever the transport
> does by default. So **adding a new interface without adding its `ResponseFormatter` is a
> silent failure, not a degraded one.** Any new interface needs a formatter registered as a
> bean plus at least one error-scenario test that asserts the response shape.

${symbol_pound}${symbol_pound}${symbol_pound} ErrorMeta Record

```java
public record ErrorMeta(String code, String message, int status) {
    static final int BAD_REQUEST = 400;
    static final int UNAUTHORIZED = 401;
    static final int FORBIDDEN = 403;
    static final int NOT_FOUND = 404;
    static final int INTERNAL_SERVER_ERROR = 500;
}
```

${symbol_pound}${symbol_pound}${symbol_pound} ErrorMetaResolver Classification

| Exception Type | HTTP Status | Error Code |
|----------------|-------------|------------|
| `BeanValidationException` | 400 | BAD_REQUEST |
| `JsonParseException`, `InvalidFormatException` | 400 | BAD_REQUEST |
| `UnmarshalException` (XML) | 400 | BAD_REQUEST |
| `InvalidTokenException`, `TokenExpiredException` | 401 | UNAUTHORIZED |
| `InsufficientPrivilegesException` | 403 | FORBIDDEN |
| `DataNotFoundException` | 404 | NOT_FOUND |
| `HttpOperationFailedException` | from response | from response |
| `HttpHostConnectException` | 500 | INTERNAL_SERVER_ERROR |
| JPA/SQL/JDBC exceptions | 500 | INTERNAL_SERVER_ERROR |
| gRPC `StatusRuntimeException` | mapped from gRPC code | gRPC status |
| All other | 500 | INTERNAL_SERVER_ERROR |

**Security rule**: Error messages returned to clients are **sanitized** — generic messages only. Actual exception details are logged server-side.

${symbol_pound}${symbol_pound}${symbol_pound} ResponseFormatter Interface

```java
public interface ResponseFormatter {
    boolean supports(Exchange exchange);
    void format(Exchange exchange, ErrorMeta meta);
    default int getPriority() { return 100; }  // lower = higher priority
}
```

${symbol_pound}${symbol_pound}${symbol_pound} GenericExceptionHandler

```java
// Dead-letter channel configuration
#if( $framework.equals("SPRINGBOOT"))
@Bean
public DeadLetterChannelBuilder appErrorHandler() {
    DeadLetterChannelBuilder builder = new DeadLetterChannelBuilder("direct:error");
    builder.useOriginalMessage();
    builder.logExhausted(false);
    return builder;
}
#elseif( $framework.equals("QUARKUS"))
// Quarkus: errorHandler(deadLetterChannel("direct:error").useOriginalMessage().logExhausted(false))
#end
```

The error handler route (`direct:error`) in GenericExceptionHandler:
1. Processes via `GlobalErrorProcessor`
2. For REST: marshals error in requested format (JSON/XML/Proto/Avro) based on `ORIGINAL_ACCEPT_CONTENT_TYPE`
3. For JMS/AMQP: marks transaction rollback via `shouldMarkRollbackOnly()`
4. For MCP: formats MCP error response

---

${symbol_pound}${symbol_pound} Exchange Property Management

| Property | Set By | Used By | Purpose |
|----------|--------|---------|---------|
| `ORIGINAL_BODY` | Central route | Producer route | Preserve request body before backend transforms it |
| `ORIGINAL_ROUTE_BODY` | Consumer route | Response mapping | Original body at route entry |
| `ORIGINAL_REQUEST_BODY` | Consumer route | Error handling | Track transformations |
| `ACTUAL_RESPONSE_BODY` | Producer route | Central/Consumer | Backend response for final response mapping |

**These properties are conventions, not rigid rules.** The generated code uses them in a simple pattern where each producer independently reads `ORIGINAL_BODY`. In your microservice, you can adapt the flow: pass data between producers via body or exchange properties, merge responses, chain backends where one's output feeds the next, or skip `ORIGINAL_BODY` entirely if the logic doesn't need it. The only property the consumer route relies on for the final response is `ACTUAL_RESPONSE_BODY`.
| `ORIGINAL_CONTENT_TYPE` | Consumer route | Error handler | Request Content-Type |
| `ORIGINAL_ACCEPT_CONTENT_TYPE` | Consumer route | Error handler, response | Accept header for content negotiation |
| `AGGREGATED_BATCH_ORDERS` | Batch routes | Central | Aggregated batch items |
| `ORIGINAL_SPLIT_ITEM_BODY` | Inside a `.split()` in the SQL / NoSQL producers | The same split block | Holds the current `PurchaseItem` across steps that overwrite the body (e.g. an insert returning generated keys) |

**Rule**: Use exchange **properties** (not headers) for cross-route data. Properties survive the full exchange lifecycle; headers may be lost during backend calls.

---

${symbol_pound}${symbol_pound} Consumer Route Patterns

#if($interfaces.contains("REST"))
${symbol_pound}${symbol_pound}${symbol_pound} REST Consumer

**Contract-first — the `rest().openApi()` binding is mandatory.** Never hand-define REST endpoints (`rest().get(...)` / `rest().post(...)`); the spec is the single source of truth and the generated models, docs, and test clients all derive from it. API changes go into the OpenAPI spec YAML (then `./mvnw generate-sources`), and each `operationId` maps to a `from("direct:{operationId}")` route. The spec file may be renamed (`order-api.yaml` → `<your-domain>-api.yaml`) — update the path in the binding and in the pom.xml `<inputSpec>`; only the mechanism is fixed.

```java
// OpenAPI specification binding (endpoints auto-created from spec)
restConfiguration().bindingMode(RestBindingMode.off);
rest().openApi().specification("openapi/order-api.yaml").missingOperation("ignore");

// Each operation is routed from a direct: endpoint (named by OpenAPI operationId)
from("direct:createOrder")
    .routeId("createOrderOperationRoute")
    .process(this::setOriginalContentTypeProperties)
    // Single-format: unmarshal directly; multi-format: via direct:unmarshalOrder choice
#if($framework.equals("SPRINGBOOT"))
    .unmarshal().json(JsonLibrary.Jackson, Order.class)
#elseif($framework.equals("QUARKUS"))
    .unmarshal(orderFormat)  // JacksonDataFormat with injected ObjectMapper
#end
    .to("bean-validator://camelbee")
    // Convert to domain model (MapStruct mapper applied via type converter)
    .convertBodyTo(Order.class)
    .to("direct:centralCreateOrder")
    // Map Domain -> API response, marshal based on Accept
    .convertBodyTo(JsonOrder.class)
#if($framework.equals("SPRINGBOOT"))
    .marshal().json()
#elseif($framework.equals("QUARKUS"))
    .marshal(jsonOrderFormat)  // JacksonDataFormat with injected ObjectMapper
#end
    .process(this::setOriginalContentTypePropertiesBack)
    .setHeader(HTTP_RESPONSE_CODE, constant(201));
```

#end
#if($interfaces.contains("KAFKA"))
${symbol_pound}${symbol_pound}${symbol_pound} Kafka Consumer (Interface)

```java
from("kafka:{{${serviceName.toLowerCase()}.northbound-createorder-topic}}-json")
    .routeId("jsonKafkaCreateOrderConsumerRoute")
    .unmarshal().json(JsonLibrary.Jackson, Order.class)
    .convertBodyTo(Order.class)
    .to("direct:centralCreateOrder");
```

Topic naming: `${serviceName.toLowerCase()}.northbound-{operation}-topic-{format}` (e.g., `-json`, `-xml`, `-proto`, `-avro`)

#end
#if($interfaces.contains("AMQP"))
${symbol_pound}${symbol_pound}${symbol_pound} AMQP Consumer (Interface)

```java
from("amqp:queue:{{${serviceName.toLowerCase()}.northbound-createorder-queue}}-json?disableReplyTo=true")
    .routeId("jsonAmqpCreateOrderConsumerRoute")
    .unmarshal().json(JsonLibrary.Jackson, Order.class)
    .convertBodyTo(Order.class)
    .to("direct:centralCreateOrder");
```

Queue naming: `${serviceName.toLowerCase()}.northbound-{operation}-queue-{format}`

#end
#if($interfaces.contains("JMS"))
${symbol_pound}${symbol_pound}${symbol_pound} JMS Consumer (Interface)

```java
from("jms:queue:{{${serviceName.toLowerCase()}.northbound-createorder-queue}}-json?disableReplyTo=true")
    .routeId("jsonJmsCreateOrderConsumerRoute")
    .unmarshal().json(JsonLibrary.Jackson, Order.class)
    .convertBodyTo(Order.class)
    .to("direct:centralCreateOrder");
```

Queue naming: `${serviceName.toLowerCase()}.northbound-{operation}-queue-{format}`

#end
#if($interfaces.contains("RABBITMQ"))
${symbol_pound}${symbol_pound}${symbol_pound} RabbitMQ Consumer (Interface)

```java
from("spring-rabbitmq:${serviceName.toLowerCase()}-northbound?queues={{${serviceName.toLowerCase()}.northbound-createorder-queue}}-json")
    .routeId("jsonRabbitmqCreateOrderConsumerRoute")
    .unmarshal().json(JsonLibrary.Jackson, Order.class)
    .convertBodyTo(Order.class)
    .to("direct:centralCreateOrder");
```

Queue naming: `${serviceName.toLowerCase()}.northbound-{operation}-queue-{format}`. Uses `spring-rabbitmq` component with exchange + routing key pattern.

#end
#if($interfaces.contains("MQTT"))
${symbol_pound}${symbol_pound}${symbol_pound} MQTT Consumer (Interface)

```java
from("paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-createorder-topic}}-json?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}")
    .routeId("jsonMqttCreateOrderConsumerRoute")
    .unmarshal().json(JsonLibrary.Jackson, Order.class)
    .convertBodyTo(Order.class)
    .to("direct:centralCreateOrder");
```

Topic naming: `${serviceName.toLowerCase()}.northbound-{operation}-topic-{format}`. Uses MQTTv5 with `paho-mqtt5` component.

#end
#if($interfaces.contains("AWSSQS"))
${symbol_pound}${symbol_pound}${symbol_pound} AWS SQS Consumer (Interface)

```java
from("aws2-sqs://{{${serviceName.toLowerCase()}.northbound-createorder-queue}}-json")
    .routeId("jsonAwsSqsCreateOrderConsumerRoute")
    .unmarshal().json(JsonLibrary.Jackson, OrderEvent.class)
    .convertBodyTo(OrderEvent.class)
    .to("direct:centralCreateOrder");
```

Queue naming: `${serviceName.toLowerCase()}.northbound-{operation}-queue-{format}`. Uses `OrderEvent` wrapper (SQS doesn't reliably pass custom headers). LocalStack for local development.

#end
#if($interfaces.contains("FILE") || $interfaces.contains("AWSS3"))
${symbol_pound}${symbol_pound}${symbol_pound} File Consumer

```java
// Polls directory, dispatches by filename prefix
from("file://inputdir/json/?readLock=changed&move=.done" +
     "&moveFailed=.error/${symbol_dollar}{file:name.noext}-${symbol_dollar}{date:now:yyyyMMddHHmmssSSS}")
    .routeId("jsonFileConsumerRoute")
    .choice()
        .when(/* filename starts with "createorder" */)
            .unmarshal().json(JsonLibrary.Jackson, Order.class)
            .convertBodyTo(Order.class)
            .to("direct:centralCreateOrder")
        .when(/* filename starts with "replaceorder" */)
            .unmarshal().json(JsonLibrary.Jackson, Order.class)
            .convertBodyTo(Order.class)
            .to("direct:centralReplaceOrder")
    .end();
```

#end
#if($hasFtpInterface)
${symbol_pound}${symbol_pound}${symbol_pound} FTP Consumer

Same filename-prefix dispatch as FILE, polling a real `ftp-server` container instead of a local directory. Supports `CRO`/`CRB`/`REO`/`UPO`/`DEO` (full FILE-like op range). See `camel-dsl-patterns.md` for the full endpoint URI with connection properties.

#end
#if($interfaces.contains("SFTP"))
${symbol_pound}${symbol_pound}${symbol_pound} SFTP Consumer

Same as FTP Consumer, but SSH-based against a real `sftp-server` container (`atmoz/sftp`) — no `passiveMode`, needs `strictHostKeyChecking=no`. Same op range (`CRO`/`CRB`/`REO`/`UPO`/`DEO`). See `camel-dsl-patterns.md` for the full endpoint URI.

#end
---

${symbol_pound}${symbol_pound} Central Route Patterns

Central routes are the **orchestration layer**. They validate and fan-out to all configured backends.

```java
from("direct:centralCreateOrder").routeId("centralCreateOrderRoute")
    .errorHandler(noErrorHandler())  // propagate to global handler
    .process(exchange -> {
        // Business validation
        Order order = exchange.getIn().getBody(Order.class);
        if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new ValidationException(exchange, "Order items cannot be empty!");
        }
    })
    .setProperty(Constants.ORIGINAL_BODY, body())
    // Fan-out to ALL configured backends
    .to("direct:createOrderRest").id("createOrderRestEndpoint")
    .to("direct:createOrderSoap").id("createOrderSoapEndpoint")
    .to("direct:createOrderKafka").id("createOrderKafkaEndpoint")
    .to("direct:createOrderAmqp").id("createOrderAmqpEndpoint")
    // ... one .to() per enabled backend + operation
    // Set final response from backend
    .setBody(exchangeProperty(Constants.ACTUAL_RESPONSE_BODY));
```

**Key rules**:
- `noErrorHandler()` — exceptions propagate to the consumer's global error handler
- `ORIGINAL_BODY` stored before any backend call
- Each backend is wired with `.to("direct:{operation}{Backend}").id("{operation}{Backend}Endpoint")`
- The `.id()` is required for unit test mocking via `weaveById()`

---

${symbol_pound}${symbol_pound} Producer Route Patterns

Architecture-level shape per backend; full DSL examples for every backend are in `camel-dsl-patterns.md`.

#if($backends.contains("REST"))
${symbol_pound}${symbol_pound}${symbol_pound} REST Backend

```java
from("direct:createOrderRest").routeId("createOrderRestRoute")
    .errorHandler(noErrorHandler())
    .removeHeader(Exchange.HTTP_PATH)
    .removeHeader(Exchange.HTTP_URL)
    .setHeader(Exchange.HTTP_METHOD, constant("POST"))
    .setHeader(Exchange.CONTENT_TYPE, constant(APPLICATION_JSON))
    .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_JSON))
    .convertBodyTo(Purchase.class)
#if($framework.equals("SPRINGBOOT"))
    .marshal().json()
    .to("http:{{backend-purchase-rest-api.url}}?bridgeEndpoint=true")
    .unmarshal().json(JsonLibrary.Jackson, Purchase.class)
#elseif($framework.equals("QUARKUS"))
    .marshal(purchaseFormat)  // JacksonDataFormat with injected ObjectMapper
    .to("http:{{backend-purchase-rest-api.url}}?bridgeEndpoint=true")
    .unmarshal(purchaseFormat)
#end
    .convertBodyTo(Order.class)
    .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
```

#end
#if($backends.contains("SOAP"))
${symbol_pound}${symbol_pound}${symbol_pound} SOAP Backend (CXF)

```java
from("direct:createOrderSoap").routeId("createOrderSoapRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .process(e -> e.getIn().setHeader(CxfConstants.OPERATION_NAME, "CreatePurchase"))
#if($framework.equals("SPRINGBOOT"))
    .toD("cxf:bean:cxfPurchaseBean")  // .toD() for test support
#elseif($framework.equals("QUARKUS"))
    .to("cxf:bean:cxfPurchaseBean")
#end
    .process(e -> e.getIn().setBody(((MessageContentsList) e.getIn().getBody()).get(0)))
    .convertBodyTo(Order.class)
    .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
```

Set `CxfConstants.OPERATION_NAME` (and `OPERATION_NAMESPACE`) before the call; the CXF response arrives as a `MessageContentsList` — extract element 0.

#end
#if($backends.contains("GRPC"))
${symbol_pound}${symbol_pound}${symbol_pound} gRPC Backend (Producer)

```java
from("direct:createOrderGrpc").routeId("createOrderGrpcRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .process(e -> { /* build proto request via grpcPurchaseMapper */ })
    .to("grpc://{{backend-purchase-grpc-api.url}}/${package}.purchase.grpc.PurchaseService?method=CreatePurchase")
    .process(e -> { /* map proto response back to domain via grpcPurchaseMapper */ })
    .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
```

#end
#if($backends.contains("SQL"))
${symbol_pound}${symbol_pound}${symbol_pound} SQL Backend (Multi-Vendor)

```java
from("direct:createOrderSql").routeId("createOrderSqlRoute")
    .errorHandler(noErrorHandler())
    .process(e -> {
        Order order = e.getProperty(Constants.ORIGINAL_BODY, Order.class);
        e.getMessage().setBody(sqlPurchaseMapper.domainOrderToSqlPurchase(order));
        e.getMessage().setHeader(SqlConstants.SQL_RETRIEVE_GENERATED_KEYS, true);
    })
    .to("sql:{{sql.insert.purchase}}?dataSource=${symbol_pound}{{vendorDataSource}}")
        .id("createOrderSqlEndpoint")
    .split(method(this, "extractItems"))
        .to("sql:{{sql.insert.item}}?dataSource=${symbol_pound}{{vendorDataSource}}")
    .end();
```

Statements come from `application.yml` (`sql.*` properties, per vendor); the datasource bean is selected via `DB_VENDOR`. Oracle uses a sequence instead of generated keys — see `db-migration-patterns.md`.

#end
#if($backends.contains("JPA"))
${symbol_pound}${symbol_pound}${symbol_pound} JPA Backend

```java
from("direct:createOrderJpa").routeId("createOrderJpaRoute")
    .errorHandler(noErrorHandler())
    .process(e -> {
        Order order = e.getProperty(Constants.ORIGINAL_BODY, Order.class);
        e.getMessage().setBody(jpaPurchaseMapper.domainOrderToJpaPurchase(order));
    })
#if($framework.equals("SPRINGBOOT"))
    .to("jpa:${package}.model.infra.jpa.Purchase?entityManagerFactory=${symbol_pound}{{jpaEntityManagerFactory}}")
#elseif($framework.equals("QUARKUS"))
    .to("jpa-{{jpaVendor}}:${package}.model.infra.jpa.Purchase")
#end
        .id("createOrderJpaEndpoint");
```

Reads use named queries: `.to("jpa:Purchase?namedQuery=Purchase.findPurchaseBySalesChannelAndId&singleResult=true")`.

#end
#if($backends.contains("CASSANDRA") || $backends.contains("MONGODB") || $backends.contains("AWSDYNAMODB"))
${symbol_pound}${symbol_pound}${symbol_pound} NoSQL Backends (Cassandra / MongoDB / DynamoDB)

Same shape for all three: restore `ORIGINAL_BODY`, map to the backend's infra model in a processor, call the component, convert back to `Order`, set `ACTUAL_RESPONSE_BODY`. List operations support cursor-based pagination.

| Backend | Endpoint | Notes |
|---|---|---|
#if($backends.contains("CASSANDRA"))
| Cassandra | `cql://{{...contact-points}}/{{...keyspace}}?cql=INSERT INTO ...` | Parameterized CQL; items inserted via `.split()` |
#end
#if($backends.contains("MONGODB"))
| MongoDB | `mongodb:mongoBean?database=...&collection=...&operation=insert` | Body is a BSON `Document` |
#end
#if($backends.contains("AWSDYNAMODB"))
| DynamoDB | `aws2-ddb:{{...purchases-table}}?operation=PutItem` | Single-table; items embedded as List of Maps in `Ddb2Constants.ITEM` |
#end

#end
#if($backends.contains("FILE"))
${symbol_pound}${symbol_pound}${symbol_pound} File Backend (Producer)

```java
from("direct:createOrderFile").routeId("createOrderFileRoute")
    .errorHandler(noErrorHandler())
    .process(e -> { /* map domain to infra model */ })
    .marshal().json()
    .setHeader(Exchange.FILE_NAME, simple(
        "purchase-${symbol_dollar}{date:now:yyyyMMddHHmmssSSS}-${symbol_dollar}{exchangeProperty.transactionId}.json"))
    .to("file://outputdir/purchase/create/json/");
```

Fire-and-forget file drop — does not set `ACTUAL_RESPONSE_BODY`.

#end
#if($hasFtpBackend)
${symbol_pound}${symbol_pound}${symbol_pound} FTP Backend (Producer)

Same shape as the File backend, writing to a real `ftp-server` container. Supports `CRO`/`REO`/`UPO`/`DEO` only — no `CRB`. Fire-and-forget — does not set `ACTUAL_RESPONSE_BODY`. See `camel-dsl-patterns.md` for the full endpoint URI.

#end
#if($backends.contains("SFTP"))
${symbol_pound}${symbol_pound}${symbol_pound} SFTP Backend (Producer)

Same as the FTP Backend, over SSH against a real `sftp-server` container. Same op range (`CRO`/`REO`/`UPO`/`DEO`), same fire-and-forget semantics. See `camel-dsl-patterns.md` for the full endpoint URI.

#end
#if($backends.contains("AWSS3"))
${symbol_pound}${symbol_pound}${symbol_pound} AWS S3 Backend (Producer)

```java
from("direct:createOrderAwsS3").routeId("createOrderAwsS3Route")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .marshal().json()
    .removeHeader(AWS2S3Constants.CONTENT_LENGTH)  // let the component compute it
    .process(e -> { /* set S3 key: purchase/{operation}/{format}/{timestamp}-{transactionId}.json */ })
    .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
```

Fire-and-forget object write — does not set `ACTUAL_RESPONSE_BODY`.

#end
#if($backends.contains("MOCK"))
${symbol_pound}${symbol_pound}${symbol_pound} Mock Backend

In-JVM stub with no external system — a processor fills in IDs/status/timestamps and sets `ACTUAL_RESPONSE_BODY` directly. Useful as the primary backend while real backends are pending.

#end
#if($backends.contains("KAFKA"))
${symbol_pound}${symbol_pound}${symbol_pound} Kafka Backend (Producer)

```java
from("direct:createOrderKafka").routeId("createOrderKafkaRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .marshal().json()
    .to("kafka:{{${serviceName.toLowerCase()}.southbound-createorder-topic}}");
```

Topic naming: `${serviceName.toLowerCase()}.southbound-{operation}-topic`

#end
#if($backends.contains("AMQP"))
${symbol_pound}${symbol_pound}${symbol_pound} AMQP Backend (Producer)

```java
from("direct:createOrderAmqp").routeId("createOrderAmqpRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .marshal().json()
    .to("amqp:queue:{{${serviceName.toLowerCase()}.southbound-createorder-queue}}?disableReplyTo=true&clientId=camelbee&jmsMessageType=Text");
```

Queue naming: `${serviceName.toLowerCase()}.southbound-{operation}-queue`

#end
#if($backends.contains("JMS"))
${symbol_pound}${symbol_pound}${symbol_pound} JMS Backend (Producer)

```java
from("direct:createOrderJms").routeId("createOrderJmsRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .marshal().json()
    .to("jms:queue:{{${serviceName.toLowerCase()}.southbound-createorder-queue}}?disableReplyTo=true&clientId=camelbee&jmsMessageType=Text");
```

Queue naming: `${serviceName.toLowerCase()}.southbound-{operation}-queue`

#end
#if($backends.contains("RABBITMQ"))
${symbol_pound}${symbol_pound}${symbol_pound} RabbitMQ Backend (Producer)

```java
from("direct:createOrderRabbitMq").routeId("createOrderRabbitMqRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .marshal().json()
    .to(ExchangePattern.InOnly, "spring-rabbitmq:${serviceName.toLowerCase()}-southbound?routingKey=${serviceName.toLowerCase()}.createorder.json");
```

Uses exchange + routing key pattern: `${serviceName.toLowerCase()}.{operation}.{format}`

#end
#if($backends.contains("MQTT"))
${symbol_pound}${symbol_pound}${symbol_pound} MQTT Backend (Producer)

```java
from("direct:createOrderMqtt").routeId("createOrderMqttRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .marshal().json()
    .to("paho-mqtt5:{{${serviceName.toLowerCase()}.southbound-createorder-topic}}?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}");
```

Topic naming: `${serviceName.toLowerCase()}.southbound-{operation}-topic`

#end
#if($backends.contains("AWSSQS"))
${symbol_pound}${symbol_pound}${symbol_pound} AWS SQS Backend (Producer)

```java
from("direct:createOrderAwsSqs").routeId("createOrderAwsSqsRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .marshal().json()
    .to("aws2-sqs://{{${serviceName.toLowerCase()}.southbound-createorder-queue}}");
```

Queue naming: `${serviceName.toLowerCase()}.southbound-{operation}-queue`

#end
#if($backends.contains("AWSSNS"))
${symbol_pound}${symbol_pound}${symbol_pound} AWS SNS Backend (Producer)

```java
from("direct:createOrderAwsSns").routeId("createOrderAwsSnsRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .marshal().json()
    .to("aws2-sns://{{${serviceName.toLowerCase()}.southbound-createorder-topic-sns}}");
```

Topic naming: `${serviceName.toLowerCase()}.southbound-{operation}-topic-sns`. SNS is backend-only (fire-and-forget notifications).

#end
#if($backends.contains("CACHE"))
${symbol_pound}${symbol_pound}${symbol_pound} Cache Backend (Producer — write-through)

Write-through cache: CACHE writes always run alongside primary-backend writes for the same operation. Vendor is fixed at generation time via `backendsDetails` — `REDIS` / `VALKEY` (via `camel-spring-redis`), `CAFFEINE` (in-JVM `camel-caffeine`), or `INFINISPAN` (`camel-infinispan`).

**Supported operations:** CRO, CRB, REO, UPO, DEO. **NOT supported:** LSO, GEO — read paths require cache-aside / read-through routing (check cache first, fall back to backend on miss), which does not fit the central-route fan-out architecture.

```java
// Shared vendor-specific dispatch (one PUT route + one DELETE route, reused by all ops)
#if($backendCacheDetails.contains("REDIS") || $backendCacheDetails.contains("VALKEY"))
from("direct:cachePut").routeId("cachePutRoute")
    .to("spring-redis://{{${serviceName.toLowerCase()}.cache.host}}:{{${serviceName.toLowerCase()}.cache.port}}?redisTemplate=${symbol_pound}stringRedisTemplate");
#elseif($backendCacheDetails.contains("CAFFEINE"))
from("direct:cachePut").routeId("cachePutRoute")
    .to("caffeine-cache://${serviceName.toLowerCase()}-purchases?createCacheIfNotExist=true&maximumSize={{${serviceName.toLowerCase()}.cache.max-size:10000}}");
#elseif($backendCacheDetails.contains("INFINISPAN"))
from("direct:cachePut").routeId("cachePutRoute")
    .toD("infinispan:${serviceName.toLowerCase()}-purchases?hosts={{${serviceName.toLowerCase()}.cache.hosts}}&embeddingStoreEnabled=false&operation=" + InfinispanOperation.PUT);
#end

// Per-operation route — set vendor headers, delegate to dispatch
from("direct:createOrderCache").routeId("createOrderCacheRoute")
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .process(e -> {
        Purchase p = e.getIn().getBody(Purchase.class);
        ensureIds(p);  // UUID if missing
        e.setProperty("cachedPurchase", p);
        // setCachePutHeaders(): vendor-specific KEY/VALUE/COMMAND headers
        // key format: ${serviceName.toLowerCase()}:purchase:{id}
    })
    .to("direct:cachePut")
    .process(e -> e.getIn().setBody(e.getProperty("cachedPurchase", Purchase.class)))
    .convertBodyTo(Order.class)
    .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
```

| Aspect | Value |
|---|---|
| Value format | JSON (implicit — no format selector for CACHE) |
| Key format | `${serviceName.toLowerCase()}:purchase:{id}` |
| Response body | `ACTUAL_RESPONSE_BODY` set to `Order` for PUT ops (preserves fan-out semantics) |
| Batch (CRB) | `.split(body())` per item, each calling `direct:cachePut` |
| ID generation | `ensureIds(Purchase)` auto-assigns UUIDs where missing |

#end
#if($backends.contains("LANGCHAIN4JAGENT"))
${symbol_pound}${symbol_pound}${symbol_pound} LangChain4j Agent Backend (Producer — LLM)

CRO-only: an agent invocation is a stateless request→response (prompt in, completion out), which is exactly CRO's shape. The route builds a prompt from the domain `Order`, calls `langchain4j-agent:...?agent=${symbol_pound}langchain4jAgent`, and keeps the `Order` as the response body while carrying the agent's text reply in an `agentReply` header. Beans (`ChatModel`, `Agent`#if($backends.contains("LANGCHAIN4JEMBEDDING")), RAG `RetrievalAugmentor` auto-wired from the LANGCHAIN4JEMBEDDING beans#end) live in `config/LangChain4jAgentConfig.java`. See `camel-dsl-patterns.md` for the full DSL.

#end
#if($backends.contains("LANGCHAIN4JEMBEDDING"))
${symbol_pound}${symbol_pound}${symbol_pound} LangChain4j Embedding Backend (Producer — Vector Store)

Full 7-op set composed from the component's only three actions (ADD/SEARCH/REMOVE) via three shared `direct:` building blocks (`langchain4jEmbeddingUpsert`, `langchain4jEmbeddingFindStoreId`, `langchain4jEmbeddingRemove`). Domain identity is an `orderId` metadata field on each segment — never the store's generated id. GEO throws `DataNotFoundException` when the id has no stored segment; GEO/LSO return **id-only `Order` projections** (the store holds text + metadata, not full entities). Beans live in `config/LangChain4jEmbeddingConfig.java`; CRB has no route of its own (the central batch route loops the CRO path). See `camel-dsl-patterns.md` for the per-op mapping table.

#end
#if($backends.contains("REST") || $backends.contains("SOAP") || $backends.contains("GRPC"))
${symbol_pound}${symbol_pound}${symbol_pound} Header Cleanup Before HTTP Calls

```java
// MUST remove inherited headers before HTTP backend calls
.removeHeader(Exchange.HTTP_PATH)
.removeHeader(Exchange.HTTP_URL)
```

Without this, inherited headers from the consumer route override the backend URL.

#end
---

${symbol_pound}${symbol_pound} Content Negotiation

Multi-format consumers (REST) negotiate response format based on the `Accept` header.

| Accept Header | Response Format | Marshaler |
|---------------|----------------|-----------|
| `application/json` | JSON | `.marshal().json()` |
| `application/xml` | XML | `.marshal().jaxb()` |
| `application/protobuf` | Protocol Buffers | `.marshal().protobuf()` |
| `application/avro` | Apache Avro | `.marshal().avro(AvroLibrary.ApacheAvro)` |

The `ORIGINAL_ACCEPT_CONTENT_TYPE` property is set at the consumer and used by both the response path and the error handler to marshal in the correct format.

---

${symbol_pound}${symbol_pound} Framework Differences

| Aspect | SpringBoot | Quarkus |
|--------|-----------|---------|
| DI Annotation | `@Component` | `@ApplicationScoped` |
| Bean definition | `@Bean` | CDI produces |
| MapStruct config | `componentModel = "spring"` | `componentModel = "cdi"` |
| JSON marshaling | `.marshal().json()` | `.marshal(jacksonDataFormat)` with explicit ObjectMapper |
| Error handler bean | `@Bean DeadLetterChannelBuilder` | inline `deadLetterChannel()` |
| Injection strategy | `InjectionStrategy.CONSTRUCTOR` | default CDI |
| Collection injection | `List<ResponseFormatter>` | `Instance<ResponseFormatter>` |
| Native compilation | N/A | Supported via `-Pnative` |

${symbol_pound}${symbol_pound}${symbol_pound} Quarkus ObjectMapper Pattern

Quarkus requires explicit `JacksonDataFormat` setup:

```java
@Inject
ObjectMapper objectMapper;

JacksonDataFormat orderFormat;
JacksonDataFormat purchaseFormat;

@Override
public void configure() {
    orderFormat = new JacksonDataFormat(objectMapper, Order.class);
    purchaseFormat = new JacksonDataFormat(objectMapper, Purchase.class);

    from("direct:createOrderRest")
        .marshal(orderFormat)    // NOT .marshal().json()
        // ...
        .unmarshal(purchaseFormat);
}
```

---

${symbol_pound}${symbol_pound} Route ID and Endpoint ID Conventions

${symbol_pound}${symbol_pound}${symbol_pound} Route IDs (Required on all routes)

| Layer | Pattern | Example |
|-------|---------|---------|
| Consumer -- one route per format **and** operation (Kafka, JMS, AMQP, ...) | `{format}{Technology}{Operation}ConsumerRoute` | `avroKafkaCreateOrderConsumerRoute` |
| Consumer -- one route per format, operations dispatched inside (FILE, FTP, SFTP, AWS S3) | `{format}{Technology}ConsumerRoute` | `jsonFileConsumerRoute` |
| Consumer -- direct-dispatch from a controller/tool class (GraphQL, MCP) | `{technology}{Operation}Route` | `graphqlCreateOrderRoute` |
| Consumer -- REST (one route per OpenAPI operationId) | `{operation}OperationRoute` | `createOrderOperationRoute` |
| Consumer -- single polling route + handler (SQL, Cassandra, MongoDB, DynamoDB) | `{technology}ConsumerRoute` + `single{Technology}OrderEventHandlerRoute` | `sqlConsumerRoute` |
| Central | `central{Operation}Route` | `centralCreateOrderRoute` |
| Producer | `{operation}{Technology}Route` | `createOrderRestRoute` |

${symbol_pound}${symbol_pound}${symbol_pound} Endpoint IDs (Required on backend calls)

| Pattern | Example | Purpose |
|---------|---------|---------|
| `{operation}{Technology}Endpoint` | `createOrderRestEndpoint` | Central route fan-out targets |
| `central{Operation}Endpoint` | `centralCreateOrderEndpoint` | Set by `CentralCreateOrdersBatchRoute` on its call into the single-order central route |

**Why IDs matter**:
- Unit tests use `weaveById()` to mock endpoints
- Integration tests use `AdviceWith` to replace endpoints
- CamelBee topology visualization uses route/endpoint IDs

---

${symbol_pound}${symbol_pound} Operations Reference

| Code | Operation | HTTP Method | Central Route |
|------|-----------|------------|---------------|
| CRO | CreateOrder | POST | `direct:centralCreateOrder` |
| LSO | ListOrders | GET | `direct:centralListOrders` |
| GEO | GetOrder | GET | `direct:centralGetOrder` |
| REO | ReplaceOrder | PUT | `direct:centralReplaceOrder` |
| UPO | UpdateOrder | PATCH | `direct:centralUpdateOrder` |
| DEO | DeleteOrder | DELETE | `direct:centralDeleteOrder` |
| CRB | CreateOrdersBatch | POST | `direct:centralCreateOrdersBatch` |

---

${symbol_pound}${symbol_pound} Active Configuration

${symbol_pound}${symbol_pound}${symbol_pound} Interfaces (Consumers)

#foreach($interface in $interfaces.split(","))
- **${interface}**
#end

${symbol_pound}${symbol_pound}${symbol_pound} Backends (Producers)

#foreach($backend in $backends.split(","))
- **${backend}**
#end

---

${symbol_pound}${symbol_pound} Testing Architecture

| Level | Location | What It Tests | Dependencies |
|-------|----------|---------------|-------------|
| **Unit** | `src/test/` | Mapper transformations, individual route logic | Mocked backends via `weaveById()` |
| **Integration** | `src/integration-test/` | Full route flow per interface with real backends | TestContainers (Docker) |
| **Black-box** | `src/black-box-test/` | Fully dockerized end-to-end via actual protocol | Docker Compose |

${symbol_pound}${symbol_pound}${symbol_pound} Test Commands

```bash
${symbol_pound} Unit tests
./mvnw test

${symbol_pound} Integration tests (requires Docker)
./mvnw jacoco:prepare-agent failsafe:integration-test failsafe:verify

${symbol_pound} Black-box tests (fully dockerized)
./mvnw package -DskipTests
./mvnw verify -Pblack-box-test
#if( $framework.equals("QUARKUS"))

${symbol_pound} Native black-box tests
./mvnw verify -Pblack-box-test -Dbbtest.native=true
#end
```

---

${symbol_pound}${symbol_pound} Anti-Patterns

| Wrong | Right |
|-------|-------|
| Business logic in consumer route | Business logic in central route |
| Direct backend call from consumer | Route through central for orchestration |
| Headers for cross-route data | Exchange properties (survive full lifecycle) |
| Missing `.routeId()` | Always set route ID |
| Missing `.id()` on backend endpoints | Required for `weaveById()` testing |
| `http://` in Camel HTTP URLs | `http:` (no `://`) — Camel component syntax |
| Missing `bridgeEndpoint=true` | Required for dynamic HTTP URLs |
| Missing header cleanup before backend HTTP calls | Remove `HTTP_PATH`, `HTTP_URL` before backend calls |
| Hard-coded backend URLs | Use `{{config.property}}` placeholders |
| Catching exceptions in routes | Let global error handler manage via dead-letter channel |
| Returning unsanitized error messages | Use ErrorMetaResolver — log details server-side only |
| Modifying body without saving original | `.setProperty(Constants.ORIGINAL_BODY, body())` first |
| SpringBoot `.marshal().json()` in Quarkus | Use `JacksonDataFormat` with injected ObjectMapper |
| Multiple mappers in one class | Separate API mappers and Infra mappers per format |