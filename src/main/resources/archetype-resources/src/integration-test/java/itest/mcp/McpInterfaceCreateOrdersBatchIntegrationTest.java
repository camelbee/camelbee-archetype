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
import ${package}.itest.CreateOrdersBatchIntegrationTest;
import ${package}.utils.JsonSerDe;
import ${package}.utils.testdata.CreateOrdersBatchDomainTestDataProducer.RequestScenarios;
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
 * Integration test for MCP interface CreateOrdersBatch operation.
 */
#if( $framework.equals("SPRINGBOOT"))
class McpInterfaceCreateOrdersBatchIntegrationTest extends CreateOrdersBatchIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class McpInterfaceCreateOrdersBatchIntegrationTest extends CreateOrdersBatchIntegrationTest {
#end

  private static final int INTERFACE_RETRY_COUNT = 1;
  private static final JsonSerDe<List<Map<String, Object>>> REQUEST_SERDE =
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

#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO"))
      wireMock.resetRequests();
#end
  }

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
  void given_ValidOrder_When_CreateOrderBatchRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String transactionId) throws Exception {

    setupCreateOrdersBatchSuccessScenario();


#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("batchCreateOrders", buildToolArgs(fileName, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.content()).isNotEmpty();
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))

          // Concatenate all text content
          String jsonArrayText = "[" + r.content().stream()
              .map(content -> content.asText().text())
              .collect(Collectors.joining(",")) + "]";

          validateMcpOrdersFromText(jsonArrayText, 3);
#end
        })
        .thenAssertResults();

#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("batchCreateOrders", buildToolArgs(fileName, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.content()).isNotEmpty();
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))

    validateMcpOrdersFromText(((McpSchema.TextContent) result.content().getFirst()).text(), 3);
#end
#end

    validateCreateOrdersBatchSuccessScenario();
  }

  // =========================================================================
  // BAD REQUEST FROM INTERFACE
  // =========================================================================

  private static Stream<Arguments> createOrdersBatchBadRequestFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, true, TXID_FOR_SUCCESS),
        arguments("createordersbatch-interface-noorders-error-400-request", false, TXID_FOR_SUCCESS)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchBadRequestFromTheInterfaceParameters")
  void given_InValidOrder_When_CreateOrderBatchRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, boolean globalErrorProcessorTriggered, String transactionId) throws Exception {

    setupCreateOrdersBatchBadRequestFromTheInterfaceScenario(INTERFACE_RETRY_COUNT, true);

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("batchCreateOrders", buildToolArgs(fileName, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("batchCreateOrders", buildToolArgs(fileName, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    if (globalErrorProcessorTriggered) {
      validateCreateOrdersBatchBadRequestFromTheInterfaceScenario();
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
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String transactionId) throws Exception {

    setupCreateOrdersBatchErrorFromTheRestBackendScenario(INTERFACE_RETRY_COUNT, true);

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("batchCreateOrders", buildToolArgs(fileName, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("batchCreateOrders", buildToolArgs(fileName, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateCreateOrdersBatchErrorFromTheRestBackendScenario(INTERFACE_RETRY_COUNT);
  }
#end

#if($backendSoapOperations.contains("CRO"))
  // =========================================================================
  // SOAP BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> createOrderBatchSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderBatchSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String transactionId) throws Exception {

    setupCreateOrdersBatchSoapFaultFromTheSoapBackendScenario(INTERFACE_RETRY_COUNT, true);

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("batchCreateOrders", buildToolArgs(fileName, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("batchCreateOrders", buildToolArgs(fileName, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateCreateOrdersBatchSoapFaultFromTheSoapBackendScenario(INTERFACE_RETRY_COUNT);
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
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String transactionId) throws Exception {

    setupCreateOrdersBatchErrorFromTheGrpcBackendScenario(INTERFACE_RETRY_COUNT, true);

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("batchCreateOrders", buildToolArgs(fileName, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("batchCreateOrders", buildToolArgs(fileName, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateCreateOrdersBatchErrorFromTheGrpcBackendScenario(INTERFACE_RETRY_COUNT);
  }
#end

  // =========================================================================
  // HELPERS
  // =========================================================================

  private Map<String, Object> buildToolArgs(String fileName, String transactionId) throws Exception {
    String requestFile = CREATEORDERSBATCH_BASE_PATH_API.formatted("mcp") + fileName + ".json";
    List<Map<String, Object>> orders = REQUEST_SERDE.deserialize(readResource(requestFile));
    return Map.of(
        "orders", orders,
        "transactionId", transactionId
    );
  }

  private void validateMcpOrdersFromText(String resultText, int expectedOrder) {
    try {
      JsonSerDe<List<${package}.model.api.mcp.Order>> jsonOrdersSerDe =
          new JsonSerDe<>(new TypeReference<>() {});

      List<${package}.model.api.mcp.Order> orders = jsonOrdersSerDe.deserialize(resultText);

      assertThat(orders).hasSize(expectedOrder);
    } catch (Exception e) {
      throw new RuntimeException("Failed to validate MCP orders response", e);
    }
  }

}
