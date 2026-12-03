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
import ${package}.itest.CreateOrderIntegrationTest;
import ${package}.utils.JsonSerDe;
import ${package}.utils.testdata.CreateOrderDomainTestDataProducer.RequestScenarios;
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
 * Integration test for MCP interface CreateOrder operation.
 */
#if( $framework.equals("SPRINGBOOT"))
class McpInterfaceCreateOrderIntegrationTest extends CreateOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
  @QuarkusTest
  @TestProfile(IntegrationTestProfile.class)
  public class McpInterfaceCreateOrderIntegrationTest extends CreateOrderIntegrationTest {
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

#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO"))
        wireMock.resetRequests();
#end
    }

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
    void given_ValidOrder_When_CreateOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
        String fileName, String transactionId) throws Exception {

      setupCreateOrderSuccessScenario(fileName);

#if( $framework.equals("QUARKUS"))
      client.when()
          .toolsCall("createOrder", buildToolArgs(fileName, transactionId), r -> {
            assertThat(r).isNotNull();
            assertThat(r.content()).isNotEmpty();
            validateMcpOrderFromText(r.content().getFirst().asText().text());
          })
          .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
      CallToolResult result = client.callTool(new CallToolRequest("createOrder", buildToolArgs(fileName, transactionId)));
      assertThat(result).isNotNull();
      assertThat(result.content()).isNotEmpty();
      validateMcpOrderFromText(((McpSchema.TextContent) result.content().getFirst()).text());
#end

      validateCreateOrderSuccessScenario(fileName);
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
    void given_InValidOrder_When_CreateOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
        String fileName, String transactionId) throws Exception {

      setupCreateOrderBadRequestFromTheInterfaceScenario(fileName, INTERFACE_RETRY_COUNT, true);

#if( $framework.equals("QUARKUS"))
      client.when()
          .toolsCall("createOrder", buildToolArgs(fileName, transactionId), r -> {
            assertThat(r).isNotNull();
            assertThat(r.isError()).isTrue();
          })
          .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
      CallToolResult result = client.callTool(new CallToolRequest("createOrder", buildToolArgs(fileName, transactionId)));
      assertThat(result).isNotNull();
      assertThat(result.isError()).isTrue();
#end

      validateBadRequestFromTheInterfaceScenario();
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
    void given_ValidOrder_When_CreateOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
        String fileName, String transactionId) throws Exception {

      setupCreateOrderErrorFromTheRestBackendScenario(INTERFACE_RETRY_COUNT, true);

#if( $framework.equals("QUARKUS"))
      client.when()
          .toolsCall("createOrder", buildToolArgs(fileName, transactionId), r -> {
            assertThat(r).isNotNull();
            assertThat(r.isError()).isTrue();
          })
          .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
      CallToolResult result = client.callTool(new CallToolRequest("createOrder", buildToolArgs(fileName, transactionId)));
      assertThat(result).isNotNull();
      assertThat(result.isError()).isTrue();
#end

      validateErrorFromTheRestBackendScenario(fileName, INTERFACE_RETRY_COUNT);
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
    void given_ValidOrder_When_CreateOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
        String fileName, String transactionId) throws Exception {

      setupCreateOrderSoapFaultFromTheSoapBackendScenario(INTERFACE_RETRY_COUNT, true);

#if( $framework.equals("QUARKUS"))
      client.when()
          .toolsCall("createOrder", buildToolArgs(fileName, transactionId), r -> {
            assertThat(r).isNotNull();
            assertThat(r.isError()).isTrue();
          })
          .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
      CallToolResult result = client.callTool(new CallToolRequest("createOrder", buildToolArgs(fileName, transactionId)));
      assertThat(result).isNotNull();
      assertThat(result.isError()).isTrue();
#end

      validateSoapFaultFromTheSoapBackendScenario(fileName, INTERFACE_RETRY_COUNT);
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
    void given_ValidOrder_When_CreateOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
        String fileName, String transactionId) throws Exception {

      setupCreateOrderErrorFromTheGrpcBackendScenario(INTERFACE_RETRY_COUNT, true);

#if( $framework.equals("QUARKUS"))
      client.when()
          .toolsCall("createOrder", buildToolArgs(fileName, transactionId), r -> {
            assertThat(r).isNotNull();
            assertThat(r.isError()).isTrue();
          })
          .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
      CallToolResult result = client.callTool(new CallToolRequest("createOrder", buildToolArgs(fileName, transactionId)));
      assertThat(result).isNotNull();
      assertThat(result.isError()).isTrue();
#end

      validateErrorFromTheGrpcBackendScenario(fileName, INTERFACE_RETRY_COUNT);
    }
#end

    // =========================================================================
    // HELPERS
    // =========================================================================

    private Map<String, Object> buildToolArgs(String fileName, String transactionId) throws Exception {
      String requestFile = CREATEORDER_BASE_PATH_API.formatted("mcp") + fileName + ".json";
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

#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
          List<String> itemIds = order.getItems().stream()
              .map(${package}.model.api.mcp.OrderItem::getId).toList();

        assertThat(order.getId()).isNotEmpty();
        assertThat(order.getOrderDate()).isNotNull();
        assertThat(order.getLastUpdateTimestamp()).isNotNull();
        assertThat(itemIds).hasSize(10);
        assertThat(itemIds).allMatch(Objects::nonNull);
#end
      } catch (Exception e) {
        throw new RuntimeException("Failed to validate MCP order response", e);
      }
    }

  }