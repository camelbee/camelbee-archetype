#parse("/__docker_compose_helper.vm")
#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#if($interfaces.contains("WEBSOCKET"))
package ${package}.utils.clients;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * WebSocket client for black-box tests.
 * Connects to the WebSocket endpoint and sends/receives messages.
 */
public class WebSocketClient {

  private static final Logger log = LoggerFactory.getLogger(WebSocketClient.class);
#if( $framework.contains("SPRINGBOOT"))
  private static final String WS_URL = "ws://localhost:8299/camelbee";
#else
  private static final String WS_URL = "ws://localhost:8080/camelbee";
#end

  private WebSocket webSocket;
  private final List<String> receivedMessages = new CopyOnWriteArrayList<>();
  private final CompletableFuture<Void> connectFuture = new CompletableFuture<>();
  private final CompletableFuture<Integer> closeCode = new CompletableFuture<>();

  /**
   * Connects to the WebSocket endpoint.
   */
  public void connect() {
    connect(null);
  }

  /**
   * Connects to the WebSocket endpoint and logs in with a token.
   */
  public void connect(String accessToken) {
    try {
      HttpClient httpClient = HttpClient.newHttpClient();
      WebSocket.Builder builder = httpClient.newWebSocketBuilder();
      if (accessToken != null) {
        builder.header("Authorization", "Bearer " + accessToken);
      }
      webSocket = builder
          .buildAsync(URI.create(WS_URL), new WebSocket.Listener() {
            @Override
            public void onOpen(WebSocket webSocket) {
              log.info("WebSocket connected to {}", WS_URL);
              connectFuture.complete(null);
              WebSocket.Listener.super.onOpen(webSocket);
            }

            @Override
            public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
              receivedMessages.add(data.toString());
              log.debug("WebSocket received: {}", data);
              return WebSocket.Listener.super.onText(webSocket, data, last);
            }

            @Override
            public CompletionStage<?> onBinary(WebSocket webSocket, ByteBuffer data, boolean last) {
              receivedMessages.add(StandardCharsets.UTF_8.decode(data).toString());
              return WebSocket.Listener.super.onBinary(webSocket, data, last);
            }

            @Override
            public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
              log.info("WebSocket closed: {} {}", statusCode, reason);
              closeCode.complete(statusCode);
              return WebSocket.Listener.super.onClose(webSocket, statusCode, reason);
            }

            @Override
            public void onError(WebSocket webSocket, Throwable error) {
              log.error("WebSocket error", error);
              connectFuture.completeExceptionally(error);
            }
          })
          .join();

      connectFuture.get(10, TimeUnit.SECONDS);
    } catch (Exception e) {
      throw new RuntimeException("Failed to connect WebSocket to " + WS_URL, e);
    }
  }

  /**
   * Sends a text message via WebSocket.
   */
  public void sendMessage(String message) {
    if (webSocket == null) {
      connect();
    }
    webSocket.sendText(message, true).join();
    log.info("Sent WebSocket message ({} chars)", message.length());
  }

  /**
   * Gets the list of received messages.
   */
  public List<String> getReceivedMessages() {
    return receivedMessages;
  }

  /**
   * The code the server closed the connection with; not complete as long as it is open.
   */
  public CompletableFuture<Integer> getCloseCode() {
    return closeCode;
  }

  /**
   * Clears received messages.
   */
  public void clearReceivedMessages() {
    receivedMessages.clear();
  }

  /**
   * Closes the WebSocket connection.
   */
  public void close() {
    if (webSocket != null) {
      try {
        webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "test done").join();
      } catch (Exception e) {
        log.warn("Failed to close WebSocket", e);
      }
    }
  }

  public String readResource(String path) {
    try (InputStream is = getClass().getResourceAsStream(path)) {
      if (is == null) throw new RuntimeException("Resource not found: " + path);
      return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) { throw new RuntimeException(e); }
  }

  public byte[] readResourceBinary(String path) {
    try (InputStream is = getClass().getResourceAsStream(path)) {
      if (is == null) throw new RuntimeException("Resource not found: " + path);
      return is.readAllBytes();
    } catch (IOException e) { throw new RuntimeException(e); }
  }

  /**
   * Sends a binary message via WebSocket.
   */
  public void sendBinaryMessage(byte[] data) {
    if (webSocket == null) {
      connect();
    }
    webSocket.sendBinary(ByteBuffer.wrap(data), true).join();
    log.info("Sent WebSocket binary message ({} bytes)", data.length);
  }
}
#end
