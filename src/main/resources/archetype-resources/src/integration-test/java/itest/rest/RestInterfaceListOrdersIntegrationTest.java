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
import ${package}.itest.ListOrdersIntegrationTest;
import ${package}.utils.testdata.ListOrdersDomainTestDataProducer.RequestScenarios;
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
 * Integration test for REST interface ListOrders operation.
 */

#if( $framework.equals("SPRINGBOOT"))
class RestInterfaceListOrdersIntegrationTest extends ListOrdersIntegrationTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(IntegrationTestProfile.class)
public class RestInterfaceListOrdersIntegrationTest extends ListOrdersIntegrationTest {
#end

  static final String ORDER_BASE_URL = "/camelbee-service/orders";

  Exchange exchange;

  Map<String, Object> defaultHeaders;

  @BeforeAll
  public void setup() throws Exception {

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

    var routeDefinition = new RouteDefinition();
    routeDefinition.from("direct:testRestListOrder").to(
#if( $framework.equals("SPRINGBOOT"))
      "http:localhost:{{local.server.port}}" + ORDER_BASE_URL + "?throwExceptionOnFailure=false");
#elseif( $framework.equals("QUARKUS"))
      "http:localhost:{{quarkus.http.test-port}}" + ORDER_BASE_URL + "?throwExceptionOnFailure=false");
#end


    modelContext.addRouteDefinition(routeDefinition);

    defaultHeaders = Map.of(
        HttpHeaders.ACCEPT, "*/*",
        "CamelHttpMethod", "GET",
        "CamelHttpCharacterEncoding", "UTF-8");

    super.setup();

  }

  @BeforeEach
  public void setupEndpoints() throws Exception {
    exchange = ExchangeBuilder.anExchange(camelContext).build();

#if( $backendRestOperations.contains("LSO") || $backendSoapOperations.contains("LSO") || $backendGrpcOperations.contains("LSO"))
      wireMock.resetRequests();
#end

  }

#set( $first = true )

  private static Stream<Arguments> listOrdersSuccessParameters() {
    return Stream.of(
#if($onlyLangChain4jEmbeddingHasLso)
## LANGCHAIN4JEMBEDDING's SEARCH is a fixed top-k lookup, not an offset/limit paged query, so only
## page 1 is meaningful here; the itest base class seeds exactly 2 ONLINE segments.
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 2, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 2, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 2, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 2, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS)
#end
#else
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_3, "ONLINE", "3", "5", 2, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_4, "ONLINE", "4", "5", 0, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_3, "ONLINE", "3", "5", 2, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_4, "ONLINE", "4", "5", 0, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_3, "ONLINE", "3", "5", 2, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_4, "ONLINE", "4", "5", 0, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_3, "ONLINE", "3", "5", 2, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_4, "ONLINE", "4", "5", 0, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_EMPTY, "WHOLESALE", "1", "5", 0, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.OK.value()#elseif( $framework.equals("QUARKUS"))Status.OK.getStatusCode()#end, TXID_FOR_SUCCESS)
#end
#end
    );
  }

#set($counter = 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("listOrdersSuccessParameters")
  void given_ValidQueryParameters_When_ListOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupListOrdersSuccessScenario();

#if( $interfaceRestDetails.contains("OAUTH"))
    var result = callTestRoute(salesChannel, page, pageSize,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(salesChannel, page, pageSize,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

#if($backendCassandraOperations.contains("LSO") || $backendMongoDbOperations.contains("LSO") || $backendAwsDynamoDbOperations.contains("LSO"))
    // Cursor-based backends: when pagination is exhausted (empty cursor returned previously),
    // calling again with empty cursor restarts from the first page. Skip body size assertion
    // for "past-the-end" pages — the cursor-based contract is that clients stop calling once
    // they receive an empty nextCursor.
    boolean cursorExhausted = Integer.parseInt(page) > 1 && lastNextCursor.isEmpty();
    if (!cursorExhausted) {
#end
    switch (payloadFormat) {
#if($interfaceRestDetails.contains("JSON"))
      case "json" -> validateJsonOrder(result, expectedOrders);
#end
#if($interfaceRestDetails.contains("XML"))
      case "xml" -> validateXmlOrder(result, expectedOrders);
#end
#if($interfaceRestDetails.contains("PROTO"))
      case "proto" -> validateProtoOrder(result, expectedOrders);
#end
#if($interfaceRestDetails.contains("AVRO"))
      case "avro" -> validateAvroOrder(result, expectedOrders);
#end
      default -> throw new IllegalArgumentException("Unsupported file postfix: " + payloadFormat);
    }
#if($backendCassandraOperations.contains("LSO") || $backendMongoDbOperations.contains("LSO") || $backendAwsDynamoDbOperations.contains("LSO"))
    }
#end

    validateListOrdersSuccessScenario(fileName, page, pageSize, salesChannel, expectedOrders);

    // Extract nextCursor response header and chain it for next call
    String nextCursor = result.getMessage().getHeader("nextCursor", String.class);
    lastNextCursor = (nextCursor != null) ? nextCursor : "";
  }

#set( $first = true )

  private static Stream<Arguments> listOrdersBadHeaderFromTheInterfaceParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments("listorders-emptypage-error-400-request", "ONLINE", "", "5", 5, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-emptypagesize-error-400-request", "ONLINE", "1", "", 5, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-emptysaleschannel-error-400-request", "", "3", "5", 2, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-invalidpage-error-400-request", "ONLINE", "a1", "5", 5, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-invalidpagesize-error-400-request", "ONLINE", "1", "a5", 5, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-invalidsaleschannel-error-400-request", "AONLINE", "3", "5", 2, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ), 
#end
        arguments("listorders-emptypage-error-400-request", "ONLINE", "", "5", 5, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-emptypagesize-error-400-request", "ONLINE", "1", "", 5, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-emptysaleschannel-error-400-request", "", "3", "5", 2, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-invalidpage-error-400-request", "ONLINE", "a1", "5", 5, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-invalidpagesize-error-400-request", "ONLINE", "1", "a5", 5, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-invalidsaleschannel-error-400-request", "AONLINE", "3", "5", 2, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments("listorders-emptypage-error-400-request", "ONLINE", "", "5", 5, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-emptypagesize-error-400-request", "ONLINE", "1", "", 5, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-emptysaleschannel-error-400-request", "", "3", "5", 2, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-invalidpage-error-400-request", "ONLINE", "a1", "5", 5, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-invalidpagesize-error-400-request", "ONLINE", "1", "a5", 5, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-invalidsaleschannel-error-400-request", "AONLINE", "3", "5", 2, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments("listorders-emptypage-error-400-request", "ONLINE", "", "5", 5, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-emptypagesize-error-400-request", "ONLINE", "1", "", 5, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-emptysaleschannel-error-400-request", "", "3", "5", 2, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-invalidpage-error-400-request", "ONLINE", "a1", "5", 5, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-invalidpagesize-error-400-request", "ONLINE", "1", "a5", 5, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS),
        arguments("listorders-invalidsaleschannel-error-400-request", "AONLINE", "3", "5", 2, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_SUCCESS)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("listOrdersBadHeaderFromTheInterfaceParameters")
  void given_InValidQueryParameters_When_ListOrderRouteCalled_And_InterfaceReturnedBadRequest_Then_ResultIsBadRequest(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupListOrdersBadRequestFromTheInterfaceScenario();

#if( $interfaceRestDetails.contains("OAUTH"))
    var result = callTestRoute(salesChannel, page, pageSize,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(salesChannel, page, pageSize,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateBadRequestFromTheInterfaceScenario();
  }



#if($backendRestOperations.contains("LSO"))
  #set( $first = true )

private static Stream<Arguments> listOrdersErrorFromTheRestBackendParameters() {
  return Stream.of(
        #if($interfaceRestDetails.contains("JSON"))
    arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_REST_400_ERROR),
    arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_REST_404_ERROR),
    arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "3", "5", 5, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ),
#end
    arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_REST_400_ERROR),
    arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_REST_404_ERROR),
    arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "3", "5", 5, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ),
#end
    arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_REST_400_ERROR),
    arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_REST_404_ERROR),
    arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "3", "5", 5, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_REST_500_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ),
#end
    arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_REST_400_ERROR),
    arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_REST_404_ERROR),
    arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_REST_500_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
  @ParameterizedTest
  @Order(${counter})
  @MethodSource("listOrdersErrorFromTheRestBackendParameters")
  void given_ValidQueryParameters_When_ListOrderRouteCalled_And_RestBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupListOrdersErrorFromTheRestBackendScenario();

#if( $interfaceRestDetails.contains("OAUTH"))
      var result = callTestRoute(salesChannel, page, pageSize,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(salesChannel, page, pageSize,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateErrorFromTheRestBackendScenario(page, pageSize, salesChannel);
  }
#end



#if($backendSoapOperations.contains("LSO"))
#set( $first = true )

  private static Stream<Arguments> listOrdersErrorFromTheSoapBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_SERVER_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1, "ONLINE", "1", "5", 5, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_CLIENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_2, "ONLINE", "2", "5", 5, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_SOAP_SERVER_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("listOrdersErrorFromTheSoapBackendParameters")
  void given_ValidQueryParameters_When_ListOrderRouteCalled_And_SoapBackendReturnedSoapFault_Then_ResultIsServerError(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupListOrdersSoapFaultFromTheSoapBackendScenario();

#if( $interfaceRestDetails.contains("OAUTH"))
    var result = callTestRoute(salesChannel, page, pageSize,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(salesChannel, page, pageSize,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateSoapFaultFromTheSoapBackendScenario(fileName, page, pageSize, salesChannel, expectedOrders);
  }
#end


#if($backendGrpcOperations.contains("LSO"))
#set( $first = true )

  private static Stream<Arguments> listOrdersErrorFromTheGrpcBackendParameters() {
    return Stream.of(
#if($interfaceRestDetails.contains("JSON"))
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", "5", 5, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_NOTFOUND, "ONLINE", "1", "5", 5, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INTERNAL, "ONLINE", "1", "5", 5, "json", APPLICATION_JSON, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("XML")) #if( !$first ), 
#end
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", "5", 5, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_NOTFOUND, "ONLINE", "1", "5", 5, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INTERNAL, "ONLINE", "1", "5", 5, "xml", APPLICATION_XML, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("PROTO")) #if( !$first ), 
#end
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", "5", 5, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_NOTFOUND, "ONLINE", "1", "5", 5, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INTERNAL, "ONLINE", "1", "5", 5, "proto", APPLICATION_PROTOBUF, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_GRPC_INTERNAL_ERROR)
#set( $first = false )
#end
#if($interfaceRestDetails.contains("AVRO")) #if( !$first ), 
#end
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INVALIDARGUMENT, "ONLINE", "1", "5", 5, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.BAD_REQUEST.value()#elseif( $framework.equals("QUARKUS"))Status.BAD_REQUEST.getStatusCode()#end, TXID_FOR_GRPC_INVALIDARGUMENT_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_NOTFOUND, "ONLINE", "1", "5", 5, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.NOT_FOUND.value()#elseif( $framework.equals("QUARKUS"))Status.NOT_FOUND.getStatusCode()#end, TXID_FOR_GRPC_NOTFOUND_ERROR),
        arguments(RequestScenarios.LIST_ORDERS_ERROR_GRPC_INTERNAL, "ONLINE", "1", "5", 5, "avro", APPLICATION_AVRO, #if( $framework.equals("SPRINGBOOT"))HttpStatus.INTERNAL_SERVER_ERROR.value()#elseif( $framework.equals("QUARKUS"))Status.INTERNAL_SERVER_ERROR.getStatusCode()#end, TXID_FOR_GRPC_INTERNAL_ERROR)
#end
    );
  }

## Increment the counter
#set($counter = $counter + 1)
@ParameterizedTest
@Order(${counter})
  @MethodSource("listOrdersErrorFromTheGrpcBackendParameters")
  void given_ValidQueryParameters_When_ListOrderRouteCalled_And_GrpcBackendReturnedError_Then_ResultIsError(
      String fileName, String salesChannel, String page, String pageSize, int expectedOrders, String payloadFormat,
      String contentType, int httpStatus, String transactionId) throws Exception {

    setupListOrdersErrorFromTheGrpcBackendScenario();

#if( $interfaceRestDetails.contains("OAUTH"))
    var result = callTestRoute(salesChannel, page, pageSize,  contentType, transactionId, true, CLIENT_ID, CLIENT_SECRET);
#else
    var result = callTestRoute(salesChannel, page, pageSize,  contentType, transactionId);
#end

    assertThat(result.getMessage().getHeader(Exchange.HTTP_RESPONSE_CODE)).isEqualTo(httpStatus);

    validateErrorFromTheGrpcBackendScenario(fileName, page, pageSize, salesChannel, expectedOrders);
  }
#end

#if($interfaceRestDetails.contains("OAUTH"))
  private Exchange callTestRoute(String salesChannel, String page, String pageSize, String contentType, String transactionId, boolean withAccessToken, String clientId, String clientSecret) throws Exception {
    Map<String, Object> headers = new HashMap<>(defaultHeaders);
    headers.put("salesChannel", salesChannel);
    headers.put("page", page);
    headers.put("pageSize", pageSize);
    headers.put(HttpHeaders.ACCEPT, contentType);
    headers.put("transactionId", transactionId);
    headers.put("cursor", lastNextCursor);

    if(withAccessToken) {
      // Add the Authorization header with the Bearer token
      headers.put("Authorization", "Bearer " + obtainAccessToken(clientId, clientSecret));
    }

    exchange.getIn().setHeaders(headers);
    exchange.getIn().setBody(null);

    return fluentProducerTemplate
        .to("direct:testRestListOrder")
        .withExchange(exchange)
        .send();
  }
#else
  private Exchange callTestRoute(String salesChannel, String page, String pageSize, String contentType, String transactionId) throws Exception {
    Map<String, Object> headers = new HashMap<>(defaultHeaders);
    headers.put("salesChannel", salesChannel);
    headers.put("page", page);
    headers.put("pageSize", pageSize);
    headers.put(HttpHeaders.ACCEPT, contentType);
    headers.put("transactionId", transactionId);
    headers.put("cursor", lastNextCursor);

    exchange.getIn().setHeaders(headers);
    exchange.getIn().setBody(null);

    return fluentProducerTemplate
        .to("direct:testRestListOrder")
        .withExchange(exchange)
        .send();
  }
#end

#if($interfaceRestDetails.contains("JSON"))
  private void validateJsonOrder(Exchange result, int expectedOrder) throws Exception {
    JsonSerDe<List<${package}.model.api.json.Order>> jsonSerDe = new JsonSerDe<>(
        new TypeReference<List<${package}.model.api.json.Order>>() {
        });

    List<${package}.model.api.json.Order> response = jsonSerDe.deserialize(result.getMessage().getBody(String.class));

#if($onlyLangChain4jEmbeddingHasLso)
    assertOrderCount(response, expectedOrder);
#else
    assertThat(response).hasSize(expectedOrder);
#end
  }
#end

#if($interfaceRestDetails.contains("XML"))
  private void validateXmlOrder(Exchange result, int expectedOrder) throws Exception {
    XmlSerDe<${package}.model.api.xml.Orders> xmlSerDe = new XmlSerDe<>(${package}.model.api.xml.Orders.class);

    ${package}.model.api.xml.Orders response = xmlSerDe.deserialize(result.getMessage().getBody(String.class));

    assertThat(response).isNotNull();
#if($onlyLangChain4jEmbeddingHasLso)
    assertOrderCount(response.getOrder(), expectedOrder);
#else
    assertThat(response.getOrder()).hasSize(expectedOrder);
#end
  }
#end

#if($interfaceRestDetails.contains("PROTO"))
  private void validateProtoOrder(Exchange result, int expectedOrder) throws Exception {
    ProtobufSerDe<${package}.model.api.proto.Orders> protoSerDe = new ProtobufSerDe<>(
        ${package}.model.api.proto.Orders.parser());

    ${package}.model.api.proto.Orders response = protoSerDe.deserialize(result.getMessage().getBody(byte[].class));

    assertThat(response).isNotNull();
#if($onlyLangChain4jEmbeddingHasLso)
    assertOrderCount(response.getOrderList(), expectedOrder);
#else
    assertThat(response.getOrderList()).hasSize(expectedOrder);
#end
  }
#end

#if($interfaceRestDetails.contains("AVRO"))
  private void validateAvroOrder(Exchange result, int expectedOrder) throws Exception {
    AvroSerDe<${package}.model.api.avro.Orders> avroSerDe = new AvroSerDe<>(${package}.model.api.avro.Orders.class);

    ${package}.model.api.avro.Orders response = avroSerDe.deserialize(result.getMessage().getBody(byte[].class));

    assertThat(response).isNotNull();
#if($onlyLangChain4jEmbeddingHasLso)
    assertOrderCount(response.getOrder(), expectedOrder);
#else
    assertThat(response.getOrder()).hasSize(expectedOrder);
#end
  }
#end

#if($onlyLangChain4jEmbeddingHasLso)
  // LANGCHAIN4JEMBEDDING's SEARCH has no offset/limit pagination: a salesChannel match is a
  // top-k similarity lookup, so it may return more than the seeded count (never fewer) on
  // vendors whose store doesn't support removeAll() between tests. A salesChannel mismatch is
  // still a deterministic, exact 0 via the metadata filter.
  private void assertOrderCount(List<?> orders, int expectedOrder) {
    if (expectedOrder == 0) {
      assertThat(orders).isEmpty();
    } else {
      assertThat(orders.size()).isGreaterThanOrEqualTo(expectedOrder);
    }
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
}
