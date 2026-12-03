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
public class CentralSendPlainTextRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());


    from("direct:centralSendPlainText").routeId("centralSendPlainTextRoute")
        .setProperty(Constants.ORIGINAL_BODY, body())
#if($backendRestOperations.contains("SPT"))
         .to("direct:sendPlainTextRest")
#end
#if($backendSoapOperations.contains("SPT"))
         .to("direct:sendPlainTextSoap")
#end
#if($backendAmqpOperations.contains("SPT"))
         .to("direct:sendPlainTextAmqp")
#end
#if($backendJmsOperations.contains("SPT"))
         .to("direct:sendPlainTextJms")
#end
#if($backendKafkaOperations.contains("SPT"))
         .to("direct:sendPlainTextKafka")
#end
#if($backendMqttOperations.contains("SPT"))
         .to("direct:sendPlainTextMqtt")
#end
#if($backendRabbitMqOperations.contains("SPT"))
         .to("direct:sendPlainTextRabbitMq")
#end
#if($backendAwsSqsOperations.contains("SPT"))
         .to("direct:sendPlainTextAwsSqs")
#end
#if($backendWebsocketOperations.contains("SPT"))
         .to("direct:sendPlainTextWebSocket")
#end
#if($backendAwsSnsOperations.contains("SPT"))
         .to("direct:sendPlainTextAwsSns")
#end
#if($backendNettyOperations.contains("SPT"))
         .to("direct:sendPlainTextNetty")
#end
#if($backendFileOperations.contains("SPT"))
         .to("direct:sendPlainTextFile")
#end
#if($backendFtpOperations.contains("SPT"))
         .to("direct:sendPlainTextFtp")
#end
#if($backendAwsS3Operations.contains("SPT"))
         .to("direct:sendPlainTextAwsS3")
#end
#if($backendCacheOperations.contains("SPT"))
         .to("direct:sendPlainTextCache")
#end
#if($backendSqlOperations.contains("SPT"))
         .to("direct:sendPlainTextJdbc")
#end
#if($backendJpaOperations.contains("SPT"))
         .to("direct:sendPlainTextJpa")
#end
#if($backendCassandraOperations.contains("SPT"))
         .to("direct:sendPlainTextCassandra")
#end
#if($backendMongoDbOperations.contains("SPT"))
         .to("direct:sendPlainTextMongoDb")
#end
#if($backendAwsDynamoDbOperations.contains("SPT"))
         .to("direct:sendPlainTextAwsDynamoDb")
#end
#if($backendSseOperations.contains("SPT"))
         .to("direct:sendPlainTextSse")
#end
#if($backendAwslambdaOperations.contains("SPT"))
         .to("direct:sendPlainTextAwsLambda")
#end
#if($backendWhatsupOperations.contains("SPT"))
         .to("direct:sendPlainTextWhatsUp")
#end
#if($backendEmailOperations.contains("SPT"))
         .to("direct:sendPlainTextEmail")
#end
#if($backendMockOperations.contains("SPT"))
         .to("direct:sendPlainTextMock")
#end
;

  }
}
