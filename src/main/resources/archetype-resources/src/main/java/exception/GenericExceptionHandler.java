#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "REST")
#set($interfaceRestDetails = "#getInterfaceDetails($interface)")
package ${package}.exception;

import static ${package}.constants.Constants.ORIGINAL_ACCEPT_CONTENT_TYPE;
#if($interfaceRestDetails.contains("JSON"))
import static ${package}.constants.Constants.APPLICATION_JSON;
#end
#if($interfaceRestDetails.contains("XML"))
import static ${package}.constants.Constants.APPLICATION_XML;
#end
#if($interfaceRestDetails.contains("PROTO"))
import static ${package}.constants.Constants.APPLICATION_PROTOBUF;
#end
#if($interfaceRestDetails.contains("AVRO"))
import static ${package}.constants.Constants.APPLICATION_AVRO;
#end

import org.apache.camel.builder.DeadLetterChannelBuilder;
import org.apache.camel.builder.RouteBuilder;


#if($interfaceRestDetails.contains("PROTO"))

#end
#if($interfaceRestDetails.contains("AVRO"))
import org.apache.camel.model.dataformat.AvroLibrary;
#end

#if($interfaces.contains("JMS") || $interfaces.contains("AMQP") || $interfaces.contains("AWSSQS") || $interfaces.contains("REST") || $interfaces.contains("MCP"))
import org.apache.camel.Exchange;
#end
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#if(($interfaces.contains("REST") || $interfaces.contains("MCP")) && $framework.equals("QUARKUS"))
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.camel.component.jackson.JacksonDataFormat;
#end
#end
import lombok.RequiredArgsConstructor;


/**
 * Global Error Handler.
 *
 * @author camelbee
 */
#if( $framework.equals("SPRINGBOOT"))
@Component
#elseif( $framework.equals("QUARKUS"))
@ApplicationScoped
#end
@RequiredArgsConstructor
@SuppressWarnings("PMD.TooManyStaticImports")
public class GenericExceptionHandler extends RouteBuilder {


  final GlobalErrorProcessor globalErrorProcessor;

#if(($interfaces.contains("REST") || $interfaces.contains("MCP")) && $framework.equals("QUARKUS"))
    final ObjectMapper mapper;
#end


  /**
   * The creates a new deadletter channel builder.
   */

#if( $framework.equals("SPRINGBOOT"))
  @Bean
#end
  public DeadLetterChannelBuilder appErrorHandler() {
    var deadLetterChannelBuilder = new DeadLetterChannelBuilder();
    deadLetterChannelBuilder.setDeadLetterUri("direct:error");
    deadLetterChannelBuilder.logHandled(false);
    deadLetterChannelBuilder.useOriginalMessage();
    return deadLetterChannelBuilder;
  }

#if($interfaces.contains("AWSSQS"))
  /**
   * Error handling for non-transacted messaging consumers (AWS SQS) where redelivery
   * depends on the exchange staying failed at unit-of-work completion.
   *
   * <p>SQS redelivery relies on exchange.isFailed() (exception != null) at unit-of-work
   * completion: aws2-sqs deletes the message only on onComplete. The shared DeadLetterChannel
   * marks the error handled and, on SpringBoot, does not restore the exception for a
   * rollback-only exchange, so the message gets acked and never redelivered. A non-handling
   * onException keeps the exception on the exchange (isFailed()=true -> processRollback ->
   * no delete -> SQS redelivers via the visibility timeout until maxReceiveCount -> DLQ),
   * while still routing through direct:error for error formatting/logging. The error handler
   * must stay a redelivery-capable handler (NOT noErrorHandler) or onException is never
   * consulted.
   *
   * @param routeBuilder the consumer route builder to configure
   */
  public void configureRedeliveryErrorHandler(RouteBuilder routeBuilder) {
    routeBuilder.errorHandler(appErrorHandler());
    routeBuilder.onException(Exception.class)
        .handled(false)
        .to("direct:error");
  }
#end

  /**
   * Configure global error route.
   *
   * @throws Exception can be thrown during configuration
   */
  @Override
  public void configure() throws Exception {

#if(($interfaces.contains("REST") || $interfaces.contains("MCP")) && $framework.equals("QUARKUS"))
    JacksonDataFormat dataFormat = new JacksonDataFormat();
    dataFormat.setObjectMapper(mapper);
#end

      from("direct:error").routeId("errorHandlerRoute")
          .process(globalErrorProcessor)
#if($interfaces.contains("JMS") || $interfaces.contains("AMQP") || $interfaces.contains("AWSSQS") || $interfaces.contains("REST") || $interfaces.contains("MCP"))
          .choice()
#if($interfaces.contains("JMS") || $interfaces.contains("AMQP") || $interfaces.contains("AWSSQS"))
          .when(this::shouldMarkRollbackOnly)
            .markRollbackOnly()
#end
#if($interfaces.contains("REST"))
          .when(this::needsErrorMarshalRest)
          .to("direct:marshalErrorRest")
#end
#if($interfaces.contains("MCP"))
          .when(this::needsErrorMarshalMcp)
          #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
          #if( $framework.equals("SPRINGBOOT")).endChoice()#end
#end
        .end()
#end;



#if($interfaces.contains("REST"))
      from("direct:marshalErrorRest")
        // marshal response regarding the Content-Type
        .choice()
#if($interfaceRestDetails.contains("JSON"))
        .when(header(ORIGINAL_ACCEPT_CONTENT_TYPE).contains(APPLICATION_JSON))
        .convertBodyTo(${package}.model.api.json.Error.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)
#end
        .endChoice()
#end
#if($interfaceRestDetails.contains("XML"))
        .when(header(ORIGINAL_ACCEPT_CONTENT_TYPE).contains(APPLICATION_XML))
        .convertBodyTo(${package}.model.api.xml.Error.class)
        .marshal().jaxb()
        .endChoice()
#end
#if($interfaceRestDetails.contains("PROTO"))
        .when(header(ORIGINAL_ACCEPT_CONTENT_TYPE).contains(APPLICATION_PROTOBUF))
        .convertBodyTo(${package}.model.api.proto.Error.class)
        .marshal().protobuf()
        .endChoice()
#end
#if($interfaceRestDetails.contains("AVRO"))
        .when(header(ORIGINAL_ACCEPT_CONTENT_TYPE).contains(APPLICATION_AVRO))
        .convertBodyTo(${package}.model.api.avro.Error.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
        .endChoice()
#end;
#end

  }

#if($interfaces.contains("JMS") || $interfaces.contains("AMQP") || $interfaces.contains("AWSSQS"))
  /**
   * Determines whether the transaction should be marked for rollback
   * based on the originating endpoint.
   *
   * @param exchange The Camel exchange
   * @return true if the transaction should be rolled back, false otherwise
   */
  private boolean shouldMarkRollbackOnly(Exchange exchange) {
    String fromEndpoint = exchange.getFromEndpoint().toString();
    // Add your specific endpoint conditions here
    return fromEndpoint.startsWith("amqp:") || fromEndpoint.startsWith("jms:") || fromEndpoint.startsWith("aws2-sqs:");
  }
#end

#if($interfaces.contains("REST"))
  /**
   * Determines whether the response needs JSON formatting
   * based on the originating endpoint.
   *
   * @param exchange The Camel exchange
   * @return true if JSON formatting is needed, false otherwise
   */
  private boolean needsErrorMarshalRest(Exchange exchange) {
    String fromEndpoint = exchange.getFromEndpoint().toString();
    // Add your specific endpoint conditions here
    return fromEndpoint.startsWith("platform-http:///camelbee-service");
  }
#end

#if($interfaces.contains("MCP"))
  /**
   * Determines whether the response needs JSON formatting
   * based on the originating endpoint.
   *
   * @param exchange The Camel exchange
   * @return true if JSON formatting is needed, false otherwise
   */
  private boolean needsErrorMarshalMcp(Exchange exchange) {
    String fromEndpoint = exchange.getFromEndpoint().toString();
    // Add your specific endpoint conditions here
    return fromEndpoint.contains("camelbee-mcp/rpc");
  }
#end

}
