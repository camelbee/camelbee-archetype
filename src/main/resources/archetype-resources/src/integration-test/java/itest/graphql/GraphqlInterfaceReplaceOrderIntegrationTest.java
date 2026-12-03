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
import static org.apache.camel.Exchange.CONTENT_TYPE;
import static ${package}.constants.Constants.APPLICATION_JSON;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import ${package}.utils.JsonSerDe;
import ${package}.itest.ReplaceOrderIntegrationTest;
import ${package}.utils.testdata.ReplaceOrderDomainTestDataProducer.RequestScenarios;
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
 * Integration test for REST interface ReplaceOrder operation.
 */

#if( $framework.equals("SPRINGBOOT"))
  class GraphqlInterfaceReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
    @QuarkusTest
    @TestProfile(IntegrationTestProfile.class)
    public class GraphqlInterfaceReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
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
    routeDefinition.from("direct:testGraphqlReplaceOrder").to(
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

#if($interfaceGraphqlDetails.contains("OAUTH"))
    var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
      validateGrapqhqlOrder(result);
#end

    validateReplaceOrderSuccessScenario(fileName, orderId);

  }


  private static Stream<Arguments> replaceOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
        arguments("replaceorder-interface-invaliddate-error-400-request", "5", #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, false, TXID_FOR_SUCCESS),
        arguments("replaceorder-interface-invalidjsonbody-error-400-request", "5", #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, false, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, true, TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderBadRequestFromTheInterfaceParameters")
  void given_InValidOrder_When_ReplaceOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String orderId,
      int httpStatus, boolean globalErrorHandlerUsed, String transactionId) throws Exception {

    setupReplaceOrderBadRequestFromTheInterfaceScenario(fileName, interfaceRetryCount, globalErrorHandlerUsed);

#if($interfaceGraphqlDetails.contains("OAUTH"))
      var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
      var result = callTestRoute(fileName, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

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

#if($interfaceGraphqlDetails.contains("OAUTH"))
          var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
        var result = callTestRoute(fileName, transactionId);
#end

        assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

        validateErrorFromTheRestBackendScenario(fileName, orderId, interfaceRetryCount);

      }
#end


#if($backendSoapOperations.contains("REO"))
#set( $first = true )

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

#if($interfaceGraphqlDetails.contains("OAUTH"))
      var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
      var result = callTestRoute(fileName, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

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

#if($interfaceGraphqlDetails.contains("OAUTH"))
      var result = callTestRoute(fileName, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end);

    validateErrorFromTheGrpcBackendScenario(fileName, orderId, interfaceRetryCount);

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

    String requestFile = REPLACEORDER_BASE_PATH_API.formatted("graphql") + fileName + ".json";

    setBody(exchange, "json", requestFile);

    return fluentProducerTemplate
        .to("direct:testGraphqlReplaceOrder")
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

        String requestFile = REPLACEORDER_BASE_PATH_API.formatted("graphql") + fileName + ".json";

        setBody(exchange, "json", requestFile);

        return fluentProducerTemplate
            .to("direct:testGraphqlReplaceOrder")
            .withExchange(exchange)
            .send();
      }
#end


#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
      private void validateGrapqhqlOrder(Exchange result) throws Exception {

        // Parse and extract just the order data as JSON string
        JsonNode root = getObjectMapper().readTree(result.getMessage().getBody(String.class));

        // Validate there are no GraphQL errors
        if (root.has("errors") && !root.path("errors").isEmpty()) {
          fail("GraphQL errors found: " + root.path("errors").toString());
        }

        String orderJsonString = root.path("data").path("replaceOrder").toString();

        JsonSerDe<${package}.model.api.graphql.Order> jsonOrderSerDe = new JsonSerDe<>(new TypeReference<${package}.model.api.graphql.Order>() {
        });

        // Use your JsonSerDe to deserialize
        ${package}.model.api.graphql.Order replacedOrder = jsonOrderSerDe.deserialize(orderJsonString);

        List<String> itemIds = replacedOrder.getItems().stream().map(${package}.model.api.graphql.OrderItem::getId).toList();

        assertThat(replacedOrder.getId()).isNotEmpty();
        assertThat(itemIds).hasSize(10);
        assertThat(itemIds).allMatch(Objects::nonNull);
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
