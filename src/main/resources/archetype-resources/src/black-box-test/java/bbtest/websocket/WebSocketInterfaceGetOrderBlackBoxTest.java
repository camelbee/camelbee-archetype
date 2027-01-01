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

import ${package}.bbtest.GetOrderBlackBoxTest;
import ${package}.utils.clients.WebSocketClient;
import ${package}.utils.testdata.GetOrderDomainTestDataProducer.RequestScenarios;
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
 * Black-box test for WebSocket interface GetOrder operation.
 * Tests the fully dockerized application from the outside using WebSocket protocol.
 * Mirrors WebSocketInterfaceGetOrderIntegrationTest but uses WebSocketClient instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class WebSocketInterfaceGetOrderBlackBoxTest extends GetOrderBlackBoxTest {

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

  private static Stream<Arguments> getOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderSuccessParameters")
  void given_ValidOrderId_When_WebSocketGetOrderCalled_Then_ResultIsSuccess(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {
    setupGetOrderSuccessScenario();

    var wsClient = new WebSocketClient();
    try {
#if($interfaceWebsocketDetails.contains("OAUTH"))
      wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));
#else
      wsClient.connect();
#end
      sendWebSocketMessage(wsClient, "getorder", fileName, transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateGetOrderSuccessScenario();
      });
    } finally {
      wsClient.close();
    }
  }

  // =========================================================================
  // BAD REQUEST FROM INTERFACE
  // =========================================================================

  private static Stream<Arguments> getOrderBadPathOrQueryFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceWebsocketDetails.contains("JSON"))
        arguments("getorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", TXID_FOR_SUCCESS),
        arguments("getorder-emptysaleschannel-error-400-request", "", "1", TXID_FOR_SUCCESS),
        arguments("getorder-invalidsaleschannel-error-400-request", "AONLINE", "1", TXID_FOR_SUCCESS)
#else
        arguments(RequestScenarios.GET_ORDER_ERROR_NULL_ID, "ONLINE", "", TXID_FOR_SUCCESS)
#end
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderBadPathOrQueryFromTheInterfaceParameters")
  void given_InValidPathOrHeaderParameters_When_WebSocketGetOrderCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {
    setupGetOrderErrorScenario();

    var wsClient = new WebSocketClient();
    try {
#if($interfaceWebsocketDetails.contains("OAUTH"))
      wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));
#else
      wsClient.connect();
#end
      sendWebSocketMessage(wsClient, "getorder", fileName, transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateGetOrderBadRequestScenario();
      });
    } finally {
      wsClient.close();
    }
  }

#if($backendRestOperations.contains("GEO"))
  // =========================================================================
  // REST BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> getOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_REST_500_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderErrorFromTheRestBackendParameters")
  void given_ValidOrderId_When_WebSocketGetOrderCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {
    setupGetOrderErrorScenario();

    var wsClient = new WebSocketClient();
    try {
#if($interfaceWebsocketDetails.contains("OAUTH"))
      wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));
#else
      wsClient.connect();
#end
      sendWebSocketMessage(wsClient, "getorder", fileName, transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateErrorFromTheRestBackendScenario(fileName);
      });
    } finally {
      wsClient.close();
    }
  }
#end

#if($backendSoapOperations.contains("GEO"))
  // =========================================================================
  // SOAP BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> getOrderErrorFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderErrorFromTheSoapBackendParameters")
  void given_ValidOrderId_When_WebSocketGetOrderCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {
    setupGetOrderErrorScenario();

    var wsClient = new WebSocketClient();
    try {
#if($interfaceWebsocketDetails.contains("OAUTH"))
      wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));
#else
      wsClient.connect();
#end
      sendWebSocketMessage(wsClient, "getorder", fileName, transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateSoapFaultFromTheSoapBackendScenario(fileName);
      });
    } finally {
      wsClient.close();
    }
  }
#end

#if($backendGrpcOperations.contains("GEO"))
  // =========================================================================
  // GRPC BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> getOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "1", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "1", TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrderId_When_WebSocketGetOrderCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {
    setupGetOrderErrorScenario();

    var wsClient = new WebSocketClient();
    try {
#if($interfaceWebsocketDetails.contains("OAUTH"))
      wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));
#else
      wsClient.connect();
#end
      sendWebSocketMessage(wsClient, "getorder", fileName, transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateErrorFromTheGrpcBackendScenario(fileName);
      });
    } finally {
      wsClient.close();
    }
  }
#end
}
