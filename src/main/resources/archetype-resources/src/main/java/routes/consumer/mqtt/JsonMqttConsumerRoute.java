#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "MQTT")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.mqtt;

#if($interfaceOperations.contains("CRB"))
import java.util.List;
#end
import org.apache.camel.builder.RouteBuilder;
#if($interfaceOperations.contains("CRB"))
import ${package}.mapper.api.JsonOrderMapper;
#end
#if($framework.equals("SPRINGBOOT"))
import org.apache.camel.model.dataformat.JsonLibrary;
#end
import ${package}.model.api.json.Order;
#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("CRB") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO") || $interfaceOperations.contains("DEO"))
import org.eclipse.paho.mqttv5.common.packet.MqttProperties;
import org.eclipse.paho.mqttv5.common.packet.UserProperty;
#end

import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end
#if($framework.equals("QUARKUS") && $interfaceDetails.contains("JSON"))
import org.apache.camel.component.jackson.JacksonDataFormat;
import com.fasterxml.jackson.databind.ObjectMapper;
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * MQTT Listener Route for JSON payloads.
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
public class JsonMqttConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
#if($interfaceOperations.contains("CRB"))
  final JsonOrderMapper jsonOrderMapper;
#end
#if($framework.equals("QUARKUS") && $interfaceDetails.contains("JSON"))
  final ObjectMapper objectMapper;
#end
  /**
   * Configure.
   *
   * @throws Exception the exception
   */
  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);

    errorHandler(genericExceptionHandler.appErrorHandler());

#if($framework.equals("QUARKUS") && $interfaceDetails.contains("JSON"))
#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO") || $interfaceOperations.contains("DEO") )
    final JacksonDataFormat orderFormat = new JacksonDataFormat(objectMapper, Order.class);
#end
#if($interfaceOperations.contains("CRB"))
    final JacksonDataFormat ordersFormat = new JacksonDataFormat(objectMapper, Order[].class);
#end
#end

    // CPD-OFF
#if($interfaceOperations.contains("CRO"))
      from(
          "paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-createorder-topic}}-json"
          + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=${serviceName.toLowerCase()}-createorder-consumer")
           .routeId("jsonMqttCreateOrderConsumerRoute")
           .process(e -> {
               MqttProperties mqttProps = e.getIn().getHeader("CamelPahoMqtt5MsgProperties", MqttProperties.class);
               if (mqttProps != null && mqttProps.getUserProperties() != null) {
                 for (UserProperty up : mqttProps.getUserProperties()) {
                   if ("transactionId".equals(up.getKey())) {
                     e.getIn().setHeader("transactionId", up.getValue());
                     break;
                   }
                 }
               }
             })
           .convertBodyTo(String.class)
            #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
            .convertBodyTo(${package}.model.domain.Order.class)
            .to("direct:centralCreateOrder");
#end


#if($interfaceOperations.contains("CRB"))
      from(
          "paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-createordersbatch-topic}}-json"
          + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=${serviceName.toLowerCase()}-createordersbatch-consumer")
          .routeId("jsonMqttCreateOrdersBatchConsumerRoute")
          .process(e -> {
               MqttProperties mqttProps = e.getIn().getHeader("CamelPahoMqtt5MsgProperties", MqttProperties.class);
               if (mqttProps != null && mqttProps.getUserProperties() != null) {
                 for (UserProperty up : mqttProps.getUserProperties()) {
                   if ("transactionId".equals(up.getKey())) {
                     e.getIn().setHeader("transactionId", up.getValue());
                     break;
                   }
                 }
               }
             })
          .convertBodyTo(String.class)
           #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order[].class)#elseif( $framework.equals("QUARKUS")).unmarshal(ordersFormat)
#end
          .to("bean-validator://camelbee")
          .process(e -> {
            e.getIn().setBody(jsonOrderMapper.jsonToDomainOrders(List.of(e.getIn().getBody(Order[].class))));
          })
      .to("direct:centralCreateOrdersBatch");
#end


#if($interfaceOperations.contains("REO"))
      from(
          "paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-replaceorder-topic}}-json"
          + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=${serviceName.toLowerCase()}-replaceorder-consumer")
          .routeId("jsonMqttReplaceOrderConsumerRoute")
          .process(e -> {
               MqttProperties mqttProps = e.getIn().getHeader("CamelPahoMqtt5MsgProperties", MqttProperties.class);
               if (mqttProps != null && mqttProps.getUserProperties() != null) {
                 for (UserProperty up : mqttProps.getUserProperties()) {
                   if ("transactionId".equals(up.getKey())) {
                     e.getIn().setHeader("transactionId", up.getValue());
                     break;
                   }
                 }
               }
             })
          .convertBodyTo(String.class)
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
          .process(e -> {
            var order = e.getIn().getBody(Order.class);

            e.getIn().setHeader("id", order.getId());
            e.getIn().setHeader("salesChannel", order.getSalesChannel());
          })
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralReplaceOrder");
#end


#if($interfaceOperations.contains("UPO"))
      from(
          "paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-updateorder-topic}}-json"
          + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=${serviceName.toLowerCase()}-updateorder-consumer")
          .routeId("jsonMqttUpdateOrderConsumerRoute")
          .process(e -> {
               MqttProperties mqttProps = e.getIn().getHeader("CamelPahoMqtt5MsgProperties", MqttProperties.class);
               if (mqttProps != null && mqttProps.getUserProperties() != null) {
                 for (UserProperty up : mqttProps.getUserProperties()) {
                   if ("transactionId".equals(up.getKey())) {
                     e.getIn().setHeader("transactionId", up.getValue());
                     break;
                   }
                 }
               }
             })
          .convertBodyTo(String.class)
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
          .process(e -> {
            var order = e.getIn().getBody(Order.class);

            e.getIn().setHeader("id", order.getId());
            e.getIn().setHeader("salesChannel", order.getSalesChannel());
          })
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralUpdateOrder");
#end


#if($interfaceOperations.contains("DEO"))
      from(
          "paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-deleteorder-topic}}-json"
          + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=${serviceName.toLowerCase()}-deleteorder-consumer")
          .routeId("jsonMqttDeleteOrderConsumerRoute")
          .process(e -> {
               MqttProperties mqttProps = e.getIn().getHeader("CamelPahoMqtt5MsgProperties", MqttProperties.class);
               if (mqttProps != null && mqttProps.getUserProperties() != null) {
                 for (UserProperty up : mqttProps.getUserProperties()) {
                   if ("transactionId".equals(up.getKey())) {
                     e.getIn().setHeader("transactionId", up.getValue());
                     break;
                   }
                 }
               }
             })
          .convertBodyTo(String.class)
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
          .process(e ->
                {
                  var order = e.getIn().getBody(Order.class);
                  order.setItems(null);
                  var headers = e.getIn().getHeaders();
                  headers.put("id", order.getId());
                  headers.put("salesChannel", order.getSalesChannel());

                  e.getIn().setBody(${package}.model.domain.Order.builder()
                      .id(order.getId())
                      .salesChannel(order.getSalesChannel())
                      .build());

                })
         .convertBodyTo(${package}.model.domain.Order.class)
         .to("direct:centralDeleteOrder");
#end


  }
}
