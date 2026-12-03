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
import ${package}.itest.DeleteOrderIntegrationTest;
import ${package}.utils.testdata.DeleteOrderDomainTestDataProducer.RequestScenarios;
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
 * Integration test for AWS SQS interface DeleteOrder operation.
 */
#if( $framework.equals("SPRINGBOOT"))
class AwsSqsInterfaceDeleteOrderIntegrationTest extends DeleteOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class AwsSqsInterfaceDeleteOrderIntegrationTest extends DeleteOrderIntegrationTest {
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
    routeDefinition.from("direct:testAwsSqsDeleteOrder").toD(
        "aws2-sqs://{{${serviceName.toLowerCase()}.northbound-deleteorder-queue}}-${header.Content-Type}");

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
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_1, "ONLINE", "1", "json", TXID_FOR_SUCCESS, true)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_2, "ONLINE", "2", "xml", TXID_FOR_SUCCESS, true)
#set( $first = false )
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderSuccessParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String salesChannel, String orderId,
      String payloadFormat, String transactionId, boolean setTransactionId) throws Exception {

    setupDeleteOrderSuccessScenario(fileName);

    callTestRoute(fileName, payloadFormat, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {

      validateDeleteOrderSuccessScenario(fileName, orderId, salesChannel);

    });

  }

#set( $first = true )

  private static Stream<Arguments> deleteOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "json", TXID_FOR_SUCCESS, true)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "xml", TXID_FOR_SUCCESS, true)
 #set( $first = false )
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("deleteOrderBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String payloadFormat,
      String transactionId, boolean setTransactionId) throws Exception {

    setupDeleteOrderBadRequestFromTheInterfaceScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {

      validateBadRequestFromTheInterfaceScenario();

    });

  }


#if($backendRestOperations.contains("DEO"))
    #set( $first = true )

  private static Stream<Arguments> deleteOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        #if($interfaceAwssqsDetails.contains("JSON"))
      arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "json", TXID_FOR_REST_400_ERROR, true),
          arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "json", TXID_FOR_REST_404_ERROR, true),
          arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "json", TXID_FOR_REST_500_ERROR, true)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "xml", TXID_FOR_REST_400_ERROR, true),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "xml", TXID_FOR_REST_404_ERROR, true),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "xml", TXID_FOR_REST_500_ERROR, true)
#set( $first = false )
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String salesChannel, String orderId,
      String payloadFormat, String transactionId, boolean setTransactionId) throws Exception {

    setupDeleteOrderErrorFromTheRestBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {

      validateErrorFromTheRestBackendScenario(orderId, salesChannel, interfaceRetryCount);

    });

  }
#end

#if($backendSoapOperations.contains("DEO"))
#set( $first = true )

  private static Stream<Arguments> deleteOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "json", TXID_FOR_SOAP_CLIENT_ERROR, true),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "json", TXID_FOR_SOAP_SERVER_ERROR, true)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "xml", TXID_FOR_SOAP_CLIENT_ERROR, true),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "xml", TXID_FOR_SOAP_SERVER_ERROR, true)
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
      String payloadFormat, String transactionId, boolean setTransactionId) throws Exception {

    setupDeleteOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {

      validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, salesChannel, interfaceRetryCount);

    });

  }
#end


#if($backendGrpcOperations.contains("DEO"))
#set( $first = true )

  private static Stream<Arguments> deleteOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "json", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR, true),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "json", TXID_FOR_GRPC_NOTFOUND_ERROR, true),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "json", TXID_FOR_GRPC_INTERNAL_ERROR, true)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "xml", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR, true),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "xml", TXID_FOR_GRPC_NOTFOUND_ERROR, true),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "xml", TXID_FOR_GRPC_INTERNAL_ERROR, true)
#set( $first = false )
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("deleteOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String salesChannel, String orderId,
      String payloadFormat, String transactionId, boolean setTransactionId) throws Exception {

    setupDeleteOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {

      validateErrorFromTheGrpcBackendScenario(fileName, orderId, salesChannel, interfaceRetryCount);

    });

  }
#end

  private Exchange callTestRoute(String fileName, String payloadFormat, String transactionId, boolean setTransactionId) throws Exception {
    Map<String, Object> headers = new HashMap<>();
    headers.put(CONTENT_TYPE, payloadFormat);

    exchange.getIn().setHeaders(headers);

#if($interfaceAwssqsDetails.contains("JSON"))
    if ("json".equals(payloadFormat)) {
      String requestFile = BASE_PATH_API + "json/orderevents/deleteorder/" + fileName + ".json";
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
      String requestFile = BASE_PATH_API + "xml/orderevents/deleteorder/" + fileName + ".xml";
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
        .to("direct:testAwsSqsDeleteOrder")
        .withExchange(exchange)
        .send();
  }
}
