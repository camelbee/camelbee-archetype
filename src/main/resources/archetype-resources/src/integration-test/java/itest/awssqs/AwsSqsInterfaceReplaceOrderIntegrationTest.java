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
import ${package}.itest.ReplaceOrderIntegrationTest;
import ${package}.utils.testdata.ReplaceOrderDomainTestDataProducer.RequestScenarios;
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
 * Integration test for AWS SQS interface ReplaceOrder operation.
 */
#if( $framework.equals("SPRINGBOOT"))
class AwsSqsInterfaceReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class AwsSqsInterfaceReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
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
    routeDefinition.from("direct:testAwsSqsReplaceOrder").toD(
        "aws2-sqs://{{${serviceName.toLowerCase()}.northbound-replaceorder-queue}}-${header.Content-Type}");

    modelContext.addRouteDefinition(routeDefinition);

    super.setup();
  }

  @BeforeEach
  public void setupEndpoints() throws Exception {
    exchange = ExchangeBuilder.anExchange(camelContext).build();

#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendGrpcOperations.contains("REO"))
      wireMock.resetRequests();
#end

  }

#set( $first = true )

  private static Stream<Arguments> replaceOrderSuccessParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "1", "json", TXID_FOR_SUCCESS, true)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(2), "2", "xml", TXID_FOR_SUCCESS, true)
#set( $first = false )
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderSuccessParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String orderId,
      String payloadFormat, String transactionId, boolean setTransactionId) throws Exception {

    setupReplaceOrderSuccessScenario(fileName);

    callTestRoute(fileName, payloadFormat, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {

      validateReplaceOrderSuccessScenario(fileName, orderId);

    });
  }

#set( $first = true )

  private static Stream<Arguments> replaceOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments("replaceorder-interface-invaliddate-error-400-request", "5", "json", TXID_FOR_SUCCESS, false),
        arguments("replaceorder-interface-invalidjsonbody-error-400-request", "5", "json", TXID_FOR_SUCCESS, false),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "json", TXID_FOR_SUCCESS, true)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments("replaceorder-interface-invalidxmlbody-error-400-request", "5", "xml", TXID_FOR_SUCCESS, false),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "xml", TXID_FOR_SUCCESS, true)
#set( $first = false )
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String orderId,
      String payloadFormat, String transactionId, boolean setTransactionId) throws Exception {

    setupReplaceOrderBadRequestFromTheInterfaceScenario(fileName, interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {

      validateBadRequestFromTheInterfaceScenario(fileName, orderId);

    });

  }



#if($backendRestOperations.contains("REO"))
    #set( $first = true )

  private static Stream<Arguments> replaceOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        #if($interfaceAwssqsDetails.contains("JSON"))
      arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "json", TXID_FOR_REST_400_ERROR, true),
          arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "json", TXID_FOR_REST_404_ERROR, true),
          arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "json", TXID_FOR_REST_500_ERROR, true)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
    arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "xml", TXID_FOR_REST_400_ERROR, true),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "xml", TXID_FOR_REST_404_ERROR, true),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "xml", TXID_FOR_REST_500_ERROR, true)
#set( $first = false )
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String orderId,
      String payloadFormat, String transactionId, boolean setTransactionId) throws Exception {

    setupReplaceOrderErrorFromTheRestBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {

      validateErrorFromTheRestBackendScenario(fileName, orderId, interfaceRetryCount);

    });

  }
#end


#if($backendSoapOperations.contains("REO"))
#set( $first = true )

  private static Stream<Arguments> replaceOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "json", TXID_FOR_SOAP_CLIENT_ERROR, true),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6",  "json", TXID_FOR_SOAP_SERVER_ERROR, true)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6",  "xml", TXID_FOR_SOAP_CLIENT_ERROR, true),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6",  "xml", TXID_FOR_SOAP_SERVER_ERROR, true)
#set( $first = false )
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName,  String orderId,
      String payloadFormat, String transactionId, boolean setTransactionId) throws Exception {

    setupReplaceOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {

      validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, interfaceRetryCount);

    });

  }
#end


#if($backendGrpcOperations.contains("REO"))
#set( $first = true )

  private static Stream<Arguments> replaceOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "json", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR, true),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "json", TXID_FOR_GRPC_NOTFOUND_ERROR, true),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "json", TXID_FOR_GRPC_INTERNAL_ERROR, true)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "xml", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR, true),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "xml", TXID_FOR_GRPC_NOTFOUND_ERROR, true),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "xml", TXID_FOR_GRPC_INTERNAL_ERROR, true)
#set( $first = false )
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String orderId,
      String payloadFormat, String transactionId, boolean setTransactionId) throws Exception {

    setupReplaceOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, true);

    callTestRoute(fileName, payloadFormat, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {

      validateErrorFromTheGrpcBackendScenario(fileName, orderId, interfaceRetryCount);

    });

  }
#end


  private Exchange callTestRoute(String fileName, String payloadFormat, String transactionId, boolean setTransactionId) throws Exception {
    Map<String, Object> headers = new HashMap<>();
    headers.put(CONTENT_TYPE, payloadFormat);

    exchange.getIn().setHeaders(headers);

#if($interfaceAwssqsDetails.contains("JSON"))
    if ("json".equals(payloadFormat)) {
      String requestFile = BASE_PATH_API + "json/orderevents/replaceorder/" + fileName + ".json";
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
      String requestFile = BASE_PATH_API + "xml/orderevents/replaceorder/" + fileName + ".xml";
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
        .to("direct:testAwsSqsReplaceOrder")
        .withExchange(exchange)
        .send();
  }
}
