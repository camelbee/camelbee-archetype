#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "FILE")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.file;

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
 * File Producer Route.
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
public class FileProducerRoute extends RouteBuilder {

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
      from("direct:createOrderFile").routeId("createOrderFileRoute")
         .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .process(this::setFileName)
        .to("file://outputdir/purchase/createpurchase/json");
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .process(this::setFileName)
        .to("file://outputdir/purchase/createpurchase/xml/");
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
        .process(this::setFileName)
        .to("file://outputdir/purchase/createpurchase/proto");
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
        .process(this::setFileName)
        .to("file://outputdir/purchase/createpurchase/avro");
#elseif($backendDetails.contains("CSV"))
        .to("direct:marshalCsvOrder")
        .aggregate(constant(true), AggregationStrategies.flexible(Order.class)
            .accumulateInCollection(ArrayList.class))
        .completionTimeout(bucketAccumulateTime)
        .marshal(bindy)
        .to("file://outputdir/purchase/createpurchase/csv");
#end
#end

#if($backendOperations.contains("REO"))
      from("direct:replaceOrderFile").routeId("replaceOrderFileRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .process(this::setFileName)
        .to("file://outputdir/purchase/replacepurchase/json");
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .process(this::setFileName)
        .to("file://outputdir/purchase/replacepurchase/xml/");
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
        .process(this::setFileName)
        .to("file://outputdir/purchase/replacepurchase/proto");
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
        .process(this::setFileName)
        .to("file://outputdir/purchase/replacepurchase/avro");
#elseif($backendDetails.contains("CSV"))
        .to("direct:marshalCsvOrder")
        .aggregate(constant(true), AggregationStrategies.flexible(Order.class)
            .accumulateInCollection(ArrayList.class))
        .completionTimeout(bucketAccumulateTime)
        .marshal(bindy)
        .to("file://outputdir/purchase/replacepurchase/csv");
#end
#end

#if($backendOperations.contains("UPO"))
      from("direct:updateOrderFile").routeId("updateOrderFileRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .process(this::setFileName)
        .to("file://outputdir/purchase/updatepurchase/json");
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .process(this::setFileName)
        .to("file://outputdir/purchase/updatepurchase/xml/");
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
        .process(this::setFileName)
        .to("file://outputdir/purchase/updatepurchase/proto");
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
        .process(this::setFileName)
        .to("file://outputdir/purchase/updatepurchase/avro");
#elseif($backendDetails.contains("CSV"))
        .to("direct:marshalCsvOrder")
        .aggregate(constant(true), AggregationStrategies.flexible(Order.class)
            .accumulateInCollection(ArrayList.class))
        .completionTimeout(bucketAccumulateTime)
        .marshal(bindy)
        .to("file://outputdir/purchase/updatepurchase/csv");
#end
#end

#if($backendOperations.contains("DEO"))
      from("direct:deleteOrderFile").routeId("deleteOrderFileRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
         #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .process(this::setFileName)
        .to("file://outputdir/purchase/deletepurchase/json");
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .process(this::setFileName)
        .to("file://outputdir/purchase/deletepurchase/xml/");
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
        .process(this::setFileName)
        .to("file://outputdir/purchase/deletepurchase/proto");
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
        .process(this::setFileName)
        .to("file://outputdir/purchase/deletepurchase/avro");
#elseif($backendDetails.contains("CSV"))
        .to("direct:marshalCsvOrder")
        .aggregate(constant(true), AggregationStrategies.flexible(Order.class)
            .accumulateInCollection(ArrayList.class))
        .completionTimeout(bucketAccumulateTime)
        .marshal(bindy)
        .to("file://outputdir/purchase/deletepurchase/csv");
#end
#end

#if($backendDetails.contains("CSV"))
    from("direct:marshalCsvOrder")
#if($backendDetails.contains("CSVJ"))
        .convertBodyTo(${package}.model.api.json.Order.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .unmarshal().base64()
#elseif($backendDetails.contains("CSVX"))
        .convertBodyTo(${package}.model.api.xml.Order.class)
        .marshal().jaxb()
        .unmarshal().base64()
#elseif($backendDetails.contains("CSVP"))
        .convertBodyTo(${package}.model.api.proto.Order.class)
        .marshal().protobuf()
        .unmarshal().base64()
#elseif($backendDetails.contains("CSVA"))
        .convertBodyTo(${package}.model.api.avro.Order.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
        .unmarshal().base64()
#end
        .process(e ->
        {
          PurchaseEventCsv purchaseEventCsv = new PurchaseEventCsv();
          purchaseEventCsv.setPayload(e.getIn().getBody(String.class));
          purchaseEventCsv.setTimestamp(LocalDateTime.now().toString());
#if($backendDetails.contains("CSVJ"))
          purchaseEventCsv.setContentType("json");
#elseif($backendDetails.contains("CSVX"))
          purchaseEventCsv.setContentType("xml");
#elseif($backendDetails.contains("CSVP"))
          purchaseEventCsv.setContentType("proto");
#elseif($backendDetails.contains("CSVA"))
          purchaseEventCsv.setContentType("avro");
#end

        });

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
