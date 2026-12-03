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
 * Update Order Route.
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
public class CentralUpdateOrderRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

    from("direct:centralUpdateOrder").routeId("centralUpdateOrderRoute")
        .process(exchange -> {
          Order order = exchange.getIn().getBody(Order.class);
          if (order.getId() == null) {
            throw new ValidationException(exchange,"Order id cannot be empty!");
          }
          if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new ValidationException(exchange,"Order items cannot be empty!");
          }
        })
        .setProperty(Constants.ORIGINAL_BODY, body())
#if($backendRestOperations.contains("UPO"))
         .to("direct:updateOrderRest").id("updateOrderRestEndpoint")
#end
#if($backendSoapOperations.contains("UPO"))
         .to("direct:updateOrderSoap").id("updateOrderSoapEndpoint")
#end
#if($backendGrpcOperations.contains("UPO"))
         .to("direct:updateOrderGrpc").id("updateOrderGrpcEndpoint")
#end
#if($backendSqlOperations.contains("UPO"))
         .to("direct:updateOrderSql").id("updateOrderSqlEndpoint")
#end
#if($backendJpaOperations.contains("UPO"))
         .to("direct:updateOrderJpa").id("updateOrderJpaEndpoint")
#end
#if($backendCassandraOperations.contains("UPO"))
         .to("direct:updateOrderCassandra").id("updateOrderCassandraEndpoint")
#end
#if($backendMongoDbOperations.contains("UPO"))
         .to("direct:updateOrderMongoDb").id("updateOrderMongoDbEndpoint")
#end
#if($backendAwsDynamoDbOperations.contains("UPO"))
         .to("direct:updateOrderAwsDynamoDb").id("updateOrderAwsDynamoDbEndpoint")
#end
#if($backendAmqpOperations.contains("UPO"))
         .to("direct:updateOrderAmqp").id("updateOrderAmqpEndpoint")
#end
#if($backendJmsOperations.contains("UPO"))
         .to("direct:updateOrderJms").id("updateOrderJmsEndpoint")
#end
#if($backendKafkaOperations.contains("UPO"))
         .to("direct:updateOrderKafka").id("updateOrderKafkaEndpoint")
#end
#if($backendMqttOperations.contains("UPO"))
         .to("direct:updateOrderMqtt").id("updateOrderMqttEndpoint")
#end
#if($backendRabbitMqOperations.contains("UPO"))
         .to("direct:updateOrderRabbitMq").id("updateOrderRabbitMqEndpoint")
#end
#if($backendAwsSqsOperations.contains("UPO"))
         .to("direct:updateOrderAwsSqs").id("updateOrderAwsSqsEndpoint")
#end
#if($backendWebsocketOperations.contains("UPO"))
         .to("direct:updateOrderWebSocket").id("updateOrderWebSocketEndpoint")
#end
#if($backendAwsSnsOperations.contains("UPO"))
         .to("direct:updateOrderAwsSns").id("updateOrderAwsSnsEndpoint")
#end
#if($backendNettyOperations.contains("UPO"))
         .to("direct:updateOrderNetty").id("updateOrderNettyEndpoint")
#end
#if($backendFileOperations.contains("UPO"))
         .to("direct:updateOrderFile").id("updateOrderFileEndpoint")
#end
#if($backendFtpOperations.contains("UPO"))
         .to("direct:updateOrderFtp").id("updateOrderFtpEndpoint")
#end
#if($backendSftpOperations.contains("UPO"))
         .to("direct:updateOrderSftp").id("updateOrderSftpEndpoint")
#end
#if($backendAwsS3Operations.contains("UPO"))
         .to("direct:updateOrderAwsS3").id("updateOrderAwsS3Endpoint")
#end
#if($backendCacheOperations.contains("UPO"))
         .to("direct:updateOrderCache").id("updateOrderCacheEndpoint")
#end
#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
         .to("direct:updateOrderLangchain4jembedding").id("updateOrderLangchain4jembeddingEndpoint")
#end
#if($backendSseOperations.contains("UPO"))
         .to("direct:updateOrderSse").id("updateOrderSseEndpoint")
#end
#if($backendAwslambdaOperations.contains("UPO"))
         .to("direct:updateOrderAwsLambda").id("updateOrderAwsLambdaEndpoint")
#end
#if($backendWhatsupOperations.contains("UPO"))
         .to("direct:updateOrderWhatsUp").id("updateOrderWhatsUpEndpoint")
#end
#if($backendEmailOperations.contains("UPO"))
         .to("direct:updateOrderEmail").id("updateOrderEmailEndpoint")
#end
#if($backendMockOperations.contains("UPO"))
         .to("direct:updateOrderMock").id("updateOrderMockEndpoint")
#end
        .setBody(exchangeProperty(Constants.ACTUAL_RESPONSE_BODY));

  }
}
