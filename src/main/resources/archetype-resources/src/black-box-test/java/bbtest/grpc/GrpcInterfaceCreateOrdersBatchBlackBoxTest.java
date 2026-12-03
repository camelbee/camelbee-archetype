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

import ${package}.bbtest.CreateOrdersBatchBlackBoxTest;
import ${package}.utils.clients.GrpcClient;
import ${package}.utils.ProtobufSerDe;
import ${package}.utils.testdata.CreateOrdersBatchDomainTestDataProducer.RequestScenarios;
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
 * Black-box test for gRPC interface CreateOrdersBatch operation.
 * Mirrors GrpcInterfaceCreateOrdersBatchIntegrationTest but uses GrpcClient instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class GrpcInterfaceCreateOrdersBatchBlackBoxTest extends CreateOrdersBatchBlackBoxTest {

  static final String CREATEORDERSBATCH_BASE_PATH_API = BASE_PATH_API + "%s/createordersbatch/";

  private static Stream<Arguments> createOrdersBatchSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchSuccessParameters")
  void given_ValidOrders_When_CreateOrdersBatchRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String transactionId) throws Exception {

    setupCreateOrdersBatchSuccessScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.CreateOrdersBatchRequest request = buildCreateOrdersBatchRequest(fileName, transactionId);
      ${package}.order.grpc.CreateOrdersBatchResponse response = grpcClient.getStub().createOrdersBatch(request);

      assertThat(response).isNotNull();
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
      assertThat(response.getOrdersList()).hasSize(3);
#end

      // Allow async backends to complete
      await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
        validateCreateOrdersBatchSuccessScenario();
      });
    } finally {
      grpcClient.close();
    }
  }

  private static Stream<Arguments> createOrdersBatchBadRequestFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchBadRequestFromTheInterfaceParameters")
  void given_InValidOrders_When_CreateOrdersBatchRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String transactionId) throws Exception {

    setupCreateOrdersBatchErrorScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.CreateOrdersBatchRequest request = buildCreateOrdersBatchRequest(fileName, transactionId);
      try {
        grpcClient.getStub().createOrdersBatch(request);
        assertThat(false).as("Expected StatusRuntimeException").isTrue();
      } catch (StatusRuntimeException e) {
        assertThat(e.getMessage()).isNotEmpty();
      }

      validateCreateOrdersBatchBadRequestScenario();
    } finally {
      grpcClient.close();
    }
  }

#if($backendRestOperations.contains("CRO"))
  private static Stream<Arguments> createOrdersBatchErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, TXID_FOR_REST_500_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchErrorFromTheRestBackendParameters")
  void given_ValidOrders_When_CreateOrdersBatchRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String transactionId) throws Exception {

    setupCreateOrdersBatchErrorScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.CreateOrdersBatchRequest request = buildCreateOrdersBatchRequest(fileName, transactionId);
      try {
        grpcClient.getStub().createOrdersBatch(request);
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
  private static Stream<Arguments> createOrdersBatchSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrders_When_CreateOrdersBatchRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String transactionId) throws Exception {

    setupCreateOrdersBatchErrorScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.CreateOrdersBatchRequest request = buildCreateOrdersBatchRequest(fileName, transactionId);
      try {
        grpcClient.getStub().createOrdersBatch(request);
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
  private static Stream<Arguments> createOrdersBatchErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchErrorFromTheGrpcBackendParameters")
  void given_ValidOrders_When_CreateOrdersBatchRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String transactionId) throws Exception {

    setupCreateOrdersBatchErrorScenario();

    var grpcClient = new GrpcClient();
    try {
      grpcClient.connect();

      ${package}.order.grpc.CreateOrdersBatchRequest request = buildCreateOrdersBatchRequest(fileName, transactionId);
      try {
        grpcClient.getStub().createOrdersBatch(request);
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

  private ${package}.order.grpc.CreateOrdersBatchRequest buildCreateOrdersBatchRequest(String fileName, String transactionId) throws Exception {
    String requestFile = CREATEORDERSBATCH_BASE_PATH_API.formatted("grpc") + fileName + ".pb.json";
    String requestJson = readResource(requestFile);

    ProtobufSerDe<${package}.order.grpc.CreateOrdersBatchRequest> protobufSerDe = new ProtobufSerDe<>(${package}.order.grpc.CreateOrdersBatchRequest.parser());
    ${package}.order.grpc.CreateOrdersBatchRequest request = protobufSerDe.deserializeFromJson(requestJson);

    return ${package}.order.grpc.CreateOrdersBatchRequest.newBuilder()
        .mergeFrom(request)
        .setTransactionId(transactionId)
        .build();
  }

}
