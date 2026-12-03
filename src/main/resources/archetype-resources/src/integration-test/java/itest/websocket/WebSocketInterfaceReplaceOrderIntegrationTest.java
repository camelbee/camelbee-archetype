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
import ${package}.itest.ReplaceOrderIntegrationTest;
import ${package}.utils.testdata.ReplaceOrderDomainTestDataProducer.RequestScenarios;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
 * Integration test for REST interface ReplaceOrder operation.
 */

#if( $framework.equals("SPRINGBOOT"))
  class WebSocketInterfaceReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
    @QuarkusTest
    @TestProfile(IntegrationTestProfile.class)
    public class WebSocketInterfaceReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
#end

  static final String ORDER_BASE_URL = "/camelbee-mcp/rpc";

  Exchange exchange;

  Map<String, Object> defaultHeaders;

  /*
   * This REST service implements a single-attempt policy (no retries).
   * If the endpoint call fails, the error is immediately returned to the client.
   */
  private final int interfaceRetryCount = 1;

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

#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendGrpcOperations.contains("REO"))
      wireMock.resetRequests();
#end

  }


  private static Stream<Arguments> replaceOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "1", TXID_FOR_SUCCESS, true)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderSuccessParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String orderId,
      String transactionId, boolean setTransactionId) throws Exception {

    captureWebSocketClient.reset();

    setupReplaceOrderSuccessScenario(fileName);

    var result = callTestRoute(fileName, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      assertThat(captureWebSocketClient.getReceivedExchanges()).isNotNull();
      assertThat(captureWebSocketClient.getReceivedExchanges()).hasSize(1);
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
      validateOrderEventResponse(captureWebSocketClient.getReceivedExchanges().get(0));
#end
      validateReplaceOrderSuccessScenario(fileName, orderId);
    });
  }


  private static Stream<Arguments> replaceOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceWebsocketDetails.contains("JSON"))
        arguments("replaceorder-interface-invalidjsonbody-error-400-request", "5", #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, true, TXID_FOR_SUCCESS, false),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, true, TXID_FOR_SUCCESS, true)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderBadRequestFromTheInterfaceParameters")
  void given_InValidOrder_When_ReplaceOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String orderId,
      int httpStatus, boolean globalErrorHandlerUsed, String transactionId, boolean setTransactionId) throws Exception {

    captureWebSocketClient.reset();

    setupReplaceOrderBadRequestFromTheInterfaceScenario(fileName, interfaceRetryCount, globalErrorHandlerUsed);

      var result = callTestRoute(fileName, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      assertThat(captureWebSocketClient.getReceivedExchanges()).isNotNull();
      assertThat(captureWebSocketClient.getReceivedExchanges()).hasSize(1);

      validateBadRequestFromTheInterfaceScenario(fileName, orderId);
    });
  }



#if($backendRestOperations.contains("REO"))

      private static Stream<Arguments> replaceOrderErrorFromTheRestBackendParameters() {
        return Stream.of(
            arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", TXID_FOR_REST_400_ERROR, true),
            arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", TXID_FOR_REST_404_ERROR, true),
            arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", TXID_FOR_REST_500_ERROR, true)
        );
      }

## Increment the counter
#set($counter = $counter + 1)
      @ParameterizedTest
      @Order(${counter})
      @MethodSource("replaceOrderErrorFromTheRestBackendParameters")
      void given_ValidOrder_When_ReplaceOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String orderId,
          String transactionId, boolean setTransactionId) throws Exception {

        captureWebSocketClient.reset();

        setupReplaceOrderErrorFromTheRestBackendScenario(interfaceRetryCount, true);

        var result = callTestRoute(fileName, transactionId, setTransactionId);

        // wait till the route is processed.
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

          assertThat(captureWebSocketClient.getReceivedExchanges()).isNotNull();
          assertThat(captureWebSocketClient.getReceivedExchanges()).hasSize(1);

          validateErrorFromTheRestBackendScenario(fileName, orderId, interfaceRetryCount);
        });

      }
#end

#if($backendSoapOperations.contains("REO"))
#set( $first = true )

  private static Stream<Arguments> replaceOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", TXID_FOR_SOAP_CLIENT_ERROR, true),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", TXID_FOR_SOAP_SERVER_ERROR, true)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String orderId,
      String transactionId, boolean setTransactionId) throws Exception {

    captureWebSocketClient.reset();

    setupReplaceOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, true);

      var result = callTestRoute(fileName, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      assertThat(captureWebSocketClient.getReceivedExchanges()).isNotNull();
      assertThat(captureWebSocketClient.getReceivedExchanges()).hasSize(1);

      validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, interfaceRetryCount);
    });

  }
#end

#if($backendGrpcOperations.contains("REO"))

  private static Stream<Arguments> replaceOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR, true),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", TXID_FOR_GRPC_NOTFOUND_ERROR, true),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", TXID_FOR_GRPC_INTERNAL_ERROR, true)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String orderId,
      String transactionId, boolean setTransactionId) throws Exception {

    captureWebSocketClient.reset();

    setupReplaceOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, true);

    var result = callTestRoute(fileName, transactionId, setTransactionId);

    // wait till the route is processed.
    await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {

      assertThat(captureWebSocketClient.getReceivedExchanges()).isNotNull();
      assertThat(captureWebSocketClient.getReceivedExchanges()).hasSize(1);

      validateErrorFromTheGrpcBackendScenario(fileName, orderId, interfaceRetryCount);
    });

  }
#end

      private Exchange callTestRoute(String fileName, String transactionId, boolean setTransactionId) throws Exception {
        Map<String, Object> headers = new HashMap<>(defaultHeaders);
        exchange.getIn().setHeaders(defaultHeaders);

#if($interfaceWebsocketDetails.contains("JSON"))

          String requestFile = BASE_PATH_API + "json/orderevents/replaceorder/" + fileName + ".json";

        String requestBody = readResource(requestFile);

        if(setTransactionId) {

          JsonSerDe<${package}.model.api.json.OrderEvent> jsonSerDe = new JsonSerDe<>(new TypeReference<${package}.model.api.json.OrderEvent>() {});

          OrderEvent orderEvent = jsonSerDe.deserialize(requestBody);

          orderEvent.setTransactionId(UUID.fromString(transactionId));

          exchange.getIn().setBody(jsonSerDe.serialize(orderEvent));
#end
#if($interfaceWebsocketDetails.contains("XML"))
            String requestFile = BASE_PATH_API + "xml/orderevents/replaceorder/" + fileName + ".xml";

          String requestBody = readResource(requestFile);

          if (setTransactionId) {
            XmlSerDe<${package}.model.api.xml.OrderEvent> xmlSerDe = new XmlSerDe<>(${package}.model.api.xml.OrderEvent.class);

            OrderEvent orderEvent = xmlSerDe.deserialize(requestBody);

            orderEvent.setTransactionId(UUID.fromString(transactionId).toString());

            exchange.getIn().setBody(xmlSerDe.serialize(orderEvent));
#end
#if($interfaceWebsocketDetails.contains("PROTO"))
          String requestFile = BASE_PATH_API + "proto/orderevents/replaceorder/" + fileName + ".pb";

          byte[] requestBody = readResourceBinary(requestFile);

          if (setTransactionId) {
            ProtobufSerDe<${package}.model.api.proto.OrderEvent> protoSerDe = new ProtobufSerDe<>(
                ${package}.model.api.proto.OrderEvent.parser());

            OrderEvent orderEvent = protoSerDe.deserialize(requestBody);

            OrderEvent.Builder builder =  OrderEvent.newBuilder();
            builder.mergeFrom(orderEvent);
            builder.setTransactionId(transactionId);
            exchange.getIn().setBody(protoSerDe.serialize(builder.build()));
#end
#if($interfaceWebsocketDetails.contains("AVRO"))

                String requestFile = BASE_PATH_API + "avro/orderevents/replaceorder/" + fileName + ".avro";

              byte[]  requestBody = readResourceBinary(requestFile);

              if(setTransactionId) {
                AvroSerDe<${package}.model.api.avro.OrderEvent> avroSerDe = new AvroSerDe<>(${package}.model.api.avro.OrderEvent.class);

                OrderEvent orderEvent = avroSerDe.deserialize(requestBody);

                orderEvent.setTransactionId(UUID.fromString(transactionId).toString());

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


#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
      private void validateOrderEventResponse(Exchange result) throws Exception {

#if($interfaceWebsocketDetails.contains("JSON"))
                JsonSerDe<${package}.model.api.json.OrderEventResponse> jsonSerDe = new JsonSerDe<>(new TypeReference<>() {
              });

              // Use your JsonSerDe to deserialize
              ${package}.model.api.json.OrderEventResponse successResponse = jsonSerDe.deserialize(result.getMessage().getBody(String.class));

              ${package}.model.api.json.Order order = successResponse.getOrder();

              List<String> itemIds = order.getItems().stream().map(${package}.model.api.json.OrderItem::getId).toList();
#end
#if($interfaceWebsocketDetails.contains("XML"))
                XmlSerDe<${package}.model.api.xml.OrderEventResponse> xmlSerDe = new XmlSerDe<>(${package}.model.api.xml.OrderEventResponse.class);

              ${package}.model.api.xml.OrderEventResponse successResponse = xmlSerDe.deserialize(result.getMessage().getBody(String.class));

              ${package}.model.api.xml.Order order = successResponse.getOrder();


              List<String> itemIds = order.getItems().getItem().stream().map(${package}.model.api.xml.OrderItem::getId).toList();

#end
#if($interfaceWebsocketDetails.contains("PROTO"))
                ProtobufSerDe<${package}.model.api.proto.OrderEventResponse> protoSerDe = new ProtobufSerDe<>(
                  ${package}.model.api.proto.OrderEventResponse.parser());

              // Use your JsonSerDe to deserialize
              ${package}.model.api.proto.OrderEventResponse successResponse = protoSerDe.deserialize(result.getMessage().getBody(byte[].class));

              ${package}.model.api.proto.Order order = successResponse.getOrder();


              List<String> itemIds = order.getItemsList().stream().map(${package}.model.api.proto.OrderItem::getId).toList();
#end
#if($interfaceWebsocketDetails.contains("AVRO"))
                AvroSerDe<${package}.model.api.avro.OrderEventResponse> avroSerDe = new AvroSerDe<>(${package}.model.api.avro.OrderEventResponse.class);

              // Use your AvroSerDe to deserialize
              ${package}.model.api.avro.OrderEventResponse successResponse = avroSerDe.deserialize(result.getMessage().getBody(byte[].class));

              ${package}.model.api.avro.Order order = successResponse.getOrder();

              List<String> itemIds = order.getItems().stream().map(${package}.model.api.avro.OrderItem::getId).map(CharSequence::toString).toList();
#end

        assertThat(order.getId()).isNotEmpty();
        assertThat(itemIds).hasSize(10);
        assertThat(itemIds).allMatch(Objects::nonNull);

      }
#end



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
