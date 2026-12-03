#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "JMS")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.jms;

import org.apache.camel.builder.RouteBuilder;

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.component.jackson.JacksonDataFormat;
#end

import org.apache.camel.component.jms.JmsConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import ${package}.constants.Constants;
import org.camelbee.config.CamelBeeRouteConfigurer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.model.dataformat.AvroLibrary;

/**
 * Jms Producer Route.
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
public class JmsProducerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final ObjectMapper objectMapper;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

#if($framework.equals("QUARKUS"))
    JacksonDataFormat dataFormat = new JacksonDataFormat();
    dataFormat.setObjectMapper(objectMapper);
#end

#if($backendOperations.contains("CRO"))
      from("direct:createOrderJms").routeId("createOrderJmsRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
          .removeHeader(JmsConstants.JMS_MESSAGE_TYPE)
          .removeHeader("*")
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
         #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
#elseif($backendDetails.contains("PROTO"))
        
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end

        .to(
            "jms:queue:{{${serviceName.toLowerCase()}.southbound-createorder-queue}}?disableReplyTo=true&clientId=camelbee"
#if($backendDetails.contains("JSON") || $backendDetails.contains("XML") )
      + "&jmsMessageType=Text");
#elseif($backendDetails.contains("PROTO") || $backendDetails.contains("AVRO"))
        + "&jmsMessageType=Bytes");
#end
#end


#if($backendOperations.contains("REO"))
      from("direct:replaceOrderJms").routeId("replaceOrderJmsRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
          .removeHeader(JmsConstants.JMS_MESSAGE_TYPE)
          .removeHeader("*")
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
        .to(
            "jms:queue:{{${serviceName.toLowerCase()}.southbound-replaceorder-queue}}?disableReplyTo=true&clientId=camelbee"
#if($backendDetails.contains("JSON") || $backendDetails.contains("XML") )
      + "&jmsMessageType=Text");
#elseif($backendDetails.contains("PROTO") || $backendDetails.contains("AVRO"))
        + "&jmsMessageType=Bytes");
#end
#end

#if($backendOperations.contains("UPO"))
      from("direct:updateOrderJms").routeId("updateOrderJmsRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
          .removeHeader(JmsConstants.JMS_MESSAGE_TYPE)
          .removeHeader("*")
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
        .to(
            "jms:queue:{{${serviceName.toLowerCase()}.southbound-updateorder-queue}}?disableReplyTo=true&clientId=camelbee"
#if($backendDetails.contains("JSON") || $backendDetails.contains("XML") )
      + "&jmsMessageType=Text");
#elseif($backendDetails.contains("PROTO") || $backendDetails.contains("AVRO"))
        + "&jmsMessageType=Bytes");
#end
#end

#if($backendOperations.contains("DEO"))
      from("direct:deleteOrderJms").routeId("deleteOrderJmsRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
          .removeHeader(JmsConstants.JMS_MESSAGE_TYPE)
          .removeHeader("*")
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))

        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
#elseif($backendDetails.contains("PROTO"))

        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))

        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end

        .to(
            "jms:queue:{{${serviceName.toLowerCase()}.southbound-deleteorder-queue}}?disableReplyTo=true&clientId=camelbee"
#if($backendDetails.contains("JSON") || $backendDetails.contains("XML") )
          + "&jmsMessageType=Text");
#elseif($backendDetails.contains("PROTO") || $backendDetails.contains("AVRO"))
        + "&jmsMessageType=Bytes");
#end
#end



  }
}
