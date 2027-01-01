#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "AWSS3")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.awss3;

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
import org.apache.camel.component.aws2.s3.AWS2S3Constants;
import tools.jackson.databind.ObjectMapper;
import ${package}.constants.Constants;
import org.camelbee.config.CamelBeeRouteConfigurer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.Message;
import org.apache.camel.model.dataformat.AvroLibrary;
#if($backendDetails.contains("CSV"))
import ${package}.model.infra.csv.PurchaseEventCsv;
import org.apache.camel.dataformat.bindy.csv.BindyCsvDataFormat;
#end

/**
 * AWS S3 Producer Route.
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
public class AwsS3ProducerRoute extends RouteBuilder {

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
      from("direct:createOrderAwsS3").routeId("createOrderAwsS3Route")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .removeHeader(AWS2S3Constants.CONTENT_LENGTH)
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .process(e -> setS3Key(e, "purchase/createpurchase/json/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
        .process(e -> setS3Key(e, "purchase/createpurchase/xml/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
        .process(e -> setS3Key(e, "purchase/createpurchase/proto/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
        .process(e -> setS3Key(e, "purchase/createpurchase/avro/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#elseif($backendDetails.contains("CSV"))
        .to("direct:marshalCsvOrderAwsS3")
        .process(e -> setS3Key(e, "purchase/createpurchase/csv/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#end
#end

#if($backendOperations.contains("REO"))
      from("direct:replaceOrderAwsS3").routeId("replaceOrderAwsS3Route")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .removeHeader(AWS2S3Constants.CONTENT_LENGTH)
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .process(e -> setS3Key(e, "purchase/replacepurchase/json/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
        .process(e -> setS3Key(e, "purchase/replacepurchase/xml/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
        .process(e -> setS3Key(e, "purchase/replacepurchase/proto/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
        .process(e -> setS3Key(e, "purchase/replacepurchase/avro/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#elseif($backendDetails.contains("CSV"))
        .to("direct:marshalCsvOrderAwsS3")
        .process(e -> setS3Key(e, "purchase/replacepurchase/csv/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#end
#end

#if($backendOperations.contains("UPO"))
      from("direct:updateOrderAwsS3").routeId("updateOrderAwsS3Route")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .removeHeader(AWS2S3Constants.CONTENT_LENGTH)
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .process(e -> setS3Key(e, "purchase/updatepurchase/json/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
        .process(e -> setS3Key(e, "purchase/updatepurchase/xml/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
        .process(e -> setS3Key(e, "purchase/updatepurchase/proto/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
        .process(e -> setS3Key(e, "purchase/updatepurchase/avro/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#elseif($backendDetails.contains("CSV"))
        .to("direct:marshalCsvOrderAwsS3")
        .process(e -> setS3Key(e, "purchase/updatepurchase/csv/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#end
#end

#if($backendOperations.contains("DEO"))
      from("direct:deleteOrderAwsS3").routeId("deleteOrderAwsS3Route")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .removeHeader(AWS2S3Constants.CONTENT_LENGTH)
#if ($backendDetails.contains("JSON"))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
         #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .process(e -> setS3Key(e, "purchase/deletepurchase/json/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#elseif($backendDetails.contains("XML"))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
        .marshal().jaxb()
        .process(e -> setS3Key(e, "purchase/deletepurchase/xml/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
        .process(e -> setS3Key(e, "purchase/deletepurchase/proto/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
        .process(e -> setS3Key(e, "purchase/deletepurchase/avro/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#elseif($backendDetails.contains("CSV"))
        .to("direct:marshalCsvOrderAwsS3")
        .process(e -> setS3Key(e, "purchase/deletepurchase/csv/"))
        .to("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}");
#end
#end

#if($backendDetails.contains("CSV"))
    final var bindyAwsS3 = new BindyCsvDataFormat(PurchaseEventCsv.class);

    from("direct:marshalCsvOrderAwsS3")
#if($backendDetails.contains("CSVJ"))
        .convertBodyTo(${package}.model.api.json.Order.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
        .marshal().base64()
#elseif($backendDetails.contains("CSVX"))
        .convertBodyTo(${package}.model.api.xml.Order.class)
        .marshal().jaxb()
        .marshal().base64()
#elseif($backendDetails.contains("CSVP"))
        .convertBodyTo(${package}.model.api.proto.Order.class)
        .marshal().protobuf()
        .marshal().base64()
#elseif($backendDetails.contains("CSVA"))
        .convertBodyTo(${package}.model.api.avro.Order.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
        .marshal().base64()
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
          e.getIn().setBody(purchaseEventCsv);
        })
        .marshal(bindyAwsS3);

#end

  }

  private void setS3Key(Exchange exchange, String prefix) {
    Message message = exchange.getIn();
    String transactionId = message.getHeader("transactionId", String.class);

    String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS"));

    // orders of one batch have the same transactionId, and can come in the same millisecond
    String key = String.format("%s%s-%s-%s", prefix, sanitizeKeyPart(transactionId), timestamp, UUID.randomUUID());
    message.setHeader("CamelAwsS3Key", key);
  }

  /**
   * The transactionId header comes from the caller, so it must never reach the S3 key as-is: a
   * value like "${symbol_dollar}{...}" or "../" would otherwise end up in the object key (and before Camel 4.22.2
   * the S3 producer even evaluated that header as a Simple expression - CVE-2026-95664). Keep only
   * characters that are safe in a key segment; UUIDs and the test transaction IDs pass unchanged.
   */
  private static String sanitizeKeyPart(String value) {
    return value == null ? "null" : value.replaceAll("[^A-Za-z0-9_-]", "_");
  }
}
