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

import ${package}.bbtest.ReplaceOrderBlackBoxTest;
import ${package}.utils.clients.MessageClient;
import ${package}.utils.testdata.ReplaceOrderDomainTestDataProducer.RequestScenarios;
import java.util.stream.Stream;
import java.time.Duration;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Black-box test for AWSSQS interface ReplaceOrder operation.
 * Mirrors AwsSqsInterfaceReplaceOrderIntegrationTest but uses native SQS client instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AwsSqsInterfaceReplaceOrderBlackBoxTest extends ReplaceOrderBlackBoxTest {

  static final String REPLACEORDER_BASE_PATH_API = BASE_PATH_API + "%s/orderevents/replaceorder/";
  static final String SQS_NORTHBOUND_QUEUE = "${serviceName.toLowerCase()}-northbound-replaceorder-queue-";

  private final MessageClient messageClient = new MessageClient();

#set( $first = true )
  private static Stream<Arguments> replaceOrderSuccessParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "json", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(2), "xml", TXID_FOR_SUCCESS)
#set( $first = false )
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderSuccessParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String payloadFormat, String transactionId) throws Exception {

    setupReplaceOrderSuccessScenario(fileName);

    sendMessage(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateReplaceOrderSuccessScenario(fileName);
    });
  }

#set( $first = true )
  private static Stream<Arguments> replaceOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments("replaceorder-interface-invaliddate-error-400-request", "json", TXID_FOR_SUCCESS),
        arguments("replaceorder-interface-invalidjsonbody-error-400-request", "json", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "json", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments("replaceorder-interface-invalidxmlbody-error-400-request", "xml", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "xml", TXID_FOR_SUCCESS)
#set( $first = false )
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String payloadFormat, String transactionId) throws Exception {

    setupReplaceOrderErrorScenario();

    sendMessage(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateReplaceOrderErrorScenario();
    });
  }


#if($backendRestOperations.contains("REO"))
#set( $first = true )
  private static Stream<Arguments> replaceOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "json", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "json", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "json", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "xml", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "xml", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "xml", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String payloadFormat, String transactionId) throws Exception {

    setupReplaceOrderErrorScenario();

    sendMessage(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateReplaceOrderErrorScenario();
    });
  }
#end


#if($backendSoapOperations.contains("REO"))
#set( $first = true )
  private static Stream<Arguments> replaceOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "json", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "json", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "xml", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "xml", TXID_FOR_SOAP_SERVER_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String payloadFormat, String transactionId) throws Exception {

    setupReplaceOrderErrorScenario();

    sendMessage(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateReplaceOrderErrorScenario();
    });
  }
#end

#if($backendGrpcOperations.contains("REO"))
#set( $first = true )
  private static Stream<Arguments> replaceOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceAwssqsDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "json", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "json", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "json", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAwssqsDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "xml", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "xml", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "xml", TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String payloadFormat, String transactionId) throws Exception {

    setupReplaceOrderErrorScenario();

    sendMessage(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateReplaceOrderErrorScenario();
    });
  }
#end

  // --- Helper methods ---

  private void sendMessage(String fileName, String payloadFormat, String transactionId) throws Exception {
    String requestFile = REPLACEORDER_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + payloadFormat;
    String queueName = SQS_NORTHBOUND_QUEUE + payloadFormat;

    String body = readResource(requestFile);
    if (transactionId != null) {
      body = body.replaceAll("\"transactionId\"\\s*:\\s*\"[^\"]+\"", "\"transactionId\" : \"" + transactionId + "\"");
      body = body.replaceAll("<transactionId>[^<]+</transactionId>", "<transactionId>" + transactionId + "</transactionId>");
    }
    messageClient.sendSqsMessage(queueName, body);
  }
}
