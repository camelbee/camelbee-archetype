#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.mcp;

import static ${package}.utils.testdata.BaseDomainTestDataProducer.TXID_FOR_SUCCESS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import tools.jackson.core.type.TypeReference;
import ${package}.itest.CreateOrderIntegrationTest;
import ${package}.utils.JsonSerDe;
import ${package}.utils.testdata.CreateOrderDomainTestDataProducer.RequestScenarios;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.apache.camel.builder.NotifyBuilder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
#if( $framework.equals("QUARKUS"))
import ${package}.itest.IntegrationTestProfile;
import io.quarkiverse.mcp.server.test.McpAssured;
import io.quarkiverse.mcp.server.test.McpAssured.McpStreamableTestClient;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.vertx.core.MultiMap;
#elseif( $framework.equals("SPRINGBOOT"))
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import org.springframework.boot.test.web.server.LocalServerPort;
#end

/**
 * Integration test for the login of the MCP interface: a tool only works with a valid token and the right role.
 */
#if( $framework.equals("SPRINGBOOT"))
class McpInterfaceLoginIntegrationTest extends CreateOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class McpInterfaceLoginIntegrationTest extends CreateOrderIntegrationTest {
#end

  private static final String INVALID_TOKEN = "Invalid authentication token";
  private static final String VALIDATION_FAILED = "Authentication token validation failed";
  private static final String ACCESS_DENIED = "Access denied";
#if( $framework.equals("SPRINGBOOT"))

  @LocalServerPort
  int port;
#end

  @BeforeAll
  public void setup() throws Exception {
    super.setup();
  }

  @Test
  void given_ValidToken_When_CreatingAnOrder_Then_OrderIsCreated() throws Exception {
    setupCreateOrderSuccessScenario(RequestScenarios.CREATE_ORDER_SUCCESS);
    NotifyBuilder createdOrders = watchCreatedOrders();

    createOrder(obtainAccessToken(CLIENT_ID, CLIENT_SECRET), false, "");

    assertThat(createdOrders.matches(15, TimeUnit.SECONDS)).isTrue();
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
        validateCreateOrderSuccessScenario(RequestScenarios.CREATE_ORDER_SUCCESS));
  }

  @Test
  void given_NoToken_When_CreatingAnOrder_Then_Refused() throws Exception {
    assertRefused(null, INVALID_TOKEN);
  }

  @Test
  void given_WrongToken_When_CreatingAnOrder_Then_Refused() throws Exception {
    assertRefused("wrong-token", VALIDATION_FAILED);
  }

  @Test
  void given_TokenWithWrongSignature_When_CreatingAnOrder_Then_Refused() throws Exception {
    assertRefused(tokenWithWrongSignature(), VALIDATION_FAILED);
  }

  @Test
  void given_TokenWithoutTheRole_When_CreatingAnOrder_Then_AccessIsDenied() throws Exception {
    assertRefused(obtainAccessToken(CLIENT_ID_WITHOUT_ROLES, CLIENT_SECRET), ACCESS_DENIED);
  }

  private void assertRefused(String token, String message) throws Exception {
    NotifyBuilder createdOrders = watchCreatedOrders();

    createOrder(token, true, message);

    assertNoOrderCreated(createdOrders);
  }

  private void createOrder(String token, boolean refused, String message) throws Exception {
    Map<String, Object> order = new JsonSerDe<Map<String, Object>>(new TypeReference<>() {
    }).deserialize(readResource(BASE_PATH_API + "mcp/createorder/createorder-success-request.json"));
    Map<String, Object> arguments = Map.of("order", order, "transactionId", TXID_FOR_SUCCESS);
#if( $framework.equals("QUARKUS"))
    McpStreamableTestClient client = McpAssured.newStreamableClient()
        .setAdditionalHeaders(request -> {
          MultiMap headers = MultiMap.caseInsensitiveMultiMap();
          return token == null ? headers : headers.add("Authorization", "Bearer " + token);
        })
        .build();
    client.connect();
    client.when()
        .toolsCall("createOrder", arguments, result -> {
          assertThat(result.isError()).isEqualTo(refused);
          assertThat(result.content().toString()).contains(message);
        })
        .thenAssertResults();
#elseif( $framework.equals("SPRINGBOOT"))
    HttpClientStreamableHttpTransport transport = HttpClientStreamableHttpTransport.builder("http://localhost:" + port + "/mcp")
        .httpRequestCustomizer((request, method, uri, body, context) -> {
          if (token != null) {
            request.header("Authorization", "Bearer " + token);
          }
        })
        .build();
    try (McpSyncClient client = McpClient.sync(transport).build()) {
      client.initialize();
      CallToolResult result = client.callTool(new CallToolRequest("createOrder", arguments));
      assertThat(Boolean.TRUE.equals(result.isError())).isEqualTo(refused);
      assertThat(result.content().toString()).contains(message);
    }
#end
  }
}
