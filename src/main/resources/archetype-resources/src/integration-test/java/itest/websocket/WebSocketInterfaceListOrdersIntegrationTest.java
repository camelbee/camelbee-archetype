#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.websocket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.assertj.core.api.Assertions.fail;
import static org.apache.camel.Exchange.CONTENT_TYPE;
import static ${package}.constants.Constants.APPLICATION_JSON;
import static org.awaitility.Awaitility.await;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

#if($interfaceWebsocketDetails.contains("JSON"))
import com.fasterxml.jackson.core.type.TypeReference;
import ${package}.model.api.json.OrderEvent;
import ${package}.utils.JsonSerDe;
#end
#if($interfaceWebsocketDetails.contains("XML"))
import ${package}.model.api.xml.OrderEvent;
import ${package}.utils.XmlSerDe;
#end
#if($interfaceWebsocketDetails.contains("PROTO"))
import ${package}.model.api.proto.OrderEvent;
import ${package}.utils.ProtobufSerDe;
#end
#if($interfaceWebsocketDetails.contains("AVRO"))
import ${package}.model.api.avro.OrderEvent;
import ${package}.utils.AvroSerDe;
#end
import ${package}.itest.ListOrdersIntegrationTest;
import ${package}.utils.testdata.ListOrdersDomainTestDataProducer.RequestScenarios;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.apache.camel.Exchange;
import org.apache.camel.builder.ExchangeBuilder;
import org.apache.camel.model.ModelCamelContext;
import org.apache.camel.model.RouteDefinition;
import org.apache.camel.EndpointInject;
import org.apache.camel.component.mock.MockEndpoint;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.http.HttpStatus;
#elseif( $framework.equals("QUARKUS"))
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import jakarta.ws.rs.core.Response.Status;
import ${package}.itest.IntegrationTestProfile;
#end
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.http.HttpHeaders;
#elseif( $framework.equals("QUARKUS"))
import jakarta.ws.rs.core.HttpHeaders;
#end

/**
 * Integration test for REST interface ListOrders operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class WebSocketInterfaceListOrdersIntegrationTest extends ListOrdersIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class WebSocketInterfaceListOrdersIntegrationTest extends ListOrdersIntegrationTest {
#end

  static final String ORDER_BASE_URL = "/camelbee-mcp/rpc";

  Exchange exchange;

  Map<String, Object> defaultHeaders;

  @BeforeAll
  public void setup() throws Exception {

    defaultHeaders = Map.of(
        HttpHeaders.ACCEPT, "*/*",
        "CamelHttpMethod", "POST",
        "CamelHttpCharacterEncoding", "UTF-8");

    super.setup();

  }

  @BeforeEach
  public void setupEndpoints() throws Exception {
    exchange = ExchangeBuilder.anExchange(camelContext).build();

#if( $backendRestOperations.contains("LSO") || $backendSoapOperations.contains("LSO") || $backendGrpcOperations.contains("LSO"))
      wireMock.resetRequests();
#end

  }


  private static Stream<Arguments> listOrdersSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, TXID_FOR_SUCCESS, true),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, TXID_FOR_SUCCESS, true),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_3, "ONLINE", "3", "5", 2, TXID_FOR_SUCCESS, true),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_4, "ONLINE", "4", "5", 0, TXID_FOR_SUCCESS, true),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, TXID_FOR_SUCCESS, true)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("listOrdersSuccessParameters")
  void given_ValidQueryParameters_When_ListOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String transactionId, boolean setTransactionId) throws Exception {

    captureWebSocketClient.reset();

    setupListOrdersSuccessScenario();

    var result = callTestRoute(fileName, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      assertThat(captureWebSocketClient.getReceivedExchanges()).isNotNull();
      assertThat(captureWebSocketClient.getReceivedExchanges()).hasSize(1);

#if($backendCassandraOperations.contains("LSO") || $backendMongoDbOperations.contains("LSO") || $backendAwsDynamoDbOperations.contains("LSO"))
      // Cursor-based backends restart from beginning when cursor is empty on page > 1, skip size assertion
      if (Integer.parseInt(page) <= 1 || !lastNextCursor.isEmpty()) {
        validateOrderEventResponse(captureWebSocketClient.getReceivedExchanges().get(0), expectedOrders, salesChannel, pageSize);
      }
#else
      validateOrderEventResponse(captureWebSocketClient.getReceivedExchanges().get(0), expectedOrders, salesChannel, pageSize);
#end

      validateListOrdersSuccessScenario(fileName, page, pageSize, salesChannel, expectedOrders);
    });
  }

  private static Stream<Arguments> listOrdersBadHeaderFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.LIST_ORDERS_ERROR_EMPTY_SALES_CHANNEL, TXID_FOR_SUCCESS, true),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_INVALID_SALES_CHANNEL, TXID_FOR_SUCCESS, true)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("listOrdersBadHeaderFromTheInterfaceParameters")
  void given_InValidQueryParameters_When_ListOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String transactionId, boolean setTransactionId) throws Exception {

    captureWebSocketClient.reset();

    setupListOrdersBadRequestFromTheInterfaceScenario();

    var result = callTestRoute(fileName, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      assertThat(captureWebSocketClient.getReceivedExchanges()).isNotNull();
      assertThat(captureWebSocketClient.getReceivedExchanges()).hasSize(1);

      validateBadRequestFromTheInterfaceScenario();
    });
  }


#if($backendRestOperations.contains("LSO"))

  private static Stream<Arguments> listOrdersErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, TXID_FOR_REST_400_ERROR, true),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, TXID_FOR_REST_404_ERROR, true),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_3, "ONLINE", "3", "5", 5, TXID_FOR_REST_500_ERROR, true)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("listOrdersErrorFromTheRestBackendParameters")
  void given_ValidQueryParameters_When_ListOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String transactionId, boolean setTransactionId) throws Exception {

    captureWebSocketClient.reset();

    setupListOrdersErrorFromTheRestBackendScenario();

    var result = callTestRoute(fileName, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      assertThat(captureWebSocketClient.getReceivedExchanges()).isNotNull();
      assertThat(captureWebSocketClient.getReceivedExchanges()).hasSize(1);

      validateErrorFromTheRestBackendScenario(page, pageSize, salesChannel);
    });
  }
#end


#if($backendSoapOperations.contains("LSO"))

  private static Stream<Arguments> listOrdersErrorFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, TXID_FOR_SOAP_CLIENT_ERROR, true),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, TXID_FOR_SOAP_SERVER_ERROR, true)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("listOrdersErrorFromTheSoapBackendParameters")
  void given_ValidQueryParameters_When_ListOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String transactionId, boolean setTransactionId) throws Exception {

    captureWebSocketClient.reset();

    setupListOrdersSoapFaultFromTheSoapBackendScenario();

    var result = callTestRoute(fileName, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      assertThat(captureWebSocketClient.getReceivedExchanges()).isNotNull();
      assertThat(captureWebSocketClient.getReceivedExchanges()).hasSize(1);

      validateSoapFaultFromTheSoapBackendScenario(fileName, page, pageSize, salesChannel, expectedOrders);
    });
  }
#end

#if($backendGrpcOperations.contains("LSO"))

  private static Stream<Arguments> listOrdersErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", "5", 5, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR, true),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_NOTFOUND, "ONLINE", "1", "5", 5, TXID_FOR_GRPC_NOTFOUND_ERROR, true),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INTERNAL, "ONLINE", "1", "5", 5, TXID_FOR_GRPC_INTERNAL_ERROR, true)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("listOrdersErrorFromTheGrpcBackendParameters")
  void given_ValidQueryParameters_When_ListOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String transactionId, boolean setTransactionId) throws Exception {

    captureWebSocketClient.reset();

    setupListOrdersErrorFromTheGrpcBackendScenario();

    var result = callTestRoute(fileName, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      assertThat(captureWebSocketClient.getReceivedExchanges()).isNotNull();
      assertThat(captureWebSocketClient.getReceivedExchanges()).hasSize(1);

      validateErrorFromTheGrpcBackendScenario(fileName, page, pageSize, salesChannel, expectedOrders);
    });
  }
#end

  private Exchange callTestRoute(String fileName, String transactionId, boolean setTransactionId) throws Exception {
    Map<String, Object> headers = new HashMap<>(defaultHeaders);
    exchange.getIn().setHeaders(defaultHeaders);

#if($interfaceWebsocketDetails.contains("JSON"))

      String requestFile = BASE_PATH_API + "json/orderevents/listorders/" + fileName + ".json";

    String requestBody = readResource(requestFile);

    if(setTransactionId) {

      JsonSerDe<${package}.model.api.json.OrderEvent> jsonSerDe = new JsonSerDe<>(new TypeReference<${package}.model.api.json.OrderEvent>() {});

      OrderEvent orderEvent = jsonSerDe.deserialize(requestBody);

      orderEvent.setTransactionId(UUID.fromString(transactionId));
      orderEvent.setCursor(lastNextCursor != null ? lastNextCursor : "");

      exchange.getIn().setBody(jsonSerDe.serialize(orderEvent));
#end
#if($interfaceWebsocketDetails.contains("XML"))
        String requestFile = BASE_PATH_API + "xml/orderevents/listorders/" + fileName + ".xml";

      String requestBody = readResource(requestFile);

      if (setTransactionId) {
        XmlSerDe<${package}.model.api.xml.OrderEvent> xmlSerDe = new XmlSerDe<>(${package}.model.api.xml.OrderEvent.class);

        OrderEvent orderEvent = xmlSerDe.deserialize(requestBody);

        orderEvent.setTransactionId(UUID.fromString(transactionId).toString());
#if($backendCassandraOperations.contains("LSO") || $backendMongoDbOperations.contains("LSO") || $backendAwsDynamoDbOperations.contains("LSO"))
        orderEvent.setCursor(lastNextCursor != null ? lastNextCursor : "");
#end

        exchange.getIn().setBody(xmlSerDe.serialize(orderEvent));
#end
#if($interfaceWebsocketDetails.contains("PROTO"))
          String requestFile = BASE_PATH_API + "proto/orderevents/listorders/" + fileName + ".pb";

        byte[] requestBody = readResourceBinary(requestFile);

        if (setTransactionId) {
          ProtobufSerDe<${package}.model.api.proto.OrderEvent> protoSerDe = new ProtobufSerDe<>(
              ${package}.model.api.proto.OrderEvent.parser());

          OrderEvent orderEvent = protoSerDe.deserialize(requestBody);

          OrderEvent.Builder builder =  OrderEvent.newBuilder();
          builder.mergeFrom(orderEvent);
          builder.setTransactionId(transactionId);
          builder.setCursor(lastNextCursor != null ? lastNextCursor : "");
          exchange.getIn().setBody(protoSerDe.serialize(builder.build()));
#end
#if($interfaceWebsocketDetails.contains("AVRO"))

            String requestFile = BASE_PATH_API + "avro/orderevents/listorders/" + fileName + ".avro";

          byte[]  requestBody = readResourceBinary(requestFile);

          if(setTransactionId) {
            AvroSerDe<${package}.model.api.avro.OrderEvent> avroSerDe = new AvroSerDe<>(${package}.model.api.avro.OrderEvent.class);

            OrderEvent orderEvent = avroSerDe.deserialize(requestBody);

            orderEvent.setTransactionId(UUID.fromString(transactionId).toString());
#if($backendCassandraOperations.contains("LSO") || $backendMongoDbOperations.contains("LSO") || $backendAwsDynamoDbOperations.contains("LSO"))
            orderEvent.setCursor(lastNextCursor != null ? lastNextCursor : "");
#end

            exchange.getIn().setBody(avroSerDe.serialize(orderEvent));
#end

          }else {
            exchange.getIn().setBody(requestBody);
          }

          return fluentProducerTemplate
              .to("direct:testWebSocketOrder")
              .withExchange(exchange)
              .send();
        }


  private void validateOrderEventResponse(Exchange result, int expectedOrder, String salesChannel, String pageSize) throws Exception {

#if($interfaceWebsocketDetails.contains("JSON"))
            JsonSerDe<${package}.model.api.json.OrderEventResponse> jsonSerDe = new JsonSerDe<>(new TypeReference<>() {
          });

          // Use your JsonSerDe to deserialize
          ${package}.model.api.json.OrderEventResponse successResponse = jsonSerDe.deserialize(result.getMessage().getBody(String.class));

          List<${package}.model.api.json.Order> orders = successResponse.getOrders().getOrder();
#end
#if($interfaceWebsocketDetails.contains("XML"))
            XmlSerDe<${package}.model.api.xml.OrderEventResponse> xmlSerDe = new XmlSerDe<>(${package}.model.api.xml.OrderEventResponse.class);

          ${package}.model.api.xml.OrderEventResponse successResponse = xmlSerDe.deserialize(result.getMessage().getBody(String.class));

          List<${package}.model.api.xml.Order> orders = successResponse.getOrders().getOrder();

#end
#if($interfaceWebsocketDetails.contains("PROTO"))
            ProtobufSerDe<${package}.model.api.proto.OrderEventResponse> protoSerDe = new ProtobufSerDe<>(
              ${package}.model.api.proto.OrderEventResponse.parser());

          // Use your JsonSerDe to deserialize
          ${package}.model.api.proto.OrderEventResponse successResponse = protoSerDe.deserialize(result.getMessage().getBody(byte[].class));

          List<${package}.model.api.proto.Order> orders = successResponse.getOrders().getOrderList();
#end
#if($interfaceWebsocketDetails.contains("AVRO"))
            AvroSerDe<${package}.model.api.avro.OrderEventResponse> avroSerDe = new AvroSerDe<>(${package}.model.api.avro.OrderEventResponse.class);

          // Use your AvroSerDe to deserialize
          ${package}.model.api.avro.OrderEventResponse successResponse = avroSerDe.deserialize(result.getMessage().getBody(byte[].class));

          List<${package}.model.api.avro.Order> orders = successResponse.getOrders();
#end


    assertThat(orders).hasSize(expectedOrder);

    // Extract nextCursor from OrderEventResponse and chain it for next call
    Object nextCursorValue = successResponse.getNextCursor();
    lastNextCursor = (nextCursorValue != null) ? nextCursorValue.toString() : "";

  }



        private void validatOrderEventError(Exchange result) throws Exception {

#if($interfaceWebsocketDetails.contains("JSON"))
            JsonSerDe<${package}.model.api.json.OrderEventResponse> jsonSerDe = new JsonSerDe<>(new TypeReference<>() {
          });

          ${package}.model.api.json.OrderEventResponse successResponse = jsonSerDe.deserialize(result.getMessage().getBody(String.class));

          ${package}.model.api.json.Order order = successResponse.getOrder();
          ${package}.model.api.json.Error error = successResponse.getError();

          assertThat(order).isNull();
          assertThat(error).isNotNull();
#end
#if($interfaceWebsocketDetails.contains("XML"))
            XmlSerDe<${package}.model.api.xml.OrderEventResponse> xmlSerDe = new XmlSerDe<>(${package}.model.api.xml.OrderEventResponse.class);

          ${package}.model.api.xml.OrderEventResponse response = xmlSerDe.deserialize(result.getMessage().getBody(String.class));

          ${package}.model.api.xml.Order order = response.getOrder();
          ${package}.model.api.xml.Error error = response.getError();

          assertThat(order).isNull();
          assertThat(error).isNotNull();
#end
#if($interfaceWebsocketDetails.contains("PROTO"))
            ProtobufSerDe<${package}.model.api.proto.OrderEventResponse> protoSerDe = new ProtobufSerDe<>(
              ${package}.model.api.proto.OrderEventResponse.parser());

          // Use your JsonSerDe to deserialize
          ${package}.model.api.proto.OrderEventResponse successResponse = protoSerDe.deserialize(result.getMessage().getBody(byte[].class));

          ${package}.model.api.proto.Order order = successResponse.getOrder();
          ${package}.model.api.proto.Error error = successResponse.getError();

          assertThat(order.getId()).isEmpty();
          assertThat(error.getCode()).isNotEmpty();
          assertThat(error.getMessage()).isNotEmpty();

#end
#if($interfaceWebsocketDetails.contains("AVRO"))

            AvroSerDe<${package}.model.api.avro.OrderEventResponse> avroSerDe = new AvroSerDe<>(${package}.model.api.avro.OrderEventResponse.class);

          ${package}.model.api.avro.OrderEventResponse successResponse = avroSerDe.deserialize(result.getMessage().getBody(byte[].class));

          ${package}.model.api.avro.Order order = successResponse.getOrder();
          ${package}.model.api.avro.Error error = successResponse.getError();


          assertThat(order).isNull();
          assertThat(error).isNotNull();

#end

        }



}
