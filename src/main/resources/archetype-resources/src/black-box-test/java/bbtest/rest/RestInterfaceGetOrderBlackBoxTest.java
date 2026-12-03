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

import ${package}.bbtest.GetOrderBlackBoxTest;
import ${package}.utils.testdata.GetOrderDomainTestDataProducer.RequestScenarios;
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
 * Black-box test for REST interface GetOrder operation.
 * Tests the fully dockerized application from the outside using HTTP calls.
 * Mirrors RestInterfaceGetOrderIntegrationTest but uses RestAssured instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RestInterfaceGetOrderBlackBoxTest extends GetOrderBlackBoxTest {

  static final String ORDER_BASE_URL = "/camelbee-service/orders";

#set( $first = true )
  private static Stream<Arguments> getOrderSuccessParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "json", APPLICATION_JSON, 200, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "xml", APPLICATION_XML, 200, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "proto", APPLICATION_PROTOBUF, 200, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "avro", APPLICATION_AVRO, 200, TXID_FOR_SUCCESS)
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderSuccessParameters")
  void given_ValidOrderId_When_GetOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

#if($onlyLangChain4jEmbeddingHasGeo)
    // LANGCHAIN4JEMBEDDING's INMEMORY vendor lives inside the app container and cannot be
    // seeded or verified from the bbtest JVM (see DataVerifier.isEmbeddingStoreReachable()) —
    // skip rather than fail a scenario this test level structurally cannot control.
    Assumptions.assumeTrue(dataVerifier.isEmbeddingStoreReachable(),
        "LANGCHAIN4JEMBEDDING store not reachable/seedable from the bbtest JVM for this vendor");
#end

    setupGetOrderSuccessScenario();

    Response response = callTestRoute(salesChannel, orderId, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    switch (payloadFormat) {
#if($interfaceRestDetails.contains("JSON"))
      case "json" -> validateJsonOrder(response);
#end
#if($interfaceRestDetails.contains("XML"))
      case "xml" -> validateXmlOrder(response);
#end
#if($interfaceRestDetails.contains("PROTO"))
      case "proto" -> validateProtoOrder(response);
#end
#if($interfaceRestDetails.contains("AVRO"))
      case "avro" -> validateAvroOrder(response);
#end
      default -> throw new IllegalArgumentException("Unsupported payload format: " + payloadFormat);
    }

    // Allow async backends to complete
    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateGetOrderSuccessScenario();
    });
  }

#set( $first = true )

  private static Stream<Arguments> getOrderNotFoundParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "111", "json", APPLICATION_JSON, 404, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "WHOLESALE", "1", "json", APPLICATION_JSON, 404, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "111", "xml", APPLICATION_XML, 404, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "WHOLESALE", "1", "xml", APPLICATION_XML, 404, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "111", "proto", APPLICATION_PROTOBUF, 404, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "WHOLESALE", "1", "proto", APPLICATION_PROTOBUF, 404, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "111", "avro", APPLICATION_AVRO, 404, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "WHOLESALE", "1", "avro", APPLICATION_AVRO, 404, TXID_FOR_SUCCESS)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderNotFoundParameters")
  void given_InValidOrderIdOrSalesChannel_When_GetOrderRouteCalled_Then_ResultIsNotFound(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupGetOrderErrorScenario();

    Response response = callTestRoute(salesChannel, orderId, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    validateGetOrderNotFoundScenario();
  }

#set( $first = true )

  private static Stream<Arguments> getOrderBadPathOrQueryFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments("getorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", "json", APPLICATION_JSON, 400, TXID_FOR_SUCCESS),
        arguments("getorder-emptysaleschannel-error-400-request", "", "1", "json", APPLICATION_JSON, 400, TXID_FOR_SUCCESS),
        arguments("getorder-invalidsaleschannel-error-400-request", "AONLINE", "1", "json", APPLICATION_JSON, 400, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments("getorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", "xml", APPLICATION_XML, 400, TXID_FOR_SUCCESS),
        arguments("getorder-emptysaleschannel-error-400-request", "", "1", "xml", APPLICATION_XML, 400, TXID_FOR_SUCCESS),
        arguments("getorder-invalidsaleschannel-error-400-request", "AONLINE", "1", "xml", APPLICATION_XML, 400, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments("getorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_SUCCESS),
        arguments("getorder-emptysaleschannel-error-400-request", "", "1", "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_SUCCESS),
        arguments("getorder-invalidsaleschannel-error-400-request", "AONLINE", "1", "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments("getorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", "avro", APPLICATION_AVRO, 400, TXID_FOR_SUCCESS),
        arguments("getorder-emptysaleschannel-error-400-request", "", "1", "avro", APPLICATION_AVRO, 400, TXID_FOR_SUCCESS),
        arguments("getorder-invalidsaleschannel-error-400-request", "AONLINE", "1", "avro", APPLICATION_AVRO, 400, TXID_FOR_SUCCESS)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderBadPathOrQueryFromTheInterfaceParameters")
  void given_InValidPathOrHeaderParameters_When_GetOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupGetOrderErrorScenario();

    Response response = callTestRoute(salesChannel, orderId, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    validateGetOrderBadRequestScenario();
  }

  /*
  Skipped in BB tests: Empty path parameter (" ") in a real HTTP URL gets trimmed/resolved
  to the ListOrders endpoint (200), not rejected as 400 like in integration tests where
  the orderId is passed as a Camel header to the REST DSL layer.
  */



#if($backendRestOperations.contains("GEO"))
#set( $first = true )

  private static Stream<Arguments> getOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "json", APPLICATION_JSON, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "json", APPLICATION_JSON, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "json", APPLICATION_JSON, 500, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "xml", APPLICATION_XML, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "xml", APPLICATION_XML, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "xml", APPLICATION_XML, 500, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "proto", APPLICATION_PROTOBUF, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "avro", APPLICATION_AVRO, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "avro", APPLICATION_AVRO, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "avro", APPLICATION_AVRO, 500, TXID_FOR_REST_500_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderErrorFromTheRestBackendParameters")
  void given_ValidOrderId_When_GetOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupGetOrderErrorScenario();

    Response response = callTestRoute(salesChannel, orderId, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateErrorFromTheRestBackendScenario(fileName);
    });
  }
#end



#if($backendSoapOperations.contains("GEO"))
#set( $first = true )

  private static Stream<Arguments> getOrderErrorFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "json", APPLICATION_JSON, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "json", APPLICATION_JSON, 500, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "xml", APPLICATION_XML, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "xml", APPLICATION_XML, 500, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "avro", APPLICATION_AVRO, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", "avro", APPLICATION_AVRO, 500, TXID_FOR_SOAP_SERVER_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderErrorFromTheSoapBackendParameters")
  void given_ValidOrderId_When_GetOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupGetOrderErrorScenario();

    Response response = callTestRoute(salesChannel, orderId, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateSoapFaultFromTheSoapBackendScenario(fileName);
    });
  }
#end



#if($backendGrpcOperations.contains("GEO"))
#set( $first = true )

  private static Stream<Arguments> getOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", "json", APPLICATION_JSON, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "1", "json", APPLICATION_JSON, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "1", "json", APPLICATION_JSON, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", "xml", APPLICATION_XML, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "1", "xml", APPLICATION_XML, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "1", "xml", APPLICATION_XML, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "1", "proto", APPLICATION_PROTOBUF, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "1", "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", "avro", APPLICATION_AVRO, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "1", "avro", APPLICATION_AVRO, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "1", "avro", APPLICATION_AVRO, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrderId_When_GetOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupGetOrderErrorScenario();

    Response response = callTestRoute(salesChannel, orderId, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateErrorFromTheGrpcBackendScenario(fileName);
    });
  }
#end

  // --- Helper methods (black-box equivalent of callTestRoute in integration test) ---

#if($interfaceRestDetails.contains("OAUTH"))
  private Response callTestRoute(String salesChannel, String orderId, String contentType, String transactionId) {
    return given()
        .accept(contentType)
        .queryParam("salesChannel", salesChannel)
        .header("transactionId", transactionId)
        .header("Authorization", "Bearer " + obtainAccessToken(CLIENT_ID, CLIENT_SECRET))
        .when()
        .get(ORDER_BASE_URL + "/" + orderId);
  }
#else
  private Response callTestRoute(String salesChannel, String orderId, String contentType, String transactionId) {
    return given()
        .accept(contentType)
        .queryParam("salesChannel", salesChannel)
        .header("transactionId", transactionId)
        .when()
        .get(ORDER_BASE_URL + "/" + orderId);
  }
#end

  // --- Response validation methods (black-box equivalent of integration test validation) ---

#if($interfaceRestDetails.contains("JSON"))
  private void validateJsonOrder(Response response) throws Exception {
    JsonSerDe<${package}.model.api.json.Order> jsonSerDe = new JsonSerDe<>(new TypeReference<${package}.model.api.json.Order>() {
    });

    ${package}.model.api.json.Order order = jsonSerDe.deserialize(response.body().asString());

    validateOrderCommonAssertions(
        order.getId(),
        order.getOrderDate(),
        order.getLastUpdateTimestamp(),
        order.getItems() == null ? List.of()
            : order.getItems().stream().map(${package}.model.api.json.OrderItem::getId).toList()
    );
  }
#end

#if($interfaceRestDetails.contains("XML"))
  private void validateXmlOrder(Response response) throws Exception {
    XmlSerDe<${package}.model.api.xml.Order> xmlSerDe = new XmlSerDe<>(${package}.model.api.xml.Order.class);

    ${package}.model.api.xml.Order order = xmlSerDe.deserialize(response.body().asString());

    validateOrderCommonAssertions(
        order.getId(),
        order.getOrderDate(),
        order.getLastUpdateTimestamp(),
        order.getItems() == null ? List.of()
            : order.getItems().getItem().stream().map(${package}.model.api.xml.OrderItem::getId).toList()
    );
  }
#end

#if($interfaceRestDetails.contains("PROTO"))
  private void validateProtoOrder(Response response) throws Exception {
    ProtobufSerDe<${package}.model.api.proto.Order> protoSerDe = new ProtobufSerDe<>(
        ${package}.model.api.proto.Order.parser());

    ${package}.model.api.proto.Order order = protoSerDe.deserialize(response.body().asByteArray());

    validateOrderCommonAssertions(
        order.getId(),
        order.getOrderDate(),
        order.getLastUpdateTimestamp(),
        order.getItemsList().stream().map(${package}.model.api.proto.OrderItem::getId).toList()
    );
  }
#end

#if($interfaceRestDetails.contains("AVRO"))
  private void validateAvroOrder(Response response) throws Exception {
    AvroSerDe<${package}.model.api.avro.Order> avroSerDe = new AvroSerDe<>(${package}.model.api.avro.Order.class);

    ${package}.model.api.avro.Order order = avroSerDe.deserialize(response.body().asByteArray());

    validateOrderCommonAssertions(
        order.getId().toString(),
        order.getOrderDate(),
        order.getLastUpdateTimestamp(),
        order.getItems().stream().map(item -> item.getId().toString()).toList()
    );
  }
#end

  private void validateOrderCommonAssertions(
      String orderId,
      Object orderDate,
      Object lastUpdateTimestamp,
      List<String> itemIds) {

    assertThat(orderId).isNotEmpty();
#if($onlyLangChain4jEmbeddingHasGeo)
    // LANGCHAIN4JEMBEDDING is the sole GEO backend here: the vector store holds text + metadata,
    // not full entities, so GEO returns an id-only Order projection (no items/orderDate/timestamp).
    assertThat(itemIds).isEmpty();
#else
    assertThat(orderDate).isNotNull();
    assertThat(lastUpdateTimestamp).isNotNull();
    assertThat(itemIds).hasSize(5);
    assertThat(itemIds).allMatch(Objects::nonNull);
#end
  }

}
