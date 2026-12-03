package ${package}.exception.response;

import static org.apache.camel.Exchange.HTTP_RESPONSE_CODE;

import ${package}.exception.ErrorMeta;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import io.quarkiverse.mcp.server.ToolCallException;
import jakarta.enterprise.context.ApplicationScoped;
#end

/**
 * Error mapper for MCP/JSON-RPC endpoints.
 * JSON-RPC typically returns 200 OK with error details in the response.
 */
#if( $framework.equals("SPRINGBOOT"))
@Component
#elseif( $framework.equals("QUARKUS"))
@ApplicationScoped
#end
@Slf4j
public class McpErrorResponseFormatter implements ResponseFormatter {

  @Override
  public boolean supports(Exchange exchange) {
    String from = exchange.getFromEndpoint().toString();
    return from.contains("mcp");
  }

  @Override
  public void format(Exchange exchange, ErrorMeta meta) {
    log.debug("Handling MCP  error - Code: {}, Message: {}, HTTP Status: {}",
        meta.code(), meta.message(), meta.status());
#if( $framework.equals("SPRINGBOOT"))
    RuntimeException toolCallException = new RuntimeException(meta.message());
#elseif( $framework.equals("QUARKUS"))
    ToolCallException toolCallException = new ToolCallException(meta.message());
#end
    exchange.getMessage().setBody(toolCallException);
  }
}
