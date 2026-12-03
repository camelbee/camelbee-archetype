#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.grpc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import ${package}.utils.ProtobufSerDe;
import io.grpc.StatusRuntimeException;
import ${package}.itest.ReplaceOrderIntegrationTest;
import ${package}.utils.testdata.ReplaceOrderDomainTestDataProducer.RequestScenarios;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.List;
import java.util.stream.Stream;
import org.apache.camel.Exchange;
import org.apache.camel.builder.ExchangeBuilder;
import org.apache.camel.model.ModelCamelContext;
import org.apache.camel.model.RouteDefinition;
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
 * Integration test for SOAP interface ReplaceOrder operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class GrpcInterfaceReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class GrpcInterfaceReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
#end

  Exchange exchange;

  /*
   * This SOAP service operates with a single attempt policy (no retries).
   * If the endpoint call fails, the error is immediately returned to the client.
   */
  private final int interfaceRetryCount = 1;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testGrpcReplaceOrder").to("grpc://localhost:{{camelbee.grpc-server.port}}" +
        "/${package}.order.grpc.OrderService" +
        "?method=ReplaceOrder" +
        "&forwardOnError=true" +
        "&forwardOnCompleted=true" +
        "&inheritExchangePropertiesForReplies=true"
    );

    modelContext.addRouteDefinition(routeDefinition);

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
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "1", TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderSuccessParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String orderId,
      String transactionId) throws Exception {

    setupReplaceOrderSuccessScenario(fileName);

    var result = callTestRoute(fileName, transactionId);

    ${package}.order.grpc.ReplaceOrderResponse replaceOrderResponse =
        (${package}.order.grpc.ReplaceOrderResponse) result.getMessage().getBody(List.class).get(0);

#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
    assertThat(replaceOrderResponse.getOrder().getId()).isNotEmpty();
    assertThat(replaceOrderResponse.getOrder().getOrderDate()).isNotNull();
    assertThat(replaceOrderResponse.getOrder().getLastUpdateTimestamp()).isNotNull();
    assertThat(replaceOrderResponse.getOrder().getItemsList()).hasSize(10);
    assertThat(replaceOrderResponse.getOrder().getItemsList()).allMatch(Objects::nonNull);
#end

    validateReplaceOrderSuccessScenario(fileName, orderId);
  }


  private static Stream<Arguments> replaceOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String orderId,
      String transactionId) throws Exception {

    setupReplaceOrderBadRequestFromTheInterfaceScenario(fileName, interfaceRetryCount, true);

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();
    assertThat(statusRuntimeException.getMessage()).contains("ERROR-VALIDATION-001");

    validateBadRequestFromTheInterfaceScenario(fileName, orderId);
  }


#if($backendRestOperations.contains("REO"))
  private static Stream<Arguments> replaceOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", TXID_FOR_REST_500_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String orderId,
      String transactionId) throws Exception {

    setupReplaceOrderErrorFromTheRestBackendScenario(interfaceRetryCount, true);

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();
    assertThat(statusRuntimeException.getMessage()).contains("ERROR-HTTP-001");

    validateErrorFromTheRestBackendScenario(fileName, orderId, interfaceRetryCount);

  }
#end

#if($backendSoapOperations.contains("REO"))
  private static Stream<Arguments> replaceOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String orderId,
      String transactionId) throws Exception {

    setupReplaceOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, true);

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();
    assertThat(statusRuntimeException.getMessage()).contains("ERROR-SOAP-003");

    validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, interfaceRetryCount);

  }
#end

#if($backendGrpcOperations.contains("REO"))
  private static Stream<Arguments> replaceOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String orderId,
      String transactionId) throws Exception {

    setupReplaceOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, true);

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();

    validateErrorFromTheGrpcBackendScenario(fileName, orderId, interfaceRetryCount);

  }
#end

  private Exchange callTestRoute(String fileName, String transactionId) throws Exception {

    String requestFile = REPLACEORDER_BASE_PATH_API.formatted("grpc") + fileName + ".pb.json";

    String requestJson = readResource(requestFile);

    ProtobufSerDe<${package}.order.grpc.ReplaceOrderRequest> protobufSerDe = new ProtobufSerDe<>(${package}.order.grpc.ReplaceOrderRequest.parser());

    // Convert JSON to CreateOrderRequest proto object
    ${package}.order.grpc.ReplaceOrderRequest request = protobufSerDe.deserializeFromJson(requestJson);

    ${package}.order.grpc.ReplaceOrderRequest.Builder builder = ${package}.order.grpc.ReplaceOrderRequest.newBuilder();
    builder.mergeFrom(request);
    builder.setTransactionId(transactionId);

    // Set the proto object in the exchange body
    exchange.getIn().setBody(builder.build());

    return fluentProducerTemplate
        .to("direct:testGrpcReplaceOrder")
        .withExchange(exchange)
        .send();
  }
}
