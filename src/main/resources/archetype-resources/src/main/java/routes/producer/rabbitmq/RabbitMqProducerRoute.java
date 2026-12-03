#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "RABBITMQ")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.rabbitmq;

import org.apache.camel.builder.RouteBuilder;

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.component.jackson.JacksonDataFormat;
#end

import com.fasterxml.jackson.databind.ObjectMapper;
import ${package}.constants.Constants;
import org.camelbee.config.CamelBeeRouteConfigurer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.ExchangePattern;
import org.apache.camel.model.dataformat.AvroLibrary;

/**
 * RabbitMQ Producer Route.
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
public class RabbitMqProducerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final ObjectMapper objectMapper;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

#if($framework.equals("QUARKUS"))
    JacksonDataFormat dataFormat = new JacksonDataFormat();
    dataFormat.setObjectMapper(objectMapper);
#end

#if($backendOperations.contains("CRO"))
      from("direct:createOrderRabbitMq").routeId("createOrderRabbitMqRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
        .to(ExchangePattern.InOnly, "spring-rabbitmq:${serviceName.toLowerCase()}-southbound"
#if($backendDetails.contains("JSON"))
            + "?routingKey=${serviceName.toLowerCase()}.createorder.json&autoDeclareProducer=true");
#elseif($backendDetails.contains("XML"))
            + "?routingKey=${serviceName.toLowerCase()}.createorder.xml&autoDeclareProducer=true");
#elseif($backendDetails.contains("PROTO"))
            + "?routingKey=${serviceName.toLowerCase()}.createorder.proto&autoDeclareProducer=true");
#elseif($backendDetails.contains("AVRO"))
            + "?routingKey=${serviceName.toLowerCase()}.createorder.avro&autoDeclareProducer=true");
#end
#end

#if($backendOperations.contains("REO"))
      from("direct:replaceOrderRabbitMq").routeId("replaceOrderRabbitMqRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
        .to(ExchangePattern.InOnly, "spring-rabbitmq:${serviceName.toLowerCase()}-southbound"
#if($backendDetails.contains("JSON"))
            + "?routingKey=${serviceName.toLowerCase()}.replaceorder.json&autoDeclareProducer=true");
#elseif($backendDetails.contains("XML"))
            + "?routingKey=${serviceName.toLowerCase()}.replaceorder.xml&autoDeclareProducer=true");
#elseif($backendDetails.contains("PROTO"))
            + "?routingKey=${serviceName.toLowerCase()}.replaceorder.proto&autoDeclareProducer=true");
#elseif($backendDetails.contains("AVRO"))
            + "?routingKey=${serviceName.toLowerCase()}.replaceorder.avro&autoDeclareProducer=true");
#end
#end

#if($backendOperations.contains("UPO"))
      from("direct:updateOrderRabbitMq").routeId("updateOrderRabbitMqRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
        .to(ExchangePattern.InOnly, "spring-rabbitmq:${serviceName.toLowerCase()}-southbound"
#if($backendDetails.contains("JSON"))
            + "?routingKey=${serviceName.toLowerCase()}.updateorder.json&autoDeclareProducer=true");
#elseif($backendDetails.contains("XML"))
            + "?routingKey=${serviceName.toLowerCase()}.updateorder.xml&autoDeclareProducer=true");
#elseif($backendDetails.contains("PROTO"))
            + "?routingKey=${serviceName.toLowerCase()}.updateorder.proto&autoDeclareProducer=true");
#elseif($backendDetails.contains("AVRO"))
            + "?routingKey=${serviceName.toLowerCase()}.updateorder.avro&autoDeclareProducer=true");
#end
#end

#if($backendOperations.contains("DEO"))
      from("direct:deleteOrderRabbitMq").routeId("deleteOrderRabbitMqRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
        .to(ExchangePattern.InOnly, "spring-rabbitmq:${serviceName.toLowerCase()}-southbound"
#if($backendDetails.contains("JSON"))
            + "?routingKey=${serviceName.toLowerCase()}.deleteorder.json&autoDeclareProducer=true");
#elseif($backendDetails.contains("XML"))
            + "?routingKey=${serviceName.toLowerCase()}.deleteorder.xml&autoDeclareProducer=true");
#elseif($backendDetails.contains("PROTO"))
            + "?routingKey=${serviceName.toLowerCase()}.deleteorder.proto&autoDeclareProducer=true");
#elseif($backendDetails.contains("AVRO"))
            + "?routingKey=${serviceName.toLowerCase()}.deleteorder.avro&autoDeclareProducer=true");
#end
#end

#if($backendOperations.contains("LSO"))
      from("direct:listOrdersRabbitMq").routeId("listOrdersRabbitMqRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
        .to(ExchangePattern.InOnly, "spring-rabbitmq:${serviceName.toLowerCase()}-southbound"
#if($backendDetails.contains("JSON"))
            + "?routingKey=${serviceName.toLowerCase()}.listorders.json&autoDeclareProducer=true");
#elseif($backendDetails.contains("XML"))
            + "?routingKey=${serviceName.toLowerCase()}.listorders.xml&autoDeclareProducer=true");
#elseif($backendDetails.contains("PROTO"))
            + "?routingKey=${serviceName.toLowerCase()}.listorders.proto&autoDeclareProducer=true");
#elseif($backendDetails.contains("AVRO"))
            + "?routingKey=${serviceName.toLowerCase()}.listorders.avro&autoDeclareProducer=true");
#end
#end

#if($backendOperations.contains("GEO"))
      from("direct:getOrderRabbitMq").routeId("getOrderRabbitMqRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
        .to(ExchangePattern.InOnly, "spring-rabbitmq:${serviceName.toLowerCase()}-southbound"
#if($backendDetails.contains("JSON"))
            + "?routingKey=${serviceName.toLowerCase()}.getorder.json&autoDeclareProducer=true");
#elseif($backendDetails.contains("XML"))
            + "?routingKey=${serviceName.toLowerCase()}.getorder.xml&autoDeclareProducer=true");
#elseif($backendDetails.contains("PROTO"))
            + "?routingKey=${serviceName.toLowerCase()}.getorder.proto&autoDeclareProducer=true");
#elseif($backendDetails.contains("AVRO"))
            + "?routingKey=${serviceName.toLowerCase()}.getorder.avro&autoDeclareProducer=true");
#end
#end


  }
}
