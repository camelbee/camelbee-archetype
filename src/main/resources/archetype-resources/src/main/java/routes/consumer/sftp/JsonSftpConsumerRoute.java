#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "SFTP")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.sftp;

import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.camel.builder.RouteBuilder;
import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;
import ${package}.mapper.api.JsonOrderMapper;
import ${package}.model.api.json.Order;
import org.apache.camel.model.dataformat.JsonLibrary;
import ${package}.utils.ExchangeHelper;


#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end
#if($framework.equals("QUARKUS") && $interfacesDetails.contains("JSON"))
import org.apache.camel.component.jackson.JacksonDataFormat;
import com.fasterxml.jackson.databind.ObjectMapper;
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;

/**
 * Json Ftp Listener Route.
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
public class JsonSftpConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
  final JsonOrderMapper jsonOrderMapper;
#if($framework.equals("QUARKUS"))
  final ObjectMapper objectMapper;
#end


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
    from("sftp://{{${serviceName.toLowerCase()}.sftp.host}}:{{${serviceName.toLowerCase()}.sftp.port}}/inputdir/json"
        + "?username={{${serviceName.toLowerCase()}.sftp.username}}&password={{${serviceName.toLowerCase()}.sftp.password}}"
        + "&binary=true&strictHostKeyChecking=no&delay={{${serviceName.toLowerCase()}.sftp.poll.period}}"
        + "&readLock=changed&move=.done&moveFailed=.error/${symbol_dollar}{file:name.noext}-${symbol_dollar}{date:now:yyyyMMddHHmmssSSS}")
        .routeId("jsonSftpConsumerRoute")
        .process(e -> {
          String fileName = e.getIn().getHeader(Exchange.FILE_NAME, String.class);
          e.setProperty(Exchange.FILE_NAME, fileName);
          String transactionId = ExchangeHelper.extractTransactionId(fileName);
          e.getIn().setHeader("transactionId", transactionId);
        })
        .doTry()
        .choice()
#if($interfaceOperations.contains("CRB"))
        .when(e -> ExchangeHelper.fileNameStartsWith(e, "createordersbatch"))
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order[].class)
#elseif( $framework.equals("QUARKUS")).unmarshal(ordersFormat)
#end
        .process(e -> {
          e.getIn().setBody(jsonOrderMapper.jsonToDomainOrders(List.of(e.getIn().getBody(Order[].class))));
        })
        .to("direct:centralCreateOrdersBatch")
#end
#if($interfaceOperations.contains("CRO"))
        .when(e -> ExchangeHelper.fileNameStartsWith(e, "createorder"))
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)
#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder")
#end
#if($interfaceOperations.contains("REO"))
        .when(e -> ExchangeHelper.fileNameStartsWith(e, "replaceorder"))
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
        .when(e -> ExchangeHelper.fileNameStartsWith(e, "updateorder"))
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
        .when(e -> ExchangeHelper.fileNameStartsWith(e, "deleteorder"))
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
        .throwException(new RuntimeException("Unknown event type from the filename of the json file."))
        .end()
        .process(exchange -> {
          String originalFileName = exchange.getProperty(Exchange.FILE_NAME, String.class);
          String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS"));

          String successMessage = "Json file processed successfully-%s".formatted(originalFileName);
          String newFileName = "%s-%s-SUCCESS".formatted(originalFileName, timestamp);

          exchange.getIn().setBody(successMessage);
          exchange.getIn().setHeader(Exchange.FILE_NAME, newFileName);
        })
        .endDoTry()
        .doCatch(Exception.class)
        .process(exchange -> {
          String originalFileName = exchange.getProperty(Exchange.FILE_NAME, String.class);
          Exception cause = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
          String errorMessage = "Error while processing json file-,%s,%s".formatted(
              originalFileName,
              cause != null ? cause.getLocalizedMessage().replaceAll("[\\r\\n]", "") : "Unknown error"
          );
          String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS"));
          String errorFileName = "%s-%s-ERROR".formatted(originalFileName, timestamp);
          exchange.getIn().setBody(errorMessage);
          exchange.getIn().setHeader(Exchange.FILE_NAME, errorFileName);
        })
        .end()
        .to("sftp://{{${serviceName.toLowerCase()}.sftp.host}}:{{${serviceName.toLowerCase()}.sftp.port}}/outputdir/order/json"
            + "?username={{${serviceName.toLowerCase()}.sftp.username}}&password={{${serviceName.toLowerCase()}.sftp.password}}"
            + "&binary=true&strictHostKeyChecking=no");
    // @formatter:on

  }
}