#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest.file;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import ${package}.bbtest.DeleteOrderBlackBoxTest;
import ${package}.utils.clients.FileClient;
import ${package}.utils.testdata.DeleteOrderDomainTestDataProducer.RequestScenarios;
import java.util.stream.Stream;
import java.time.Duration;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Black-box test for FILE interface DeleteOrder operation.
 * Mirrors FileInterfaceDeleteOrderIntegrationTest but uses native file write instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class FileInterfaceDeleteOrderBlackBoxTest extends DeleteOrderBlackBoxTest {

  static final String DELETEORDER_BASE_PATH_API = BASE_PATH_API + "%s/deleteorder/";
  static final String FILE_INPUT_BASE_DIR = "/tmp/camelbee/inputdir/";

  private final FileClient fileClient = new FileClient();

#set( $first = true )
  private static Stream<Arguments> deleteOrderSuccessParameters() {
    return Stream.of(
#if($interfaceFileDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_1, "json", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_2, "xml", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_3, "proto", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_4, "avro", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVJ")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_1, "csvj", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVX")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_2, "csvx", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVP")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_3, "csvp", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVA")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_4, "csva", TXID_FOR_SUCCESS)
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderSuccessParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String payloadFormat, String transactionId) throws Exception {

    setupDeleteOrderSuccessScenario();

    sendFile(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateDeleteOrderSuccessScenario();
    });
  }

#set( $first = true )
  private static Stream<Arguments> deleteOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceFileDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "json", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "xml", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "proto", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "avro", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVJ")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "csvj", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVX")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "csvx", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVP")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "csvp", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVA")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "csva", TXID_FOR_SUCCESS)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String payloadFormat, String transactionId) throws Exception {

    setupDeleteOrderErrorScenario();

    sendFile(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateDeleteOrderErrorScenario();
    });
  }


#if($backendRestOperations.contains("DEO"))
#set( $first = true )
  private static Stream<Arguments> deleteOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
#if($interfaceFileDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "json", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "json", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "json", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "xml", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "xml", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "xml", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "proto", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "proto", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "proto", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "avro", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "avro", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "avro", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVJ")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "csvj", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "csvj", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "csvj", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVX")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "csvx", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "csvx", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "csvx", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVP")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "csvp", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "csvp", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "csvp", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVA")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "csva", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "csva", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "csva", TXID_FOR_REST_500_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String payloadFormat, String transactionId) throws Exception {

    setupDeleteOrderErrorScenario();

    sendFile(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateDeleteOrderErrorScenario();
    });
  }
#end


#if($backendSoapOperations.contains("DEO"))
#set( $first = true )
  private static Stream<Arguments> deleteOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceFileDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "json", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "json", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "xml", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "xml", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "proto", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "proto", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "avro", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "avro", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVJ")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "csvj", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "csvj", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVX")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "csvx", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "csvx", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVP")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "csvp", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "csvp", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVA")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "csva", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "csva", TXID_FOR_SOAP_SERVER_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String payloadFormat, String transactionId) throws Exception {

    setupDeleteOrderErrorScenario();

    sendFile(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateDeleteOrderErrorScenario();
    });
  }
#end

#if($backendGrpcOperations.contains("DEO"))
#set( $first = true )
  private static Stream<Arguments> deleteOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceFileDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "json", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "json", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "json", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "xml", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "xml", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "xml", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "proto", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "proto", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "proto", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "avro", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "avro", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "avro", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVJ")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "csvj", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "csvj", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "csvj", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVX")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "csvx", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "csvx", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "csvx", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVP")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "csvp", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "csvp", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "csvp", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVA")) #if( !$first ),
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "csva", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "csva", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "csva", TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String payloadFormat, String transactionId) throws Exception {

    setupDeleteOrderErrorScenario();

    sendFile(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateDeleteOrderErrorScenario();
    });
  }
#end

  // --- Helper methods ---

  private void sendFile(String fileName, String payloadFormat, String transactionId) throws Exception {
    if (isCsvFormat(payloadFormat)) {
      String csvPayloadFormat = getCsvPayloadFormat(payloadFormat);
      String requestFile = BASE_PATH_API + "csv/deleteorder/" + csvPayloadFormat + "/" + fileName + ".csv";
      String body = readResource(requestFile);
      fileClient.writeFile(getInputDir(payloadFormat), fileName + "-" + transactionId + ".csv", body);
    } else {
      String requestFile = DELETEORDER_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);
      if ("proto".equals(payloadFormat) || "avro".equals(payloadFormat)) {
        byte[] body = readResourceBinary(requestFile);
        fileClient.writeFileBinary(getInputDir(payloadFormat), fileName + "-" + transactionId + "." + getFilePostFix(payloadFormat), body);
      } else {
        String body = readResource(requestFile);
        fileClient.writeFile(getInputDir(payloadFormat), fileName + "-" + transactionId + "." + getFilePostFix(payloadFormat), body);
      }
    }
  }

  private static String getInputDir(String payloadFormat) {
    if (isCsvFormat(payloadFormat)) return FILE_INPUT_BASE_DIR + "csv/";
    return FILE_INPUT_BASE_DIR + payloadFormat + "/";
  }

  private static boolean isCsvFormat(String payloadFormat) {
    return payloadFormat.startsWith("csv");
  }

  private static String getCsvPayloadFormat(String payloadFormat) {
    return switch (payloadFormat) {
      case "csvj" -> "json";
      case "csvx" -> "xml";
      case "csvp" -> "proto";
      case "csva" -> "avro";
      default -> payloadFormat;
    };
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
