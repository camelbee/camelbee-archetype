#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "KAFKA")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.kafka;

import org.apache.camel.builder.RouteBuilder;

#if(!$interfaceDetails.contains("SCHEMAREGISTRY"))
import org.apache.camel.model.dataformat.AvroLibrary;
#end
import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;
import ${package}.mapper.api.AvroOrderMapper;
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
public class AvroKafkaConsumerRoute extends RouteBuilder {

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
          "kafka:{{${serviceName.toLowerCase()}.northbound-createorder-topic}}-avro"
              + "?groupId=camelbee"
              + "&autoOffsetReset=earliest"
#if($interfaceDetails.contains("SCHEMAREGISTRY"))
              + "&valueDeserializer=io.apicurio.registry.serde.avro.AvroKafkaDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.StringDeserializer"
              + "&additionalProperties.apicurio.registry.use-specific-avro-reader=true")
#else
              + "&valueDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer")
#end
          .routeId("avroKafkaCreateOrderConsumerRoute")
          .process(ExchangeHelper::normalizeTransactionIdHeader)
#if(!$interfaceDetails.contains("SCHEMAREGISTRY"))
          .convertBodyTo(byte[].class)
          .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Order.class)
#end
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder");
#end


#if($interfaceOperations.contains("CRB"))
      from(
          "kafka:{{${serviceName.toLowerCase()}.northbound-createordersbatch-topic}}-avro"
              + "?groupId=camelbee"
              + "&autoOffsetReset=earliest"
#if($interfaceDetails.contains("SCHEMAREGISTRY"))
              + "&valueDeserializer=io.apicurio.registry.serde.avro.AvroKafkaDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.StringDeserializer"
              + "&additionalProperties.apicurio.registry.use-specific-avro-reader=true")
#else
              + "&valueDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer")
#end
          .routeId("avroKafkaCreateOrdersBatchConsumerRoute")
          .process(ExchangeHelper::normalizeTransactionIdHeader)
#if(!$interfaceDetails.contains("SCHEMAREGISTRY"))
          .convertBodyTo(byte[].class)
          .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Orders.class)
#end
          .process(e -> {
            e.getIn().setBody(avroOrderMapper.avroToDomainOrders(
                e.getIn().getBody(${package}.model.api.avro.Orders.class).getOrder()));
          })
          .to("direct:centralCreateOrdersBatch");
#end


#if($interfaceOperations.contains("REO"))
      from(
          "kafka:{{${serviceName.toLowerCase()}.northbound-replaceorder-topic}}-avro"
              + "?groupId=camelbee"
              + "&autoOffsetReset=earliest"
#if($interfaceDetails.contains("SCHEMAREGISTRY"))
              + "&valueDeserializer=io.apicurio.registry.serde.avro.AvroKafkaDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.StringDeserializer"
              + "&additionalProperties.apicurio.registry.use-specific-avro-reader=true")
#else
              + "&valueDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer")
#end
          .routeId("avroKafkaReplaceOrderConsumerRoute")
          .process(ExchangeHelper::normalizeTransactionIdHeader)
#if(!$interfaceDetails.contains("SCHEMAREGISTRY"))
          .convertBodyTo(byte[].class)
          .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Order.class)
#end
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
          "kafka:{{${serviceName.toLowerCase()}.northbound-updateorder-topic}}-avro"
              + "?groupId=camelbee"
              + "&autoOffsetReset=earliest"
#if($interfaceDetails.contains("SCHEMAREGISTRY"))
              + "&valueDeserializer=io.apicurio.registry.serde.avro.AvroKafkaDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.StringDeserializer"
              + "&additionalProperties.apicurio.registry.use-specific-avro-reader=true")
#else
              + "&valueDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer")
#end
          .routeId("avroKafkaUpdateOrderConsumerRoute")
          .process(ExchangeHelper::normalizeTransactionIdHeader)
#if(!$interfaceDetails.contains("SCHEMAREGISTRY"))
          .convertBodyTo(byte[].class)
          .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Order.class)
#end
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
          "kafka:{{${serviceName.toLowerCase()}.northbound-deleteorder-topic}}-avro"
              + "?groupId=camelbee"
              + "&autoOffsetReset=earliest"
#if($interfaceDetails.contains("SCHEMAREGISTRY"))
              + "&valueDeserializer=io.apicurio.registry.serde.avro.AvroKafkaDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.StringDeserializer"
              + "&additionalProperties.apicurio.registry.use-specific-avro-reader=true")
#else
              + "&valueDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer")
#end
          .routeId("avroKafkaDeleteOrderConsumerRoute")
          .process(ExchangeHelper::normalizeTransactionIdHeader)
#if(!$interfaceDetails.contains("SCHEMAREGISTRY"))
          .convertBodyTo(byte[].class)
          .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Order.class)
#end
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