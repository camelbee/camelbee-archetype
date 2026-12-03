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
public class CentralGetOrderRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

    from("direct:centralGetOrder").routeId("centralGetOrderRoute")
        .process(exchange -> {
          // Validate header values to prevent injection vulnerabilities
          ValidationUtils.validateNumericHeader(exchange, "id", 1, Integer.MAX_VALUE);
          ValidationUtils.validateSalesChannel(exchange);
        })
#if($backendRestOperations.contains("GEO"))
         .to("direct:getOrderRest").id("getOrderRestEndpoint")
#end
#if($backendSoapOperations.contains("GEO"))
         .to("direct:getOrderSoap").id("getOrderSoapEndpoint")
#end
#if($backendGrpcOperations.contains("GEO"))
         .to("direct:getOrderGrpc").id("getOrderGrpcEndpoint")
#end
#if($backendSqlOperations.contains("GEO"))
         .to("direct:getOrderSql").id("getOrderSqlEndpoint")
#end
#if($backendJpaOperations.contains("GEO"))
         .to("direct:getOrderJpa").id("getOrderJpaEndpoint")
#end
#if($backendCassandraOperations.contains("GEO"))
         .to("direct:getOrderCassandra").id("getOrderCassandraEndpoint")
#end
#if($backendMongoDbOperations.contains("GEO"))
         .to("direct:getOrderMongoDb").id("getOrderMongoDbEndpoint")
#end
#if($backendAwsDynamoDbOperations.contains("GEO"))
         .to("direct:getOrderAwsDynamoDb").id("getOrderAwsDynamoDbEndpoint")
#end
#if($backendNettyOperations.contains("GEO"))
         .to("direct:getOrderNetty").id("getOrderNettyEndpoint")
#end
#if($backendWebsocketOperations.contains("GEO"))
         .to("direct:getOrderWebSocket").id("getOrderWebSocketEndpoint")
#end
#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
         .to("direct:getOrderLangchain4jembedding").id("getOrderLangchain4jembeddingEndpoint")
#end
#if($backendMockOperations.contains("GEO"))
         .to("direct:getOrderMock").id("getOrderMockEndpoint")
#end
    ;

  }
}
