#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "AWSSQS")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.awssqs;

import org.apache.camel.builder.RouteBuilder;
#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("CRB") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO"))
import ${package}.mapper.api.JsonOrderMapper;
#end
#if($framework.equals("SPRINGBOOT"))
import org.apache.camel.model.dataformat.JsonLibrary;
#end
import ${package}.model.api.json.OrderEvent;

import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.component.jackson.JacksonDataFormat;
import com.fasterxml.jackson.databind.ObjectMapper;
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * AWS SQS Listener Route for JSON payloads.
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
public class JsonAwsSqsConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("CRB") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO"))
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
    // SQS needs a non-handling onException so the exchange stays failed and the message is
    // redelivered (then DLQ'd) instead of acked. See configureRedeliveryErrorHandler for why.
    genericExceptionHandler.configureRedeliveryErrorHandler(this);

#if($framework.equals("QUARKUS") && $interfaceDetails.contains("JSON"))
#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO") || $interfaceOperations.contains("GEO") || $interfaceOperations.contains("DEO") || $interfaceOperations.contains("LSO"))
    final JacksonDataFormat orderEventFormat = new JacksonDataFormat(objectMapper, OrderEvent.class);
#end
#if($interfaceOperations.contains("CRB"))
    final JacksonDataFormat orderEventBatchFormat = new JacksonDataFormat(objectMapper, OrderEvent.class);
#end
#end

    // CPD-OFF
#if($interfaceOperations.contains("CRO"))
      from("aws2-sqs://{{${serviceName.toLowerCase()}.northbound-createorder-queue}}-json")
          .routeId("jsonAwsSqsCreateOrderConsumerRoute")
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, OrderEvent.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderEventFormat)
#end
          .process(e -> {
            OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
            e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
            e.getIn().setBody(jsonOrderMapper.jsonToDomainOrder(orderEvent.getOrder()));
          })
          .to("direct:centralCreateOrder");
#end


#if($interfaceOperations.contains("CRB"))
      from("aws2-sqs://{{${serviceName.toLowerCase()}.northbound-createordersbatch-queue}}-json")
          .routeId("jsonAwsSqsCreateOrdersBatchConsumerRoute")
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, OrderEvent.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderEventBatchFormat)
#end
          .process(e -> {
            OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
            e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
            e.getIn().setBody(jsonOrderMapper.jsonToDomainOrders(orderEvent.getOrders().getOrder()));
          })
      .to("direct:centralCreateOrdersBatch");
#end


#if($interfaceOperations.contains("REO"))
      from("aws2-sqs://{{${serviceName.toLowerCase()}.northbound-replaceorder-queue}}-json")
          .routeId("jsonAwsSqsReplaceOrderConsumerRoute")
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, OrderEvent.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderEventFormat)
#end
          .process(e -> {
            OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
            e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
            e.getIn().setHeader("id", orderEvent.getOrder().getId());
            e.getIn().setHeader("salesChannel", orderEvent.getOrder().getSalesChannel());
            e.getIn().setBody(jsonOrderMapper.jsonToDomainOrder(orderEvent.getOrder()));
          })
          .to("direct:centralReplaceOrder");
#end


#if($interfaceOperations.contains("UPO"))
      from("aws2-sqs://{{${serviceName.toLowerCase()}.northbound-updateorder-queue}}-json")
          .routeId("jsonAwsSqsUpdateOrderConsumerRoute")
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, OrderEvent.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderEventFormat)
#end
          .process(e -> {
            OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
            e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
            e.getIn().setHeader("id", orderEvent.getOrder().getId());
            e.getIn().setHeader("salesChannel", orderEvent.getOrder().getSalesChannel());
            e.getIn().setBody(jsonOrderMapper.jsonToDomainOrder(orderEvent.getOrder()));
          })
          .to("direct:centralUpdateOrder");
#end


#if($interfaceOperations.contains("DEO"))
      from("aws2-sqs://{{${serviceName.toLowerCase()}.northbound-deleteorder-queue}}-json")
          .routeId("jsonAwsSqsDeleteOrderConsumerRoute")
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, OrderEvent.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderEventFormat)
#end
          .process(e ->
                {
                  OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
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