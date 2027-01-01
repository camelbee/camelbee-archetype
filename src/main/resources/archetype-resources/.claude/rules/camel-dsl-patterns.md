#parse("/__ftp_flags_helper.vm")
---
paths:
  - "src/main/java/**/routes/**"
  - "src/main/resources/application*.yml"
---
#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
${symbol_pound} Camel 4.x Standards

CamelBee-specific Apache Camel DSL patterns and conventions (**${framework}**).

---

${symbol_pound}${symbol_pound} Quick Reference

| Element | Standard |
|---------|----------|
| Route init | `CamelBeeRouteConfigurer.configureRoute(this)` first, then `errorHandler(...)` |
| Error handler | `errorHandler(genericExceptionHandler.appErrorHandler())` (consumers) |
| No error handler | `errorHandler(noErrorHandler())` (central + producers) |
| Route ID | `.routeId("{format}{Technology}{Operation}Route")` — always required |
| Endpoint ID | `.id("{operation}{Technology}Endpoint")` — required on backend calls |
| Bean validation | `.to("bean-validator://camelbee")` |
| Original body | `.setProperty(Constants.ORIGINAL_BODY, body())` |
| Response body | `.setProperty(Constants.ACTUAL_RESPONSE_BODY, response)` |
| Dynamic HTTP | `.to("http:{{backend-purchase-rest-api.url}}?bridgeEndpoint=true")` |

---

${symbol_pound}${symbol_pound} Route Initialization

Every route class follows this initialization order:

```java
#if( $framework.equals("SPRINGBOOT"))
@Component
@RequiredArgsConstructor
#elseif( $framework.equals("QUARKUS"))
@ApplicationScoped
#end
public class MyConsumerRoute extends RouteBuilder {

#if( $framework.equals("SPRINGBOOT"))
    private final GenericExceptionHandler genericExceptionHandler;
    private final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
    private final JsonOrderMapper jsonOrderMapper;
#elseif( $framework.equals("QUARKUS"))
    @Inject GenericExceptionHandler genericExceptionHandler;
    @Inject CamelBeeRouteConfigurer camelBeeRouteConfigurer;
    @Inject JsonOrderMapper jsonOrderMapper;
#end

    @Override
    public void configure() {
        // 1. CamelBee configuration (stream caching, MDC, UnitOfWork)
        camelBeeRouteConfigurer.configureRoute(this);
        // 2. Error handler
        errorHandler(genericExceptionHandler.appErrorHandler());
        // 3. Route definitions
        from(...)
    }
}
```

| Order | Statement | Purpose |
|-------|-----------|---------|
| 1 | `camelBeeRouteConfigurer.configureRoute(this)` | Stream caching, MDC logging, CamelBeeUnitOfWork |
| 2 | `errorHandler(...)` | Global or no-error-handler per layer |
| 3 | Route definitions | Business logic |

---

${symbol_pound}${symbol_pound} Error Handler Strategy by Layer

| Layer | Error Handler | Why |
|-------|--------------|-----|
| **Consumer** | `errorHandler(genericExceptionHandler.appErrorHandler())` | Dead-letter channel to `direct:error`, formats response per protocol |
| **Central** | `errorHandler(noErrorHandler())` | Propagate to consumer's handler |
| **Producer** | `errorHandler(noErrorHandler())` | Propagate to consumer's handler |

**Exception**: gRPC and WebSocket consumers use `doTry/doCatch` because these protocols cannot auto-respond to errors via the dead-letter channel.

---

${symbol_pound}${symbol_pound} Marshaling & Unmarshaling

#if($interfacesDetails.contains("JSON") || $interfacesDetails.contains("CSVJ") || $backendsDetails.contains("JSON"))
${symbol_pound}${symbol_pound}${symbol_pound} JSON

```java
#if( $framework.equals("SPRINGBOOT"))
// Unmarshal
.unmarshal().json(JsonLibrary.Jackson, Order.class)
// Marshal
.marshal().json()
#elseif( $framework.equals("QUARKUS"))
// Setup in configure()
JacksonDataFormat orderFormat = new JacksonDataFormat(objectMapper, Order.class);
// Unmarshal
.unmarshal(orderFormat)
// Marshal
.marshal(orderFormat)
#end
```

#if($framework.equals("QUARKUS"))
**Quarkus requires explicit JacksonDataFormat** — never use `.marshal().json()` in Quarkus.
#end
#end

#if($interfacesDetails.contains("XML") || $interfacesDetails.contains("CSVX") || $backendsDetails.contains("XML") || $interfaces.contains("SOAP") || $backends.contains("SOAP"))
${symbol_pound}${symbol_pound}${symbol_pound} XML (JAXB)

```java
// Unmarshal (package-based context)
.unmarshal().jaxb("${package}.model.api.xml")
// Marshal
.marshal().jaxb()
```
#end

#if($interfacesDetails.contains("PROTO") || $interfacesDetails.contains("CSVP") || $backendsDetails.contains("PROTO"))
${symbol_pound}${symbol_pound}${symbol_pound} Protocol Buffers

```java
// Unmarshal (requires byte[] conversion first)
.convertBodyTo(byte[].class)
.unmarshal().protobuf(Order.getDefaultInstance())
// Marshal
.marshal().protobuf()
```

**Note**: REST endpoints serving binary formats (Protobuf or Avro) need streaming enabled:
```java
PlatformHttpEndpoint endpoint = camelContext.getEndpoint("platform-http:...", PlatformHttpEndpoint.class);
endpoint.setUseStreaming(true);
```
#end

#if($interfacesDetails.contains("AVRO") || $interfacesDetails.contains("CSVA") || $backendsDetails.contains("AVRO"))
${symbol_pound}${symbol_pound}${symbol_pound} Apache Avro

```java
// Unmarshal (requires byte[] conversion first)
.convertBodyTo(byte[].class)
.unmarshal().avro(AvroLibrary.ApacheAvro, Order.class)
// Marshal
.marshal().avro(AvroLibrary.ApacheAvro)
```
#end

#if($interfaces.contains("SOAP") || $backends.contains("SOAP"))
${symbol_pound}${symbol_pound}${symbol_pound} SOAP (CXF)

```java
// Consumer: SOAP body extracted automatically by CXF
// No explicit unmarshal needed — CXF does it
.convertBodyTo(${package}.model.domain.Order.class)

// Producer: CXF handles SOAP envelope
#if($framework.equals("SPRINGBOOT"))
.toD("cxf:bean:cxfPurchaseBean")  // dynamic for test support
#elseif($framework.equals("QUARKUS"))
.to("cxf:bean:cxfPurchaseBean")
#end
```

SOAP operation routing uses header:
```java
.choice()
    .when(header(OPERATION_NAME).isEqualTo("CreateOrder"))
        .to("direct:centralCreateOrder")
    .when(header(OPERATION_NAME).isEqualTo("ListOrders"))
        .to("direct:centralListOrders")
.end()
```
#end

#if($interfacesDetails.contains("CSVJ") || $interfacesDetails.contains("CSVX") || $interfacesDetails.contains("CSVP") || $interfacesDetails.contains("CSVA"))
${symbol_pound}${symbol_pound}${symbol_pound} CSV (Bindy)

```java
// Unmarshal
BindyCsvDataFormat csvFormat = new BindyCsvDataFormat(OrderEventCsv.class);
.unmarshal(csvFormat)
// Marshal
.marshal(csvFormat)
```

CSV model class:
```java
@Data
@CsvRecord(separator = ",", skipFirstLine = true)
public class OrderEventCsv {
    @DataField(pos = 1) private String transactionId;
    @DataField(pos = 2) private String operation;
    @DataField(pos = 3) private String payload;  // Base64-encoded JSON/XML
}
```

${symbol_pound}${symbol_pound}${symbol_pound}${symbol_pound} Base64 payload (easy to miss)

The `payload` field is **Base64-encoded**, not raw. CSV fields can't reliably carry commas, newlines, or quotes, so CamelBee encodes the actual JSON/XML body inside the CSV row:

1. **Producer (CSV consumer route)**: decode `payload` via `Base64.getDecoder().decode(...)` → bytes → the original JSON or XML string → unmarshal with the appropriate format
2. **Consumer emitting CSV**: marshal to JSON/XML first → `Base64.getEncoder().encodeToString(...)` → set as the `payload` field → marshal the wrapper to CSV

**Test fixtures**: `data/inttest/api/csv/*.csv` files contain Base64 values in the payload column. Generate them via `CsvDataProducer` — never hand-edit, because the Base64 string has to match a byte-exact serialization of the inner JSON/XML (order of fields, whitespace, etc.). If a CSV test suddenly fails after a model change, regenerate the fixtures.
#end

#if($interfaces.contains("GRPC") || $backends.contains("GRPC"))
${symbol_pound}${symbol_pound}${symbol_pound} gRPC (Protocol Buffers)

```java
// Consumer: gRPC message arrives as proto
from("grpc://0.0.0.0:{{grpc.port}}/${package}.grpc.OrderService" +
     "?synchronous=true&routeControlledStreamObserver=true")
    .routeId("grpcConsumerRoute")

// Operation routing by method name
.choice()
    .when(header(GrpcConstants.GRPC_METHOD_NAME_HEADER).isEqualTo("CreateOrder"))
        .to("direct:centralCreateOrder")
```

gRPC response building:
```java
.process(e -> {
    Order order = e.getMessage().getBody(Order.class);
    var protoOrder = grpcOrderMapper.domainToGrpcOrder(order);
    e.getMessage().setBody(
        CreateOrderResponse.newBuilder().setOrder(protoOrder).build()
    );
})
```
#end

---

${symbol_pound}${symbol_pound} Consumer Route Patterns by Protocol

#if($interfaces.contains("REST"))
${symbol_pound}${symbol_pound}${symbol_pound} REST (OpenAPI-driven)

**OpenAPI → Route binding**: The OpenAPI `operationId` directly maps to a `direct:` endpoint name. To add a new REST operation, add it to `openapi/order-api.yaml` with an `operationId`, then create a matching `from("direct:{operationId}")` route.

| OpenAPI operationId | Route from() | Central route |
|---|---|---|
| `listOrders` | `from("direct:listOrders")` | `direct:centralListOrders` |
| `createOrder` | `from("direct:createOrder")` | `direct:centralCreateOrder` |
| `getOrder` | `from("direct:getOrder")` | `direct:centralGetOrder` |
| `replaceOrder` | `from("direct:replaceOrder")` | `direct:centralReplaceOrder` |
| `updateOrder` | `from("direct:updateOrder")` | `direct:centralUpdateOrder` |
| `deleteOrder` | `from("direct:deleteOrder")` | `direct:centralDeleteOrder` |
| `createOrdersBatch` | `from("direct:createOrdersBatch")` | `direct:centralCreateOrdersBatch` |

**The `rest().openApi()` binding below is MANDATORY — never replace it with hand-defined verbs.** REST endpoints must come from the OpenAPI spec; defining them manually (`rest().get("/orders").to(...)`) detaches the API from the spec that the generated `model/api` classes, Postman collection, and test clients are derived from. To change the API (new paths, params, response types): edit the spec YAML, run `./mvnw generate-sources`, and align the `direct:{operationId}` route names. Renaming the spec file itself (`order-api.yaml` → `<your-domain>-api.yaml`) is fine — update the path in this binding AND in the pom.xml OpenAPI Generator `<inputSpec>`; the binding mechanism stays.

```java
// OpenAPI specification binding (endpoints auto-created from spec)
restConfiguration().bindingMode(RestBindingMode.off);
rest().openApi().specification("openapi/order-api.yaml").missingOperation("ignore");

// Each operation is routed from a direct: endpoint (named by OpenAPI operationId)
from("direct:createOrder")
    .routeId("createOrderOperationRoute")
    .process(this::setOriginalContentTypeProperties)
    // Single-format: unmarshal inline; multi-format: route to direct:unmarshalOrder
#if($framework.equals("SPRINGBOOT"))
    .unmarshal().json(JsonLibrary.Jackson, Order.class)
#elseif($framework.equals("QUARKUS"))
    .unmarshal(orderFormat)
#end
    .to("bean-validator://camelbee")
    .convertBodyTo(Order.class)
    .to("direct:centralCreateOrder")
    .convertBodyTo(JsonOrder.class)
#if($framework.equals("SPRINGBOOT"))
    .marshal().json()
#elseif($framework.equals("QUARKUS"))
    .marshal(jsonOrderFormat)
#end
    .process(this::setOriginalContentTypePropertiesBack)
    .setHeader(HTTP_RESPONSE_CODE, constant(201))
```
#end

${symbol_pound}${symbol_pound}${symbol_pound}${symbol_pound} Multi-Format Choice Routing

When REST supports **multiple formats** (JSON + XML + Proto + Avro), the consumer uses dedicated choice routes instead of inline unmarshal. The decision is made at project generation time:

- **Single format** → unmarshal directly inline (as shown above)
- **Multiple formats** → route to `direct:unmarshalOrder` / `direct:marshalOrder`

```java
// Multi-format: route to choice handler instead of inline unmarshal
from("direct:createOrder")
    .routeId("createOrderOperationRoute")
    .process(this::setOriginalContentTypeProperties)
    .to("direct:unmarshalOrder")  // choice-based unmarshal
    .convertBodyTo(Order.class)
    .to("direct:centralCreateOrder")
    .to("direct:marshalOrder")   // choice-based marshal
    .process(this::setOriginalContentTypePropertiesBack)
    .setHeader(HTTP_RESPONSE_CODE, constant(201))
```

The `direct:unmarshalOrder` route selects the unmarshaler based on `ORIGINAL_CONTENT_TYPE`:
```java
from("direct:unmarshalOrder")
    .choice()
        .when(exchangeProperty(ORIGINAL_CONTENT_TYPE).contains(APPLICATION_JSON))
            .unmarshal().json(JsonLibrary.Jackson, Order.class)
            .to("bean-validator://camelbee")
        .when(exchangeProperty(ORIGINAL_CONTENT_TYPE).contains(APPLICATION_XML))
            .unmarshal().jaxb("${package}.model.api.xml")
        .when(exchangeProperty(ORIGINAL_CONTENT_TYPE).contains(APPLICATION_PROTOBUF))
            .convertBodyTo(byte[].class)
            .unmarshal().protobuf(Order.getDefaultInstance())
        .when(exchangeProperty(ORIGINAL_CONTENT_TYPE).contains(APPLICATION_AVRO))
            .convertBodyTo(byte[].class)
            .unmarshal().avro(AvroLibrary.ApacheAvro, Order.class)
    .end();
```

The `direct:marshalOrder` route selects the marshaler based on `ORIGINAL_ACCEPT_CONTENT_TYPE`:
```java
from("direct:marshalOrder")
    .choice()
        .when(exchangeProperty(ORIGINAL_ACCEPT_CONTENT_TYPE).contains(APPLICATION_JSON))
            .convertBodyTo(JsonOrder.class)
            .marshal().json()
        .when(exchangeProperty(ORIGINAL_ACCEPT_CONTENT_TYPE).contains(APPLICATION_XML))
            .convertBodyTo(XmlOrder.class)
            .marshal().jaxb()
        .when(exchangeProperty(ORIGINAL_ACCEPT_CONTENT_TYPE).contains(APPLICATION_PROTOBUF))
            .convertBodyTo(ProtoOrder.class)
            .marshal().protobuf()
        .when(exchangeProperty(ORIGINAL_ACCEPT_CONTENT_TYPE).contains(APPLICATION_AVRO))
            .convertBodyTo(AvroOrder.class)
            .marshal().avro(AvroLibrary.ApacheAvro)
    .end();
```

**Similar choice routes exist for lists**: `direct:unmarshalOrders` / `direct:marshalOrders` handle the ListOrders and CreateOrdersBatch operations.

#if($interfaces.contains("KAFKA") || $interfaces.contains("AMQP") || $interfaces.contains("JMS") || $interfaces.contains("RABBITMQ") || $interfaces.contains("MQTT") || $interfaces.contains("AWSSQS"))
${symbol_pound}${symbol_pound}${symbol_pound} Messaging Consumers (Kafka, AMQP, JMS, RabbitMQ, MQTT)

Common pattern for all messaging consumers:

```java
from("kafka:{{${serviceName.toLowerCase()}.northbound-createorder-topic}}-json")  // or amqp:queue:, jms:queue:, rabbitmq:, mqtt:
    .routeId("jsonKafkaCreateOrderConsumerRoute")
#if($framework.equals("SPRINGBOOT"))
    .unmarshal().json(JsonLibrary.Jackson, Order.class)
#elseif($framework.equals("QUARKUS"))
    .unmarshal(orderFormat)
#end
    .convertBodyTo(Order.class)
    .to("direct:centralCreateOrder");
```

Messaging-specific endpoint options:

| Protocol | Key Options |
|----------|-------------|
| **Kafka** | `kafka:{{${serviceName.toLowerCase()}.northbound-{operation}-topic}}-{format}` |
| **AMQP** | `amqp:queue:{{${serviceName.toLowerCase()}.northbound-{operation}-queue}}-{format}?disableReplyTo=true&jmsMessageType=Text&transacted=true&receiveTimeout=30000` |
| **JMS** | `jms:queue:{{${serviceName.toLowerCase()}.northbound-{operation}-queue}}-{format}?disableReplyTo=true&jmsMessageType=Text&transacted=true&receiveTimeout=30000` |
| **RabbitMQ** | `spring-rabbitmq:${serviceName.toLowerCase()}-northbound?queues={{${serviceName.toLowerCase()}.northbound-{operation}-queue}}-{format}&routingKey=${serviceName.toLowerCase()}.{operation}.{format}` |
| **MQTT** | `paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-{operation}-topic}}-{format}?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=${serviceName.toLowerCase()}-{operation}-consumer` |
| **AWS SQS** | `aws2-sqs://{{${serviceName.toLowerCase()}.northbound-{operation}-queue}}-{format}` |

AMQP/JMS consumer example (same pattern, different component):
```java
from("amqp:queue:{{${serviceName.toLowerCase()}.northbound-createorder-queue}}-json" +
     "?disableReplyTo=true&jmsMessageType=Text&transacted=true&receiveTimeout=30000")
    .routeId("jsonAmqpCreateOrderConsumerRoute")
#if($framework.equals("SPRINGBOOT"))
    .unmarshal().json(JsonLibrary.Jackson, Order.class)
#elseif($framework.equals("QUARKUS"))
    .unmarshal(orderFormat)
#end
    .convertBodyTo(Order.class)
    .to("direct:centralCreateOrder");
```

RabbitMQ consumer (uses exchange + routing key):
```java
from("spring-rabbitmq:${serviceName.toLowerCase()}-northbound" +
     "?queues={{${serviceName.toLowerCase()}.northbound-createorder-queue}}-json" +
     "&routingKey=${serviceName.toLowerCase()}.createorder.json")
    .routeId("jsonRabbitMqCreateOrderConsumerRoute")
    .unmarshal().json(JsonLibrary.Jackson, Order.class)
    .convertBodyTo(Order.class)
    .to("direct:centralCreateOrder");
```

MQTT consumer (topic-based, extracts transactionId from MQTT user properties):
```java
from("paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-createorder-topic}}-json" +
     "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}" +
     "&clientId=${serviceName.toLowerCase()}-createorder-consumer")
    .routeId("jsonMqttCreateOrderConsumerRoute")
    .process(e -> { /* extract transactionId from MQTT user properties */ })
    .unmarshal().json(JsonLibrary.Jackson, Order.class)
    .convertBodyTo(Order.class)
    .to("direct:centralCreateOrder");
```

AWS SQS consumer (uses OrderEvent wrapper — SQS doesn't reliably pass custom headers):
```java
from("aws2-sqs://{{${serviceName.toLowerCase()}.northbound-createorder-queue}}-json")
    .routeId("jsonAwsSqsCreateOrderConsumerRoute")
    .unmarshal().json(JsonLibrary.Jackson, OrderEvent.class)
    .process(e -> { /* extract transactionId from OrderEvent wrapper, set body to inner Order */ })
    .convertBodyTo(Order.class)
    .to("direct:centralCreateOrder");
```

Binary formats (Proto, Avro) on messaging:
```java
// Kafka: set deserializer for binary
from("kafka:{{${serviceName.toLowerCase()}.northbound-createorder-topic}}-proto" +
     "?valueDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer" +
     "&keyDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer")

// AMQP/JMS: use Bytes message type for binary
amqp:queue:{{queue}}-proto?jmsMessageType=Bytes  // (vs Text for JSON/XML)
```
#end

#if($interfaces.contains("FILE"))
${symbol_pound}${symbol_pound}${symbol_pound} File Consumer

```java
from("file://inputdir/json/?readLock=changed&move=.done" +
     "&moveFailed=.error/${symbol_dollar}{file:name.noext}-${symbol_dollar}{date:now:yyyyMMddHHmmssSSS}")
    .routeId("jsonFileConsumerRoute")
    .choice()
        .when(/* fileNameStartsWith(exchange, "createorder") */)
            .unmarshal().json(JsonLibrary.Jackson, Order.class)
            .convertBodyTo(Order.class)
            .to("direct:centralCreateOrder")
        .when(/* fileNameStartsWith(exchange, "createordersbatch") */)
            .unmarshal().json(JsonLibrary.Jackson, Order[].class)
            .to("direct:centralCreateOrdersBatch")
    .end();
```

| File Option | Value | Purpose |
|-------------|-------|---------|
| `readLock=changed` | File lock strategy | Wait until file is fully written |
| `move=.done` | Processed file directory | Move after success |
| `moveFailed=.error/...` | Error directory | Move after failure with timestamp |
| Filename prefix | `createorder`, `replaceorder`, etc. | Operation dispatch |
#end

#if($hasFtpInterface)
${symbol_pound}${symbol_pound}${symbol_pound} FTP Consumer

Same filename-prefix dispatch pattern as FILE, but polling a real `ftp-server` container (`delfer/alpine-ftp-server` — multi-arch vsftpd) instead of a local directory — connection details come from `{{${serviceName.toLowerCase()}.ftp.*}}` properties in `application.yml`.

```java
from("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/inputdir/json" +
     "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}" +
     "&binary=true&passiveMode=true&delay={{${serviceName.toLowerCase()}.ftp.poll.period}}" +
     "&readLock=changed&move=.done&moveFailed=.error/${symbol_dollar}{file:name.noext}-${symbol_dollar}{date:now:yyyyMMddHHmmssSSS}")
    .routeId("jsonFtpConsumerRoute")
    .choice()
        .when(/* fileNameStartsWith(exchange, "createorder") */)
            .unmarshal().json(JsonLibrary.Jackson, Order.class)
            .convertBodyTo(Order.class)
            .to("direct:centralCreateOrder")
    .end();
```

| FTP Option | Value | Purpose |
|-------------|-------|---------|
| `binary=true` | Transfer mode | Required for Proto/Avro binary payloads (safe for text formats too) |
| `passiveMode=true` | Data channel mode | Needed for the client (app container) to reach the server through Docker networking |
| `username`/`password` | `{{${serviceName.toLowerCase()}.ftp.username/password}}` | Credentials — must match the `ftp-server` service in `compose-backends.yml` |
| `readLock=changed`, `move=.done`, `moveFailed=.error/...` | Same semantics as FILE | Wait for full write, then archive processed/failed files on the FTP server itself |

Backend/producer side (`FtpProducerRoute.java`) supports `CRO`/`REO`/`UPO`/`DEO` only (no `CRB` — no native batch write, same limitation as the FILE backend).
#end

#if($interfaces.contains("SFTP"))
${symbol_pound}${symbol_pound}${symbol_pound} SFTP Consumer

Same shape as FTP (filename-prefix dispatch, real container — `atmoz/sftp` instead of `delfer/alpine-ftp-server`), but SSH-based: **no `passiveMode`** (that's an FTP-only active/passive data-channel concept, meaningless over a single SSH tunnel) and requires `strictHostKeyChecking=no` since the container has no known-hosts entry.

```java
from("sftp://{{${serviceName.toLowerCase()}.sftp.host}}:{{${serviceName.toLowerCase()}.sftp.port}}/inputdir/json" +
     "?username={{${serviceName.toLowerCase()}.sftp.username}}&password={{${serviceName.toLowerCase()}.sftp.password}}" +
     "&binary=true&strictHostKeyChecking=no&delay={{${serviceName.toLowerCase()}.sftp.poll.period}}" +
     "&readLock=changed&move=.done&moveFailed=.error/${symbol_dollar}{file:name.noext}-${symbol_dollar}{date:now:yyyyMMddHHmmssSSS}")
    .routeId("jsonSftpConsumerRoute")
```

Backend/producer side (`SftpProducerRoute.java`) supports `CRO`/`REO`/`UPO`/`DEO` only, same as FTP.
#end

#if($interfaces.contains("AWSS3"))
${symbol_pound}${symbol_pound}${symbol_pound} AWS S3 Consumer

```java
from("aws2-s3://{{${serviceName.toLowerCase()}.northbound-events-bucket}}" +
     "?prefix=json/&moveAfterRead=true" +
     "&destinationBucket={{${serviceName.toLowerCase()}.northbound-events-bucket}}" +
     "&destinationBucketPrefix=processed/json/&autoCreateBucket=false")
    .routeId("jsonAwsS3ConsumerRoute")
    .choice()
        .when(/* S3 key starts with "json/createorder" */)
            .unmarshal().json(JsonLibrary.Jackson, Order.class)
            .convertBodyTo(Order.class)
            .to("direct:centralCreateOrder")
        .when(/* S3 key starts with "json/replaceorder" */)
            .unmarshal().json(JsonLibrary.Jackson, Order.class)
            .convertBodyTo(Order.class)
            .to("direct:centralReplaceOrder")
    .end();
```

| S3 Option | Value | Purpose |
|-----------|-------|---------|
| `prefix=json/` | S3 key prefix filter | Only poll objects with this prefix |
| `moveAfterRead=true` | Move after processing | Prevents reprocessing |
| `destinationBucketPrefix=processed/json/` | Target prefix | Move processed files to processed/ |
| `autoCreateBucket=false` | Bucket management | Bucket must pre-exist |
| S3 key prefix | `json/createorder`, `json/replaceorder`, etc. | Operation dispatch |
#end

#if($interfaces.contains("WEBSOCKET"))
${symbol_pound}${symbol_pound}${symbol_pound} WebSocket Consumer

```java
#if($framework.equals("QUARKUS"))
from("vertx-websocket:/camelbee?fireWebSocketConnectionEvents=true" + /* allowedOriginPattern */)
#else
from("vertx-websocket:0.0.0.0:{{camelbee.websocket-server.port}}/camelbee?fireWebSocketConnectionEvents=true" + /* allowedOriginPattern */)
#end
    .routeId("websocket-endpoint")
    .choice()
        .when(/* OPEN */)
            .to("direct:webSocketOpen")          // webSocketSessions::open remembers the client
        .when(/* CLOSE */)
            .process(webSocketSessions::close)
        .when(/* MESSAGE */)
            .threads()                           // direct threading (~12% faster than SEDA)
            .to("direct:webSocketMessage");      // webSocketSessions::attach, then doTry/doCatch around the order event
```

**Replies**: send them with `.to("direct:webSocketReply")`, which looks the client up in `WebSocketSessions`. Don't use the `vertx-websocket` producer for a reply to one client: it walks through all connected clients for every message.

**Key**: WebSocket and gRPC use `doTry/doCatch` — the dead-letter channel cannot send protocol-correct error responses for these.
#end

#if($interfaces.contains("GRAPHQL"))
${symbol_pound}${symbol_pound}${symbol_pound} GraphQL Consumer

```java
// Direct routes per operation (no REST DSL)
from("direct:graphqlCreateOrder")
    .routeId("graphqlCreateOrderRoute")
    .process(e -> {
        // OAuth validation
        if (!JwtAuthorizationUtils.hasAllRoles(exchange, "app-service", "createOrder")) {
            throw new InsufficientPrivilegesException("ERROR-AUTH010", "Insufficient privileges");
        }
    })
    .to("direct:centralCreateOrder");
```
#end

#if($interfaces.contains("MCP"))
${symbol_pound}${symbol_pound}${symbol_pound} MCP Consumer (Model Context Protocol)

```java
from("direct:mcpCreateOrder")
    .routeId("mcpCreateOrderRoute")
    .process(e -> {
        // OAuth validation (role + scope)
    })
    .to("direct:centralCreateOrder");
```
#end

#if($interfaces.contains("SQL") || $interfaces.contains("JPA") || $interfaces.contains("MONGODB") || $interfaces.contains("CASSANDRA") || $interfaces.contains("AWSDYNAMODB"))
${symbol_pound}${symbol_pound}${symbol_pound} Database Consumers (SQL, JPA, MongoDB, Cassandra, DynamoDB)

All database consumers poll for events, split results, and route each event to the appropriate central route based on event type.

| Technology | Polling Pattern | Route ID |
|------------|----------------|----------|
| **SQL** | `sql:classpath:sql/getOrderEvents.sql?outputType=SelectList&maxMessagesPerPoll=10` | `sqlConsumerRoute` |
| **JPA** | `jpa:OrderEventEntity?namedQuery=getOrderEvents&delay=1s&consumeDelete=true&maximumResults=5` | `jpaConsumerOrder` |
| **MongoDB** | `mongodb:mongoBean?database=...&collection=...&persistentTailTracking=true&persistentId=mongodbConsumerTracker` | `mongodbConsumerRoute` |
| **Cassandra** | `cql://{{contact-points}}/{{keyspace}}?cql=SELECT...WHERE status='READY' LIMIT 10 ALLOW FILTERING&delay={{poll.period}}` | `cassandraConsumerRoute` |
| **DynamoDB** | `timer:dynamodbOrderEventsPoller?period={{poll.period}}` then `aws2-ddb:...?operation=Scan` | `awsDynamoDbConsumerRoute` |

SQL consumer example:
```java
from("sql:classpath:sql/getOrderEvents.sql?outputType=SelectList" +
     "&outputClass=${package}.model.api.sql.OrderEventSql&maxMessagesPerPoll=10")
    .routeId("sqlConsumerRoute")
    .split(body())
    .to("direct:singleSqlOrderEventHandler");

from("direct:singleSqlOrderEventHandler")
    .routeId("singleSqlOrderEventHandlerRoute")
    .choice()
        .when(/* eventType == "createOrder" */).to("direct:centralCreateOrder")
        .when(/* eventType == "replaceOrder" */).to("direct:centralReplaceOrder")
        // ... per operation
    .end();
```

MongoDB consumer (tailable cursor on capped collection):
```java
from("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}" +
     "&collection={{${serviceName.toLowerCase()}.mongodb.events-collection}}" +
     "&persistentTailTracking=true&persistentId=mongodbConsumerTracker" +
     "&tailTrackDb={{${serviceName.toLowerCase()}.mongodb.database}}&tailTrackCollection=camel_tail_tracking")
    .routeId("mongodbConsumerRoute")
    .split(body())
    .to("direct:singleMongodbOrderEventHandler");
```

Cassandra consumer (CQL polling):
```java
from("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}/{{${serviceName.toLowerCase()}.cassandra.keyspace}}" +
     "?cql=SELECT id,eventtype,status,contenttype,payload,transactionid " +
     "FROM camelbee_order_events WHERE status='READY' LIMIT 10 ALLOW FILTERING" +
     "&delay={{${serviceName.toLowerCase()}.cassandra.poll.period:1000}}")
    .routeId("cassandraConsumerRoute")
    .split(body())
    .to("direct:singleCassandraOrderEventHandler");
```

DynamoDB consumer (timer + scan — no native consumer):
```java
from("timer:dynamodbOrderEventsPoller?period={{${serviceName.toLowerCase()}.awsdynamodb.poll.period:1000}}")
    .routeId("awsDynamoDbConsumerRoute")
    .to("aws2-ddb:{{${serviceName.toLowerCase()}.awsdynamodb.order-events-table}}?operation=Scan")
    .process(e -> { /* filter for status=READY, update status to IN_PROGRESS */ })
    .split(body())
    .to("direct:singleAwsDynamoDbOrderEventHandler");
```
#end

---

${symbol_pound}${symbol_pound} Producer Route Patterns by Protocol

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
    .marshal(purchaseFormat)
    .to("http:{{backend-purchase-rest-api.url}}?bridgeEndpoint=true")
    .unmarshal(purchaseFormat)
#end
    .convertBodyTo(Order.class)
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
        Purchase purchase = sqlPurchaseMapper.domainOrderToSqlPurchase(order);
        e.getMessage().setBody(purchase);
        e.getMessage().setHeader(SqlConstants.SQL_RETRIEVE_GENERATED_KEYS, true);
    })
    .to("sql:{{sql.insert.purchase}}?dataSource=#{{vendorDataSource}}")
        .id("createOrderSqlEndpoint")
    // Insert items via split
    .split(method(this, "extractItems"))
        .to("sql:{{sql.insert.item}}?dataSource=#{{vendorDataSource}}")
    .end();
```

Oracle-specific ID handling:
```java
// Oracle doesn't support RETURN_GENERATED_KEYS — use sequence
.to("sql:SELECT purchase_seq.NEXTVAL AS id FROM DUAL?dataSource=#oracleDataSource")
.process(e -> { /* extract sequence value */ })
```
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
#if( $framework.equals("SPRINGBOOT"))
    .to("jpa:${package}.model.infra.jpa.Purchase?entityManagerFactory=#{{jpaEntityManagerFactory}}")
#elseif( $framework.equals("QUARKUS"))
    .to("jpa-{{jpaVendor}}:${package}.model.infra.jpa.Purchase")
#end
        .id("createOrderJpaEndpoint");
```

Named queries for reads:
```java
.to("jpa:Purchase?namedQuery=Purchase.findPurchaseBySalesChannelAndId&singleResult=true")
```
#end

#if($backends.contains("MOCK"))
${symbol_pound}${symbol_pound}${symbol_pound} Mock Backend

```java
from("direct:createOrderMock").routeId("createOrderMockRoute")
    .errorHandler(noErrorHandler())
    .process(e -> {
        Order order = e.getProperty(Constants.ORIGINAL_BODY, Order.class);
        // Generate response with IDs, timestamps
        order.setId(String.valueOf(idSequence.incrementAndGet()));
        order.setStatus(StatusEnum.CONFIRMED);
        order.setLastUpdateTimestamp(OffsetDateTime.now());
        e.setProperty(Constants.ACTUAL_RESPONSE_BODY, order);
    });
```
#end

#if($backends.contains("FILE"))
${symbol_pound}${symbol_pound}${symbol_pound} File Backend

```java
from("direct:createOrderFile").routeId("createOrderFileRoute")
    .errorHandler(noErrorHandler())
    .process(e -> {
        Order order = e.getProperty(Constants.ORIGINAL_BODY, Order.class);
        e.getMessage().setBody(jsonPurchaseMapper.domainOrderToJsonPurchase(order));
    })
    .marshal().json()
    .setHeader(Exchange.FILE_NAME, simple(
        "purchase-${symbol_dollar}{date:now:yyyyMMddHHmmssSSS}-${symbol_dollar}{exchangeProperty.transactionId}.json"))
    .to("file://outputdir/purchase/create/json/");
```
#end

#if($hasFtpBackend)
${symbol_pound}${symbol_pound}${symbol_pound} FTP Backend

Same shape as the File backend, writing to a real `ftp-server` container instead of a local directory. Supports `CRO`/`REO`/`UPO`/`DEO` only — no `CRB` (no native batch write).

```java
from("direct:createOrderFtp").routeId("createOrderFtpRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(${symbol_dollar}{package}.model.infra.json.Purchase.class)
    .marshal().json()
    .process(this::setFileName)
    .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/createpurchase/json" +
        "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
```
#end

#if($backends.contains("SFTP"))
${symbol_pound}${symbol_pound}${symbol_pound} SFTP Backend

Same shape as the FTP backend, writing to a real `sftp-server` container (`atmoz/sftp`) over SSH instead of plain FTP — no `passiveMode`, needs `strictHostKeyChecking=no`. Supports `CRO`/`REO`/`UPO`/`DEO` only.

```java
.to("sftp://{{${serviceName.toLowerCase()}.sftp.host}}:{{${serviceName.toLowerCase()}.sftp.port}}/outputdir/purchase/createpurchase/json" +
    "?username={{${serviceName.toLowerCase()}.sftp.username}}&password={{${serviceName.toLowerCase()}.sftp.password}}&binary=true&strictHostKeyChecking=no");
```
#end

#if($backends.contains("SOAP"))
${symbol_pound}${symbol_pound}${symbol_pound} SOAP Backend (CXF)

```java
from("direct:createOrderSoap").routeId("createOrderSoapRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .process(e -> {
        // Set CXF operation name and namespace
        e.getIn().setHeader(CxfConstants.OPERATION_NAME, "CreatePurchase");
        e.getIn().setHeader(CxfConstants.OPERATION_NAMESPACE, "http://www.camelbee.io/purchases/");
    })
#if($framework.equals("SPRINGBOOT"))
    .toD("cxf:bean:cxfPurchaseBean")  // .toD() for test support
#elseif($framework.equals("QUARKUS"))
    .to("cxf:bean:cxfPurchaseBean")
#end
    .process(e -> {
        // Extract response from CXF MessageContentsList
        MessageContentsList list = (MessageContentsList) e.getIn().getBody();
        e.getIn().setBody(list.get(0));
    })
    .convertBodyTo(Order.class)
    .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
```
#end

#if($backends.contains("GRPC"))
${symbol_pound}${symbol_pound}${symbol_pound} gRPC Backend

```java
from("direct:createOrderGrpc").routeId("createOrderGrpcRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .process(e -> {
        // Build proto request with Purchase and transactionId
        var request = CreatePurchaseRequest.newBuilder()
            .setPurchase(grpcPurchaseMapper.domainToGrpcPurchase(e.getIn().getBody(Purchase.class)))
            .build();
        e.getIn().setBody(request);
    })
    .to("grpc://{{backend-purchase-grpc-api.url}}/${package}.purchase.grpc.PurchaseService" +
        "?method=CreatePurchase")
    .process(e -> {
        // Extract Purchase from gRPC response
        var response = e.getIn().getBody(CreatePurchaseResponse.class);
        e.getIn().setBody(grpcPurchaseMapper.grpcToDomainOrder(response.getPurchase()));
    })
    .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
```
#end

#if($backends.contains("KAFKA") || $backends.contains("AMQP") || $backends.contains("JMS") || $backends.contains("RABBITMQ") || $backends.contains("MQTT") || $backends.contains("AWSSQS") || $backends.contains("AWSSNS"))
${symbol_pound}${symbol_pound}${symbol_pound} Messaging Backends (Kafka/AMQP/JMS/RabbitMQ/MQTT/AWS SQS/AWS SNS)

All messaging backends are **fire-and-forget** — they do not set `ACTUAL_RESPONSE_BODY`.

Kafka backend (already shown above in architecture examples).

AMQP backend (same pattern as JMS, different component):
```java
from("direct:createOrderAmqp").routeId("createOrderAmqpRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .removeHeaders("*")
    .convertBodyTo(Purchase.class)
#if($framework.equals("SPRINGBOOT"))
    .marshal().json()
#elseif($framework.equals("QUARKUS"))
    .marshal(purchaseFormat)
#end
    .to("amqp:queue:{{${serviceName.toLowerCase()}.southbound-createorder-queue}}" +
        "?disableReplyTo=true&clientId=camelbee&jmsMessageType=Text");
```

JMS backend:
```java
from("direct:createOrderJms").routeId("createOrderJmsRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .removeHeaders("*")
    .convertBodyTo(Purchase.class)
    .marshal().json()
    .to("jms:queue:{{${serviceName.toLowerCase()}.southbound-createorder-queue}}" +
        "?disableReplyTo=true&clientId=camelbee&jmsMessageType=Text");
```

RabbitMQ backend (uses exchange + routing key):
```java
from("direct:createOrderRabbitMq").routeId("createOrderRabbitMqRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .removeHeaders("*")
    .setExchangePattern(ExchangePattern.InOnly)
    .convertBodyTo(Purchase.class)
    .marshal().json()
    .to("spring-rabbitmq:${serviceName.toLowerCase()}-southbound" +
        "?routingKey=${serviceName.toLowerCase()}.createorder.json&autoDeclareProducer=true");
```

MQTT backend (requires byte[] conversion):
```java
from("direct:createOrderMqtt").routeId("createOrderMqttRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .marshal().json()
    .convertBodyTo(byte[].class)  // MQTT requires byte[] payload
    .to("paho-mqtt5:{{${serviceName.toLowerCase()}.southbound-createorder-topic}}" +
        "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}" +
        "&clientId=camelbee-createorder-producer");
```

AWS SQS backend (JSON and XML only, queue name has format suffix):
```java
from("direct:createOrderAwsSqs").routeId("createOrderAwsSqsRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .removeHeaders("*")
    .convertBodyTo(Purchase.class)
    .marshal().json()
    .to("aws2-sqs://{{${serviceName.toLowerCase()}.southbound-createorder-queue}}-json");
```

AWS SNS backend (topic-based, JSON and XML only):
```java
from("direct:createOrderAwsSns").routeId("createOrderAwsSnsRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .removeHeaders("*")
    .convertBodyTo(Purchase.class)
    .marshal().json()
    .to("aws2-sns://{{${serviceName.toLowerCase()}.southbound-createorder-topic-sns}}-json");
```

| Messaging Backend | Key Differences |
|---|---|
| **AMQP/JMS** | `jmsMessageType=Text` for JSON/XML, `Bytes` for Proto/Avro |
| **RabbitMQ** | `ExchangePattern.InOnly`, routing key includes operation + format |
| **MQTT** | Requires `.convertBodyTo(byte[].class)` before send, unique `clientId` per operation |
| **AWS SQS** | Queue name has format suffix (`-json`, `-xml`), JSON and XML only |
| **AWS SNS** | Topic name has format suffix (`-json`, `-xml`), JSON and XML only |
#end

#if($backends.contains("CASSANDRA") || $backends.contains("MONGODB") || $backends.contains("AWSDYNAMODB"))
${symbol_pound}${symbol_pound}${symbol_pound} NoSQL Database Backends (Cassandra, MongoDB, DynamoDB)

All NoSQL backends set `ACTUAL_RESPONSE_BODY` and support cursor-based pagination on List operations.

Cassandra backend (CQL with parameterized queries):
```java
from("direct:createOrderCassandra").routeId("createOrderCassandraRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .process(e -> { /* ensure UUID format, prepare CQL params */ })
    .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}/{{${serviceName.toLowerCase()}.cassandra.keyspace}}" +
        "?cql=INSERT INTO camelbee_purchases_table (id,...) VALUES (?,?,...)")
    // Split items and insert each
    .split(method(this, "extractItems"))
        .to("cql://...?cql=INSERT INTO camelbee_purchaseitems_table ...")
    .end()
    .convertBodyTo(Order.class)
    .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
```

MongoDB backend (BSON Document operations):
```java
from("direct:createOrderMongoDb").routeId("createOrderMongoDbRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .process(e -> { /* convert Purchase to org.bson.Document with ObjectId */ })
    .to("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}" +
        "&collection={{${serviceName.toLowerCase()}.mongodb.purchases-collection}}&operation=insert")
    // Split items and push each to items array
    .split(method(this, "extractItems"))
        .to("mongodb:...&operation=update")  // $push to items array
    .end()
    .convertBodyTo(Order.class)
    .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
```

DynamoDB backend (single-table with embedded items):
```java
from("direct:createOrderAwsDynamoDb").routeId("createOrderAwsDynamoDbRoute")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .process(e -> {
        // Convert Purchase to DynamoDB AttributeValue map (items embedded as List of Maps)
        Map<String, AttributeValue> item = purchaseToAttributeMap(purchase);
        e.getIn().setHeader(Ddb2Constants.ITEM, item);
    })
    .to("aws2-ddb:{{${serviceName.toLowerCase()}.awsdynamodb.purchases-table}}?operation=PutItem")
    .convertBodyTo(Order.class)
    .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
```
#end

#if($backends.contains("AWSS3"))
${symbol_pound}${symbol_pound}${symbol_pound} AWS S3 Backend

```java
from("direct:createOrderAwsS3").routeId("createOrderAwsS3Route")
    .errorHandler(noErrorHandler())
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .marshal().json()  // or .marshal().jaxb(), .marshal().protobuf(), .marshal().avro(ApacheAvro)
    .removeHeader(AWS2S3Constants.CONTENT_LENGTH)
    .process(e -> { /* set S3 key: purchase/createpurchase/json/{timestamp}-{transactionId}.json */ })
    .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
```

| S3 Backend Option | Value | Purpose |
|---|---|---|
| Key prefix | `purchase/{operation}/{format}/` | Organize by operation and format |
| Key suffix | `{timestamp}-{transactionId}.{ext}` | Unique key per message |
| `removeHeader(CONTENT_LENGTH)` | Required | S3 component calculates content length |
#end

#if($backends.contains("CACHE"))
${symbol_pound}${symbol_pound}${symbol_pound} Cache Backend (Write-Through)

Vendor selected at generation time via `backendsDetails` (position of CACHE): `REDIS`, `VALKEY`, `CAFFEINE`, or `INFINISPAN`. Values are serialized as JSON. Operations are limited to **writes** (CRO, CRB, REO, UPO, DEO) — LSO and GEO are intentionally NOT supported because read paths need cache-aside / read-through patterns that don't fit the fan-out architecture.

**Shared dispatch pattern** — vendor-specific `direct:cachePut` and `direct:cacheDelete` routes are called by every operation:

```java
// Vendor-specific PUT dispatch (generated once, reused by all write ops)
#if($backendCacheDetails.contains("REDIS") || $backendCacheDetails.contains("VALKEY"))
from("direct:cachePut").routeId("cachePutRoute")
    .to("spring-redis://{{${serviceName.toLowerCase()}.cache.host}}:{{${serviceName.toLowerCase()}.cache.port}}?redisTemplate=${symbol_pound}stringRedisTemplate");

// Per-op route — set vendor headers, delegate to dispatch
from("direct:createOrderCache").routeId("createOrderCacheRoute")
    .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
    .convertBodyTo(Purchase.class)
    .process(e -> {
        Purchase p = e.getIn().getBody(Purchase.class);
        ensureIds(p);
        e.setProperty("cachedPurchase", p);
        e.getIn().setHeader(RedisConstants.COMMAND, "SET");
        e.getIn().setHeader(RedisConstants.KEY, CACHE_KEY_PREFIX + p.getId());
        e.getIn().setHeader(RedisConstants.VALUE, serializePurchase(p));
    })
    .to("direct:cachePut")
    .process(e -> e.getIn().setBody(e.getProperty("cachedPurchase", Purchase.class)))
    .convertBodyTo(Order.class)
    .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#elseif($backendCacheDetails.contains("CAFFEINE"))
from("direct:cachePut").routeId("cachePutRoute")
    .to("caffeine-cache://${serviceName.toLowerCase()}-purchases?createCacheIfNotExist=true&maximumSize={{${serviceName.toLowerCase()}.cache.max-size:10000}}");

// Per-op route sets CaffeineConstants.ACTION = PUT/INVALIDATE, KEY, and body = serialized JSON
#elseif($backendCacheDetails.contains("INFINISPAN"))
from("direct:cachePut").routeId("cachePutRoute")
    .toD("infinispan:${serviceName.toLowerCase()}-purchases?hosts={{${serviceName.toLowerCase()}.cache.hosts}}&username={{${serviceName.toLowerCase()}.cache.username}}&password={{${serviceName.toLowerCase()}.cache.password}}&embeddingStoreEnabled=false&operation=" + InfinispanOperation.PUT);

// Per-op route sets InfinispanConstants.KEY and VALUE headers
#end
```

**Key conventions:**

| Element | Value |
|---|---|
| Cache key format | `${serviceName.toLowerCase()}:purchase:{id}` |
| Value format | JSON-serialized `Purchase` (via Jackson `ObjectMapper`) |
| Response body | Set `ACTUAL_RESPONSE_BODY` to the `Order` after cache write (PUT ops) |
| ID generation | `ensureIds(Purchase)` assigns a UUID if `id`/item `id` is missing |
| Batch (CRB) | `.split(body())` per-item, call `direct:cachePut` per item, aggregate at end |

**Vendor-specific headers / constants:**

| Vendor | Component | PUT | DELETE |
|---|---|---|---|
| Redis / Valkey | `spring-redis` | `RedisConstants.COMMAND=SET`, `KEY`, `VALUE` | `COMMAND=DEL`, `KEY` |
| Caffeine | `caffeine-cache` | `CaffeineConstants.ACTION=PUT`, `KEY`, body=value | `ACTION=INVALIDATE`, `KEY` |
| Infinispan | `infinispan` | `InfinispanConstants.KEY`, `VALUE`, `operation=PUT` | `KEY`, `operation=REMOVE` |

**Anti-patterns:**
- Adding LSO or GEO to the cache producer — cache reads need conditional routing (check cache, fall back on miss), which does not fit the central-route fan-out model
- Storing formats other than JSON — the CACHE backend implicitly uses JSON; `backendsDetails` selects the vendor, not the value format
- Calling the vendor endpoint inline per operation — use the shared `direct:cachePut` / `direct:cacheDelete` dispatch routes to keep vendor details in one place
#end

#if($backends.contains("LANGCHAIN4JAGENT"))
${symbol_pound}${symbol_pound}${symbol_pound} LangChain4j Agent Backend (LLM)

Provider is fixed at generation time via `backendsDetails`: #if($backendLangChain4jAgentDetails.contains("OPENAI"))**OPENAI** (`langchain4j-open-ai`)#elseif($backendLangChain4jAgentDetails.contains("ANTHROPIC"))**ANTHROPIC** (`langchain4j-anthropic`)#elseif($backendLangChain4jAgentDetails.contains("MISTRALAI"))**MISTRALAI** (`langchain4j-mistral-ai`)#elseif($backendLangChain4jAgentDetails.contains("OLLAMA"))**OLLAMA** (`langchain4j-ollama`)#end#if($backendLangChain4jAgentDetails.contains("MCP")), with the additive **MCP** tool-calling flag#end. Operations: **CRO only** — an agent invocation is a stateless request→response, so the single CRO path is the scaffold to repurpose for real chat/enrichment flows.

The `ChatModel` and `Agent` beans come from `config/LangChain4jAgentConfig.java`#if($backends.contains("LANGCHAIN4JEMBEDDING")), which also auto-wires a RAG `RetrievalAugmentor` from the LANGCHAIN4JEMBEDDING backend's beans (the archetype's one deliberate cross-backend wiring)#end.

```java
from("direct:createOrderLangchain4jagent").routeId("createOrderLangchain4jagentRoute")
    .process(e -> {
        // the component wants an AiAgentBody; a String body converts to one (user message)
        Order order = e.getProperty(Constants.ORIGINAL_BODY, Order.class);
        e.getIn().setBody("A new order was created: " + order + ". Briefly acknowledge it in one sentence.");
    })
    .to("langchain4j-agent:camelbeeAgent?agent=${symbol_pound}langchain4jAgent"
#if($backendLangChain4jAgentDetails.contains("MCP"))
        + "&mcpServer.camelbee.transportType=streamableHttp&mcpServer.camelbee.url={{${serviceName.toLowerCase()}.langchain4jagent.mcp.url}}"
#end
        )
    .process(e -> {
        // demo shape: keep the Order contract, carry the agent's text reply as a header
        Order order = e.getProperty(Constants.ORIGINAL_BODY, Order.class);
        e.getIn().setHeader("agentReply", e.getIn().getBody(String.class));
        e.getIn().setBody(order);
    })
    .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
```

| Element | Value |
|---|---|
| User message | the `String` exchange body (converted to `AiAgentBody`); `CamelLangChain4jAgentSystemMessage` header for a system prompt |
| Session/memory id | `CamelLangChain4jAgentMemoryId` header (not used by the scaffold — add for multi-turn chat) |
#if($backendLangChain4jAgentDetails.contains("OPENAI"))
| Base URL | `${serviceName.toLowerCase()}.langchain4jagent.openai.base-url` — defaults to the WireMock stub (`localhost:8091/openai/v1`); set `LANGCHAIN4JAGENT_OPENAI_BASE_URL` + `_API_KEY` for the real API |
#elseif($backendLangChain4jAgentDetails.contains("ANTHROPIC"))
| Base URL | `${serviceName.toLowerCase()}.langchain4jagent.anthropic.base-url` — defaults to the WireMock stub (`localhost:8091/anthropic/v1`); set `LANGCHAIN4JAGENT_ANTHROPIC_BASE_URL` + `_API_KEY` for the real API |
#elseif($backendLangChain4jAgentDetails.contains("MISTRALAI"))
| Base URL | `${serviceName.toLowerCase()}.langchain4jagent.mistralai.base-url` — defaults to the WireMock stub (`localhost:8091/mistralai/v1`); set `LANGCHAIN4JAGENT_MISTRALAI_BASE_URL` + `_API_KEY` for the real API |
#end
#if($backendLangChain4jAgentDetails.contains("MCP"))
| MCP tools | Inline endpoint-URI config (`mcpServer.{name}.transportType/url`) — no manual `McpClient` bean needed |
#end

**Anti-patterns:**
- Adding LSO/GEO/REO/UPO/DEO to the agent producer — a reasoning call has no CRUD semantics; extend the CRO path instead
- Hand-rolling chat memory with processors — `AgentConfiguration.withChatMemoryProvider(...)` is the native mechanism
#end

#if($backends.contains("LANGCHAIN4JEMBEDDING"))
${symbol_pound}${symbol_pound}${symbol_pound} LangChain4j Embedding Backend (Vector Store)

Vendor is fixed at generation time via `backendsDetails`: #if($backendLangChain4jEmbeddingDetails.contains("QDRANT"))**QDRANT**#elseif($backendLangChain4jEmbeddingDetails.contains("WEAVIATE"))**WEAVIATE**#elseif($backendLangChain4jEmbeddingDetails.contains("PGVECTOR"))**PGVECTOR**#elseif($backendLangChain4jEmbeddingDetails.contains("INMEMORY"))**INMEMORY** (in-JVM, dev/demo/test only — no persistence across restarts)#end. The `EmbeddingModel` bean is always the bundled `AllMiniLmL6V2` ONNX model (384 dims, no API key); only the `EmbeddingStore` bean varies (`config/LangChain4jEmbeddingConfig.java`).

**Cloud-only vector stores (Pinecone, etc.) are deliberately not generation-time vendors** — their clients have no local endpoint to point at, so the generated integration/black-box tests could never verify them and would ship silently degraded. To use one: generate with **INMEMORY**, then swap the store bean — add the vendor's LangChain4j artifact (e.g. `dev.langchain4j:langchain4j-pinecone`) to the pom, replace the `InMemoryEmbeddingStore` branch in `config/LangChain4jEmbeddingConfig.java` with the vendor's builder (`PineconeEmbeddingStore.builder().apiKey(...).index(...).nameSpace(...)`), and add an `api-key` config block + `LANGCHAIN4JEMBEDDING_*` env vars following the existing vendor pattern. All `EmbeddingStore` implementations share the same interface, so the producer route needs no changes. Then decide test strategy consciously: keep the itest/bbtest profile on a locally verifiable store, or accept tests calling the real cloud service with a real API key — never leave the no-op `DataVerifier` stubs in place thinking they verify anything.

The component exposes exactly three actions — `ADD`, `SEARCH`, `REMOVE` — so the full 7-op set is built from three shared `direct:` building blocks. **Domain identity lives in an `orderId` metadata field** on each segment: the store's own generated ids are not caller-controlled, so every lookup/update/delete first SEARCHes by that metadata (exact filter, not similarity).

```java
// shared building block: embed + ADD, tagged with the domain orderId
from("direct:langchain4jEmbeddingUpsert").routeId("langchain4jEmbeddingUpsertRoute")
    .process(e -> {
        String orderId = e.getProperty("langchain4jEmbeddingOrderId", String.class);
        String text = e.getProperty("langchain4jEmbeddingText", String.class);
        e.getIn().setBody(TextSegment.from(text, Metadata.from("orderId", orderId)));
    })
    .to("langchain4j-embeddings:embed?embeddingModel=${symbol_pound}embeddingModel")
    .to("langchain4j-embeddingstore:store?embeddingStore=${symbol_pound}embeddingStore&action=ADD");
```

| Op | Implementation |
|---|---|
| CRO | `ADD` one segment (orderId as metadata) |
| CRB | no route — `CentralCreateOrdersBatchRoute` loops each item through the CRO path |
| LSO | `SEARCH` top-k (`maxResults=10`) |
| GEO | `SEARCH` filtered by orderId metadata, `maxResults=1`; throws `DataNotFoundException` when absent |
| REO / UPO | find store-id by metadata → `REMOVE` → re-embed + `ADD` (store-internal id changes; the metadata orderId is what stays stable) |
| DEO | find store-id by metadata → `REMOVE` |

**Anti-patterns:**
- Using the store's returned embedding id as domain identity — it changes on every update; filter on the `orderId` metadata instead
- Expecting full entities from GEO/LSO — the store only holds text + metadata, so these return **id-only `Order` projections**; if this backend is the last one in the central fan-out, interface responses will be those minimal projections (`ACTUAL_RESPONSE_BODY` is last-wins)
- Building a custom bean around the vendor's native Java API for upsert-by-id — the three-primitive composition is the deliberate design
#end

---

${symbol_pound}${symbol_pound} Bean Validation

```java
// Standard validation on JSON body (after unmarshal, before mapping)
.to("bean-validator://camelbee")
```

Validation annotations on API model classes (JSR-303):
```java
public class Order {
    @NotNull private String salesChannel;
    @NotEmpty private List<OrderItem> items;
    @Size(max = 100) private String description;
}
```

**Where to validate**:
- Consumer route: after unmarshal, before API->Domain mapping
- Central route: business rules (e.g., items not empty) via process()
- Bean validator is NOT used on central/producer routes

---

${symbol_pound}${symbol_pound} OAuth/JWT Security Pattern

```java
// 1. Validate JWT token
.to("direct:validateJWT")

// 2. Check roles
.process(exchange -> {
    if (!JwtAuthorizationUtils.hasAllRoles(exchange, "app-service", "{operation}")) {
        throw new InsufficientPrivilegesException("ERROR-AUTH010", "Insufficient privileges");
    }
})

// 3. Check scopes
.process(exchange -> {
    if (!JwtAuthorizationUtils.hasScope(exchange, "camelbee-scope")) {
        throw new InsufficientPrivilegesException("ERROR-AUTH011", "Insufficient privileges");
    }
})
```

Applied to: REST, GraphQL, MCP, WebSocket consumers (when OAuth is enabled).

---

${symbol_pound}${symbol_pound} HTTP Backend Call Patterns

${symbol_pound}${symbol_pound}${symbol_pound} Header Cleanup (Required)

```java
// MUST remove before every HTTP backend call
.removeHeader(Exchange.HTTP_PATH)
.removeHeader(Exchange.HTTP_URL)
```

Without cleanup, inherited headers from the consumer override the backend URL.

${symbol_pound}${symbol_pound}${symbol_pound} HTTP Method Setting

| Operation | HTTP Method |
|-----------|-------------|
| CRO (Create) | `constant("POST")` |
| LSO (List) | `constant("GET")` |
| GEO (Get) | `constant("GET")` |
| REO (Replace) | `constant("PUT")` |
| UPO (Update) | `constant("PATCH")` |
| DEO (Delete) | `constant("DELETE")` |

${symbol_pound}${symbol_pound}${symbol_pound} Dynamic URL with Path Parameters

```java
.setHeader(Exchange.HTTP_METHOD, constant("GET"))
.removeHeader(Exchange.HTTP_URL)
.setHeader(Exchange.HTTP_PATH, simple("${symbol_dollar}{header.id}"))
.setHeader("CamelHttpQuery", simple("salesChannel=${symbol_dollar}{header.salesChannel}"))
.to("http:{{backend-purchase-rest-api.url}}?bridgeEndpoint=true")
```

| Parameter | Purpose |
|-----------|---------|
| `http:` (no `://`) | Camel HTTP component syntax |
| `{{property}}` | Camel property placeholder (from application.yml) |
| `${symbol_dollar}{header.id}` | Simple expression for path parameter |
| `bridgeEndpoint=true` | Prevent URL override from Exchange headers |

---

${symbol_pound}${symbol_pound} doTry/doCatch Pattern

Used when the dead-letter channel cannot send protocol-appropriate error responses.

#if($interfaces.contains("GRPC") || $backends.contains("GRPC"))
${symbol_pound}${symbol_pound}${symbol_pound} gRPC (required — gRPC needs StatusRuntimeException)

```java
from("grpc://...")
    .doTry()
        .to("direct:centralCreateOrder")
        .process(e -> {
            // Build proto response
        })
    .doCatch(Exception.class)
        .process(e -> {
            // Build gRPC error status
            Exception cause = e.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
            Status status = Status.INTERNAL.withDescription(cause.getMessage());
            throw status.asRuntimeException();
        })
    .end();
```
#end

#if($interfaces.contains("WEBSOCKET"))
${symbol_pound}${symbol_pound}${symbol_pound} WebSocket (required — WebSocket needs text/binary frame response)

```java
from("vertx-websocket://...")
    .doTry()
        .unmarshal()
        .to("direct:centralCreateOrder")
        .process(e -> { /* marshal response */ })
    .doCatch(Exception.class)
        .process(e -> {
            // Build error response as OrderEventResponse
            Exception cause = e.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
            // Marshal and send back over WebSocket
        })
    .end();
```
#end

${symbol_pound}${symbol_pound}${symbol_pound} Error Handling by Protocol

| Protocol | Error Mechanism |
|----------|----------------|
#if($interfaces.contains("REST"))
| REST | Dead-letter channel + ResponseFormatter (auto) |
#end
#if($interfaces.contains("SOAP"))
| SOAP | Dead-letter channel + SoapFault (auto) |
#end
#if($interfaces.contains("KAFKA") || $interfaces.contains("AMQP") || $interfaces.contains("JMS"))
| Kafka/AMQP/JMS | Dead-letter channel + transaction rollback (auto) |
#end
#if($interfaces.contains("GRAPHQL"))
| GraphQL | Dead-letter channel + GraphQL error format (auto) |
#end
#if($interfaces.contains("GRPC"))
| gRPC | **doTry/doCatch** (manual) |
#end
#if($interfaces.contains("WEBSOCKET"))
| WebSocket | **doTry/doCatch** (manual) |
#end

---

${symbol_pound}${symbol_pound} CamelBee-Specific Features

${symbol_pound}${symbol_pound}${symbol_pound} CamelBeeRouteConfigurer

Called first in every route's `configure()` method. Enables:
- **Stream caching** — allows body to be read multiple times
- **MDC logging** — correlation IDs in log output
- **CamelBeeUnitOfWork** — request/response tracing for CamelBee topology visualization

${symbol_pound}${symbol_pound}${symbol_pound} CamelBee Tracer

Configuration in `application.yml`:
```yaml
camelbee:
  tracer-enabled: true
  tracer-max-idle-time: 60000
  tracer-max-messages-count: 10000
  tracer-max-body-length: 100000
```

Intercepts messages at every route step for the CamelBee UI topology view.

${symbol_pound}${symbol_pound}${symbol_pound} UuidResolver

Static utility for transaction ID management:
```java
String transactionId = UuidResolver.resolveUuid(exchange);
// Returns existing transactionId from header or generates new UUID
```

---

${symbol_pound}${symbol_pound} Configuration Patterns

${symbol_pound}${symbol_pound}${symbol_pound} Property Placeholders

```java
// In routes: double curly braces
.to("http:{{backend-purchase-rest-api.url}}?bridgeEndpoint=true")

// In application.yml
rest:
  backend:
    url: ${symbol_dollar}{REST_BACKEND_URL:localhost:8081}
```

Environment variable override pattern: `${symbol_dollar}{ENV_VAR:default_value}`

${symbol_pound}${symbol_pound}${symbol_pound} Conditional Backend Wiring

Central routes wire backends conditionally based on project generation configuration:
```java
// Only generated if REST backend with CRO operation was selected
.to("direct:createOrderRest").id("createOrderRestEndpoint")
```

This is resolved at project generation time, not at runtime.

${symbol_pound}${symbol_pound}${symbol_pound} application.yml Configuration Blocks by Technology

When adding or modifying a technology, update `application.yml` with the appropriate configuration block.

#if($backends.contains("REST"))
**REST backend:**
```yaml
backend-purchase-rest-api:
  url: ${symbol_dollar}{BACKEND_REST_URL:localhost:8091}
```
#end

#if($interfaces.contains("KAFKA") || $backends.contains("KAFKA"))
**Kafka (component + topics):**
```yaml
camel:
  component:
    kafka:
      brokers: ${symbol_dollar}{KAFKA_URL:localhost:9092}
      groupId: "${serviceName.toLowerCase()}"
      autoOffsetReset: "earliest"

${serviceName.toLowerCase()}:
  northbound-createorder-topic: ${serviceName.toLowerCase()}-northbound-createorder-topic
  southbound-createorder-topic: ${serviceName.toLowerCase()}-southbound-createorder-topic
  # ... one per operation
```
#end

#if($interfaces.contains("AMQP") || $backends.contains("AMQP"))
**AMQP (connection + queues):**
```yaml
${serviceName.toLowerCase()}:
  amqp:
    url: ${symbol_dollar}{AMQP_URL:amqp://localhost:5672?amqp.saslMechanisms=PLAIN}
    username: ${symbol_dollar}{AMQP_USERNAME:camelbee}
    password: ${symbol_dollar}{AMQP_PASSWORD:password}
  northbound-createorder-queue: ${serviceName.toLowerCase()}-northbound-createorder-queue
  southbound-createorder-queue: ${serviceName.toLowerCase()}-southbound-createorder-queue
```
#end

#if($interfaces.contains("JMS") || $backends.contains("JMS"))
#if($framework.equals("SPRINGBOOT"))
**JMS (spring.artemis):**
```yaml
spring:
  artemis:
    mode: native
    broker-url: ${symbol_dollar}{JMS_URL:tcp://localhost:61616}
    user: ${symbol_dollar}{JMS_USERNAME:artemis}
    password: ${symbol_dollar}{JMS_PASSWORD:artemis}
```
#elseif($framework.equals("QUARKUS"))
**JMS (quarkus.artemis):**
```yaml
quarkus:
  artemis:
    url: ${symbol_dollar}{JMS_URL:tcp://localhost:61616}
    username: ${symbol_dollar}{JMS_USERNAME:artemis}
    password: ${symbol_dollar}{JMS_PASSWORD:artemis}
```
#end
#end

#if($interfaces.contains("RABBITMQ") || $backends.contains("RABBITMQ"))
**RabbitMQ:**
```yaml
#if($framework.equals("SPRINGBOOT"))
spring:
  rabbitmq:
    host: ${symbol_dollar}{RABBITMQ_HOST:localhost}
    port: ${symbol_dollar}{RABBITMQ_PORT:5674}
    username: ${symbol_dollar}{RABBITMQ_USERNAME:guest}
    password: ${symbol_dollar}{RABBITMQ_PASSWORD:guest}
#elseif($framework.equals("QUARKUS"))
rabbitmq:
  hostname: ${symbol_dollar}{RABBITMQ_HOST:localhost}
  port: ${symbol_dollar}{RABBITMQ_PORT:5674}
  username: ${symbol_dollar}{RABBITMQ_USERNAME:guest}
  password: ${symbol_dollar}{RABBITMQ_PASSWORD:guest}
#end
camel:
  component:
    spring-rabbitmq:
      auto-declare: true
```
#end

#if($interfaces.contains("MQTT") || $backends.contains("MQTT"))
**MQTT:**
```yaml
camel:
  component:
    paho-mqtt5:
      client-id: ${serviceName.toLowerCase()}-camel-client
${serviceName.toLowerCase()}:
  mqtt:
    broker-url: ${symbol_dollar}{MQTT_URL:tcp://localhost:1883}
```
#end

#if($interfaces.contains("AWSSQS") || $backends.contains("AWSSQS") || $backends.contains("AWSSNS") || $interfaces.contains("AWSS3") || $backends.contains("AWSS3") || $interfaces.contains("AWSDYNAMODB") || $backends.contains("AWSDYNAMODB"))
**AWS services (SQS, SNS, S3, DynamoDB — all use LocalStack locally):**
```yaml
camel:
  component:
    aws2-sqs:  # or aws2-sns, aws2-s3, aws2-ddb
      access-key: ${symbol_dollar}{AWS_ACCESS_KEY:test}
      secret-key: ${symbol_dollar}{AWS_SECRET_KEY:test}
      region: ${symbol_dollar}{AWS_REGION:us-east-1}
      override-endpoint: true
      uri-endpoint-override: ${symbol_dollar}{AWS_SQS_ENDPOINT_URL:http://localhost:4566}
      trust-all-certificates: true
```
#end

#if($interfaces.contains("MONGODB") || $backends.contains("MONGODB"))
**MongoDB:**
```yaml
spring:
  data:
    mongodb:
      uri: ${symbol_dollar}{MONGODB_URI:mongodb://root:example@localhost:27017/camelbee?authSource=admin}
${serviceName.toLowerCase()}:
  mongodb:
    database: ${symbol_dollar}{MONGODB_DATABASE:camelbee}
    events-collection: order_events
    purchases-collection: camelbee_purchases
```
#end

#if($interfaces.contains("CASSANDRA") || $backends.contains("CASSANDRA"))
**Cassandra:**
```yaml
spring:
  cassandra:
    contact-points: ${symbol_dollar}{CASSANDRA_CONTACT_POINTS:localhost}
    port: ${symbol_dollar}{CASSANDRA_PORT:9042}
    keyspace-name: ${symbol_dollar}{CASSANDRA_KEYSPACE:camelbee_database}
    local-datacenter: ${symbol_dollar}{CASSANDRA_LOCAL_DATACENTER:datacenter1}
    username: ${symbol_dollar}{CASSANDRA_USERNAME:cassandra}
    password: ${symbol_dollar}{CASSANDRA_PASSWORD:cassandra}
```
#end

#if($interfaces.contains("GRPC") || $backends.contains("GRPC"))
**gRPC backend:**
```yaml
backend-purchase-grpc-api:
  url: ${symbol_dollar}{BACKEND_GRPC_URL:localhost:8091}
camelbee:
  grpc-server:
    port: 8199
```
#end

#if($backends.contains("CACHE"))
**Cache backend:**
```yaml
${serviceName.toLowerCase()}:
  cache:
#if($backendCacheDetails.contains("REDIS") || $backendCacheDetails.contains("VALKEY"))
    host: ${symbol_dollar}{CACHE_HOST:localhost}
    port: ${symbol_dollar}{CACHE_PORT:6379}
#elseif($backendCacheDetails.contains("CAFFEINE"))
    max-size: ${symbol_dollar}{CACHE_MAX_SIZE:10000}
#elseif($backendCacheDetails.contains("INFINISPAN"))
    hosts: ${symbol_dollar}{CACHE_HOSTS:localhost:11222}
    username: ${symbol_dollar}{CACHE_USERNAME:admin}
    password: ${symbol_dollar}{CACHE_PASSWORD:password}
#end
```
Vendor is fixed at generation time via `backendsDetails` (REDIS / VALKEY / CAFFEINE / INFINISPAN) — not a runtime switch.
#end

#if($backends.contains("LANGCHAIN4JAGENT"))
**LLM Agent backend:**
```yaml
${serviceName.toLowerCase()}:
  langchain4jagent:
#if($backendLangChain4jAgentDetails.contains("OPENAI"))
    openai:
      api-key: ${symbol_dollar}{LANGCHAIN4JAGENT_OPENAI_API_KEY:demo}
      model-name: ${symbol_dollar}{LANGCHAIN4JAGENT_OPENAI_MODEL_NAME:gpt-4o-mini}
      base-url: ${symbol_dollar}{LANGCHAIN4JAGENT_OPENAI_BASE_URL:http://localhost:8091/openai/v1}  # WireMock stub by default
#elseif($backendLangChain4jAgentDetails.contains("ANTHROPIC"))
    anthropic:
      api-key: ${symbol_dollar}{LANGCHAIN4JAGENT_ANTHROPIC_API_KEY:demo}
      model-name: ${symbol_dollar}{LANGCHAIN4JAGENT_ANTHROPIC_MODEL_NAME:claude-haiku-4-5-20251001}
      base-url: ${symbol_dollar}{LANGCHAIN4JAGENT_ANTHROPIC_BASE_URL:http://localhost:8091/anthropic/v1}  # WireMock stub by default
#elseif($backendLangChain4jAgentDetails.contains("MISTRALAI"))
    mistralai:
      api-key: ${symbol_dollar}{LANGCHAIN4JAGENT_MISTRALAI_API_KEY:demo}
      model-name: ${symbol_dollar}{LANGCHAIN4JAGENT_MISTRALAI_MODEL_NAME:mistral-small-latest}
      base-url: ${symbol_dollar}{LANGCHAIN4JAGENT_MISTRALAI_BASE_URL:http://localhost:8091/mistralai/v1}  # WireMock stub by default
#elseif($backendLangChain4jAgentDetails.contains("OLLAMA"))
    ollama:
      base-url: ${symbol_dollar}{LANGCHAIN4JAGENT_OLLAMA_BASE_URL:http://localhost:11434}
      model-name: ${symbol_dollar}{LANGCHAIN4JAGENT_OLLAMA_MODEL_NAME:llama3.2:1b}
#end
#if($backendLangChain4jAgentDetails.contains("MCP"))
    mcp:
      url: ${symbol_dollar}{LANGCHAIN4JAGENT_MCP_URL:http://localhost:3001/mcp}
#end
```
#end

#if($backends.contains("LANGCHAIN4JEMBEDDING"))
**Vector store backend:**
```yaml
${serviceName.toLowerCase()}:
  langchain4jembedding:
#if($backendLangChain4jEmbeddingDetails.contains("QDRANT"))
    qdrant:
      host: ${symbol_dollar}{LANGCHAIN4JEMBEDDING_QDRANT_HOST:localhost}
      port: ${symbol_dollar}{LANGCHAIN4JEMBEDDING_QDRANT_PORT:6334}   # gRPC port; REST is 6333
      collection-name: ${symbol_dollar}{LANGCHAIN4JEMBEDDING_QDRANT_COLLECTION:${serviceName.toLowerCase()}-purchases}
#elseif($backendLangChain4jEmbeddingDetails.contains("WEAVIATE"))
    weaviate:
      host: ${symbol_dollar}{LANGCHAIN4JEMBEDDING_WEAVIATE_HOST:localhost:8087}
      object-class: ${symbol_dollar}{LANGCHAIN4JEMBEDDING_WEAVIATE_OBJECT_CLASS:Purchase}
#elseif($backendLangChain4jEmbeddingDetails.contains("PGVECTOR"))
    pgvector:
      host: ${symbol_dollar}{LANGCHAIN4JEMBEDDING_PGVECTOR_HOST:localhost}
      port: ${symbol_dollar}{LANGCHAIN4JEMBEDDING_PGVECTOR_PORT:5433}   # 5432 is the main PostgreSQL service
      database: ${symbol_dollar}{LANGCHAIN4JEMBEDDING_PGVECTOR_DATABASE:vectordb}
      user: ${symbol_dollar}{LANGCHAIN4JEMBEDDING_PGVECTOR_USER:postgres}
      password: ${symbol_dollar}{LANGCHAIN4JEMBEDDING_PGVECTOR_PASSWORD:postgres}
      table: ${symbol_dollar}{LANGCHAIN4JEMBEDDING_PGVECTOR_TABLE:embeddings}
#elseif($backendLangChain4jEmbeddingDetails.contains("INMEMORY"))
    inmemory: {}   # in-JVM InMemoryEmbeddingStore — no connection settings
#end
```
#end

**Naming convention for topics/queues**: `${serviceName.toLowerCase()}-{direction}-{operation}-{type}`
- Direction: `northbound` (consumer) or `southbound` (producer)
- Type: `topic` (Kafka, MQTT), `queue` (AMQP, JMS, RabbitMQ, SQS), `topic-sns` (SNS)

---

${symbol_pound}${symbol_pound} Content Type Constants

```java
public static final String APPLICATION_JSON = "application/json";
public static final String APPLICATION_XML = "application/xml";
public static final String APPLICATION_PROTOBUF = "application/protobuf";
public static final String APPLICATION_AVRO = "application/avro";
```

---

${symbol_pound}${symbol_pound} Split Pattern (Batch Operations)

```java
// Split items from a domain object for per-item processing
.split(method(this, "extractItems"))
    .to("sql:{{sql.insert.item}}?dataSource=#{{vendorDataSource}}")
.end()

// Helper method (in route class)
public List<PurchaseItem> extractItems(Exchange exchange) {
    Purchase purchase = exchange.getMessage().getBody(Purchase.class);
    return purchase.getItems();
}
```

#if($framework.equals("QUARKUS"))
**Quarkus note**: Use `method(this, "extractItems")` instead of lambda — required for native compilation (avoids reflection).
#end

---

${symbol_pound}${symbol_pound} Aggregation Pattern (Batch Collection)

```java
// Aggregate individual results into a list
.aggregate(constant(true), new ArrayListAggregationStrategy())
    .completionSize(batchSize)
    .completionTimeout(5000)
    .to("direct:processBatch");
```

---

${symbol_pound}${symbol_pound} Anti-Patterns

| Wrong | Right |
|-------|-------|
| `.marshal().json()` in Quarkus | `.marshal(jacksonDataFormat)` with injected ObjectMapper |
| `errorHandler(appErrorHandler())` in central/producer | `errorHandler(noErrorHandler())` — propagate to consumer |
| Missing `camelBeeRouteConfigurer.configureRoute(this)` | Always call first in `configure()` |
| Dead-letter for gRPC/WebSocket errors | Use `doTry/doCatch` for these protocols |
| `http://` in Camel endpoint URI | `http:` (no `://`) — Camel component syntax |
| Missing `bridgeEndpoint=true` | Required for all HTTP backend calls |
| Missing header cleanup before HTTP backend calls | Remove `HTTP_PATH`, `HTTP_URL` |
| Bean validation on central route | Validate on consumer (after unmarshal) only |
#if($framework.equals("QUARKUS"))
| Lambda in `.split()` for Quarkus native | Use `method(this, "methodName")` |
#end
| Hard-coded URLs | Use `{{config.property}}` with env var fallback |
| `try/catch` in route code | Use `doTry/doCatch` (Camel DSL) or let dead-letter handle |
| Setting body directly for backend response | Use `Constants.ACTUAL_RESPONSE_BODY` property |
| Mixing format marshalers (JSON marshal for XML body) | Check `ORIGINAL_CONTENT_TYPE` / `ORIGINAL_ACCEPT_CONTENT_TYPE` |
| Binary format without `convertBodyTo(byte[].class)` | Proto and Avro unmarshal requires byte[] input |
#if($framework.equals("SPRINGBOOT"))
| SOAP producer with `.to()` in SpringBoot tests | Use `.toD()` for registry bean reset in integration tests |
#end