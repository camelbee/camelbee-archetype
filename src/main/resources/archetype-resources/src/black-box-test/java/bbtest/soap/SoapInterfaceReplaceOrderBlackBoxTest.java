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

import ${package}.bbtest.ReplaceOrderBlackBoxTest;
import ${package}.utils.testdata.ReplaceOrderDomainTestDataProducer.RequestScenarios;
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
 * Black-box test for SOAP interface ReplaceOrder operation.
 * Mirrors SoapInterfaceReplaceOrderIntegrationTest but uses RestAssured instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SoapInterfaceReplaceOrderBlackBoxTest extends ReplaceOrderBlackBoxTest {

  static final String SOAP_URL = "/soap/order-soap-service/v1";
  static final String REPLACEORDER_BASE_PATH_API = BASE_PATH_API + "%s/replaceorder/";

  private static Stream<Arguments> replaceOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(1), TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderSuccessParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String transactionId) throws Exception {

    setupReplaceOrderSuccessScenario(fileName);

    Response response = callTestRoute(fileName, transactionId);

    assertThat(response.statusCode()).isEqualTo(200);

    // Allow async backends to complete
    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateReplaceOrderSuccessScenario(fileName);
    });
  }

  private static Stream<Arguments> replaceOrderBadRequestFromTheCxfInterfaceParameters() {
    return Stream.of(
        arguments("replaceorder-interface-invalidxmlbody-error-400-request", TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderBadRequestFromTheCxfInterfaceParameters")
  void given_InvalidInput_When_SoapReplaceOrderCalled_And_CxfInterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String transactionId) throws Exception {

    Response response = given()
        .contentType("application/xml; charset=UTF-8")
        .accept("application/xml")
        .header("transactionId", transactionId)
        .body("<invalid>xml</invalid>")
        .when()
        .post(SOAP_URL);

    assertThat(response.statusCode()).isIn(400, 500);
  }

  private static Stream<Arguments> replaceOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderBadRequestFromTheInterfaceParameters")
  void given_InValidOrder_When_ReplaceOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String transactionId) throws Exception {

    setupReplaceOrderErrorScenario();

    Response response = callTestRoute(fileName, transactionId);

    assertThat(response.statusCode()).isIn(400, 500);

    validateReplaceOrderBadRequestScenario();
  }

#if($backendRestOperations.contains("REO"))
  private static Stream<Arguments> replaceOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, TXID_FOR_REST_500_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String transactionId) throws Exception {

    setupReplaceOrderErrorScenario();

    Response response = callTestRoute(fileName, transactionId);

    assertThat(response.statusCode()).isIn(400, 500);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateErrorFromTheRestBackendScenario(fileName);
    });
  }
#end

#if($backendSoapOperations.contains("REO"))
  private static Stream<Arguments> replaceOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String transactionId) throws Exception {

    setupReplaceOrderErrorScenario();

    Response response = callTestRoute(fileName, transactionId);

    assertThat(response.statusCode()).isIn(400, 500);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateSoapFaultFromTheSoapBackendScenario(fileName);
    });
  }
#end

#if($backendGrpcOperations.contains("REO"))
  private static Stream<Arguments> replaceOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String transactionId) throws Exception {

    setupReplaceOrderErrorScenario();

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
        .body(readResource(REPLACEORDER_BASE_PATH_API.formatted("soap") + fileName + ".xml"))
        .when()
        .post(SOAP_URL);
  }

}
