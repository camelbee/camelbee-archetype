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
import ${package}.itest.CreateOrdersBatchIntegrationTest;
import ${package}.utils.testdata.CreateOrdersBatchDomainTestDataProducer.RequestScenarios;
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
 * Integration test for SOAP interface CreateOrdersBatch operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class GrpcInterfaceCreateOrdersBatchIntegrationTest extends CreateOrdersBatchIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class GrpcInterfaceCreateOrdersBatchIntegrationTest extends CreateOrdersBatchIntegrationTest {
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
    routeDefinition.from("direct:testGrpcCreateOrdersBatch").to("grpc://localhost:{{camelbee.grpc-server.port}}" +
        "/${package}.order.grpc.OrderService" +
        "?method=CreateOrdersBatch" +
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

#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO"))
      wireMock.resetRequests();
#end

  }

  private static Stream<Arguments> createOrdersBatchSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchSuccessParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName,
      String transactionId) throws Exception {

    setupCreateOrdersBatchSuccessScenario();

    var result = callTestRoute(fileName, transactionId);

    ${package}.order.grpc.CreateOrdersBatchResponse createOrdersBatchResponse =
        (${package}.order.grpc.CreateOrdersBatchResponse) result.getMessage().getBody(List.class).get(0);

    assertThat(createOrdersBatchResponse).isNotNull();
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
    assertThat(createOrdersBatchResponse.getOrdersList()).hasSize(3);
#end

    validateCreateOrdersBatchSuccessScenario();
  }


  private static Stream<Arguments> createOrderBatchBadRequestFromTheInterfaceParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrderBatchBadRequestFromTheInterfaceParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName,
      String transactionId) throws Exception {

    setupCreateOrdersBatchBadRequestFromTheInterfaceScenario(interfaceRetryCount, true);

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();
    assertThat(statusRuntimeException.getMessage()).contains("ERROR-VALIDATION-001");

    validateCreateOrdersBatchBadRequestFromTheInterfaceScenario();
  }

#if($backendRestOperations.contains("CRO"))
  private static Stream<Arguments> createOrdersBatchErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, TXID_FOR_REST_500_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName,
      String transactionId) throws Exception {

    setupCreateOrdersBatchErrorFromTheRestBackendScenario(interfaceRetryCount, true);

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();
    assertThat(statusRuntimeException.getMessage()).contains("ERROR-HTTP-001");

    validateCreateOrdersBatchErrorFromTheRestBackendScenario(interfaceRetryCount);
  }
#end

#if($backendSoapOperations.contains("CRO"))
  private static Stream<Arguments> createOrderBatchSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrderBatchSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName,
      String transactionId) throws Exception {

    setupCreateOrdersBatchSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, true);

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();
    assertThat(statusRuntimeException.getMessage()).contains("ERROR-SOAP-003");

    validateCreateOrdersBatchSoapFaultFromTheSoapBackendScenario(interfaceRetryCount);
  }
#end

#if($backendGrpcOperations.contains("CRO"))
  private static Stream<Arguments> createOrdersBatchErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrdersBatchErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName,
      String transactionId) throws Exception {

    setupCreateOrdersBatchErrorFromTheGrpcBackendScenario(interfaceRetryCount, true);

    var result = callTestRoute(fileName, transactionId);

    StatusRuntimeException statusRuntimeException = result.getException(StatusRuntimeException.class);

    assertThat(statusRuntimeException.getMessage()).isNotEmpty();

    validateCreateOrdersBatchErrorFromTheGrpcBackendScenario(interfaceRetryCount);
  }
#end

  private Exchange callTestRoute(String fileName, String transactionId) throws Exception {

    String requestFile = CREATEORDERSBATCH_BASE_PATH_API.formatted("grpc") + fileName + ".pb.json";

    String requestJson = readResource(requestFile);

    ProtobufSerDe<${package}.order.grpc.CreateOrdersBatchRequest> protobufSerDe = new ProtobufSerDe<>(${package}.order.grpc.CreateOrdersBatchRequest
        .parser());

    // Convert JSON to CreateOrdersBatchRequest proto object
    ${package}.order.grpc.CreateOrdersBatchRequest request = protobufSerDe.deserializeFromJson(requestJson);

    ${package}.order.grpc.CreateOrdersBatchRequest.Builder builder = ${package}.order.grpc.CreateOrdersBatchRequest.newBuilder();
    builder.mergeFrom(request);
    builder.setTransactionId(transactionId);

    // Set the proto object in the exchange body
    exchange.getIn().setBody(builder.build());

    return fluentProducerTemplate
        .to("direct:testGrpcCreateOrdersBatch")
        .withExchange(exchange)
        .send();
  }

}
