#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.routes.central;

import org.apache.camel.builder.RouteBuilder;

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.component.jackson.JacksonDataFormat;
#end
import ${package}.utils.ValidationUtils;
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
public class CentralDeleteOrderRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

    from("direct:centralDeleteOrder").routeId("centralDeleteOrderRoute")
        .process(exchange -> {
          // Validate header values to prevent injection vulnerabilities
          ValidationUtils.validateNumericHeader(exchange, "id", 1, Integer.MAX_VALUE);
          ValidationUtils.validateSalesChannel(exchange);
        })
      .setProperty(Constants.ORIGINAL_BODY, body())
#if($backendRestOperations.contains("DEO"))
         .to("direct:deleteOrderRest").id("deleteOrderRestEndpoint")
#end
#if($backendSoapOperations.contains("DEO"))
         .to("direct:deleteOrderSoap").id("deleteOrderSoapEndpoint")
#end
#if($backendGrpcOperations.contains("DEO"))
         .to("direct:deleteOrderGrpc").id("deleteOrderGrpcEndpoint")
#end
#if($backendSqlOperations.contains("DEO"))
         .to("direct:deleteOrderSql").id("deleteOrderSqlEndpoint")
#end
#if($backendJpaOperations.contains("DEO"))
         .to("direct:deleteOrderJpa").id("deleteOrderJpaEndpoint")
#end
#if($backendCassandraOperations.contains("DEO"))
         .to("direct:deleteOrderCassandra").id("deleteOrderCassandraEndpoint")
#end
#if($backendMongoDbOperations.contains("DEO"))
         .to("direct:deleteOrderMongoDb").id("deleteOrderMongoDbEndpoint")
#end
#if($backendAwsDynamoDbOperations.contains("DEO"))
         .to("direct:deleteOrderAwsDynamoDb").id("deleteOrderAwsDynamoDbEndpoint")
#end
#if($backendAmqpOperations.contains("DEO"))
         .to("direct:deleteOrderAmqp").id("deleteOrderAmqpEndpoint")
#end
#if($backendJmsOperations.contains("DEO"))
         .to("direct:deleteOrderJms").id("deleteOrderJmsEndpoint")
#end
#if($backendKafkaOperations.contains("DEO"))
         .to("direct:deleteOrderKafka").id("deleteOrderKafkaEndpoint")
#end
#if($backendMqttOperations.contains("DEO"))
         .to("direct:deleteOrderMqtt").id("deleteOrderMqttEndpoint")
#end
#if($backendRabbitMqOperations.contains("DEO"))
         .to("direct:deleteOrderRabbitMq").id("deleteOrderRabbitMqEndpoint")
#end
#if($backendAwsSqsOperations.contains("DEO"))
         .to("direct:deleteOrderAwsSqs").id("deleteOrderAwsSqsEndpoint")
#end
#if($backendWebsocketOperations.contains("DEO"))
         .to("direct:deleteOrderWebSocket").id("deleteOrderWebSocketEndpoint")
#end
#if($backendAwsSnsOperations.contains("DEO"))
         .to("direct:deleteOrderAwsSns").id("deleteOrderAwsSnsEndpoint")
#end
#if($backendNettyOperations.contains("DEO"))
         .to("direct:deleteOrderNetty").id("deleteOrderNettyEndpoint")
#end
#if($backendFileOperations.contains("DEO"))
         .to("direct:deleteOrderFile").id("deleteOrderFileEndpoint")
#end
#if($backendFtpOperations.contains("DEO"))
         .to("direct:deleteOrderFtp").id("deleteOrderFtpEndpoint")
#end
#if($backendSftpOperations.contains("DEO"))
         .to("direct:deleteOrderSftp").id("deleteOrderSftpEndpoint")
#end
#if($backendAwsS3Operations.contains("DEO"))
         .to("direct:deleteOrderAwsS3").id("deleteOrderAwsS3Endpoint")
#end
#if($backendCacheOperations.contains("DEO"))
         .to("direct:deleteOrderCache").id("deleteOrderCacheEndpoint")
#end
#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
         .to("direct:deleteOrderLangchain4jembedding").id("deleteOrderLangchain4jembeddingEndpoint")
#end
#if($backendSseOperations.contains("DEO"))
         .to("direct:deleteOrderSse").id("deleteOrderSseEndpoint")
#end
#if($backendAwslambdaOperations.contains("DEO"))
         .to("direct:deleteOrderAwsLambda").id("deleteOrderAwsLambdaEndpoint")
#end
#if($backendWhatsupOperations.contains("DEO"))
         .to("direct:deleteOrderWhatsUp").id("deleteOrderWhatsUpEndpoint")
#end
#if($backendEmailOperations.contains("DEO"))
         .to("direct:deleteOrderEmail").id("deleteOrderEmailEndpoint")
#end
#if($backendMockOperations.contains("DEO"))
         .to("direct:deleteOrderMock").id("deleteOrderMockEndpoint")
#end
    ;

  }
}
