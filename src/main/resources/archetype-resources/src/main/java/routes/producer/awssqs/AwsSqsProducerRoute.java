#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "AWSSQS")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.awssqs;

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

/**
 * AWS SQS Producer Route.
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
public class AwsSqsProducerRoute extends RouteBuilder {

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
      from("direct:createOrderAwsSqs").routeId("createOrderAwsSqsRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .removeHeader("*")
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
#end
        .to("aws2-sqs://{{${serviceName.toLowerCase()}.southbound-createorder-queue}}"
#if($backendDetails.contains("JSON"))
            + "-json");
#elseif($backendDetails.contains("XML"))
            + "-xml");
#end
#end

#if($backendOperations.contains("REO"))
      from("direct:replaceOrderAwsSqs").routeId("replaceOrderAwsSqsRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .removeHeader("*")
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
#end
        .to("aws2-sqs://{{${serviceName.toLowerCase()}.southbound-replaceorder-queue}}"
#if($backendDetails.contains("JSON"))
            + "-json");
#elseif($backendDetails.contains("XML"))
            + "-xml");
#end
#end

#if($backendOperations.contains("UPO"))
      from("direct:updateOrderAwsSqs").routeId("updateOrderAwsSqsRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .removeHeader("*")
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
#end
        .to("aws2-sqs://{{${serviceName.toLowerCase()}.southbound-updateorder-queue}}"
#if($backendDetails.contains("JSON"))
            + "-json");
#elseif($backendDetails.contains("XML"))
            + "-xml");
#end
#end

#if($backendOperations.contains("DEO"))
      from("direct:deleteOrderAwsSqs").routeId("deleteOrderAwsSqsRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .removeHeader("*")
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
#end
        .to("aws2-sqs://{{${serviceName.toLowerCase()}.southbound-deleteorder-queue}}"
#if($backendDetails.contains("JSON"))
            + "-json");
#elseif($backendDetails.contains("XML"))
            + "-xml");
#end
#end

  }
}
