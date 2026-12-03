#parse("/__dbvendor_variables.vm")
#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.mongodb;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import ${package}.itest.UpdateOrderIntegrationTest;
import ${package}.model.api.mongodb.OrderEventMongodb;
import ${package}.utils.testdata.UpdateOrderDomainTestDataProducer.RequestScenarios;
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
 * Integration test for Mongodb interface UpdateOrder operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class MongodbInterfaceUpdateOrderIntegrationTest extends UpdateOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class MongodbInterfaceUpdateOrderIntegrationTest extends UpdateOrderIntegrationTest {
#end

  Exchange exchange;

  /*
   * MongoDB consumer uses timer-based polling with at-most-once delivery semantics.
   * interfaceRetryCount=1 means no requeue on error.
   */
  private final int interfaceRetryCount = 1;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testMongodbUpdateOrder")
        .process(e -> {
            OrderEventMongodb event = e.getIn().getBody(OrderEventMongodb.class);
            org.bson.Document doc = new org.bson.Document()
                .append("eventType", event.getEventType())
                .append("status", event.getStatus())
                .append("contentType", event.getContentType())
                .append("payload", event.getPayload())
                .append("transactionId", event.getTransactionId());
            e.getIn().setBody(doc);
        })
        .to("mongodb:mongoClient?database={{${serviceName.toLowerCase()}.mongodb.database}}&collection={{${serviceName.toLowerCase()}.mongodb.events-collection}}&operation=insert");

    modelContext.addRouteDefinition(routeDefinition);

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
#if($interfaceMongodbDetails.contains("JSON"))
        arguments(RequestScenarios.UPDATE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "1", "json",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceMongodbDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.UPDATE_ORDER_SUCCESS_ID_FORMAT.formatted(2), "2", "xml",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceMongodbDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.UPDATE_ORDER_SUCCESS_ID_FORMAT.formatted(3), "3", "proto",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceMongodbDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.UPDATE_ORDER_SUCCESS_ID_FORMAT.formatted(4), "4", "avro",  TXID_FOR_SUCCESS)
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

    callTestRoute(fileName, payloadFormat, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateUpdateOrderSuccessScenario(fileName, orderId);

    });
  }

#set( $first = true )

  private static Stream<Arguments> updateOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceMongodbDetails.contains("JSON"))
        arguments("updateorder-interface-invaliddate-error-400-request", "5", "json",  TXID_FOR_SUCCESS),
        arguments("updateorder-interface-invalidjsonbody-error-400-request", "5", "json",  TXID_FOR_SUCCESS),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_NO_ITEMS, "5", "json",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceMongodbDetails.contains("XML")) #if( !$first ),
#end
        arguments("updateorder-interface-invalidxmlbody-error-400-request", "5", "xml",  TXID_FOR_SUCCESS),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_NO_ITEMS, "5", "xml",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceMongodbDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_NO_ITEMS, "5", "proto",  TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceMongodbDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_NO_ITEMS, "5", "avro",  TXID_FOR_SUCCESS)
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

    setupUpdateOrderBadRequestFromTheInterfaceScenario(fileName, interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      validateBadRequestFromTheInterfaceScenario(fileName, orderId);

    });

  }




#if($backendRestOperations.contains("UPO"))
    #set( $first = true )

  private static Stream<Arguments> updateOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        #if($interfaceMongodbDetails.contains("JSON"))
      arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_400, "7", "json",  TXID_FOR_REST_400_ERROR),
          arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_404, "7", "json",  TXID_FOR_REST_404_ERROR),
          arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_500, "7", "json",  TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceMongodbDetails.contains("XML")) #if( !$first ),
#end
    arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_400, "7", "xml",  TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_404, "7", "xml",  TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_500, "7", "xml",  TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceMongodbDetails.contains("PROTO")) #if( !$first ),
#end
    arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_400, "7", "proto",  TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_404, "7", "proto",  TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_500, "7", "proto",  TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceMongodbDetails.contains("AVRO")) #if( !$first ),
#end
    arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_400, "7", "avro",  TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_404, "7", "avro",  TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_500, "7", "avro",  TXID_FOR_REST_500_ERROR)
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

    setupUpdateOrderErrorFromTheRestBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat, transactionId);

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
#if($interfaceMongodbDetails.contains("JSON"))
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "json",  TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "json",  TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceMongodbDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "xml",  TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "xml",  TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceMongodbDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "proto",  TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "proto",  TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceMongodbDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "avro",  TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "avro",  TXID_FOR_SOAP_SERVER_ERROR)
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

    setupUpdateOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat, transactionId);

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
#if($interfaceMongodbDetails.contains("JSON"))
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "json",  TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_NOTFOUND, "7", "json",  TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INTERNAL, "7", "json",  TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceMongodbDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "xml",  TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_NOTFOUND, "7", "xml",  TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INTERNAL, "7", "xml",  TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceMongodbDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "proto",  TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_NOTFOUND, "7", "proto",  TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INTERNAL, "7", "proto",  TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceMongodbDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "avro",  TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_NOTFOUND, "7", "avro",  TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INTERNAL, "7", "avro",  TXID_FOR_GRPC_INTERNAL_ERROR)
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

    setupUpdateOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, false);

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

    String requestFile = UPDATEORDER_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);

    byte[] orderPayload = readResourceBinary(requestFile);

    OrderEventMongodb orderEventMongodb = new OrderEventMongodb(null, "updateOrder", "READY", null, payloadFormat, orderPayload, null, transactionId);
    exchange.getIn().setBody(orderEventMongodb);

    return fluentProducerTemplate
        .to("direct:testMongodbUpdateOrder")
        .withExchange(exchange)
        .send();
  }

}
