#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.sftp;

#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendGrpcOperations.contains("REO"))
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.putRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathTemplate;
#end
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import ${package}.itest.ReplaceOrderIntegrationTest;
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
 * Integration test for File interface Csv File Consumer for ReplaceOrder operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class SftpInterfaceCsvSftpConsumerReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class SftpInterfaceCsvSftpConsumerReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
#end

  static final String REPLACEORDER_BASE_CSV_PATH_API = BASE_PATH_API + "csv/replaceorder/%s";

  Exchange exchange;

  private final int interfaceRetryCount = 1;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testSftpCsvReplaceOrderEvent").to(
        "sftp://localhost:22/inputdir/?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no");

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
#if($interfaceSftpDetails.contains("CSVJ"))
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "1", "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(2), "2", "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(3), "3", "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(4), "4", "avro")
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderSuccessParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String orderId,
      String payloadFormat) throws Exception {

    setupReplaceOrderSuccessScenario(fileName);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateReplaceOrderSuccessScenario(fileName, orderId);

    });
  }

#set( $first = true )

  private static Stream<Arguments> replaceOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceSftpDetails.contains("CSVJ"))
        arguments("replaceorder-interface-invaliddate-error-400-request", "5", "json"),
        arguments("replaceorder-interface-invalidjsonbody-error-400-request", "5", "json"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ), 
#end
        arguments("replaceorder-interface-invalidxmlbody-error-400-request", "5", "xml"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "avro")
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String orderId,
      String payloadFormat) throws Exception {

    setupReplaceOrderBadRequestFromTheInterfaceScenario(fileName, interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateBadRequestFromTheInterfaceScenario(fileName, orderId);

    });

  }



#if($backendRestOperations.contains("REO"))
    #set( $first = true )

  private static Stream<Arguments> replaceOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        #if($interfaceSftpDetails.contains("CSVJ"))
      arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "json"),
          arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "json"),
          arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ),
#end
    arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "xml"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "xml"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ),
#end
    arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "proto"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "proto"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ),
#end
    arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "avro"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "avro"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "avro")
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String orderId,
      String payloadFormat) throws Exception {

    setupReplaceOrderErrorFromTheRestBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateErrorFromTheRestBackendScenario(fileName, orderId, interfaceRetryCount);

    });

  }
#end


#if($backendSoapOperations.contains("REO"))
#set( $first = true )

  private static Stream<Arguments> replaceOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceSftpDetails.contains("CSVJ"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "json"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "xml"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "proto"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "avro"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "avro")
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String orderId,
      String payloadFormat) throws Exception {

    setupReplaceOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, interfaceRetryCount);

    });

  }
#end

#if($backendGrpcOperations.contains("REO"))
#set( $first = true )

  private static Stream<Arguments> replaceOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceSftpDetails.contains("CSVJ"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "json"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "json"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "xml"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "xml"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "proto"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "proto"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "avro"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "avro"),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "avro")
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String orderId,
      String payloadFormat) throws Exception {

    setupReplaceOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateErrorFromTheGrpcBackendScenario(fileName, orderId, interfaceRetryCount);

    });

  }
#end

/*
  @Test
  @Order(7)
  void given_ValidOrder_When_ReplaceOrderRouteCalledWithMultiRows_And_AllBackendsSuccessful_Then_ResultIsSuccess() throws Exception {

#if( $backends.contains("SQL") || $backends.contains("JPA") || $backends.contains("CASSANDRA") || $backends.contains("MONGODB") || $backends.contains("AWSDYNAMODB"))
      // we need to reset all persistent data for this test since there will be many rows in one csv file
      resetBeforeAll();
#end

    setupReplaceOrderSuccessScenario();

    callTestRoute("order-replaceorder-events-request", "");

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateReplaceOrderSuccessScenario();

    });
  }
*/

  protected void setupReplaceOrderSuccessScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("REO"))
    captureReplaceOrderRest.expectedMessageCount(36);
#end

#if($backendSoapOperations.contains("REO"))
  captureReplaceOrderSoap.expectedMessageCount(28);
#end

#if($backendSqlOperations.contains("REO"))
    captureReplaceOrderSql.expectedMessageCount(24);
#end

#if($backendJpaOperations.contains("REO"))
    captureReplaceOrderJpa.expectedMessageCount(20);
#end

#if($backendAmqpOperations.contains("REO"))
    captureReplaceOrderAmqp.expectedMessageCount(20);
    verifyReplaceOrderAmqp.expectedMessageCount(20);
#end

#if($backendJmsOperations.contains("REO"))
    captureReplaceOrderJms.expectedMessageCount(20);
    verifyReplaceOrderJms.expectedMessageCount(20);
#end

#if($backendFileOperations.contains("REO"))
    captureReplaceOrderFile.expectedMessageCount(20);
    verifyReplaceOrderFile.expectedMessageCount(20);
#end
  }

  protected void validateReplaceOrderSuccessScenario() throws Exception {

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("REO"))
    captureReplaceOrderRest.assertIsSatisfied();
    wireMock.verify(48, putRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}")));
#end

#if($backendSoapOperations.contains("REO"))
    captureReplaceOrderSoap.assertIsSatisfied();
    wireMock.verify(36, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendSqlOperations.contains("REO"))
    captureReplaceOrderSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("REO"))
    captureReplaceOrderJpa.assertIsSatisfied();
#end

#if($backendAmqpOperations.contains("REO"))
    captureReplaceOrderAmqp.assertIsSatisfied();
    verifyReplaceOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("REO"))
    captureReplaceOrderJms.assertIsSatisfied();
    verifyReplaceOrderJms.assertIsSatisfied();
#end

#if($backendFileOperations.contains("REO"))
    captureReplaceOrderFile.assertIsSatisfied();
    verifyReplaceOrderFile.assertIsSatisfied();
#end

  }


  private Exchange callTestRoute(String fileName, String payloadFormat) throws Exception {

    Map<String, Object> headers = new HashMap<>();
    headers.put(Exchange.FILE_NAME, String.format("csv/%s.csv", fileName));

    exchange.getIn().setHeaders(headers);

    String requestFile = String.format("%s/%s.csv", REPLACEORDER_BASE_CSV_PATH_API.formatted(payloadFormat), fileName);

    if(payloadFormat.isEmpty()){
      requestFile = String.format("%s%s.csv", REPLACEORDER_BASE_CSV_PATH_API.formatted(payloadFormat), fileName);
    }

    setBody(exchange, "csv", requestFile);

    return fluentProducerTemplate
        .to("direct:testSftpCsvReplaceOrderEvent")
        .withExchange(exchange)
        .send();
  }

}
