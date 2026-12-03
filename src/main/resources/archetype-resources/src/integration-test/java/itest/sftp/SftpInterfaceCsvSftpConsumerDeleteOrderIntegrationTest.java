#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.sftp;

#if( $backendRestOperations.contains("DEO") || $backendSoapOperations.contains("DEO") || $backendGrpcOperations.contains("DEO"))
import static com.github.tomakehurst.wiremock.client.WireMock.deleteRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathTemplate;
#end
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import ${package}.itest.DeleteOrderIntegrationTest;
import ${package}.utils.testdata.DeleteOrderDomainTestDataProducer.RequestScenarios;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
#if($framework.equals("QUARKUS"))
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import ${package}.itest.IntegrationTestProfile;
#end

/**
 * Integration test for File interface Csv File Consumer for DeleteOrder operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class SftpInterfaceCsvSftpConsumerDeleteOrderIntegrationTest extends DeleteOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class SftpInterfaceCsvSftpConsumerDeleteOrderIntegrationTest extends DeleteOrderIntegrationTest {
#end

  static final String DELETEORDER_BASE_CSV_PATH_API = BASE_PATH_API + "csv/deleteorder/%s";

  Exchange exchange;

  private final int interfaceRetryCount = 1;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testSftpCsvDeleteOrderEvent").to(
        "sftp://localhost:22/inputdir/?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no");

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
#if($interfaceSftpDetails.contains("CSVJ"))
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_1, "ONLINE", "1", "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_2, "ONLINE", "2", "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_3, "ONLINE", "3", "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_4, "ONLINE", "4", "avro")
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderSuccessParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String salesChannel, String orderId,
      String payloadFormat) throws Exception {

    setupDeleteOrderSuccessScenario(fileName);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateDeleteOrderSuccessScenario(fileName, orderId, salesChannel);

    });

  }

#set( $first = true )

  private static Stream<Arguments> deleteOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceSftpDetails.contains("CSVJ"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "avro")
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("deleteOrderBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String payloadFormat) throws Exception {

    setupDeleteOrderBadRequestFromTheInterfaceScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateBadRequestFromTheInterfaceScenario();

    });

  }


#if($backendRestOperations.contains("DEO"))
    #set( $first = true )

  private static Stream<Arguments> deleteOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        #if($interfaceSftpDetails.contains("CSVJ"))
      arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "json"),
          arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "json"),
          arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ),
#end
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "xml"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "xml"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ),
#end
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "proto"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "proto"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ),
#end
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "avro"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "avro"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "avro")
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String salesChannel, String orderId,
      String payloadFormat) throws Exception {

    setupDeleteOrderErrorFromTheRestBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateErrorFromTheRestBackendScenario(orderId, salesChannel, interfaceRetryCount);

    });

  }
#end


#if($backendSoapOperations.contains("DEO"))
#set( $first = true )

  private static Stream<Arguments> deleteOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceSftpDetails.contains("CSVJ"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "json"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "xml"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "proto"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "avro"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "avro")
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
      String payloadFormat) throws Exception {

    setupDeleteOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, salesChannel, interfaceRetryCount);

    });

  }
#end

#if($backendGrpcOperations.contains("DEO"))
#set( $first = true )

  private static Stream<Arguments> deleteOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceSftpDetails.contains("CSVJ"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "json"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "json"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "xml"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "xml"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "proto"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "proto"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "avro"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "avro"),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "avro")
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("deleteOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String salesChannel, String orderId,
      String payloadFormat) throws Exception {

    setupDeleteOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateErrorFromTheGrpcBackendScenario(fileName, orderId, salesChannel, interfaceRetryCount);

    });

  }
#end

/*
  @Test
  @Order(5)
  void given_ValidOrder_When_DeleteOrderRouteCalledWithMultiRows_And_AllBackendsSuccessful_Then_ResultIsSuccess() throws Exception {

#if( $backends.contains("SQL") || $backends.contains("JPA") || $backends.contains("CASSANDRA") || $backends.contains("MONGODB") || $backends.contains("AWSDYNAMODB"))
      // we need to reset all persistent data for this test since there will be many rows in one csv file
      resetBeforeAll();
#end

    setupDeleteOrderSuccessScenario();

    callTestRoute("order-deleteorder-events-request", "");

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateDeleteOrderSuccessScenario();

    });

  }
*/


  protected void setupDeleteOrderSuccessScenario() throws Exception {

    resetAllMockedEndpoints();


    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("DEO"))
    captureDeleteOrderRest.expectedMessageCount(28);
#end

#if($backendSoapOperations.contains("DEO"))
    captureDeleteOrderSoap.expectedMessageCount(20);
#end

#if($backendSqlOperations.contains("DEO"))
    captureDeleteOrderSql.expectedMessageCount(20);
#end

#if($backendJpaOperations.contains("DEO"))
    captureDeleteOrderJpa.expectedMessageCount(4);
#end

#if($backendAmqpOperations.contains("DEO"))
    captureDeleteOrderAmqp.expectedMessageCount(4);
    verifyDeleteOrderAmqp.expectedMessageCount(4);
#end

#if($backendJmsOperations.contains("DEO"))
    captureDeleteOrderJms.expectedMessageCount(4);
    verifyDeleteOrderJms.expectedMessageCount(4);
#end

#if($backendFileOperations.contains("DEO"))
    captureDeleteOrderFile.expectedMessageCount(4);
    verifyDeleteOrderFile.expectedMessageCount(4);
#end
  }

  protected void validateDeleteOrderSuccessScenario() throws Exception {

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("DEO"))
    captureDeleteOrderRest.assertIsSatisfied();
    wireMock.verify(40, deleteRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}")));
#end

#if($backendSoapOperations.contains("DEO"))
    captureDeleteOrderSoap.assertIsSatisfied();
    wireMock.verify(28, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendSqlOperations.contains("DEO"))
    captureDeleteOrderSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("DEO"))
    captureDeleteOrderJpa.assertIsSatisfied();
#end

#if($backendAmqpOperations.contains("DEO"))
    captureDeleteOrderAmqp.assertIsSatisfied();
    verifyDeleteOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("DEO"))
    captureDeleteOrderJms.assertIsSatisfied();
    verifyDeleteOrderJms.assertIsSatisfied();
#end

#if($backendFileOperations.contains("DEO"))
    captureDeleteOrderFile.assertIsSatisfied();
    verifyDeleteOrderFile.assertIsSatisfied();
#end
  }


  private Exchange callTestRoute(String fileName, String payloadFormat) throws Exception {

    Map<String, Object> headers = new HashMap<>();
    headers.put(Exchange.FILE_NAME, String.format("csv/%s.csv", fileName));

    exchange.getIn().setHeaders(headers);

    String requestFile = String.format("%s/%s.csv", DELETEORDER_BASE_CSV_PATH_API.formatted(payloadFormat), fileName);

    if(payloadFormat.isEmpty()){
      requestFile = String.format("%s%s.csv", DELETEORDER_BASE_CSV_PATH_API.formatted(payloadFormat), fileName);
    }

    setBody(exchange, "csv", requestFile);

    return fluentProducerTemplate
        .to("direct:testSftpCsvDeleteOrderEvent")
        .withExchange(exchange)
        .send();
  }



}
