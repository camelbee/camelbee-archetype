#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.sftp;

#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendGrpcOperations.contains("UPO"))
import static com.github.tomakehurst.wiremock.client.WireMock.patchRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathTemplate;
#end
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import ${package}.itest.UpdateOrderIntegrationTest;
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
 * Integration test for File interface Csv File Consumer for UpdateOrder operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class SftpInterfaceCsvSftpConsumerUpdateOrderIntegrationTest extends UpdateOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class SftpInterfaceCsvSftpConsumerUpdateOrderIntegrationTest extends UpdateOrderIntegrationTest {
#end

  static final String UPDATEORDER_BASE_CSV_PATH_API = BASE_PATH_API + "csv/updateorder/%s";

  Exchange exchange;

  private final int interfaceRetryCount = 1;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testSftpCsvUpdateOrderEvent").to(
        "sftp://localhost:22/inputdir/?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no");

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
#if($interfaceSftpDetails.contains("CSVJ"))
        arguments(RequestScenarios.UPDATE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "1", "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_SUCCESS_ID_FORMAT.formatted(2), "2", "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_SUCCESS_ID_FORMAT.formatted(3), "3", "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_SUCCESS_ID_FORMAT.formatted(4), "4", "avro")
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("updateOrderSuccessParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String orderId,
      String payloadFormat) throws Exception {

    setupUpdateOrderSuccessScenario(fileName);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateUpdateOrderSuccessScenario(fileName, orderId);

    });
  }

#set( $first = true )

  private static Stream<Arguments> updateOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceSftpDetails.contains("CSVJ"))
        arguments("updateorder-interface-invaliddate-error-400-request", "5", "json"),
        arguments("updateorder-interface-invalidjsonbody-error-400-request", "5", "json"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_NO_ITEMS, "5", "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ), 
#end
        arguments("updateorder-interface-invalidxmlbody-error-400-request", "5", "xml"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_NO_ITEMS, "5", "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_NO_ITEMS, "5", "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_NO_ITEMS, "5", "avro")
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("updateOrderBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String orderId,
      String payloadFormat) throws Exception {

    setupUpdateOrderBadRequestFromTheInterfaceScenario(fileName, interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateBadRequestFromTheInterfaceScenario(fileName, orderId);

    });

  }



#if($backendRestOperations.contains("UPO"))
    #set( $first = true )

  private static Stream<Arguments> updateOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        #if($interfaceSftpDetails.contains("CSVJ"))
      arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_400, "7", "json"),
          arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_404, "7", "json"),
          arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_500, "7", "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ),
#end
    arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_400, "7", "xml"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_404, "7", "xml"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_500, "7", "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ),
#end
    arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_400, "7", "proto"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_404, "7", "proto"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_500, "7", "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ),
#end
    arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_400, "7", "avro"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_404, "7", "avro"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_500, "7", "avro")
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("updateOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String orderId,
      String payloadFormat) throws Exception {

    setupUpdateOrderErrorFromTheRestBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateErrorFromTheRestBackendScenario(fileName, orderId, interfaceRetryCount);

    });

  }
#end

#if($backendSoapOperations.contains("UPO"))
#set( $first = true )

  private static Stream<Arguments> replaceOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceSftpDetails.contains("CSVJ"))
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "json"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "xml"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "proto"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "avro"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "avro")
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

    setupUpdateOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, interfaceRetryCount);

    });

  }
#end


#if($backendGrpcOperations.contains("UPO"))
#set( $first = true )

  private static Stream<Arguments> updateOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceSftpDetails.contains("CSVJ"))
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "json"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_NOTFOUND, "7", "json"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INTERNAL, "7", "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "xml"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_NOTFOUND, "7", "xml"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INTERNAL, "7", "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "proto"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_NOTFOUND, "7", "proto"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INTERNAL, "7", "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ), 
#end
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "avro"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_NOTFOUND, "7", "avro"),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INTERNAL, "7", "avro")
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("updateOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String orderId,
      String payloadFormat) throws Exception {

    setupUpdateOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, false);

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
  void given_ValidOrder_When_UpdateOrderRouteCalledWithMultiRows_And_AllBackendsSuccessful_Then_ResultIsSuccess() throws Exception {

#if( $backends.contains("SQL") || $backends.contains("JPA") || $backends.contains("CASSANDRA") || $backends.contains("MONGODB") || $backends.contains("AWSDYNAMODB"))
      // we need to reset all persistent data for this test since there will be many rows in one csv file
      resetBeforeAll();
#end

    setupUpdateOrderSuccessScenario();

    callTestRoute("order-updateorder-events-request", "");

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateUpdateOrderSuccessScenario();

    });
  }
*/

  protected void setupUpdateOrderSuccessScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("UPO"))
    captureUpdateOrderRest.expectedMessageCount(52);
#end

#if($backendSoapOperations.contains("UPO"))
    captureUpdateOrderSoap.expectedMessageCount(44);
#end

#if($backendSqlOperations.contains("UPO"))
    captureUpdateOrderSql.expectedMessageCount(40);
#end

#if($backendJpaOperations.contains("UPO"))
    captureUpdateOrderJpa.expectedMessageCount(20);
#end

#if($backendAmqpOperations.contains("UPO"))
    captureUpdateOrderAmqp.expectedMessageCount(20);
    verifyUpdateOrderAmqp.expectedMessageCount(20);
#end

#if($backendJmsOperations.contains("UPO"))
    captureUpdateOrderJms.expectedMessageCount(20);
    verifyUpdateOrderJms.expectedMessageCount(20);
#end

#if($backendFileOperations.contains("UPO"))
    captureUpdateOrderFile.expectedMessageCount(20);
    verifyUpdateOrderFile.expectedMessageCount(20);
#end

  }

  protected void validateUpdateOrderSuccessScenario() throws Exception {

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("UPO"))
    captureUpdateOrderRest.assertIsSatisfied();
    wireMock.verify(64, patchRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}")));
#end

#if($backendSoapOperations.contains("UPO"))
    captureUpdateOrderSoap.assertIsSatisfied();
    wireMock.verify(52, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendSqlOperations.contains("UPO"))
    captureUpdateOrderSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("UPO"))
    captureUpdateOrderJpa.assertIsSatisfied();
#end

#if($backendAmqpOperations.contains("UPO"))
    captureUpdateOrderAmqp.assertIsSatisfied();
    verifyUpdateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("UPO"))
    captureUpdateOrderJms.assertIsSatisfied();
    verifyUpdateOrderJms.assertIsSatisfied();
#end

#if($backendFileOperations.contains("UPO"))
    captureUpdateOrderFile.assertIsSatisfied();
    verifyUpdateOrderFile.assertIsSatisfied();
#end

  }


  private Exchange callTestRoute(String fileName, String payloadFormat) throws Exception {

    Map<String, Object> headers = new HashMap<>();
    headers.put(Exchange.FILE_NAME, String.format("csv/%s.csv", fileName));

    exchange.getIn().setHeaders(headers);

    String requestFile = String.format("%s/%s.csv", UPDATEORDER_BASE_CSV_PATH_API.formatted(payloadFormat), fileName);

    if(payloadFormat.isEmpty()){
      requestFile = String.format("%s%s.csv", UPDATEORDER_BASE_CSV_PATH_API.formatted(payloadFormat), fileName);
    }

    setBody(exchange, "csv", requestFile);

    return fluentProducerTemplate
        .to("direct:testSftpCsvUpdateOrderEvent")
        .withExchange(exchange)
        .send();
  }


}
