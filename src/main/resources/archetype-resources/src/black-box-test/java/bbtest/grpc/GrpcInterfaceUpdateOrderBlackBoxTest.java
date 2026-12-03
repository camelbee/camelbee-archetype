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

import ${package}.bbtest.UpdateOrderBlackBoxTest;
import ${package}.utils.clients.GrpcClient;
import ${package}.utils.ProtobufSerDe;
import ${package}.utils.testdata.UpdateOrderDomainTestDataProducer.RequestScenarios;
import io.grpc.StatusRuntimeException;
import java.util.stream.Stream;
import java.time.Duration;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Black-box test for gRPC interface UpdateOrder operation.
 * Mirrors GrpcInterfaceUpdateOrderIntegrationTest but uses GrpcClient instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class GrpcInterfaceUpdateOrderBlackBoxTest extends UpdateOrderBlackBoxTest {

  static final String UPDATEORDER_BASE_PATH_API = BASE_PATH_API + "%s/updateorder/";

  private static Stream<Arguments> updateOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.UPDATE_ORDER_SUCCESS_ID_FORMAT.formatted(1), TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("updateOrderSuccessParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String transactionId) throws Exception {

    setupUpdateOrderSuccessScenario(fileName);

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.UpdateOrderRequest request = buildUpdateOrderRequest(fileName, transactionId);
      ${package}.order.grpc.UpdateOrderResponse response = grpcClient.getStub().updateOrder(request);

      assertThat(response).isNotNull();
#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendSqlOperations.contains("UPO") || $backendJpaOperations.contains("UPO") || $backendGrpcOperations.contains("UPO") || $backendMockOperations.contains("UPO"))
      assertThat(response.getOrder().getId()).isNotEmpty();
      assertThat(response.getOrder().getItemsList()).hasSizeGreaterThan(5);
#end

      // Allow async backends to complete
      await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
        validateUpdateOrderSuccessScenario(fileName);
      });
    } finally {
      grpcClient.close();
    }
  }

  private static Stream<Arguments> updateOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_NO_ITEMS, TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("updateOrderBadRequestFromTheInterfaceParameters")
  void given_InValidOrder_When_UpdateOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String transactionId) throws Exception {

    setupUpdateOrderErrorScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.UpdateOrderRequest request = buildUpdateOrderRequest(fileName, transactionId);
      try {
        grpcClient.getStub().updateOrder(request);
        assertThat(false).as("Expected StatusRuntimeException").isTrue();
      } catch (StatusRuntimeException e) {
        assertThat(e.getMessage()).isNotEmpty();
      }

      validateUpdateOrderBadRequestScenario();
    } finally {
      grpcClient.close();
    }
  }

#if($backendRestOperations.contains("UPO"))
  private static Stream<Arguments> updateOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_500, TXID_FOR_REST_500_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("updateOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String transactionId) throws Exception {

    setupUpdateOrderErrorScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.UpdateOrderRequest request = buildUpdateOrderRequest(fileName, transactionId);
      try {
        grpcClient.getStub().updateOrder(request);
        assertThat(false).as("Expected StatusRuntimeException").isTrue();
      } catch (StatusRuntimeException e) {
        assertThat(e.getMessage()).isNotEmpty();
      }

      await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
        validateErrorFromTheRestBackendScenario(fileName);
      });
    } finally {
      grpcClient.close();
    }
  }
#end

#if($backendSoapOperations.contains("UPO"))
  private static Stream<Arguments> updateOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_CLIENT_ERROR, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_SERVER_ERROR, TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("updateOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String transactionId) throws Exception {

    setupUpdateOrderErrorScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.UpdateOrderRequest request = buildUpdateOrderRequest(fileName, transactionId);
      try {
        grpcClient.getStub().updateOrder(request);
        assertThat(false).as("Expected StatusRuntimeException").isTrue();
      } catch (StatusRuntimeException e) {
        assertThat(e.getMessage()).isNotEmpty();
      }

      await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
        validateSoapFaultFromTheSoapBackendScenario(fileName);
      });
    } finally {
      grpcClient.close();
    }
  }
#end

#if($backendGrpcOperations.contains("UPO"))
  private static Stream<Arguments> updateOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_NOTFOUND, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INTERNAL, TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("updateOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String transactionId) throws Exception {

    setupUpdateOrderErrorScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.UpdateOrderRequest request = buildUpdateOrderRequest(fileName, transactionId);
      try {
        grpcClient.getStub().updateOrder(request);
        assertThat(false).as("Expected StatusRuntimeException").isTrue();
      } catch (StatusRuntimeException e) {
        assertThat(e.getMessage()).isNotEmpty();
      }

      await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
        validateErrorFromTheGrpcBackendScenario(fileName);
      });
    } finally {
      grpcClient.close();
    }
  }
#end

  // --- Helper methods ---

  private ${package}.order.grpc.UpdateOrderRequest buildUpdateOrderRequest(String fileName, String transactionId) throws Exception {
    String requestFile = UPDATEORDER_BASE_PATH_API.formatted("grpc") + fileName + ".pb.json";
    String requestJson = readResource(requestFile);

    ProtobufSerDe<${package}.order.grpc.UpdateOrderRequest> protobufSerDe = new ProtobufSerDe<>(${package}.order.grpc.UpdateOrderRequest.parser());
    ${package}.order.grpc.UpdateOrderRequest request = protobufSerDe.deserializeFromJson(requestJson);

    return ${package}.order.grpc.UpdateOrderRequest.newBuilder()
        .mergeFrom(request)
        .setTransactionId(transactionId)
        .build();
  }

}
