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
import ${package}.itest.GetOrderIntegrationTest;
import ${package}.utils.testdata.GetOrderDomainTestDataProducer.RequestScenarios;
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
 * Integration test for SOAP interface GetOrder operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class GrpcInterfaceGetOrderIntegrationTest extends GetOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class GrpcInterfaceGetOrderIntegrationTest extends GetOrderIntegrationTest {
#end

  Exchange exchange;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testGrpcGetOrder").to("grpc://localhost:{{camelbee.grpc-server.port}}" +
        "/${package}.order.grpc.OrderService" +
        "?method=GetOrder" +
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

#if( $backendRestOperations.contains("GEO") || $backendSoapOperations.contains("GEO") || $backendGrpcOperations.contains("GEO"))
      wireMock.resetRequests();
#end

  }

  private static Stream<Arguments> getOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderSuccessParameters")
  void given_ValidOrderId_When_GetOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderSuccessScenario();

    var result = callTestRoute(fileName, transactionId);

    ${package}.order.grpc.GetOrderResponse getOrderResponse =
        (${package}.order.grpc.GetOrderResponse) result.getMessage().getBody(List.class).get(0);

    assertThat(getOrderResponse.getOrder().getId()).isNotEmpty();
    assertThat(getOrderResponse.getOrder().getOrderDate()).isNotNull();
    assertThat(getOrderResponse.getOrder().getLastUpdateTimestamp()).isNotNull();
    assertThat(getOrderResponse.getOrder().getItemsList()).hasSize(5);
    assertThat(getOrderResponse.getOrder().getItemsList()).allMatch(Objects::nonNull);

    validateGetOrderSuccessScenario(fileName, orderId, salesChannel);
  }


  private static Stream<Arguments> getOrderNotFoundParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_SUCCESS_NOTFOUND_COMBINATION_1, "ONLINE", "111", TXID_FOR_SUCCESS),
        arguments(RequestScenarios.GET_ORDER_SUCCESS_NOTFOUND_COMBINATION_2, "WHOLESALE", "1", TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("getOrderNotFoundParameters")
  void given_InValidOrderIdOrSalesChanel_When_GetOrderRouteCalled_Then_ResultIsNotFound(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderNotFoundScenario();

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();

    validateGetOrderNotFoundScenario(orderId, salesChannel);

  }


  private static Stream<Arguments> getOrderBadPathOrQueryFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_ERROR_NULL_ID, "ONLINE", "", TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("getOrderBadPathOrQueryFromTheInterfaceParameters")
  void given_InValidPathOrHeaderParameters_When_DeleteOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderBadRequestFromTheInterfaceScenario();

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();
    assertThat(statusRuntimeException.getMessage()).contains("ERROR-VALIDATION-001");

    validateBadRequestFromTheInterfaceScenario();

  }


#if($backendRestOperations.contains("GEO"))
  private static Stream<Arguments> getOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_ERROR_REST_400, "ONLINE", "2", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_REST_404, "ONLINE", "3", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_REST_500, "ONLINE", "4", TXID_FOR_REST_500_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderErrorFromTheRestBackendParameters")
  void given_ValidOrderId_When_GetOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderErrorFromTheRestBackendScenario();

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();
    assertThat(statusRuntimeException.getMessage()).contains("ERROR-HTTP-001");

    validateErrorFromTheRestBackendScenario(orderId, salesChannel);
  }
#end

#if($backendSoapOperations.contains("GEO"))
  private static Stream<Arguments> getOrderErrorFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "5", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "6", TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("getOrderErrorFromTheSoapBackendParameters")
  void given_ValidOrderId_When_GetOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderSoapFaultFromTheSoapBackendScenario();

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();
    assertThat(statusRuntimeException.getMessage()).contains("ERROR-SOAP-003");

    validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, salesChannel);

  }
#end

#if($backendGrpcOperations.contains("GEO"))
  private static Stream<Arguments> getOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "1", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.GET_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "1", TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("getOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrderId_When_GetOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderErrorFromTheGrpcBackendScenario();

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();

    validateErrorFromTheGrpcBackendScenario(fileName, orderId, salesChannel);
  }
#end

  private Exchange callTestRoute(String fileName, String transactionId) throws Exception {

    String requestFile = GETORDER_BASE_PATH_API.formatted("grpc") + fileName + ".pb.json";

    String requestJson = readResource(requestFile);

    ProtobufSerDe<${package}.order.grpc.GetOrderRequest> protobufSerDe = new ProtobufSerDe<>(${package}.order.grpc.GetOrderRequest.parser());

    // Convert JSON to GetOrderRequest proto object
    ${package}.order.grpc.GetOrderRequest request = protobufSerDe.deserializeFromJson(requestJson);

    ${package}.order.grpc.GetOrderRequest.Builder builder = ${package}.order.grpc.GetOrderRequest.newBuilder();
    builder.mergeFrom(request);
    builder.setTransactionId(transactionId);

    // Set the proto object in the exchange body
    exchange.getIn().setBody(builder.build());

    return fluentProducerTemplate
        .to("direct:testGrpcGetOrder")
        .withExchange(exchange)
        .send();
  }
}
