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

import ${package}.bbtest.ListOrdersBlackBoxTest;
import ${package}.utils.clients.McpTestClient;
import ${package}.utils.testdata.ListOrdersDomainTestDataProducer.RequestScenarios;
import java.util.stream.Stream;
import java.time.Duration;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Black-box test for MCP interface ListOrders operation.
 * Tests the fully dockerized application from the outside using MCP protocol.
 * Mirrors McpInterfaceListOrdersIntegrationTest but uses McpTestClient instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class McpInterfaceListOrdersBlackBoxTest extends ListOrdersBlackBoxTest {

  // =========================================================================
  // SUCCESS
  // =========================================================================

  private static Stream<Arguments> listOrdersSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("listOrdersSuccessParameters")
  void given_ValidQueryParameters_When_McpListOrdersCalled_Then_ResultIsSuccess(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String transactionId) throws Exception {
    setupListOrdersSuccessScenario();

    var mcpClient = new McpTestClient();
    try {
      java.util.Map<String, Object> args = new java.util.HashMap<>();
      args.put("salesChannel", salesChannel);
      args.put("page", Integer.parseInt(page));
      args.put("pageSize", Integer.parseInt(pageSize));
      args.put("cursor", "");
      args.put("transactionId", transactionId);
      var result = mcpClient.callTool("listOrders", args);

      assertThat(result).isNotNull();
      assertThat(result.content()).isNotEmpty();

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateListOrdersSuccessScenario(0);
      });
    } finally {
      mcpClient.close();
    }
  }

  // =========================================================================
  // BAD REQUEST FROM INTERFACE
  // =========================================================================

  private static Stream<Arguments> listOrdersBadHeaderFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.LIST_ORDERS_ERROR_EMPTY_SALES_CHANNEL, "", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_INVALID_SALES_CHANNEL, "INVALID", TXID_FOR_SUCCESS)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("listOrdersBadHeaderFromTheInterfaceParameters")
  void given_InValidQueryParameters_When_McpListOrdersCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String transactionId) throws Exception {
    setupListOrdersErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      java.util.Map<String, Object> args = new java.util.HashMap<>();
      args.put("salesChannel", salesChannel);
      args.put("page", 1);
      args.put("pageSize", 5);
      args.put("cursor", "");
      args.put("transactionId", transactionId);
      var result = mcpClient.callTool("listOrders", args);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateListOrdersBadRequestScenario();
      });
    } finally {
      mcpClient.close();
    }
  }

#if($backendRestOperations.contains("LSO"))
  // =========================================================================
  // REST BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> listOrdersErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_3, "ONLINE", "3", "5", 5, TXID_FOR_REST_500_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("listOrdersErrorFromTheRestBackendParameters")
  void given_ValidQueryParameters_When_McpListOrdersCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String transactionId) throws Exception {
    setupListOrdersErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      java.util.Map<String, Object> args = new java.util.HashMap<>();
      args.put("salesChannel", salesChannel);
      args.put("page", Integer.parseInt(page));
      args.put("pageSize", Integer.parseInt(pageSize));
      args.put("cursor", "");
      args.put("transactionId", transactionId);
      var result = mcpClient.callTool("listOrders", args);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateErrorFromTheRestBackendScenario(fileName);
      });
    } finally {
      mcpClient.close();
    }
  }
#end

#if($backendSoapOperations.contains("LSO"))
  // =========================================================================
  // SOAP BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> listOrdersErrorFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("listOrdersErrorFromTheSoapBackendParameters")
  void given_ValidQueryParameters_When_McpListOrdersCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String transactionId) throws Exception {
    setupListOrdersErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      java.util.Map<String, Object> args = new java.util.HashMap<>();
      args.put("salesChannel", salesChannel);
      args.put("page", Integer.parseInt(page));
      args.put("pageSize", Integer.parseInt(pageSize));
      args.put("cursor", "");
      args.put("transactionId", transactionId);
      var result = mcpClient.callTool("listOrders", args);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateSoapFaultFromTheSoapBackendScenario(fileName);
      });
    } finally {
      mcpClient.close();
    }
  }
#end

#if($backendGrpcOperations.contains("LSO"))
  // =========================================================================
  // GRPC BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> listOrdersErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", "5", 5, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_NOTFOUND, "ONLINE", "1", "5", 5, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INTERNAL, "ONLINE", "1", "5", 5, TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("listOrdersErrorFromTheGrpcBackendParameters")
  void given_ValidQueryParameters_When_McpListOrdersCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String transactionId) throws Exception {
    setupListOrdersErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      java.util.Map<String, Object> args = new java.util.HashMap<>();
      args.put("salesChannel", salesChannel);
      args.put("page", Integer.parseInt(page));
      args.put("pageSize", Integer.parseInt(pageSize));
      args.put("cursor", "");
      args.put("transactionId", transactionId);
      var result = mcpClient.callTool("listOrders", args);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateErrorFromTheGrpcBackendScenario(fileName);
      });
    } finally {
      mcpClient.close();
    }
  }
#end
}
