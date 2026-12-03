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
import ${package}.mapper.api.ProtoOrderMapper;
#end

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * RabbitMQ Listener Route for Protobuf payloads.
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
public class ProtoRabbitMqConsumerRoute extends RouteBuilder {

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
          "spring-rabbitmq:${serviceName.toLowerCase()}-northbound"
          + "?queues={{${serviceName.toLowerCase()}.northbound-createorder-queue}}-proto"
          + "&routingKey=${serviceName.toLowerCase()}.createorder.proto")
          .routeId("protoRabbitMqCreateOrderConsumerRoute")
          .convertBodyTo(byte[].class)
          .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder");
#end


#if($interfaceOperations.contains("CRB"))
      from(
          "spring-rabbitmq:${serviceName.toLowerCase()}-northbound"
          + "?queues={{${serviceName.toLowerCase()}.northbound-createordersbatch-queue}}-proto"
          + "&routingKey=${serviceName.toLowerCase()}.createordersbatch.proto")
          .routeId("protoRabbitMqCreateOrdersBatchConsumerRoute")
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
          "spring-rabbitmq:${serviceName.toLowerCase()}-northbound"
          + "?queues={{${serviceName.toLowerCase()}.northbound-replaceorder-queue}}-proto"
          + "&routingKey=${serviceName.toLowerCase()}.replaceorder.proto")
          .routeId("protoRabbitMqReplaceOrderConsumerRoute")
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
          "spring-rabbitmq:${serviceName.toLowerCase()}-northbound"
          + "?queues={{${serviceName.toLowerCase()}.northbound-updateorder-queue}}-proto"
          + "&routingKey=${serviceName.toLowerCase()}.updateorder.proto")
          .routeId("protoRabbitMqUpdateOrderConsumerRoute")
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
          "spring-rabbitmq:${serviceName.toLowerCase()}-northbound"
          + "?queues={{${serviceName.toLowerCase()}.northbound-deleteorder-queue}}-proto"
          + "&routingKey=${serviceName.toLowerCase()}.deleteorder.proto")
          .routeId("protoRabbitMqDeleteOrderConsumerRoute")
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
