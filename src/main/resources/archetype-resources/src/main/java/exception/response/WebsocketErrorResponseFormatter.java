package ${package}.exception.response;

import ${package}.exception.ErrorMeta;
import ${package}.model.domain.Error;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end

/**
 * Error mapper for WebSocket endpoints.
 * WebSockets send error messages through the same channel as normal messages.
 */
#if( $framework.equals("SPRINGBOOT"))
@Component
#elseif( $framework.equals("QUARKUS"))
@ApplicationScoped
#end
@Slf4j
public class WebsocketErrorResponseFormatter implements ResponseFormatter {

  @Override
  public boolean supports(Exchange exchange) {
    String from = exchange.getFromEndpoint().toString();
    return from.contains("vertx-websocket");
  }

  @Override
  public void format(Exchange exchange, ErrorMeta meta) {
    log.debug("Handling WebSocket error - Code: {}, Message: {}", meta.code(), meta.message());

    // Create error message for WebSocket
    Error error = new Error();
    error.setCode(meta.code());
    error.setMessage(meta.message());

    // Set the error as the message body
    // The WebSocket component will send this through the socket
    exchange.getIn().setBody(error);
  }
}
