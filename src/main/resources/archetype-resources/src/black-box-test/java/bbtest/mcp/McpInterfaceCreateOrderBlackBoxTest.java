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

import ${package}.bbtest.CreateOrderBlackBoxTest;
import ${package}.utils.clients.McpTestClient;
import ${package}.utils.testdata.CreateOrderDomainTestDataProducer.RequestScenarios;
import java.util.stream.Stream;
import java.time.Duration;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Black-box test for MCP interface CreateOrder operation.
 * Tests the fully dockerized application from the outside using MCP protocol.
 * Mirrors McpInterfaceCreateOrderIntegrationTest but uses McpTestClient instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class McpInterfaceCreateOrderBlackBoxTest extends CreateOrderBlackBoxTest {

  // =========================================================================
  // SUCCESS
  // =========================================================================

  private static Stream<Arguments> createOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDER_SUCCESS, TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderSuccessParameters")
  void given_ValidOrder_When_McpCreateOrderCalled_Then_ResultIsSuccess(String fileName, String transactionId) throws Exception {
    setupCreateOrderSuccessScenario(fileName);

    var mcpClient = new McpTestClient();
    try {
      var result = mcpClient.callToolWithOrderNamed("createOrder", "order",
          "/data/inttest/api/mcp/createorder/" + fileName + ".json",
          transactionId);

      assertThat(result).isNotNull();
      assertThat(result.content()).isNotEmpty();

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateCreateOrderSuccessScenario(fileName);
      });
    } finally {
      mcpClient.close();
    }
  }

  // =========================================================================
  // BAD REQUEST FROM INTERFACE
  // =========================================================================

  private static Stream<Arguments> createOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDER_ERROR_NO_ITEMS, TXID_FOR_SUCCESS)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderBadRequestFromTheInterfaceParameters")
  void given_InValidOrder_When_McpCreateOrderCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String transactionId) throws Exception {
    setupCreateOrderErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      var result = mcpClient.callToolWithOrderNamed("createOrder", "order",
          "/data/inttest/api/mcp/createorder/" + fileName + ".json",
          transactionId);

      // MCP returns isError for bad requests
      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateCreateOrderBadRequestScenario();
      });
    } finally {
      mcpClient.close();
    }
  }

#if($backendRestOperations.contains("CRO"))
  // =========================================================================
  // REST BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> createOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_500, TXID_FOR_REST_500_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_McpCreateOrderCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String transactionId) throws Exception {
    setupCreateOrderErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      var result = mcpClient.callToolWithOrderNamed("createOrder", "order",
          "/data/inttest/api/mcp/createorder/" + fileName + ".json",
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

  private static Stream<Arguments> createOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_CLIENT_ERROR, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_SERVER_ERROR, TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_McpCreateOrderCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String transactionId) throws Exception {
    setupCreateOrderErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      var result = mcpClient.callToolWithOrderNamed("createOrder", "order",
          "/data/inttest/api/mcp/createorder/" + fileName + ".json",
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

  private static Stream<Arguments> createOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_NOTFOUND, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INTERNAL, TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_McpCreateOrderCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String transactionId) throws Exception {
    setupCreateOrderErrorScenario();

    var mcpClient = new McpTestClient();
    try {
      var result = mcpClient.callToolWithOrderNamed("createOrder", "order",
          "/data/inttest/api/mcp/createorder/" + fileName + ".json",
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
