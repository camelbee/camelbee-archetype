#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest.awssqs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import ${package}.bbtest.CreateOrdersBatchBlackBoxTest;
import ${package}.utils.clients.MessageClient;
import ${package}.utils.testdata.CreateOrdersBatchDomainTestDataProducer.RequestScenarios;
import java.util.stream.Stream;
import java.time.Duration;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Black-box test for AWSSQS interface CreateOrdersBatch operation.
 * Mirrors AwsSqsInterfaceCreateOrdersBatchIntegrationTest but uses native SQS client instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AwsSqsInterfaceCreateOrdersBatchBlackBoxTest extends CreateOrdersBatchBlackBoxTest {

  static final String CREATEORDERSBATCH_BASE_PATH_API = BASE_PATH_API + "%s/orderevents/createordersbatch/";
  static final String SQS_NORTHBOUND_QUEUE = "${serviceName.toLowerCase()}-northbound-createordersbatch-queue-";

  private final MessageClient messageClient = new MessageClient();

#set( $first = true )
  private static Stream<Arguments> createOrdersBatchSuccessParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "json", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "xml", TXID_FOR_SUCCESS)
#set( $first = false )
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchSuccessParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String payloadFormat, String transactionId) throws Exception {

    setupCreateOrdersBatchSuccessScenario();

    sendMessage(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateCreateOrdersBatchSuccessScenario();
    });
  }

#set( $first = true )
  private static Stream<Arguments> createOrdersBatchBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments("createordersbatch-interface-invaliddate-error-400-request", "json", TXID_FOR_SUCCESS),
        arguments("createordersbatch-interface-invalidjsonbody-error-400-request", "json", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "json", TXID_FOR_SUCCESS),
        arguments("createordersbatch-interface-noorders-error-400-request", "json", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments("createordersbatch-interface-invalidxmlbody-400-request", "xml", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "xml", TXID_FOR_SUCCESS)
#set( $first = false )
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String payloadFormat, String transactionId) throws Exception {

    setupCreateOrdersBatchErrorScenario();

    sendMessage(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateCreateOrdersBatchErrorScenario();
    });
  }


#if($backendRestOperations.contains("CRO"))
#set( $first = true )
  private static Stream<Arguments> createOrdersBatchErrorFromTheRestBackendParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "json", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "json", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "json", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "xml", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "xml", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "xml", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String payloadFormat, String transactionId) throws Exception {

    setupCreateOrdersBatchErrorScenario();

    sendMessage(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateCreateOrdersBatchErrorScenario();
    });
  }
#end


#if($backendSoapOperations.contains("CRO"))
#set( $first = true )
  private static Stream<Arguments> createOrdersBatchSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "json", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "json", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "xml", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "xml", TXID_FOR_SOAP_SERVER_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String payloadFormat, String transactionId) throws Exception {

    setupCreateOrdersBatchErrorScenario();

    sendMessage(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateCreateOrdersBatchErrorScenario();
    });
  }
#end

#if($backendGrpcOperations.contains("CRO"))
#set( $first = true )
  private static Stream<Arguments> createOrdersBatchErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "json", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "json", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "json", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "xml", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "xml", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "xml", TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String payloadFormat, String transactionId) throws Exception {

    setupCreateOrdersBatchErrorScenario();

    sendMessage(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateCreateOrdersBatchErrorScenario();
    });
  }
#end

  // --- Helper methods ---

  private void sendMessage(String fileName, String payloadFormat, String transactionId) throws Exception {
    String requestFile = CREATEORDERSBATCH_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + payloadFormat;
    String queueName = SQS_NORTHBOUND_QUEUE + payloadFormat;

    String body = readResource(requestFile);
    if (transactionId != null) {
      body = body.replaceAll("\"transactionId\"\\s*:\\s*\"[^\"]+\"", "\"transactionId\" : \"" + transactionId + "\"");
      body = body.replaceAll("<transactionId>[^<]+</transactionId>", "<transactionId>" + transactionId + "</transactionId>");
    }
    messageClient.sendSqsMessage(queueName, body);
  }
}
