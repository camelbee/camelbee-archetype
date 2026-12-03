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

import ${package}.bbtest.ReplaceOrderBlackBoxTest;
import ${package}.utils.clients.FileClient;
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
 * Black-box test for FILE interface ReplaceOrder operation.
 * Mirrors FileInterfaceReplaceOrderIntegrationTest but uses native file write instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class FileInterfaceReplaceOrderBlackBoxTest extends ReplaceOrderBlackBoxTest {

  static final String REPLACEORDER_BASE_PATH_API = BASE_PATH_API + "%s/replaceorder/";
  static final String FILE_INPUT_BASE_DIR = "/tmp/camelbee/inputdir/";

  private final FileClient fileClient = new FileClient();

#set( $first = true )
  private static Stream<Arguments> replaceOrderSuccessParameters() {
    return Stream.of(
#if($interfaceFileDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "json", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(2), "xml", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(3), "proto", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(4), "avro", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVJ")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "csvj", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVX")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(2), "csvx", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVP")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(3), "csvp", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVA")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(4), "csva", TXID_FOR_SUCCESS)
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

    sendFile(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateReplaceOrderSuccessScenario(fileName);
    });
  }

#set( $first = true )
  private static Stream<Arguments> replaceOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceFileDetails.contains("JSON"))
        arguments("replaceorder-interface-invaliddate-error-400-request", "json", TXID_FOR_SUCCESS),
        arguments("replaceorder-interface-invalidjsonbody-error-400-request", "json", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "json", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("XML")) #if( !$first ),
#end
        arguments("replaceorder-interface-invalidxmlbody-error-400-request", "xml", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "xml", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "proto", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "avro", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVJ")) #if( !$first ),
#end
        arguments("replaceorder-interface-invaliddate-error-400-request", "csvj", TXID_FOR_SUCCESS),
        arguments("replaceorder-interface-invalidjsonbody-error-400-request", "csvj", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "csvj", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVX")) #if( !$first ),
#end
        arguments("replaceorder-interface-invalidxmlbody-error-400-request", "csvx", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "csvx", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVP")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "csvp", TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVA")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "csva", TXID_FOR_SUCCESS)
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

    sendFile(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateReplaceOrderErrorScenario();
    });
  }


#if($backendRestOperations.contains("REO"))
#set( $first = true )
  private static Stream<Arguments> replaceOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
#if($interfaceFileDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "json", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "json", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "json", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "xml", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "xml", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "xml", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "proto", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "proto", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "proto", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "avro", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "avro", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "avro", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVJ")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "csvj", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "csvj", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "csvj", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVX")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "csvx", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "csvx", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "csvx", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVP")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "csvp", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "csvp", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "csvp", TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVA")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "csva", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "csva", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "csva", TXID_FOR_REST_500_ERROR)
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

    sendFile(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateReplaceOrderErrorScenario();
    });
  }
#end


#if($backendSoapOperations.contains("REO"))
#set( $first = true )
  private static Stream<Arguments> replaceOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceFileDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "json", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "json", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "xml", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "xml", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "proto", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "proto", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "avro", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "avro", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVJ")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "csvj", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "csvj", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVX")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "csvx", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "csvx", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVP")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "csvp", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "csvp", TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVA")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "csva", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "csva", TXID_FOR_SOAP_SERVER_ERROR)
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

    sendFile(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateReplaceOrderErrorScenario();
    });
  }
#end

#if($backendGrpcOperations.contains("REO"))
#set( $first = true )
  private static Stream<Arguments> replaceOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceFileDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "json", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "json", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "json", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "xml", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "xml", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "xml", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "proto", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "proto", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "proto", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "avro", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "avro", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "avro", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVJ")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "csvj", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "csvj", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "csvj", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVX")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "csvx", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "csvx", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "csvx", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVP")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "csvp", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "csvp", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "csvp", TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceFileDetails.contains("CSVA")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "csva", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "csva", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "csva", TXID_FOR_GRPC_INTERNAL_ERROR)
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

    sendFile(fileName, payloadFormat, transactionId);

    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
      validateReplaceOrderErrorScenario();
    });
  }
#end

  // --- Helper methods ---

  private void sendFile(String fileName, String payloadFormat, String transactionId) throws Exception {
    if (isCsvFormat(payloadFormat)) {
      String csvPayloadFormat = getCsvPayloadFormat(payloadFormat);
      String requestFile = BASE_PATH_API + "csv/replaceorder/" + csvPayloadFormat + "/" + fileName + ".csv";
      String body = readResource(requestFile);
      fileClient.writeFile(getInputDir(payloadFormat), fileName + "-" + transactionId + ".csv", body);
    } else {
      String requestFile = REPLACEORDER_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);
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
