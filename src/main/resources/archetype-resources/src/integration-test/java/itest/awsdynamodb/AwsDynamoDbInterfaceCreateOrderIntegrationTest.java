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

import ${package}.itest.CreateOrderIntegrationTest;
import ${package}.model.api.awsdynamodb.OrderEventAwsDynamoDb;
import ${package}.utils.testdata.CreateOrderDomainTestDataProducer.RequestScenarios;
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
 * Integration test for DynamoDB interface CreateOrder operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class AwsDynamoDbInterfaceCreateOrderIntegrationTest extends CreateOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class AwsDynamoDbInterfaceCreateOrderIntegrationTest extends CreateOrderIntegrationTest {
#end

  Exchange exchange;

  /*
   */
  private final int interfaceRetryCount = 1;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testDynamodbCreateOrder")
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

#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO"))
      wireMock.resetRequests();
#end

  }

#set( $first = true )

  private static Stream<Arguments> createOrderSuccessParameters() {
    return Stream.of(
#if($interfaceAwsDynamoDbDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDER_SUCCESS, "json",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDER_SUCCESS, "xml",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDER_SUCCESS, "proto",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("AVRO")) #if( !$first ),
#end
       arguments(RequestScenarios.CREATE_ORDER_SUCCESS, "avro",  TXID_FOR_SUCCESS)
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderSuccessParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String payloadFormat,
      String transactionId) throws Exception {

    setupCreateOrderSuccessScenario(fileName);

    callTestRoute(fileName, payloadFormat, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateCreateOrderSuccessScenario(fileName);

    });

  }

#set( $first = true )

  private static Stream<Arguments> createOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceAwsDynamoDbDetails.contains("JSON"))
        arguments("createorder-interface-invaliddate-error-400-request", "json",  TXID_FOR_SUCCESS),
        arguments("createorder-interface-invalidjsonbody-error-400-request", "json",  TXID_FOR_SUCCESS),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_NO_ITEMS , "json",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("XML")) #if( !$first ),
#end
        arguments("createorder-interface-invalidxmlbody-error-400-request", "xml",  TXID_FOR_SUCCESS),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_NO_ITEMS , "xml",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDER_ERROR_NO_ITEMS , "proto",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDER_ERROR_NO_ITEMS , "avro",  TXID_FOR_SUCCESS)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrderBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String payloadFormat,
      String transactionId) throws Exception {

    setupCreateOrderBadRequestFromTheInterfaceScenario(fileName, interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateBadRequestFromTheInterfaceScenario();

    });

  }


#if($backendRestOperations.contains("CRO"))
    #set( $first = true )

  private static Stream<Arguments> createOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        #if($interfaceAwsDynamoDbDetails.contains("JSON"))
      arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_400, "json",  TXID_FOR_REST_400_ERROR),
          arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_404, "json",  TXID_FOR_REST_404_ERROR),
          arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_500, "json",  TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("XML")) #if( !$first ),
#end
    arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_400, "xml",  TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_404, "xml",  TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_500, "xml",  TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("PROTO")) #if( !$first ),
#end
    arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_400, "proto",  TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_404, "proto",  TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_500, "proto",  TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("AVRO")) #if( !$first ),
#end
    arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_400, "avro",  TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_404, "avro",  TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_500, "avro",  TXID_FOR_REST_500_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String payloadFormat,
      String transactionId) throws Exception {

    setupCreateOrderErrorFromTheRestBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat, transactionId);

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
#if($interfaceAwsDynamoDbDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "json",  TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_SERVER_ERROR, "json",  TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "xml",  TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_SERVER_ERROR, "xml",  TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "proto",  TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_SERVER_ERROR, "proto",  TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "avro",  TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_SERVER_ERROR, "avro",  TXID_FOR_SOAP_SERVER_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String payloadFormat,
      String transactionId) throws Exception {

    setupCreateOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat, transactionId);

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
#if($interfaceAwsDynamoDbDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "json",  TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_NOTFOUND, "json",  TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INTERNAL, "json",  TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "xml",  TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_NOTFOUND, "xml",  TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INTERNAL, "xml",  TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "proto",  TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_NOTFOUND, "proto",  TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INTERNAL, "proto",  TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAwsDynamoDbDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "avro",  TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_NOTFOUND, "avro",  TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INTERNAL, "avro",  TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String payloadFormat,
      String transactionId) throws Exception {

    setupCreateOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateErrorFromTheGrpcBackendScenario(fileName, interfaceRetryCount);
    });

  }
#end


  private Exchange callTestRoute(String fileName, String payloadFormat, String transactionId) throws Exception {
    Map<String, Object> headers = new HashMap<>();
    exchange.getIn().setHeaders(headers);

    String requestFile = CREATEORDER_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);

    byte[] orderPayload = readResourceBinary(requestFile);

    OrderEventAwsDynamoDb orderEventDynamodb = new OrderEventAwsDynamoDb(null, "createOrder", "READY", null, payloadFormat, orderPayload, null, transactionId);
    exchange.getIn().setBody(orderEventDynamodb);
    return fluentProducerTemplate.to("direct:testDynamodbCreateOrder").withExchange(exchange).send();

  }

}
