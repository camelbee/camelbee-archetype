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

#if($interfaceRestDetails.contains("JSON"))
import com.fasterxml.jackson.core.type.TypeReference;
import ${package}.utils.JsonSerDe;
#end
#if($interfaceRestDetails.contains("XML"))
import ${package}.utils.XmlSerDe;
#end
#if($interfaceRestDetails.contains("PROTO"))
import ${package}.utils.ProtobufSerDe;
#end
#if($interfaceRestDetails.contains("AVRO"))
import ${package}.utils.AvroSerDe;
#end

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
 * Integration test for REST interface ReplaceOrder operation.
 */

#if( $framework.equals("SPRINGBOOT"))
  class RestInterfaceReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
    @QuarkusTest
    @TestProfile(IntegrationTestProfile.class)
    public class RestInterfaceReplaceOrderIntegrationTest extends ReplaceOrderIntegrationTest {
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
    routeDefinition.from("direct:testRestReplaceOrder").to(
#if( $framework.equals("SPRINGBOOT"))
      "http:localhost:{{local.server.port}}" + ORDER_BASE_URL + "?throwExceptionOnFailure=false");
#elseif( $framework.equals("QUARKUS"))
      "http:localhost:{{quarkus.http.test-port}}" + ORDER_BASE_URL + "?throwExceptionOnFailure=false");
#end


    modelContext.addRouteDefinition(routeDefinition);

    defaultHeaders = Map.of(
        HttpHeaders.ACCEPT, "*/*",
        "CamelHttpMethod", "PUT",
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

#set( $first = true )

  private static Stream<Arguments> replaceOrderSuccessParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "1", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS)
#else
    arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(1), "1", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NO_CONTENT.value()#elseif( $framework.equals("QUARKUS"))Status.NO_CONTENT.getStatusCode()#end, TXID_FOR_SUCCESS)
#end
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ), 
#end
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(2), "2", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS)
#else
    arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(2), "2", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NO_CONTENT.value()#elseif( $framework.equals("QUARKUS"))Status.NO_CONTENT.getStatusCode()#end, TXID_FOR_SUCCESS)
#end
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ), 
#end
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
        arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(3), "3", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS)
#else
    arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(3), "3", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NO_CONTENT.value()#elseif( $framework.equals("QUARKUS"))Status.NO_CONTENT.getStatusCode()#end, TXID_FOR_SUCCESS)
#end
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ), 
#end
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
       arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(4), "4", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS)
#else
    arguments(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(4), "4", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NO_CONTENT.value()#elseif( $framework.equals("QUARKUS"))Status.NO_CONTENT.getStatusCode()#end, TXID_FOR_SUCCESS)
#end
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("replaceOrderSuccessParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String orderId, String payloadFormat,
      String contentType,
      int httpStatus, String transactionId) throws Exception {

    setupReplaceOrderSuccessScenario(fileName);

#if($interfaceRestDetails.contains("OAUTH"))
    var result = callTestRoute(fileName, orderId, payloadFormat,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, orderId, payloadFormat,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
    switch (payloadFormat) {
#if($interfaceRestDetails.contains("JSON"))
      case "json" -> validateJsonOrder(result);
#end
#if($interfaceRestDetails.contains("XML"))
      case "xml" -> validateXmlOrder(result);
#end
#if($interfaceRestDetails.contains("PROTO"))
      case "proto" -> validateProtoOrder(result);
#end
#if($interfaceRestDetails.contains("AVRO"))
      case "avro" -> validateAvroOrder(result);
#end
      default -> throw new IllegalArgumentException("Unsupported file postfix: " + payloadFormat);
    }
#end

    validateReplaceOrderSuccessScenario(fileName, orderId);

  }

#set( $first = true )

  private static Stream<Arguments> replaceOrderBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments("replaceorder-interface-invaliddate-error-400-request", "5", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("replaceorder-interface-invalidjsonbody-error-400-request", "5", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ), 
#end
        arguments("replaceorder-interface-invalidxmlbody-error-400-request", "5", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS, "5", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderBadRequestFromTheInterfaceParameters")
  void given_InValidOrder_When_ReplaceOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String orderId,
      String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupReplaceOrderBadRequestFromTheInterfaceScenario(fileName, interfaceRetryCount, true);

#if($interfaceRestDetails.contains("OAUTH"))
      var result = callTestRoute(fileName, orderId, payloadFormat,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
      var result = callTestRoute(fileName, orderId, payloadFormat,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateBadRequestFromTheInterfaceScenario(fileName, orderId);
  }



#if($backendRestOperations.contains("REO"))
    #set( $first = true )

private static Stream<Arguments> replaceOrderErrorFromTheRestBackendParameters() {
      return Stream.of(
            #if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_400, "7", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_404, "7", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_REST_500, "7", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_REST_500_ERROR)
#end
    );
      }

## Increment the counter
#set($counter = $counter + 1)
      @ParameterizedTest
      @Order(${counter})
      @MethodSource("replaceOrderErrorFromTheRestBackendParameters")
      void given_ValidOrder_When_ReplaceOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String orderId, String payloadFormat,
          String contentType, int httpStatus, String transactionId) throws Exception {

        setupReplaceOrderErrorFromTheRestBackendScenario(interfaceRetryCount, true);

#if($interfaceRestDetails.contains("OAUTH"))
          var result = callTestRoute(fileName, orderId, payloadFormat,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
        var result = callTestRoute(fileName, orderId, payloadFormat,  contentType, transactionId);
#end

        assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

        validateErrorFromTheRestBackendScenario(fileName, orderId, interfaceRetryCount);

      }
#end


#if($backendSoapOperations.contains("REO"))
#set( $first = true )

  private static Stream<Arguments> replaceOrderSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_CLIENT_ERROR, "6", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_SOAP_SERVER_ERROR, "6", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_SERVER_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String orderId,
      String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupReplaceOrderSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, true);

#if($interfaceRestDetails.contains("OAUTH"))
      var result = callTestRoute(fileName, orderId, payloadFormat,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
      var result = callTestRoute(fileName, orderId, payloadFormat,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateSoapFaultFromTheSoapBackendScenario(fileName, orderId, interfaceRetryCount);

  }
#end


#if($backendGrpcOperations.contains("REO"))
#set( $first = true )

  private static Stream<Arguments> replaceOrderErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INVALIDARGUMENT, "7", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_NOTFOUND, "7", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.REPLACE_ORDER_ERROR_GRPC_INTERNAL, "7", "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("replaceOrderErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String orderId, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupReplaceOrderErrorFromTheGrpcBackendScenario(interfaceRetryCount, true);

#if($interfaceRestDetails.contains("OAUTH"))
      var result = callTestRoute(fileName, orderId, payloadFormat,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, orderId, payloadFormat,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateErrorFromTheGrpcBackendScenario(fileName, orderId, interfaceRetryCount);

  }
#end

#if($interfaceRestDetails.contains("OAUTH"))
  private Exchange callTestRoute(String fileName, String orderId, String payloadFormat, String contentType, String transactionId, boolean withAccessToken, String clientId, String clientSecret) throws Exception {
    Map<String, Object> headers = new HashMap<>(defaultHeaders);
    headers.put(CONTENT_TYPE, contentType);
    headers.put(Exchange.HTTP_PATH, "/" + orderId);
    headers.put(HttpHeaders.ACCEPT, contentType);
    headers.put("transactionId", transactionId);

    if(withAccessToken) {
      // Add the Authorization header with the Bearer token
      headers.put("Authorization", "Bearer " + obtainAccessToken(clientId, clientSecret));
    }

    exchange.getIn().setHeaders(headers);

    String requestFile = REPLACEORDER_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);

    setBody(exchange, payloadFormat, requestFile);

    return fluentProducerTemplate
        .to("direct:testRestReplaceOrder")
        .withExchange(exchange)
        .send();
  }
#else
      private Exchange callTestRoute(String fileName, String orderId, String payloadFormat, String contentType, String transactionId) throws Exception {
        Map<String, Object> headers = new HashMap<>(defaultHeaders);
        headers.put(CONTENT_TYPE, contentType);
        headers.put(Exchange.HTTP_PATH, "/" + orderId);
        headers.put(HttpHeaders.ACCEPT, contentType);
        headers.put("transactionId", transactionId);

        exchange.getIn().setHeaders(headers);

        String requestFile = REPLACEORDER_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);

        setBody(exchange, payloadFormat, requestFile);

        return fluentProducerTemplate
            .to("direct:testRestReplaceOrder")
            .withExchange(exchange)
            .send();
      }
#end

#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
#if($interfaceRestDetails.contains("JSON"))
  private void validateJsonOrder(Exchange result) throws Exception {
    JsonSerDe<${package}.model.api.json.Order> jsonSerDe = new JsonSerDe<>(new TypeReference<${package}.model.api.json.Order>() {
    });

    ${package}.model.api.json.Order response = jsonSerDe.deserialize(result.getMessage().getBody(String.class));

    validateOrderCommonAssertions(
        response.getId(),
        response.getItems().stream().map(${package}.model.api.json.OrderItem::getId).toList()
    );
  }
#end

#if($interfaceRestDetails.contains("XML"))
  private void validateXmlOrder(Exchange result) throws Exception {
    XmlSerDe<${package}.model.api.xml.Order> xmlSerDe = new XmlSerDe<>(${package}.model.api.xml.Order.class);

    ${package}.model.api.xml.Order response = xmlSerDe.deserialize(result.getMessage().getBody(String.class));

    validateOrderCommonAssertions(
        response.getId(),
        response.getItems().getItem().stream().map(${package}.model.api.xml.OrderItem::getId).toList()
    );
  }
#end

#if($interfaceRestDetails.contains("PROTO"))
  private void validateProtoOrder(Exchange result) throws Exception {
    ProtobufSerDe<${package}.model.api.proto.Order> protoSerDe = new ProtobufSerDe<>(
        ${package}.model.api.proto.Order.parser());

    ${package}.model.api.proto.Order response = protoSerDe.deserialize(result.getMessage().getBody(byte[].class));

    validateOrderCommonAssertions(
        response.getId(),
        response.getItemsList().stream().map(${package}.model.api.proto.OrderItem::getId).toList()
    );
  }
#end

#if($interfaceRestDetails.contains("AVRO"))
  private void validateAvroOrder(Exchange result) throws Exception {
    AvroSerDe<${package}.model.api.avro.Order> avroSerDe = new AvroSerDe<>(${package}.model.api.avro.Order.class);

    ${package}.model.api.avro.Order response = avroSerDe.deserialize(result.getMessage().getBody(byte[].class));

    validateOrderCommonAssertions(
        response.getId().toString(),
        response.getItems().stream().map(item -> item.getId().toString()).toList()
    );
  }
#end

  private void validateOrderCommonAssertions(
      String orderId,
      List<String> itemIds) {

    assertThat(orderId).isNotEmpty();
    assertThat(itemIds).hasSize(10);
    assertThat(itemIds).allMatch(Objects::nonNull);
  }
#end

}
