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

import ${package}.bbtest.CreateOrderBlackBoxTest;
import ${package}.utils.clients.WebSocketClient;
import ${package}.utils.testdata.CreateOrderDomainTestDataProducer.RequestScenarios;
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
 * Black-box test for WebSocket interface CreateOrder operation.
 * Tests the fully dockerized application from the outside using WebSocket protocol.
 * Mirrors WebSocketInterfaceCreateOrderIntegrationTest but uses WebSocketClient instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class WebSocketInterfaceCreateOrderBlackBoxTest extends CreateOrderBlackBoxTest {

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

  private static Stream<Arguments> createOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDER_SUCCESS, TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderSuccessParameters")
  void given_ValidOrder_When_WebSocketCreateOrderCalled_Then_ResultIsSuccess(String fileName, String transactionId) throws Exception {
    setupCreateOrderSuccessScenario(fileName);

    var wsClient = new WebSocketClient();
    try {
#if($interfaceWebsocketDetails.contains("OAUTH"))
      wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));
#else
      wsClient.connect();
#end
      sendWebSocketMessage(wsClient, "createorder", fileName, transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateCreateOrderSuccessScenario(fileName);
      });
    } finally {
      wsClient.close();
    }
  }

  // =========================================================================
  // BAD REQUEST FROM INTERFACE
  // =========================================================================

  private static Stream<Arguments> createOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDER_ERROR_NO_ITEMS, TXID_FOR_SUCCESS)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderBadRequestFromTheInterfaceParameters")
  void given_InValidOrder_When_WebSocketCreateOrderCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String transactionId) throws Exception {
    setupCreateOrderErrorScenario();

    var wsClient = new WebSocketClient();
    try {
#if($interfaceWebsocketDetails.contains("OAUTH"))
      wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));
#else
      wsClient.connect();
#end
      sendWebSocketMessage(wsClient, "createorder", fileName, transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateCreateOrderBadRequestScenario();
      });
    } finally {
      wsClient.close();
    }
  }

#if($backendRestOperations.contains("CRO"))
  // =========================================================================
  // REST BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> createOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_REST_500, TXID_FOR_REST_500_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_WebSocketCreateOrderCalled_And_RestBackendReturnedError_Then_ResultIsServerError(String fileName, String transactionId) throws Exception {
    setupCreateOrderErrorScenario();

    var wsClient = new WebSocketClient();
    try {
#if($interfaceWebsocketDetails.contains("OAUTH"))
      wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));
#else
      wsClient.connect();
#end
      sendWebSocketMessage(wsClient, "createorder", fileName, transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateErrorFromTheRestBackendScenario(fileName);
      });
    } finally {
      wsClient.close();
    }
  }
#end

#if($backendSoapOperations.contains("CRO"))
  // =========================================================================
  // SOAP BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> createOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_CLIENT_ERROR, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_SOAP_SERVER_ERROR, TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_WebSocketCreateOrderCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String transactionId) throws Exception {
    setupCreateOrderErrorScenario();

    var wsClient = new WebSocketClient();
    try {
#if($interfaceWebsocketDetails.contains("OAUTH"))
      wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));
#else
      wsClient.connect();
#end
      sendWebSocketMessage(wsClient, "createorder", fileName, transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateSoapFaultFromTheSoapBackendScenario(fileName);
      });
    } finally {
      wsClient.close();
    }
  }
#end

#if($backendGrpcOperations.contains("CRO"))
  // =========================================================================
  // GRPC BACKEND ERROR
  // =========================================================================

  private static Stream<Arguments> createOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_NOTFOUND, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDER_ERROR_GRPC_INTERNAL, TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_WebSocketCreateOrderCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String transactionId) throws Exception {
    setupCreateOrderErrorScenario();

    var wsClient = new WebSocketClient();
    try {
#if($interfaceWebsocketDetails.contains("OAUTH"))
      wsClient.connect(obtainAccessToken(CLIENT_ID, CLIENT_SECRET));
#else
      wsClient.connect();
#end
      sendWebSocketMessage(wsClient, "createorder", fileName, transactionId);

      await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
        validateErrorFromTheGrpcBackendScenario(fileName);
      });
    } finally {
      wsClient.close();
    }
  }
#end
}
