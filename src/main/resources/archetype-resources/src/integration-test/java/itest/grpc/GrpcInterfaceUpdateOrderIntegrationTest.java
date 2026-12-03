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
import ${package}.itest.UpdateOrderIntegrationTest;
import ${package}.utils.testdata.UpdateOrderDomainTestDataProducer.RequestScenarios;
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
import org.springframework.http.HttpStatus;
#if( $framework.equals("SPRINGBOOT"))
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
 * Integration test for SOAP interface UpdateOrder operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class GrpcInterfaceUpdateOrderIntegrationTest extends UpdateOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class GrpcInterfaceUpdateOrderIntegrationTest extends UpdateOrderIntegrationTest {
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
    routeDefinition.from("direct:testGrpcUpdateOrder").to("grpc://localhost:{{camelbee.grpc-server.port}}" +
        "/${package}.order.grpc.OrderService" +
        "?method=UpdateOrder" +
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

#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendGrpcOperations.contains("UPO"))
      wireMock.resetRequests();
#end

  }

  private static Stream<Arguments> updateOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.UPDATE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "1", TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("updateOrderSuccessParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String orderId,
      String transactionId) throws Exception {

    setupUpdateOrderSuccessScenario(fileName);

    var result = callTestRoute(fileName, transactionId);

    ${package}.order.grpc.UpdateOrderResponse createOrderResponse =
        (${package}.order.grpc.UpdateOrderResponse) result.getMessage().getBody(List.class).get(0);

#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendSqlOperations.contains("UPO") || $backendJpaOperations.contains("UPO") || $backendGrpcOperations.contains("UPO") || $backendMockOperations.contains("UPO"))
    assertThat(createOrderResponse.getOrder().getId()).isNotEmpty();
    assertThat(createOrderResponse.getOrder().getOrderDate()).isNotNull();
    assertThat(createOrderResponse.getOrder().getLastUpdateTimestamp()).isNotNull();
    assertThat(createOrderResponse.getOrder().getItemsList()).hasSizeGreaterThan(5);
    assertThat(createOrderResponse.getOrder().getItemsList()).allMatch(Objects::nonNull);
#end

    validateUpdateOrderSuccessScenario(fileName, orderId);
  }

  private static Stream<Arguments> updateOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_NO_ITEMS, "3", TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("updateOrderBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String orderId,
      String transactionId) throws Exception {

    setupUpdateOrderBadRequestFromTheInterfaceScenario(fileName, interfaceRetryCount, true);

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();
    assertThat(statusRuntimeException.getMessage()).contains("ERROR-VALIDATION-001");

    validateBadRequestFromTheInterfaceScenario(fileName, orderId);
  }


#if($backendRestOperations.contains("UPO"))
  private static Stream<Arguments> updateOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_400, "7", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_404, "7", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_REST_500, "7", TXID_FOR_REST_500_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("updateOrderErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String orderId,
      String transactionId) throws Exception {

    setupUpdateOrderErrorFromTheRestBackendScenario(interfaceRetryCount, true);

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();
    assertThat(statusRuntimeException.getMessage()).contains("ERROR-HTTP-001");

    validateErrorFromTheRestBackendScenario(fileName, orderId, interfaceRetryCount);

  }
#end

#if($backendSoapOperations.contains("UPO"))
  private static Stream<Arguments> updateOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("updateOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String orderId,
      String transactionId) throws Exception {

    setupUpdateOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, true);

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();
    assertThat(statusRuntimeException.getMessage()).contains("ERROR-SOAP-003");

    validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, interfaceRetryCount);

  }
#end

#if($backendGrpcOperations.contains("UPO"))
  private static Stream<Arguments> updateOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_NOTFOUND, "7", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.UPDATE_ORDER_ERROR_GRPC_INTERNAL, "7", TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("updateOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String orderId,
      String transactionId) throws Exception {

    setupUpdateOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, true);

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();

    validateErrorFromTheGrpcBackendScenario(fileName, orderId, interfaceRetryCount);

  }
#end

  private Exchange callTestRoute(String fileName, String transactionId) throws Exception {

    String requestFile = UPDATEORDER_BASE_PATH_API.formatted("grpc") + fileName + ".pb.json";

    String requestJson = readResource(requestFile);

    ProtobufSerDe<${package}.order.grpc.UpdateOrderRequest> protobufSerDe = new ProtobufSerDe<>(${package}.order.grpc.UpdateOrderRequest.parser());

    // Convert JSON to CreateOrderRequest proto object
    ${package}.order.grpc.UpdateOrderRequest request = protobufSerDe.deserializeFromJson(requestJson);

    ${package}.order.grpc.UpdateOrderRequest.Builder builder = ${package}.order.grpc.UpdateOrderRequest.newBuilder();
    builder.mergeFrom(request);
    builder.setTransactionId(transactionId);

    // Set the proto object in the exchange body
    exchange.getIn().setBody(builder.build());

    return fluentProducerTemplate
        .to("direct:testGrpcUpdateOrder")
        .withExchange(exchange)
        .send();
  }
}
