#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest.graphql;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import ${package}.bbtest.DeleteOrderBlackBoxTest;
import ${package}.utils.testdata.DeleteOrderDomainTestDataProducer.RequestScenarios;
import io.restassured.http.ContentType;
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
 * Black-box test for GraphQL interface DeleteOrder operation.
 * Mirrors GraphqlInterfaceDeleteOrderIntegrationTest but uses RestAssured instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class GraphqlInterfaceDeleteOrderBlackBoxTest extends DeleteOrderBlackBoxTest {

  static final String GRAPHQL_URL = "/graphql";
  static final String DELETEORDER_BASE_PATH_API = BASE_PATH_API + "%s/deleteorder/";

  private static Stream<Arguments> deleteOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_1, TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderSuccessParameters")
  void given_ValidOrderId_When_DeleteOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String transactionId) throws Exception {

    setupDeleteOrderSuccessScenario();

    Response response = callTestRoute(fileName, transactionId);

    assertThat(response.statusCode()).isEqualTo(200);

    // Allow async backends to complete
    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateDeleteOrderSuccessScenario();
    });
  }

  private static Stream<Arguments> deleteOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
        arguments("deleteorder-interface-invalidjsonbody-error-400-request", TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderBadRequestFromTheInterfaceParameters")
  void given_InvalidInput_When_GraphqlDeleteOrderCalled_Then_ResultIsError(String fileName, String transactionId) throws Exception {

    Response response = given()
        .contentType(ContentType.JSON)
        .accept(ContentType.JSON)
        .header("transactionId", transactionId)
#if( $interfaceGraphqlDetails.contains("OAUTH"))
        .header("Authorization", "Bearer " + obtainAccessToken(CLIENT_ID, CLIENT_SECRET))
#end
        .body("{\"query\": \"{ invalid }\"}")
        .when()
        .post(GRAPHQL_URL);

    assertThat(response.statusCode()).isIn(200, 400);
    if (response.statusCode() == 200) {
      assertThat(response.jsonPath().getString("errors")).isNotNull();
    }
  }

#if($backendRestOperations.contains("DEO"))
  private static Stream<Arguments> deleteOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, TXID_FOR_REST_500_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheRestBackendParameters")
  void given_ValidOrderId_When_DeleteOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String transactionId) throws Exception {

    setupDeleteOrderErrorScenario();

    Response response = callTestRoute(fileName, transactionId);

    assertThat(response.statusCode()).isIn(200, 400, 500);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateErrorFromTheRestBackendScenario(fileName);
    });
  }
#end

#if($backendSoapOperations.contains("DEO"))
  private static Stream<Arguments> deleteOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrderId_When_DeleteOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String transactionId) throws Exception {

    setupDeleteOrderErrorScenario();

    Response response = callTestRoute(fileName, transactionId);

    assertThat(response.statusCode()).isIn(200, 400, 500);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateSoapFaultFromTheSoapBackendScenario(fileName);
    });
  }
#end

#if($backendGrpcOperations.contains("DEO"))
  private static Stream<Arguments> deleteOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrderId_When_DeleteOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String transactionId) throws Exception {

    setupDeleteOrderErrorScenario();

    Response response = callTestRoute(fileName, transactionId);

    assertThat(response.statusCode()).isIn(200, 400, 500);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateErrorFromTheGrpcBackendScenario(fileName);
    });
  }
#end

  // --- Helper methods ---

  private Response callTestRoute(String fileName, String transactionId) {
    return given()
        .contentType(ContentType.JSON)
        .accept(ContentType.JSON)
        .header("transactionId", transactionId)
#if( $interfaceGraphqlDetails.contains("OAUTH"))
        .header("Authorization", "Bearer " + obtainAccessToken(CLIENT_ID, CLIENT_SECRET))
#end
        .body(readResource(DELETEORDER_BASE_PATH_API.formatted("graphql") + fileName + ".json"))
        .when()
        .post(GRAPHQL_URL);
  }

}
