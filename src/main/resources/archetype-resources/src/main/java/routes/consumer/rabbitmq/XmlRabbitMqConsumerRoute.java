#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "RABBITMQ")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.rabbitmq;

import org.apache.camel.builder.RouteBuilder;

import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;
#if($interfaceOperations.contains("CRB"))
import ${package}.mapper.api.XmlOrderMapper;
#end

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * RabbitMQ Listener Route for XML payloads.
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
public class XmlRabbitMqConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
#if($interfaceOperations.contains("CRB"))
  final XmlOrderMapper xmlOrderMapper;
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
          "spring-rabbitmq:${serviceName.toLowerCase()}-northbound"
          + "?queues={{${serviceName.toLowerCase()}.northbound-createorder-queue}}-xml"
          + "&routingKey=${serviceName.toLowerCase()}.createorder.xml")
          .routeId("xmlRabbitMqCreateOrderConsumerRoute")
          .unmarshal().jaxb("${package}.model.api.xml")
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder");
#end


#if($interfaceOperations.contains("CRB"))
      from(
          "spring-rabbitmq:${serviceName.toLowerCase()}-northbound"
          + "?queues={{${serviceName.toLowerCase()}.northbound-createordersbatch-queue}}-xml"
          + "&routingKey=${serviceName.toLowerCase()}.createordersbatch.xml")
          .routeId("xmlRabbitMqCreateOrdersBatchConsumerRoute")
          .unmarshal().jaxb("${package}.model.api.xml")
          .process(e -> {
            e.getIn().setBody(xmlOrderMapper.xmlToDomainOrders(e.getIn().getBody(${package}.model.api.xml.Orders.class).getOrder()));
          })
          .to("direct:centralCreateOrdersBatch");
#end


#if($interfaceOperations.contains("REO"))
      from(
          "spring-rabbitmq:${serviceName.toLowerCase()}-northbound"
          + "?queues={{${serviceName.toLowerCase()}.northbound-replaceorder-queue}}-xml"
          + "&routingKey=${serviceName.toLowerCase()}.replaceorder.xml")
          .routeId("xmlRabbitMqReplaceOrderConsumerRoute")
          .unmarshal().jaxb("${package}.model.api.xml")
          .process(e -> {
            var order = e.getIn().getBody(${package}.model.api.xml.Order.class);

            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId());
            headers.put("salesChannel", order.getSalesChannel());

          })
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralReplaceOrder");
#end


#if($interfaceOperations.contains("UPO"))
      from(
          "spring-rabbitmq:${serviceName.toLowerCase()}-northbound"
          + "?queues={{${serviceName.toLowerCase()}.northbound-updateorder-queue}}-xml"
          + "&routingKey=${serviceName.toLowerCase()}.updateorder.xml")
          .routeId("xmlRabbitMqUpdateOrderConsumerRoute")
          .unmarshal().jaxb("${package}.model.api.xml")
          .process(e -> {
            var order = e.getIn().getBody(${package}.model.api.xml.Order.class);

            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId());
            headers.put("salesChannel", order.getSalesChannel());

          })
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralUpdateOrder");
#end


#if($interfaceOperations.contains("DEO"))
      from(
          "spring-rabbitmq:${serviceName.toLowerCase()}-northbound"
          + "?queues={{${serviceName.toLowerCase()}.northbound-deleteorder-queue}}-xml"
          + "&routingKey=${serviceName.toLowerCase()}.deleteorder.xml")
          .routeId("xmlRabbitMqDeleteOrderConsumerRoute")
          .unmarshal().jaxb("${package}.model.api.xml")
          .process(e ->
          {
            var order = e.getIn().getBody(${package}.model.api.xml.Order.class);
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
