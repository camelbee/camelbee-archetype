#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.routes.central;

import org.apache.camel.builder.RouteBuilder;

import ${package}.utils.ValidationUtils;
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.component.jackson.JacksonDataFormat;
#end

import java.util.Arrays;
import java.util.Optional;
import lombok.SneakyThrows;
import org.apache.camel.Exchange;
import org.apache.camel.ValidationException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ${package}.constants.Constants;
import ${package}.exception.GenericExceptionHandler;
import org.camelbee.config.CamelBeeRouteConfigurer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


/**
 * Order Route.
 *
 * @author camelbee
 */
#if( $framework.equals("SPRINGBOOT"))
  @Component
#elseif( $framework.equals("QUARKUS"))
  @ApplicationScoped
#end
@RequiredArgsConstructor
@Slf4j
public class CentralListOrdersRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

    from("direct:centralListOrders").routeId("centralListOrdersRoute")
      .setProperty(Constants.ORIGINAL_BODY, body())
        .process(exchange -> {
          // Validate header values to prevent injection vulnerabilities
          ValidationUtils.validateNumericHeader(exchange, "page", 1, Integer.MAX_VALUE);
          ValidationUtils.validateNumericHeader(exchange, "pageSize", 1, 100);
          ValidationUtils.validateSalesChannel(exchange);
        })
#if($backendRestOperations.contains("LSO"))
         .to("direct:listOrdersRest").id("listOrdersRestEndpoint")
#end
#if($backendSoapOperations.contains("LSO"))
         .to("direct:listOrdersSoap").id("listOrdersSoapEndpoint")
#end
#if($backendGrpcOperations.contains("LSO"))
         .to("direct:listOrdersGrpc").id("listOrdersGrpcEndpoint")
#end
#if($backendSqlOperations.contains("LSO"))
         .to("direct:listOrdersSql").id("listOrdersSqlEndpoint")
#end
#if($backendJpaOperations.contains("LSO"))
         .to("direct:listOrdersJpa").id("listOrdersJpaEndpoint")
#end
#if($backendCassandraOperations.contains("LSO"))
         .to("direct:listOrdersCassandra").id("listOrdersCassandraEndpoint")
#end
#if($backendMongoDbOperations.contains("LSO"))
         .to("direct:listOrdersMongoDb").id("listOrdersMongoDbEndpoint")
#end
#if($backendAwsDynamoDbOperations.contains("LSO"))
         .to("direct:listOrdersAwsDynamoDb").id("listOrdersAwsDynamoDbEndpoint")
#end
#if($backendNettyOperations.contains("LSO"))
         .to("direct:listOrdersNetty").id("listOrdersNettyEndpoint")
#end
#if($backendWebsocketOperations.contains("LSO"))
         .to("direct:listOrdersWebSocket").id("listOrdersWebSocketEndpoint")
#end
#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
         .to("direct:listOrdersLangchain4jembedding").id("listOrdersLangchain4jembeddingEndpoint")
#end
#if($backendMockOperations.contains("LSO"))
         .to("direct:listOrdersMock").id("listOrdersMockEndpoint")
#end
    ;
  }
}
