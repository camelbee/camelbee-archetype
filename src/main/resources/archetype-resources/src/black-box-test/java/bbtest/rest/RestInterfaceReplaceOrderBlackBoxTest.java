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

import ${package}.bbtest.ReplaceOrderBlackBoxTest;
import ${package}.utils.testdata.ReplaceOrderDomainTestDataProducer.RequestScenarios;
import io.restassured.response.Response;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import java.time.Duration;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Black-box test for REST interface ReplaceOrder operation.
 * Tests the fully dockerized application from the outside using HTTP calls.
 * Mirrors RestInterfaceReplaceOrderIntegrationTest but uses RestAssured instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RestInterfaceReplaceOrderBlackBoxTest extends ReplaceOrderBlackBoxTest {

  static final String ORDER_BASE_URL = "/camelbee-service/orders";
  static final String REPLACEORDER_BASE_PATH_API = BASE_PATH_API + "%s/replaceorder/";

#set( $first = true )
  private static Stream<Arguments> replaceOrderSuccessParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "1", "json", APPLICATION_JSON, 200, TXID_FOR_SUCCESS)
#else
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "1", "json", APPLICATION_JSON, 204, TXID_FOR_SUCCESS)
#end
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(2), "2", "xml", APPLICATION_XML, 200, TXID_FOR_SUCCESS)
#else
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(2), "2", "xml", APPLICATION_XML, 204, TXID_FOR_SUCCESS)
#end
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(3), "3", "proto", APPLICATION_PROTOBUF, 200, TXID_FOR_SUCCESS)
#else
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(3), "3", "proto", APPLICATION_PROTOBUF, 204, TXID_FOR_SUCCESS)
#end
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(4), "4", "avro", APPLICATION_AVRO, 200, TXID_FOR_SUCCESS)
#else
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(4), "4", "avro", APPLICATION_AVRO, 204, TXID_FOR_SUCCESS)
#end
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderSuccessParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupReplaceOrderSuccessScenario(fileName);

    Response response = callTestRoute(fileName, orderId, payloadFormat, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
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
#end

    // Allow async backends to complete
    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateReplaceOrderSuccessScenario(fileName, orderId);
    });
  }

#set( $first = true )
  private static Stream<Arguments> replaceOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments("replaceorder-interface-invaliddate-error-400-request", "5", "json", APPLICATION_JSON, 400, TXID_FOR_SUCCESS),
        arguments("replaceorder-interface-invalidjsonbody-error-400-request", "5", "json", APPLICATION_JSON, 400, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "json", APPLICATION_JSON, 400, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments("replaceorder-interface-invalidxmlbody-error-400-request", "5", "xml", APPLICATION_XML, 400, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "xml", APPLICATION_XML, 400, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "avro", APPLICATION_AVRO, 400, TXID_FOR_SUCCESS)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderBadRequestFromTheInterfaceParameters")
  void given_InValidOrder_When_ReplaceOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String orderId,
      String payloadFormat, String contentType, int httpStatus, String transactionId) throws Exception {

    setupReplaceOrderErrorScenario();

    Response response = callTestRoute(fileName, orderId, payloadFormat, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    validateReplaceOrderBadRequestScenario();
  }


#if($backendRestOperations.contains("REO"))
#set( $first = true )
  private static Stream<Arguments> replaceOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "json", APPLICATION_JSON, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "json", APPLICATION_JSON, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "json", APPLICATION_JSON, 500, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "xml", APPLICATION_XML, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "xml", APPLICATION_XML, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "xml", APPLICATION_XML, 500, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "proto", APPLICATION_PROTOBUF, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "avro", APPLICATION_AVRO, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "avro", APPLICATION_AVRO, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "avro", APPLICATION_AVRO, 500, TXID_FOR_REST_500_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupReplaceOrderErrorScenario();

    Response response = callTestRoute(fileName, orderId, payloadFormat, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateErrorFromTheRestBackendScenario(fileName);
    });
  }
#end


#if($backendSoapOperations.contains("REO"))
#set( $first = true )
  private static Stream<Arguments> replaceOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "json", APPLICATION_JSON, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "json", APPLICATION_JSON, 500, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "xml", APPLICATION_XML, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "xml", APPLICATION_XML, 500, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "avro", APPLICATION_AVRO, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "avro", APPLICATION_AVRO, 500, TXID_FOR_SOAP_SERVER_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String orderId,
      String payloadFormat, String contentType, int httpStatus, String transactionId) throws Exception {

    setupReplaceOrderErrorScenario();

    Response response = callTestRoute(fileName, orderId, payloadFormat, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateSoapFaultFromTheSoapBackendScenario(fileName);
    });
  }
#end

#if($backendGrpcOperations.contains("REO"))
#set( $first = true )
  private static Stream<Arguments> replaceOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "json", APPLICATION_JSON, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "json", APPLICATION_JSON, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "json", APPLICATION_JSON, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "xml", APPLICATION_XML, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "xml", APPLICATION_XML, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "xml", APPLICATION_XML, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "proto", APPLICATION_PROTOBUF, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "avro", APPLICATION_AVRO, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "avro", APPLICATION_AVRO, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "avro", APPLICATION_AVRO, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupReplaceOrderErrorScenario();

    Response response = callTestRoute(fileName, orderId, payloadFormat, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateErrorFromTheGrpcBackendScenario(fileName);
    });
  }
#end

  // --- Helper methods (black-box equivalent of callTestRoute in integration test) ---

#if($interfaceRestDetails.contains("OAUTH"))
  private Response callTestRoute(String fileName, String orderId, String payloadFormat, String contentType, String transactionId) {
    String requestFile = REPLACEORDER_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);

    var reqSpec = given()
        .contentType(contentType)
        .accept(contentType)
        .header("transactionId", transactionId)
        .header("Authorization", "Bearer " + obtainAccessToken(CLIENT_ID, CLIENT_SECRET));

    if ("proto".equals(payloadFormat) || "avro".equals(payloadFormat)) {
      reqSpec.body(readResourceBinary(requestFile));
    } else {
      reqSpec.body(readResource(requestFile));
    }

    return reqSpec.when().put(ORDER_BASE_URL + "/" + orderId + "?salesChannel=ONLINE");
  }
#else
  private Response callTestRoute(String fileName, String orderId, String payloadFormat, String contentType, String transactionId) {
    String requestFile = REPLACEORDER_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);

    var reqSpec = given()
        .contentType(contentType)
        .accept(contentType)
        .header("transactionId", transactionId);

    if ("proto".equals(payloadFormat) || "avro".equals(payloadFormat)) {
      reqSpec.body(readResourceBinary(requestFile));
    } else {
      reqSpec.body(readResource(requestFile));
    }

    return reqSpec.when().put(ORDER_BASE_URL + "/" + orderId + "?salesChannel=ONLINE");
  }
#end

  private static String getFilePostFix(String payloadFormat) {
    return switch (payloadFormat) {
      case "proto" -> "pb";
      case "avro" -> "avro";
      case "json" -> "json";
      case "xml" -> "xml";
      default -> payloadFormat;
    };
  }

#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
  // --- Response validation methods (black-box equivalent of integration test validation) ---

#if($interfaceRestDetails.contains("JSON"))
  private void validateJsonOrder(Response response) throws Exception {
    JsonSerDe<${package}.model.api.json.Order> jsonSerDe = new JsonSerDe<>(new TypeReference<${package}.model.api.json.Order>() {
    });

    ${package}.model.api.json.Order order = jsonSerDe.deserialize(response.body().asString());

    validateOrderCommonAssertions(
        order.getId(),
        order.getItems().stream().map(${package}.model.api.json.OrderItem::getId).toList()
    );
  }
#end

#if($interfaceRestDetails.contains("XML"))
  private void validateXmlOrder(Response response) throws Exception {
    XmlSerDe<${package}.model.api.xml.Order> xmlSerDe = new XmlSerDe<>(${package}.model.api.xml.Order.class);

    ${package}.model.api.xml.Order order = xmlSerDe.deserialize(response.body().asString());

    validateOrderCommonAssertions(
        order.getId(),
        order.getItems().getItem().stream().map(${package}.model.api.xml.OrderItem::getId).toList()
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
        order.getItems().stream().map(item -> item.getId().toString()).toList()
    );
  }
#end

  private void validateOrderCommonAssertions(
      String orderId,
      List<String> itemIds) {

    assertThat(orderId).isNotEmpty();
    assertThat(itemIds).hasSize(10);
    assertThat(itemIds).allMatch(Objects::nonNull);
  }
#end

}
