#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "AWSSQS")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.awssqs;

import org.apache.camel.builder.RouteBuilder;

import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;
#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("CRB") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO"))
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
 * AWS SQS Listener Route for XML payloads.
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
public class XmlAwsSqsConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("CRB") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO"))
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
    // SQS needs a non-handling onException so the exchange stays failed and the message is
    // redelivered (then DLQ'd) instead of acked. See configureRedeliveryErrorHandler for why.
    genericExceptionHandler.configureRedeliveryErrorHandler(this);

    // CPD-OFF
#if($interfaceOperations.contains("CRO"))
      from("aws2-sqs://{{${serviceName.toLowerCase()}.northbound-createorder-queue}}-xml")
          .routeId("xmlAwsSqsCreateOrderConsumerRoute")
          .unmarshal().jaxb("${package}.model.api.xml")
          .process(e -> {
            var orderEvent = e.getIn().getBody(${package}.model.api.xml.OrderEvent.class);
            e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
            e.getIn().setBody(xmlOrderMapper.xmlToDomainOrder(orderEvent.getOrder()));
          })
          .to("direct:centralCreateOrder");
#end


#if($interfaceOperations.contains("CRB"))
      from("aws2-sqs://{{${serviceName.toLowerCase()}.northbound-createordersbatch-queue}}-xml")
          .routeId("xmlAwsSqsCreateOrdersBatchConsumerRoute")
          .unmarshal().jaxb("${package}.model.api.xml")
          .process(e -> {
            var orderEvent = e.getIn().getBody(${package}.model.api.xml.OrderEvent.class);
            e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
            e.getIn().setBody(xmlOrderMapper.xmlToDomainOrders(orderEvent.getOrders().getOrder()));
          })
          .to("direct:centralCreateOrdersBatch");
#end


#if($interfaceOperations.contains("REO"))
      from("aws2-sqs://{{${serviceName.toLowerCase()}.northbound-replaceorder-queue}}-xml")
          .routeId("xmlAwsSqsReplaceOrderConsumerRoute")
          .unmarshal().jaxb("${package}.model.api.xml")
          .process(e -> {
            var orderEvent = e.getIn().getBody(${package}.model.api.xml.OrderEvent.class);
            e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
            e.getIn().setHeader("id", orderEvent.getOrder().getId());
            e.getIn().setHeader("salesChannel", orderEvent.getOrder().getSalesChannel());
            e.getIn().setBody(xmlOrderMapper.xmlToDomainOrder(orderEvent.getOrder()));
          })
          .to("direct:centralReplaceOrder");
#end


#if($interfaceOperations.contains("UPO"))
      from("aws2-sqs://{{${serviceName.toLowerCase()}.northbound-updateorder-queue}}-xml")
          .routeId("xmlAwsSqsUpdateOrderConsumerRoute")
          .unmarshal().jaxb("${package}.model.api.xml")
          .process(e -> {
            var orderEvent = e.getIn().getBody(${package}.model.api.xml.OrderEvent.class);
            e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
            e.getIn().setHeader("id", orderEvent.getOrder().getId());
            e.getIn().setHeader("salesChannel", orderEvent.getOrder().getSalesChannel());
            e.getIn().setBody(xmlOrderMapper.xmlToDomainOrder(orderEvent.getOrder()));
          })
          .to("direct:centralUpdateOrder");
#end


#if($interfaceOperations.contains("DEO"))
      from("aws2-sqs://{{${serviceName.toLowerCase()}.northbound-deleteorder-queue}}-xml")
          .routeId("xmlAwsSqsDeleteOrderConsumerRoute")
          .unmarshal().jaxb("${package}.model.api.xml")
          .process(e ->
          {
            var orderEvent = e.getIn().getBody(${package}.model.api.xml.OrderEvent.class);
            e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
            e.getIn().setHeader("id", orderEvent.getId());
            e.getIn().setHeader("salesChannel", orderEvent.getSalesChannel());

            e.getIn().setBody(${package}.model.domain.Order.builder()
                .id(orderEvent.getId())
                .salesChannel(orderEvent.getSalesChannel())
                .build());
          })
          .to("direct:centralDeleteOrder");
#end


  }
}