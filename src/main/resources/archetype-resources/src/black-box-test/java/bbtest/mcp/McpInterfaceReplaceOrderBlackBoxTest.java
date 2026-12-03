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

import ${package}.bbtest.ReplaceOrderBlackBoxTest;
import ${package}.utils.clients.McpTestClient;
import ${package}.utils.testdata.ReplaceOrderDomainTestDataProducer.RequestScenarios;
import java.util.stream.Stream;
import java.time.Duration;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Black-box test for MCP interface ReplaceOrder operation.
 * Tests the fully dockerized application from the outside using MCP protocol.
 * Mirrors McpInterfaceReplaceOrderIntegrationTest but uses McpTestClient instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class McpInterfaceReplaceOrderBlackBoxTest extends ReplaceOrderBlackBoxTest {

  // =========================================================================
  // SUCCESS
  // =========================================================================

  private static Stream<Arguments> replaceOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "1", TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderSuccessParameters")
  void given_ValidOrder_When_McpReplaceOrderCalled_Then_ResultIsSuccess(
      String fileName, String orderId, String transactionId) throws Exception {
    setupReplaceOrderSuccessScenario(fileName);

    var mcpClient = new McpTestClient();
    try {
      var result = mcpClient.callToolWithOrderNamed("replaceOrder", "order",
          "/data/inttest/api/mcp/replaceorder/" + fileName + ".json",
          transactionId);

      assertThat(result).isNotNull();
      assertThat(result.content()).isNotEmpty();

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateReplaceOrderSuccessScenario(fileName);
      });
    } finally {
      mcpClient.close();
    }
  }

  // =========================================================================
  // BAD REQUEST FROM INTERFACE
  // =========================================================================

  private static Stream<Arguments> replaceOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", TXID_FOR_SUCCESS)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderBadRequestFromTheInterfaceParameters")
  void given_InValidOrder_When_McpReplaceOrderCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String orderId, String transactionId) throws Exception {
    setupReplaceOrderErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      var result = mcpClient.callToolWithOrderNamed("replaceOrder", "order",
          "/data/inttest/api/mcp/replaceorder/" + fileName + ".json",
          transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateReplaceOrderBadRequestScenario();
      });
    } finally {
      mcpClient.close();
    }
  }

#if($backendRestOperations.contains("REO"))
  // =========================================================================
  // REST BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> replaceOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", TXID_FOR_REST_500_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_McpReplaceOrderCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String orderId, String transactionId) throws Exception {
    setupReplaceOrderErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      var result = mcpClient.callToolWithOrderNamed("replaceOrder", "order",
          "/data/inttest/api/mcp/replaceorder/" + fileName + ".json",
          transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateErrorFromTheRestBackendScenario(fileName);
      });
    } finally {
      mcpClient.close();
    }
  }
#end

#if($backendSoapOperations.contains("REO"))
  // =========================================================================
  // SOAP BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> replaceOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_McpReplaceOrderCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String orderId, String transactionId) throws Exception {
    setupReplaceOrderErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      var result = mcpClient.callToolWithOrderNamed("replaceOrder", "order",
          "/data/inttest/api/mcp/replaceorder/" + fileName + ".json",
          transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateSoapFaultFromTheSoapBackendScenario(fileName);
      });
    } finally {
      mcpClient.close();
    }
  }
#end

#if($backendGrpcOperations.contains("REO"))
  // =========================================================================
  // GRPC BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> replaceOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_McpReplaceOrderCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String orderId, String transactionId) throws Exception {
    setupReplaceOrderErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      var result = mcpClient.callToolWithOrderNamed("replaceOrder", "order",
          "/data/inttest/api/mcp/replaceorder/" + fileName + ".json",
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
