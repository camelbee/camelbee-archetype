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

import ${package}.itest.DeleteOrderIntegrationTest;
import ${package}.utils.testdata.DeleteOrderDomainTestDataProducer.RequestScenarios;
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
import java.util.Map;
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
 * Integration test for MCP interface DeleteOrder operation.
 */
#if( $framework.equals("SPRINGBOOT"))
class McpInterfaceDeleteOrderIntegrationTest extends DeleteOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class McpInterfaceDeleteOrderIntegrationTest extends DeleteOrderIntegrationTest {
#end

  private static final int INTERFACE_RETRY_COUNT = 1;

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

#if( $backendRestOperations.contains("DEO") || $backendSoapOperations.contains("DEO") || $backendGrpcOperations.contains("DEO"))
      wireMock.resetRequests();
#end
  }

  // =========================================================================
  // SUCCESS
  // =========================================================================

  private static Stream<Arguments> deleteOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_1, "ONLINE", "1", TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderSuccessParameters")
  void given_ValidOrderId_When_ListOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupDeleteOrderSuccessScenario(fileName);

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("deleteOrder", buildToolArgs(orderId, salesChannel, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.content()).isNotEmpty();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("deleteOrder", buildToolArgs(orderId, salesChannel, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.content()).isNotEmpty();
#end

    validateDeleteOrderSuccessScenario(fileName, orderId, salesChannel);
  }

  // =========================================================================
  // BAD REQUEST FROM INTERFACE
  // =========================================================================

  private static Stream<Arguments> deleteOrderBadPathOrQueryFromTheInterfaceParameters() {
    return Stream.of(
        arguments("deleteorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", TXID_FOR_SUCCESS),
        arguments("deleteorder-emptysaleschannel-error-400-request", "", "1", TXID_FOR_SUCCESS),
        arguments("deleteorder-invalidsaleschannel-error-400-request", "AONLINE", "1", TXID_FOR_SUCCESS)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderBadPathOrQueryFromTheInterfaceParameters")
  void given_InValidPathOrHeaderParameters_When_DeleteOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupDeleteOrderBadRequestFromTheInterfaceScenario(INTERFACE_RETRY_COUNT, true);

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("deleteOrder", buildToolArgs(orderId, salesChannel, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("deleteOrder", buildToolArgs(orderId, salesChannel, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateBadRequestFromTheInterfaceScenario();
  }

#if($backendRestOperations.contains("DEO"))
  // =========================================================================
  // REST BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> deleteOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", TXID_FOR_REST_500_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheRestBackendParameters")
  void given_ValidOrderId_When_ListOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupDeleteOrderErrorFromTheRestBackendScenario(INTERFACE_RETRY_COUNT, true);

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("deleteOrder", buildToolArgs(orderId, salesChannel, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("deleteOrder", buildToolArgs(orderId, salesChannel, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateErrorFromTheRestBackendScenario(orderId, salesChannel, INTERFACE_RETRY_COUNT);
  }
#end

#if($backendSoapOperations.contains("DEO"))
  // =========================================================================
  // SOAP BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> deleteOrderErrorFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheSoapBackendParameters")
  void given_ValidOrderId_When_ListOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupDeleteOrderSoapFaultFromTheSoapBackendScenario(INTERFACE_RETRY_COUNT, true);

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("deleteOrder", buildToolArgs(orderId, salesChannel, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("deleteOrder", buildToolArgs(orderId, salesChannel, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, salesChannel, INTERFACE_RETRY_COUNT);
  }
#end

#if($backendGrpcOperations.contains("DEO"))
  // =========================================================================
  // GRPC BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> deleteOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrderId_When_ListOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupDeleteOrderErrorFromTheGrpcBackendScenario(INTERFACE_RETRY_COUNT, true);

#if( $framework.equals("QUARKUS"))
    client.when()
        .toolsCall("deleteOrder", buildToolArgs(orderId, salesChannel, transactionId), r -> {
          assertThat(r).isNotNull();
          assertThat(r.isError()).isTrue();
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    CallToolResult result = client.callTool(new CallToolRequest("deleteOrder", buildToolArgs(orderId, salesChannel, transactionId)));
    assertThat(result).isNotNull();
    assertThat(result.isError()).isTrue();
#end

    validateErrorFromTheGrpcBackendScenario(fileName, orderId, salesChannel, INTERFACE_RETRY_COUNT);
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

}
