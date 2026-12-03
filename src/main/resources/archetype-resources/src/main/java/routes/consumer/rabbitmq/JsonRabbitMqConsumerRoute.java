#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "RABBITMQ")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.rabbitmq;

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
 * RabbitMQ Listener Route for JSON payloads.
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
public class JsonRabbitMqConsumerRoute extends RouteBuilder {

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
          "spring-rabbitmq:${serviceName.toLowerCase()}-northbound"
          + "?queues={{${serviceName.toLowerCase()}.northbound-createorder-queue}}-json"
          + "&routingKey=${serviceName.toLowerCase()}.createorder.json")
           .routeId("jsonRabbitMqCreateOrderConsumerRoute")
            #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
            .convertBodyTo(${package}.model.domain.Order.class)
            .to("direct:centralCreateOrder");
#end


#if($interfaceOperations.contains("CRB"))
      from(
          "spring-rabbitmq:${serviceName.toLowerCase()}-northbound"
          + "?queues={{${serviceName.toLowerCase()}.northbound-createordersbatch-queue}}-json"
          + "&routingKey=${serviceName.toLowerCase()}.createordersbatch.json")
          .routeId("jsonRabbitMqCreateOrdersBatchConsumerRoute")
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
          "spring-rabbitmq:${serviceName.toLowerCase()}-northbound"
          + "?queues={{${serviceName.toLowerCase()}.northbound-replaceorder-queue}}-json"
          + "&routingKey=${serviceName.toLowerCase()}.replaceorder.json")
          .routeId("jsonRabbitMqReplaceOrderConsumerRoute")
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
          "spring-rabbitmq:${serviceName.toLowerCase()}-northbound"
          + "?queues={{${serviceName.toLowerCase()}.northbound-updateorder-queue}}-json"
          + "&routingKey=${serviceName.toLowerCase()}.updateorder.json")
          .routeId("jsonRabbitMqUpdateOrderConsumerRoute")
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
          "spring-rabbitmq:${serviceName.toLowerCase()}-northbound"
          + "?queues={{${serviceName.toLowerCase()}.northbound-deleteorder-queue}}-json"
          + "&routingKey=${serviceName.toLowerCase()}.deleteorder.json")
          .routeId("jsonRabbitMqDeleteOrderConsumerRoute")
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
