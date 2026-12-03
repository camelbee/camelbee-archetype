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
import ${package}.itest.GetOrderIntegrationTest;
import ${package}.utils.JsonSerDe;
import ${package}.utils.testdata.GetOrderDomainTestDataProducer.RequestScenarios;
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
 * Integration test for MCP interface GetOrder operation.
 */
#if( $framework.equals("SPRINGBOOT"))
class McpInterfaceGetOrderIntegrationTest extends GetOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class McpInterfaceGetOrderIntegrationTest extends GetOrderIntegrationTest {
#end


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

#if( $backendRestOperations.contains("GEO") || $backendSoapOperations.contains("GEO") || $backendGrpcOperations.contains("GEO"))
      wireMock.resetRequests();
#end
  }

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
  void given_ValidOrderId_When_ListOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderSuccessScenario();

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("getOrder", buildToolArgs(orderId, salesChannel, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.content()).isNotEmpty();
          validateMcpOrderFromText(r.content().getFirst().asText().text());
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("getOrder", buildToolArgs(orderId, salesChannel, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.content()).isNotEmpty();
    validateMcpOrderFromText(((McpSchema.TextContent) result.content().getFirst()).text());
#end

    validateGetOrderSuccessScenario(fileName, orderId, salesChannel);
  }

  // =========================================================================
  // NOT FOUND
  // =========================================================================

  private static Stream<Arguments> getOrderNotFoundParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_SUCCESS_NOTFOUND_COMBINATION_1, "ONLINE", "111", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.GET_ORDER_SUCCESS_NOTFOUND_COMBINATION_2, "WHOLESALE", "1", TXID_FOR_SUCCESS)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderNotFoundParameters")
  void given_InValidOrderIdOrSalesChanel_When_GetOrderRouteCalled_Then_ResultIsNotFound(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderNotFoundScenario();

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("getOrder", buildToolArgs(orderId, salesChannel, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("getOrder", buildToolArgs(orderId, salesChannel, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateGetOrderNotFoundScenario(orderId, salesChannel);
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
  void given_InValidPathOrHeaderParameters_When_GetOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderBadRequestFromTheInterfaceScenario();

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("getOrder", buildToolArgs(orderId, salesChannel, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("getOrder", buildToolArgs(orderId, salesChannel, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateBadRequestFromTheInterfaceScenario();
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
  void given_ValidOrderId_When_ListOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderErrorFromTheRestBackendScenario();

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("getOrder", buildToolArgs(orderId, salesChannel, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("getOrder", buildToolArgs(orderId, salesChannel, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateErrorFromTheRestBackendScenario(orderId, salesChannel);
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
  void given_ValidOrderId_When_ListOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderSoapFaultFromTheSoapBackendScenario();

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("getOrder", buildToolArgs(orderId, salesChannel, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("getOrder", buildToolArgs(orderId, salesChannel, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, salesChannel);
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
  void given_ValidOrderId_When_ListOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderErrorFromTheGrpcBackendScenario();

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("getOrder", buildToolArgs(orderId, salesChannel, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("getOrder", buildToolArgs(orderId, salesChannel, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateErrorFromTheGrpcBackendScenario(fileName, orderId, salesChannel);
  }
#end

  // =========================================================================
  // HELPERS
  // =========================================================================

  private Map<String, Object> buildToolArgs(String orderId, String salesChannel, String transactionId) {
    return Map.of(
        "id", orderId,
        "salesChannel", salesChannel,
        "transactionId", transactionId
    );
  }

  private void validateMcpOrderFromText(String resultText) {
    try {
      JsonSerDe<${package}.model.api.mcp.Order> jsonOrderSerDe =
          new JsonSerDe<>(new TypeReference<>() {});
      ${package}.model.api.mcp.Order order = jsonOrderSerDe.deserialize(resultText);

      List<String> itemIds = order.getItems().stream()
          .map(${package}.model.api.mcp.OrderItem::getId).toList();

      assertThat(order.getOrderDate()).isNotNull();
      assertThat(order.getLastUpdateTimestamp()).isNotNull();
      assertThat(itemIds).hasSize(5);
      assertThat(itemIds).allMatch(Objects::nonNull);
    } catch (Exception e) {
      throw new RuntimeException("Failed to validate MCP order response", e);
    }
  }

}
