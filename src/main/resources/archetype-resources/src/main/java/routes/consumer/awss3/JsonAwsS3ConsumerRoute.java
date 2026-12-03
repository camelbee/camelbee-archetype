#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "AWSS3")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.awss3;

import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
#if($interfaceOperations.contains("CRB"))
import java.util.List;
#end
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.aws2.s3.AWS2S3Constants;
import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;
#if($interfaceOperations.contains("CRB"))
import ${package}.mapper.api.JsonOrderMapper;
#end
import ${package}.model.api.json.Order;
#if($framework.equals("SPRINGBOOT"))
import org.apache.camel.model.dataformat.JsonLibrary;
#end
import ${package}.utils.ExchangeHelper;


#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end
#if($framework.equals("QUARKUS") && $interfaceDetails.contains("JSON"))
import org.apache.camel.component.jackson.JacksonDataFormat;
import com.fasterxml.jackson.databind.ObjectMapper;
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;

/**
 * Json AwsS3 Listener Route.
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
public class JsonAwsS3ConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
#if($interfaceOperations.contains("CRB"))
  final JsonOrderMapper jsonOrderMapper;
#end
#if($framework.equals("QUARKUS"))
  final ObjectMapper objectMapper;
#end

  /**
   * Helper method to check if S3 key starts with a prefix.
   */
  private boolean s3KeyStartsWith(Exchange exchange, String prefix) {
    String key = exchange.getIn().getHeader("CamelAwsS3Key", String.class);
    return key != null && key.startsWith(prefix);
  }

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(genericExceptionHandler.appErrorHandler());

#if($framework.equals("QUARKUS"))
#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO") || $interfaceOperations.contains("DEO") )
    final JacksonDataFormat orderFormat = new JacksonDataFormat(objectMapper, Order.class);
#end
#if($interfaceOperations.contains("CRB"))
    final JacksonDataFormat ordersFormat = new JacksonDataFormat(objectMapper, Order[].class);
#end
#end

    // CPD-OFF
    // @formatter:off
    from("aws2-s3://{{${serviceName.toLowerCase()}.northbound-events-bucket}}"
        + "?prefix=json/&moveAfterRead=true"
        + "&destinationBucket={{${serviceName.toLowerCase()}.northbound-events-bucket}}"
        + "&destinationBucketPrefix=processed/json/&autoCreateBucket=false")
        .routeId("jsonAwsS3ConsumerRoute")
        .setProperty(AWS2S3Constants.BUCKET_NAME, header(AWS2S3Constants.BUCKET_NAME))
        .setProperty(AWS2S3Constants.KEY, header(AWS2S3Constants.KEY))
        .process(e -> {
          String key = e.getIn().getHeader("CamelAwsS3Key", String.class);
          e.setProperty("CamelAwsS3Key", key);
          String transactionId = ExchangeHelper.extractTransactionId(key);
          e.getIn().setHeader("transactionId", transactionId);
        })
        .doTry()
        .choice()
#if($interfaceOperations.contains("CRB"))
        .when(e -> s3KeyStartsWith(e, "json/createordersbatch"))
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order[].class)
#elseif( $framework.equals("QUARKUS")).unmarshal(ordersFormat)
#end
        .process(e -> {
          e.getIn().setBody(jsonOrderMapper.jsonToDomainOrders(List.of(e.getIn().getBody(Order[].class))));
        })
        .to("direct:centralCreateOrdersBatch")
#end
#if($interfaceOperations.contains("CRO"))
        .when(e -> s3KeyStartsWith(e, "json/createorder"))
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)
#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder")
#end
#if($interfaceOperations.contains("REO"))
        .when(e -> s3KeyStartsWith(e, "json/replaceorder"))
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)
#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
          .process(e -> {
            var order = e.getIn().getBody(Order.class);

            e.getIn().setHeader("id", order.getId());
            e.getIn().setHeader("salesChannel", order.getSalesChannel());
          })
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralReplaceOrder")
#end
#if($interfaceOperations.contains("UPO"))
        .when(e -> s3KeyStartsWith(e, "json/updateorder"))
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)
#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
          .process(e -> {
            var order = e.getIn().getBody(Order.class);

            e.getIn().setHeader("id", order.getId());
            e.getIn().setHeader("salesChannel", order.getSalesChannel());
          })
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralUpdateOrder")
#end
#if($interfaceOperations.contains("DEO"))
        .when(e -> s3KeyStartsWith(e, "json/deleteorder"))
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
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralDeleteOrder")
#end
        .otherwise()
        .throwException(new RuntimeException("Unknown event type from the S3 key of the json file."))
        .end()
        .process(exchange -> {
          String originalKey = exchange.getProperty("CamelAwsS3Key", String.class);
          String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS"));

          String successMessage = "Json S3 file processed successfully-%s".formatted(originalKey);
          String newFileName = "%s-%s-SUCCESS".formatted(originalKey, timestamp);

          exchange.getIn().setBody(successMessage);
          exchange.getIn().setHeader(Exchange.FILE_NAME, newFileName);
        })
        .endDoTry()
        .doCatch(Exception.class)
        .process(exchange -> {
          String originalKey = exchange.getProperty("CamelAwsS3Key", String.class);
          Exception cause = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
          String errorMessage = "Error while processing json S3 file-,%s,%s".formatted(
              originalKey,
              cause != null ? cause.getLocalizedMessage().replaceAll("[\\r\\n]", "") : "Unknown error"
          );
          String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS"));
          String errorFileName = "%s-%s-ERROR".formatted(originalKey, timestamp);
          exchange.getIn().setBody(errorMessage);
          exchange.getIn().setHeader(Exchange.FILE_NAME, errorFileName);
        })
        .end()
        .setHeader(AWS2S3Constants.BUCKET_NAME, exchangeProperty(AWS2S3Constants.BUCKET_NAME))
        .setHeader(AWS2S3Constants.KEY, exchangeProperty(AWS2S3Constants.KEY));
    // @formatter:on

  }
}
