package ${package}.exception.response;

import static org.apache.camel.Exchange.HTTP_RESPONSE_CODE;

import ${package}.exception.ErrorMeta;
import ${package}.exception.GraphQlErrorException;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end

/**
 * Error mapper for GraphQL endpoints.
 * GraphQL typically returns 200 OK with errors in the response body.
 */
#if( $framework.equals("SPRINGBOOT"))
@Component
#elseif( $framework.equals("QUARKUS"))
@ApplicationScoped
#end
@Slf4j
public class GraphqlErrorResponseFormatter implements ResponseFormatter {

  @Override
  public boolean supports(Exchange exchange) {
    String from = exchange.getFromEndpoint().toString();
    return from.contains("graphql");
  }

  @Override
  public void format(Exchange exchange, ErrorMeta meta) {
    log.debug("Handling GraphQL error - Code: {}, Message: {}", meta.code(), meta.message());

    // GraphQL always returns 200 OK, even for errors
    exchange.getMessage().setHeader(HTTP_RESPONSE_CODE, 200);

    // Create GraphQL error response
    GraphQlErrorException graphQlError = new GraphQlErrorException(meta.message(), meta.code());
    exchange.getMessage().setBody(graphQlError);
  }
}
