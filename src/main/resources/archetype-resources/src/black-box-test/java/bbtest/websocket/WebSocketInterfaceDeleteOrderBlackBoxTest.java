#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest.websocket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import ${package}.bbtest.DeleteOrderBlackBoxTest;
import ${package}.utils.clients.WebSocketClient;
import ${package}.utils.testdata.DeleteOrderDomainTestDataProducer.RequestScenarios;
#if($interfaceWebsocketDetails.contains("JSON"))
import tools.jackson.core.type.TypeReference;
import ${package}.utils.JsonSerDe;
#end
#if($interfaceWebsocketDetails.contains("XML"))
import ${package}.utils.XmlSerDe;
#end
#if($interfaceWebsocketDetails.contains("PROTO"))
import ${package}.utils.ProtobufSerDe;
#end
#if($interfaceWebsocketDetails.contains("AVRO"))
import ${package}.utils.AvroSerDe;
#end
import java.util.UUID;
import java.util.stream.Stream;
import java.time.Duration;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Black-box test for WebSocket interface DeleteOrder operation.
 * Tests the fully dockerized application from the outside using WebSocket protocol.
 * Mirrors WebSocketInterfaceDeleteOrderIntegrationTest but uses WebSocketClient instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class WebSocketInterfaceDeleteOrderBlackBoxTest extends DeleteOrderBlackBoxTest {

  private void sendWebSocketMessage(WebSocketClient wsClient, String operation, String fileName, String transactionId) throws Exception {
#if($interfaceWebsocketDetails.contains("JSON"))
    String requestBody = wsClient.readResource("/data/inttest/api/json/orderevents/" + operation + "/" + fileName + ".json");
    JsonSerDe<${package}.model.api.json.OrderEvent> jsonSerDe = new JsonSerDe<>(new TypeReference<${package}.model.api.json.OrderEvent>() {});
    ${package}.model.api.json.OrderEvent orderEvent = jsonSerDe.deserialize(requestBody);
    orderEvent.setTransactionId(UUID.fromString(transactionId));
    wsClient.sendMessage(jsonSerDe.serialize(orderEvent));
#elseif($interfaceWebsocketDetails.contains("XML"))
    String requestBody = wsClient.readResource("/data/inttest/api/xml/orderevents/" + operation + "/" + fileName + ".xml");
    XmlSerDe<${package}.model.api.xml.OrderEvent> xmlSerDe = new XmlSerDe<>(${package}.model.api.xml.OrderEvent.class);
    ${package}.model.api.xml.OrderEvent orderEvent = xmlSerDe.deserialize(requestBody);
    orderEvent.setTransactionId(UUID.fromString(transactionId).toString());
    wsClient.sendMessage(xmlSerDe.serialize(orderEvent));
#elseif($interfaceWebsocketDetails.contains("PROTO"))
    byte[] requestBody = wsClient.readResourceBinary("/data/inttest/api/proto/orderevents/" + operation + "/" + fileName + ".pb");
    ProtobufSerDe<${package}.model.api.proto.OrderEvent> protoSerDe = new ProtobufSerDe<>(${package}.model.api.proto.OrderEvent.parser());
    ${package}.model.api.proto.OrderEvent orderEvent = protoSerDe.deserialize(requestBody);
    ${package}.model.api.proto.OrderEvent.Builder builder = ${package}.model.api.proto.OrderEvent.newBuilder();
    builder.mergeFrom(orderEvent);
    builder.setTransactionId(transactionId);
    wsClient.sendBinaryMessage(protoSerDe.serialize(builder.build()));
#elseif($interfaceWebsocketDetails.contains("AVRO"))
    byte[] requestBody = wsClient.readResourceBinary("/data/inttest/api/avro/orderevents/" + operation + "/" + fileName + ".avro");
    AvroSerDe<${package}.model.api.avro.OrderEvent> avroSerDe = new AvroSerDe<>(${package}.model.api.avro.OrderEvent.class);
    ${package}.model.api.avro.OrderEvent orderEvent = avroSerDe.deserialize(requestBody);
    orderEvent.setTransactionId(transactionId);
    wsClient.sendBinaryMessage(avroSerDe.serialize(orderEvent));
#end
  }

  // =========================================================================
  // SUCCESS
  // =========================================================================

  private static Stream<Arguments> deleteOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_1, "ONLINE", "1", TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderSuccessParameters")
  void given_ValidOrderId_When_WebSocketDeleteOrderCalled_Then_ResultIsSuccess(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {
    setupDeleteOrderSuccessScenario();

    var wsClient = new WebSocketClient();
    try {
#if($interfaceWebsocketDetails.contains("OAUTH"))
      wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));
#else
      wsClient.connect();
#end
      sendWebSocketMessage(wsClient, "deleteorder", fileName, transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateDeleteOrderSuccessScenario();
      });
    } finally {
      wsClient.close();
    }
  }

  // =========================================================================
  // BAD REQUEST FROM INTERFACE
  // =========================================================================

  private static Stream<Arguments> deleteOrderBadPathOrQueryFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceWebsocketDetails.contains("JSON"))
        arguments("deleteorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", TXID_FOR_SUCCESS),
        arguments("deleteorder-emptysaleschannel-error-400-request", "", "1", TXID_FOR_SUCCESS),
        arguments("deleteorder-invalidsaleschannel-error-400-request", "AONLINE", "1", TXID_FOR_SUCCESS)
#else
        arguments(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID, "ONLINE", "", TXID_FOR_SUCCESS)
#end
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderBadPathOrQueryFromTheInterfaceParameters")
  void given_InValidPathOrHeaderParameters_When_WebSocketDeleteOrderCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {
    setupDeleteOrderErrorScenario();

    var wsClient = new WebSocketClient();
    try {
#if($interfaceWebsocketDetails.contains("OAUTH"))
      wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));
#else
      wsClient.connect();
#end
      sendWebSocketMessage(wsClient, "deleteorder", fileName, transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateDeleteOrderBadRequestScenario();
      });
    } finally {
      wsClient.close();
    }
  }

#if($backendRestOperations.contains("DEO"))
  // =========================================================================
  // REST BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> deleteOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", TXID_FOR_REST_500_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheRestBackendParameters")
  void given_ValidOrderId_When_WebSocketDeleteOrderCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {
    setupDeleteOrderErrorScenario();

    var wsClient = new WebSocketClient();
    try {
#if($interfaceWebsocketDetails.contains("OAUTH"))
      wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));
#else
      wsClient.connect();
#end
      sendWebSocketMessage(wsClient, "deleteorder", fileName, transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateErrorFromTheRestBackendScenario(fileName);
      });
    } finally {
      wsClient.close();
    }
  }
#end

#if($backendSoapOperations.contains("DEO"))
  // =========================================================================
  // SOAP BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> deleteOrderErrorFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheSoapBackendParameters")
  void given_ValidOrderId_When_WebSocketDeleteOrderCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {
    setupDeleteOrderErrorScenario();

    var wsClient = new WebSocketClient();
    try {
#if($interfaceWebsocketDetails.contains("OAUTH"))
      wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));
#else
      wsClient.connect();
#end
      sendWebSocketMessage(wsClient, "deleteorder", fileName, transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateSoapFaultFromTheSoapBackendScenario(fileName);
      });
    } finally {
      wsClient.close();
    }
  }
#end

#if($backendGrpcOperations.contains("DEO"))
  // =========================================================================
  // GRPC BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> deleteOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrderId_When_WebSocketDeleteOrderCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {
    setupDeleteOrderErrorScenario();

    var wsClient = new WebSocketClient();
    try {
#if($interfaceWebsocketDetails.contains("OAUTH"))
      wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));
#else
      wsClient.connect();
#end
      sendWebSocketMessage(wsClient, "deleteorder", fileName, transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateErrorFromTheGrpcBackendScenario(fileName);
      });
    } finally {
      wsClient.close();
    }
  }
#end
}
