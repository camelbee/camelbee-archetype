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

import ${package}.itest.GetOrderIntegrationTest;
import ${package}.model.api.soap.GetOrderResponse;
import ${package}.utils.testdata.GetOrderDomainTestDataProducer.RequestScenarios;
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
 * Integration test for SOAP interface GetOrder operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class SoapInterfaceGetOrderIntegrationTest extends GetOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class SoapInterfaceGetOrderIntegrationTest extends GetOrderIntegrationTest {
#end

  static final String ORDER_BASE_URL = "/soap/order-soap-service/v1";

  Exchange exchange;

  Map<String, Object> defaultHeaders;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testSoapGetOrder").to(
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

  @XmlRootElement(name = "GetOrderResponse", namespace = "http://www.camelbee.io/orders/")
  static class ExtendedGetOrderResponse extends GetOrderResponse {
    // No additional fields or methods are required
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

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isIn(200, 201);

    SOAPBody soapBody = convertToSoapBody(result.getMessage().getBody(String.class));

    ExtendedGetOrderResponse response = extractSoapResponse(soapBody, ExtendedGetOrderResponse.class,
        "http://www.camelbee.io/orders/", "GetOrderResponse");

    assertThat(response.getReturn().getId()).isNotEmpty();
    assertThat(response.getReturn().getOrderDate()).isNotNull();
    assertThat(response.getReturn().getLastUpdateTimestamp()).isNotNull();
    assertThat(response.getReturn().getItems().getItem()).hasSize(5);
    assertThat(response.getReturn().getItems().getItem()).allMatch(Objects::nonNull);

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

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end);

    SOAPBody soapBody = convertToSoapBody(result.getMessage().getBody(String.class));

    SOAPFault soapFault = soapBody.getFault();

    assertThat(soapFault.getFaultString()).isNotEmpty();
    assertThat(soapFault.getFaultCode()).isEqualTo("soap:Server");

    validateGetOrderNotFoundScenario(orderId, salesChannel);

  }


  private static Stream<Arguments> createOrderBadRequestFromTheCxfInterfaceParameters() {
    return Stream.of(
        arguments("getorder-interface-invalidxmlbody-error-400-request", "ONLINE", "", TXID_FOR_SUCCESS)
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("createOrderBadRequestFromTheCxfInterfaceParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_CxfInterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String transactionId) throws Exception {

    setupGetOrderBadRequestFromTheCxfInterfaceScenario();

    var result = callTestRoute(fileName, transactionId);

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end);

    SOAPBody soapBody = convertToSoapBody(result.getMessage().getBody(String.class));

    SOAPFault soapFault = soapBody.getFault();

    assertThat(soapFault.getFaultString()).isNotEmpty();
    assertThat(soapFault.getFaultCode()).isEqualTo("soap:Client");

    validateBadRequestFromTheCxfInterfaceScenario();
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

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end);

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

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end);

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

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end);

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

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(#if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end);

    validateErrorFromTheGrpcBackendScenario(fileName, orderId, salesChannel);
  }
#end

  private Exchange callTestRoute(String fileName,String transactionId) throws Exception {
    Map<String, Object> headers = new HashMap<>(defaultHeaders);
    headers.put(CONTENT_TYPE, APPLICATION_XML);
    headers.put("transactionId", transactionId);

    exchange.getIn().setHeaders(headers);

    String requestFile = GETORDER_BASE_PATH_API.formatted("soap") + fileName + ".xml";

    String orderXml = readResource(requestFile);

    exchange.getIn().setBody(orderXml);

    return fluentProducerTemplate
        .to("direct:testSoapGetOrder")
        .withExchange(exchange)
        .send();
  }
}
