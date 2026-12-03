#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest.soap;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;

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
 * Black-box test for SOAP interface DeleteOrder operation.
 * Mirrors SoapInterfaceDeleteOrderIntegrationTest but uses RestAssured instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SoapInterfaceDeleteOrderBlackBoxTest extends DeleteOrderBlackBoxTest {

  static final String SOAP_URL = "/soap/order-soap-service/v1";
  static final String DELETEORDER_BASE_PATH_API = BASE_PATH_API + "%s/deleteorder/";

  private static Stream<Arguments> deleteOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_1, "ONLINE", "1", TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderSuccessParameters")
  void given_ValidOrderId_When_DeleteOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupDeleteOrderSuccessScenario();

    Response response = callTestRoute(fileName, transactionId);

    assertThat(response.statusCode()).isIn(200, 204);

    // Allow async backends to complete
    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateDeleteOrderSuccessScenario();
    });
  }

  private static Stream<Arguments> deleteOrderBadRequestFromTheCxfInterfaceParameters() {
    return Stream.of(
        arguments("deleteorder-interface-invalidxmlbody-error-400-request", TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderBadRequestFromTheCxfInterfaceParameters")
  void given_InvalidInput_When_SoapDeleteOrderCalled_And_CxfInterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String transactionId) throws Exception {

    Response response = given()
        .contentType("application/xml; charset=UTF-8")
        .accept("application/xml")
        .header("transactionId", transactionId)
        .body("<invalid>xml</invalid>")
        .when()
        .post(SOAP_URL);

    assertThat(response.statusCode()).isIn(400, 500);
  }

  private static Stream<Arguments> deleteOrderBadPathOrQueryFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "ONLINE", "", TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderBadPathOrQueryFromTheInterfaceParameters")
  void given_InValidPathOrHeaderParameters_When_DeleteOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupDeleteOrderErrorScenario();

    Response response = callTestRoute(fileName, transactionId);

    assertThat(response.statusCode()).isIn(400, 500);

    validateDeleteOrderBadRequestScenario();
  }

#if($backendRestOperations.contains("DEO"))
  private static Stream<Arguments> deleteOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", TXID_FOR_REST_500_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheRestBackendParameters")
  void given_ValidOrderId_When_DeleteOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupDeleteOrderErrorScenario();

    Response response = callTestRoute(fileName, transactionId);

    assertThat(response.statusCode()).isIn(400, 500);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateErrorFromTheRestBackendScenario(fileName);
    });
  }
#end

#if($backendSoapOperations.contains("DEO"))
  private static Stream<Arguments> deleteOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrderId_When_DeleteOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupDeleteOrderErrorScenario();

    Response response = callTestRoute(fileName, transactionId);

    assertThat(response.statusCode()).isIn(400, 500);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateSoapFaultFromTheSoapBackendScenario(fileName);
    });
  }
#end

#if($backendGrpcOperations.contains("DEO"))
  private static Stream<Arguments> deleteOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrderId_When_DeleteOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupDeleteOrderErrorScenario();

    Response response = callTestRoute(fileName, transactionId);

    assertThat(response.statusCode()).isIn(400, 500);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateErrorFromTheGrpcBackendScenario(fileName);
    });
  }
#end

  // --- Helper methods ---

  private Response callTestRoute(String fileName, String transactionId) {
    return given()
        .contentType("application/xml; charset=UTF-8")
        .accept("application/xml")
        .header("transactionId", transactionId)
        .body(readResource(DELETEORDER_BASE_PATH_API.formatted("soap") + fileName + ".xml"))
        .when()
        .post(SOAP_URL);
  }

}
