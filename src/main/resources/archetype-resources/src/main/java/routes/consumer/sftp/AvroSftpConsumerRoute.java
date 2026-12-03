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
import org.apache.camel.builder.RouteBuilder;
import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;
import ${package}.mapper.api.AvroOrderMapper;
import org.apache.camel.model.dataformat.AvroLibrary;
import ${package}.utils.ExchangeHelper;

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;

/**
 * Avro Ftp Listener Route.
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
public class AvroSftpConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
  final AvroOrderMapper avroOrderMapper;


  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(genericExceptionHandler.appErrorHandler());

    // CPD-OFF
    // @formatter:off
    from("sftp://{{${serviceName.toLowerCase()}.sftp.host}}:{{${serviceName.toLowerCase()}.sftp.port}}/inputdir/avro"
        + "?username={{${serviceName.toLowerCase()}.sftp.username}}&password={{${serviceName.toLowerCase()}.sftp.password}}"
        + "&binary=true&strictHostKeyChecking=no&delay={{${serviceName.toLowerCase()}.sftp.poll.period}}"
        + "&readLock=changed&move=.done&moveFailed=.error/${symbol_dollar}{file:name.noext}-${symbol_dollar}{date:now:yyyyMMddHHmmssSSS}")
        .routeId("avroSftpConsumerRoute")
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
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Orders.class)
        .process(e -> {
          e.getIn().setBody(avroOrderMapper.avroToDomainOrders(
              e.getIn().getBody(${package}.model.api.avro.Orders.class).getOrder()));
        })
        .to("direct:centralCreateOrdersBatch")
#end
#if($interfaceOperations.contains("CRO"))
        .when(e -> ExchangeHelper.fileNameStartsWith(e, "createorder"))
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Order.class)
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder")
#end
#if($interfaceOperations.contains("REO"))
        .when(e -> ExchangeHelper.fileNameStartsWith(e, "replaceorder"))
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Order.class)
          .process(e -> {
            var order = e.getIn().getBody(${package}.model.api.avro.Order.class);

            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId().toString());
            headers.put("salesChannel", order.getSalesChannel().toString());

          })
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralReplaceOrder")
#end
#if($interfaceOperations.contains("UPO"))
        .when(e -> ExchangeHelper.fileNameStartsWith(e, "updateorder"))
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Order.class)
          .process(e -> {
            var order = e.getIn().getBody(${package}.model.api.avro.Order.class);

            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId().toString());
            headers.put("salesChannel", order.getSalesChannel().toString());

          })
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralUpdateOrder")
#end
#if($interfaceOperations.contains("DEO"))
        .when(e -> ExchangeHelper.fileNameStartsWith(e, "deleteorder"))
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
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralDeleteOrder")
#end
        .otherwise()
        .throwException(new RuntimeException("Unknown event type from the filename of the avro file."))
        .end()
        .process(exchange -> {
          String originalFileName = exchange.getProperty(Exchange.FILE_NAME, String.class);
          String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS"));

          String successMessage = "Avro file processed successfully-%s".formatted(originalFileName);
          String newFileName = "%s-%s-SUCCESS".formatted(originalFileName, timestamp);

          exchange.getIn().setBody(successMessage);
          exchange.getIn().setHeader(Exchange.FILE_NAME, newFileName);
        })
        .endDoTry()
        .doCatch(Exception.class)
        .process(exchange -> {
          String originalFileName = exchange.getProperty(Exchange.FILE_NAME, String.class);
          Exception cause = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
          String errorMessage = "Error while processing avro file-,%s,%s".formatted(
              originalFileName,
              cause != null ? cause.getLocalizedMessage().replaceAll("[\\r\\n]", "") : "Unknown error"
          );
          String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS"));
          String errorFileName = "%s-%s-ERROR".formatted(originalFileName, timestamp);
          exchange.getIn().setBody(errorMessage);
          exchange.getIn().setHeader(Exchange.FILE_NAME, errorFileName);
        })
        .end()
        .to("sftp://{{${serviceName.toLowerCase()}.sftp.host}}:{{${serviceName.toLowerCase()}.sftp.port}}/outputdir/order/avro"
            + "?username={{${serviceName.toLowerCase()}.sftp.username}}&password={{${serviceName.toLowerCase()}.sftp.password}}"
            + "&binary=true&strictHostKeyChecking=no");
    // @formatter:on


  }
}
