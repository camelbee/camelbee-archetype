#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.amqp;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.apache.camel.Exchange.CONTENT_TYPE;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import ${package}.itest.DeleteOrderIntegrationTest;
import ${package}.utils.testdata.DeleteOrderDomainTestDataProducer.RequestScenarios;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.apache.camel.Exchange;
import org.apache.camel.builder.ExchangeBuilder;
import org.apache.camel.component.jms.JmsConstants;
import org.apache.camel.model.ModelCamelContext;
import org.apache.camel.model.RouteDefinition;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
#if($framework.equals("QUARKUS"))
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import ${package}.itest.IntegrationTestProfile;
#end

/**
 * Integration test for FILE interface DeleteOrder operation.
 */
#if( $framework.equals("SPRINGBOOT"))
class AmqpInterfaceDeleteOrderIntegrationTest extends DeleteOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class AmqpInterfaceDeleteOrderIntegrationTest extends DeleteOrderIntegrationTest {
#end

  Exchange exchange;

  /*
   * AMQP northbound queues are configured for 5 redelivery attempts in testcontainers
   * (configured in ./src/integration-test/resources/docker/qpid/default.json).
   * During testing, verify that messages are processed exactly 5 times when errors occur,
   * as the AMQP consumer will attempt redelivery this many times.
   */
  private final int interfaceRetryCount = 5;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testAmqpDeleteOrder").toD(
        "amqp:queue:{{${serviceName.toLowerCase()}.northbound-deleteorder-queue}}-${header.Content-Type}?disableReplyTo=true");

    modelContext.addRouteDefinition(routeDefinition);

    super.setup();
  }

  @BeforeEach
  public void setupEndpoints() throws Exception {
    exchange = ExchangeBuilder.anExchange(camelContext).build();

#if( $backendRestOperations.contains("DEO") || $backendSoapOperations.contains("DEO") || $backendGrpcOperations.contains("DEO"))
      wireMock.resetRequests();
#end

  }

  #set( $first = true )

  private static Stream<Arguments> deleteOrderSuccessParameters() {
    return Stream.of(
#if($interfaceAmqpDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_1, "ONLINE", "1", "json", "Text", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_2, "ONLINE", "2", "xml", "Text", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_3, "ONLINE", "3", "proto", "Bytes", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_4, "ONLINE", "4", "avro", "Bytes", TXID_FOR_SUCCESS)
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderSuccessParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String salesChannel, String orderId,
      String payloadFormat, String amqpMessageType, String transactionId) throws Exception {

    setupDeleteOrderSuccessScenario(fileName);

    callTestRoute(fileName, payloadFormat, amqpMessageType, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateDeleteOrderSuccessScenario(fileName, orderId, salesChannel);

    });

  }

#set( $first = true )

  private static Stream<Arguments> deleteOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceAmqpDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "json", "Text", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "xml", "Text", TXID_FOR_SUCCESS)
 #set( $first = false )
#end
#if($interfaceAmqpDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "proto", "Bytes", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "avro", "Bytes", TXID_FOR_SUCCESS)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("deleteOrderBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String payloadFormat,
      String amqpMessageType, String transactionId) throws Exception {

    setupDeleteOrderBadRequestFromTheInterfaceScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, amqpMessageType, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateBadRequestFromTheInterfaceScenario();

    });

  }


#if($backendRestOperations.contains("DEO"))
    #set( $first = true )

  private static Stream<Arguments> deleteOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        #if($interfaceAmqpDetails.contains("JSON"))
      arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "json", "Text", TXID_FOR_REST_400_ERROR),
          arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "json", "Text", TXID_FOR_REST_404_ERROR),
          arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "json", "Text", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("XML")) #if( !$first ),
#end
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "xml", "Text", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "xml", "Text", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "xml", "Text", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("PROTO")) #if( !$first ),
#end
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "proto", "Bytes", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "proto", "Bytes", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "proto", "Bytes", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("AVRO")) #if( !$first ),
#end
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "avro", "Bytes", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "avro", "Bytes", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "avro", "Bytes", TXID_FOR_REST_500_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String salesChannel, String orderId,
      String payloadFormat, String amqpMessageType, String transactionId) throws Exception {

    setupDeleteOrderErrorFromTheRestBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, amqpMessageType, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateErrorFromTheRestBackendScenario(orderId, salesChannel, interfaceRetryCount);

    });

  }
#end

#if($backendSoapOperations.contains("DEO"))
#set( $first = true )

  private static Stream<Arguments> deleteOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceAmqpDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "json", "Text", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "json", "Text", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "xml", "Text", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "xml", "Text", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "proto", "Bytes", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "proto", "Bytes", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "avro", "Bytes", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "avro", "Bytes", TXID_FOR_SOAP_SERVER_ERROR)
 #end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("deleteOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String salesChannel,
      String orderId,
      String payloadFormat, String amqpMessageType, String transactionId) throws Exception {

    setupDeleteOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, amqpMessageType, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, salesChannel, interfaceRetryCount);

    });

  }
#end


#if($backendGrpcOperations.contains("DEO"))
#set( $first = true )

  private static Stream<Arguments> deleteOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceAmqpDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "json", "Text", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "json", "Text", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "json", "Text", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "xml", "Text", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "xml", "Text", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "xml", "Text", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "proto", "Bytes", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "proto", "Bytes", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "proto", "Bytes", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "avro", "Bytes", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "avro", "Bytes", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "avro", "Bytes", TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("deleteOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String salesChannel, String orderId,
      String payloadFormat, String amqpMessageType, String transactionId) throws Exception {

    setupDeleteOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, amqpMessageType, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateErrorFromTheGrpcBackendScenario(fileName, orderId, salesChannel, interfaceRetryCount);

    });

  }
#end

  private Exchange callTestRoute(String fileName, String payloadFormat, String amqpMessageType, String transactionId) throws Exception {
    Map<String, Object> headers = new HashMap<>();
    headers.put(JmsConstants.JMS_MESSAGE_TYPE, amqpMessageType);
    headers.put(CONTENT_TYPE, payloadFormat);
    headers.put("transactionId", transactionId);

    exchange.getIn().setHeaders(headers);

    String requestFile = DELETEORDER_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);

    setBody(exchange, payloadFormat, requestFile);

    return fluentProducerTemplate
        .to("direct:testAmqpDeleteOrder")
        .withExchange(exchange)
        .send();
  }
}
