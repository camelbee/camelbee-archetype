#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "FTP")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.ftp;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import org.apache.camel.builder.RouteBuilder;

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.component.jackson3.JacksonDataFormat;
#end

import tools.jackson.databind.ObjectMapper;
import ${package}.constants.Constants;
import org.camelbee.config.CamelBeeRouteConfigurer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.Message;
import org.apache.camel.model.dataformat.AvroLibrary;

/**
 * Ftp Producer Route.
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
public class FtpProducerRoute extends RouteBuilder {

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
      from("direct:createOrderFtp").routeId("createOrderFtpRoute")
         .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .process(this::setFileName)
        .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/createpurchase/json"
            + "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .process(this::setFileName)
        .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/createpurchase/xml"
            + "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
        .process(this::setFileName)
        .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/createpurchase/proto"
            + "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
        .process(this::setFileName)
        .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/createpurchase/avro"
            + "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
#end
#end

#if($backendOperations.contains("REO"))
      from("direct:replaceOrderFtp").routeId("replaceOrderFtpRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .process(this::setFileName)
        .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/replacepurchase/json"
            + "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .process(this::setFileName)
        .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/replacepurchase/xml"
            + "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
        .process(this::setFileName)
        .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/replacepurchase/proto"
            + "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
        .process(this::setFileName)
        .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/replacepurchase/avro"
            + "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
#end
#end

#if($backendOperations.contains("UPO"))
      from("direct:updateOrderFtp").routeId("updateOrderFtpRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .process(this::setFileName)
        .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/updatepurchase/json"
            + "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .process(this::setFileName)
        .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/updatepurchase/xml"
            + "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
        .process(this::setFileName)
        .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/updatepurchase/proto"
            + "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
        .process(this::setFileName)
        .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/updatepurchase/avro"
            + "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
#end
#end

#if($backendOperations.contains("DEO"))
      from("direct:deleteOrderFtp").routeId("deleteOrderFtpRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
         #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .process(this::setFileName)
        .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/deletepurchase/json"
            + "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .process(this::setFileName)
        .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/deletepurchase/xml"
            + "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
        .process(this::setFileName)
        .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/deletepurchase/proto"
            + "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
        .process(this::setFileName)
        .to("ftp://{{${serviceName.toLowerCase()}.ftp.host}}:{{${serviceName.toLowerCase()}.ftp.port}}/outputdir/purchase/deletepurchase/avro"
            + "?username={{${serviceName.toLowerCase()}.ftp.username}}&password={{${serviceName.toLowerCase()}.ftp.password}}&binary=true&passiveMode=true");
#end
#end

  }

  private void setFileName(Exchange exchange) {
    Message message = exchange.getIn();
    String transactionId = message.getHeader("transactionId", String.class);

    String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS"));

    // orders of one batch have the same transactionId, and can come in the same millisecond
    String fileName = String.format("%s-%s-%s", transactionId, timestamp, UUID.randomUUID());
    message.setHeader(Exchange.FILE_NAME, fileName);
  }
}
