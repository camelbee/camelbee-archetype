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

import ${package}.itest.CreateOrderIntegrationTest;
import ${package}.utils.testdata.CreateOrderDomainTestDataProducer.RequestScenarios;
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
 * Integration test for Amqp interface CreateOrder operation.
 */
#if( $framework.equals("SPRINGBOOT"))
class AmqpInterfaceCreateOrderIntegrationTest extends CreateOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class AmqpInterfaceCreateOrderIntegrationTest extends CreateOrderIntegrationTest {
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
    routeDefinition.from("direct:testAmqpCreateOrder").toD(
        "amqp:queue:{{${serviceName.toLowerCase()}.northbound-createorder-queue}}-${header.Content-Type}?disableReplyTo=true");

    modelContext.addRouteDefinition(routeDefinition);

    super.setup();
  }

  @BeforeEach
  public void setupEndpoints() throws Exception {
    exchange = ExchangeBuilder.anExchange(camelContext).build();

#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO"))
    wireMock.resetRequests();
#end

  }

#set( $first = true )

  private static Stream<Arguments> createOrderSuccessParameters() {
    return Stream.of(
#if($interfaceAmqpDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDER_SUCCESS, "json", "Text", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDER_SUCCESS, "xml", "Text", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDER_SUCCESS, "proto", "Bytes", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("AVRO")) #if( !$first ), 
#end
       arguments(RequestScenarios.CREATE_ORDER_SUCCESS, "avro", "Bytes", TXID_FOR_SUCCESS)
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderSuccessParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String payloadFormat,
      String amqpMessageType, String transactionId) throws Exception {

    setupCreateOrderSuccessScenario(fileName);

    callTestRoute(fileName, payloadFormat, amqpMessageType, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateCreateOrderSuccessScenario(fileName);

    });

  }

#set( $first = true )

  private static Stream<Arguments> createOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceAmqpDetails.contains("JSON"))
        arguments("createorder-interface-invaliddate-error-400-request", "json", "Text", TXID_FOR_SUCCESS),
        arguments("createorder-interface-invalidjsonbody-error-400-request", "json", "Text", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_NO_ITEMS , "json", "Text", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("XML")) #if( !$first ), 
#end
        arguments("createorder-interface-invalidxmlbody-error-400-request", "xml", "Text", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_NO_ITEMS , "xml", "Text", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDER_ERROR_NO_ITEMS , "proto", "Bytes", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDER_ERROR_NO_ITEMS , "avro", "Bytes", TXID_FOR_SUCCESS)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrderBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String payloadFormat,
      String amqpMessageType, String transactionId) throws Exception {

    setupCreateOrderBadRequestFromTheInterfaceScenario(fileName, interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, amqpMessageType, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateBadRequestFromTheInterfaceScenario();

    });

  }



#if($backendRestOperations.contains("CRO"))
    #set( $first = true )

  private static Stream<Arguments> createOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        #if($interfaceAmqpDetails.contains("JSON"))
      arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_400, "json", "Text", TXID_FOR_REST_400_ERROR),
          arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_404, "json", "Text", TXID_FOR_REST_404_ERROR),
          arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_500, "json", "Text", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("XML")) #if( !$first ),
#end
    arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_400, "xml", "Text", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_404, "xml", "Text", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_500, "xml", "Text", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("PROTO")) #if( !$first ),
#end
    arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_400, "proto", "Bytes", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_404, "proto", "Bytes", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_500, "proto", "Bytes", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("AVRO")) #if( !$first ),
#end
    arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_400, "avro", "Bytes", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_404, "avro", "Bytes", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_500, "avro", "Bytes", TXID_FOR_REST_500_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String payloadFormat,
      String amqpMessageType, String transactionId) throws Exception {

    setupCreateOrderErrorFromTheRestBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, amqpMessageType, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateErrorFromTheRestBackendScenario(fileName, interfaceRetryCount);
    });

  }
#end


#if($backendSoapOperations.contains("CRO"))
#set( $first = true )

  private static Stream<Arguments> createOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceAmqpDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "json", "Text", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_SERVER_ERROR, "json", "Text", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "xml", "Text", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_SERVER_ERROR, "xml", "Text", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "proto", "Bytes", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_SERVER_ERROR, "proto", "Bytes", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "avro", "Bytes", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_SERVER_ERROR, "avro", "Bytes", TXID_FOR_SOAP_SERVER_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String payloadFormat,
      String amqpMessageType, String transactionId) throws Exception {

    setupCreateOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, amqpMessageType, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateSoapFaultFromTheSoapBackendScenario(fileName, interfaceRetryCount);

    });

  }
#end

#if($backendGrpcOperations.contains("CRO"))
#set( $first = true )

  private static Stream<Arguments> createOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceAmqpDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "json", "Text", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_NOTFOUND, "json", "Text", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INTERNAL, "json", "Text", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "xml", "Text", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_NOTFOUND, "xml", "Text", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INTERNAL, "xml", "Text", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "proto", "Bytes", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_NOTFOUND, "proto", "Bytes", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INTERNAL, "proto", "Bytes", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "avro", "Bytes", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_NOTFOUND, "avro", "Bytes", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INTERNAL, "avro", "Bytes", TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String payloadFormat,
      String amqpMessageType, String transactionId) throws Exception {

    setupCreateOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, amqpMessageType, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateErrorFromTheGrpcBackendScenario(fileName, interfaceRetryCount);
    });

  }
#end


  private Exchange callTestRoute(String fileName, String payloadFormat, String amqpMessageType, String transactionId) throws Exception {
    Map<String, Object> headers = new HashMap<>();
    headers.put(JmsConstants.JMS_MESSAGE_TYPE, amqpMessageType);
    headers.put(CONTENT_TYPE, payloadFormat);
    headers.put("transactionId", transactionId);

    exchange.getIn().setHeaders(headers);

    String requestFile = CREATEORDER_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);

    setBody(exchange, payloadFormat, requestFile);

    return fluentProducerTemplate
        .to("direct:testAmqpCreateOrder")
        .withExchange(exchange)
        .send();
  }

}
