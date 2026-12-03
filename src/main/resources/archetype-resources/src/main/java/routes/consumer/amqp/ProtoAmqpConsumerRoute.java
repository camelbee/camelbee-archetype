#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "AMQP")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.amqp;

import org.apache.camel.builder.RouteBuilder;



import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;
import ${package}.mapper.api.ProtoOrderMapper;

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.component.amqp.AMQPComponent;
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
public class ProtoAmqpConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
  final ProtoOrderMapper protoOrderMapper;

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
          "amqp:queue:{{${serviceName.toLowerCase()}.northbound-createorder-queue}}-proto?disableReplyTo=true"
              + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
          .routeId("protoAmqpCreateOrderConsumerRoute")
          .convertBodyTo(byte[].class)
          .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder");
#end


#if($interfaceOperations.contains("CRB"))
      from(
          "amqp:queue:{{${serviceName.toLowerCase()}.northbound-createordersbatch-queue}}-proto?disableReplyTo=true"
              + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
          .routeId("protoAmqpCreateOrdersBatchConsumerRoute")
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
          "amqp:queue:{{${serviceName.toLowerCase()}.northbound-replaceorder-queue}}-proto?disableReplyTo=true"
              + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
          .routeId("protoAmqpReplaceOrderConsumerRoute")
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
          "amqp:queue:{{${serviceName.toLowerCase()}.northbound-updateorder-queue}}-proto?disableReplyTo=true"
              + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
          .routeId("protoAmqpUpdateOrderConsumerRoute")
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
          "amqp:queue:{{${serviceName.toLowerCase()}.northbound-deleteorder-queue}}-proto?disableReplyTo=true"
              + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
          .routeId("protoAmqpDeleteOrderConsumerRoute")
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
