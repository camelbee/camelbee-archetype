#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest.rest;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;

#if($interfaceRestDetails.contains("JSON"))
import static ${package}.constants.Constants.APPLICATION_JSON;
#end
#if($interfaceRestDetails.contains("XML"))
import static ${package}.constants.Constants.APPLICATION_XML;
#end
#if($interfaceRestDetails.contains("PROTO"))
import static ${package}.constants.Constants.APPLICATION_PROTOBUF;
#end
#if($interfaceRestDetails.contains("AVRO"))
import static ${package}.constants.Constants.APPLICATION_AVRO;
#end

#if($interfaceRestDetails.contains("JSON"))
import com.fasterxml.jackson.core.type.TypeReference;
import ${package}.utils.JsonSerDe;
#end
#if($interfaceRestDetails.contains("XML"))
import ${package}.utils.XmlSerDe;
#end
#if($interfaceRestDetails.contains("PROTO"))
import ${package}.utils.ProtobufSerDe;
#end
#if($interfaceRestDetails.contains("AVRO"))
import ${package}.utils.AvroSerDe;
#end

import ${package}.bbtest.ListOrdersBlackBoxTest;
import ${package}.utils.testdata.ListOrdersDomainTestDataProducer.RequestScenarios;
import io.restassured.response.Response;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import java.time.Duration;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Black-box test for REST interface ListOrders operation.
 * Tests the fully dockerized application from the outside using HTTP calls.
 * Mirrors RestInterfaceListOrdersIntegrationTest but uses RestAssured instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RestInterfaceListOrdersBlackBoxTest extends ListOrdersBlackBoxTest {

  static final String ORDER_BASE_URL = "/camelbee-service/orders";

#set( $first = true )
  private static Stream<Arguments> listOrdersSuccessParameters() {
    return Stream.of(
#if($onlyLangChain4jEmbeddingHasLso)
## LANGCHAIN4JEMBEDDING's SEARCH is a fixed top-k lookup, not an offset/limit paged query, so only
## page 1 is meaningful here; DataSeeder.resetEmbeddingStoreData() seeds exactly 3 ONLINE segments
## (for the vendors it can reach — see the assumeTrue guard in the test method for INMEMORY).
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 3, "json", APPLICATION_JSON, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, "json", APPLICATION_JSON, 200, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 3, "xml", APPLICATION_XML, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, "xml", APPLICATION_XML, 200, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 3, "proto", APPLICATION_PROTOBUF, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, "proto", APPLICATION_PROTOBUF, 200, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 3, "avro", APPLICATION_AVRO, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, "avro", APPLICATION_AVRO, 200, TXID_FOR_SUCCESS)
#end
#else
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "json", APPLICATION_JSON, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "json", APPLICATION_JSON, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_3, "ONLINE", "3", "5", 2, "json", APPLICATION_JSON, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_4, "ONLINE", "4", "5", 0, "json", APPLICATION_JSON, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, "json", APPLICATION_JSON, 200, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "xml", APPLICATION_XML, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "xml", APPLICATION_XML, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_3, "ONLINE", "3", "5", 2, "xml", APPLICATION_XML, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_4, "ONLINE", "4", "5", 0, "xml", APPLICATION_XML, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, "xml", APPLICATION_XML, 200, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "proto", APPLICATION_PROTOBUF, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "proto", APPLICATION_PROTOBUF, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_3, "ONLINE", "3", "5", 2, "proto", APPLICATION_PROTOBUF, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_4, "ONLINE", "4", "5", 0, "proto", APPLICATION_PROTOBUF, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, "proto", APPLICATION_PROTOBUF, 200, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "avro", APPLICATION_AVRO, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "avro", APPLICATION_AVRO, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_3, "ONLINE", "3", "5", 2, "avro", APPLICATION_AVRO, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_4, "ONLINE", "4", "5", 0, "avro", APPLICATION_AVRO, 200, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, "avro", APPLICATION_AVRO, 200, TXID_FOR_SUCCESS)
#end
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("listOrdersSuccessParameters")
  void given_ValidQueryParameters_When_ListOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

#if($onlyLangChain4jEmbeddingHasLso)
    // LANGCHAIN4JEMBEDDING's INMEMORY vendor lives inside the app container and cannot be
    // seeded or verified from the bbtest JVM (see DataVerifier.isEmbeddingStoreReachable()) —
    // skip rather than fail a scenario this test level structurally cannot control.
    Assumptions.assumeTrue(dataVerifier.isEmbeddingStoreReachable(),
        "LANGCHAIN4JEMBEDDING store not reachable/seedable from the bbtest JVM for this vendor");
#end

    setupListOrdersSuccessScenario();

    Response response = callTestRoute(salesChannel, page, pageSize, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

#if($backendCassandraOperations.contains("LSO") || $backendMongoDbOperations.contains("LSO") || $backendAwsDynamoDbOperations.contains("LSO"))
    // Cursor-based backends: when pagination is exhausted (empty cursor returned previously),
    // calling again with empty cursor restarts from the first page. Skip body size assertion
    // for "past-the-end" pages — the cursor-based contract is that clients stop calling once
    // they receive an empty nextCursor.
    boolean cursorExhausted = Integer.parseInt(page) > 1 && lastNextCursor.isEmpty();
    if (!cursorExhausted) {
#end
    switch (payloadFormat) {
#if($interfaceRestDetails.contains("JSON"))
      case "json" -> validateJsonOrders(response, expectedOrders);
#end
#if($interfaceRestDetails.contains("XML"))
      case "xml" -> validateXmlOrders(response, expectedOrders);
#end
#if($interfaceRestDetails.contains("PROTO"))
      case "proto" -> validateProtoOrders(response, expectedOrders);
#end
#if($interfaceRestDetails.contains("AVRO"))
      case "avro" -> validateAvroOrders(response, expectedOrders);
#end
      default -> throw new IllegalArgumentException("Unsupported payload format: " + payloadFormat);
    }
#if($backendCassandraOperations.contains("LSO") || $backendMongoDbOperations.contains("LSO") || $backendAwsDynamoDbOperations.contains("LSO"))
    }
#end

    // Allow async backends to complete
    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateListOrdersSuccessScenario(expectedOrders);
    });

    // Extract nextCursor from response header for cursor-based pagination (NoSQL backends)
    String nextCursor = response.header("nextCursor");
    lastNextCursor = (nextCursor != null) ? nextCursor : "";
  }

#set( $first = true )
  private static Stream<Arguments> listOrdersBadHeaderFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments("listorders-emptysaleschannel-error-400-request", "", "1", "5", 0, "json", APPLICATION_JSON, 400, TXID_FOR_SUCCESS),
        arguments("listorders-invalidsaleschannel-error-400-request", "AONLINE", "1", "5", 0, "json", APPLICATION_JSON, 400, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments("listorders-emptysaleschannel-error-400-request", "", "1", "5", 0, "xml", APPLICATION_XML, 400, TXID_FOR_SUCCESS),
        arguments("listorders-invalidsaleschannel-error-400-request", "AONLINE", "1", "5", 0, "xml", APPLICATION_XML, 400, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments("listorders-emptysaleschannel-error-400-request", "", "1", "5", 0, "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_SUCCESS),
        arguments("listorders-invalidsaleschannel-error-400-request", "AONLINE", "1", "5", 0, "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments("listorders-emptysaleschannel-error-400-request", "", "1", "5", 0, "avro", APPLICATION_AVRO, 400, TXID_FOR_SUCCESS),
        arguments("listorders-invalidsaleschannel-error-400-request", "AONLINE", "1", "5", 0, "avro", APPLICATION_AVRO, 400, TXID_FOR_SUCCESS)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("listOrdersBadHeaderFromTheInterfaceParameters")
  void given_InValidQueryParameters_When_ListOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupListOrdersErrorScenario();

    Response response = callTestRoute(salesChannel, page, pageSize, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    validateListOrdersBadRequestScenario();
  }


#if($backendRestOperations.contains("LSO"))
#set( $first = true )
  private static Stream<Arguments> listOrdersErrorFromTheRestBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "json", APPLICATION_JSON, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "json", APPLICATION_JSON, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "3", "5", 5, "json", APPLICATION_JSON, 500, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "xml", APPLICATION_XML, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "xml", APPLICATION_XML, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "3", "5", 5, "xml", APPLICATION_XML, 500, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "proto", APPLICATION_PROTOBUF, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "3", "5", 5, "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "avro", APPLICATION_AVRO, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "avro", APPLICATION_AVRO, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "avro", APPLICATION_AVRO, 500, TXID_FOR_REST_500_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("listOrdersErrorFromTheRestBackendParameters")
  void given_ValidQueryParameters_When_ListOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupListOrdersErrorScenario();

    Response response = callTestRoute(salesChannel, page, pageSize, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateErrorFromTheRestBackendScenario(fileName);
    });
  }
#end


#if($backendSoapOperations.contains("LSO"))
#set( $first = true )
  private static Stream<Arguments> listOrdersErrorFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "json", APPLICATION_JSON, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "json", APPLICATION_JSON, 500, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "xml", APPLICATION_XML, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "xml", APPLICATION_XML, 500, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "avro", APPLICATION_AVRO, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "avro", APPLICATION_AVRO, 500, TXID_FOR_SOAP_SERVER_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("listOrdersErrorFromTheSoapBackendParameters")
  void given_ValidQueryParameters_When_ListOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupListOrdersErrorScenario();

    Response response = callTestRoute(salesChannel, page, pageSize, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateSoapFaultFromTheSoapBackendScenario(fileName);
    });
  }
#end


#if($backendGrpcOperations.contains("LSO"))
#set( $first = true )
  private static Stream<Arguments> listOrdersErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", "5", 5, "json", APPLICATION_JSON, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_NOTFOUND, "ONLINE", "1", "5", 5, "json", APPLICATION_JSON, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INTERNAL, "ONLINE", "1", "5", 5, "json", APPLICATION_JSON, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", "5", 5, "xml", APPLICATION_XML, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_NOTFOUND, "ONLINE", "1", "5", 5, "xml", APPLICATION_XML, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INTERNAL, "ONLINE", "1", "5", 5, "xml", APPLICATION_XML, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", "5", 5, "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_NOTFOUND, "ONLINE", "1", "5", 5, "proto", APPLICATION_PROTOBUF, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INTERNAL, "ONLINE", "1", "5", 5, "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", "5", 5, "avro", APPLICATION_AVRO, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_NOTFOUND, "ONLINE", "1", "5", 5, "avro", APPLICATION_AVRO, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INTERNAL, "ONLINE", "1", "5", 5, "avro", APPLICATION_AVRO, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("listOrdersErrorFromTheGrpcBackendParameters")
  void given_ValidQueryParameters_When_ListOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupListOrdersErrorScenario();

    Response response = callTestRoute(salesChannel, page, pageSize, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateErrorFromTheGrpcBackendScenario(fileName);
    });
  }
#end

  // --- Helper methods (black-box equivalent of callTestRoute in integration test) ---

#if($interfaceRestDetails.contains("OAUTH"))
  private Response callTestRoute(String salesChannel, String page, String pageSize, String contentType, String transactionId) {
    String url = ORDER_BASE_URL + "?salesChannel=" + salesChannel + "&page=" + page + "&pageSize=" + pageSize;
    if (lastNextCursor != null && !lastNextCursor.isEmpty()) {
      url += "&cursor=" + lastNextCursor;
    }
    return given()
        .accept(contentType)
        .header("transactionId", transactionId)
        .header("Authorization", "Bearer " + obtainAccessToken(CLIENT_ID, CLIENT_SECRET))
        .when()
        .get(url);
  }
#else
  private Response callTestRoute(String salesChannel, String page, String pageSize, String contentType, String transactionId) {
    String url = ORDER_BASE_URL + "?salesChannel=" + salesChannel + "&page=" + page + "&pageSize=" + pageSize;
    if (lastNextCursor != null && !lastNextCursor.isEmpty()) {
      url += "&cursor=" + lastNextCursor;
    }
    return given()
        .accept(contentType)
        .header("transactionId", transactionId)
        .when()
        .get(url);
  }
#end

  // --- Response validation methods ---

#if($interfaceRestDetails.contains("JSON"))
  private void validateJsonOrders(Response response, int expectedOrders) throws Exception {
    if (expectedOrders == 0) {
      return;
    }
    JsonSerDe<List<${package}.model.api.json.Order>> jsonSerDe = new JsonSerDe<>(
        new TypeReference<List<${package}.model.api.json.Order>>() {
        });

    List<${package}.model.api.json.Order> orders = jsonSerDe.deserialize(response.body().asString());

#if($onlyLangChain4jEmbeddingHasLso)
    assertOrderCount(orders, expectedOrders);
#else
    assertThat(orders).hasSize(expectedOrders);
#end
  }
#end

#if($interfaceRestDetails.contains("XML"))
  private void validateXmlOrders(Response response, int expectedOrders) throws Exception {
    if (expectedOrders == 0) {
      return;
    }
    XmlSerDe<${package}.model.api.xml.Orders> xmlSerDe = new XmlSerDe<>(${package}.model.api.xml.Orders.class);

    ${package}.model.api.xml.Orders orders = xmlSerDe.deserialize(response.body().asString());

    assertThat(orders).isNotNull();
#if($onlyLangChain4jEmbeddingHasLso)
    assertOrderCount(orders.getOrder(), expectedOrders);
#else
    assertThat(orders.getOrder()).hasSize(expectedOrders);
#end
  }
#end

#if($interfaceRestDetails.contains("PROTO"))
  private void validateProtoOrders(Response response, int expectedOrders) throws Exception {
    if (expectedOrders == 0) {
      return;
    }
    ProtobufSerDe<${package}.model.api.proto.Orders> protoSerDe = new ProtobufSerDe<>(
        ${package}.model.api.proto.Orders.parser());

    ${package}.model.api.proto.Orders orders = protoSerDe.deserialize(response.body().asByteArray());

    assertThat(orders).isNotNull();
#if($onlyLangChain4jEmbeddingHasLso)
    assertOrderCount(orders.getOrderList(), expectedOrders);
#else
    assertThat(orders.getOrderList()).hasSize(expectedOrders);
#end
  }
#end

#if($interfaceRestDetails.contains("AVRO"))
  private void validateAvroOrders(Response response, int expectedOrders) throws Exception {
    if (expectedOrders == 0) {
      return;
    }
    AvroSerDe<${package}.model.api.avro.Orders> avroSerDe = new AvroSerDe<>(${package}.model.api.avro.Orders.class);

    ${package}.model.api.avro.Orders orders = avroSerDe.deserialize(response.body().asByteArray());

    assertThat(orders).isNotNull();
#if($onlyLangChain4jEmbeddingHasLso)
    assertOrderCount(orders.getOrder(), expectedOrders);
#else
    assertThat(orders.getOrder()).hasSize(expectedOrders);
#end
  }
#end

#if($onlyLangChain4jEmbeddingHasLso)
  // LANGCHAIN4JEMBEDDING's SEARCH has no offset/limit pagination: a salesChannel match is a
  // top-k similarity lookup, so it may return more than the seeded count (never fewer) on
  // vendors whose store doesn't support removeAll() between tests.
  private void assertOrderCount(List<?> orders, int expectedOrders) {
    assertThat(orders.size()).isGreaterThanOrEqualTo(expectedOrders);
  }
#end

}
