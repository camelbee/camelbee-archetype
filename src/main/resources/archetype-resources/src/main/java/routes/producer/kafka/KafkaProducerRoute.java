#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "KAFKA")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.kafka;

import org.apache.camel.builder.RouteBuilder;

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.component.jackson.JacksonDataFormat;
#end

import org.apache.camel.component.jms.JmsConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import ${package}.constants.Constants;
import org.camelbee.config.CamelBeeRouteConfigurer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
#if(!$backendDetails.contains("SCHEMAREGISTRY"))
import org.apache.camel.model.dataformat.AvroLibrary;
#end

/**
 * Kafka Producer Route.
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
public class KafkaProducerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final ObjectMapper objectMapper;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

#if($framework.equals("QUARKUS") && $backendDetails.contains("JSON"))
    JacksonDataFormat dataFormat = new JacksonDataFormat();
    dataFormat.setObjectMapper(objectMapper);
#end

#if($backendOperations.contains("CRO"))
      from("direct:createOrderKafka").routeId("createOrderKafkaRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
#if(!$backendDetails.contains("SCHEMAREGISTRY"))
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
#end
#if($backendDetails.contains("SCHEMAREGISTRY") && $backendDetails.contains("AVRO"))
        .to("kafka:{{${serviceName.toLowerCase()}.southbound-createorder-topic}}"
            + "?valueSerializer=io.apicurio.registry.serde.avro.AvroKafkaSerializer"
            + "&keySerializer=org.apache.kafka.common.serialization.StringSerializer");
#elseif ($backendDetails.contains("JSON") || $backendDetails.contains("XML"))
        .to("kafka:{{${serviceName.toLowerCase()}.southbound-createorder-topic}}");
#elseif($backendDetails.contains("PROTO") || $backendDetails.contains("AVRO"))
        .to("kafka:{{${serviceName.toLowerCase()}.southbound-createorder-topic}}"
            + "?valueSerializer=org.apache.kafka.common.serialization.ByteArraySerializer"
            + "&keySerializer=org.apache.kafka.common.serialization.ByteArraySerializer");
#end
#end

#if($backendOperations.contains("REO"))
      from("direct:replaceOrderKafka").routeId("replaceOrderKafkaRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
#if(!$backendDetails.contains("SCHEMAREGISTRY"))
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
#end
#if($backendDetails.contains("SCHEMAREGISTRY") && $backendDetails.contains("AVRO"))
        .to("kafka:{{${serviceName.toLowerCase()}.southbound-replaceorder-topic}}"
            + "?valueSerializer=io.apicurio.registry.serde.avro.AvroKafkaSerializer"
            + "&keySerializer=org.apache.kafka.common.serialization.StringSerializer");
#elseif ($backendDetails.contains("JSON") || $backendDetails.contains("XML"))
        .to("kafka:{{${serviceName.toLowerCase()}.southbound-replaceorder-topic}}");
#elseif($backendDetails.contains("PROTO") || $backendDetails.contains("AVRO"))
        .to("kafka:{{${serviceName.toLowerCase()}.southbound-replaceorder-topic}}"
            + "?valueSerializer=org.apache.kafka.common.serialization.ByteArraySerializer"
            + "&keySerializer=org.apache.kafka.common.serialization.ByteArraySerializer");
#end
#end

#if($backendOperations.contains("UPO"))
      from("direct:updateOrderKafka").routeId("updateOrderKafkaRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
#if(!$backendDetails.contains("SCHEMAREGISTRY"))
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
#end
#if($backendDetails.contains("SCHEMAREGISTRY") && $backendDetails.contains("AVRO"))
        .to("kafka:{{${serviceName.toLowerCase()}.southbound-updateorder-topic}}"
            + "?valueSerializer=io.apicurio.registry.serde.avro.AvroKafkaSerializer"
            + "&keySerializer=org.apache.kafka.common.serialization.StringSerializer");
#elseif ($backendDetails.contains("JSON") || $backendDetails.contains("XML"))
        .to("kafka:{{${serviceName.toLowerCase()}.southbound-updateorder-topic}}");
#elseif($backendDetails.contains("PROTO") || $backendDetails.contains("AVRO"))
        .to("kafka:{{${serviceName.toLowerCase()}.southbound-updateorder-topic}}"
            + "?valueSerializer=org.apache.kafka.common.serialization.ByteArraySerializer"
            + "&keySerializer=org.apache.kafka.common.serialization.ByteArraySerializer");
#end
#end

#if($backendOperations.contains("DEO"))
      from("direct:deleteOrderKafka").routeId("deleteOrderKafkaRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
#if(!$backendDetails.contains("SCHEMAREGISTRY"))
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
#end
#if($backendDetails.contains("SCHEMAREGISTRY") && $backendDetails.contains("AVRO"))
        .to("kafka:{{${serviceName.toLowerCase()}.southbound-deleteorder-topic}}"
            + "?valueSerializer=io.apicurio.registry.serde.avro.AvroKafkaSerializer"
            + "&keySerializer=org.apache.kafka.common.serialization.StringSerializer");
#elseif ($backendDetails.contains("JSON") || $backendDetails.contains("XML"))
        .to("kafka:{{${serviceName.toLowerCase()}.southbound-deleteorder-topic}}");
#elseif($backendDetails.contains("PROTO") || $backendDetails.contains("AVRO"))
        .to("kafka:{{${serviceName.toLowerCase()}.southbound-deleteorder-topic}}"
            + "?valueSerializer=org.apache.kafka.common.serialization.ByteArraySerializer"
            + "&keySerializer=org.apache.kafka.common.serialization.ByteArraySerializer");
#end
#end




  }
}
