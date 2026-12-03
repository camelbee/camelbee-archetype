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

import ${package}.bbtest.CreateOrderBlackBoxTest;
import ${package}.utils.clients.GrpcClient;
import ${package}.utils.ProtobufSerDe;
import ${package}.utils.testdata.CreateOrderDomainTestDataProducer.RequestScenarios;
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
 * Black-box test for gRPC interface CreateOrder operation.
 * Mirrors GrpcInterfaceCreateOrderIntegrationTest but uses GrpcClient instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class GrpcInterfaceCreateOrderBlackBoxTest extends CreateOrderBlackBoxTest {

  private static Stream<Arguments> createOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDER_SUCCESS, TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderSuccessParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String transactionId) throws Exception {

    setupCreateOrderSuccessScenario(fileName);

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.CreateOrderRequest request = buildCreateOrderRequest(fileName, transactionId);
      ${package}.order.grpc.CreateOrderResponse response = grpcClient.getStub().createOrder(request);

      assertThat(response).isNotNull();
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
      assertThat(response.getOrder().getId()).isNotEmpty();
      assertThat(response.getOrder().getItemsList()).hasSize(10);
#end

      // Allow async backends to complete
      await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
        validateCreateOrderSuccessScenario(fileName);
      });
    } finally {
      grpcClient.close();
    }
  }

  private static Stream<Arguments> createOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDER_ERROR_NO_ITEMS, TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderBadRequestFromTheInterfaceParameters")
  void given_InValidOrder_When_CreateOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String transactionId) throws Exception {

    setupCreateOrderErrorScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.CreateOrderRequest request = buildCreateOrderRequest(fileName, transactionId);
      try {
        grpcClient.getStub().createOrder(request);
        assertThat(false).as("Expected StatusRuntimeException").isTrue();
      } catch (StatusRuntimeException e) {
        assertThat(e.getMessage()).isNotEmpty();
      }

      validateCreateOrderBadRequestScenario();
    } finally {
      grpcClient.close();
    }
  }

#if($backendRestOperations.contains("CRO"))
  private static Stream<Arguments> createOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_500, TXID_FOR_REST_500_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String transactionId) throws Exception {

    setupCreateOrderErrorScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.CreateOrderRequest request = buildCreateOrderRequest(fileName, transactionId);
      try {
        grpcClient.getStub().createOrder(request);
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

#if($backendSoapOperations.contains("CRO"))
  private static Stream<Arguments> createOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_CLIENT_ERROR, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_SERVER_ERROR, TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String transactionId) throws Exception {

    setupCreateOrderErrorScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.CreateOrderRequest request = buildCreateOrderRequest(fileName, transactionId);
      try {
        grpcClient.getStub().createOrder(request);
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

#if($backendGrpcOperations.contains("CRO"))
  private static Stream<Arguments> createOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_NOTFOUND, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INTERNAL, TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String transactionId) throws Exception {

    setupCreateOrderErrorScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.CreateOrderRequest request = buildCreateOrderRequest(fileName, transactionId);
      try {
        grpcClient.getStub().createOrder(request);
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

  private ${package}.order.grpc.CreateOrderRequest buildCreateOrderRequest(String fileName, String transactionId) throws Exception {
    String requestFile = CREATEORDER_BASE_PATH_API.formatted("grpc") + fileName + ".pb.json";
    String requestJson = readResource(requestFile);

    ProtobufSerDe<${package}.order.grpc.CreateOrderRequest> protobufSerDe = new ProtobufSerDe<>(${package}.order.grpc.CreateOrderRequest.parser());
    ${package}.order.grpc.CreateOrderRequest request = protobufSerDe.deserializeFromJson(requestJson);

    return ${package}.order.grpc.CreateOrderRequest.newBuilder()
        .mergeFrom(request)
        .setTransactionId(transactionId)
        .build();
  }

}
