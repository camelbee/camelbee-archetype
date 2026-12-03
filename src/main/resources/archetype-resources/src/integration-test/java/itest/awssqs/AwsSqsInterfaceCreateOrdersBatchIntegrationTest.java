#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.awssqs;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.apache.camel.Exchange.CONTENT_TYPE;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

#if($interfaceAwssqsDetails.contains("JSON"))
import com.fasterxml.jackson.core.type.TypeReference;
import ${package}.model.api.json.OrderEvent;
import ${package}.utils.JsonSerDe;
#end
#if($interfaceAwssqsDetails.contains("XML"))
import ${package}.utils.XmlSerDe;
#end
import ${package}.itest.CreateOrdersBatchIntegrationTest;
import ${package}.utils.testdata.CreateOrdersBatchDomainTestDataProducer.RequestScenarios;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.apache.camel.Exchange;
import org.apache.camel.builder.ExchangeBuilder;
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
 * Integration test for AWS SQS interface CreateOrdersBatch operation.
 */
#if( $framework.equals("SPRINGBOOT"))
class AwsSqsInterfaceCreateOrdersBatchIntegrationTest extends CreateOrdersBatchIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class AwsSqsInterfaceCreateOrdersBatchIntegrationTest extends CreateOrdersBatchIntegrationTest {
#end

  Exchange exchange;

  /*
   * AWS SQS handles message redelivery at the infrastructure level via visibility timeout and
   * dead-letter queues (redrive policy with maxReceiveCount=2, VisibilityTimeout=2s).
   */
  private final int interfaceRetryCount = 2;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testAwsSqsCreateOrdersBatch").toD(
        "aws2-sqs://{{${serviceName.toLowerCase()}.northbound-createordersbatch-queue}}-${header.Content-Type}");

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

  private static Stream<Arguments> createOrdersBatchSuccessParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "json", TXID_FOR_SUCCESS, true)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "xml", TXID_FOR_SUCCESS, true)
#set( $first = false )
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchSuccessParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String payloadFormat,
      String transactionId, boolean setTransactionId) throws Exception {

    setupCreateOrdersBatchSuccessScenario();

    callTestRoute(fileName, payloadFormat, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {

      validateCreateOrdersBatchSuccessScenario();

    });

  }

#set( $first = true )

  private static Stream<Arguments> createOrdersBatchBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments("createordersbatch-interface-invaliddate-error-400-request", "json", TXID_FOR_SUCCESS, false),
        arguments("createordersbatch-interface-invalidjsonbody-error-400-request", "json", TXID_FOR_SUCCESS, false),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "json", TXID_FOR_SUCCESS, true),
        arguments("createordersbatch-interface-noorders-error-400-request", "json", TXID_FOR_SUCCESS, true)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments("createordersbatch-interface-invalidxmlbody-400-request", "xml", TXID_FOR_SUCCESS, false),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "xml", TXID_FOR_SUCCESS, true)
#set( $first = false )
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrdersBatchBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String payloadFormat,
      String transactionId, boolean setTransactionId) throws Exception {

    setupCreateOrdersBatchBadRequestFromTheInterfaceScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {

      validateCreateOrdersBatchBadRequestFromTheInterfaceScenario();

    });

  }


#if($backendRestOperations.contains("CRO"))
    #set( $first = true )

  private static Stream<Arguments> createOrdersBatchErrorFromTheRestBackendParameters() {
    return Stream.of(
        #if($interfaceAwssqsDetails.contains("JSON"))
      arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "json", TXID_FOR_REST_400_ERROR, true),
          arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "json", TXID_FOR_REST_404_ERROR, true),
          arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "json", TXID_FOR_REST_500_ERROR, true)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "xml", TXID_FOR_REST_400_ERROR, true),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "xml", TXID_FOR_REST_404_ERROR, true),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "xml", TXID_FOR_REST_500_ERROR, true)
#set( $first = false )
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String payloadFormat,
      String transactionId, boolean setTransactionId) throws Exception {

    setupCreateOrdersBatchErrorFromTheRestBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {

      validateCreateOrdersBatchErrorFromTheRestBackendScenario(interfaceRetryCount);

    });

  }
#end


#if($backendSoapOperations.contains("CRO"))
#set( $first = true )

  private static Stream<Arguments> createOrderBatchSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "json", TXID_FOR_SOAP_CLIENT_ERROR, true),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "json", TXID_FOR_SOAP_SERVER_ERROR, true)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "xml", TXID_FOR_SOAP_CLIENT_ERROR, true),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "xml", TXID_FOR_SOAP_SERVER_ERROR, true)
#set( $first = false )
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrderBatchSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String payloadFormat,
      String transactionId, boolean setTransactionId) throws Exception {

    setupCreateOrdersBatchSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {

      validateCreateOrdersBatchSoapFaultFromTheSoapBackendScenario(interfaceRetryCount);

    });

  }
#end


#if($backendGrpcOperations.contains("CRO"))
#set( $first = true )

  private static Stream<Arguments> createOrdersBatchErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "json", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR, true),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "json", TXID_FOR_GRPC_NOTFOUND_ERROR, true),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "json", TXID_FOR_GRPC_INTERNAL_ERROR, true)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "xml", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR, true),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "xml", TXID_FOR_GRPC_NOTFOUND_ERROR, true),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "xml", TXID_FOR_GRPC_INTERNAL_ERROR, true)
#set( $first = false )
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrdersBatchErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String payloadFormat,
      String transactionId, boolean setTransactionId) throws Exception {

    setupCreateOrdersBatchErrorFromTheGrpcBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {

      validateCreateOrdersBatchErrorFromTheGrpcBackendScenario(interfaceRetryCount);

    });

  }
#end


  private Exchange callTestRoute(String fileName, String payloadFormat, String transactionId, boolean setTransactionId) throws Exception {
    Map<String, Object> headers = new HashMap<>();
    headers.put(CONTENT_TYPE, payloadFormat);

    exchange.getIn().setHeaders(headers);

#if($interfaceAwssqsDetails.contains("JSON"))
    if ("json".equals(payloadFormat)) {
      String requestFile = BASE_PATH_API + "json/orderevents/createordersbatch/" + fileName + ".json";
      String requestBody = readResource(requestFile);

      if (setTransactionId) {
        JsonSerDe<${package}.model.api.json.OrderEvent> jsonSerDe = new JsonSerDe<>(new TypeReference<${package}.model.api.json.OrderEvent>() {});
        OrderEvent orderEvent = jsonSerDe.deserialize(requestBody);
        orderEvent.setTransactionId(UUID.fromString(transactionId));
        exchange.getIn().setBody(jsonSerDe.serialize(orderEvent));
      } else {
        exchange.getIn().setBody(requestBody);
      }
    }
#end
#if($interfaceAwssqsDetails.contains("XML"))
    if ("xml".equals(payloadFormat)) {
      String requestFile = BASE_PATH_API + "xml/orderevents/createordersbatch/" + fileName + ".xml";
      String requestBody = readResource(requestFile);

      if (setTransactionId) {
        XmlSerDe<${package}.model.api.xml.OrderEvent> xmlSerDe = new XmlSerDe<>(${package}.model.api.xml.OrderEvent.class);
        ${package}.model.api.xml.OrderEvent orderEvent = xmlSerDe.deserialize(requestBody);
        orderEvent.setTransactionId(UUID.fromString(transactionId).toString());
        exchange.getIn().setBody(xmlSerDe.serialize(orderEvent));
      } else {
        exchange.getIn().setBody(requestBody);
      }
    }
#end

    return fluentProducerTemplate
        .to("direct:testAwsSqsCreateOrdersBatch")
        .withExchange(exchange)
        .send();
  }

}