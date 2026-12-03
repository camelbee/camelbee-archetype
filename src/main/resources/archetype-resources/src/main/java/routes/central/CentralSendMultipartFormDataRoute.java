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
public class CentralSendMultipartFormDataRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());


    from("direct:centralSendMultipartFormData").routeId("centralSendMultipartFormDataRoute")
        .setProperty(Constants.ORIGINAL_BODY, body())
#if($backendRestOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataRest")
#end
#if($backendSoapOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataSoap")
#end
#if($backendAmqpOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataAmqp")
#end
#if($backendJmsOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataJms")
#end
#if($backendKafkaOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataKafka")
#end
#if($backendMqttOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataMqtt")
#end
#if($backendRabbitMqOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataRabbitMq")
#end
#if($backendAwsSqsOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataAwsSqs")
#end
#if($backendWebsocketOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataWebSocket")
#end
#if($backendAwsSnsOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataAwsSns")
#end
#if($backendNettyOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataNetty")
#end
#if($backendFileOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataFile")
#end
#if($backendFtpOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataFtp")
#end
#if($backendAwsS3Operations.contains("SMD"))
         .to("direct:sendMultipartFormDataAwsS3")
#end
#if($backendCacheOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataCache")
#end
#if($backendSqlOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataJdbc")
#end
#if($backendJpaOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataJpa")
#end
#if($backendCassandraOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataCassandra")
#end
#if($backendMongoDbOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataMongoDb")
#end
#if($backendAwsDynamoDbOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataAwsDynamoDb")
#end
#if($backendSseOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataSse")
#end
#if($backendAwslambdaOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataAwsLambda")
#end
#if($backendWhatsupOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataWhatsUp")
#end
#if($backendEmailOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataEmail")
#end
#if($backendMockOperations.contains("SMD"))
         .to("direct:sendMultipartFormDataMock")
#end
;

  }
}
