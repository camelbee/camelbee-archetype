#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.websocket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import ${package}.itest.CreateOrderIntegrationTest;
import ${package}.utils.testdata.CreateOrderDomainTestDataProducer.RequestScenarios;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import org.apache.camel.builder.NotifyBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
#if( $framework.equals("QUARKUS"))
import ${package}.itest.IntegrationTestProfile;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
#end

/**
 * Integration test for the login of the WebSocket interface: an order is only created with a valid token and the right role.
 * Without a valid token the connection is closed.
 */
#if( $framework.equals("SPRINGBOOT"))
class WebSocketInterfaceLoginIntegrationTest extends CreateOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class WebSocketInterfaceLoginIntegrationTest extends CreateOrderIntegrationTest {
#end

  private static final String EVENT = BASE_PATH_API + "%1${symbol_dollar}s/orderevents/createorder/createorder-success-request.%2${symbol_dollar}s";
  private static final int POLICY_VIOLATION = 1008;

  private final List<String> answers = new CopyOnWriteArrayList<>();
  private CompletableFuture<Integer> closeCode;
  private WebSocket webSocket;

  @BeforeAll
  public void setup() throws Exception {
    super.setup();
  }

  @AfterEach
  void closeConnection() {
    webSocket.abort();
  }

  @Test
  void given_ValidToken_When_CreatingAnOrder_Then_OrderIsCreated() throws Exception {
    setupCreateOrderSuccessScenario(RequestScenarios.CREATE_ORDER_SUCCESS);
    NotifyBuilder createdOrders = watchCreatedOrders();

    createOrder(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));

    assertThat(createdOrders.matches(15, TimeUnit.SECONDS)).isTrue();
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
        validateCreateOrderSuccessScenario(RequestScenarios.CREATE_ORDER_SUCCESS));
    assertThat(closeCode).isNotDone();
  }

  @Test
  void given_NoToken_When_CreatingAnOrder_Then_Refused() throws Exception {
    assertRefused(null);
  }

  @Test
  void given_WrongToken_When_CreatingAnOrder_Then_Refused() throws Exception {
    assertRefused("wrong-token");
  }

  @Test
  void given_TokenWithWrongSignature_When_CreatingAnOrder_Then_Refused() throws Exception {
    assertRefused(tokenWithWrongSignature());
  }

  @Test
  void given_TokenWithoutTheRole_When_CreatingAnOrder_Then_AccessIsDenied() throws Exception {
    NotifyBuilder createdOrders = watchCreatedOrders();

    createOrder(obtainAccessToken(CLIENT_ID_WITHOUT_ROLES, CLIENT_SECRET));

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
        assertThat(answers).anyMatch(answer -> answer.contains("Access denied")));
    assertNoOrderCreated(createdOrders);
  }

  private void assertRefused(String token) throws Exception {
    NotifyBuilder createdOrders = watchCreatedOrders();

    createOrder(token);

    assertThat(closeCode.get(15, TimeUnit.SECONDS)).isEqualTo(POLICY_VIOLATION);
    assertThat(answers).isEmpty();
    assertNoOrderCreated(createdOrders);
  }

  private void createOrder(String token) throws Exception {
    answers.clear();
    closeCode = new CompletableFuture<>();
    String port = camelContext.resolvePropertyPlaceholders(
#if( $framework.equals("SPRINGBOOT"))
        "{{camelbee.websocket-server.port}}");
#elseif( $framework.equals("QUARKUS"))
        "{{quarkus.http.test-port}}");
#end
    WebSocket.Builder builder = HttpClient.newHttpClient().newWebSocketBuilder();
    if (token != null) {
      builder.header("Authorization", "Bearer " + token);
    }
    webSocket = builder.buildAsync(URI.create("ws://localhost:" + port + "/camelbee"), new Answers()).get(15, TimeUnit.SECONDS);
#if($interfaceWebsocketDetails.contains("JSON"))
    CompletableFuture<WebSocket> sent = webSocket.sendText(readResource(EVENT.formatted("json", "json")), true);
#elseif($interfaceWebsocketDetails.contains("XML"))
    CompletableFuture<WebSocket> sent = webSocket.sendText(readResource(EVENT.formatted("xml", "xml")), true);
#elseif($interfaceWebsocketDetails.contains("PROTO"))
    CompletableFuture<WebSocket> sent = webSocket.sendBinary(ByteBuffer.wrap(readResourceBinary(EVENT.formatted("proto", "pb"))), true);
#elseif($interfaceWebsocketDetails.contains("AVRO"))
    CompletableFuture<WebSocket> sent = webSocket.sendBinary(ByteBuffer.wrap(readResourceBinary(EVENT.formatted("avro", "avro"))), true);
#end
    // a refused connection can be closed before everything is sent
    sent.exceptionally(e -> null).get(15, TimeUnit.SECONDS);
  }

  private final class Answers implements WebSocket.Listener {

    @Override
    public CompletionStage<?> onText(WebSocket socket, CharSequence data, boolean last) {
      answers.add(data.toString());
      return WebSocket.Listener.super.onText(socket, data, last);
    }

    @Override
    public CompletionStage<?> onBinary(WebSocket socket, ByteBuffer data, boolean last) {
      answers.add(StandardCharsets.UTF_8.decode(data).toString());
      return WebSocket.Listener.super.onBinary(socket, data, last);
    }

    @Override
    public CompletionStage<?> onClose(WebSocket socket, int statusCode, String reason) {
      closeCode.complete(statusCode);
      return WebSocket.Listener.super.onClose(socket, statusCode, reason);
    }
  }
}
