#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "MQTT")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.mqtt;

import org.apache.camel.builder.RouteBuilder;

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.component.jackson.JacksonDataFormat;
#end

import com.fasterxml.jackson.databind.ObjectMapper;
import ${package}.constants.Constants;
import org.camelbee.config.CamelBeeRouteConfigurer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.model.dataformat.AvroLibrary;

/**
 * MQTT Producer Route.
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
public class MqttProducerRoute extends RouteBuilder {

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
      from("direct:createOrderMqtt").routeId("createOrderMqttRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .convertBodyTo(byte[].class)
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
        .convertBodyTo(byte[].class)
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
        .to("paho-mqtt5:{{${serviceName.toLowerCase()}.southbound-createorder-topic}}"
            + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=camelbee-createorder-producer");
#end

#if($backendOperations.contains("REO"))
      from("direct:replaceOrderMqtt").routeId("replaceOrderMqttRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .convertBodyTo(byte[].class)
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
        .convertBodyTo(byte[].class)
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
        .to("paho-mqtt5:{{${serviceName.toLowerCase()}.southbound-replaceorder-topic}}"
            + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=camelbee-replaceorder-producer");
#end

#if($backendOperations.contains("UPO"))
      from("direct:updateOrderMqtt").routeId("updateOrderMqttRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .convertBodyTo(byte[].class)
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
        .convertBodyTo(byte[].class)
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
        .to("paho-mqtt5:{{${serviceName.toLowerCase()}.southbound-updateorder-topic}}"
            + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=camelbee-updateorder-producer");
#end

#if($backendOperations.contains("DEO"))
      from("direct:deleteOrderMqtt").routeId("deleteOrderMqttRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .convertBodyTo(byte[].class)
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
        .convertBodyTo(byte[].class)
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
        .to("paho-mqtt5:{{${serviceName.toLowerCase()}.southbound-deleteorder-topic}}"
            + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=camelbee-deleteorder-producer");
#end

  }
}
