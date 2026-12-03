#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.graphql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.assertj.core.api.Assertions.fail;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import ${package}.utils.JsonSerDe;
import static org.apache.camel.Exchange.CONTENT_TYPE;
import static ${package}.constants.Constants.APPLICATION_JSON;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import ${package}.itest.DeleteOrderIntegrationTest;
import ${package}.utils.testdata.DeleteOrderDomainTestDataProducer.RequestScenarios;
import java.util.HashMap;
import java.util.Map;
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
 * Integration test for REST interface DeleteOrder operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class GraphqlInterfaceDeleteOrderIntegrationTest extends DeleteOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class GraphqlInterfaceDeleteOrderIntegrationTest extends DeleteOrderIntegrationTest {
#end

  static final String ORDER_BASE_URL = "/graphql";

  Exchange exchange;

  Map<String, Object> defaultHeaders;

  /*
   * This REST service implements a single-attempt policy (no retries).
   * If the endpoint call fails, the error is immediately returned to the client.
   */
  private final int interfaceRetryCount = 1;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testGraphqlDeleteOrder").to(
#if( $framework.equals("SPRINGBOOT"))
      "http:localhost:{{local.server.port}}" + ORDER_BASE_URL + "?throwExceptionOnFailure=false");
#elseif( $framework.equals("QUARKUS"))
      "http:localhost:{{quarkus.http.test-port}}" + ORDER_BASE_URL + "?throwExceptionOnFailure=false");
#end


    modelContext.addRouteDefinition(routeDefinition);

    defaultHeaders = Map.of(
        HttpHeaders.ACCEPT, "*/*",
        "CamelHttpMethod", "POST",
        "CamelHttpCharacterEncoding", "UTF-8");

    super.setup();

  }

  @BeforeEach
  public void setupEndpoints() throws Exception {
    exchange = ExchangeBuilder.anExchange(camelContext).build();

#if( $backendRestOperations.contains("DEO") || $backendSoapOperations.contains("DEO") || $backendGrpcOperations.contains("DEO"))
      wireMock.resetRequests();
#end

  }


  private static Stream<Arguments> deleteOrderSuccessParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_1, "ONLINE", "1", TXID_FOR_SUCCESS)
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderSuccessParameters")
  void given_ValidOrderId_When_ListOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupDeleteOrderSuccessScenario(fileName);

#if( $interfaceGraphqlDetails.contains("OAUTH"))
    var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

    validateDeleteOrderSuccessScenario(fileName, orderId, salesChannel);
  }


  private static Stream<Arguments> deleteOrderBadPathOrQueryFromTheInterfaceParameters() {
    return Stream.of(
        arguments("deleteorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", TXID_FOR_SUCCESS),
        arguments("deleteorder-emptysaleschannel-error-400-request", "", "1", TXID_FOR_SUCCESS),
        arguments("deleteorder-invalidsaleschannel-error-400-request", "AONLINE", "1", TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("deleteOrderBadPathOrQueryFromTheInterfaceParameters")
  void given_InValidPathOrHeaderParameters_When_DeleteOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupDeleteOrderBadRequestFromTheInterfaceScenario(interfaceRetryCount, true);

#if( $interfaceGraphqlDetails.contains("OAUTH"))
    var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

    validateGrapqhqlErrorExists(result);

    validateBadRequestFromTheInterfaceScenario();
  }


  private static Stream<Arguments> deleteOrderEmptyPathParameterFromTheInterfaceParameters() {
    return Stream.of(
        arguments("deleteorder-emptyorderId-error-404-request", "ONLINE", "", TXID_FOR_SUCCESS)
    );
  }

  /*
  Returns 404 at Camel REST DSL layer, bypassing RestConsumerRoute processing
  */
## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("deleteOrderEmptyPathParameterFromTheInterfaceParameters")
  void given_EmptyPathParameter_When_DeleteOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupDeleteOrderEmptyPathParameterFromTheInterfaceScenario(true);

#if( $interfaceGraphqlDetails.contains("OAUTH"))
    var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

    validateGrapqhqlErrorExists(result);

    validateEmptyPathParameterFromTheInterfaceScenario();
  }


#if($backendRestOperations.contains("DEO"))

  private static Stream<Arguments> deleteOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", TXID_FOR_REST_500_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheRestBackendParameters")
  void given_ValidOrderId_When_ListOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupDeleteOrderErrorFromTheRestBackendScenario(interfaceRetryCount, true);

#if( $interfaceGraphqlDetails.contains("OAUTH"))
      var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

    validateGrapqhqlErrorExists(result);

    validateErrorFromTheRestBackendScenario(orderId, salesChannel, interfaceRetryCount);
  }
#end

#if($backendSoapOperations.contains("DEO"))
  private static Stream<Arguments> deleteOrderErrorFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("deleteOrderErrorFromTheSoapBackendParameters")
  void given_ValidOrderId_When_ListOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupDeleteOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, true);

#if( $interfaceGraphqlDetails.contains("OAUTH"))
    var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

    validateGrapqhqlErrorExists(result);

    validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, salesChannel, interfaceRetryCount);
  }
#end

#if($backendGrpcOperations.contains("DEO"))

  private static Stream<Arguments> deleteOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", TXID_FOR_GRPC_INTERNAL_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("deleteOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrderId_When_ListOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupDeleteOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, true);

#if( $interfaceGraphqlDetails.contains("OAUTH"))
    var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

    validateGrapqhqlErrorExists(result);

    validateErrorFromTheGrpcBackendScenario(fileName, orderId, salesChannel, interfaceRetryCount);
  }
#end

#if($interfaceGraphqlDetails.contains("OAUTH"))
  private Exchange callTestRoute(String fileName, String transactionId, boolean withAccessToken, String clientId, String clientSecret) throws Exception {
    Map<String, Object> headers = new HashMap<>(defaultHeaders);
    headers.put(CONTENT_TYPE, APPLICATION_JSON);
    headers.put(HttpHeaders.ACCEPT, APPLICATION_JSON);
    headers.put("transactionId", transactionId);

    if(withAccessToken) {
      // Add the Authorization header with the Bearer token
      headers.put("Authorization", "Bearer " + obtainAccessToken(clientId, clientSecret));
    }

    exchange.getIn().setHeaders(headers);

    String requestFile = DELETEORDER_BASE_PATH_API.formatted("graphql") + fileName + ".json";

    setBody(exchange, "json", requestFile);

    return fluentProducerTemplate
        .to("direct:testGraphqlDeleteOrder")
        .withExchange(exchange)
        .send();
  }
#else
  private Exchange callTestRoute(String fileName, String transactionId) throws Exception {
    Map<String, Object> headers = new HashMap<>(defaultHeaders);
    headers.put(CONTENT_TYPE, APPLICATION_JSON);
    headers.put(HttpHeaders.ACCEPT, APPLICATION_JSON);
    headers.put("transactionId", transactionId);

    exchange.getIn().setHeaders(headers);

    String requestFile = DELETEORDER_BASE_PATH_API.formatted("graphql") + fileName + ".json";

    setBody(exchange, "json", requestFile);

    return fluentProducerTemplate
        .to("direct:testGraphqlDeleteOrder")
        .withExchange(exchange)
        .send();
  }
#end

  private void validateGrapqhqlErrorExists(Exchange result) throws Exception {

    // Parse and extract just the order data as JSON string
    JsonNode root = getObjectMapper().readTree(result.getMessage().getBody(String.class));

    // Validate there are no GraphQL errors
    if (!root.has("errors") || root.path("errors").isEmpty()) {
      fail("GraphQL errors not found");
    }

  }
}
