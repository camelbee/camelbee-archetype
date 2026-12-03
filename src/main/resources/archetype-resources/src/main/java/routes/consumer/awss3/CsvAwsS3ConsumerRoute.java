#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "AWSS3")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.awss3;

import static ${package}.constants.Constants.ORIGINAL_SPLIT_ITEM_BODY;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.aws2.s3.AWS2S3Constants;
import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;
import ${package}.model.api.csv.OrderEventCsv;
#if($interfaceOperations.contains("CRB"))
#if($interfaceDetails.contains("CSVA"))
import ${package}.mapper.api.AvroOrderMapper;
#end
#if($interfaceDetails.contains("CSVJ"))
import ${package}.mapper.api.JsonOrderMapper;
#end
#if($interfaceDetails.contains("CSVP"))
import ${package}.mapper.api.ProtoOrderMapper;
#end
#if($interfaceDetails.contains("CSVX"))
import ${package}.mapper.api.XmlOrderMapper;
#end
#end


import org.apache.camel.dataformat.bindy.csv.BindyCsvDataFormat;
import org.apache.camel.model.dataformat.BindyType;


#if($interfaceDetails.contains("CSVJ"))
import ${package}.model.api.json.Order;
import org.apache.camel.model.dataformat.JsonLibrary;
#end
#if($interfaceDetails.contains("CSVP"))

#end
#if($interfaceDetails.contains("CSVA"))
import org.apache.camel.model.dataformat.AvroLibrary;
#end



#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end
#if($framework.equals("QUARKUS") && ($interfaceDetails.contains("JSON") || $interfaceDetails.contains("CSVJ")))
import org.apache.camel.component.jackson.JacksonDataFormat;
import com.fasterxml.jackson.databind.ObjectMapper;
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;

/**
 * Csv AwsS3 Listener Route.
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
// CPD-OFF
public class CsvAwsS3ConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;

#if($interfaceOperations.contains("CRB"))
#if($interfaceDetails.contains("CSVJ"))
  final JsonOrderMapper jsonOrderMapper;
#end
#if($interfaceDetails.contains("CSVX"))
  final XmlOrderMapper xmlOrderMapper;
#end
#if($interfaceDetails.contains("CSVP"))
  final ProtoOrderMapper protoOrderMapper;
#end
#if($interfaceDetails.contains("CSVA"))
  final AvroOrderMapper avroOrderMapper;
#end
#end

#if($framework.equals("QUARKUS") && ($interfaceDetails.contains("JSON") || $interfaceDetails.contains("CSVJ")))
  final ObjectMapper objectMapper;
#end

  /**
   * Helper method to check event type.
   */
  private boolean isEventType(Exchange exchange, String eventType) {
    OrderEventCsv csv = exchange.getIn().getBody(OrderEventCsv.class);
    return csv != null && eventType.equals(csv.getEventType());
  }

  /**
   * Helper method to check content type.
   */
  private boolean isContentType(Exchange exchange, String contentType) {
    OrderEventCsv csv = exchange.getIn().getBody(OrderEventCsv.class);
    return csv != null && contentType.equals(csv.getContentType());
  }

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(genericExceptionHandler.appErrorHandler());

    final var bindy = new BindyCsvDataFormat(OrderEventCsv.class);

#if($framework.equals("QUARKUS") && $interfaceDetails.contains("CSVJ"))
#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO") || $interfaceOperations.contains("DEO") )
    final JacksonDataFormat orderFormat = new JacksonDataFormat(objectMapper, Order.class);
#end
#if($interfaceOperations.contains("CRB"))
    final JacksonDataFormat ordersFormat = new JacksonDataFormat(objectMapper, Order[].class);
#end
#end

    // @formatter:off
    from("aws2-s3://{{${serviceName.toLowerCase()}.northbound-events-bucket}}"
        + "?prefix=csv/&moveAfterRead=true"
        + "&destinationBucket={{${serviceName.toLowerCase()}.northbound-events-bucket}}"
        + "&destinationBucketPrefix=processed/csv/&autoCreateBucket=false")
        .routeId("csvAwsS3ConsumerRoute")
        .setProperty(AWS2S3Constants.BUCKET_NAME, header(AWS2S3Constants.BUCKET_NAME))
        .setProperty(AWS2S3Constants.KEY, header(AWS2S3Constants.KEY))
        .process(e -> {
          String key = e.getIn().getHeader("CamelAwsS3Key", String.class);
          e.setProperty("CamelAwsS3Key", key);
        })
        .unmarshal(bindy)
        .split(body()).streaming()
        .to("direct:singleCsvAwsS3OrderEventHandler")
        .end()
        .marshal(bindy)
        .setHeader(AWS2S3Constants.BUCKET_NAME, exchangeProperty(AWS2S3Constants.BUCKET_NAME))
        .setHeader(AWS2S3Constants.KEY, exchangeProperty(AWS2S3Constants.KEY));
    // @formatter:on


    // @formatter:off
    from("direct:singleCsvAwsS3OrderEventHandler").routeId("singleOrderEventHandlerAwsS3Route")
        .setProperty(ORIGINAL_SPLIT_ITEM_BODY, body())
        .process(e -> {
          // transactionId is also coming from the CSV data
          var orderEvent = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
        })
        .doTry()
        .choice()
#if($interfaceOperations.contains("CRO"))
        .when(e -> isEventType(e, "createorder"))
        .to("direct:unmarshalCreateCsvAwsS3Order")
        .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder")
#end
#if($interfaceOperations.contains("CRB"))
        .when(e -> isEventType(e, "createordersbatch"))
        .to("direct:unmarshalCsvAwsS3Orders")
        .to("direct:centralCreateOrdersBatch")
#end
#if($interfaceOperations.contains("REO"))
        .when(e -> isEventType(e, "replaceorder"))
        .to("direct:unmarshalReplaceUpdateCsvAwsS3Order")
        .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralReplaceOrder")
#end
#if($interfaceOperations.contains("UPO"))
        .when(e -> isEventType(e, "updateorder"))
        .to("direct:unmarshalReplaceUpdateCsvAwsS3Order")
        .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralUpdateOrder")
#end
#if($interfaceOperations.contains("DEO"))
        .when(e -> isEventType(e, "deleteorder"))
        .to("direct:unmarshalDeleteCsvAwsS3Order")
        .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralDeleteOrder")
#end
        .otherwise()
        .throwException(new RuntimeException("unknown event type"))
        .end()
        .process(e -> {
          OrderEventCsv orderEventFile = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, OrderEventCsv.class);
          orderEventFile.setStatus("SUCCESS");
        })
        .endDoTry()
        .doCatch(Exception.class)
        .process(e -> {
          Exception cause = e.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
          OrderEventCsv orderEventFile = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, OrderEventCsv.class);
          orderEventFile.setStatus("ERROR");
          orderEventFile.setError(cause.getLocalizedMessage().replaceAll("\\r|\\n", ""));
        })
        .end();

#if($interfaceOperations.contains("CRO"))
    from("direct:unmarshalCreateCsvAwsS3Order")
        .errorHandler(noErrorHandler())
        // unmarshal request regarding the Content-Type
        .choice()
#if($interfaceDetails.contains("CSVJ"))
        .when(e -> isContentType(e, "json"))
        .process(e -> {
          var csv = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setBody(csv.getPayload());
        })
        .unmarshal().base64()
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)
#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
        .endChoice()
#end
#if($interfaceDetails.contains("CSVX"))
        .when(e -> isContentType(e, "xml"))
        .process(e -> {
          var csv = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setBody(csv.getPayload());
        })
        .unmarshal().base64()
        .unmarshal().jaxb("${package}.model.api.xml")
        .endChoice()
#end
#if($interfaceDetails.contains("CSVP"))
        .when(e -> isContentType(e, "proto"))
        .process(e -> {
          var csv = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setBody(csv.getPayload());
        })
        .unmarshal().base64()
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
        .endChoice()
#end
#if($interfaceDetails.contains("CSVA"))
        .when(e -> isContentType(e, "avro"))
        .process(e -> {
          var csv = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setBody(csv.getPayload());
        })
        .unmarshal().base64()
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Order.class)
        .endChoice()
#end
        .otherwise()
        .throwException(new RuntimeException("Unknown contentType"));
#end

#if($interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO"))
    from("direct:unmarshalReplaceUpdateCsvAwsS3Order")
        .errorHandler(noErrorHandler())
        // unmarshal request regarding the Content-Type
        .choice()
#if($interfaceDetails.contains("CSVJ"))
        .when(e -> isContentType(e, "json"))
        .process(e -> {
          var csv = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setBody(csv.getPayload());
        })
        .unmarshal().base64()
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)
#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
        .process(e -> {
          var order = e.getIn().getBody(Order.class);

          var headers = e.getIn().getHeaders();
          headers.put("id", order.getId());
          headers.put("salesChannel", order.getSalesChannel());
        })
        .endChoice()
#end
#if($interfaceDetails.contains("CSVX"))
        .when(e -> isContentType(e, "xml"))
        .process(e -> {
          var csv = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setBody(csv.getPayload());
        })
        .unmarshal().base64()
        .unmarshal().jaxb("${package}.model.api.xml")
        .process(e -> {
          var order = e.getIn().getBody(${package}.model.api.xml.Order.class);

          var headers = e.getIn().getHeaders();
          headers.put("id", order.getId());
          headers.put("salesChannel", order.getSalesChannel());
        })
        .endChoice()
#end
#if($interfaceDetails.contains("CSVP"))
        .when(e -> isContentType(e, "proto"))
        .process(e -> {
          var csv = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setBody(csv.getPayload());
        })
        .unmarshal().base64()
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
        .process(e -> {
          var order = e.getIn().getBody(${package}.model.api.proto.Order.class);

          var headers = e.getIn().getHeaders();
          headers.put("id", order.getId());
          headers.put("salesChannel", order.getSalesChannel());
        })
        .endChoice()
#end
#if($interfaceDetails.contains("CSVA"))
        .when(e -> isContentType(e, "avro"))
        .process(e -> {
          var csv = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setBody(csv.getPayload());
        })
        .unmarshal().base64()
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Order.class)
        .process(e -> {
          var order = e.getIn().getBody(${package}.model.api.avro.Order.class);

          var headers = e.getIn().getHeaders();
          headers.put("id", order.getId().toString());
          headers.put("salesChannel", order.getSalesChannel().toString());
        })
        .endChoice()
#end
        .otherwise()
        .throwException(new RuntimeException("Unknown contentType"));
#end


#if($interfaceOperations.contains("DEO"))
    from("direct:unmarshalDeleteCsvAwsS3Order")
        .errorHandler(noErrorHandler())
        // unmarshal request regarding the Content-Type
        .choice()
#if($interfaceDetails.contains("CSVJ"))
        .when(e -> isContentType(e, "json"))
        .process(e -> {
          var csv = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setBody(csv.getPayload());
        })
        .unmarshal().base64()
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)
#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
        .process(e -> {
          var order = e.getIn().getBody(Order.class);
          order.setItems(null);

          var headers = e.getIn().getHeaders();
          headers.put("id", order.getId());
          headers.put("salesChannel", order.getSalesChannel());

          e.getIn().setBody(${package}.model.domain.Order.builder()
              .id(order.getId())
              .salesChannel(order.getSalesChannel())
              .build());
        })
        .endChoice()
#end
#if($interfaceDetails.contains("CSVX"))
        .when(e -> isContentType(e, "xml"))
        .process(e -> {
          var csv = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setBody(csv.getPayload());
        })
        .unmarshal().base64()
        .unmarshal().jaxb("${package}.model.api.xml")
        .process(e -> {
          var order = e.getIn().getBody(${package}.model.api.xml.Order.class);

          var headers = e.getIn().getHeaders();
          headers.put("id", order.getId());
          headers.put("salesChannel", order.getSalesChannel());

          e.getIn().setBody(${package}.model.domain.Order.builder()
              .id(order.getId())
              .salesChannel(order.getSalesChannel())
              .build());

        })
        .endChoice()
#end
#if($interfaceDetails.contains("CSVP"))
        .when(e -> isContentType(e, "proto"))
        .process(e -> {
          var csv = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setBody(csv.getPayload());
        })
        .unmarshal().base64()
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
        .process(e -> {
          var order = e.getIn().getBody(${package}.model.api.proto.Order.class);
          var headers = e.getIn().getHeaders();
          headers.put("id", order.getId());
          headers.put("salesChannel", order.getSalesChannel());

          e.getIn().setBody(${package}.model.domain.Order.builder()
              .id(order.getId())
              .salesChannel(order.getSalesChannel())
              .build());
        })
        .endChoice()
#end
#if($interfaceDetails.contains("CSVA"))
        .when(e -> isContentType(e, "avro"))
        .process(e -> {
          var csv = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setBody(csv.getPayload());
        })
        .unmarshal().base64()
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Order.class)
        .process(e -> {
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
        .endChoice()
#end
        .otherwise()
        .throwException(new RuntimeException("Unknown contentType"));
#end


#if($interfaceOperations.contains("CRB"))
    from("direct:unmarshalCsvAwsS3Orders")
        .errorHandler(noErrorHandler())
        // unmarshal request regarding the contentType
        .choice()
#if($interfaceDetails.contains("CSVJ"))
        .when(e -> isContentType(e, "json"))
        .process(e -> {
          var csv = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setBody(csv.getPayload());
        })
        .unmarshal().base64()
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order[].class)
#elseif( $framework.equals("QUARKUS")).unmarshal(ordersFormat)
#end
        .to("bean-validator://camelbee")
        .process(e -> {
          e.getIn().setBody(jsonOrderMapper.jsonToDomainOrders(List.of(e.getIn().getBody(Order[].class))));
        })
        .endChoice()
#end
#if($interfaceDetails.contains("CSVX"))
        .when(e -> isContentType(e, "xml"))
        .process(e -> {
          var csv = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setBody(csv.getPayload());
        })
        .unmarshal().base64()
        .unmarshal().jaxb("${package}.model.api.xml")
        .process(e -> {
          e.getIn().setBody(xmlOrderMapper.xmlToDomainOrders(e.getIn().getBody(${package}.model.api.xml.Orders.class).getOrder()));
        })
        .endChoice()
#end
#if($interfaceDetails.contains("CSVP"))
        .when(e -> isContentType(e, "proto"))
        .process(e -> {
          var csv = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setBody(csv.getPayload());
        })
        .unmarshal().base64()
        .unmarshal().protobuf("${package}.model.api.proto.Orders")
        .process(e -> {
          e.getIn().setBody(protoOrderMapper.protoToDomainOrders(
              e.getIn().getBody(${package}.model.api.proto.Orders.class).getOrderList()));
        })
        .endChoice()
#end
#if($interfaceDetails.contains("CSVA"))
        .when(e -> isContentType(e, "avro"))
        .process(e -> {
          var csv = e.getIn().getBody(OrderEventCsv.class);
          e.getIn().setBody(csv.getPayload());
        })
        .unmarshal().base64()
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Orders.class)
        .process(e -> {
          e.getIn().setBody(avroOrderMapper.avroToDomainOrders(
              e.getIn().getBody(${package}.model.api.avro.Orders.class).getOrder()));
        })
        .endChoice()
#end
        .otherwise()
        .throwException(new RuntimeException("Unknown contentType"));
#end
    // @formatter:on




  }
}
