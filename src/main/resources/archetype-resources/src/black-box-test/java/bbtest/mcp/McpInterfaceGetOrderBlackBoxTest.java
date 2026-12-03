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

import ${package}.bbtest.GetOrderBlackBoxTest;
import ${package}.utils.clients.McpTestClient;
import ${package}.utils.testdata.GetOrderDomainTestDataProducer.RequestScenarios;
import java.util.stream.Stream;
import java.time.Duration;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Black-box test for MCP interface GetOrder operation.
 * Tests the fully dockerized application from the outside using MCP protocol.
 * Mirrors McpInterfaceGetOrderIntegrationTest but uses McpTestClient instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class McpInterfaceGetOrderBlackBoxTest extends GetOrderBlackBoxTest {

  // =========================================================================
  // SUCCESS
  // =========================================================================

  private static Stream<Arguments> getOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderSuccessParameters")
  void given_ValidOrderId_When_McpGetOrderCalled_Then_ResultIsSuccess(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {
    setupGetOrderSuccessScenario();

    var mcpClient = new McpTestClient();
    try {
      java.util.Map<String, Object> args = new java.util.HashMap<>();
      args.put("id", orderId);
      args.put("salesChannel", salesChannel);
      args.put("transactionId", transactionId);
      var result = mcpClient.callTool("getOrder", args);

      assertThat(result).isNotNull();
      assertThat(result.content()).isNotEmpty();

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateGetOrderSuccessScenario();
      });
    } finally {
      mcpClient.close();
    }
  }

  // =========================================================================
  // BAD REQUEST FROM INTERFACE
  // =========================================================================

  private static Stream<Arguments> getOrderBadPathOrQueryFromTheInterfaceParameters() {
    return Stream.of(
        arguments("getorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", TXID_FOR_SUCCESS),
        arguments("getorder-emptysaleschannel-error-400-request", "", "1", TXID_FOR_SUCCESS),
        arguments("getorder-invalidsaleschannel-error-400-request", "AONLINE", "1", TXID_FOR_SUCCESS)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderBadPathOrQueryFromTheInterfaceParameters")
  void given_InValidPathOrHeaderParameters_When_McpGetOrderCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {
    setupGetOrderErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      java.util.Map<String, Object> args = new java.util.HashMap<>();
      args.put("id", orderId);
      args.put("salesChannel", salesChannel);
      args.put("transactionId", transactionId);
      var result = mcpClient.callTool("getOrder", args);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateGetOrderBadRequestScenario();
      });
    } finally {
      mcpClient.close();
    }
  }

#if($backendRestOperations.contains("GEO"))
  // =========================================================================
  // REST BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> getOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_REST_500_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderErrorFromTheRestBackendParameters")
  void given_ValidOrderId_When_McpGetOrderCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {
    setupGetOrderErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      java.util.Map<String, Object> args = new java.util.HashMap<>();
      args.put("id", orderId);
      args.put("salesChannel", salesChannel);
      args.put("transactionId", transactionId);
      var result = mcpClient.callTool("getOrder", args);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateErrorFromTheRestBackendScenario(fileName);
      });
    } finally {
      mcpClient.close();
    }
  }
#end

#if($backendSoapOperations.contains("GEO"))
  // =========================================================================
  // SOAP BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> getOrderErrorFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderErrorFromTheSoapBackendParameters")
  void given_ValidOrderId_When_McpGetOrderCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {
    setupGetOrderErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      java.util.Map<String, Object> args = new java.util.HashMap<>();
      args.put("id", orderId);
      args.put("salesChannel", salesChannel);
      args.put("transactionId", transactionId);
      var result = mcpClient.callTool("getOrder", args);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateSoapFaultFromTheSoapBackendScenario(fileName);
      });
    } finally {
      mcpClient.close();
    }
  }
#end

#if($backendGrpcOperations.contains("GEO"))
  // =========================================================================
  // GRPC BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> getOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "1", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "1", TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrderId_When_McpGetOrderCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {
    setupGetOrderErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      java.util.Map<String, Object> args = new java.util.HashMap<>();
      args.put("id", orderId);
      args.put("salesChannel", salesChannel);
      args.put("transactionId", transactionId);
      var result = mcpClient.callTool("getOrder", args);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateErrorFromTheGrpcBackendScenario(fileName);
      });
    } finally {
      mcpClient.close();
    }
  }
#end
}
