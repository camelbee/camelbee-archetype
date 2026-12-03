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

import ${package}.bbtest.DeleteOrderBlackBoxTest;
import ${package}.utils.testdata.DeleteOrderDomainTestDataProducer.RequestScenarios;
import io.restassured.response.Response;
import java.util.stream.Stream;
import java.time.Duration;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Black-box test for REST interface DeleteOrder operation.
 * Tests the fully dockerized application from the outside using HTTP calls.
 * Mirrors RestInterfaceDeleteOrderIntegrationTest but uses RestAssured instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RestInterfaceDeleteOrderBlackBoxTest extends DeleteOrderBlackBoxTest {

  static final String ORDER_BASE_URL = "/camelbee-service/orders";

#set( $first = true )
  private static Stream<Arguments> deleteOrderSuccessParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_1, "ONLINE", "1", "json", APPLICATION_JSON, 204, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_2, "ONLINE", "2", "xml", APPLICATION_XML, 204, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_3, "ONLINE", "3", "proto", APPLICATION_PROTOBUF, 204, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_4, "ONLINE", "4", "avro", APPLICATION_AVRO, 204, TXID_FOR_SUCCESS)
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderSuccessParameters")
  void given_ValidOrderId_When_DeleteOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupDeleteOrderSuccessScenario();

    Response response = callTestRoute(salesChannel, orderId, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    // Allow async backends to complete
    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateDeleteOrderSuccessScenario(orderId, salesChannel);
    });
  }

#set( $first = true )

  private static Stream<Arguments> deleteOrderBadPathOrQueryFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments("deleteorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", "json", APPLICATION_JSON, 400, TXID_FOR_SUCCESS),
        arguments("deleteorder-emptysaleschannel-error-400-request", "", "1", "json", APPLICATION_JSON, 400, TXID_FOR_SUCCESS),
        arguments("deleteorder-invalidsaleschannel-error-400-request", "AONLINE", "1", "json", APPLICATION_JSON, 400, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments("deleteorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", "xml", APPLICATION_XML, 400, TXID_FOR_SUCCESS),
        arguments("deleteorder-emptysaleschannel-error-400-request", "", "1", "xml", APPLICATION_XML, 400, TXID_FOR_SUCCESS),
        arguments("deleteorder-invalidsaleschannel-error-400-request", "AONLINE", "1", "xml", APPLICATION_XML, 400, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments("deleteorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_SUCCESS),
        arguments("deleteorder-emptysaleschannel-error-400-request", "", "1", "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_SUCCESS),
        arguments("deleteorder-invalidsaleschannel-error-400-request", "AONLINE", "1", "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments("deleteorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", "avro", APPLICATION_AVRO, 400, TXID_FOR_SUCCESS),
        arguments("deleteorder-emptysaleschannel-error-400-request", "", "1", "avro", APPLICATION_AVRO, 400, TXID_FOR_SUCCESS),
        arguments("deleteorder-invalidsaleschannel-error-400-request", "AONLINE", "1", "avro", APPLICATION_AVRO, 400, TXID_FOR_SUCCESS)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderBadPathOrQueryFromTheInterfaceParameters")
  void given_InValidPathOrHeaderParameters_When_DeleteOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupDeleteOrderErrorScenario();

    Response response = callTestRoute(salesChannel, orderId, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    validateDeleteOrderBadRequestScenario();
  }

#set( $first = true )

  private static Stream<Arguments> deleteOrderEmptyPathParameterFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments("deleteorder-emptyorderId-error-404-request", "ONLINE", "", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))405#elseif( $framework.equals("QUARKUS"))404#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments("deleteorder-emptyorderId-error-404-request", "ONLINE", "", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))405#elseif( $framework.equals("QUARKUS"))404#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments("deleteorder-emptyorderId-error-404-request", "ONLINE", "", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))405#elseif( $framework.equals("QUARKUS"))404#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments("deleteorder-emptyorderId-error-404-request", "ONLINE", "", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))405#elseif( $framework.equals("QUARKUS"))404#end, TXID_FOR_SUCCESS)
#end
    );
  }

  /*
  DELETE to /orders/ without orderId maps to the base /orders path, which only supports POST here.
  SpringBoot's dispatcher resolves this to 405 (Method Not Allowed); on Quarkus (Vert.x-based REST DSL
  routing), Camel 4.21+ resolves the same path/method mismatch to 404 (Not Found) instead.
  */
## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderEmptyPathParameterFromTheInterfaceParameters")
  void given_EmptyPathParameter_When_DeleteOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    Response response = callTestRoute(salesChannel, orderId, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);
  }


#if($backendRestOperations.contains("DEO"))
#set( $first = true )

  private static Stream<Arguments> deleteOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "json", APPLICATION_JSON, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "json", APPLICATION_JSON, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "json", APPLICATION_JSON, 500, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "xml", APPLICATION_XML, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "xml", APPLICATION_XML, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "xml", APPLICATION_XML, 500, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "proto", APPLICATION_PROTOBUF, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "avro", APPLICATION_AVRO, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "avro", APPLICATION_AVRO, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "avro", APPLICATION_AVRO, 500, TXID_FOR_REST_500_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheRestBackendParameters")
  void given_ValidOrderId_When_DeleteOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupDeleteOrderErrorScenario();

    Response response = callTestRoute(salesChannel, orderId, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateErrorFromTheRestBackendScenario(fileName);
    });
  }
#end


#if($backendSoapOperations.contains("DEO"))
#set( $first = true )

  private static Stream<Arguments> deleteOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "json", APPLICATION_JSON, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "json", APPLICATION_JSON, 500, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "xml", APPLICATION_XML, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "xml", APPLICATION_XML, 500, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "avro", APPLICATION_AVRO, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "avro", APPLICATION_AVRO, 500, TXID_FOR_SOAP_SERVER_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrderId_When_DeleteOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupDeleteOrderErrorScenario();

    Response response = callTestRoute(salesChannel, orderId, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateSoapFaultFromTheSoapBackendScenario(fileName);
    });
  }
#end


#if($backendGrpcOperations.contains("DEO"))
#set( $first = true )

  private static Stream<Arguments> deleteOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "json", APPLICATION_JSON, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "json", APPLICATION_JSON, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "json", APPLICATION_JSON, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "xml", APPLICATION_XML, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "xml", APPLICATION_XML, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "xml", APPLICATION_XML, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "proto", APPLICATION_PROTOBUF, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "avro", APPLICATION_AVRO, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "avro", APPLICATION_AVRO, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "avro", APPLICATION_AVRO, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrderId_When_DeleteOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupDeleteOrderErrorScenario();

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
        .delete(ORDER_BASE_URL + "/" + orderId);
  }
#else
  private Response callTestRoute(String salesChannel, String orderId, String contentType, String transactionId) {
    return given()
        .accept(contentType)
        .queryParam("salesChannel", salesChannel)
        .header("transactionId", transactionId)
        .when()
        .delete(ORDER_BASE_URL + "/" + orderId);
  }
#end

}
