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
import ${package}.itest.CreateOrdersBatchIntegrationTest;
import ${package}.utils.testdata.CreateOrdersBatchDomainTestDataProducer.RequestScenarios;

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
 * Integration test for REST interface CreateOrdersBatch operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class RestInterfaceCreateOrdersBatchIntegrationTest extends CreateOrdersBatchIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class RestInterfaceCreateOrdersBatchIntegrationTest extends CreateOrdersBatchIntegrationTest {
#end

  static final String ORDER_BASE_URL = "/camelbee-service/orders/batch";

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
    routeDefinition.from("direct:testRestCreateOrdersBatch").to(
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

#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO"))
      wireMock.resetRequests();
#end

  }

#set( $first = true )

  private static Stream<Arguments> createOrdersBatchSuccessParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.CREATED.value()#elseif( $framework.equals("QUARKUS"))Status.CREATED.getStatusCode()#end, TXID_FOR_SUCCESS)
#else
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NO_CONTENT.value()#elseif( $framework.equals("QUARKUS"))Status.NO_CONTENT.getStatusCode()#end, TXID_FOR_SUCCESS)
#end
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ), 
#end
 #if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.CREATED.value()#elseif( $framework.equals("QUARKUS"))Status.CREATED.getStatusCode()#end, TXID_FOR_SUCCESS)
#else
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NO_CONTENT.value()#elseif( $framework.equals("QUARKUS"))Status.NO_CONTENT.getStatusCode()#end, TXID_FOR_SUCCESS)
#end
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ), 
#end
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.CREATED.value()#elseif( $framework.equals("QUARKUS"))Status.CREATED.getStatusCode()#end, TXID_FOR_SUCCESS)
#else
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NO_CONTENT.value()#elseif( $framework.equals("QUARKUS"))Status.NO_CONTENT.getStatusCode()#end, TXID_FOR_SUCCESS)
#end
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ), 
#end
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
       arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.CREATED.value()#elseif( $framework.equals("QUARKUS"))Status.CREATED.getStatusCode()#end, TXID_FOR_SUCCESS)
#else
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NO_CONTENT.value()#elseif( $framework.equals("QUARKUS"))Status.NO_CONTENT.getStatusCode()#end, TXID_FOR_SUCCESS)
#end
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchSuccessParameters")
  void given_ValidOrder_When_CreateOrderBatchRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(String fileName, String payloadFormat, String contentType,
      int httpStatus, String transactionId) throws Exception {

    setupCreateOrdersBatchSuccessScenario();

#if( $interfaceRestDetails.contains("OAUTH"))
    var result = callTestRoute(fileName, payloadFormat,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, payloadFormat,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
    switch (payloadFormat) {
#if($interfaceRestDetails.contains("JSON"))
      case "json" -> validateJsonOrder(result, 3);
#end
#if($interfaceRestDetails.contains("XML"))
      case "xml" -> validateXmlOrder(result, 3);
#end
#if($interfaceRestDetails.contains("PROTO"))
      case "proto" -> validateProtoOrder(result, 3);
#end
#if($interfaceRestDetails.contains("AVRO"))
      case "avro" -> validateAvroOrder(result, 3);
#end
      default -> throw new IllegalArgumentException("Unsupported file postfix: " + payloadFormat);
    }
#end

    validateCreateOrdersBatchSuccessScenario();
  }

#set( $first = true )

  private static Stream<Arguments> createOrdersBatchBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments("createordersbatch-interface-invaliddate-error-400-request", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("createordersbatch-interface-invalidjsonbody-400-request", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("createordersbatch-interface-noorders-error-400-request", "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ), 
#end
        arguments("createordersbatch-interface-invalidxmlbody-400-request", "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchBadRequestFromTheInterfaceParameters")
  void given_InValidOrder_When_CreateOrderBatchRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(String fileName, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupCreateOrdersBatchBadRequestFromTheInterfaceScenario(interfaceRetryCount, true);

#if( $interfaceRestDetails.contains("OAUTH"))
    var result = callTestRoute(fileName, payloadFormat,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, payloadFormat,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateCreateOrdersBatchBadRequestFromTheInterfaceScenario();
  }



#if($backendRestOperations.contains("CRO"))
#set( $first = true )

  private static Stream<Arguments> createOrdersBatchErrorFromTheRestBackendParameters() {
    return Stream.of(
        #if($interfaceRestDetails.contains("JSON"))
      arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_REST_400_ERROR),
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_REST_404_ERROR),
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_REST_400_ERROR),
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_REST_404_ERROR),
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_REST_400_ERROR),
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_REST_404_ERROR),
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end,
        TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_REST_400_ERROR),
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_REST_404_ERROR),
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_REST_500_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchErrorFromTheRestBackendParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(String fileName, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupCreateOrdersBatchErrorFromTheRestBackendScenario(interfaceRetryCount, true);

#if( $interfaceRestDetails.contains("OAUTH"))
      var result = callTestRoute(fileName, payloadFormat,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, payloadFormat,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateCreateOrdersBatchErrorFromTheRestBackendScenario(interfaceRetryCount);

  }
#end



#if($backendSoapOperations.contains("CRO"))
#set( $first = true )

  private static Stream<Arguments> createOrderBatchSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end,
            TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end,
            TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end,
            TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end,
            TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end,
            TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end,
            TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end,
            TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end,
            TXID_FOR_SOAP_SERVER_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrderBatchSoapFaultFromTheSoapBackendParameters")
  void given_ValidOrder_When_CreateOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(String fileName, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupCreateOrdersBatchSoapFaultFromTheSoapBackendScenario(interfaceRetryCount, true);

#if( $interfaceRestDetails.contains("OAUTH"))
    var result = callTestRoute(fileName, payloadFormat,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, payloadFormat,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateCreateOrdersBatchSoapFaultFromTheSoapBackendScenario(interfaceRetryCount);

  }
#end



#if($backendGrpcOperations.contains("CRO"))
    #set( $first = true )

  private static Stream<Arguments> createOrdersBatchErrorFromTheGrpcBackendParameters() {
    return Stream.of(
        #if($interfaceRestDetails.contains("JSON"))
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_GRPC_NOTFOUND_ERROR),
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_GRPC_NOTFOUND_ERROR),
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_GRPC_NOTFOUND_ERROR),
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end,
        TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_GRPC_NOTFOUND_ERROR),
    arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("createOrdersBatchErrorFromTheGrpcBackendParameters")
  void given_ValidOrder_When_CreateOrdersBatchRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(String fileName, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupCreateOrdersBatchErrorFromTheGrpcBackendScenario(interfaceRetryCount, true);

#if( $interfaceRestDetails.contains("OAUTH"))
      var result = callTestRoute(fileName, payloadFormat,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(fileName, payloadFormat,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateCreateOrdersBatchErrorFromTheGrpcBackendScenario(interfaceRetryCount);

  }
#end

#if($interfaceRestDetails.contains("OAUTH"))
  private Exchange callTestRoute(String fileName, String payloadFormat, String contentType, String transactionId, boolean withAccessToken, String clientId, String clientSecret) throws Exception {
    Map<String, Object> headers = new HashMap<>(defaultHeaders);
    headers.put(CONTENT_TYPE, contentType);
    headers.put(HttpHeaders.ACCEPT, contentType);
    headers.put("transactionId", transactionId);

    if(withAccessToken) {
      // Add the Authorization header with the Bearer token
      headers.put("Authorization", "Bearer " + obtainAccessToken(clientId, clientSecret));
    }

    exchange.getIn().setHeaders(headers);

    String requestFile = CREATEORDERSBATCH_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);

    setBody(exchange, payloadFormat, requestFile);

    return fluentProducerTemplate
        .to("direct:testRestCreateOrdersBatch")
        .withExchange(exchange)
        .send();
  }
#else
  private Exchange callTestRoute(String fileName, String payloadFormat, String contentType, String transactionId) throws Exception {
    Map<String, Object> headers = new HashMap<>(defaultHeaders);
    headers.put(CONTENT_TYPE, contentType);
    headers.put(HttpHeaders.ACCEPT, contentType);
    headers.put("transactionId", transactionId);

    exchange.getIn().setHeaders(headers);

    String requestFile = CREATEORDERSBATCH_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);

    setBody(exchange, payloadFormat, requestFile);

    return fluentProducerTemplate
        .to("direct:testRestCreateOrdersBatch")
        .withExchange(exchange)
        .send();
  }
#end

#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
#if($interfaceRestDetails.contains("JSON"))
  private void validateJsonOrder(Exchange result, int expectedOrder) throws Exception {
    JsonSerDe<List<${package}.model.api.json.Order>> jsonSerDe = new JsonSerDe<>(
        new TypeReference<List<${package}.model.api.json.Order>>() {
        });

    List<${package}.model.api.json.Order> response = jsonSerDe.deserialize(result.getMessage().getBody(String.class));

    assertThat(response).hasSize(expectedOrder);
  }
#end

#if($interfaceRestDetails.contains("XML"))
  private void validateXmlOrder(Exchange result, int expectedOrder) throws Exception {
    XmlSerDe<${package}.model.api.xml.Orders> xmlSerDe = new XmlSerDe<>(${package}.model.api.xml.Orders.class);

    ${package}.model.api.xml.Orders response = xmlSerDe.deserialize(result.getMessage().getBody(String.class));

    assertThat(response).isNotNull();
    assertThat(response.getOrder()).hasSize(expectedOrder);
  }
#end

#if($interfaceRestDetails.contains("PROTO"))
  private void validateProtoOrder(Exchange result, int expectedOrder) throws Exception {
    ProtobufSerDe<${package}.model.api.proto.Orders> protoSerDe = new ProtobufSerDe<>(
        ${package}.model.api.proto.Orders.parser());

    ${package}.model.api.proto.Orders response = protoSerDe.deserialize(result.getMessage().getBody(byte[].class));

    assertThat(response).isNotNull();
    assertThat(response.getOrderList()).hasSize(expectedOrder);
  }
#end

#if($interfaceRestDetails.contains("AVRO"))
  private void validateAvroOrder(Exchange result, int expectedOrder) throws Exception {
    AvroSerDe<${package}.model.api.avro.Orders> avroSerDe = new AvroSerDe<>(${package}.model.api.avro.Orders.class);

    ${package}.model.api.avro.Orders response = avroSerDe.deserialize(result.getMessage().getBody(byte[].class));

    assertThat(response).isNotNull();
    assertThat(response.getOrder()).hasSize(expectedOrder);
  }
#end

  private void validateOrderCommonAssertions(
      String orderId,
      Object orderDate,
      Object lastUpdateTimestamp,
      List<String> itemIds) {

    assertThat(orderId).isNotEmpty();
    assertThat(orderDate).isNotNull();
    assertThat(lastUpdateTimestamp).isNotNull();
    assertThat(itemIds).hasSize(10);
    assertThat(itemIds).allMatch(Objects::nonNull);
  }
#end

}
