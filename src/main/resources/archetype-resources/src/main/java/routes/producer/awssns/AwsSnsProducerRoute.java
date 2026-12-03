#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "AWSSNS")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.awssns;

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
 * AWS SNS Producer Route.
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
public class AwsSnsProducerRoute extends RouteBuilder {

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
      from("direct:createOrderAwsSns").routeId("createOrderAwsSnsRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .removeHeader("*")
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
#end
        .to("aws2-sns://{{${serviceName.toLowerCase()}.southbound-createorder-topic-sns}}"
#if($backendDetails.contains("JSON"))
            + "-json");
#elseif($backendDetails.contains("XML"))
            + "-xml");
#end
#end

#if($backendOperations.contains("REO"))
      from("direct:replaceOrderAwsSns").routeId("replaceOrderAwsSnsRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .removeHeader("*")
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
#end
        .to("aws2-sns://{{${serviceName.toLowerCase()}.southbound-replaceorder-topic-sns}}"
#if($backendDetails.contains("JSON"))
            + "-json");
#elseif($backendDetails.contains("XML"))
            + "-xml");
#end
#end

#if($backendOperations.contains("UPO"))
      from("direct:updateOrderAwsSns").routeId("updateOrderAwsSnsRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .removeHeader("*")
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
#end
        .to("aws2-sns://{{${serviceName.toLowerCase()}.southbound-updateorder-topic-sns}}"
#if($backendDetails.contains("JSON"))
            + "-json");
#elseif($backendDetails.contains("XML"))
            + "-xml");
#end
#end

#if($backendOperations.contains("DEO"))
      from("direct:deleteOrderAwsSns").routeId("deleteOrderAwsSnsRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .removeHeader("*")
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
#end
        .to("aws2-sns://{{${serviceName.toLowerCase()}.southbound-deleteorder-topic-sns}}"
#if($backendDetails.contains("JSON"))
            + "-json");
#elseif($backendDetails.contains("XML"))
            + "-xml");
#end
#end

  }
}
