#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.apache.camel.Exchange.CONTENT_TYPE;
import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;

#if($interfaceRestDetails.contains("JSON"))
import static ${package}.constants.Constants.APPLICATION_JSON;
#end
#if($interfaceRestDetails.contains("XML"))
import static ${package}.constants.Constants.APPLICATION_XML;
#end
#if($interfaceRestDetails.contains("PROTO"))
import static ${package}.constants.Constants.APPLICATION_PROTOBUF;
#end
#if($interfaceRestDetails.contains("AVRO"))
import static ${package}.constants.Constants.APPLICATION_AVRO;
#end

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
 * Integration test for REST interface DeleteOrder operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class RestInterfaceDeleteOrderIntegrationTest extends DeleteOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class RestInterfaceDeleteOrderIntegrationTest extends DeleteOrderIntegrationTest {
#end

  static final String ORDER_BASE_URL = "/camelbee-service/orders";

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
    routeDefinition.from("direct:testRestDeleteOrder").to(
#if( $framework.equals("SPRINGBOOT"))
      "http:localhost:{{local.server.port}}" + ORDER_BASE_URL + "?throwExceptionOnFailure=false");
#elseif( $framework.equals("QUARKUS"))
      "http:localhost:{{quarkus.http.test-port}}" + ORDER_BASE_URL + "?throwExceptionOnFailure=false");
#end


    modelContext.addRouteDefinition(routeDefinition);

    defaultHeaders = Map.of(
        HttpHeaders.ACCEPT, "*/*",
        "CamelHttpMethod", "DELETE",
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

#set( $first = true )

  private static Stream<Arguments> deleteOrderSuccessParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_1, "ONLINE", "1", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NO_CONTENT.value()#elseif( $framework.equals("QUARKUS"))Status.NO_CONTENT.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_2, "ONLINE", "2", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NO_CONTENT.value()#elseif( $framework.equals("QUARKUS"))Status.NO_CONTENT.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_3, "ONLINE", "3", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NO_CONTENT.value()#elseif( $framework.equals("QUARKUS"))Status.NO_CONTENT.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_SUCCESS_ID_4, "ONLINE", "4", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NO_CONTENT.value()#elseif( $framework.equals("QUARKUS"))Status.NO_CONTENT.getStatusCode()#end, TXID_FOR_SUCCESS)
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderSuccessParameters")
  void given_ValidOrderId_When_ListOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupDeleteOrderSuccessScenario(fileName);

#if( $interfaceRestDetails.contains("OAUTH"))
    var result = callTestRoute(salesChannel, orderId,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(salesChannel, orderId,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateDeleteOrderSuccessScenario(fileName, orderId, salesChannel);
  }

#set( $first = true )

  private static Stream<Arguments> deleteOrderBadPathOrQueryFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments("deleteorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("deleteorder-emptysaleschannel-error-400-request", "", "1", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("deleteorder-invalidsaleschannel-error-400-request", "AONLINE", "1", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ), 
#end
        arguments("deleteorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("deleteorder-emptysaleschannel-error-400-request", "", "1", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("deleteorder-invalidsaleschannel-error-400-request", "AONLINE", "1", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments("deleteorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("deleteorder-emptysaleschannel-error-400-request", "", "1", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("deleteorder-invalidsaleschannel-error-400-request", "AONLINE", "1", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments("deleteorder-invalidorderid-error-404-request", "ONLINE", "nonnumeric", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("deleteorder-emptysaleschannel-error-400-request", "", "1", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("deleteorder-invalidsaleschannel-error-400-request", "AONLINE", "1", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("deleteOrderBadPathOrQueryFromTheInterfaceParameters")
  void given_InValidPathOrHeaderParameters_When_DeleteOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupDeleteOrderBadRequestFromTheInterfaceScenario(interfaceRetryCount, true);

#if( $interfaceRestDetails.contains("OAUTH"))
    var result = callTestRoute(salesChannel, orderId,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(salesChannel, orderId,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateBadRequestFromTheInterfaceScenario();
  }

#set( $first = true )

  private static Stream<Arguments> deleteOrderEmptyPathParameterFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments("deleteorder-emptyorderId-error-404-request", "ONLINE", "", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.METHOD_NOT_ALLOWED.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_SUCCESS)
    #set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ), 
#end
        arguments("deleteorder-emptyorderId-error-404-request", "ONLINE", "", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.METHOD_NOT_ALLOWED.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments("deleteorder-emptyorderId-error-404-request", "ONLINE", "", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.METHOD_NOT_ALLOWED.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments("deleteorder-emptyorderId-error-404-request", "ONLINE", "", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.METHOD_NOT_ALLOWED.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_SUCCESS)
#end
    );
  }

  /*
  DELETE to /orders/ without orderId maps to the base /orders path, which only supports POST here.
  SpringBoot's dispatcher resolves this to 405 (Method Not Allowed); on Quarkus (Vert.x-based REST DSL
  routing), Camel 4.21+ resolves the same path/method mismatch to 404 (Not Found) instead.
  */
## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("deleteOrderEmptyPathParameterFromTheInterfaceParameters")
  void given_EmptyPathParameter_When_DeleteOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupDeleteOrderEmptyPathParameterFromTheInterfaceScenario(false);

#if( $interfaceRestDetails.contains("OAUTH"))
    var result = callTestRoute(salesChannel, orderId,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(salesChannel, orderId,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateEmptyPathParameterFromTheInterfaceScenario();
  }


#if($backendRestOperations.contains("DEO"))
    #set( $first = true )

  private static Stream<Arguments> deleteOrderErrorFromTheRestBackendParameters() {
    return Stream.of(
        #if($interfaceRestDetails.contains("JSON"))
      arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_REST_400_ERROR),
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_REST_404_ERROR),
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_REST_500_ERROR)
    #set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_REST_400_ERROR),
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_REST_404_ERROR),
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_REST_400_ERROR),
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_REST_404_ERROR),
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_400, "ONLINE", "5", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_REST_400_ERROR),
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_404, "ONLINE", "6", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_REST_404_ERROR),
    arguments(RequestScenarios.DELETE_ORDER_ERROR_REST_500, "ONLINE", "7", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_REST_500_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("deleteOrderErrorFromTheRestBackendParameters")
  void given_ValidOrderId_When_ListOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupDeleteOrderErrorFromTheRestBackendScenario(interfaceRetryCount, true);

#if( $interfaceRestDetails.contains("OAUTH"))
      var result = callTestRoute(salesChannel, orderId,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(salesChannel, orderId,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateErrorFromTheRestBackendScenario(orderId, salesChannel, interfaceRetryCount);
  }
#end


#if($backendSoapOperations.contains("DEO"))
#set( $first = true )

  private static Stream<Arguments> deleteOrderErrorFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_SERVER_ERROR)
    #set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_CLIENT_ERROR, "ONLINE", "8", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_SOAP_SERVER_ERROR, "ONLINE", "9", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_SERVER_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("deleteOrderErrorFromTheSoapBackendParameters")
  void given_ValidOrderId_When_ListOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupDeleteOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, true);

#if( $interfaceRestDetails.contains("OAUTH"))
    var result = callTestRoute(salesChannel, orderId,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(salesChannel, orderId,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, salesChannel, interfaceRetryCount);
  }
#end


#if($backendGrpcOperations.contains("DEO"))
#set( $first = true )

  private static Stream<Arguments> deleteOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_GRPC_INTERNAL_ERROR)
    #set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "5", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_NOTFOUND, "ONLINE", "6", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.DELETE_ORDER_ERROR_GRPC_INTERNAL, "ONLINE", "7", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("deleteOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrderId_When_ListOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupDeleteOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, true);

#if( $interfaceRestDetails.contains("OAUTH"))
    var result = callTestRoute(salesChannel, orderId,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(salesChannel, orderId,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateErrorFromTheGrpcBackendScenario(fileName, orderId, salesChannel, interfaceRetryCount);
  }
#end

#if($interfaceRestDetails.contains("OAUTH"))
  private Exchange callTestRoute(String salesChannel, String orderId, String contentType, String transactionId, boolean withAccessToken, String clientId, String clientSecret) throws Exception {
    Map<String, Object> headers = new HashMap<>(defaultHeaders);
    headers.put("salesChannel", salesChannel);
    headers.put(Exchange.HTTP_PATH, "/" + orderId);
    headers.put(HttpHeaders.ACCEPT, contentType);
    headers.put("transactionId", transactionId);

    if(withAccessToken) {
      // Add the Authorization header with the Bearer token
      headers.put("Authorization", "Bearer " + obtainAccessToken(clientId, clientSecret));
    }

    exchange.getIn().setHeaders(headers);
    exchange.getIn().setBody(null);

    return fluentProducerTemplate
        .to("direct:testRestDeleteOrder")
        .withExchange(exchange)
        .send();
  }
#else
  private Exchange callTestRoute(String salesChannel, String orderId, String contentType, String transactionId) throws Exception {
    Map<String, Object> headers = new HashMap<>(defaultHeaders);
    headers.put("salesChannel", salesChannel);
    headers.put(Exchange.HTTP_PATH, "/" + orderId);
    headers.put(HttpHeaders.ACCEPT, contentType);
    headers.put("transactionId", transactionId);

    exchange.getIn().setHeaders(headers);
    exchange.getIn().setBody(null);

    return fluentProducerTemplate
        .to("direct:testRestDeleteOrder")
        .withExchange(exchange)
        .send();
  }
#end
}
