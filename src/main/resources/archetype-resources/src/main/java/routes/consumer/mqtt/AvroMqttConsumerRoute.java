#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "MQTT")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.mqtt;

import org.apache.camel.builder.RouteBuilder;

import org.apache.camel.model.dataformat.AvroLibrary;
import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;
#if($interfaceOperations.contains("CRB"))
import ${package}.mapper.api.AvroOrderMapper;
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
 * MQTT Listener Route for Avro payloads.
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
public class AvroMqttConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
#if($interfaceOperations.contains("CRB"))
  final AvroOrderMapper avroOrderMapper;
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
          "paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-createorder-topic}}-avro"
          + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=${serviceName.toLowerCase()}-createorder-avro-consumer")
          .routeId("avroMqttCreateOrderConsumerRoute")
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
          .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Order.class)
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder");
#end


#if($interfaceOperations.contains("CRB"))
      from(
          "paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-createordersbatch-topic}}-avro"
          + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=${serviceName.toLowerCase()}-createordersbatch-avro-consumer")
          .routeId("avroMqttCreateOrdersBatchConsumerRoute")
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
          .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Orders.class)
          .process(e -> {
            e.getIn().setBody(avroOrderMapper.avroToDomainOrders(
                e.getIn().getBody(${package}.model.api.avro.Orders.class).getOrder()));
          })
          .to("direct:centralCreateOrdersBatch");
#end


#if($interfaceOperations.contains("REO"))
      from(
          "paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-replaceorder-topic}}-avro"
          + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=${serviceName.toLowerCase()}-replaceorder-avro-consumer")
          .routeId("avroMqttReplaceOrderConsumerRoute")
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
          .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Order.class)
          .process(e -> {
              var order = e.getIn().getBody(${package}.model.api.avro.Order.class);

              var headers = e.getIn().getHeaders();
              headers.put("id", order.getId().toString());
              headers.put("salesChannel", order.getSalesChannel().toString());

          })
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralReplaceOrder");
#end


#if($interfaceOperations.contains("UPO"))
      from(
          "paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-updateorder-topic}}-avro"
          + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=${serviceName.toLowerCase()}-updateorder-avro-consumer")
          .routeId("avroMqttUpdateOrderConsumerRoute")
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
          .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Order.class)
          .process(e -> {
              var order = e.getIn().getBody(${package}.model.api.avro.Order.class);

              var headers = e.getIn().getHeaders();
              headers.put("id", order.getId().toString());
              headers.put("salesChannel", order.getSalesChannel().toString());

          })
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralUpdateOrder");
#end


#if($interfaceOperations.contains("DEO"))
      from(
          "paho-mqtt5:{{${serviceName.toLowerCase()}.northbound-deleteorder-topic}}-avro"
          + "?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=${serviceName.toLowerCase()}-deleteorder-avro-consumer")
          .routeId("avroMqttDeleteOrderConsumerRoute")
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
          .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Order.class)
          .process(e ->
                {
                  var order = e.getIn().getBody(${package}.model.api.avro.Order.class);
                  order.setItems(null);
                  var headers = e.getIn().getHeaders();
                  headers.put("id", order.getId().toString());
                  headers.put("salesChannel", order.getSalesChannel().toString());

                  e.getIn().setBody(${package}.model.domain.Order.builder()
                      .id(order.getId().toString())
                      .salesChannel(order.getSalesChannel().toString())
                      .build());

                })
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralDeleteOrder");
#end


  }
}
