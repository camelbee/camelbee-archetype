#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.graphql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.apache.camel.Exchange.CONTENT_TYPE;
import static ${package}.constants.Constants.APPLICATION_JSON;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import ${package}.utils.JsonSerDe;
import ${package}.itest.GetOrderIntegrationTest;
import ${package}.utils.testdata.GetOrderDomainTestDataProducer.RequestScenarios;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
 * Integration test for REST interface GetOrder operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class GraphqlInterfaceGetOrderIntegrationTest extends GetOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class GraphqlInterfaceGetOrderIntegrationTest extends GetOrderIntegrationTest {
#end

  static final String ORDER_BASE_URL = "/graphql";

  Exchange exchange;

  Map<String, Object> defaultHeaders;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testGraphqlGetOrder").to(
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
  void given_ValidOrderId_When_ListOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderSuccessScenario();

#if( $interfaceGraphqlDetails.contains("OAUTH"))
    var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

    validateGrapqhqlOrder(result);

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

#if( $interfaceGraphqlDetails.contains("OAUTH"))
    var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

    validateGetOrderNotFoundScenario(orderId, salesChannel);
  }


  private static Stream<Arguments> getOrderBadPathOrQueryFromTheInterfaceParameters() {
    return Stream.of(
        arguments("getorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", TXID_FOR_SUCCESS),
        arguments("getorder-emptysaleschannel-error-400-request", "", "1", TXID_FOR_SUCCESS),
        arguments("getorder-invalidsaleschannel-error-400-request", "AONLINE", "1", TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("getOrderBadPathOrQueryFromTheInterfaceParameters")
  void given_InValidPathOrHeaderParameters_When_GetOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderBadRequestFromTheInterfaceScenario();

#if( $interfaceGraphqlDetails.contains("OAUTH"))
    var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

    validateBadRequestFromTheInterfaceScenario();
  }


  private static Stream<Arguments> getOrderEmptyPathParameterFromTheInterfaceParameters() {
    return Stream.of(
        arguments("getorder-emptyorderId-error-404-request", "ONLINE", " ", TXID_FOR_SUCCESS)
    );
  }

  /*
  Returns 404 at Camel REST DSL layer, bypassing RestConsumerRoute processing
  */
## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("getOrderEmptyPathParameterFromTheInterfaceParameters")
  void given_EmptyPathParameter_When_GetOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderEmptyPathParameterFromTheInterfaceScenario();

#if( $interfaceGraphqlDetails.contains("OAUTH"))
    var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

    validateEmptyPathParameterFromTheInterfaceScenario();
  }

#if($backendRestOperations.contains("GEO"))

  private static Stream<Arguments> getOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_REST_500_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("getOrderErrorFromTheRestBackendParameters")
  void given_ValidOrderId_When_ListOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderErrorFromTheRestBackendScenario();

#if( $interfaceGraphqlDetails.contains("OAUTH"))
      var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

    validateErrorFromTheRestBackendScenario(orderId, salesChannel);
  }
#end


#if($backendSoapOperations.contains("GEO"))

  private static Stream<Arguments> getOrderErrorFromTheSoapBackendParameters() {
    return Stream.of(
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.GET_ORDER_SUCCESS, "ONLINE", "1", TXID_FOR_SOAP_SERVER_ERROR)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("getOrderErrorFromTheSoapBackendParameters")
  void given_ValidOrderId_When_ListOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderSoapFaultFromTheSoapBackendScenario();

#if( $interfaceGraphqlDetails.contains("OAUTH"))
    var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, transactionId);
#end
    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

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
  void given_ValidOrderId_When_ListOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderErrorFromTheGrpcBackendScenario();

#if( $interfaceGraphqlDetails.contains("OAUTH"))
    var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

    validateErrorFromTheGrpcBackendScenario(fileName, orderId, salesChannel);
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

    String requestFile = GETORDER_BASE_PATH_API.formatted("graphql") + fileName + ".json";

    setBody(exchange, "json", requestFile);

    return fluentProducerTemplate
        .to("direct:testGraphqlGetOrder")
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

    String requestFile = GETORDER_BASE_PATH_API.formatted("graphql") + fileName + ".json";

    setBody(exchange, "json", requestFile);

    return fluentProducerTemplate
        .to("direct:testGraphqlGetOrder")
        .withExchange(exchange)
        .send();
  }
#end


  private void validateGrapqhqlOrder(Exchange result) throws Exception {

    // Parse and extract just the order data as JSON string
    JsonNode root = getObjectMapper().readTree(result.getMessage().getBody(String.class));

    // Validate there are no GraphQL errors
    if (root.has("errors") && !root.path("errors").isEmpty()) {
      fail("GraphQL errors found: " + root.path("errors").toString());
    }

    String orderJsonString = root.path("data").path("order").toString();

    JsonSerDe<${package}.model.api.graphql.Order> jsonOrderSerDe = new JsonSerDe<>(new TypeReference<${package}.model.api.graphql.Order>() {});

    // Use your JsonSerDe to deserialize
    ${package}.model.api.graphql.Order createdOrder = jsonOrderSerDe.deserialize(orderJsonString);

    List<String> itemIds = createdOrder.getItems().stream().map(${package}.model.api.graphql.OrderItem::getId).toList();

    assertThat(createdOrder.getId()).isNotEmpty();
    assertThat(createdOrder.getOrderDate()).isNotNull();
    assertThat(createdOrder.getLastUpdateTimestamp()).isNotNull();
    assertThat(itemIds).hasSize(5);
    assertThat(itemIds).allMatch(Objects::nonNull);

  }


  private void validateGrapqhqlErrorExists(Exchange result) throws Exception {

    // Parse and extract just the order data as JSON string
    JsonNode root = getObjectMapper().readTree(result.getMessage().getBody(String.class));

    // Validate there are no GraphQL errors
    if (!root.has("errors") || root.path("errors").isEmpty()) {
      fail("GraphQL errors not found");
    }

  }
}
