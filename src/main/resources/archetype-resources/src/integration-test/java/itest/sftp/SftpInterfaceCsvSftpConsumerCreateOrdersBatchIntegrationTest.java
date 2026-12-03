#parse("/__dbvendor_variables.vm")
#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.sftp;

#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO"))
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
#end
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import ${package}.itest.CreateOrdersBatchIntegrationTest;
#if($backendJpaOperations.contains("CRO"))
import ${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase;
#end
import ${package}.utils.testdata.CreateOrdersBatchDomainTestDataProducer.RequestScenarios;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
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
 * Integration test for File interface Csv File Consumer for CreateOrderBatch operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class SftpInterfaceCsvSftpConsumerCreateOrdersBatchIntegrationTest extends CreateOrdersBatchIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
  @QuarkusTest
  @TestProfile(IntegrationTestProfile.class)
  public class SftpInterfaceCsvSftpConsumerCreateOrdersBatchIntegrationTest extends CreateOrdersBatchIntegrationTest {
#end

  static final String CREATEORDERSBATCH_BASE_CSV_PATH_API = BASE_PATH_API + "csv/createordersbatch/%s";

  Exchange exchange;

  private final int interfaceRetryCount = 1;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testSftpCsvCreateOrdersBatchEvent").to(
        "sftp://localhost:22/inputdir/?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no");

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
#if($interfaceSftpDetails.contains("CSVJ"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "avro")
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchSuccessParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String payloadFormat) throws Exception {

    setupCreateOrdersBatchSuccessScenario();

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateCreateOrdersBatchSuccessScenario();

    });

  }

#set( $first = true )

  private static Stream<Arguments> createOrdersBatchBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceSftpDetails.contains("CSVJ"))
        arguments("createordersbatch-interface-invaliddate-error-400-request", "json"),
        arguments("createordersbatch-interface-invalidjsonbody-400-request", "json"),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "json"),
        arguments("createordersbatch-interface-noorders-error-400-request", "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ), 
#end
        arguments("createordersbatch-interface-invalidxmlbody-400-request", "xml"),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "avro")
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrdersBatchBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String payloadFormat) throws Exception {

    setupCreateOrdersBatchBadRequestFromTheInterfaceScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateCreateOrdersBatchBadRequestFromTheInterfaceScenario();

    });

  }

  #if($backendRestOperations.contains("CRO"))
      #set( $first = true )

    private static Stream<Arguments> createOrdersBatchErrorFromTheRestBackendParameters() {
      return Stream.of(
          #if($interfaceSftpDetails.contains("CSVJ"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "json"),
            arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "json"),
            arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ),
#end
      arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "xml"),
          arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "xml"),
          arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ),
#end
      arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "proto"),
          arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "proto"),
          arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ),
#end
      arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "avro"),
          arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "avro"),
          arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "avro")
#end
    );
    }

## Increment the counter
#set($counter = $counter + 1)
    @ParameterizedTest
    @Order(${counter})
    @MethodSource("createOrdersBatchErrorFromTheRestBackendParameters")
    void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String payloadFormat) throws Exception {

      setupCreateOrdersBatchErrorFromTheRestBackendScenario(interfaceRetryCount, false);

      callTestRoute(fileName, payloadFormat);

      // wait till the route is processed.
      await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

        validateCreateOrdersBatchErrorFromTheRestBackendScenario(interfaceRetryCount);

      });

    }
#end

#if($backendSoapOperations.contains("CRO"))
#set( $first = true )

  private static Stream<Arguments> createOrderBatchSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceSftpDetails.contains("CSVJ"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "json"),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "xml"),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "proto"),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "avro"),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "avro")
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrderBatchSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String payloadFormat) throws Exception {

    setupCreateOrdersBatchSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateCreateOrdersBatchSoapFaultFromTheSoapBackendScenario(interfaceRetryCount);

    });

  }
#end

#if($backendGrpcOperations.contains("CRO"))
#set( $first = true )

  private static Stream<Arguments> createOrdersBatchErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceSftpDetails.contains("CSVJ"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "json"),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "json"),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "json")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVX")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "xml"),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "xml"),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "xml")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVP")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "proto"),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "proto"),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "proto")
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("CSVA")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "avro"),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "avro"),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "avro")
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrdersBatchErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String payloadFormat) throws Exception {

    setupCreateOrdersBatchErrorFromTheGrpcBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateCreateOrdersBatchErrorFromTheGrpcBackendScenario(interfaceRetryCount);

    });

  }
#end

/*
  @Test
  @Order(7)
  void given_ValidOrder_When_CreateOrdersBatchOrderRouteCalledWithMultiRows_And_AllBackendsSuccessful_Then_ResultIsSuccess() throws Exception {

#if( $backends.contains("SQL") || $backends.contains("JPA") || $backends.contains("CASSANDRA") || $backends.contains("MONGODB") || $backends.contains("AWSDYNAMODB"))
      // we need to reset all persistent data for this test since there will be many rows in one csv file
      resetBeforeAll();
#end

    setupCreateOrderSuccessScenario();

    callTestRoute("order-createordersbatch-events-request", "");

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateCreateOrderSuccessScenario();

    });

  }
*/

  protected void setupCreateOrderSuccessScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("CRO"))
    captureCreateOrderRest.expectedMessageCount(28);
#end

#if($backendSoapOperations.contains("CRO"))
    captureCreateOrderSoap.expectedMessageCount(20);
#end

#if($backendSqlOperations.contains("CRO"))
    captureCreateOrderSql.expectedMessageCount(16);
#end

#if($backendJpaOperations.contains("CRO"))
    captureCreateOrderJpa.expectedMessageCount(12);
#end

#if($backendAmqpOperations.contains("CRO"))
    captureCreateOrderAmqp.expectedMessageCount(12);
    verifyCreateOrderAmqp.expectedMessageCount(12);
#end

#if($backendJmsOperations.contains("CRO"))
    captureCreateOrderJms.expectedMessageCount(12);
    verifyCreateOrderJms.expectedMessageCount(12);
#end

#if($backendFileOperations.contains("CRO"))
    captureCreateOrderFile.expectedMessageCount(12);
    verifyCreateOrderFile.expectedMessageCount(12);
#end
  }

  protected void validateCreateOrderSuccessScenario() throws Exception {

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("CRO"))
    captureCreateOrderRest.assertIsSatisfied();
    wireMock.verify(40, postRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end

#if($backendSoapOperations.contains("CRO"))
    captureCreateOrderSoap.assertIsSatisfied();
    wireMock.verify(28, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendSqlOperations.contains("CRO"))
    captureCreateOrderSql.assertIsSatisfied();

    var sqlResult = fluentProducerTemplate.to("direct:queryDatabaseSql")
        .withBody(
            "select * from CAMELBEE_PURCHASES_TABLE_SQL?outputType=SelectList&outputClass=${package}.model.infra.sql.Purchase")
        .request();

    assertThat((List) sqlResult).hasSize(32);

    var sqlItemsResult = fluentProducerTemplate.to("direct:queryDatabaseSql")
        .withBody(
            "select * from CAMELBEE_PURCHASEITEMS_TABLE_SQL?outputType=SelectList&outputClass=${package}.model.infra.sql.PurchaseItem")
        .request();

    assertThat((List) sqlItemsResult).hasSize(188);
#end

#if($backendJpaOperations.contains("CRO"))
    captureCreateOrderJpa.assertIsSatisfied();

    var jpaResult = fluentProducerTemplate.to("direct:queryDatabaseJpa")
        .withBody("select purchase from Purchase purchase")
        .request();

    assertThat((List) jpaResult).hasSize(24);

    assertThat(((List<Purchase>) jpaResult).get(0).getItems()).hasSize(5);
#end

#if($backendAmqpOperations.contains("CRO"))
    captureCreateOrderAmqp.assertIsSatisfied();
    verifyCreateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("CRO"))
    captureCreateOrderJms.assertIsSatisfied();
    verifyCreateOrderJms.assertIsSatisfied();
#end

#if($backendFileOperations.contains("CRO"))
    captureCreateOrderFile.assertIsSatisfied();
    verifyCreateOrderFile.assertIsSatisfied();
#end
  }

  private Exchange callTestRoute(String fileName, String payloadFormat) throws Exception {

    Map<String, Object> headers = new HashMap<>();
    headers.put(Exchange.FILE_NAME, String.format("csv/%s.csv", fileName));

    exchange.getIn().setHeaders(headers);

    String requestFile = String.format("%s/%s.csv", CREATEORDERSBATCH_BASE_CSV_PATH_API.formatted(payloadFormat), fileName);

    if(payloadFormat.isEmpty()){
      requestFile = String.format("%s%s.csv", CREATEORDERSBATCH_BASE_CSV_PATH_API.formatted(payloadFormat), fileName);
    }

    setBody(exchange, "csv", requestFile);

    return fluentProducerTemplate
        .to("direct:testSftpCsvCreateOrdersBatchEvent")
        .withExchange(exchange)
        .send();
  }

}
