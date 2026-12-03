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
 * Replace Order Route.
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
public class CentralReplaceOrderRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

    from("direct:centralReplaceOrder").routeId("centralReplaceOrderRoute")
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
#if($backendRestOperations.contains("REO"))
         .to("direct:replaceOrderRest").id("replaceOrderRestEndpoint")
#end
#if($backendSoapOperations.contains("REO"))
         .to("direct:replaceOrderSoap").id("replaceOrderSoapEndpoint")
#end
#if($backendGrpcOperations.contains("REO"))
         .to("direct:replaceOrderGrpc").id("replaceOrderGrpcEndpoint")
#end
#if($backendSqlOperations.contains("REO"))
         .to("direct:replaceOrderSql").id("replaceOrderSqlEndpoint")
#end
#if($backendJpaOperations.contains("REO"))
         .to("direct:replaceOrderJpa").id("replaceOrderJpaEndpoint")
#end
#if($backendCassandraOperations.contains("REO"))
         .to("direct:replaceOrderCassandra").id("replaceOrderCassandraEndpoint")
#end
#if($backendMongoDbOperations.contains("REO"))
         .to("direct:replaceOrderMongoDb").id("replaceOrderMongoDbEndpoint")
#end
#if($backendAwsDynamoDbOperations.contains("REO"))
         .to("direct:replaceOrderAwsDynamoDb").id("replaceOrderAwsDynamoDbEndpoint")
#end
#if($backendAmqpOperations.contains("REO"))
         .to("direct:replaceOrderAmqp").id("replaceOrderAmqpEndpoint")
#end
#if($backendJmsOperations.contains("REO"))
         .to("direct:replaceOrderJms").id("replaceOrderJmsEndpoint")
#end
#if($backendKafkaOperations.contains("REO"))
         .to("direct:replaceOrderKafka").id("replaceOrderKafkaEndpoint")
#end
#if($backendMqttOperations.contains("REO"))
         .to("direct:replaceOrderMqtt").id("replaceOrderMqttEndpoint")
#end
#if($backendRabbitMqOperations.contains("REO"))
         .to("direct:replaceOrderRabbitMq").id("replaceOrderRabbitMqEndpoint")
#end
#if($backendAwsSqsOperations.contains("REO"))
         .to("direct:replaceOrderAwsSqs").id("replaceOrderAwsSqsEndpoint")
#end
#if($backendWebsocketOperations.contains("REO"))
         .to("direct:replaceOrderWebSocket").id("replaceOrderWebSocketEndpoint")
#end
#if($backendAwsSnsOperations.contains("REO"))
         .to("direct:replaceOrderAwsSns").id("replaceOrderAwsSnsEndpoint")
#end
#if($backendNettyOperations.contains("REO"))
         .to("direct:replaceOrderNetty").id("replaceOrderNettyEndpoint")
#end
#if($backendFileOperations.contains("REO"))
         .to("direct:replaceOrderFile").id("replaceOrderFileEndpoint")
#end
#if($backendFtpOperations.contains("REO"))
         .to("direct:replaceOrderFtp").id("replaceOrderFtpEndpoint")
#end
#if($backendSftpOperations.contains("REO"))
         .to("direct:replaceOrderSftp").id("replaceOrderSftpEndpoint")
#end
#if($backendAwsS3Operations.contains("REO"))
         .to("direct:replaceOrderAwsS3").id("replaceOrderAwsS3Endpoint")
#end
#if($backendCacheOperations.contains("REO"))
         .to("direct:replaceOrderCache").id("replaceOrderCacheEndpoint")
#end
#if($backendLangChain4jEmbeddingOperations.contains("REO"))
         .to("direct:replaceOrderLangchain4jembedding").id("replaceOrderLangchain4jembeddingEndpoint")
#end
#if($backendSseOperations.contains("REO"))
         .to("direct:replaceOrderSse").id("replaceOrderSseEndpoint")
#end
#if($backendAwslambdaOperations.contains("REO"))
         .to("direct:replaceOrderAwsLambda").id("replaceOrderAwsLambdaEndpoint")
#end
#if($backendWhatsupOperations.contains("REO"))
         .to("direct:replaceOrderWhatsUp").id("replaceOrderWhatsUpEndpoint")
#end
#if($backendEmailOperations.contains("REO"))
         .to("direct:replaceOrderEmail").id("replaceOrderEmailEndpoint")
#end
#if($backendMockOperations.contains("REO"))
         .to("direct:replaceOrderMock").id("replaceOrderMockEndpoint")
#end
        .setBody(exchangeProperty(Constants.ACTUAL_RESPONSE_BODY))
    ;

  }
}
