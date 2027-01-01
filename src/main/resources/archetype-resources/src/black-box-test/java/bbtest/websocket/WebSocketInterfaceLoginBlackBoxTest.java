#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest.websocket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import ${package}.bbtest.BlackBoxTest;
import ${package}.utils.clients.WebSocketClient;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Black-box test for the login of the WebSocket interface: a connection only gets answers with a valid token.
 */
public class WebSocketInterfaceLoginBlackBoxTest extends BlackBoxTest {

  private static final String CONNECTED = "connected.";
  private static final int POLICY_VIOLATION = 1008;

  private WebSocketClient wsClient;

  @BeforeEach
  void createClient() {
    wsClient = new WebSocketClient();
  }

  @AfterEach
  void closeClient() {
    wsClient.close();
  }

  @Test
  void given_ValidTokenInTheHeader_When_Connecting_Then_LoggedIn() {
    wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));

    awaitMessage(CONNECTED);
    assertThat(wsClient.getCloseCode()).isNotDone();
  }

  @Test
  void given_ValidTokenInTheFirstMessage_When_Connecting_Then_LoggedIn() {
    wsClient.connect();
    wsClient.sendMessage("Bearer " + obtainAccessToken(CLIENT_ID, CLIENT_SECRET));

    awaitMessage(CONNECTED);
    assertThat(wsClient.getCloseCode()).isNotDone();
  }

  @Test
  void given_LoggedInClient_When_SendingANewToken_Then_StaysLoggedIn() {
    wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));
    awaitMessage(CONNECTED);
    wsClient.clearReceivedMessages();

    wsClient.sendMessage("Bearer " + obtainAccessToken(CLIENT_ID, CLIENT_SECRET));

    awaitMessage(CONNECTED);
    assertThat(wsClient.getCloseCode()).isNotDone();
  }

  @Test
  void given_WrongTokenInTheHeader_When_Connecting_Then_ConnectionIsClosed() throws Exception {
    wsClient.connect("wrong-token");

    assertRefused();
  }

  @Test
  void given_WrongTokenInTheFirstMessage_When_Connecting_Then_ConnectionIsClosed() throws Exception {
    wsClient.connect();
    wsClient.sendMessage("Bearer wrong-token");

    assertRefused();
  }

  @Test
  void given_NoToken_When_SendingAMessage_Then_ConnectionIsClosed() throws Exception {
    wsClient.connect();
    wsClient.sendMessage("no login");

    assertRefused();
  }

  @Test
  void given_NoToken_When_SendingNothing_Then_ConnectionIsClosed() throws Exception {
    wsClient.connect();

    assertRefused();
  }
#if($interfaceWebsocketOperations.contains("CRO"))

  @Test
  void given_TokenWithoutTheRole_When_CreatingAnOrder_Then_AccessIsDenied() {
    wsClient.connect(obtainAccessToken(CLIENT_ID_WITHOUT_ROLES, CLIENT_SECRET));
    awaitMessage(CONNECTED);

    final String event = "/data/inttest/api/%1${symbol_dollar}s/orderevents/createorder/createorder-success-request.%2${symbol_dollar}s";
#if($interfaceWebsocketDetails.contains("JSON"))
    wsClient.sendMessage(wsClient.readResource(event.formatted("json", "json")));
#elseif($interfaceWebsocketDetails.contains("XML"))
    wsClient.sendMessage(wsClient.readResource(event.formatted("xml", "xml")));
#elseif($interfaceWebsocketDetails.contains("PROTO"))
    wsClient.sendBinaryMessage(wsClient.readResourceBinary(event.formatted("proto", "pb")));
#elseif($interfaceWebsocketDetails.contains("AVRO"))
    wsClient.sendBinaryMessage(wsClient.readResourceBinary(event.formatted("avro", "avro")));
#end

    awaitMessage("Access denied");
    assertThat(wsClient.getCloseCode()).isNotDone();
  }
#end

  private void awaitMessage(String text) {
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
        assertThat(wsClient.getReceivedMessages()).anyMatch(message -> message.contains(text)));
  }

  private void assertRefused() throws Exception {
    assertThat(wsClient.getCloseCode().get(20, TimeUnit.SECONDS)).isEqualTo(POLICY_VIOLATION);
    assertThat(wsClient.getReceivedMessages()).isEmpty();
  }
}
