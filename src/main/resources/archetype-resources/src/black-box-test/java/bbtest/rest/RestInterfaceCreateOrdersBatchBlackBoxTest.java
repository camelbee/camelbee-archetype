#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest.rest;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.params.provider.Arguments.arguments;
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

import ${package}.bbtest.CreateOrdersBatchBlackBoxTest;
import ${package}.utils.testdata.CreateOrdersBatchDomainTestDataProducer.RequestScenarios;
import io.restassured.response.Response;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import java.time.Duration;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Black-box test for REST interface CreateOrdersBatch operation.
 * Mirrors RestInterfaceCreateOrdersBatchIntegrationTest but uses RestAssured instead of Camel test routes.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RestInterfaceCreateOrdersBatchBlackBoxTest extends CreateOrdersBatchBlackBoxTest {

  static final String ORDER_BASE_URL = "/camelbee-service/orders/batch";
  static final String CREATEORDERSBATCH_BASE_PATH_API = BASE_PATH_API + "%s/createordersbatch/";

#set( $first = true )
  private static Stream<Arguments> createOrdersBatchSuccessParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "json", APPLICATION_JSON, 201, TXID_FOR_SUCCESS)
#else
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "json", APPLICATION_JSON, 204, TXID_FOR_SUCCESS)
#end
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "xml", APPLICATION_XML, 201, TXID_FOR_SUCCESS)
#else
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "xml", APPLICATION_XML, 204, TXID_FOR_SUCCESS)
#end
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "proto", APPLICATION_PROTOBUF, 201, TXID_FOR_SUCCESS)
#else
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "proto", APPLICATION_PROTOBUF, 204, TXID_FOR_SUCCESS)
#end
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "avro", APPLICATION_AVRO, 201, TXID_FOR_SUCCESS)
#else
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS, "avro", APPLICATION_AVRO, 204, TXID_FOR_SUCCESS)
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

    Response response = callTestRoute(fileName, payloadFormat, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
    switch (payloadFormat) {
#if($interfaceRestDetails.contains("JSON"))
      case "json" -> validateJsonOrders(response, 3);
#end
#if($interfaceRestDetails.contains("XML"))
      case "xml" -> validateXmlOrders(response, 3);
#end
#if($interfaceRestDetails.contains("PROTO"))
      case "proto" -> validateProtoOrders(response, 3);
#end
#if($interfaceRestDetails.contains("AVRO"))
      case "avro" -> validateAvroOrders(response, 3);
#end
      default -> throw new IllegalArgumentException("Unsupported payload format: " + payloadFormat);
    }
#end

    // Allow async backends to complete
    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateCreateOrdersBatchSuccessScenario();
    });
  }

#set( $first = true )
  private static Stream<Arguments> createOrdersBatchBadRequestFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments("createordersbatch-interface-invaliddate-error-400-request", "json", APPLICATION_JSON, 400, TXID_FOR_SUCCESS),
        arguments("createordersbatch-interface-invalidjsonbody-400-request", "json", APPLICATION_JSON, 400, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "json", APPLICATION_JSON, 400, TXID_FOR_SUCCESS),
        arguments("createordersbatch-interface-noorders-error-400-request", "json", APPLICATION_JSON, 400, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments("createordersbatch-interface-invalidxmlbody-400-request", "xml", APPLICATION_XML, 400, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "xml", APPLICATION_XML, 400, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS, "avro", APPLICATION_AVRO, 400, TXID_FOR_SUCCESS)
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

    setupCreateOrdersBatchErrorScenario();

    Response response = callTestRoute(fileName, payloadFormat, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    validateCreateOrdersBatchBadRequestScenario();
  }


#if($backendRestOperations.contains("CRO"))
#set( $first = true )
  private static Stream<Arguments> createOrdersBatchErrorFromTheRestBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "json", APPLICATION_JSON, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "json", APPLICATION_JSON, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "json", APPLICATION_JSON, 500, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "xml", APPLICATION_XML, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "xml", APPLICATION_XML, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "xml", APPLICATION_XML, 500, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "proto", APPLICATION_PROTOBUF, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_400, "avro", APPLICATION_AVRO, 400, TXID_FOR_REST_400_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_404, "avro", APPLICATION_AVRO, 404, TXID_FOR_REST_404_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_REST_500, "avro", APPLICATION_AVRO, 500, TXID_FOR_REST_500_ERROR)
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

    setupCreateOrdersBatchErrorScenario();

    Response response = callTestRoute(fileName, payloadFormat, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateErrorFromTheRestBackendScenario(fileName);
    });
  }
#end


#if($backendSoapOperations.contains("CRO"))
#set( $first = true )
  private static Stream<Arguments> createOrderBatchSoapFaultFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "json", APPLICATION_JSON, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "json", APPLICATION_JSON, 500, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "xml", APPLICATION_XML, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "xml", APPLICATION_XML, 500, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_CLIENT_ERROR, "avro", APPLICATION_AVRO, 500, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_SOAP_SERVER_ERROR, "avro", APPLICATION_AVRO, 500, TXID_FOR_SOAP_SERVER_ERROR)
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

    setupCreateOrdersBatchErrorScenario();

    Response response = callTestRoute(fileName, payloadFormat, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateSoapFaultFromTheSoapBackendScenario(fileName);
    });
  }
#end

#if($backendGrpcOperations.contains("CRO"))
#set( $first = true )
  private static Stream<Arguments> createOrdersBatchErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "json", APPLICATION_JSON, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "json", APPLICATION_JSON, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "json", APPLICATION_JSON, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "xml", APPLICATION_XML, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "xml", APPLICATION_XML, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "xml", APPLICATION_XML, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "proto", APPLICATION_PROTOBUF, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "proto", APPLICATION_PROTOBUF, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "proto", APPLICATION_PROTOBUF, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INVALIDARGUMENT, "avro", APPLICATION_AVRO, 400, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_NOTFOUND, "avro", APPLICATION_AVRO, 404, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_GRPC_INTERNAL, "avro", APPLICATION_AVRO, 500, TXID_FOR_GRPC_INTERNAL_ERROR)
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

    setupCreateOrdersBatchErrorScenario();

    Response response = callTestRoute(fileName, payloadFormat, contentType, transactionId);

    assertThat(response.statusCode()).isEqualTo(httpStatus);

    await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
      validateErrorFromTheGrpcBackendScenario(fileName);
    });
  }
#end

  // --- Helper methods ---

#if($interfaceRestDetails.contains("OAUTH"))
  private Response callTestRoute(String fileName, String payloadFormat, String contentType, String transactionId) {
    String requestFile = CREATEORDERSBATCH_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);

    var reqSpec = given()
        .contentType(contentType)
        .accept(contentType)
        .header("transactionId", transactionId)
        .header("Authorization", "Bearer " + obtainAccessToken(CLIENT_ID, CLIENT_SECRET));

    if ("proto".equals(payloadFormat) || "avro".equals(payloadFormat)) {
      reqSpec.body(readResourceBinary(requestFile));
    } else {
      reqSpec.body(readResource(requestFile));
    }

    return reqSpec.when().post(ORDER_BASE_URL);
  }
#else
  private Response callTestRoute(String fileName, String payloadFormat, String contentType, String transactionId) {
    String requestFile = CREATEORDERSBATCH_BASE_PATH_API.formatted(payloadFormat) + fileName + "." + getFilePostFix(payloadFormat);

    var reqSpec = given()
        .contentType(contentType)
        .accept(contentType)
        .header("transactionId", transactionId);

    if ("proto".equals(payloadFormat) || "avro".equals(payloadFormat)) {
      reqSpec.body(readResourceBinary(requestFile));
    } else {
      reqSpec.body(readResource(requestFile));
    }

    return reqSpec.when().post(ORDER_BASE_URL);
  }
#end

  private static String getFilePostFix(String payloadFormat) {
    return switch (payloadFormat) {
      case "proto" -> "pb";
      case "avro" -> "avro";
      case "json" -> "json";
      case "xml" -> "xml";
      default -> payloadFormat;
    };
  }

#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
  // --- Response validation methods ---

#if($interfaceRestDetails.contains("JSON"))
  private void validateJsonOrders(Response response, int expectedCount) throws Exception {
    JsonSerDe<List<${package}.model.api.json.Order>> jsonSerDe = new JsonSerDe<>(
        new TypeReference<List<${package}.model.api.json.Order>>() {
        });

    List<${package}.model.api.json.Order> orders = jsonSerDe.deserialize(response.body().asString());

    assertThat(orders).hasSize(expectedCount);
  }
#end

#if($interfaceRestDetails.contains("XML"))
  private void validateXmlOrders(Response response, int expectedCount) throws Exception {
    XmlSerDe<${package}.model.api.xml.Orders> xmlSerDe = new XmlSerDe<>(${package}.model.api.xml.Orders.class);

    ${package}.model.api.xml.Orders orders = xmlSerDe.deserialize(response.body().asString());

    assertThat(orders).isNotNull();
    assertThat(orders.getOrder()).hasSize(expectedCount);
  }
#end

#if($interfaceRestDetails.contains("PROTO"))
  private void validateProtoOrders(Response response, int expectedCount) throws Exception {
    ProtobufSerDe<${package}.model.api.proto.Orders> protoSerDe = new ProtobufSerDe<>(
        ${package}.model.api.proto.Orders.parser());

    ${package}.model.api.proto.Orders orders = protoSerDe.deserialize(response.body().asByteArray());

    assertThat(orders).isNotNull();
    assertThat(orders.getOrderList()).hasSize(expectedCount);
  }
#end

#if($interfaceRestDetails.contains("AVRO"))
  private void validateAvroOrders(Response response, int expectedCount) throws Exception {
    AvroSerDe<${package}.model.api.avro.Orders> avroSerDe = new AvroSerDe<>(${package}.model.api.avro.Orders.class);

    ${package}.model.api.avro.Orders orders = avroSerDe.deserialize(response.body().asByteArray());

    assertThat(orders).isNotNull();
    assertThat(orders.getOrder()).hasSize(expectedCount);
  }
#end
#end

}
