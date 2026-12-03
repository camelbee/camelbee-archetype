#parse("/__dbvendor_variables.vm")
#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.awsdynamodb;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import ${package}.itest.ReplaceOrderIntegrationTest;
import ${package}.model.api.awsdynamodb.OrderEventAwsDynamoDb;
import ${package}.utils.testdata.ReplaceOrderDomainTestDataProducer.RequestScenarios;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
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
 * Integration test for DynamoDB interface ReplaceOrder operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class AwsDynamoDbInterfaceReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class AwsDynamoDbInterfaceReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
#end

  Exchange exchange;

  /*
   */
  private final int interfaceRetryCount = 1;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testDynamodbReplaceOrder")
      .process(e -> {
          OrderEventAwsDynamoDb event = e.getIn().getBody(OrderEventAwsDynamoDb.class);
          java.util.Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue> item = new java.util.HashMap<>();
          item.put("id", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder().s(java.util.UUID.randomUUID().toString()).build());
          item.put("eventType", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder().s(event.getEventType() != null ? event.getEventType() : "").build());
          item.put("status", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder().s(event.getStatus() != null ? event.getStatus() : "").build());
          item.put("contentType", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder().s(event.getContentType() != null ? event.getContentType() : "").build());
          if (event.getPayload() != null) {
              item.put("payload", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder().b(software.amazon.awssdk.core.SdkBytes.fromByteArray(event.getPayload())).build());
          }
          item.put("transactionId", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder().s(event.getTransactionId() != null ? event.getTransactionId() : "").build());
          e.getIn().setHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.ITEM, item);
          e.getIn().setBody(null);
      })
      .to("aws2-ddb:{{${serviceName.toLowerCase()}.awsdynamodb.order-events-table}}?operation=PutItem");

    modelContext.addRouteDefinition(routeDefinition);

#if( $framework.equals("QUARKUS"))
      // The timer-based DynamoDB consumer route stops firing during CamelQuarkusTestSupport lifecycle.
      // Unlike native Camel polling consumers (e.g. cql://, mongodb:), the timer component's scheduling
      // thread does not survive the test context initialization. Restarting the route resets the timer
      // so it resumes periodic polling and picks up READY events inserted by the test.
      camelContext.getRouteController().stopRoute("awsDynamoDbConsumerRoute");
    camelContext.getRouteController().startRoute("awsDynamoDbConsumerRoute");
#end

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
#if($interfaceAwsDynamoDbDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "1", "json",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(2), "2", "xml",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(3), "3", "proto",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(4), "4", "avro",  TXID_FOR_SUCCESS)
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderSuccessParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String orderId,
      String payloadFormat, String transactionId) throws Exception {

    setupReplaceOrderSuccessScenario(fileName);

    callTestRoute(fileName, payloadFormat, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateReplaceOrderSuccessScenario(fileName, orderId);

    });
  }

#set( $first = true )

  private static Stream<Arguments> replaceOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceAwsDynamoDbDetails.contains("JSON"))
        arguments("replaceorder-interface-invaliddate-error-400-request", "5", "json",  TXID_FOR_SUCCESS),
        arguments("replaceorder-interface-invalidjsonbody-error-400-request", "5", "json",  TXID_FOR_SUCCESS),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "json",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("XML")) #if( !$first ),
#end
        arguments("replaceorder-interface-invalidxmlbody-error-400-request", "5", "xml",  TXID_FOR_SUCCESS),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "xml",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "proto",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "avro",  TXID_FOR_SUCCESS)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String orderId,
      String payloadFormat, String transactionId) throws Exception {

    setupReplaceOrderBadRequestFromTheInterfaceScenario(fileName, interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateBadRequestFromTheInterfaceScenario(fileName, orderId);

    });

  }



#if($backendRestOperations.contains("REO"))
    #set( $first = true )

  private static Stream<Arguments> replaceOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        #if($interfaceAwsDynamoDbDetails.contains("JSON"))
      arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "json",  TXID_FOR_REST_400_ERROR),
          arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "json",  TXID_FOR_REST_404_ERROR),
          arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "json",  TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("XML")) #if( !$first ),
#end
    arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "xml",  TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "xml",  TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "xml",  TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("PROTO")) #if( !$first ),
#end
    arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "proto",  TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "proto",  TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "proto",  TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("AVRO")) #if( !$first ),
#end
    arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "avro",  TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "avro",  TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "avro",  TXID_FOR_REST_500_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String orderId,
      String payloadFormat, String transactionId) throws Exception {

    setupReplaceOrderErrorFromTheRestBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateErrorFromTheRestBackendScenario(fileName, orderId, interfaceRetryCount);

    });

  }
#end

#if($backendSoapOperations.contains("REO"))
#set( $first = true )

  private static Stream<Arguments> replaceOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceAwsDynamoDbDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "json",  TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6",  "json",  TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6",  "xml",  TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6",  "xml",  TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6",  "proto",  TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6",  "proto",  TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6",  "avro",  TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6",  "avro",  TXID_FOR_SOAP_SERVER_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String orderId,
      String payloadFormat, String transactionId) throws Exception {

    setupReplaceOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, interfaceRetryCount);

    });

  }
#end

#if($backendGrpcOperations.contains("REO"))
#set( $first = true )

  private static Stream<Arguments> replaceOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceAwsDynamoDbDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "json",  TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "json",  TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "json",  TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "xml",  TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "xml",  TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "xml",  TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "proto",  TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "proto",  TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "proto",  TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "avro",  TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "avro",  TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "avro",  TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String orderId,
      String payloadFormat, String transactionId) throws Exception {

    setupReplaceOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateErrorFromTheGrpcBackendScenario(fileName, orderId, interfaceRetryCount);

    });

  }
#end


  private Exchange callTestRoute(String fileName, String payloadFormat, String transactionId) throws Exception {
    Map<String, Object> headers = new HashMap<>();
    exchange.getIn().setHeaders(headers);

    String requestFile = REPLACEORDER_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);

    byte[] orderPayload = readResourceBinary(requestFile);

    OrderEventAwsDynamoDb orderEventDynamodb = new OrderEventAwsDynamoDb(null, "replaceOrder", "READY", null, payloadFormat, orderPayload, null, transactionId);
    exchange.getIn().setBody(orderEventDynamodb);
    return fluentProducerTemplate.to("direct:testDynamodbReplaceOrder").withExchange(exchange).send();
  }


}
