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
import ${package}.itest.ListOrdersIntegrationTest;
import ${package}.utils.JsonSerDe;
import ${package}.utils.testdata.ListOrdersDomainTestDataProducer.RequestScenarios;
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
import java.util.stream.Collectors;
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
 * Integration test for MCP interface ListOrders operation.
 */
#if( $framework.equals("SPRINGBOOT"))
class McpInterfaceListOrdersIntegrationTest extends ListOrdersIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class McpInterfaceListOrdersIntegrationTest extends ListOrdersIntegrationTest {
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

#if( $backendRestOperations.contains("LSO") || $backendSoapOperations.contains("LSO") || $backendGrpcOperations.contains("LSO"))
      wireMock.resetRequests();
#end
  }

  // =========================================================================
  // SUCCESS
  // =========================================================================

  private static Stream<Arguments> listOrdersSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_3, "ONLINE", "3", "5", 2, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_4, "ONLINE", "4", "5", 0, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("listOrdersSuccessParameters")
  void given_ValidQueryParameters_When_ListOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String transactionId) throws Exception {

    setupListOrdersSuccessScenario();

#if($backendCassandraOperations.contains("LSO") || $backendMongoDbOperations.contains("LSO") || $backendAwsDynamoDbOperations.contains("LSO"))
    // Cursor-based backends restart from beginning when cursor is empty on page > 1, skip size assertion
    final boolean validateSize = Integer.parseInt(page) <= 1 || !lastNextCursor.isEmpty();
#else
    final boolean validateSize = true;
#end

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("listOrders", buildToolArgs(salesChannel, page, pageSize, transactionId), r -> {
          assertThat(r).isNotNull();

          // Concatenate all text content
          String jsonArrayText = "[" + r.content().stream()
              .map(content -> content.asText().text())
              .collect(Collectors.joining(",")) + "]";

        if (validateSize) {
          validateMcpOrdersFromText(jsonArrayText, expectedOrders);
        }

        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("listOrders", buildToolArgs(salesChannel, page, pageSize, transactionId)));
    assertThat(result).isNotNull();

    if (validateSize) {
      validateMcpOrdersFromText(((McpSchema.TextContent) result.content().getFirst()).text(), expectedOrders);
    }
#end

    validateListOrdersSuccessScenario(fileName, page, pageSize, salesChannel, expectedOrders);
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
  void given_InValidQueryParameters_When_ListOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String transactionId) throws Exception {

    setupListOrdersBadRequestFromTheInterfaceScenario();

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("listOrders", buildToolArgs(salesChannel, "1", "5", transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("listOrders", buildToolArgs(salesChannel, "1", "5", transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateBadRequestFromTheInterfaceScenario();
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
  void given_ValidQueryParameters_When_ListOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String transactionId) throws Exception {

    setupListOrdersErrorFromTheRestBackendScenario();

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("listOrders", buildToolArgs(salesChannel, page, pageSize, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("listOrders", buildToolArgs(salesChannel, page, pageSize, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateErrorFromTheRestBackendScenario(page, pageSize, salesChannel);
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
  void given_ValidQueryParameters_When_ListOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String transactionId) throws Exception {

    setupListOrdersSoapFaultFromTheSoapBackendScenario();

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("listOrders", buildToolArgs(salesChannel, page, pageSize, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("listOrders", buildToolArgs(salesChannel, page, pageSize, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateSoapFaultFromTheSoapBackendScenario(fileName, page, pageSize, salesChannel, expectedOrders);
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
  void given_ValidQueryParameters_When_ListOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String transactionId) throws Exception {

    setupListOrdersErrorFromTheGrpcBackendScenario();

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("listOrders", buildToolArgs(salesChannel, page, pageSize, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("listOrders", buildToolArgs(salesChannel, page, pageSize, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateErrorFromTheGrpcBackendScenario(fileName, page, pageSize, salesChannel, expectedOrders);
  }
#end

  // =========================================================================
  // HELPERS
  // =========================================================================

  private Map<String, Object> buildToolArgs(String salesChannel, String page, String pageSize, String transactionId) {
    return Map.of(
        "salesChannel", salesChannel,
        "page", Integer.parseInt(page),
        "pageSize", Integer.parseInt(pageSize),
        "transactionId", transactionId,
        "cursor", lastNextCursor != null ? lastNextCursor : ""
    );
  }

  private void validateMcpOrdersFromText(String resultText, int expectedOrder) {
    try {
      JsonSerDe<List<${package}.model.api.mcp.Order>> jsonOrdersSerDe = new JsonSerDe<>(new TypeReference<>() {
      });

      List<${package}.model.api.mcp.Order> orders = jsonOrdersSerDe.deserialize(resultText);

      assertThat(orders).hasSize(expectedOrder);
    } catch (Exception e) {
      throw new RuntimeException("Failed to validate MCP orders response", e);
    }
  }

}
