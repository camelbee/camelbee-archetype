#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "KAFKA")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.kafka;

import org.apache.camel.builder.RouteBuilder;
import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;
import ${package}.mapper.api.XmlOrderMapper;
import ${package}.utils.ExchangeHelper;

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.component.amqp.KAFKAComponent;
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Kafka Listener Route.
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
public class XmlKafkaConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
  final XmlOrderMapper xmlOrderMapper;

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
          "kafka:{{${serviceName.toLowerCase()}.northbound-createorder-topic}}-xml")
          .routeId("xmlKafkaCreateOrderConsumerRoute")
          .process(ExchangeHelper::normalizeTransactionIdHeader)
          .unmarshal().jaxb("${package}.model.api.xml")
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder");
#end


#if($interfaceOperations.contains("CRB"))
      from(
          "kafka:{{${serviceName.toLowerCase()}.northbound-createordersbatch-topic}}-xml")
          .routeId("xmlKafkaCreateOrdersBatchConsumerRoute")
          .process(ExchangeHelper::normalizeTransactionIdHeader)
          .unmarshal().jaxb("${package}.model.api.xml")
          .process(e -> {
            e.getIn().setBody(xmlOrderMapper.xmlToDomainOrders(e.getIn().getBody(${package}.model.api.xml.Orders.class).getOrder()));
          })
          .to("direct:centralCreateOrdersBatch");
#end


#if($interfaceOperations.contains("REO"))
      from(
          "kafka:{{${serviceName.toLowerCase()}.northbound-replaceorder-topic}}-xml")
          .routeId("xmlKafkaReplaceOrderConsumerRoute")
          .process(ExchangeHelper::normalizeTransactionIdHeader)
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
          "kafka:{{${serviceName.toLowerCase()}.northbound-updateorder-topic}}-xml")
          .routeId("xmlKafkaUpdateOrderConsumerRoute")
          .process(ExchangeHelper::normalizeTransactionIdHeader)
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
          "kafka:{{${serviceName.toLowerCase()}.northbound-deleteorder-topic}}-xml")
          .routeId("xmlKafkaDeleteOrderConsumerRoute")
          .process(ExchangeHelper::normalizeTransactionIdHeader)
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
