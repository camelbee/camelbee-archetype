#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "MQTT")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.mqtt;

import org.apache.camel.builder.RouteBuilder;

import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;
#if($interfaceOperations.contains("CRB"))
import ${package}.mapper.api.ProtoOrderMapper;
#end
#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("CRB") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO") || $interfaceOperations.contains("DEO"))
import org.eclipse.paho.mqttv5.common.packet.MqttProperties;
import org.eclipse.paho.mqttv5.common.packet.UserProperty;
#end

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * MQTT Listener Route for Protobuf payloads.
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
public class ProtoMqttConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
#if($interfaceOperations.contains("CRB"))
  final ProtoOrderMapper protoOrderMapper;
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

    // CPD-OFF
#if($interfaceOperations.contains("CRO"))
      from(
          "paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-createorder-topic}}-proto"
          + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=${serviceName.toLowerCase()}-createorder-proto-consumer")
          .routeId("protoMqttCreateOrderConsumerRoute")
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
          .convertBodyTo(byte[].class)
          .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder");
#end


#if($interfaceOperations.contains("CRB"))
      from(
          "paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-createordersbatch-topic}}-proto"
          + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=${serviceName.toLowerCase()}-createordersbatch-proto-consumer")
          .routeId("protoMqttCreateOrdersBatchConsumerRoute")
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
          .convertBodyTo(byte[].class)
          .unmarshal().protobuf(${package}.model.api.proto.Orders.getDefaultInstance())
          .process(e -> {
            e.getIn().setBody(protoOrderMapper.protoToDomainOrders(
                e.getIn().getBody(${package}.model.api.proto.Orders.class).getOrderList()));
          })
          .to("direct:centralCreateOrdersBatch");
#end


#if($interfaceOperations.contains("REO"))
      from(
          "paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-replaceorder-topic}}-proto"
          + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=${serviceName.toLowerCase()}-replaceorder-proto-consumer")
          .routeId("protoMqttReplaceOrderConsumerRoute")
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
          .convertBodyTo(byte[].class)
          .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
          .process(e -> {
            var order = e.getIn().getBody(${package}.model.api.proto.Order.class);

            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId());
            headers.put("salesChannel", order.getSalesChannel());

          })
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralReplaceOrder");
#end


#if($interfaceOperations.contains("UPO"))
      from(
          "paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-updateorder-topic}}-proto"
          + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=${serviceName.toLowerCase()}-updateorder-proto-consumer")
          .routeId("protoMqttUpdateOrderConsumerRoute")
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
          .convertBodyTo(byte[].class)
          .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
          .process(e -> {
            var order = e.getIn().getBody(${package}.model.api.proto.Order.class);

            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId());
            headers.put("salesChannel", order.getSalesChannel());

          })
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralUpdateOrder");
#end


#if($interfaceOperations.contains("DEO"))
      from(
          "paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-deleteorder-topic}}-proto"
          + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=${serviceName.toLowerCase()}-deleteorder-proto-consumer")
          .routeId("protoMqttDeleteOrderConsumerRoute")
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
          .convertBodyTo(byte[].class)
          .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
          .process(e ->
                {
                  var order = e.getIn().getBody(${package}.model.api.proto.Order.class);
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
