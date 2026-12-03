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
import ${package}.mapper.api.ProtoOrderMapper;
import ${package}.utils.ExchangeHelper;

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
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
public class ProtoKafkaConsumerRoute extends RouteBuilder {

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
          "kafka:{{${serviceName.toLowerCase()}.northbound-createorder-topic}}-proto"
              + "?groupId=camelbee"
              + "&autoOffsetReset=earliest"
              + "&valueDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer")
          .routeId("protoKafkaCreateOrderConsumerRoute")
          .process(ExchangeHelper::normalizeTransactionIdHeader)
          .convertBodyTo(byte[].class)
          .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder");
#end


#if($interfaceOperations.contains("CRB"))
      from(
          "kafka:{{${serviceName.toLowerCase()}.northbound-createordersbatch-topic}}-proto"
              + "?groupId=camelbee"
              + "&autoOffsetReset=earliest"
              + "&valueDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer")
          .routeId("protoKafkaCreateOrdersBatchConsumerRoute")
          .process(ExchangeHelper::normalizeTransactionIdHeader)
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
          "kafka:{{${serviceName.toLowerCase()}.northbound-replaceorder-topic}}-proto"
              + "?groupId=camelbee"
              + "&autoOffsetReset=earliest"
              + "&valueDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer")
          .routeId("protoKafkaReplaceOrderConsumerRoute")
          .process(ExchangeHelper::normalizeTransactionIdHeader)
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
          "kafka:{{${serviceName.toLowerCase()}.northbound-updateorder-topic}}-proto"
              + "?groupId=camelbee"
              + "&autoOffsetReset=earliest"
              + "&valueDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer")
          .routeId("protoKafkaUpdateOrderConsumerRoute")
          .process(ExchangeHelper::normalizeTransactionIdHeader)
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
          "kafka:{{${serviceName.toLowerCase()}.northbound-deleteorder-topic}}-proto"
              + "?groupId=camelbee"
              + "&autoOffsetReset=earliest"
              + "&valueDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer")
          .routeId("protoKafkaDeleteOrderConsumerRoute")
          .process(ExchangeHelper::normalizeTransactionIdHeader)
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
