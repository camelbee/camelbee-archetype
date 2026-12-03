#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest.amqp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import ${package}.bbtest.CreateOrdersBatchBlackBoxTest;
import ${package}.utils.clients.MessageClient;
import ${package}.utils.testdata.CreateOrdersBatchDomainTestDataProducer.RequestScenarios;
import java.util.stream.Stream;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Black-box test for AMQP interface CreateOrdersBatch operation.
 * Mirrors AmqpInterfaceCreateOrdersBatchIntegrationTest but uses native AMQP client instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AmqpInterfaceCreateOrdersBatchBlackBoxTest extends CreateOrdersBatchBlackBoxTest {

  static final String CREATEORDERSBATCH_BASE_PATH_API = BASE_PATH_API + "%s/createordersbatch/";
  static final String AMQP_NORTHBOUND_QUEUE = "${serviceName.toLowerCase()}-northbound-createordersbatch-queue-";

  private final MessageClient messageClient = new MessageClient();

  static final String AMQP_DLQ = "DLQ_createordersbatch_queue";

  private String lastTransactionId;

  /**
   * Error scenarios roll the message back, and the broker redelivers it until it is
   * dead-lettered. Waiting for that keeps the redeliveries' backend calls out of the next test.
   */
  @AfterEach
  void awaitErrorScenarioDeadLettered(TestInfo testInfo) {
    String testName = testInfo.getTestMethod().map(java.lang.reflect.Method::getName).orElse("");
    if (lastTransactionId != null && !testName.contains("AllBackendsSuccessful")) {
      messageClient.awaitAmqpDeadLettered(AMQP_DLQ, lastTransactionId, 60_000);
    }
    lastTransactionId = null;
  }

#set( $first = true )
  private static Stream<Arguments> createOrdersBatchSuccessParameters() {
    return Stream.of(
#if($interfaceAmqpDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "json", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "xml", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "proto", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "avro", TXID_FOR_SUCCESS)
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
#if($interfaceAmqpDetails.contains("JSON"))
        arguments("createordersbatch-interface-invaliddate-error-400-request", "json", TXID_FOR_SUCCESS),
        arguments("createordersbatch-interface-invalidjsonbody-400-request", "json", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "json", TXID_FOR_SUCCESS),
        arguments("createordersbatch-interface-noorders-error-400-request", "json", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("XML")) #if( !$first ),
#end
        arguments("createordersbatch-interface-invalidxmlbody-400-request", "xml", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "xml", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "proto", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("AVRO")) #if( !$first ),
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
#if($interfaceAmqpDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "json", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "json", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "json", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "xml", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "xml", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "xml", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "proto", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "proto", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "proto", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("AVRO")) #if( !$first ),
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
#if($interfaceAmqpDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "json", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "json", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "xml", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "xml", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "proto", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "proto", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("AVRO")) #if( !$first ),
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
#if($interfaceAmqpDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "json", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "json", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "json", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "xml", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "xml", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "xml", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "proto", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "proto", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "proto", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceAmqpDetails.contains("AVRO")) #if( !$first ),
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
    lastTransactionId = transactionId;
    String requestFile = CREATEORDERSBATCH_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);
    String queueName = AMQP_NORTHBOUND_QUEUE + payloadFormat;

    if ("proto".equals(payloadFormat) || "avro".equals(payloadFormat)) {
      messageClient.sendAmqpBinaryMessage(queueName, readResourceBinary(requestFile), transactionId);
    } else {
      messageClient.sendAmqpMessage(queueName, readResource(requestFile), transactionId);
    }
  }

  private static String getFilePostFix(String payloadFormat) {
    return switch (payloadFormat) {
      case "proto" -> "pb";
      case "avro" -> "avro";
      case "json" -> "json";
      case "xml" -> "xml";
      default -> payloadFormat;
    };
  }
}
