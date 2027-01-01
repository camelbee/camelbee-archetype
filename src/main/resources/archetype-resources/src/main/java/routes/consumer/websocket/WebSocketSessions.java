#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "WEBSOCKET")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
package ${package}.routes.consumer.websocket;

import static java.util.concurrent.TimeUnit.SECONDS;

import io.vertx.core.buffer.Buffer;
import io.vertx.core.http.ServerWebSocket;
#if($interfaceDetails.contains("OAUTH"))
import java.util.Date;
import java.util.List;
#end
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
#if($interfaceDetails.contains("OAUTH"))
import java.util.concurrent.TimeUnit;
#end
#if( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.component.vertx.websocket.VertxWebsocketConstants;
#if($interfaceDetails.contains("OAUTH"))
import org.camelbee.security.routes.exception.AuthenticationFailedException;
import org.camelbee.security.routes.exception.InvalidTokenException;
import org.camelbee.security.routes.exception.TokenExpiredException;
import org.camelbee.security.routes.exception.TokenValidationException;
#end
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#end

/**
 * The connected WebSocket clients, by connection key.
 *
 * <p>A reply goes straight to its client from here. The vertx-websocket producer walks through all
 * connected clients for every message, which takes milliseconds when there are thousands of them.
#if($interfaceDetails.contains("OAUTH"))
 *
 * <p>It also keeps who has logged in. A client logs in with an {@code Authorization: Bearer} header on
 * the request that opens the connection. A browser cannot set that header, so it sends the text message
 * {@code Bearer <token>} first. The server answers {@code connected.} when the login is right, and closes
 * the connection with code 1008 when it is wrong, does not come in time, or when the token expires.
 * A client keeps its connection past that time by sending a new token.
#end
 *
 * @author camelbee
 */
#if( $framework.equals("SPRINGBOOT"))
@Component
#elseif( $framework.equals("QUARKUS"))
@ApplicationScoped
#end
@Slf4j
public class WebSocketSessions {

  private static final String SESSION = "webSocketSession";

  /** How long a message waits for the OPEN event of its connection, as the two can overtake each other. */
  private static final int OPEN_TIMEOUT_SECONDS = 10;

  /** How long a closed connection is remembered, for its messages that are still on their way. */
  private static final int FORGET_AFTER_SECONDS = 30;
#if($interfaceDetails.contains("OAUTH"))

  private static final String AUTHORIZATION = "Authorization";
  private static final String BEARER = "Bearer ";

  private static final short POLICY_VIOLATION = 1008;
  private static final short SERVER_ERROR = 1011;
#end

  private final Map<String, Session> sessions = new ConcurrentHashMap<>();

  /**
   * Remembers a client that has just connected.
   *
   * @param exchange the exchange of the OPEN event, with the connection itself as its body.
   */
  public void open(Exchange exchange) {
    final ServerWebSocket socket = exchange.getMessage().getBody(ServerWebSocket.class);
    final Session session = sessionOf(exchange);
    session.socket = socket;
    exchange.setProperty(SESSION, session);
    exchange.getMessage().setBody(null);
#if($interfaceDetails.contains("OAUTH"))

    session.closeAfter(seconds(exchange, "camelbee.websocket-server.login-timeout", 10), "Login required");

    // Camel makes headers of the query parameters. A token in a URL ends up in logs, so only the real header counts
    final String authorization = socket.headers().get(AUTHORIZATION);
    if (authorization == null) {
      exchange.getMessage().removeHeader(AUTHORIZATION);
      session.ready.countDown();
    } else {
      exchange.getMessage().setHeader(AUTHORIZATION, authorization);
    }
#else
    session.ready.countDown();
#end
  }

  /**
   * Finds the client that a message comes from.
   *
   * @param exchange the exchange of the MESSAGE event.
   * @throws InterruptedException when the application stops in the meantime.
   */
  public void attach(Exchange exchange) throws InterruptedException {
    final Session session = sessionOf(exchange);
    exchange.setProperty(SESSION, session);
    if (!session.ready.await(OPEN_TIMEOUT_SECONDS, SECONDS)) {
      sessions.remove(keyOf(exchange), session);
    }
#if($interfaceDetails.contains("OAUTH"))
    exchange.getMessage().removeHeader(AUTHORIZATION);

    final Login login = session.login;
    if (login != null) {
      exchange.setProperty("jwt.sub", login.subject());
      exchange.setProperty("jwt.roles", login.roles());
      exchange.setProperty("jwt.scopes", login.scopes());
    }
#end
  }

  /**
   * Sends the message body to the client of this exchange. Does nothing when that client has left.
   *
   * @param exchange the exchange with the reply.
   */
  public void reply(Exchange exchange) {
    final Session session = exchange.getProperty(SESSION, Session.class);
    final Object body = exchange.getMessage().getBody();

    if (body == null || session.socket == null || session.closed || session.socket.isClosed()) {
      log.debug("No reply sent, the WebSocket client {} has left", keyOf(exchange));
      return;
    }

    final var sent = body instanceof byte[] bytes
        ? session.socket.writeBinaryMessage(Buffer.buffer(bytes))
        : session.socket.writeTextMessage(exchange.getMessage().getBody(String.class));
    sent.onFailure(e -> log.warn("Could not send a reply to a WebSocket client: {}", e.getMessage()));
  }

  /**
   * Forgets a client that has disconnected.
   *
   * @param exchange the exchange of the CLOSE event.
   */
  public void close(Exchange exchange) {
    final String key = keyOf(exchange);
    final Session session = sessionOf(exchange);
    session.close();
    new CompletableFuture<Void>()
        .completeOnTimeout(null, FORGET_AFTER_SECONDS, SECONDS)
        .thenRun(() -> sessions.remove(key, session));
  }
#if($interfaceDetails.contains("OAUTH"))

  /**
   * Whether a message is a login: the text {@code Bearer <token>}.
   *
   * @param exchange the exchange of the MESSAGE event.
   * @return true when it has to be checked as a login instead of being handled as an order.
   */
  public boolean isLogin(Exchange exchange) {
    return exchange.getMessage().getBody() instanceof String text && text.startsWith(BEARER);
  }

  /**
   * Whether the client has logged in, with a token that is still valid.
   *
   * @param exchange the exchange of the MESSAGE event.
   * @return true when its messages may be handled.
   */
  public boolean isLoggedIn(Exchange exchange) {
    final Session session = exchange.getProperty(SESSION, Session.class);
    final Login login = session.login;
    return login != null && !session.closed && System.currentTimeMillis() < login.expiresAt();
  }

  /**
   * Puts the token of a login message where the JWT validation looks for it.
   *
   * @param exchange the exchange of the MESSAGE event.
   */
  public void takeToken(Exchange exchange) {
    exchange.getMessage().setHeader(AUTHORIZATION, exchange.getMessage().getBody(String.class).trim());
    exchange.getMessage().setBody(null);
  }

  /**
   * Remembers the login of a client, after the JWT validation has accepted its token.
   *
   * @param exchange the exchange with the outcome of the JWT validation.
   */
  @SuppressWarnings("unchecked")
  public void login(Exchange exchange) {
    final long expiresAt = exchange.getProperty("jwt.exp", Date.class).getTime()
        + SECONDS.toMillis(seconds(exchange, "camelbee.security.clock-skew", 30));

    final Session session = exchange.getProperty(SESSION, Session.class);
    session.login = new Login(
        exchange.getProperty("jwt.sub", String.class),
        List.copyOf(exchange.getProperty("jwt.roles", List.class)),
        List.copyOf(exchange.getProperty("jwt.scopes", List.class)),
        expiresAt);
    session.closeAfter(TimeUnit.MILLISECONDS.toSeconds(expiresAt - System.currentTimeMillis()), "Login expired");
    session.ready.countDown();
  }

  /**
   * Closes the connection of a client that has not logged in, or with a wrong token.
   *
   * @param exchange the exchange, with the exception when a login failed.
   */
  public void refuse(Exchange exchange) {
    final Session session = exchange.getProperty(SESSION, Session.class);
    final Exception cause = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);

    if (cause == null) {
      session.refuse(POLICY_VIOLATION, "Login required");
    } else if (cause instanceof InvalidTokenException || cause instanceof TokenValidationException
        || cause instanceof TokenExpiredException || cause instanceof AuthenticationFailedException) {
      log.warn("Refused the login of a WebSocket client: {}", cause.getMessage());
      session.refuse(POLICY_VIOLATION, "Login failed");
    } else {
      log.error("Could not check the login of a WebSocket client", cause);
      session.refuse(SERVER_ERROR, "Login could not be checked");
    }
  }

  private static long seconds(Exchange exchange, String property, int defaultValue) {
    return Long.parseLong(exchange.getContext().resolvePropertyPlaceholders("{{" + property + ":" + defaultValue + "}}"));
  }
#end

  private Session sessionOf(Exchange exchange) {
    return sessions.computeIfAbsent(keyOf(exchange), key -> new Session());
  }

  private static String keyOf(Exchange exchange) {
    return exchange.getMessage().getHeader(VertxWebsocketConstants.CONNECTION_KEY, String.class);
  }
#if($interfaceDetails.contains("OAUTH"))

  private record Login(String subject, List<String> roles, List<String> scopes, long expiresAt) {
  }
#end

  private static final class Session {

    /** Opens when the OPEN event is handled#if($interfaceDetails.contains("OAUTH")), including the login that came with it#end. */
    private final CountDownLatch ready = new CountDownLatch(1);

    private volatile ServerWebSocket socket;
    private volatile boolean closed;
#if($interfaceDetails.contains("OAUTH"))
    private volatile Login login;
    private CompletableFuture<Void> timer;
#end

    synchronized void close() {
      closed = true;
#if($interfaceDetails.contains("OAUTH"))
      login = null;
      if (timer != null) {
        timer.cancel(false);
      }
#end
      ready.countDown();
    }
#if($interfaceDetails.contains("OAUTH"))

    synchronized void refuse(short code, String reason) {
      if (!closed) {
        close();
        if (socket != null) {
          socket.close(code, reason);
        }
      }
    }

    /** Replaces the time after which the connection is closed: first that of the login, then that of the token. */
    synchronized void closeAfter(long seconds, String reason) {
      if (timer != null) {
        timer.cancel(false);
      }
      if (!closed) {
        timer = new CompletableFuture<Void>().completeOnTimeout(null, Math.max(seconds, 0), SECONDS);
        timer.thenRun(() -> refuse(POLICY_VIOLATION, reason));
      }
    }
#end
  }
}
