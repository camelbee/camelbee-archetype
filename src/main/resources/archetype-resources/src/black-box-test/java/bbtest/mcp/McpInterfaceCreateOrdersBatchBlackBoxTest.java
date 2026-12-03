#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest.mcp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import ${package}.bbtest.CreateOrdersBatchBlackBoxTest;
import ${package}.utils.clients.McpTestClient;
import ${package}.utils.testdata.CreateOrdersBatchDomainTestDataProducer.RequestScenarios;
import java.util.stream.Stream;
import java.time.Duration;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Black-box test for MCP interface CreateOrdersBatch operation.
 * Tests the fully dockerized application from the outside using MCP protocol.
 * Mirrors McpInterfaceCreateOrdersBatchIntegrationTest but uses McpTestClient instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class McpInterfaceCreateOrdersBatchBlackBoxTest extends CreateOrdersBatchBlackBoxTest {

  // =========================================================================
  // SUCCESS
  // =========================================================================

  private static Stream<Arguments> createOrdersBatchSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchSuccessParameters")
  void given_ValidOrders_When_McpCreateOrdersBatchCalled_Then_ResultIsSuccess(String fileName, String transactionId) throws Exception {
    setupCreateOrdersBatchSuccessScenario();

    var mcpClient = new McpTestClient();
    try {
      var result = mcpClient.callToolWithOrderNamed("batchCreateOrders", "orders",
          "/data/inttest/api/mcp/createordersbatch/" + fileName + ".json",
          transactionId);

      assertThat(result).isNotNull();
      assertThat(result.content()).isNotEmpty();

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateCreateOrdersBatchSuccessScenario();
      });
    } finally {
      mcpClient.close();
    }
  }

  // =========================================================================
  // BAD REQUEST FROM INTERFACE
  // =========================================================================

  private static Stream<Arguments> createOrdersBatchBadRequestFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, true, TXID_FOR_SUCCESS)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchBadRequestFromTheInterfaceParameters")
  void given_InValidOrders_When_McpCreateOrdersBatchCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, boolean globalErrorProcessorTriggered, String transactionId) throws Exception {
    setupCreateOrdersBatchErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      var result = mcpClient.callToolWithOrderNamed("batchCreateOrders", "orders",
          "/data/inttest/api/mcp/createordersbatch/" + fileName + ".json",
          transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        if (globalErrorProcessorTriggered) {
          validateCreateOrdersBatchBadRequestScenario();
        }
      });
    } finally {
      mcpClient.close();
    }
  }

#if($backendRestOperations.contains("CRO"))
  // =========================================================================
  // REST BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> createOrdersBatchErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, TXID_FOR_REST_500_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchErrorFromTheRestBackendParameters")
  void given_ValidOrders_When_McpCreateOrdersBatchCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String transactionId) throws Exception {
    setupCreateOrdersBatchErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      var result = mcpClient.callToolWithOrderNamed("batchCreateOrders", "orders",
          "/data/inttest/api/mcp/createordersbatch/" + fileName + ".json",
          transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateErrorFromTheRestBackendScenario(fileName);
      });
    } finally {
      mcpClient.close();
    }
  }
#end

#if($backendSoapOperations.contains("CRO"))
  // =========================================================================
  // SOAP BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> createOrdersBatchSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrders_When_McpCreateOrdersBatchCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String transactionId) throws Exception {
    setupCreateOrdersBatchErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      var result = mcpClient.callToolWithOrderNamed("batchCreateOrders", "orders",
          "/data/inttest/api/mcp/createordersbatch/" + fileName + ".json",
          transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateSoapFaultFromTheSoapBackendScenario(fileName);
      });
    } finally {
      mcpClient.close();
    }
  }
#end

#if($backendGrpcOperations.contains("CRO"))
  // =========================================================================
  // GRPC BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> createOrdersBatchErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchErrorFromTheGrpcBackendParameters")
  void given_ValidOrders_When_McpCreateOrdersBatchCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String transactionId) throws Exception {
    setupCreateOrdersBatchErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      var result = mcpClient.callToolWithOrderNamed("batchCreateOrders", "orders",
          "/data/inttest/api/mcp/createordersbatch/" + fileName + ".json",
          transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateErrorFromTheGrpcBackendScenario(fileName);
      });
    } finally {
      mcpClient.close();
    }
  }
#end
}
