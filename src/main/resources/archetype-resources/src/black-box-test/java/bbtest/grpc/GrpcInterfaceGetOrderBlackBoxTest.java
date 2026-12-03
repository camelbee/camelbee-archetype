#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest.grpc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import ${package}.bbtest.GetOrderBlackBoxTest;
import ${package}.utils.clients.GrpcClient;
import ${package}.utils.ProtobufSerDe;
import ${package}.utils.testdata.GetOrderDomainTestDataProducer.RequestScenarios;
import io.grpc.StatusRuntimeException;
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
 * Black-box test for gRPC interface GetOrder operation.
 * Mirrors GrpcInterfaceGetOrderIntegrationTest but uses GrpcClient instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class GrpcInterfaceGetOrderBlackBoxTest extends GetOrderBlackBoxTest {

  static final String GETORDER_BASE_PATH_API = BASE_PATH_API + "%s/getorder/";

  private static Stream<Arguments> getOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_SUCCESS, TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderSuccessParameters")
  void given_ValidOrderId_When_GetOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String transactionId) throws Exception {

    setupGetOrderSuccessScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.GetOrderRequest request = buildGetOrderRequest(fileName, transactionId);
      ${package}.order.grpc.GetOrderResponse response = grpcClient.getStub().getOrder(request);

      assertThat(response.getOrder().getId()).isNotEmpty();
      assertThat(response.getOrder().getOrderDate()).isNotNull();
      assertThat(response.getOrder().getLastUpdateTimestamp()).isNotNull();
      assertThat(response.getOrder().getItemsList()).hasSize(5);
      assertThat(response.getOrder().getItemsList()).allMatch(Objects::nonNull);

      // Allow async backends to complete
      await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
        validateGetOrderSuccessScenario();
      });
    } finally {
      grpcClient.close();
    }
  }

  private static Stream<Arguments> getOrderBadPathOrQueryFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_ERROR_NULL_ID, TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderBadPathOrQueryFromTheInterfaceParameters")
  void given_InValidParameters_When_GetOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String transactionId) throws Exception {

    setupGetOrderErrorScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.GetOrderRequest request = buildGetOrderRequest(fileName, transactionId);
      try {
        grpcClient.getStub().getOrder(request);
        assertThat(false).as("Expected StatusRuntimeException").isTrue();
      } catch (StatusRuntimeException e) {
        assertThat(e.getMessage()).isNotEmpty();
      }

      validateGetOrderBadRequestScenario();
    } finally {
      grpcClient.close();
    }
  }

#if($backendRestOperations.contains("GEO"))
  private static Stream<Arguments> getOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_ERROR_REST_400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_REST_404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_REST_500, TXID_FOR_REST_500_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderErrorFromTheRestBackendParameters")
  void given_ValidOrderId_When_GetOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String transactionId) throws Exception {

    setupGetOrderErrorScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.GetOrderRequest request = buildGetOrderRequest(fileName, transactionId);
      try {
        grpcClient.getStub().getOrder(request);
        assertThat(false).as("Expected StatusRuntimeException").isTrue();
      } catch (StatusRuntimeException e) {
        assertThat(e.getMessage()).isNotEmpty();
      }
    } finally {
      grpcClient.close();
    }
  }
#end

#if($backendSoapOperations.contains("GEO"))
  private static Stream<Arguments> getOrderErrorFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_ERROR_SOAP_CLIENT_ERROR, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_SOAP_SERVER_ERROR, TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderErrorFromTheSoapBackendParameters")
  void given_ValidOrderId_When_GetOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String transactionId) throws Exception {

    setupGetOrderErrorScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.GetOrderRequest request = buildGetOrderRequest(fileName, transactionId);
      try {
        grpcClient.getStub().getOrder(request);
        assertThat(false).as("Expected StatusRuntimeException").isTrue();
      } catch (StatusRuntimeException e) {
        assertThat(e.getMessage()).isNotEmpty();
      }
    } finally {
      grpcClient.close();
    }
  }
#end

#if($backendGrpcOperations.contains("GEO"))
  private static Stream<Arguments> getOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_INVALIDARGUMENT, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_NOTFOUND, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_INTERNAL, TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrderId_When_GetOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String transactionId) throws Exception {

    setupGetOrderErrorScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.GetOrderRequest request = buildGetOrderRequest(fileName, transactionId);
      try {
        grpcClient.getStub().getOrder(request);
        assertThat(false).as("Expected StatusRuntimeException").isTrue();
      } catch (StatusRuntimeException e) {
        assertThat(e.getMessage()).isNotEmpty();
      }
    } finally {
      grpcClient.close();
    }
  }
#end

  // --- Helper methods ---

  private ${package}.order.grpc.GetOrderRequest buildGetOrderRequest(String fileName, String transactionId) throws Exception {
    String requestFile = GETORDER_BASE_PATH_API.formatted("grpc") + fileName + ".pb.json";
    String requestJson = readResource(requestFile);

    ProtobufSerDe<${package}.order.grpc.GetOrderRequest> protobufSerDe = new ProtobufSerDe<>(${package}.order.grpc.GetOrderRequest.parser());
    ${package}.order.grpc.GetOrderRequest request = protobufSerDe.deserializeFromJson(requestJson);

    return ${package}.order.grpc.GetOrderRequest.newBuilder()
        .mergeFrom(request)
        .setTransactionId(transactionId)
        .build();
  }

}
