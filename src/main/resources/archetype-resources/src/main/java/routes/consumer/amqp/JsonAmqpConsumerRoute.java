#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "AMQP")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.amqp;

import java.util.List;
import org.apache.camel.builder.RouteBuilder;
import ${package}.mapper.api.JsonOrderMapper;
import org.apache.camel.model.dataformat.JsonLibrary;
import ${package}.model.api.json.Order;


import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.component.amqp.AMQPComponent;
#end
#if($framework.equals("QUARKUS") && $interfaceDetails.contains("JSON"))
import org.apache.camel.component.jackson.JacksonDataFormat;
import com.fasterxml.jackson.databind.ObjectMapper;
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Amqp Listener Route.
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
public class JsonAmqpConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
  final JsonOrderMapper jsonOrderMapper;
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
          "amqp:queue:{{${serviceName.toLowerCase()}.northbound-createorder-queue}}-json?disableReplyTo=true"
          + "&jmsMessageType=Text&transacted=true&receiveTimeout=30000")
           .routeId("jsonAmqpCreateOrderConsumerRoute")
            #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
            .convertBodyTo(${package}.model.domain.Order.class)
            .to("direct:centralCreateOrder");
#end


#if($interfaceOperations.contains("CRB"))
      from(
          "amqp:queue:{{${serviceName.toLowerCase()}.northbound-createordersbatch-queue}}-json?disableReplyTo=true"
          + "&jmsMessageType=Text&transacted=true&receiveTimeout=30000")
          .routeId("jsonAmqpCreateOrdersBatchConsumerRoute")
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
          "amqp:queue:{{${serviceName.toLowerCase()}.northbound-replaceorder-queue}}-json?disableReplyTo=true"
        + "&jmsMessageType=Text&transacted=true&receiveTimeout=30000")
          .routeId("jsonAmqpReplaceOrderConsumerRoute")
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
          "amqp:queue:{{${serviceName.toLowerCase()}.northbound-updateorder-queue}}-json?disableReplyTo=true"
      + "&jmsMessageType=Text&transacted=true&receiveTimeout=30000")
          .routeId("jsonAmqpUpdateOrderConsumerRoute")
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
          "amqp:queue:{{${serviceName.toLowerCase()}.northbound-deleteorder-queue}}-json?disableReplyTo=true"
      + "&jmsMessageType=Text&transacted=true&receiveTimeout=30000")
          .routeId("jsonAmqpDeleteOrderConsumerRoute")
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
