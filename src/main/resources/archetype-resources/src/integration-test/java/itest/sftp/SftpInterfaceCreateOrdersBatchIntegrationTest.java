#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.sftp;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import ${package}.itest.CreateOrdersBatchIntegrationTest;
import ${package}.utils.testdata.CreateOrdersBatchDomainTestDataProducer.RequestScenarios;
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
 * Integration test for Jpa interface CreateOrdersBatch operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class SftpInterfaceCreateOrdersBatchIntegrationTest extends CreateOrdersBatchIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class SftpInterfaceCreateOrdersBatchIntegrationTest extends CreateOrdersBatchIntegrationTest {
#end

  Exchange exchange;

  private final int interfaceRetryCount = 1;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testSftpCreateOrdersBatch").to(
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
#if($interfaceSftpDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "json", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "xml", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "proto", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "avro", TXID_FOR_SUCCESS)
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchSuccessParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String payloadFormat,
      String transactionId) throws Exception {

    setupCreateOrdersBatchSuccessScenario();

    callTestRoute(fileName, payloadFormat, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateCreateOrdersBatchSuccessScenario();

    });

  }

#set( $first = true )

  private static Stream<Arguments> createOrdersBatchBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceSftpDetails.contains("JSON"))
        arguments("createordersbatch-interface-invaliddate-error-400-request", "json", TXID_FOR_SUCCESS),
        arguments("createordersbatch-interface-invalidjsonbody-400-request", "json", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "json", TXID_FOR_SUCCESS),
        arguments("createordersbatch-interface-noorders-error-400-request", "json", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("XML")) #if( !$first ), 
#end
        arguments("createordersbatch-interface-invalidxmlbody-400-request", "xml", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "xml", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "proto", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "avro", TXID_FOR_SUCCESS)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrdersBatchBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String payloadFormat,
      String transactionId) throws Exception {

    setupCreateOrdersBatchBadRequestFromTheInterfaceScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateCreateOrdersBatchBadRequestFromTheInterfaceScenario();

    });

  }



#if($backendRestOperations.contains("CRO"))
    #set( $first = true )

  private static Stream<Arguments> createOrdersBatchErrorFromTheRestBackendParameters() {
    return Stream.of(
        #if($interfaceSftpDetails.contains("JSON"))
      arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "json", TXID_FOR_REST_400_ERROR),
          arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "json", TXID_FOR_REST_404_ERROR),
          arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "json", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("XML")) #if( !$first ),
#end
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "xml", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "xml", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "xml", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("PROTO")) #if( !$first ),
#end
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "proto", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "proto", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "proto", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("AVRO")) #if( !$first ),
#end
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "avro", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "avro", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "avro", TXID_FOR_REST_500_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String payloadFormat,
      String transactionId) throws Exception {

    setupCreateOrdersBatchErrorFromTheRestBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat, transactionId);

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
#if($interfaceSftpDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "json", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "json", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "xml", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "xml", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "proto", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "proto", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "avro", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "avro", TXID_FOR_SOAP_SERVER_ERROR)
#end
    );
  }


## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrderBatchSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String payloadFormat,
      String transactionId) throws Exception {

    setupCreateOrdersBatchSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat, transactionId);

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
#if($interfaceSftpDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "json", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "json", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "json", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "xml", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "xml", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "xml", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "proto", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "proto", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "proto", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceSftpDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "avro", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "avro", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "avro", TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrdersBatchErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String payloadFormat,
      String transactionId) throws Exception {

    setupCreateOrdersBatchErrorFromTheGrpcBackendScenario(interfaceRetryCount, false);

    callTestRoute(fileName, payloadFormat, transactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(45)).untilAsserted(() -> {

      validateCreateOrdersBatchErrorFromTheGrpcBackendScenario(interfaceRetryCount);

    });

  }
#end


  private Exchange callTestRoute(String fileName, String payloadFormat, String transactionId) throws Exception {
    Map<String, Object> headers = new HashMap<>();
    headers.put(Exchange.FILE_NAME, String.format("%s/%s-%s.%s", payloadFormat, fileName, transactionId, payloadFormat));

    exchange.getIn().setHeaders(headers);

    String requestFile = String.format("%s%s.%s", CREATEORDERSBATCH_BASE_PATH_API.formatted(payloadFormat), fileName, getFilePostFix(payloadFormat));
    setBody(exchange, payloadFormat, requestFile);

    return fluentProducerTemplate
        .to("direct:testSftpCreateOrdersBatch")
        .withExchange(exchange)
        .send();
  }

}
