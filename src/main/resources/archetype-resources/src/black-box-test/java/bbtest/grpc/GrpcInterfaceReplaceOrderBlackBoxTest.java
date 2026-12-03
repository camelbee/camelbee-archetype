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

import ${package}.bbtest.ReplaceOrderBlackBoxTest;
import ${package}.utils.clients.GrpcClient;
import ${package}.utils.ProtobufSerDe;
import ${package}.utils.testdata.ReplaceOrderDomainTestDataProducer.RequestScenarios;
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
 * Black-box test for gRPC interface ReplaceOrder operation.
 * Mirrors GrpcInterfaceReplaceOrderIntegrationTest but uses GrpcClient instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class GrpcInterfaceReplaceOrderBlackBoxTest extends ReplaceOrderBlackBoxTest {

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

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.ReplaceOrderRequest request = buildReplaceOrderRequest(fileName, transactionId);
      ${package}.order.grpc.ReplaceOrderResponse response = grpcClient.getStub().replaceOrder(request);

      assertThat(response).isNotNull();
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
      assertThat(response.getOrder().getId()).isNotEmpty();
      assertThat(response.getOrder().getItemsList()).hasSize(10);
#end

      // Allow async backends to complete
      await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
        validateReplaceOrderSuccessScenario(fileName);
      });
    } finally {
      grpcClient.close();
    }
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

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.ReplaceOrderRequest request = buildReplaceOrderRequest(fileName, transactionId);
      try {
        grpcClient.getStub().replaceOrder(request);
        assertThat(false).as("Expected StatusRuntimeException").isTrue();
      } catch (StatusRuntimeException e) {
        assertThat(e.getMessage()).isNotEmpty();
      }

      validateReplaceOrderBadRequestScenario();
    } finally {
      grpcClient.close();
    }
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

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.ReplaceOrderRequest request = buildReplaceOrderRequest(fileName, transactionId);
      try {
        grpcClient.getStub().replaceOrder(request);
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

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.ReplaceOrderRequest request = buildReplaceOrderRequest(fileName, transactionId);
      try {
        grpcClient.getStub().replaceOrder(request);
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

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.ReplaceOrderRequest request = buildReplaceOrderRequest(fileName, transactionId);
      try {
        grpcClient.getStub().replaceOrder(request);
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

  private ${package}.order.grpc.ReplaceOrderRequest buildReplaceOrderRequest(String fileName, String transactionId) throws Exception {
    String requestFile = REPLACEORDER_BASE_PATH_API.formatted("grpc") + fileName + ".pb.json";
    String requestJson = readResource(requestFile);

    ProtobufSerDe<${package}.order.grpc.ReplaceOrderRequest> protobufSerDe = new ProtobufSerDe<>(${package}.order.grpc.ReplaceOrderRequest.parser());
    ${package}.order.grpc.ReplaceOrderRequest request = protobufSerDe.deserializeFromJson(requestJson);

    return ${package}.order.grpc.ReplaceOrderRequest.newBuilder()
        .mergeFrom(request)
        .setTransactionId(transactionId)
        .build();
  }

}
