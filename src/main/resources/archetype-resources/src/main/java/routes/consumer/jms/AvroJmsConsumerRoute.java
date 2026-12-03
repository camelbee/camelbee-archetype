#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "JMS")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.jms;

import org.apache.camel.builder.RouteBuilder;

import org.apache.camel.model.dataformat.AvroLibrary;
import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;
import ${package}.mapper.api.AvroOrderMapper;

#if( $framework.equals("SPRINGBOOT"))
  import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
  import jakarta.enterprise.context.ApplicationScoped;
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Jms Listener Route.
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
public class AvroJmsConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
  final AvroOrderMapper avroOrderMapper;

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
          "jms:queue:{{${serviceName.toLowerCase()}.northbound-createorder-queue}}-avro?disableReplyTo=true"
              + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
          .routeId("avroJmsCreateOrderConsumerRoute")
          .convertBodyTo(byte[].class)
          .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Order.class)
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder");
#end


#if($interfaceOperations.contains("CRB"))
      from(
          "jms:queue:{{${serviceName.toLowerCase()}.northbound-createordersbatch-queue}}-avro?disableReplyTo=true"
              + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
          .routeId("avroJmsCreateOrdersBatchConsumerRoute")
          .convertBodyTo(byte[].class)
          .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Orders.class)
          .process(e -> {
            e.getIn().setBody(avroOrderMapper.avroToDomainOrders(
                e.getIn().getBody(${package}.model.api.avro.Orders.class).getOrder()));
          })
          .to("direct:centralCreateOrdersBatch");
#end


#if($interfaceOperations.contains("REO"))
      // CPD-OFF
      from(
          "jms:queue:{{${serviceName.toLowerCase()}.northbound-replaceorder-queue}}-avro?disableReplyTo=true"
              + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
          .routeId("avroJmsReplaceOrderConsumerRoute")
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
          "jms:queue:{{${serviceName.toLowerCase()}.northbound-updateorder-queue}}-avro?disableReplyTo=true"
              + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
          .routeId("avroJmsUpdateOrderConsumerRoute")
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
          "jms:queue:{{${serviceName.toLowerCase()}.northbound-deleteorder-queue}}-avro?disableReplyTo=true"
              + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
          .routeId("avroJmsDeleteOrderConsumerRoute")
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
