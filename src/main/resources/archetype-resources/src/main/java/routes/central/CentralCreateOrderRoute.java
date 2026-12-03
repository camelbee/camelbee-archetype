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
import org.apache.camel.ValidationException;
import ${package}.model.domain.Order;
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
public class CentralCreateOrderRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

    from("direct:centralCreateOrder").routeId("centralCreateOrderRoute")
        .process(exchange -> {
          Order order = exchange.getIn().getBody(Order.class);
          if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new ValidationException(exchange,"Order items cannot be empty!");
          }
        })
        .setProperty(Constants.ORIGINAL_BODY, body())
#if($backendRestOperations.contains("CRO"))
         .to("direct:createOrderRest").id("createOrderRestEndpoint")
#end
#if($backendSoapOperations.contains("CRO"))
         .to("direct:createOrderSoap").id("createOrderSoapEndpoint")
#end
#if($backendGrpcOperations.contains("CRO"))
         .to("direct:createOrderGrpc").id("createOrderGrpcEndpoint")
#end
#if($backendSqlOperations.contains("CRO"))
         .to("direct:createOrderSql").id("createOrderSqlEndpoint")
#end
#if($backendJpaOperations.contains("CRO"))
         .to("direct:createOrderJpa").id("createOrderJpaEndpoint")
#end
#if($backendCassandraOperations.contains("CRO"))
         .to("direct:createOrderCassandra").id("createOrderCassandraEndpoint")
#end
#if($backendMongoDbOperations.contains("CRO"))
         .to("direct:createOrderMongoDb").id("createOrderMongoDbEndpoint")
#end
#if($backendAwsDynamoDbOperations.contains("CRO"))
         .to("direct:createOrderAwsDynamoDb").id("createOrderAwsDynamoDbEndpoint")
#end
#if($backendAmqpOperations.contains("CRO"))
         .to("direct:createOrderAmqp").id("createOrderAmqpEndpoint")
#end
#if($backendJmsOperations.contains("CRO"))
         .to("direct:createOrderJms").id("createOrderJmsEndpoint")
#end
#if($backendKafkaOperations.contains("CRO"))
         .to("direct:createOrderKafka").id("createOrderKafkaEndpoint")
#end
#if($backendMqttOperations.contains("CRO"))
         .to("direct:createOrderMqtt").id("createOrderMqttEndpoint")
#end
#if($backendRabbitMqOperations.contains("CRO"))
         .to("direct:createOrderRabbitMq").id("createOrderRabbitMqEndpoint")
#end
#if($backendAwsSqsOperations.contains("CRO"))
         .to("direct:createOrderAwsSqs").id("createOrderAwsSqsEndpoint")
#end
#if($backendWebsocketOperations.contains("CRO"))
         .to("direct:createOrderWebSocket").id("createOrderWebSocketEndpoint")
#end
#if($backendAwsSnsOperations.contains("CRO"))
         .to("direct:createOrderAwsSns").id("createOrderAwsSnsEndpoint")
#end
#if($backendNettyOperations.contains("CRO"))
         .to("direct:createOrderNetty").id("createOrderNettyEndpoint")
#end
#if($backendFileOperations.contains("CRO"))
         .to("direct:createOrderFile").id("createOrderFileEndpoint")
#end
#if($backendFtpOperations.contains("CRO"))
         .to("direct:createOrderFtp").id("createOrderFtpEndpoint")
#end
#if($backendSftpOperations.contains("CRO"))
         .to("direct:createOrderSftp").id("createOrderSftpEndpoint")
#end
#if($backendAwsS3Operations.contains("CRO"))
         .to("direct:createOrderAwsS3").id("createOrderAwsS3Endpoint")
#end
#if($backendCacheOperations.contains("CRO"))
         .to("direct:createOrderCache").id("createOrderCacheEndpoint")
#end
#if($backendLangChain4jAgentOperations.contains("CRO"))
         .to("direct:createOrderLangchain4jagent").id("createOrderLangchain4jagentEndpoint")
#end
#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
         .to("direct:createOrderLangchain4jembedding").id("createOrderLangchain4jembeddingEndpoint")
#end
#if($backendSseOperations.contains("CRO"))
         .to("direct:createOrderSse").id("createOrderSseEndpoint")
#end
#if($backendAwslambdaOperations.contains("CRO"))
         .to("direct:createOrderAwsLambda").id("createOrderAwsLambdaEndpoint")
#end
#if($backendWhatsupOperations.contains("CRO"))
         .to("direct:createOrderWhatsUp").id("createOrderWhatsUpEndpoint")
#end
#if($backendEmailOperations.contains("CRO"))
         .to("direct:createOrderEmail").id("createOrderEmailEndpoint")
#end
#if($backendMockOperations.contains("CRO"))
         .to("direct:createOrderMock").id("createOrderMockEndpoint")
#end
        .setBody(exchangeProperty(Constants.ACTUAL_RESPONSE_BODY));

  }
}
