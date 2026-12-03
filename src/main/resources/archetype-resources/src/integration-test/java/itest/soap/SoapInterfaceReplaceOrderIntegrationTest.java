#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.soap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.apache.camel.Exchange.CONTENT_TYPE;
import static ${package}.constants.Constants.APPLICATION_XML;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

import ${package}.itest.ReplaceOrderIntegrationTest;
import ${package}.model.api.soap.ReplaceOrderResponse;
import ${package}.utils.testdata.ReplaceOrderDomainTestDataProducer.RequestScenarios;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.soap.SOAPBody;
import jakarta.xml.soap.SOAPFault;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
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
class SoapInterfaceReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class SoapInterfaceReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
#end

  static final String ORDER_BASE_URL = "/soap/order-soap-service/v1";

  Exchange exchange;

  Map<String, Object> defaultHeaders;

  @XmlRootElement(name = "ReplaceOrderResponse", namespace = "http://www.camelbee.io/orders/")
  static class ExtendedReplaceOrderResponse extends ReplaceOrderResponse {
    // No additional fields or methods are required
  }

  /*
   * This SOAP service operates with a single attempt policy (no retries).
   * If the endpoint call fails, the error is immediately returned to the client.
   */
  private final int interfaceRetryCount = 1;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testSoapReplaceOrder").to(
#if( $framework.equals("SPRINGBOOT"))
      "http:localhost:{{local.server.port}}" + ORDER_BASE_URL + "?throwExceptionOnFailure=false");
#elseif( $framework.equals("QUARKUS"))
      "http:localhost:{{quarkus.http.test-port}}" + ORDER_BASE_URL + "?throwExceptionOnFailure=false");
#end


    modelContext.addRouteDefinition(routeDefinition);

    super.setup();

    defaultHeaders = Map.of(
        HttpHeaders.ACCEPT, "*/*",
        "CamelHttpMethod", "POST",
        "CamelHttpCharacterEncoding", "UTF-8",
        "transactionId", UUID.randomUUID().toString());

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

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isIn(200, 201);

    SOAPBody soapBody = convertToSoapBody(result.getMessage().getBody(String.class));

    ExtendedReplaceOrderResponse response = extractSoapResponse(soapBody, ExtendedReplaceOrderResponse.class,
        "http://www.camelbee.io/orders/", "ReplaceOrderResponse");

#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
    assertThat(response.getReturn().getId()).isNotEmpty();
    // orderDate/lastUpdateTimestamp nullity depends on which backend's response wins the
    // central route's fan-out (SQL/JPA/MOCK echo the original request body untouched, so these
    // stay null; REST/SOAP/GRPC round-trip to a real backend that returns them populated) --
    // not a property this shared assertion can pin down for every backend combination.
    assertThat(response.getReturn().getItems().getItem()).hasSize(10);
    assertThat(response.getReturn().getItems().getItem()).allMatch(Objects::nonNull);
#end

    validateReplaceOrderSuccessScenario(fileName, orderId);
  }

  private static Stream<Arguments> replaceOrderBadRequestFromTheCxfInterfaceParameters() {
    return Stream.of(
        arguments("replaceorder-interface-invalidxmlbody-error-400-request", "5", TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderBadRequestFromTheCxfInterfaceParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_CxfInterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String orderId,
     String transactionId) throws Exception {

    setupReplaceOrderBadRequestFromTheCxfInterfaceScenario();

    var result = callTestRoute(fileName, transactionId);

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end);

    SOAPBody soapBody = convertToSoapBody(result.getMessage().getBody(String.class));

    SOAPFault soapFault = soapBody.getFault();

    assertThat(soapFault.getFaultString()).isNotEmpty();
    assertThat(soapFault.getFaultCode()).isEqualTo("soap:Client");

    validateBadRequestFromTheCxfInterfaceScenario(orderId);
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

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end);

    SOAPBody soapBody = convertToSoapBody(result.getMessage().getBody(String.class));

    SOAPFault soapFault = soapBody.getFault();

    assertThat(soapFault.getFaultString()).isNotEmpty();
    assertThat(soapFault.getFaultCode()).isEqualTo("soap:Server");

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

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end);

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

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end);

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

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end);

    validateErrorFromTheGrpcBackendScenario(fileName, orderId, interfaceRetryCount);

  }
#end

  private Exchange callTestRoute(String fileName,String transactionId) throws Exception {
    Map<String, Object> headers = new HashMap<>(defaultHeaders);
    headers.put(CONTENT_TYPE, APPLICATION_XML);
    headers.put("transactionId", transactionId);

    exchange.getIn().setHeaders(headers);

    String requestFile = REPLACEORDER_BASE_PATH_API.formatted("soap") + fileName + ".xml";

    String orderXml = readResource(requestFile);

    exchange.getIn().setBody(orderXml);

    return fluentProducerTemplate
        .to("direct:testSoapReplaceOrder")
        .withExchange(exchange)
        .send();
  }

}
