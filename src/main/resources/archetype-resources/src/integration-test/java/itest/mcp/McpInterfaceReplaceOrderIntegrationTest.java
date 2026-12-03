#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.mcp;

import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.fasterxml.jackson.core.type.TypeReference;
import ${package}.itest.ReplaceOrderIntegrationTest;
import ${package}.utils.JsonSerDe;
import ${package}.utils.testdata.ReplaceOrderDomainTestDataProducer.RequestScenarios;
#if( $framework.equals("QUARKUS"))
import io.quarkiverse.mcp.server.test.McpAssured;
import io.quarkiverse.mcp.server.test.McpAssured.McpStreamableTestClient;
#if( $interfaceMcpDetails.contains("OAUTH"))
import io.vertx.core.MultiMap;
#end
#elseif( $framework.equals("SPRINGBOOT"))
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import org.springframework.boot.test.web.server.LocalServerPort;
#end
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
#if( $framework.equals("QUARKUS"))
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import ${package}.itest.IntegrationTestProfile;
#end

/**
 * Integration test for MCP interface ReplaceOrder operation.
 */
#if( $framework.equals("SPRINGBOOT"))
class McpInterfaceReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class McpInterfaceReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
#end

  private static final int INTERFACE_RETRY_COUNT = 1;
  private static final JsonSerDe<Map<String, Object>> REQUEST_SERDE =
      new JsonSerDe<>(new TypeReference<>() {});

#if( $framework.equals("QUARKUS"))
  McpStreamableTestClient client;
#elseif( $framework.equals("SPRINGBOOT"))

  @LocalServerPort
  int port;

  McpSyncClient client;
#end


  @BeforeAll
  public void setup() throws Exception {
    super.setup();
  }

  @BeforeEach
  public void setupEndpoints() throws Exception {

#if( $framework.equals("QUARKUS"))
      client = McpAssured.newStreamableClient()
#if( $interfaceMcpDetails.contains("OAUTH"))
        .setAdditionalHeaders(message ->
        MultiMap.caseInsensitiveMultiMap()
            .add("Authorization", "Bearer " + obtainAccessToken(CLIENT_ID, CLIENT_SECRET))
    )
#end
        .build();
    client.connect();
#elseif( $framework.equals("SPRINGBOOT"))
    HttpClientStreamableHttpTransport transport = HttpClientStreamableHttpTransport
        .builder("http://localhost:" + port + "/mcp")
#if( $interfaceMcpDetails.contains("OAUTH"))
        .httpRequestCustomizer((builder, method, uri, body, context) ->
            builder.header("Authorization", "Bearer " + obtainAccessToken(CLIENT_ID, CLIENT_SECRET))
        )
#end
        .build();
    client = McpClient.sync(transport).build();
    client.initialize();
#end

#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendGrpcOperations.contains("REO"))
      wireMock.resetRequests();
#end
  }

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
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String orderId, String transactionId) throws Exception {

    setupReplaceOrderSuccessScenario(fileName);

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("replaceOrder", buildToolArgs(fileName, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.content()).isNotEmpty();
          validateMcpOrderFromText(r.content().getFirst().asText().text());
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("replaceOrder", buildToolArgs(fileName, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.content()).isNotEmpty();
    validateMcpOrderFromText(((McpSchema.TextContent) result.content().getFirst()).text());
#end

    validateReplaceOrderSuccessScenario(fileName, orderId);
  }

  // =========================================================================
  // BAD REQUEST FROM INTERFACE
  // =========================================================================

  private static Stream<Arguments> replaceOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", true, TXID_FOR_SUCCESS)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderBadRequestFromTheInterfaceParameters")
  void given_InValidOrder_When_ReplaceOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String orderId, boolean globalErrorHandlerUsed, String transactionId) throws Exception {

    setupReplaceOrderBadRequestFromTheInterfaceScenario(fileName, INTERFACE_RETRY_COUNT, globalErrorHandlerUsed);

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("replaceOrder", buildToolArgs(fileName, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("replaceOrder", buildToolArgs(fileName, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateBadRequestFromTheInterfaceScenario(fileName, orderId);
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
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String orderId, String transactionId) throws Exception {

    setupReplaceOrderErrorFromTheRestBackendScenario(INTERFACE_RETRY_COUNT, true);

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("replaceOrder", buildToolArgs(fileName, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("replaceOrder", buildToolArgs(fileName, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateErrorFromTheRestBackendScenario(fileName, orderId, INTERFACE_RETRY_COUNT);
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
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String orderId, String transactionId) throws Exception {

    setupReplaceOrderSoapFaultFromTheSoapBackendScenario(INTERFACE_RETRY_COUNT, true);

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("replaceOrder", buildToolArgs(fileName, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("replaceOrder", buildToolArgs(fileName, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, INTERFACE_RETRY_COUNT);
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
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String orderId, String transactionId) throws Exception {

    setupReplaceOrderErrorFromTheGrpcBackendScenario(INTERFACE_RETRY_COUNT, true);

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("replaceOrder", buildToolArgs(fileName, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("replaceOrder", buildToolArgs(fileName, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateErrorFromTheGrpcBackendScenario(fileName, orderId, INTERFACE_RETRY_COUNT);
  }
#end

  // =========================================================================
  // HELPERS
  // =========================================================================

  private Map<String, Object> buildToolArgs(String fileName, String transactionId) throws Exception {
    String requestFile = REPLACEORDER_BASE_PATH_API.formatted("mcp") + fileName + ".json";
    Map<String, Object> order = REQUEST_SERDE.deserialize(readResource(requestFile));
      return Map.of(
          "order", order,
          "transactionId", transactionId
      );
  }

  private void validateMcpOrderFromText(String resultText) {
    try {
      JsonSerDe<${package}.model.api.mcp.Order> jsonOrderSerDe =
          new JsonSerDe<>(new TypeReference<>() {});
      ${package}.model.api.mcp.Order order = jsonOrderSerDe.deserialize(resultText);

#if ($backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO"))
      List<String> itemIds = order.getItems().stream()
          .map(${package}.model.api.mcp.OrderItem::getId).toList();

      assertThat(order.getId()).isNotEmpty();
      assertThat(itemIds).hasSize(10);
      assertThat(itemIds).allMatch(Objects::nonNull);
#end
    } catch (Exception e) {
      throw new RuntimeException("Failed to validate MCP order response", e);
    }
  }

}
