#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.kafka;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.apache.camel.Exchange.CONTENT_TYPE;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import ${package}.itest.UpdateOrderIntegrationTest;
import ${package}.utils.testdata.UpdateOrderDomainTestDataProducer.RequestScenarios;
import java.time.Duration;
import java.util.Arrays;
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
 * Integration test for Kafka interface UpdateOrder operation.
 */
#if( $framework.equals("SPRINGBOOT"))
class KafkaInterfaceUpdateOrderIntegrationTest extends UpdateOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class KafkaInterfaceUpdateOrderIntegrationTest extends UpdateOrderIntegrationTest {
#end

  Exchange exchange;

  /*
   * Unlike JMS, Kafka does not provide a built-in retry mechanism for message processing failures.
   * In JMS, failed messages can be redelivered automatically based on configuration.
   * With Kafka, retries must be handled manually using techniques like manual offset commits, retry topics, or dead-letter queues.
   * In this case, we are proceeding without a retry mechanism.
   */
  private final int interfaceRetryCount = 1;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinitionBinary = new RouteDefinition();
    routeDefinitionBinary.from("direct:testKafkaUpdateOrderBinary").toD(
        "kafka:{{${serviceName.toLowerCase()}.northbound-updateorder-topic}}-${header.Content-Type}?" +
            "valueSerializer=org.apache.kafka.common.serialization.ByteArraySerializer" +
            "&keySerializer=org.apache.kafka.common.serialization.ByteArraySerializer");

    var routeDefinitionDefault = new RouteDefinition();
    routeDefinitionDefault.from("direct:testKafkaUpdateOrderDefault").toD(
        "kafka:{{${serviceName.toLowerCase()}.northbound-updateorder-topic}}-${header.Content-Type}");

    modelContext.addRouteDefinitions(Arrays.asList(routeDefinitionBinary, routeDefinitionDefault));

#if($interfaceKafkaDetails.contains("SCHEMAREGISTRY") && $interfaceKafkaDetails.contains("AVRO"))
    var routeDefinitionAvroSR = new RouteDefinition();
    routeDefinitionAvroSR.from("direct:testKafkaUpdateOrderAvroSR").to(
        "kafka:{{${serviceName.toLowerCase()}.northbound-updateorder-topic}}-avro"
            + "?valueSerializer=io.apicurio.registry.serde.avro.AvroKafkaSerializer"
            + "&keySerializer=org.apache.kafka.common.serialization.StringSerializer");
    modelContext.addRouteDefinition(routeDefinitionAvroSR);
#end

    super.setup();
  }

  @BeforeEach
  public void setupEndpoints() throws Exception {
    exchange = ExchangeBuilder.anExchange(camelContext).build();

#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendGrpcOperations.contains("UPO"))
      wireMock.resetRequests();
#end

  }

#set( $first = true )

  private static Stream<Arguments> updateOrderSuccessParameters() {
    return Stream.of(
#if($interfaceKafkaDetails.contains("JSON"))
        arguments(RequestScenarios.UPDATE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "1", "json", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceKafkaDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_SUCCESS_ID_FORMAT.formatted(2), "2", "xml", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceKafkaDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_SUCCESS_ID_FORMAT.formatted(3), "3", "proto", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceKafkaDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_SUCCESS_ID_FORMAT.formatted(4), "4", "avro", TXID_FOR_SUCCESS)
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("updateOrderSuccessParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String orderId,
      String payloadFormat, String transactionId) throws Exception {

    setupUpdateOrderSuccessScenario(fileName);

    callTestRoute(fileName, payloadFormat,transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateUpdateOrderSuccessScenario(fileName, orderId);

    });
  }

#set( $first = true )

  private static Stream<Arguments> updateOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceKafkaDetails.contains("JSON"))
        arguments("updateorder-interface-invaliddate-error-400-request", "5", "json", TXID_FOR_SUCCESS),
        arguments("updateorder-interface-invalidjsonbody-error-400-request", "5", "json", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_NO_ITEMS, "5", "json", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceKafkaDetails.contains("XML")) #if( !$first ), 
#end
        arguments("updateorder-interface-invalidxmlbody-error-400-request", "5", "xml", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_NO_ITEMS, "5", "xml", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceKafkaDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_NO_ITEMS, "5", "proto", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceKafkaDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_NO_ITEMS, "5", "avro", TXID_FOR_SUCCESS)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("updateOrderBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String orderId,
      String payloadFormat, String transactionId) throws Exception {

    setupUpdateOrderBadRequestFromTheInterfaceScenario(fileName, interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat,transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateBadRequestFromTheInterfaceScenario(fileName, orderId);

    });

  }


#if($backendRestOperations.contains("UPO"))
    #set( $first = true )


  private static Stream<Arguments> updateOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        #if($interfaceKafkaDetails.contains("JSON"))
      arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_400, "7", "json", TXID_FOR_REST_400_ERROR),
          arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_404, "7", "json", TXID_FOR_REST_404_ERROR),
          arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_500, "7", "json", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceKafkaDetails.contains("XML")) #if( !$first ),
#end
    arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_400, "7", "xml", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_404, "7", "xml", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_500, "7", "xml", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceKafkaDetails.contains("PROTO")) #if( !$first ),
#end
    arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_400, "7", "proto", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_404, "7", "proto", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_500, "7", "proto", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceKafkaDetails.contains("AVRO")) #if( !$first ),
#end
    arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_400, "7", "avro", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_404, "7", "avro", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_500, "7", "avro", TXID_FOR_REST_500_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("updateOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String orderId,
      String payloadFormat, String transactionId) throws Exception {

    setupUpdateOrderErrorFromTheRestBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat,transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateErrorFromTheRestBackendScenario(fileName, orderId, interfaceRetryCount);

    });

  }
#end

#if($backendSoapOperations.contains("UPO"))
#set( $first = true )

  private static Stream<Arguments> updateOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceKafkaDetails.contains("JSON"))
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "json", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "json", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceKafkaDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "xml", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "xml", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceKafkaDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "proto", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "proto", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceKafkaDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "avro", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "avro", TXID_FOR_SOAP_SERVER_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("updateOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String orderId,
      String payloadFormat, String transactionId) throws Exception {

    setupUpdateOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat,transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, interfaceRetryCount);

    });

  }
#end

#if($backendGrpcOperations.contains("UPO"))
#set( $first = true )


  private static Stream<Arguments> updateOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceKafkaDetails.contains("JSON"))
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "json", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_NOTFOUND, "7", "json", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INTERNAL, "7", "json", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceKafkaDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "xml", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_NOTFOUND, "7", "xml", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INTERNAL, "7", "xml", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceKafkaDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "proto", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_NOTFOUND, "7", "proto", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INTERNAL, "7", "proto", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceKafkaDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "avro", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_NOTFOUND, "7", "avro", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INTERNAL, "7", "avro", TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("updateOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String orderId,
      String payloadFormat, String transactionId) throws Exception {

    setupUpdateOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat,transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateErrorFromTheGrpcBackendScenario(fileName, orderId, interfaceRetryCount);

    });

  }
#end

  private Exchange callTestRoute(String fileName, String payloadFormat, String transactionId) throws Exception {
    Map<String, Object> headers = new HashMap<>();
    headers.put(CONTENT_TYPE, payloadFormat);
    headers.put("transactionId", transactionId);

    exchange.getIn().setHeaders(headers);

    String requestFile = UPDATEORDER_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);

    String endpoint;
#if($interfaceKafkaDetails.contains("SCHEMAREGISTRY") && $interfaceKafkaDetails.contains("AVRO"))
    // SR via Apicurio covers Avro only in this archetype. JSON, XML and Proto
    // use the plain (non-SR) Camel paths.
    if ("avro".equalsIgnoreCase(payloadFormat)) {
      setBodyForKafkaSchemaRegistry(exchange, payloadFormat, requestFile, ${package}.model.api.avro.Order.class);
      endpoint = "direct:testKafkaUpdateOrderAvroSR";
    } else {
      setBody(exchange, payloadFormat, requestFile);
      endpoint = isBinaryFormat(payloadFormat) ? "direct:testKafkaUpdateOrderBinary" : "direct:testKafkaUpdateOrderDefault";
    }
#else
    setBody(exchange, payloadFormat, requestFile);
    endpoint = isBinaryFormat(payloadFormat) ? "direct:testKafkaUpdateOrderBinary" : "direct:testKafkaUpdateOrderDefault";
#end

    return fluentProducerTemplate
        .to(endpoint)
        .withExchange(exchange)
        .send();

  }
}
