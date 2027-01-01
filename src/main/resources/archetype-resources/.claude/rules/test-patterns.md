#parse("/__ftp_flags_helper.vm")
#parse("/__deployment_flags.vm")
---
paths:
  - "src/test/**"
  - "src/integration-test/**"
  - "src/black-box-test/**"
---
#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
${symbol_pound} Testing Standards

CamelBee testing conventions for **${framework}** microservices. Three test levels: Unit, Integration, Black-box.

---

${symbol_pound}${symbol_pound} Quick Reference

| Level | Location | Framework | Runs With | Tests What |
|-------|----------|-----------|-----------|------------|
| **Unit** | `src/test/` | JUnit 5 + Camel Test | `./mvnw test` | Mappers + route logic (mocked backends) |
| **Integration** | `src/integration-test/` | JUnit 5 + TestContainers | `./mvnw jacoco:prepare-agent failsafe:integration-test failsafe:verify` | Full routes with real backends |
| **Black-box** | `src/black-box-test/` | JUnit 5 + Docker Compose | `./mvnw verify -Pblack-box-test` | Fully dockerized end-to-end |

---

${symbol_pound}${symbol_pound} Mocking strategy per level — what you may modify, and why

The three levels differ in **where the Camel routes are running**, and that alone decides what
kind of mocking is available. Get this wrong and a test still passes while verifying nothing.

| | Unit | Integration | Black-box |
|---|---|---|---|
| Routes run in | the test JVM (`@UseAdviceWith`, context started manually) | the test JVM, sharing one `CamelContext` with the test | **a separate process, inside a Docker container** |
| Route modification | `weaveById(id).replace()` — **substitutes** the endpoint | `weaveAddLast()` — **appends** an observer; `weaveAddFirst()` on `errorHandlerRoute` | **impossible — none** |
| Backends | never contacted; no Docker needed | **real**, running as compose containers | **real**, running as compose containers |
| You assert on | what the route handed to each mocked endpoint | the capture mocks **and** the real backend state | the protocol response **and** the real backend state |

${symbol_pound}${symbol_pound}${symbol_pound} `replace()` vs `weaveAddLast()` — the distinction that matters

```java
// UNIT: substitute. The producer route never runs, the backend is never called.
a.weaveById("createOrderRestEndpoint").replace().to("mock:createOrderRestEndpoint");

// INTEGRATION: append. The producer route runs for real against the container,
// and the mock observes what came back out of it.
AdviceWith.adviceWith(camelContext, "createOrderRestRoute",
    a -> a.weaveAddLast().to("mock:captureCreateOrderRest"));
```

Swapping these is a silent failure in both directions: `replace()` in an integration test stops
exercising the real backend while the assertions still pass, and `weaveAddLast()` in a unit test
sends the route at a backend that isn't running.

${symbol_pound}${symbol_pound}${symbol_pound} The error route is mocked too (integration only)

`IntegrationTest` weaves a mock onto the **front** of `errorHandlerRoute`, so tests can prove an
exchange actually reached the global error handler:

```java
@EndpointInject("mock:error")
protected MockEndpoint captureError;

AdviceWith.adviceWith(camelContext, "errorHandlerRoute",
    a -> a.weaveAddFirst().to("mock:error"));
```

Every error scenario therefore asserts **both halves** — the error path fired, and no backend was
touched:

```java
captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);
captureCreateOrderRest.expectedMessageCount(0);   // ... and one per backend
```

`captureError` is in `captureMockEndpoints`, so it is reset before each test and asserted after.
`captureError.getReceivedExchanges().get(0)` lets you assert the exception type as well, not just
that something failed.

${symbol_pound}${symbol_pound}${symbol_pound} Black-box: no mocking at all, by construction

The application under test is a container built from `Dockerfile.jvm`. There is no
`CamelContext`, no `AdviceWith`, no `MockEndpoint` and no `FluentProducerTemplate` in the test
JVM — you cannot reach inside the running routes, so **black-box tests observe only what is
externally visible**: the protocol response, and the state the real backends ended up in
(via `DataVerifier` / `MessageVerifier`).

The practical consequence: **anything you can only see through a mock must be covered at the
integration level.** "Did the exchange reach the error handler?", "was this backend skipped?",
"what body did the producer emit?" are integration-test questions. Black-box answers "did the
caller get the right response, and does the backend hold the right data?"

---

${symbol_pound}${symbol_pound} Test-side package structure

Three source roots, one per level. Only the files your interface/backend selection needs are
generated — an absent file is usually correct, not missing.

```
src/test/java/.../                        UNIT — no containers, no network, no Docker
+-- routes/
|   +-- UnitTest.java                     root base (abstract): CamelContext + scenario lookup
|   +-- central/Central{Op}RouteUnitTest.java   one per operation
+-- mapper/
|   +-- api/{Format}OrderMapperTest.java  + {Format}ErrorMapperTest.java
|   +-- infra/{Tech}PurchaseMapperTest.java + {Format}InfraErrorMapperTest.java
+-- constants/ConstantsTest.java          pins the no-instantiation guard
+-- utils/
|   +-- ExchangeHelperTest.java           transactionId extraction / header normalisation
|   +-- ValidationUtilsTest.java          header + path-parameter validation
+-- utils/testdata/                       DOMAIN-level fixtures — no format yet
    +-- BaseDomainTestDataProducer.java   shared constants, transaction IDs, scenario names
    +-- {Op}DomainTestDataProducer.java   one per operation
    +-- RequestResponseScenario.java      scenario record (name, order, error, pagination)

src/integration-test/java/.../            INTEGRATION — app in the test JVM, backends in Docker
+-- itest/
|   +-- IntegrationTest.java              root base: CamelContext, containers, reset helpers
|   +-- TestContainerConfiguration.java   compose lifecycle
|   +-- IntegrationTestProfile.java       (Quarkus only)
|   +-- {Op}IntegrationTest.java          PER-OPERATION base (abstract)
|   +-- {iface}/{Iface}Interface{Op}IntegrationTest.java   PER-INTERFACE subclass
+-- utils/
    +-- {Json,Xml,Avro,Protobuf}SerDe.java   one per format actually selected
    +-- testdata/
        +-- MultiFormatTestDataGenerator.java   entry point — runs every enabled producer
        +-- {Format}OrderDataProducerApi.java   domain -> API format
        +-- {Format}PurchaseDataProducerInfra.java  domain -> backend format
        +-- CsvDataProducer.java          CSV fixtures (AWS S3 / FILE with a CSV content type)
        +-- FileUtils.java                copy/move/exists helpers for fixture files

src/black-box-test/java/.../              BLACK-BOX — app AND backends in Docker, no mocking
+-- bbtest/
|   +-- BlackBoxTest.java                 root base
|   +-- TestContainerConfiguration.java   compose lifecycle (app included)
|   +-- {Op}BlackBoxTest.java             PER-OPERATION base (abstract)
|   +-- {iface}/{Iface}Interface{Op}BlackBoxTest.java   PER-INTERFACE subclass
+-- utils/
    +-- DataSeeder.java                   pre-load backend state
    +-- DataVerifier.java                 assert backend state after the call
    +-- MessageVerifier.java              assert messages on topics/queues
    +-- clients/                          one trigger client per interface family (see below)
```

${symbol_pound}${symbol_pound}${symbol_pound} Three things this layout tells you

1. **Unit tests cover central routes only.** `src/test/java/.../routes/` contains `UnitTest.java`
   and `central/` — never `consumer/` or `producer/`. Those layers are exercised at the
   integration level, where a real backend (or WireMock) is on the other end. Do not add
   consumer/producer route unit tests to "improve coverage"; add the integration scenario instead.
2. **The test-data producers mirror the three model tiers.** `src/test/java/utils/testdata/`
   builds **domain** objects; `src/integration-test/java/utils/testdata/` converts those into
   **API** and **infra** formats through the real MapStruct mappers. A domain change therefore
   propagates by re-running `MultiFormatTestDataGenerator`, not by hand-editing fixtures.
3. **`utils/clients/` ships exactly the trigger clients your interfaces need**, and only those:

   | Client | Interfaces it triggers |
   |---|---|
   | `MessageClient` | AMQP, AWS SQS, JMS, Kafka, MQTT, RabbitMQ |
   | `DatabaseClient` | SQL, JPA, Cassandra, MongoDB, DynamoDB |
   | `FileClient` | FILE, FTP, SFTP, AWS S3 |
   | `GrpcClient` | gRPC |
   | `McpTestClient` | MCP |
   | `WebSocketClient` | WebSocket |

   A client whose interfaces you did not select is deleted at generation time, so an absent one
   is correct, not missing. These are also the right helpers for a **manual** trigger against a
   running stack (`/cb-debug`) — they carry the connection settings, the `transactionId`
   correlation header and the binary encoding for Proto/Avro, so never hand-roll a producer or an
   insert snippet alongside them. Note the clients cover **interfaces** (what triggers the
   service); backend state is asserted with `DataVerifier` / `MessageVerifier` instead.

---

${symbol_pound}${symbol_pound} Test File Layout: shared base + per-interface subclass

Integration and black-box tests are BOTH organised in two layers. Getting this wrong is the
single most common way a new backend ends up untested while the suite still passes.

```
src/integration-test/java/.../itest/
+-- IntegrationTest.java              <- root base: CamelContext, TestContainers, reset helpers
+-- CreateOrderIntegrationTest.java   <- PER-OPERATION base (abstract): every scenario's
|                                        setup/validate pair + all mock endpoint wiring
+-- rest/RestInterfaceCreateOrderIntegrationTest.java   <- PER-INTERFACE subclass:
+-- kafka/KafkaInterfaceCreateOrderIntegrationTest.java     only triggers the interface and
+-- ...                                                     asserts the protocol response
```

The black-box tree mirrors it exactly: `CreateOrderBlackBoxTest.java` (per-operation base) plus
`rest/`, `kafka/`, ... subclasses.

${symbol_pound}${symbol_pound}${symbol_pound} Who owns what

| Layer | Owns | You edit it when |
|---|---|---|
| `{Op}IntegrationTest.java` / `{Op}BlackBoxTest.java` | `@EndpointInject` mock declarations, the `captureMockEndpoints` / `verifyMockEndpoints` lists, the AdviceWith `weaveAddLast` hooks, and **every** `setup*Scenario()` / `validate*Scenario()` pair | you add or change a **backend** |
| `{tech}/{Tech}Interface{Op}IntegrationTest.java` | `@ParameterizedTest` methods that call `setup…`, trigger the interface, assert the protocol response, then call `validate…` | you add or change an **interface** |

**A new backend is wired in the per-operation base, never in the per-interface subclasses.**
Every interface subclass then verifies it for free, because they all call the same
`setup…`/`validate…` pair.

${symbol_pound}${symbol_pound}${symbol_pound} The scenario pairs a backend must satisfy

The per-operation base defines one pair per scenario. For `CreateOrderIntegrationTest` these are:

| Scenario | Backend expectation |
|---|---|
| `setup/validateCreateOrderSuccessScenario` | `expectedMessageCount(1)` + assert the data actually landed |
| `setup/validateBadRequestFromTheInterfaceScenario` | `expectedMessageCount(0)` |
| `setup/validateBadRequestFromTheCxfInterfaceScenario` | `expectedMessageCount(0)` |
| `setup/validateErrorFromTheRestBackendScenario` | `expectedMessageCount(0)` |
| `setup/validateSoapFaultFromTheSoapBackendScenario` | `expectedMessageCount(0)` |
| `setup/validateErrorFromTheGrpcBackendScenario` | `expectedMessageCount(0)` |

(The exact set varies per operation — read the base class you are editing.) A new backend
needs a line in **all** of them, not just the success one.

> **`expectedMessageCount(0)` on its own asserts NOTHING.** It only becomes an assertion when
> something calls `assertIsSatisfied()` on that endpoint. If you set the expectation in a
> `setup…` method but never add the endpoint to `verifyMockEndpoints` (or call
> `assertIsSatisfied()` in the matching `validate…`), the error scenarios pass whatever the
> backend does. This is not hypothetical — a backend shipped exactly this way once: the
> templates compiled, the tests were green, and the backend was completely unverified.

---

${symbol_pound}${symbol_pound} Test Naming Conventions

${symbol_pound}${symbol_pound}${symbol_pound} Method Names

Pattern: `test_{Operation}_{Scenario}`

| Example | Description |
|---------|-------------|
| `test_CreateOrder_With_JsonFormat` | Happy path with JSON format |
| `test_CreateOrder_With_XmlFormat` | Happy path with XML format |
| `test_CreateOrder_ValidationError_NoItems` | Validation failure scenario |
| `test_CreateOrder_BackendError_Rest400` | Backend returns 400 |

For parameterized tests, the format parameter is passed via `@MethodSource`:
```java
@ParameterizedTest
@MethodSource("provideFormats")
void test_CreateOrder_With_Format(String format) { ... }
```

${symbol_pound}${symbol_pound}${symbol_pound} Class Names

| Level | Pattern | Example |
|-------|---------|---------|
| Mapper unit test | `{Format}{Model}MapperTest` | `JsonOrderMapperTest`, `JsonPurchaseMapperTest` |
| Route unit test | `Central{Operation}RouteUnitTest` | `CentralCreateOrderRouteUnitTest` |
| Integration test | `{Operation}IntegrationTest` | `CreateOrderIntegrationTest` |
| Black-box test | `{Protocol}{Operation}BlackBoxTest` | `RestCreateOrderBlackBoxTest` |

${symbol_pound}${symbol_pound}${symbol_pound} Annotations (Required)

| Annotation | When |
|------------|------|
| `@DisplayName` | Always on class and test methods |
| `@Test` | Single-scenario tests |
| `@ParameterizedTest` + `@MethodSource` | Multi-format / multi-backend tests |
| `@org.junit.jupiter.api.Order(N)` | When test execution order matters |

---

${symbol_pound}${symbol_pound} Unit Tests

${symbol_pound}${symbol_pound}${symbol_pound} Mapper Tests (`src/test/java/mapper/`)

Test bidirectional MapStruct mappings between model layers.

```java
class JsonOrderMapperTest {

    private JsonOrderMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(JsonOrderMapper.class);
    }

    @Test
    @DisplayName("Should map JSON Order to Domain Order")
    void test_JsonToDomain_Order() {
        // Given
        JsonOrder jsonOrder = new JsonOrder();
        jsonOrder.setId("123");
        jsonOrder.setSalesChannel("ONLINE");
        jsonOrder.setStatus(JsonOrder.StatusEnum.CONFIRMED);
        jsonOrder.setItems(List.of(createItem()));

        // When
        Order domainOrder = mapper.jsonToDomainOrder(jsonOrder);

        // Then
        assertNotNull(domainOrder);
        assertEquals("123", domainOrder.getId());
        assertEquals("ONLINE", domainOrder.getSalesChannel());
        assertEquals(StatusEnum.CONFIRMED, domainOrder.getStatus());
        assertEquals(1, domainOrder.getItems().size());
    }

    @Test
    @DisplayName("Should map Domain Order to JSON Order")
    void test_DomainToJson_Order() { ... }

    @Test
    @DisplayName("Should handle null input")
    void test_NullInput() {
        assertNull(mapper.jsonToDomainOrder(null));
    }

    @Test
    @DisplayName("Should map list of orders")
    void test_ListMapping() { ... }
}
```

**What to test per mapper**:

| Test | Description |
|------|-------------|
| Forward mapping | API -> Domain (or Domain -> Infra) |
| Reverse mapping | Domain -> API (or Infra -> Domain) |
| List mapping | `List<X>` to `List<Y>` |
| Null handling | `null` input returns `null` |
| Custom type conversions | `LocalDateTime` <-> `OffsetDateTime`, Status enums, XML wrapper types |
| Field name differences | `orderDate` <-> `purchaseDate` |

${symbol_pound}${symbol_pound}${symbol_pound} Route Unit Tests (`src/test/java/routes/`)

Test route logic with all backends mocked via AdviceWith.

**Base class**:
```java
#if( $framework.equals("SPRINGBOOT"))
@CamelSpringBootTest
@EnableAutoConfiguration(exclude = {DataSourceAutoConfiguration.class})
@UseAdviceWith
@DirtiesContext(classMode = ClassMode.AFTER_EACH_TEST_METHOD)
public abstract class UnitTest {
    @Autowired protected FluentProducerTemplate fluentProducerTemplate;
    @Autowired protected CamelContext camelContext;
}
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public abstract class UnitTest {
    @Inject FluentProducerTemplate fluentProducerTemplate;
    @Inject CamelContext camelContext;
}
#end
```

#if( $framework.equals("SPRINGBOOT"))
**Context slice**: each route unit test lists its beans explicitly. Nothing is component scanned and
the `@SpringBootApplication` class is never consulted, so every bean the route needs has to be named:

```java
@SpringBootTest(classes = {
    CentralCreateOrderRoute.class,
    CamelBeeRouteConfigurer.class,
    CamelBeeTracingConfiguration.class
})
class CentralCreateOrderRouteUnitTest extends UnitTest {
```

`CamelBeeTracingConfiguration` supplies the tracer beans that `CamelBeeRouteConfigurer` requires.
Leave it out and the context fails to start with
`No qualifying bean of type 'org.camelbee.tracers.TracerService'`. Keep all three when adding a new
route unit test.

#end
**Mocking pattern** (AdviceWith + weaveById):
```java
@BeforeEach
void setUp() throws Exception {
    // Mock all backend endpoints from central route
    AdviceWith.adviceWith(camelContext, "centralCreateOrderRoute", a -> {
        a.weaveById("createOrderRestEndpoint").replace().to("mock:createOrderRest");
        a.weaveById("createOrderKafkaEndpoint").replace().to("mock:createOrderKafka");
        a.weaveById("createOrderAmqpEndpoint").replace().to("mock:createOrderAmqp");
        // ... one per enabled backend
    });
    camelContext.start();
}
```

**Sending test messages**:
```java
@Test
@DisplayName("Should route CreateOrder to all backends")
void test_CreateOrder_Success() throws Exception {
    // Given
    mockRestEndpoint.expectedMessageCount(1);
    mockKafkaEndpoint.expectedMessageCount(1);

    Order testOrder = createTestOrder();
    Exchange exchange = ExchangeBuilder.anExchange(camelContext).build();
    exchange.getMessage().setBody(testOrder);

    // When
    fluentProducerTemplate.to("direct:centralCreateOrder")
        .withExchange(exchange).send();

    // Then
    MockEndpoint.assertIsSatisfied(camelContext);
}
```

**Test data producers**:
```java
// Domain-level test data (shared across unit tests)
List<RequestResponseScenario> scenarios =
    CreateOrderDomainTestDataProducer.generateCreateOrderRequests();

Order order = getOrderByScenarioName(scenarios, RequestScenarios.CREATE_ORDER_SUCCESS);
```

---

${symbol_pound}${symbol_pound} Integration Tests

${symbol_pound}${symbol_pound}${symbol_pound} Base Class (`IntegrationTest.java`)

```java
#if( $framework.equals("SPRINGBOOT"))
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles({"itest"})
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
#end
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Import({TestContainerConfiguration.class})
public abstract class IntegrationTest {
#if( $framework.equals("SPRINGBOOT"))
    @Autowired protected CamelContext camelContext;
    @Autowired protected FluentProducerTemplate fluentProducerTemplate;
    @LocalServerPort protected int port;
#elseif( $framework.equals("QUARKUS"))
    @Inject CamelContext camelContext;
    @Inject FluentProducerTemplate fluentProducerTemplate;
#end
}
```

**Key features**:
- `TestContainerConfiguration` starts Docker backends (WireMock, databases, brokers)
- Static `initialized` flag prevents duplicate route setup
- WireMock on port 8091 for REST/SOAP/gRPC backend mocking
- AdviceWith on `errorHandlerRoute` to capture errors: `a.weaveAddFirst().to("mock:error")`
- **Mock capture endpoints on every producer route** to verify backend calls and responses

${symbol_pound}${symbol_pound}${symbol_pound} Triggering Routes via Camel Components (CRITICAL)

Integration tests run **in the same JVM as the CamelContext**, so they trigger the consumer routes through **Camel's own components** — never through plain client libraries (RestAssured, raw HTTP clients, native drivers). The only exception is `{Iface}InterfaceLoginIntegrationTest`: it needs full control over the token that is sent. Each interface test declares an ad-hoc `direct:test{Tech}{Operation}` route in `@BeforeAll` whose `to(...)` endpoint is the Camel component for that protocol, and sends the request via `FluentProducerTemplate`:

```java
// @BeforeAll — declare the trigger route using the protocol's Camel component
var routeDefinition = new RouteDefinition();
routeDefinition.from("direct:testRestCreateOrder").to(
#if( $framework.equals("SPRINGBOOT"))
    "http:localhost:{{local.server.port}}" + ORDER_BASE_URL + "?throwExceptionOnFailure=false");
#elseif( $framework.equals("QUARKUS"))
    "http:localhost:{{quarkus.http.test-port}}" + ORDER_BASE_URL + "?throwExceptionOnFailure=false");
#end
modelContext.addRouteDefinition(routeDefinition);

// In the test — trigger through the Camel route
Exchange result = fluentProducerTemplate
    .to("direct:testRestCreateOrder")
    .withExchange(exchange)
    .send();
assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(201);
```

Examples per protocol (all via Camel components):

| Interface | Trigger endpoint in the `direct:test...` route |
|---|---|
| REST | `http:localhost:{{...port}}/camelbee-service/orders` |
| Kafka | `kafka:{topic}` (publish to the northbound topic) |
| MongoDB | `mongodb:mongoClient?...&operation=insert` (insert into the events collection) |
| SQL | `sql:INSERT INTO CAMELBEE_ORDER_EVENTS_OUTBOUND_SQL (...)` |
| AMQP/JMS | `amqp:queue:{queue}` / `jms:queue:{queue}` |

Why this matters: the exchange (headers, body, response code) round-trips through Camel, so tests can assert on `result.getMessage()` directly, reuse the same marshaling as the routes under test, and stay consistent across all protocols. **When adding a new interface integration test, always trigger it with the corresponding Camel component when one exists** — copy the `direct:test{Tech}{Operation}` pattern from a sibling interface. This is the opposite of black-box tests, which have no CamelContext and must use plain clients (see below).

${symbol_pound}${symbol_pound}${symbol_pound} Integration Test Mock Capture Pattern (CRITICAL)

Each integration test class appends a `mock:capture{Operation}{Backend}` endpoint to the **end** of every producer route using `weaveAddLast`. This allows tests to:
- **Verify the backend was called** (or not called in error scenarios)
- **Inspect the response** returned from the backend
- **Assert the data transformation** (domain model after round-trip through producer)

```java
// In setup() — append mock endpoint to the end of each producer route
AdviceWith.adviceWith(camelContext, "createOrderRestRoute",
    a -> a.weaveAddLast().to("mock:captureCreateOrderRest"));
AdviceWith.adviceWith(camelContext, "createOrderKafkaRoute",
    a -> a.weaveAddLast().to("mock:captureCreateOrderKafka"));
// ... one for each backend that supports this operation

// Inject the mock endpoints
@EndpointInject("mock:captureCreateOrderRest")
protected MockEndpoint captureCreateOrderRest;
```

**Two mock endpoint lists** manage test lifecycle:

```java
// captureMockEndpoints — reset before each test to clear previous results
captureMockEndpoints = Arrays.asList(captureError, captureCreateOrderRest, captureCreateOrderKafka, ...);

// verifyMockEndpoints — verify assertions after each test
verifyMockEndpoints = Arrays.asList(captureCreateOrderRest, captureCreateOrderKafka, ...);

// Before each test:
captureMockEndpoints.forEach(endpoint -> { endpoint.reset(); endpoint.expectedMessageCount(0); });

// After each test:
verifyMockEndpoints.forEach(endpoint -> { MockEndpoint.assertIsSatisfied(camelContext, 10, TimeUnit.SECONDS); });
```

**Verification pattern in tests:**

```java
// Happy path: expect backend was called and returned correct data
captureCreateOrderRest.expectedMessageCount(1);
// ... trigger the test ...
Order result = (Order) captureCreateOrderRest.getReceivedExchanges().get(0).getIn().getBody();
assertThat(result.getId()).isNotNull();

// Error path: expect backend was NOT called
captureCreateOrderRest.expectedMessageCount(0);
```

${symbol_pound}${symbol_pound}${symbol_pound} Backend Data Verification via Camel Components

Integration tests use **Camel's own components** (via `FluentProducerTemplate`) to directly query backends and verify data was persisted or sent correctly. This is set up in the base `IntegrationTest` class:

```java
// SQL/JPA: query database directly via Camel SQL component
fluentProducerTemplate.to("direct:queryDatabaseSql")
    .withBody("SELECT COUNT(*) FROM purchases").request();

// Cassandra: query via Camel CQL component
fluentProducerTemplate.to("direct:resetCassandra")
    .withHeader("cql", "SELECT * FROM camelbee_purchases_table").request();

// MongoDB: query via Camel MongoDB component
fluentProducerTemplate.to("direct:resetMongodbFind")
    .withHeader("collection", "camelbee_purchases").request();

// Kafka: consume messages from southbound topic
fluentProducerTemplate.to("kafka:${serviceName.toLowerCase()}.southbound-createorder-topic-json"
    + "?groupId=test&autoOffsetReset=earliest").request();

// AMQP/JMS: consume messages from southbound queue
fluentProducerTemplate.to("amqp:queue:${serviceName.toLowerCase()}.southbound-createorder-queue-json").request();

// File/S3: check output directory for written files
assertThat(new File("outputdir/purchase/create/json/").listFiles()).hasLength(1);
```

These verification routes are created dynamically in `IntegrationTest.setup()` using `modelContext.addRouteDefinition()`. **When adding new operations, you MUST add corresponding verification routes and assertions.**

${symbol_pound}${symbol_pound}${symbol_pound} IMPORTANT: Read Existing Tests Before Writing New Ones

The generated integration tests contain the complete working pattern for every interface and backend combination. **Before writing a new integration test:**

1. Read the existing `{Operation}IntegrationTest.java` base class for the operation most similar to yours
2. Read the interface-specific test (e.g., `RestInterfaceCreateOrderIntegrationTest.java`) for how it calls the route
3. Read `IntegrationTest.java` base class to understand the mock capture setup and verification routes
4. Follow the exact same structure: mock endpoint injection → setup() with weaveAddLast → test with expectedMessageCount → verify with getReceivedExchanges

${symbol_pound}${symbol_pound}${symbol_pound} Parameterized Multi-Format Tests

```java
@ParameterizedTest
@MethodSource("provideFormats")
@DisplayName("Should create order via REST in multiple formats")
void test_CreateOrder_With_Format(String format) {
    // Given
    setupCreateOrderSuccessScenario(fileName);
    exchange.getIn().setHeader(CONTENT_TYPE, contentTypeFor(format));
    setBody(exchange, format,
        CREATEORDER_BASE_PATH_API.formatted(format) + "-success-request." + extension(format));

    // When — trigger through the Camel component (direct:test... route), NOT a plain HTTP client
    Exchange result = fluentProducerTemplate
        .to("direct:testRestCreateOrder")
        .withExchange(exchange)
        .send();

    // Then
    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(201);

    // Verify backend received correct infra model
    wireMock.verify(1, postRequestedFor(urlEqualTo("/purchases"))
        .withRequestBody(equalToJson(
            readResource(CREATEORDER_BASE_PATH_INFRA.formatted("json") + "-success-response.json")
        )));
}

static Stream<Arguments> provideFormats() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments("json"),
#end
#if($interfaceRestDetails.contains("XML"))
        arguments("xml"),
#end
#if($interfaceRestDetails.contains("PROTO"))
        arguments("proto"),
#end
#if($interfaceRestDetails.contains("AVRO"))
        arguments("avro"),
#end
    );
}
```

${symbol_pound}${symbol_pound}${symbol_pound} WireMock Verification Patterns

```java
// JSON body verification
wireMock.verify(1, postRequestedFor(urlEqualTo("/purchases"))
    .withRequestBody(equalToJson(expectedJson)));

// XML body verification
wireMock.verify(1, postRequestedFor(urlEqualTo("/purchases"))
    .withRequestBody(equalToXml(expectedXml)));

// Binary body verification (Proto/Avro)
wireMock.verify(1, postRequestedFor(urlEqualTo("/purchases"))
    .withRequestBody(binaryEqualTo(expectedBytes)));

// No calls verification (error scenarios)
wireMock.verify(0, postRequestedFor(urlEqualTo("/purchases")));
```

${symbol_pound}${symbol_pound}${symbol_pound} Backend Verification (Beyond WireMock)

```java
#if($backends.contains("SQL") || $backends.contains("JPA") || $backends.contains("MONGODB"))
// Database verification
#if($backends.contains("SQL"))
assertThat(dataVerifier.countSqlPurchases()).isEqualTo(1);
#end
#if($backends.contains("JPA"))
assertThat(dataVerifier.countJpaPurchases()).isEqualTo(1);
#end
#if($backends.contains("MONGODB"))
assertThat(dataVerifier.countMongoPurchases()).isEqualTo(1);
#end
#end

#if($backends.contains("KAFKA") || $backends.contains("AMQP"))
// Message queue verification
#if($backends.contains("KAFKA"))
assertThat(messageVerifier.consumeKafkaMessages("topic-json", 1, 5000)).hasSize(1);
#end
#if($backends.contains("AMQP"))
assertThat(messageVerifier.consumeAmqpTextMessage("queue-json")).isEqualToIgnoringWhitespace(expectedJson);
#end
#end

#if($backends.contains("FILE"))
// File backend verification
assertThat(new File("outputdir/purchase/create/json/")).listFiles()).hasLength(1);
#end
```

${symbol_pound}${symbol_pound}${symbol_pound} Test Data Resources

```
src/integration-test/resources/data/inttest/
+-- api/                         (request payloads per format)
|   +-- json/
|   |   +-- createorder/
|   |   |   +-- createorder-success-request.json
|   |   |   +-- createorder-backend-error-rest-400-request.json
|   |   +-- listorders/
|   |   +-- getorder/
|   |   +-- ...
|   +-- xml/
|   +-- proto/
|   +-- avro/
+-- infra/                       (expected backend payloads per format)
    +-- json/
    |   +-- createpurchase/
    |   |   +-- createpurchase-success-response.json
    +-- xml/
    +-- proto/
    +-- soap/
```

${symbol_pound}${symbol_pound}${symbol_pound}${symbol_pound} Naming Convention for Messaging Topics/Queues

- **Interface (consumer / northbound):** `${serviceName.toLowerCase()}.northbound-{operation}-topic` or `${serviceName.toLowerCase()}.northbound-{operation}-queue` -- messages coming IN to the microservice
- **Backend (producer / southbound):** `${serviceName.toLowerCase()}.southbound-{operation}-topic` or `${serviceName.toLowerCase()}.southbound-{operation}-queue` -- messages going OUT from the microservice

This convention applies to Kafka topics, AMQP queues, JMS queues, RabbitMQ exchanges, MQTT topics, AWS SQS queues, and AWS SNS topics. The format suffix (e.g., `-json`, `-xml`) is appended to the topic/queue name.

${symbol_pound}${symbol_pound}${symbol_pound} Test Data Producers

Three levels of test data generation:

| Level | Location | Class Pattern | Purpose |
|-------|----------|---------------|---------|
| **Domain** | `src/test/java/utils/testdata/` | `{Operation}DomainTestDataProducer` | Generates domain `Order` objects with named scenarios |
| **API** | `src/integration-test/java/utils/testdata/` | `{Format}OrderDataProducerApi` | Converts domain -> format-specific API models |
| **Infra** | `src/integration-test/java/utils/testdata/` | `{Format}PurchaseDataProducerInfra` | Converts domain -> format-specific backend models |

**Domain producers** (`src/test/java/utils/testdata/`):

| Class | Used By |
|-------|---------|
| `BaseDomainTestDataProducer` | Shared constants and helper methods (transaction IDs, scenario names) |
| `CreateOrderDomainTestDataProducer` | CreateOrder scenarios |
| `ListOrdersDomainTestDataProducer` | ListOrders scenarios |
| `GetOrderDomainTestDataProducer` | GetOrder scenarios |
| `ReplaceOrderDomainTestDataProducer` | ReplaceOrder scenarios |
| `UpdateOrderDomainTestDataProducer` | UpdateOrder scenarios |
| `DeleteOrderDomainTestDataProducer` | DeleteOrder scenarios |
| `CreateOrdersBatchDomainTestDataProducer` | Batch scenarios |
| `RequestResponseScenario` | Data class holding scenario name, order, error, pagination |

**API and Infra producers** (`src/integration-test/java/utils/testdata/`):

| Class | Format | Generates |
|-------|--------|-----------|
| `JsonOrderDataProducerApi` | JSON | API request/response JSON files |
| `XmlOrderDataProducerApi` | XML | API request/response XML files |
| `ProtoOrderDataProducerApi` | Protobuf | **Binary** `.bin` files from proto models |
| `AvroOrderDataProducerApi` | Avro | **Binary** `.avro` files from Avro models |
| `SoapOrderDataProducerApi` | SOAP | SOAP envelope XML files |
| `GrpcOrderDataProducerApi` | gRPC | gRPC proto request binary files |
| `GraphqlOrderDataProducerApi` | GraphQL | GraphQL query JSON files |
| `McpOrderDataProducerApi` | MCP | MCP tool call JSON files |
| `CsvDataProducer` | CSV | CSV files from JSON/XML source |
| `JsonPurchaseDataProducerInfra` | JSON | Backend purchase JSON files |
| `XmlPurchaseDataProducerInfra` | XML | Backend purchase XML files |
| `ProtoPurchaseDataProducerInfra` | Protobuf | **Binary** backend purchase `.bin` files |
| `AvroPurchaseDataProducerInfra` | Avro | **Binary** backend purchase `.avro` files |
| `SoapPurchaseDataProducerInfra` | SOAP | Backend SOAP envelope files |
| `GrpcPurchaseDataProducerInfra` | gRPC | Backend gRPC proto binary files |

${symbol_pound}${symbol_pound}${symbol_pound}${symbol_pound} Why Binary Test Data Producers Are Critical

**JSON and XML** test data files can be created manually or edited as text. But **Proto and Avro** formats are **binary** — you cannot create or edit them by hand. The data producer classes are the **only way** to generate these binary test fixtures.

**When tests verify binary backends** (e.g., WireMock `binaryEqualTo()` for Proto/Avro request matching, or Kafka message comparison), the expected binary data **must** be generated by these producer classes. Without them, you cannot write assertions for binary format tests.

**`MultiFormatTestDataGenerator`** is the entry point that runs all enabled data producers:
```java
public class MultiFormatTestDataGenerator {
    public static void main(String[] args) {
        // Generates test data for all enabled formats
        new JsonOrderDataProducerApi().generateAllFiles();
        new ProtoOrderDataProducerApi().generateAllFiles();    // binary
        new AvroOrderDataProducerApi().generateAllFiles();     // binary
        new JsonPurchaseDataProducerInfra().generateAllFiles();
        new ProtoPurchaseDataProducerInfra().generateAllFiles(); // binary
        new AvroPurchaseDataProducerInfra().generateAllFiles();  // binary
        // ... all enabled formats
    }
}
```

**Data flow**: Domain producer creates `Order` objects → API/Infra producer converts using MapStruct mappers → serializes to the target format → writes to `data/inttest/` directory.

**When to regenerate**: Run `MultiFormatTestDataGenerator.main()` after:
- Changing the domain model (Order, OrderItem fields)
- Changing MapStruct mapper logic
- Adding new test scenarios to domain producers
- Adding new operations

```java
// RequestResponseScenario structure
@Data @Builder
class RequestResponseScenario {
    String name;           // e.g., "CREATE_ORDER_SUCCESS"
    Order order;           // domain model
    List<Order> orders;    // for batch operations
    Error error;           // expected error (for error scenarios)
    Integer page;          // pagination
    Integer pageSize;
    String transactionId;  // correlation
}
```

---

${symbol_pound}${symbol_pound} Black-Box Tests

${symbol_pound}${symbol_pound}${symbol_pound} Base Class (`BlackBoxTest.java`)

```java
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public abstract class BlackBoxTest {

    // Manual mode: skip TestContainers, connect to running app
    private static final boolean MANUAL_MODE = Boolean.getBoolean("bbtest.manual");

    static {
        if (!MANUAL_MODE) {
            var ignored = TestContainerConfiguration.ENV;  // triggers Docker Compose
        }
    }

    // Helpers
    protected String readResource(String path) { ... }
    protected byte[] readResourceBinary(String path) { ... }
    protected String obtainAccessToken(String clientId, String clientSecret) { ... }
}
```

${symbol_pound}${symbol_pound}${symbol_pound} Running Modes

| Mode | Command | Use Case |
|------|---------|----------|
| Automatic | `./mvnw verify -Pblack-box-test` | CI/CD pipeline |
| Manual | `./mvnw verify -Pblack-box-test -Dbbtest.manual=true -Dbbtest.host=localhost -Dbbtest.port=8080` | Local debugging |
#if( $framework.equals("QUARKUS"))
| Native | `./mvnw verify -Pblack-box-test -Dbbtest.native=true` | Quarkus native image validation |
#end

${symbol_pound}${symbol_pound}${symbol_pound} No Camel Components in Black-Box Tests (CRITICAL)

Black-box tests run in a **plain JUnit JVM with no CamelContext** — the application under test runs inside its own Docker container. There is no `FluentProducerTemplate`, no `camelContext`, and no Camel component available in the test JVM. Therefore black-box tests **must** use plain client libraries (RestAssured, KafkaProducer, JMS ConnectionFactory, JDBC, native MongoDB/Cassandra/AWS SDK clients, Paho, etc.) to trigger the interfaces and to verify backend state.

This is the exact inverse of the integration-test rule: integration tests trigger routes via Camel's own components (`direct:test{Tech}{Operation}` + `FluentProducerTemplate`) because they share the JVM with the CamelContext; black-box tests use the protocol's native client library because they don't. Never copy a `fluentProducerTemplate.to(...)` trigger from an integration test into a black-box test — it cannot work there.

${symbol_pound}${symbol_pound}${symbol_pound} Protocol-Specific Black-Box Tests

Each protocol has its own test class that extends `BlackBoxTest`, using the protocol's **plain (non-Camel) client library**:

| Protocol | Test Directory | Client Library |
|----------|---------------|----------------|
#if($interfaces.contains("REST"))
| REST | `bbtest/rest/` | RestAssured |
#end
#if($interfaces.contains("SOAP"))
| SOAP | `bbtest/soap/` | CXF client |
#end
#if($interfaces.contains("GRPC"))
| gRPC | `bbtest/grpc/` | gRPC stub |
#end
#if($interfaces.contains("GRAPHQL"))
| GraphQL | `bbtest/graphql/` | RestAssured (POST /graphql) |
#end
#if($interfaces.contains("WEBSOCKET"))
| WebSocket | `bbtest/websocket/` | Java WebSocket client |
#end
#if($interfaces.contains("MCP"))
| MCP | `bbtest/mcp/` | HTTP client |
#end
#if($interfaces.contains("KAFKA"))
| Kafka | `bbtest/kafka/` | KafkaProducer + KafkaConsumer |
#end
#if($interfaces.contains("AMQP"))
| AMQP | `bbtest/amqp/` | JMS ConnectionFactory |
#end
#if($interfaces.contains("JMS"))
| JMS | `bbtest/jms/` | JMS ConnectionFactory |
#end
#if($interfaces.contains("RABBITMQ"))
| RabbitMQ | `bbtest/rabbitmq/` | RabbitMQ ConnectionFactory |
#end
#if($interfaces.contains("MQTT"))
| MQTT | `bbtest/mqtt/` | Paho MQTT5 client |
#end
#if($interfaces.contains("AWSSQS"))
| AWS SQS | `bbtest/awssqs/` | AWS SQS client (LocalStack) |
#end
#if($interfaces.contains("FILE"))
| File | `bbtest/file/` | File I/O |
#end
#if($hasFtpInterface)
| FTP | `bbtest/ftp/` | Apache Commons Net `FTPClient` against the `ftp-server` container |
#end
#if($interfaces.contains("SFTP"))
| SFTP | `bbtest/sftp/` | JSch (`com.jcraft.jsch.ChannelSftp`, transitively pulled in by `camel-ftp`) against the `sftp-server` container |
#end
#if($interfaces.contains("AWSS3"))
| AWS S3 | `bbtest/awss3/` | AWS S3 client (LocalStack) |
#end
#if($interfaces.contains("SQL"))
| SQL | `bbtest/sql/` | JDBC + SQL insert into event table |
#end
#if($interfaces.contains("JPA"))
| JPA | `bbtest/jpa/` | JPA EntityManager insert |
#end
#if($interfaces.contains("MONGODB"))
| MongoDB | `bbtest/mongodb/` | MongoDB client insert into capped collection |
#end
#if($interfaces.contains("CASSANDRA"))
| Cassandra | `bbtest/cassandra/` | CQL session insert into event table |
#end
#if($interfaces.contains("AWSDYNAMODB"))
| AWS DynamoDB | `bbtest/awsdynamodb/` | DynamoDB client PutItem (LocalStack) |
#end

${symbol_pound}${symbol_pound}${symbol_pound} Reusable clients — do not hand-roll these

Black-box tests have no CamelContext, so they drive interfaces with plain client libraries —
but wrappers for all of them already exist in `src/black-box-test/java/.../utils/clients/`.
**Check here before writing new connection code**; hand-rolling a producer or a JDBC
connection in a test class duplicates configuration that is already centralised (hosts,
ports, credentials) and is the usual cause of a test that works alone and fails in the suite.

| Client | Use it for |
|---|---|
#if($interfaces.contains("SQL") || $interfaces.contains("JPA") || $interfaces.contains("CASSANDRA") || $interfaces.contains("MONGODB") || $interfaces.contains("AWSDYNAMODB"))
| `DatabaseClient` | Seeding inbound event rows —#if($interfaces.contains("SQL")) `insertSqlOrderEvent`#end#if($interfaces.contains("JPA")) `insertJpaOrderEvent`#end#if($interfaces.contains("CASSANDRA")) `insertCassandraOrderEvent`#end#if($interfaces.contains("MONGODB")) `insertMongodbOrderEvent`#end#if($interfaces.contains("AWSDYNAMODB")) `insertDynamoDbOrderEvent`#end |
#end
#if($interfaces.contains("FILE") || $hasFtpInterface || $interfaces.contains("SFTP") || $interfaces.contains("AWSS3"))
| `FileClient` | Dropping input files —#if($interfaces.contains("FILE")) `writeFile` / `writeFileBinary`#end#if($interfaces.contains("AWSS3")) `uploadToS3` / `uploadToS3Binary`#end#if($hasFtpInterface) `uploadToFtp` / `uploadToFtpBinary`#end#if($interfaces.contains("SFTP")) `uploadToSftp` / `uploadToSftpBinary`#end |
#end
#if($interfaces.contains("KAFKA") || $interfaces.contains("JMS") || $interfaces.contains("AMQP") || $interfaces.contains("RABBITMQ") || $interfaces.contains("MQTT") || $interfaces.contains("AWSSQS"))
| `MessageClient` | Publishing to brokers —#if($interfaces.contains("KAFKA")) `sendKafkaMessage`#end#if($interfaces.contains("JMS")) `sendJmsMessage`#end#if($interfaces.contains("AMQP")) `sendAmqpMessage`#end#if($interfaces.contains("RABBITMQ")) `sendRabbitMqMessage`#end#if($interfaces.contains("MQTT")) `sendMqttMessage`#end#if($interfaces.contains("AWSSQS")) `sendSqsMessage`#end — each with a `…BinaryMessage` variant for Proto/Avro (except SQS, which is text-only) |
#end
#if($interfaces.contains("GRPC"))
| `GrpcClient` | gRPC stub lifecycle: `connect`, `close`, `readResource` |
#end
#if($interfaces.contains("MCP"))
| `McpTestClient` | MCP session + tool calls: `connect`, `callTool`, `callToolWithOrder(Named)`, `close` |
#end
#if($interfaces.contains("WEBSOCKET"))
| `WebSocketClient` | WebSocket lifecycle + assertions: `connect`, `sendMessage`, `getReceivedMessages`, `clearReceivedMessages` |
#end

And for verifying backend state, use the three helpers rather than new clients:
`DataVerifier` (counts/reads + `clear…`), `DataSeeder` (reset + seed), `MessageVerifier`
(consume from brokers).

**These classes are generated for the technologies THIS project uses.** They carry one method per generated technology plus shared `readResource` / `readResourceBinary` helpers — open the class rather than assuming a method exists.

**Binary formats**: the file clients and every broker except SQS have a `…Binary` variant. Proto and Avro
payloads must go through those — the text variants will corrupt the bytes.

---

${symbol_pound}${symbol_pound}${symbol_pound} Black-Box Test Structure

```java
class RestCreateOrderBlackBoxTest extends BlackBoxTest {

    @Test
    @Order(1)
    @DisplayName("Health check")
    void test_HealthCheck() {
        RestAssured.given()
            .get("#if($framework.equals("SPRINGBOOT"))/health#{else}/health/live#end")
            .then().statusCode(200);
    }

    @Test
    @Order(2)
    @DisplayName("Create order - JSON success")
    void test_CreateOrder_Json_Success() {
        // Setup: reset WireMock, clear databases, purge queues
        setupCreateOrderSuccessScenario("createorder-success-request.json");

        // Act: send request
        var response = RestAssured.given()
            .contentType("application/json")
            .body(readResource("data/bbtest/api/json/createorder/createorder-success-request.json"))
            .post("/camelbee-service/orders");

        // Assert: response
        response.then().statusCode(201);

        // Assert: verify all backends received correct data
        validateCreateOrderSuccessScenario("createorder-success-request.json");
    }

    @Test
    @Order(3)
    @DisplayName("Create order - validation error")
    void test_CreateOrder_ValidationError() {
        // Act
        var response = RestAssured.given()
            .contentType("application/json")
            .body("{${symbol_escape}"salesChannel${symbol_escape}":${symbol_escape}"ONLINE${symbol_escape}",${symbol_escape}"items${symbol_escape}":[]}")
            .post("/camelbee-service/orders");

        // Assert
        response.then().statusCode(400);
        validateCreateOrderErrorScenario();  // no backends called
    }
}
```

${symbol_pound}${symbol_pound}${symbol_pound} Setup/Teardown Helpers

```java
// Setup: clean state before each test
void setupCreateOrderSuccessScenario(String fileName) {
    // resetRequests() ONLY -- never resetAll()/resetMappings(). The stubs are static mapping
    // files bind-mounted into the container; resetAll() wipes them from the running server and
    // every later test in this JVM gets a 404 from the mock backend. resetRequests() clears just
    // the request journal, which is what verify(n, ...) counts against.
    wireMock.resetRequests();

    dataVerifier.clearSqlPurchases();
    dataVerifier.clearJpaPurchases();
    messageVerifier.purgeKafkaTopics();
    messageVerifier.purgeAmqpQueues();
}

// Validate: verify all backends received data
void validateCreateOrderSuccessScenario(String fileName) {
    // REST backend
    wireMock.verify(1, postRequestedFor(urlEqualTo("/purchases")));

    // Database backends
    assertThat(dataVerifier.countSqlPurchases()).isEqualTo(1);

    // Message backends
    assertThat(messageVerifier.consumeKafkaMessages("topic-json", 1, 5000)).hasSize(1);

    // File backend
    Awaitility.await().atMost(Duration.ofSeconds(10))
        .until(() -> new File("outputdir/purchase/create/json/").listFiles().length > 0);
}
```

${symbol_pound}${symbol_pound}${symbol_pound} Error Scenario Testing (Transaction ID Triggers)

Black-box tests use predefined transaction IDs to trigger specific WireMock error stubs:

```java
// Constants in BlackBoxTest
static final String TX_ID_REST_400 = "bbtest-rest-error-400";
static final String TX_ID_REST_404 = "bbtest-rest-error-404";
static final String TX_ID_REST_500 = "bbtest-rest-error-500";

The matching stub is a **mapping file**, not a `register(...)` call -- it lives under
`src/integration-test/resources/docker/wiremock/mappings/` and matches on the header:

```json
{
  "request": {
    "method": "POST", "url": "/purchases",
    "headers": { "X-Transaction-Id": { "equalTo": "bbtest-rest-error-400" } }
  },
  "response": { "status": 400, "jsonBody": { "code": "BAD_REQUEST" } }
}
```

Add an error trigger by adding a mapping file and a constant -- never with `wireMock.register(...)`.

---

${symbol_pound}${symbol_pound} Assertion Library Preferences

| Library | Use For |
|---------|---------|
| **AssertJ** (preferred) | Object/collection/string assertions: `assertThat(x).isEqualTo(y)` |
| **JUnit Assertions** | Simple equality: `assertEquals()`, `assertNotNull()` |
| **WireMock verify** | HTTP backend call verification |
| **MockEndpoint** | Camel route endpoint verification |
| **Awaitility** | Async assertions (file polling, message consumption): `Awaitility.await().atMost(...)` |

---

${symbol_pound}${symbol_pound} Test Fixture Rules

| Rule | Description |
|------|-------------|
| **Never modify existing test fixtures** | Create new fixtures for new scenarios |
| **Scenario-based data** | Use `RequestResponseScenario` with named constants |
| **Format-specific files** | Separate data files per format (json/, xml/, proto/, avro/) |
| **Deterministic IDs** | Use fixed IDs in test data, not random |
| **Clean state** | Each test must clean up (clearDB, purgeQueues, resetWireMock) before running |

---

${symbol_pound}${symbol_pound} Backend credential & connection alignment

Every backend's credentials and connection parameters live in **multiple files** and must agree. Because the app runs in two modes (local JVM for integration tests, Dockerized for black-box tests) and the test JVM itself connects from a third vantage point (host -> published port), each backend has 3–4 copies of the same credential spread across the repo. Drift between them is the most common source of "works locally, fails in bbtest" and "worked yesterday" errors.

${symbol_pound}${symbol_pound}${symbol_pound} The four touchpoints

| ${symbol_pound} | File | Whose credential is this | Runs where |
|---|---|---|---|
| 1 | `src/integration-test/resources/compose-backends.yml` | What the **backend server container** accepts (the source of truth — the container is provisioned with these values on first boot) | Docker |
| 2 | `src/main/resources/application.yml` | What the **app** sends when connecting to the backend | App JVM (or Docker when bbtest runs) |
| 3 | `src/black-box-test/resources/compose-blackbox.yml`#if($framework.equals("QUARKUS")) + `compose-blackbox-native.yml`#end | Env vars that **override `application.yml`** when the app runs inside Docker Compose for bbtests (because the host is a Docker service name like `cache`, not `localhost`) | Docker |
| 4 | `src/black-box-test/java/utils/DataVerifier.java`, `DataSeeder.java`, `MessageVerifier.java` + integration-test `@BeforeAll` client setup | What the **test JVM** (Maven process, outside Docker) sends when verifying backend state | Maven JVM on the host, connecting to `localhost:<published-port>` |
#if($showKubernetes)
| 5 | `k8s/configmap.yaml` + `k8s/secret.yaml` | What the **deployed pod** uses in a cluster — same variable NAMES as touchpoints 2/3, but pointing at real Services with credentials from a secret manager | Kubernetes |
#end

**Host rule**: touchpoints 2 and 3 use **Docker service names** (`cache`, `postgresql`, `mongodb`). Touchpoint 4 uses **`localhost` with the published port** (e.g. `localhost:11222`). Touchpoint 1 is irrelevant for the host — it's the server's own config.

**Credential rule**: touchpoints 2, 3, and 4 must all present the **same username/password** that touchpoint 1 provisioned the server with. The server doesn't care where the connection comes from; it only accepts the credentials it was born with.

#if($showKubernetes)
**Touchpoint 5 is the exception to both rules.** `k8s/configmap.yaml` shares the variable
*names* with touchpoints 2 and 3 but must never share their *values*: its hosts point at
real cluster Services, and its credentials live in `k8s/secret.yaml` for a secret manager
to fill. Copying the compose values into the ConfigMap is the mistake to avoid — it
produces a manifest that looks deployable, points at test doubles, and puts dev
credentials in git. What must stay aligned is the variable-name set: a backend added to
`compose-blackbox.yml` and not to the ConfigMap will start in the cluster missing
configuration the tests never exercised.
#end

${symbol_pound}${symbol_pound}${symbol_pound} Per-backend matrix

When adding, renaming, or re-configuring any of the following, grep all four touchpoints for the old value and replace:

| Backend | Credential / setting | Server env in compose-backends.yml | App config in application.yml | Bbtest env override | Test-JVM client |
|---|---|---|---|---|---|
#if($backends.contains("SQL") || $interfaces.contains("SQL") || $backends.contains("JPA") || $interfaces.contains("JPA"))
| PostgreSQL | user/password/db | `POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_DB` | `spring.datasource.*` / `quarkus.datasource.*` | `POSTGRES_*` | `DataSeeder.executeSqlScript(jdbc:postgresql://localhost:5432/CAMELBEE_DATABASE, camelbee_user, secret)` + `DataVerifier.SQL_USER` |
#end
#if($backends.contains("MONGODB") || $interfaces.contains("MONGODB"))
| MongoDB | root user/password/database | `MONGO_INITDB_ROOT_USERNAME`, `MONGO_INITDB_ROOT_PASSWORD` | `mongodb://root:example@mongodb:27017/camelbee?authSource=admin` | `MONGODB_URI`, `MONGODB_DATABASE` | `MongoClients.create("mongodb://root:example@localhost:27017/?authSource=admin")` in `DataSeeder`/`DataVerifier` |
#end
#if($backends.contains("CASSANDRA") || $interfaces.contains("CASSANDRA"))
| Cassandra | user/password/keyspace | `CASSANDRA_USERNAME`, `CASSANDRA_PASSWORD` + `init-cassandra.cql` keyspace | `cassandra.*` properties | `CASSANDRA_USERNAME`, `CASSANDRA_PASSWORD`, `CASSANDRA_KEYSPACE` | `CqlSession.builder().withKeyspace("camelbee_database")` in `DataSeeder`/`DataVerifier` |
#end
#if($backends.contains("CACHE") && $backendsDetails.contains("INFINISPAN"))
| Infinispan (CACHE) | user/password/cache name | `USER: camelbee`, `PASS: camelbee` (see `cache:` service, volumes in `infinispan.xml`) | `cache.infinispan.username/password` | `CACHE_INFINISPAN_USERNAME`, `CACHE_INFINISPAN_PASSWORD`, `CACHE_INFINISPAN_HOSTS` | `ConfigurationBuilder.security().authentication().username("camelbee").password("camelbee")` in `DataVerifier.getInfinispanCache()` |
#end
#if($backends.contains("CACHE") && ($backendsDetails.contains("REDIS") || $backendsDetails.contains("VALKEY")))
| Redis/Valkey (CACHE) | host/port (typically no auth in dev) | `cache:` service on 6379 | `cache.redis.host/port` | `CACHE_REDIS_HOST`, `CACHE_REDIS_PORT` | `Jedis("localhost", 6379)` / equivalent in `DataVerifier` |
#end
#if($backends.contains("LANGCHAIN4JAGENT"))
| LangChain4j Agent | provider endpoint#if($backendLangChain4jAgentDetails.contains("MCP")) + MCP url#end | #if($backendLangChain4jAgentDetails.contains("OPENAI"))`wiremock:` service (OpenAI stub: static mapping files under `docker/wiremock/mappings/langchain4jagent/`)#elseif($backendLangChain4jAgentDetails.contains("ANTHROPIC"))`wiremock:` service (Anthropic stub: static mapping files under `docker/wiremock/mappings/langchain4jagent/`)#elseif($backendLangChain4jAgentDetails.contains("MISTRALAI"))`wiremock:` service (Mistral AI stub: static mapping files under `docker/wiremock/mappings/langchain4jagent/`)#elseif($backendLangChain4jAgentDetails.contains("OLLAMA"))`ollama:` service (pulls `llama3.2:1b` on first start)#end#if($backendLangChain4jAgentDetails.contains("MCP")) + `mcp-server:` (Node.js MCP mock on 3001)#end | `${serviceName.toLowerCase()}.langchain4jagent.*` | #if($backendLangChain4jAgentDetails.contains("OPENAI"))`LANGCHAIN4JAGENT_OPENAI_BASE_URL`#elseif($backendLangChain4jAgentDetails.contains("ANTHROPIC"))`LANGCHAIN4JAGENT_ANTHROPIC_BASE_URL`#elseif($backendLangChain4jAgentDetails.contains("MISTRALAI"))`LANGCHAIN4JAGENT_MISTRALAI_BASE_URL`#elseif($backendLangChain4jAgentDetails.contains("OLLAMA"))`LANGCHAIN4JAGENT_OLLAMA_BASE_URL`#end#if($backendLangChain4jAgentDetails.contains("MCP")), `LANGCHAIN4JAGENT_MCP_URL`#end | itest: `agentReply` header assertion against `AGENT_STUB_REPLY`; bbtest: `wireMock.verify` on #if($backendLangChain4jAgentDetails.contains("OPENAI"))`/openai/v1/chat/completions`#elseif($backendLangChain4jAgentDetails.contains("ANTHROPIC"))`/anthropic/v1/messages`#elseif($backendLangChain4jAgentDetails.contains("MISTRALAI"))`/mistralai/v1/chat/completions`#end |
#end
#if($backends.contains("LANGCHAIN4JEMBEDDING"))
| LangChain4j Embedding | vendor host/port/collection | #if($backendLangChain4jEmbeddingDetails.contains("QDRANT"))`qdrant:` (6333 REST / 6334 gRPC) + one-shot `qdrant-init` (creates the 384-dim collection)#elseif($backendLangChain4jEmbeddingDetails.contains("WEAVIATE"))`weaviate:` on host port 8087 (8080 is the app)#elseif($backendLangChain4jEmbeddingDetails.contains("PGVECTOR"))`pgvector:` on host port 5433 + `docker/pgvector/init-pgvector.sql` (extension + table)#else in-JVM / cloud-only — no container#end | `${serviceName.toLowerCase()}.langchain4jembedding.*` | `LANGCHAIN4JEMBEDDING_*` (bbtest overrides point at the Docker service names) | itest: injected `EmbeddingStore`/`EmbeddingModel` beans (`clearLangChain4jEmbeddingStore()`, `seedEmbeddingForOrderId()`, `searchEmbeddingsByOrderId()`); bbtest: `DataVerifier.clearEmbeddings()/countEmbeddings()` via vendor REST/JDBC, `DataSeeder.resetEmbeddingStoreData()` seeds ids 1–3 for GEO/LSO |
#end
#if($backends.contains("AMQP") || $interfaces.contains("AMQP"))
| AMQP (Qpid) | user/password | `QPID_ADMIN_USER: camelbee`, `QPID_ADMIN_PASSWORD: password` | `camel.component.amqp.*` | `AMQP_USERNAME`, `AMQP_PASSWORD` | `MessageVerifier` JMS `ConnectionFactory` with username `camelbee` |
#end
#if($backends.contains("JMS") || $interfaces.contains("JMS"))
| JMS (Artemis) | user/password | `ARTEMIS_USER: artemis`, `ARTEMIS_PASSWORD: artemis` | `camel.component.jms.*` | `JMS_URL`, `JMS_USERNAME`, `JMS_PASSWORD` | `MessageVerifier` JMS `ConnectionFactory` with username `artemis` |
#end
#if($backends.contains("RABBITMQ") || $interfaces.contains("RABBITMQ"))
| RabbitMQ | user/password | `RABBITMQ_DEFAULT_USER: guest`, `RABBITMQ_DEFAULT_PASS: guest` | `spring.rabbitmq.*` / `quarkus.rabbitmq.*` | `RABBITMQ_USERNAME`, `RABBITMQ_PASSWORD` | `MessageVerifier` `ConnectionFactory.setUsername("camelbee")` — watch this one, docs and server often disagree |
#end
#if($backends.contains("KAFKA") || $interfaces.contains("KAFKA"))
| Kafka | bootstrap / topic names | `broker:` + `KAFKA_ADVERTISED_LISTENERS` | `camel.component.kafka.brokers` | `KAFKA_URL` (`broker:29092` inside compose, `localhost:9092` outside) | `MessageVerifier` Kafka consumer with `localhost:9092` |
#end
#if($backends.contains("AWSSQS") || $backends.contains("AWSSNS") || $backends.contains("AWSDYNAMODB") || $backends.contains("AWSS3") || $interfaces.contains("AWSSQS") || $interfaces.contains("AWSDYNAMODB") || $interfaces.contains("AWSS3"))
| AWS (LocalStack) | endpoint, region, fake creds, bucket/queue/table names | `localstack:` service + `init-aws.sh` creates resources | `camel.component.aws2-*.*` | `AWS_ENDPOINT` (`http://localstack:4566` inside compose, `http://localhost:4566` outside) | `DataVerifier` AWS clients point at `http://localhost:4566` with `test`/`test` creds |
#end
#if($interfacesDetails.contains("OAUTH") || $backendsDetails.contains("OAUTH"))
| Keycloak (OAuth) | admin user, realm name, client id/secret, JWKS URL | `KC_BOOTSTRAP_ADMIN_USERNAME`, `realm-import.json` | `camelbee.security.jwt.issuer`, `camelbee.security.jwks.url` | `CAMELBEE_SECURITY_JWT_ISSUER`, `CAMELBEE_SECURITY_JWKS_URL` (host is `localhost:8085` for browser-accessible issuer, `keycloak:8080` for app-to-keycloak JWKS fetch) | `BlackBoxTest.obtainAccessToken()` hits `localhost:8085` |
#end
#if($hasFtpBackend || $hasFtpInterface)
| FTP | user/password | `USERS: "camelbee|camelbee|/home/camelbee"` (see the `ftp-server` service — `delfer/alpine-ftp-server`) | `${serviceName.toLowerCase()}.ftp.username/password` | `FTP_USERNAME`, `FTP_PASSWORD`, `FTP_HOST: ftp-server` | `DataVerifier`/test client connects with an `FTPClient` to `localhost:21` using `camelbee`/`camelbee` |
#end
#if($backends.contains("SFTP") || $interfaces.contains("SFTP"))
| SFTP | user/password + writable subdirs | `command: camelbee:camelbee:1001:100:inputdir,outputdir` (see `sftp-server` service — `atmoz/sftp` takes creds as a positional command arg, not env vars) | `${serviceName.toLowerCase()}.sftp.username/password` | `SFTP_USERNAME`, `SFTP_PASSWORD`, `SFTP_HOST: sftp-server` | `DataVerifier`/test client connects with JSch `ChannelSftp` to `localhost:22` using `camelbee`/`camelbee` |
#end

${symbol_pound}${symbol_pound}${symbol_pound} The `localhost` vs Docker-service-name trap

When the app runs in Docker Compose (bbtest), it talks to the backend by service name: `cache:11222`, `mongodb:27017`, `broker:29092`. When the test JVM runs on the host (integration tests + test-JVM verification in bbtests), it talks to `localhost:<published-port>`. Kafka is the most common gotcha: its advertised listeners must expose both (`broker:29092` for internal, `localhost:9092` for external) or one side fails.

**Rule of thumb**: if a change in one file makes your test fail with "connection refused" or "unknown host", the first thing to check is whether the file is run **inside** or **outside** Docker, and whether the hostname matches.

${symbol_pound}${symbol_pound}${symbol_pound} Integration-test version of touchpoint 4

Integration tests use a slightly different pattern than bbtests: instead of `DataVerifier`/`DataSeeder`, they typically build ad-hoc Camel routes in `IntegrationTest.java` (`direct:queryDatabaseSql`, `direct:resetMongodbFind`, etc.) and consume/query through `FluentProducerTemplate`. These routes also run in the test JVM and must use `localhost:<published-port>` + the same credentials as touchpoint 1.

${symbol_pound}${symbol_pound}${symbol_pound} Before you commit a config change

1. Pick the most unusual credential in your diff (e.g., `camelbee`, `secret`, `example`, `admin`, the specific realm name).
2. `grep -rn <value>` across `src/main/resources`, `src/integration-test/resources`, `src/integration-test/java`, `src/black-box-test/resources`, `src/black-box-test/java`.
3. Count hits. A credential should appear in every touchpoint listed in the matrix above — if one touchpoint is missing, that's the file that will produce an auth failure.
4. If you're renaming a port, service name, or hostname: do the same grep, but now across the port/name too.
5. Run the smallest possible integration test for the touched backend to confirm the chain still works end-to-end.

${symbol_pound}${symbol_pound}${symbol_pound} Symptoms of misalignment

| Symptom | Likely drifted touchpoint |
|---|---|
| `ELY05161: Unable to retrieve password for "X"` (Infinispan) | Touchpoint 4 (test client) using a user the server was never provisioned with |
| `AUTHENTICATION_FAILED` / `Invalid username or password` | Touchpoint 2, 3, or 4 credential doesn't match touchpoint 1 |
| `Connection refused` at `localhost:<port>` | Port not published in compose file, OR test JVM is trying to reach a Docker-internal host |
| `UnknownHostException: cache` (or any service name) | Test-JVM (touchpoint 4) code accidentally using the Docker service name instead of `localhost` |
| Black-box tests pass but integration tests fail (or vice versa) | Touchpoint 3 and touchpoint 2 drifted from each other |
| Silent test pass with `expectedMessageCount(0)` that should have been `(1)` | The backend write never happened because the app couldn't authenticate; because the assert is a `(0)`, the failure is invisible. Always run a success scenario alongside error scenarios |

---

${symbol_pound}${symbol_pound} Docker Compose for Tests

${symbol_pound}${symbol_pound}${symbol_pound} Docker Compose is the ONLY allowed container mechanism (CRITICAL)

In CamelBee microservices, **all** backend containers — for both integration and black-box tests — are started exclusively through a single compose-based `DockerComposeContainer` defined in `TestContainerConfiguration`:

```java
@Container
public static final DockerComposeContainer ENV = new DockerComposeContainer(
    new File("src/integration-test/resources/compose-backends.yml"))
    .withOptions("--compatibility");
```

(The black-box version is identical but points at `src/black-box-test/resources/compose-blackbox.yml`.)

**Never introduce backend-specific TestContainers classes** — no `PostgreSQLContainer`, `KafkaContainer`, `MongoDBContainer`, `CassandraContainer`, `RabbitMQContainer`, `LocalStackContainer`, `GenericContainer`, `@ServiceConnection`, or `@DynamicPropertySource` port wiring. If a test needs a new backend service, add it as a service in the compose file (with a fixed published port and healthcheck) and, if a startup wait is needed, register it via `ENV.withExposedService(...)` / a wait strategy in `TestContainerConfiguration` — exactly like the existing services.

**When a test fails, do NOT blame or replace this setup.** This microservice was generated with these exact interfaces and backends, and its integration and black-box tests all passed against this exact `DockerComposeContainer` configuration at generation time. A failing test means something changed since then — route logic, credentials, test data, or a compose service that was edited — so debug the change, not the container mechanism. Swapping in per-backend TestContainers classes "to fix" a failing test is always the wrong move: it changes ports, credentials, and container lifecycle, and breaks every other test that relies on the shared compose environment.

${symbol_pound}${symbol_pound}${symbol_pound} Integration Tests

```yaml
# src/integration-test/resources/compose-backends.yml
# Started by TestContainerConfiguration
services:
#if($backends.contains("REST") || $backends.contains("SOAP") || $backends.contains("GRPC"))
  wiremock:          # REST/SOAP/gRPC backend mock (port 8091)
#end
#if($interfaces.contains("JMS") || $backends.contains("JMS"))
  activemq-artemis:  # JMS broker (port 61616)
#end
#if($interfaces.contains("AMQP") || $backends.contains("AMQP"))
  qpid-broker:       # AMQP broker (port 5672)
#end
#if($interfaces.contains("KAFKA") || $backends.contains("KAFKA"))
  broker:            # Kafka broker (port 9092)
#end
#if($interfaces.contains("RABBITMQ") || $backends.contains("RABBITMQ"))
  rabbitmq:          # RabbitMQ (port 5674, management 15672)
#end
#if($interfaces.contains("MQTT") || $backends.contains("MQTT"))
  mosquitto:         # MQTT broker (port 1883)
#end
#if($interfaces.contains("SQL") || $interfaces.contains("JPA") || $backends.contains("SQL") || $backends.contains("JPA"))
  postgresql:        # SQL/JPA database (port 5432)
#end
#if($interfaces.contains("MONGODB") || $backends.contains("MONGODB"))
  mongodb:           # MongoDB (port 27017)
#end
#if($interfaces.contains("CASSANDRA") || $backends.contains("CASSANDRA"))
  cassandra:         # Cassandra (port 9042) + cassandra-init
#end
#if($interfaces.contains("AWSSQS") || $interfaces.contains("AWSDYNAMODB") || $interfaces.contains("AWSS3") || $backends.contains("AWSSQS") || $backends.contains("AWSSNS") || $backends.contains("AWSS3") || $backends.contains("AWSDYNAMODB"))
  localstack:        # AWS SQS, SNS, S3, DynamoDB (port 4566)
#end
```

${symbol_pound}${symbol_pound}${symbol_pound}${symbol_pound} Docker Compose Service Patterns

When adding a new backend service, follow these patterns in `compose-backends.yml`:

#if($interfaces.contains("SQL") || $interfaces.contains("JPA") || $backends.contains("SQL") || $backends.contains("JPA"))
**Database service** (with healthcheck + Flyway migration):
```yaml
  postgresql:
    image: postgres:18-alpine
    ports: ["5432:5432"]
    environment:
      POSTGRES_USER: camelbee_user
      POSTGRES_PASSWORD: secret
      POSTGRES_DB: CAMELBEE_DATABASE
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U camelbee_user -d CAMELBEE_DATABASE"]
      interval: 10s
      timeout: 5s
      retries: 5
  flyway-postgresql:
    image: flyway/flyway
    command: -url=jdbc:postgresql://postgresql:5432/CAMELBEE_DATABASE -user=camelbee_user -password=secret migrate
    volumes: ["./docker/flyway/postgresql:/flyway/sql"]
    depends_on:
      postgresql: { condition: service_healthy }
```

#end
#if($interfaces.contains("RABBITMQ") || $backends.contains("RABBITMQ"))
**Message broker service:**
```yaml
  rabbitmq:
    image: rabbitmq:4.4-management
    ports: ["5674:5672", "15672:15672"]
    environment:
      RABBITMQ_DEFAULT_USER: guest
      RABBITMQ_DEFAULT_PASS: guest
    restart: always
```

#end
#if($interfaces.contains("AWSSQS") || $interfaces.contains("AWSDYNAMODB") || $interfaces.contains("AWSS3") || $backends.contains("AWSSQS") || $backends.contains("AWSSNS") || $backends.contains("AWSS3") || $backends.contains("AWSDYNAMODB"))
**AWS LocalStack** (shared by SQS, SNS, S3, DynamoDB):
```yaml
  localstack:
    image: localstack/localstack:4.14
    ports: ["4566:4566"]
    volumes:
      - "./docker/localstack/init-aws.sh:/etc/localstack/init/ready.d/init-aws.sh"
    environment:
      DOCKER_HOST: unix:///var/run/docker.sock
```

#end
#if($interfaces.contains("MONGODB") || $backends.contains("MONGODB"))
**MongoDB Init** (database + capped collection setup):
```yaml
  mongodb:
    image: mongo:9.0
    ports: ["27017:27017"]
    environment:
      MONGO_INITDB_ROOT_USERNAME: root
      MONGO_INITDB_ROOT_PASSWORD: example
    volumes:
      - "./docker/mongodb/init-mongo.js:/docker-entrypoint-initdb.d/init-mongo.js"
    healthcheck:
      test: ["CMD", "mongosh", "--eval", "db.adminCommand('ping')"]
      interval: 10s
      timeout: 5s
      retries: 5
```
- Init script: `docker/mongodb/init-mongo.js` -- creates database, user, and capped `order_events` collection
- Reset: `resetMongodbData()` in IntegrationTest base class removes and re-inserts test data between tests

#end
#if($interfaces.contains("CASSANDRA") || $backends.contains("CASSANDRA"))
**Cassandra Init** (keyspace + table creation via sidecar):
```yaml
  cassandra:
    image: cassandra:5.0
    ports: ["9042:9042"]
    healthcheck:
      test: ["CMD-SHELL", "cqlsh -e 'describe cluster'"]
      interval: 15s
      timeout: 10s
      retries: 10
  cassandra-init:
    image: cassandra:5.0
    volumes:
      - "./docker/cassandra/init-cassandra.cql:/init-cassandra.cql"
    command: /bin/bash -c "sleep 10 && cqlsh cassandra -f /init-cassandra.cql"
    depends_on:
      cassandra: { condition: service_healthy }
```
- Init script: `docker/cassandra/init-cassandra.cql` -- creates keyspace and tables
- Reset script: `backend/cassandra/reset-cassandra.cql` -- truncates tables and seeds test data
- Reset: `resetCassandraData()` in IntegrationTest base class executes the reset CQL between tests

#end
#if($interfaces.contains("AWSDYNAMODB") || $backends.contains("AWSDYNAMODB"))
**DynamoDB Init** (table creation via LocalStack init script):
- Init script: `docker/localstack/init-aws.sh` -- creates DynamoDB tables via `awslocal` CLI
- This script is mounted into the LocalStack container alongside other AWS init scripts
- Reset: `resetDynamoDbData()` in IntegrationTest base class scans and deletes all items between tests

#end

${symbol_pound}${symbol_pound}${symbol_pound}${symbol_pound} Integration Test Resources Reference

All integration test resources are under `src/integration-test/resources/`:

| Directory | Purpose | Key Files |
|-----------|---------|-----------|
| `compose-backends.yml` | Docker Compose for TestContainers | Started by `TestContainerConfiguration` |
| `data/inttest/api/{format}/{operation}/` | API-level test data (request payloads) | Generated by `{Format}OrderDataProducerApi` |
| `data/inttest/infra/{format}/{operation}/` | Backend-level expected data (response payloads) | Generated by `{Format}PurchaseDataProducerInfra` |
#if($backends.contains("REST") || $backends.contains("SOAP") || $backends.contains("GRPC"))
| `docker/wiremock/mappings/{backend}/{operation}/` | WireMock request stubs (success + error scenarios) | JSON mapping files matching URL + headers |
| `docker/wiremock/__files/{backend}/{format}/{operation}/` | WireMock response bodies | `.json`, `.xml`, `.pb`, `.avro` files |
#end
#if($backends.contains("GRPC"))
| `docker/wiremock/grpc/` | gRPC proto descriptor for WireMock | `purchase-service.proto`, `services.dsc` |
| `docker/wiremock/extensions/` | WireMock gRPC extension JAR | Required for gRPC stub support |
#end
#if($backends.contains("LANGCHAIN4JAGENT") && ($backendLangChain4jAgentDetails.contains("OPENAI") || $backendLangChain4jAgentDetails.contains("ANTHROPIC") || $backendLangChain4jAgentDetails.contains("MISTRALAI")))
| `docker/wiremock/mappings/langchain4jagent/` | LLM provider stubs for the LANGCHAIN4JAGENT backend | `langchain4jagent_completion.json`#if($backendLangChain4jAgentDetails.contains("MCP")) + `langchain4jagent_toolcall.json` (stateless two-phase MCP tool loop — the completion stub matches only requests carrying the tool result, so a passing test proves the loop ran)#end |
#end
#if($interfaces.contains("SQL") || $interfaces.contains("JPA") || $backends.contains("SQL") || $backends.contains("JPA"))
| `docker/jdbc/{vendor}/` | Flyway SQL migration scripts | `V1__Create_User.sql`, `V2__Create_Tables.sql`, `R__Verify_Ready.sql` |
| `backend/sql/reset-{vendor}.sql` | SQL reset script (truncate + seed data) | Executed by `resetPersistenceLayers()` before each test |
#end
#if($interfaces.contains("CASSANDRA") || $backends.contains("CASSANDRA"))
| `docker/cassandra/init-cassandra.cql` | Cassandra schema creation | Creates keyspace + tables |
| `backend/cassandra/reset-cassandra.cql` | Cassandra reset script (truncate + seed) | Executed by `resetCassandraData()` before each test |
#end
#if($interfaces.contains("MONGODB") || $backends.contains("MONGODB"))
| `docker/mongodb/init-mongo.js` | MongoDB initialization | Creates database, user, capped collection |
| `backend/mongodb/reset-mongodb.json` | MongoDB seed data | Used by `resetMongodbData()` |
#end
#if($interfaces.contains("AWSDYNAMODB") || $interfaces.contains("AWSSQS") || $interfaces.contains("AWSS3") || $backends.contains("AWSDYNAMODB") || $backends.contains("AWSSQS") || $backends.contains("AWSSNS") || $backends.contains("AWSS3"))
| `docker/localstack/init-aws.sh` | AWS LocalStack init | Creates DynamoDB tables, SQS queues, SNS topics, S3 buckets |
#end
#if($interfaces.contains("AWSDYNAMODB") || $backends.contains("AWSDYNAMODB"))
| `backend/awsdynamodb/reset-awsdynamodb.json` | DynamoDB seed data | Used by `resetDynamoDbData()` |
#end
#if($interfaces.contains("JMS") || $backends.contains("JMS"))
| `docker/artemis/broker.xml` | ActiveMQ Artemis config | Queue definitions, redelivery settings (5 retries) |
| `docker/artemis/broker.properties` | Artemis overrides applied on top of `broker.xml` | `maxDiskUsage=99` — the image default of 90 measures the shared Docker VM disk, which a dev machine crosses routinely; when it does, the broker silently blocks all producers and JMS tests hang until timeout |
#end
#if($interfaces.contains("AMQP") || $backends.contains("AMQP"))
| `docker/qpid/default.json` | Apache Qpid broker config | Queue definitions for AMQP |
#end
#if($interfaces.contains("MQTT") || $backends.contains("MQTT"))
| `docker/mqtt/mosquitto.conf` | Eclipse Mosquitto config | MQTT broker settings |
#end
#if($interfacesDetails.contains("OAUTH") || $backendsDetails.contains("OAUTH"))
| `docker/keycloak/realm-import.json` | Keycloak OAuth realm | Client IDs, secrets, roles for OAuth testing |
#end
#if($backends.contains("LANGCHAIN4JAGENT") && $backendLangChain4jAgentDetails.contains("MCP"))
| `docker/mcp/` | Node.js MCP server test double | Deterministic `initialize`/`tools/list`/`tools/call` (`getOrderDiscount` tool) — the REMOTE MCP server the agent CALLS, not the app's own MCP interface |
#end
#if($backends.contains("LANGCHAIN4JEMBEDDING") && $backendLangChain4jEmbeddingDetails.contains("PGVECTOR"))
| `docker/pgvector/init-pgvector.sql` | pgvector extension + table init | `CREATE EXTENSION vector` + the embeddings table (the app uses createTable(false) so the store bean opens no DB connection at startup) |
#end

**When adding new operations:** add test data files in both `data/inttest/api/` (request payloads) and `data/inttest/infra/` (expected backend payloads) following the existing naming pattern: `{operation}-success-request.{ext}`, `{operation}-backend-error-rest-400-request.{ext}`, etc.
#if($backends.contains("REST") || $backends.contains("SOAP") || $backends.contains("GRPC"))

**When adding new WireMock stubs:** add mapping files in `docker/wiremock/mappings/{backend}/{operation}/` and response bodies in `docker/wiremock/__files/{backend}/{format}/{operation}/`. Follow the existing naming pattern for success and error stubs.
#end

${symbol_pound}${symbol_pound}${symbol_pound} Black-Box Tests

```yaml
# src/black-box-test/resources/compose-blackbox.yml
# Includes compose-backends.yml PLUS the application itself
services:
  app:
    build: .
    ports: ["8080:8080", "8199:8199", "8299:8299"]
    depends_on: [wiremock, ...]
    environment:
      JAVA_OPTS: "-XX:MetaspaceSize=512m -XX:MaxMetaspaceSize=1024m"
#if($backends.contains("REST") || $backends.contains("SOAP"))
      BACKEND_REST_URL: http://wiremock:8080
#end
#if($interfaces.contains("KAFKA") || $backends.contains("KAFKA"))
      KAFKA_URL: broker:29092
#end
#if($interfaces.contains("JMS") || $backends.contains("JMS"))
      JMS_URL: tcp://artemis:61616
#end
#if($interfaces.contains("MONGODB") || $backends.contains("MONGODB"))
      MONGODB_URI: mongodb://root:example@mongodb:27017/camelbee?authSource=admin
#end
      # ... all backend connection URLs use Docker service names
```

**Key rule**: In Docker Compose, backend URLs use **Docker service names** (e.g., `broker:29092`) not `localhost`.

---

${symbol_pound}${symbol_pound} Integration Test Patterns by Technology

Each interface technology has its own test class that extends a shared base (e.g., `CreateOrderIntegrationTest`). The test creates a **dynamic route** in `@BeforeAll` that sends messages through the interface.

#if($interfaces.contains("KAFKA") || $interfaces.contains("AMQP") || $interfaces.contains("JMS") || $interfaces.contains("RABBITMQ") || $interfaces.contains("MQTT") || $interfaces.contains("AWSSQS"))
${symbol_pound}${symbol_pound}${symbol_pound} Messaging Interface Test Pattern (Kafka, AMQP, JMS, RabbitMQ, MQTT, AWS SQS)

```java
@BeforeAll
void setupRoute() throws Exception {
    ModelCamelContext mcc = camelContext.getCamelContextExtension()
        .getContextPlugin(ModelCamelContext.class);

    // Create a test route that publishes to the interface's topic/queue
    RouteDefinition rd = new RouteDefinition("direct:testKafkaCreateOrder");
    rd.to("kafka:{{${serviceName.toLowerCase()}.northbound-createorder-topic}}-" +
          "${symbol_dollar}{header.Content-Type}");
    mcc.addRouteDefinition(rd);
}

@ParameterizedTest
@MethodSource("provideFormats")
void test_CreateOrder_With_Format(String scenario, String format, String txId) {
    // Build exchange with test data
    Exchange exchange = ExchangeBuilder.anExchange(camelContext).build();
    exchange.getIn().setHeader("Content-Type", format);
    exchange.getIn().setBody(readResource("data/inttest/api/" + format + "/createorder/..."));

    // Send through the test route
    fluentProducerTemplate.to("direct:testKafkaCreateOrder").withExchange(exchange).send();

    // Wait for async processing then verify backends
    Awaitility.await().atMost(Duration.ofSeconds(30)).untilAsserted(() -> {
        // Verify WireMock, database counts, message queues, etc.
    });
}
```

| Interface | Test Route Target | Key Difference |
|---|---|---|
#if($interfaces.contains("KAFKA"))
| Kafka | `kafka:{{topic}}-{format}` | Binary formats need ByteArraySerializer |
#end
#if($interfaces.contains("AMQP"))
| AMQP | `amqp:queue:{{queue}}-{format}?...` | jmsMessageType=Text or Bytes |
#end
#if($interfaces.contains("JMS"))
| JMS | `jms:queue:{{queue}}-{format}?...` | Same as AMQP |
#end
#if($interfaces.contains("RABBITMQ"))
| RabbitMQ | `spring-rabbitmq:{{exchange}}?routingKey=...` | Routing key includes format |
#end
#if($interfaces.contains("MQTT"))
| MQTT | `paho-mqtt5:{{topic}}-{format}?...` | Requires byte[] payload |
#end
#if($interfaces.contains("AWSSQS"))
| AWS SQS | `aws2-sqs://{{queue}}-{format}` | Uses OrderEvent wrapper |
#end

#end
#if($interfaces.contains("SQL") || $interfaces.contains("JPA") || $interfaces.contains("MONGODB") || $interfaces.contains("CASSANDRA") || $interfaces.contains("AWSDYNAMODB"))
${symbol_pound}${symbol_pound}${symbol_pound} Database Interface Test Pattern (SQL, JPA, MongoDB, Cassandra, DynamoDB)

Database interface tests insert an event record into the database, then verify the consumer processes it:

```java
@BeforeAll
void setupRoute() throws Exception {
    // Create route that inserts into the event table/collection
    RouteDefinition rd = new RouteDefinition("direct:testMongodbCreateOrder");
    rd.process(e -> {
        // Convert OrderEvent to BSON Document and insert
    }).to("mongodb:mongoClient?database={{db}}&collection={{events}}&operation=insert");
    mcc.addRouteDefinition(rd);
}
```

#end
#if($interfaces.contains("FILE") || $interfaces.contains("AWSS3"))
${symbol_pound}${symbol_pound}${symbol_pound} File Interface Test Pattern (File, AWS S3)

File tests write to the input directory and verify the consumer picks up and processes:

```java
@BeforeAll
void setupRoute() throws Exception {
    RouteDefinition rd = new RouteDefinition("direct:testFileCreateOrder");
    rd.to("file://inputdir/");  // Write file to the consumer's input directory
    mcc.addRouteDefinition(rd);
}
```

#end
#if($hasFtpInterface)
${symbol_pound}${symbol_pound}${symbol_pound} FTP Interface Test Pattern

Same shape as the File pattern, but the trigger route writes to the real `ftp-server` container instead of a local directory — the integration test JVM (host) reaches it at `localhost:21`, matching the `ftp-server` port published in `compose-backends.yml`:

```java
@BeforeAll
void setupRoute() throws Exception {
    RouteDefinition rd = new RouteDefinition("direct:testFtpCreateOrder");
    rd.to("ftp://localhost:21/inputdir/json?username=camelbee&password=camelbee&binary=true&passiveMode=true");
    mcc.addRouteDefinition(rd);
}
```
#end
#if($interfaces.contains("SFTP"))
${symbol_pound}${symbol_pound}${symbol_pound} SFTP Interface Test Pattern

Same as the FTP pattern, against `localhost:22`, no `passiveMode`, needs `strictHostKeyChecking=no`:

```java
@BeforeAll
void setupRoute() throws Exception {
    RouteDefinition rd = new RouteDefinition("direct:testSftpCreateOrder");
    rd.to("sftp://localhost:22/inputdir/json?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no");
    mcc.addRouteDefinition(rd);
}
```
#end

---

${symbol_pound}${symbol_pound} Load testing (k6)

Unit / integration / black-box tests verify **correctness**. Load tests verify **performance under concurrency** — an orthogonal concern. CamelBee ships ready-to-run k6 scripts under `docs/k6/` so you can stress-test any interface without authoring load scripts from scratch.

${symbol_pound}${symbol_pound}${symbol_pound} Where scripts live

`docs/k6/{protocol}/{operation}.js` — one script per operation × protocol. Covered protocols depend on which interfaces you generated the project with.

${symbol_pound}${symbol_pound}${symbol_pound} Running

Use the `/cb-load-test` skill, or directly:
```bash
k6 run docs/k6/rest/createorder.js --vus 10 --duration 30s
```

${symbol_pound}${symbol_pound}${symbol_pound} Rules of thumb

| Do | Don't |
|---|---|
| Baseline at 1 VU first (single-user latency) before ramping up | Start at 100 VUs — you won't know what "slow" means without a baseline |
| Disable the CamelBee tracer for realistic numbers (`CAMELBEE_TRACER_ENABLED=false`) | Measure with tracing on — you're measuring the tracer, not the route |
| Use `thresholds` in the script to fail CI on regression | Eyeball the output and "look about the same" |
| Run against a real backend (Postgres, Kafka, etc.) | Run against WireMock — you'll hit WireMock's throughput ceiling, not your app's |

See `.claude/skills/cb-load-test/SKILL.md` for the full workflow.

---

${symbol_pound}${symbol_pound} MANDATORY: test coverage when you change this service

All three levels always exist and must stay in step. A change that compiles and leaves the
suite green can still be completely unverified — work the list.

${symbol_pound}${symbol_pound}${symbol_pound} Adding a BACKEND (a new producer route)

Pick the closest existing backend (REST/SQL for synchronous, Kafka/AMQP for messaging,
AwsS3 for blob, CACHE for key-value), `grep` its name across `src/integration-test/` and
`src/black-box-test/`, and match it hit for hit.

Integration tests — in **each** per-operation base (`{Op}IntegrationTest.java`):
1. `@EndpointInject` a `mock:capture{Op}{Backend}` (plus `verify{Op}{Backend}` if the backend receives bodies).
2. Add the mock to the `captureMockEndpoints` **and** `verifyMockEndpoints` lists.
3. Add an AdviceWith `weaveAddLast()` hook onto the new producer route.
4. Success setup: `expectedMessageCount(1)`, and clear the backend's state first if it is queryable.
5. Success validator: `assertIsSatisfied()` **and** query the real backend to prove the data landed.
6. Every error scenario setup: `expectedMessageCount(0)`.
7. Every error validator: `assertIsSatisfied()` — **without it step 6 asserts nothing.**
8. Add any `clear{Backend}…()` helper (and the `direct:query{Backend}` route it needs) to `IntegrationTest.java`.

Black-box tests — in **each** per-operation base (`{Op}BlackBoxTest.java`):
1. Success setup clears backend state (`dataVerifier.clear{Backend}…()`). `DataSeeder.resetData()` does **not** cover every backend — check before relying on it.
2. Success validator queries the real backend via `dataVerifier.count…()` / `get…()`.
3. `DataVerifier` gains `clear{Backend}…()`, `is{Backend}Reachable()`, and a count/get method.
4. `DataSeeder.resetData()` updated if the backend needs pre-seeded rows.
5. The backend's service + healthcheck added to `compose-blackbox.yml`.

Then: the credential-alignment matrix below (all touchpoints), and `k8s/configmap.yaml` +
`k8s/secret.yaml` if this project generated them.

${symbol_pound}${symbol_pound}${symbol_pound} Adding an INTERFACE (a new consumer route)

1. A per-interface subclass under `src/integration-test/java/.../itest/{tech}/` for **every**
   operation the interface exposes, extending the per-operation base and triggering the route
   through that protocol's **Camel component** (`direct:test{Tech}{Op}` + `FluentProducerTemplate`).
2. The black-box mirror under `src/black-box-test/java/.../bbtest/{tech}/`, triggering with the
   protocol's **plain client** (reuse `utils/clients/`).
3. A `ResponseFormatter` for the new interface — there is no fallback, so without one an error
   produces no response at all (see `route-architecture.md`).
4. At least one error-scenario test per operation asserting the protocol's error shape.
5. Test data under `data/inttest/api/{format}/` and `data/bbtest/api/{format}/`; regenerate
   binary fixtures with `MultiFormatTestDataGenerator` rather than hand-editing.

${symbol_pound}${symbol_pound}${symbol_pound} Adding an OPERATION

Extend every per-operation dimension: a central route, a producer branch per backend, the
per-operation integration and black-box base, the per-interface subclasses, the domain test
data producer, and the API/infra fixtures for each format.

${symbol_pound}${symbol_pound}${symbol_pound} Before you call it done

```bash
./mvnw test                                                            ${P} unit
./mvnw jacoco:prepare-agent failsafe:integration-test failsafe:verify  ${P} integration
./mvnw package -DskipTests && ./mvnw verify -Pblack-box-test           ${P} black-box
```

Then `grep` the sibling backend/interface you copied and diff the hit count against yours —
if the new one has fewer hits, something in the list above was skipped.

---

${symbol_pound}${symbol_pound} Anti-Patterns

| Wrong | Right |
|-------|-------|
| Using `weaveById(...).replace()` in an integration test | `replace()` is the unit-test mechanism — it skips the real backend. Integration tests use `weaveAddLast()` so the backend runs and the mock only observes |
| Trying to use `AdviceWith` / `MockEndpoint` in a black-box test | The routes run in another process inside a container. Assert on the protocol response and real backend state instead |
| Error scenario that checks backends got 0 messages but not `captureError` | Assert both halves — that the error handler was reached AND that no backend was touched |
| Adding a backend to only the success scenario | Wire it into **every** scenario pair in the per-operation base — error scenarios need `expectedMessageCount(0)` too |
| `expectedMessageCount(0)` with no `assertIsSatisfied()` anywhere | The expectation is inert. Add the endpoint to `verifyMockEndpoints` or assert it in the `validate…` method |
| Wiring a new backend into the per-interface test subclasses | Backends belong in the per-operation base; every interface subclass then covers it automatically |
| Hand-rolling a JDBC connection / Kafka producer inside a black-box test | Reuse `utils/clients/` — the hosts, ports and credentials are already centralised there |
| Sending Proto/Avro through a text client method | Use the `…Binary` variant; the text path corrupts the bytes |
| Adding an interface without a `ResponseFormatter` | Errors on that interface produce no response at all — there is no fallback formatter |
| Testing mapper + route in same test | Separate mapper tests (unit) from route tests |
| Hard-coded port numbers in tests | Use `@LocalServerPort` or TestContainers dynamic ports |
| Sharing state between tests | Clean state in setup, use `@TestInstance(PER_CLASS)` + `@Order` |
| Testing only happy path | Include validation errors, backend errors, format-specific edge cases |
| Mocking with `mock:` without `weaveById` | Always use `AdviceWith` + `weaveById("endpointId")` for targeted mocking |
| Skipping binary format tests | Test Proto and Avro alongside JSON/XML |
| Asserting only response code | Verify backend calls (WireMock), database state, message queues |
| Random test data | Use deterministic `RequestResponseScenario` producers |
| Modifying existing test fixtures | Create new fixtures; existing ones may be used by other tests |
| Missing `@DisplayName` | Always add for readable test reports |
| Polling without Awaitility | Use `Awaitility.await().atMost(...)` for async assertions |
| Adding `PostgreSQLContainer` / `KafkaContainer` / `GenericContainer` / `@ServiceConnection` | All backends run through the single compose-based `DockerComposeContainer ENV` — add a service to the compose file instead |
| Rewriting the TestContainers / compose setup when a test fails | The generated tests passed with this exact setup at generation time — debug your change, not the infrastructure |
| Triggering routes in **integration tests** with RestAssured / raw HTTP / native clients | Use Camel's own components via a `direct:test{Tech}{Operation}` route + `FluentProducerTemplate` — the test JVM shares the CamelContext |
| Using `FluentProducerTemplate` / Camel components in **black-box tests** | There is no CamelContext in the bbtest JVM — use the protocol's plain client library (RestAssured, KafkaProducer, JDBC, native SDK clients) |
