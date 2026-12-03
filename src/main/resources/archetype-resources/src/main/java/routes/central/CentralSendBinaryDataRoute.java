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
public class CentralSendBinaryDataRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());


    from("direct:centralSendBinaryData").routeId("centralSendBinaryDataRoute")
        .setProperty(Constants.ORIGINAL_BODY, body())
#if($backendRestOperations.contains("SBD"))
         .to("direct:sendBinaryDataRest")
#end
#if($backendSoapOperations.contains("SBD"))
         .to("direct:sendBinaryDataSoap")
#end
#if($backendAmqpOperations.contains("SBD"))
         .to("direct:sendBinaryDataAmqp")
#end
#if($backendJmsOperations.contains("SBD"))
         .to("direct:sendBinaryDataJms")
#end
#if($backendKafkaOperations.contains("SBD"))
         .to("direct:sendBinaryDataKafka")
#end
#if($backendMqttOperations.contains("SBD"))
         .to("direct:sendBinaryDataMqtt")
#end
#if($backendRabbitMqOperations.contains("SBD"))
         .to("direct:sendBinaryDataRabbitMq")
#end
#if($backendAwsSqsOperations.contains("SBD"))
         .to("direct:sendBinaryDataAwsSqs")
#end
#if($backendWebsocketOperations.contains("SBD"))
         .to("direct:sendBinaryDataWebSocket")
#end
#if($backendAwsSnsOperations.contains("SBD"))
         .to("direct:sendBinaryDataAwsSns")
#end
#if($backendNettyOperations.contains("SBD"))
         .to("direct:sendBinaryDataNetty")
#end
#if($backendFileOperations.contains("SBD"))
         .to("direct:sendBinaryDataFile")
#end
#if($backendFtpOperations.contains("SBD"))
         .to("direct:sendBinaryDataFtp")
#end
#if($backendAwsS3Operations.contains("SBD"))
         .to("direct:sendBinaryDataAwsS3")
#end
#if($backendCacheOperations.contains("SBD"))
         .to("direct:sendBinaryDataCache")
#end
#if($backendSqlOperations.contains("SBD"))
         .to("direct:sendBinaryDataJdbc")
#end
#if($backendJpaOperations.contains("SBD"))
         .to("direct:sendBinaryDataJpa")
#end
#if($backendCassandraOperations.contains("SBD"))
         .to("direct:sendBinaryDataCassandra")
#end
#if($backendMongoDbOperations.contains("SBD"))
         .to("direct:sendBinaryDataMongoDb")
#end
#if($backendAwsDynamoDbOperations.contains("SBD"))
         .to("direct:sendBinaryDataAwsDynamoDb")
#end
#if($backendSseOperations.contains("SBD"))
         .to("direct:sendBinaryDataSse")
#end
#if($backendAwslambdaOperations.contains("SBD"))
         .to("direct:sendBinaryDataAwsLambda")
#end
#if($backendWhatsupOperations.contains("SBD"))
         .to("direct:sendBinaryDataWhatsUp")
#end
#if($backendEmailOperations.contains("SBD"))
         .to("direct:sendBinaryDataEmail")
#end
#if($backendMockOperations.contains("SBD"))
         .to("direct:sendBinaryDataMock")
#end
;

  }
}
