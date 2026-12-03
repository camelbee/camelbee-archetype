#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backendsList = $backends.split(","))
#set($backendsDetailsList = $backendsDetails.split(","))
package ${package}.itest;


import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.Arrays;
import org.apache.camel.builder.AdviceWith;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ${package}.model.domain.Order;
import jakarta.inject.Inject;
import java.util.List;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.ExchangeBuilder;
import org.apache.camel.model.ModelCamelContext;
import org.apache.camel.model.RouteDefinition;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
#if( $backendRestOperations.contains("LSO") || $backendSoapOperations.contains("LSO") || $backendGrpcOperations.contains("LSO"))
import static com.github.tomakehurst.wiremock.client.WireMock.binaryEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToXml;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
#end
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.beans.factory.annotation.Value;
#elseif( $framework.equals("QUARKUS"))
import org.eclipse.microprofile.config.inject.ConfigProperty;
#end
import org.apache.camel.FluentProducerTemplate;
import org.apache.camel.EndpointInject;
import org.apache.camel.Exchange;
import org.apache.camel.component.mock.MockEndpoint;
/**
 * Integration test for REST interface ListOrders operation.
 */

public class ListOrdersIntegrationTest extends IntegrationTest {

  protected static final String LISTORDERS_BASE_PATH_API = BASE_PATH_API + "%s/listorders/";
  protected static final String LISTORDERS_BASE_PATH_INFRA = BASE_PATH_INFRA + "%s/listpurchases/";

  protected String lastNextCursor = "";

#if($backendRestOperations.contains("LSO"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{backend-purchase-rest-api.uri}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "backend-purchase-rest-api.uri")
#end
  protected String purchaseRestApiUri;

  @EndpointInject("mock:captureListOrdersRest")
  protected MockEndpoint captureListOrdersRest;
#end

#if($backendSoapOperations.contains("LSO"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{backend-purchase-soap-service.uri}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "backend-purchase-soap-service.uri")
#end
  protected String purchaseSoapApiUri;

  @EndpointInject("mock:captureListOrdersSoap")
  protected MockEndpoint captureListOrdersSoap;
#end

#if($backendGrpcOperations.contains("LSO"))
  @EndpointInject("mock:captureListOrdersGrpc")
  protected MockEndpoint captureListOrdersGrpc;
#end

#if($backendSqlOperations.contains("LSO"))
  @EndpointInject("mock:captureListOrdersSql")
  protected MockEndpoint captureListOrdersSql;
#end

#if($backendJpaOperations.contains("LSO"))
  @EndpointInject("mock:captureListOrdersJpa")
  protected MockEndpoint captureListOrdersJpa;
#end

#if($backendCassandraOperations.contains("LSO"))
  @EndpointInject("mock:captureListOrdersCassandra")
  protected MockEndpoint captureListOrdersCassandra;
#end

#if($backendMongoDbOperations.contains("LSO"))
  @EndpointInject("mock:captureListOrdersMongoDb")
  protected MockEndpoint captureListOrdersMongoDb;
#end

#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
  @EndpointInject("mock:captureListOrdersLangChain4jEmbedding")
  protected MockEndpoint captureListOrdersLangChain4jEmbedding;
#end

#if($backendAwsDynamoDbOperations.contains("LSO"))
  @EndpointInject("mock:captureListOrdersAwsDynamoDb")
  protected MockEndpoint captureListOrdersAwsDynamoDb;
#end

#if($backendWebsocketOperations.contains("LSO"))
  @EndpointInject("mock:verifyListOrdersWebSocket")
  protected MockEndpoint verifyListOrdersWebSocket;

  @EndpointInject("mock:captureListOrdersWebSocket")
  protected MockEndpoint captureListOrdersWebSocket;
#end

#if($backendNettyOperations.contains("LSO"))
  @EndpointInject("mock:verifyListOrdersNetty")
  protected MockEndpoint verifyListOrdersNetty;

  @EndpointInject("mock:captureListOrdersNetty")
  protected MockEndpoint captureListOrdersNetty;
#end

#if($backendMockOperations.contains("LSO"))
  @EndpointInject("mock:captureListOrdersMock")
  protected MockEndpoint captureListOrdersMock;
#end


  private static boolean initialized = false;

  public void setup() throws Exception {
#set( $first = true )

    captureMockEndpoints = Arrays.asList(
        captureError,
#if($backendRestOperations.contains("LSO"))
    #if( !$first ), 
#end
        captureListOrdersRest
#set( $first = false )
#end
#if($backendSoapOperations.contains("LSO"))
    #if( !$first ), 
#end
        captureListOrdersSoap
#set( $first = false )
#end
#if($backendGrpcOperations.contains("LSO"))
    #if( !$first ),
#end
        captureListOrdersGrpc
#set( $first = false )
#end
#if($backendSqlOperations.contains("LSO"))
    #if( !$first ), 
#end
        captureListOrdersSql
#set( $first = false )
#end
#if($backendJpaOperations.contains("LSO"))
    #if( !$first ), 
#end
        captureListOrdersJpa
#set( $first = false )
#end
#if($backendCassandraOperations.contains("LSO"))
    #if( !$first ), 
#end
        captureListOrdersCassandra
#set( $first = false )
#end
#if($backendMongoDbOperations.contains("LSO"))
    #if( !$first ), 
#end
        captureListOrdersMongoDb
#set( $first = false )
#end
#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
    #if( !$first ),
#end
        captureListOrdersLangChain4jEmbedding
#set( $first = false )
#end
#if($backendAwsDynamoDbOperations.contains("LSO"))
    #if( !$first ), 
#end
        captureListOrdersAwsDynamoDb
#set( $first = false )
#end
#if($backendWebsocketOperations.contains("LSO"))
    #if( !$first ), 
#end
        captureListOrdersWebSocket
#set( $first = false )
#end
#if($backendNettyOperations.contains("LSO"))
    #if( !$first ), 
#end
        captureListOrdersNetty
#set( $first = false )
#end
#if($backendMockOperations.contains("LSO"))
    #if( !$first ), 
#end
        captureListOrdersMock
#set( $first = false )
#end
);

#set( $first = true )

    verifyMockEndpoints = Arrays.asList(
#if($backendWebsocketOperations.contains("LSO"))
    #if( !$first ), 
#end
        verifyGetOrderWebSocket
#set( $first = false )
#end
#if($backendNettyOperations.contains("LSO"))
    #if( !$first ), 
#end
        verifyGetOrderNetty
#set( $first = false )
#end
);


    super.setup();

    /*
     * We use a flag to ensure routes are create or advised only once across all test classes
     * that extend this base class. A static initialization block cannot be used here
     * because it would run before Spring injects the camelContext, making it
     * unavailable during class loading.
     */
    if (!initialized) {


#if($backendRestOperations.contains("LSO"))
      // add a new endpoint at the end of the rest route
      AdviceWith.adviceWith(camelContext, "listOrdersRestRoute",
          a -> a.weaveAddLast().to("mock:captureListOrdersRest"));
#end

#if($backendSoapOperations.contains("LSO"))
      // add a new endpoint at the end of the soap route
      AdviceWith.adviceWith(camelContext, "listOrdersSoapRoute",
          a -> a.weaveAddLast().to("mock:captureListOrdersSoap"));
#end

#if($backendGrpcOperations.contains("LSO"))
      // add a new endpoint at the end of the grpc route
      AdviceWith.adviceWith(camelContext, "listOrdersGrpcRoute",
          a -> a.weaveAddLast().to("mock:captureListOrdersGrpc"));
#end

#if($backendSqlOperations.contains("LSO"))
    // add a new endpoint at the end of the sql route
    AdviceWith.adviceWith(camelContext, "listOrdersSqlRoute",
        a -> a.weaveAddLast().to("mock:captureListOrdersSql"));
#end

#if($backendJpaOperations.contains("LSO"))
    // add a new endpoint at the end of the jpa route
    AdviceWith.adviceWith(camelContext, "listOrdersJpaRoute",
        a -> a.weaveAddLast().to("mock:captureListOrdersJpa"));
#end

#if($backendCassandraOperations.contains("LSO"))
        AdviceWith.adviceWith(camelContext, "listOrdersCassandraRoute",
            a -> a.weaveAddLast().to("mock:captureListOrdersCassandra"));
#end

#if($backendMongoDbOperations.contains("LSO"))
        AdviceWith.adviceWith(camelContext, "listOrdersMongoDbRoute",
            a -> a.weaveAddLast().to("mock:captureListOrdersMongoDb"));
#end

#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
        // add a new endpoint at the end of the langchain4j embedding route
        AdviceWith.adviceWith(camelContext, "listOrdersLangchain4jembeddingRoute",
            a -> a.weaveAddLast().to("mock:captureListOrdersLangChain4jEmbedding"));
#end

#if($backendAwsDynamoDbOperations.contains("LSO"))
        AdviceWith.adviceWith(camelContext, "listOrdersAwsDynamoDbRoute",
            a -> a.weaveAddLast().to("mock:captureListOrdersAwsDynamoDb"));
#end

#if($backendMockOperations.contains("LSO"))
    // add a new endpoint at the end of the mock route
    AdviceWith.adviceWith(camelContext, "listOrdersMockRoute",
        a -> a.weaveAddLast().to("mock:captureListOrdersMock"));
#end

    }

    initialized = true;

#if( $framework.equals("SPRINGBOOT"))
#if( $backends.contains("SQL") || $backends.contains("JPA") || $backends.contains("CASSANDRA") || $backends.contains("MONGODB") || $backends.contains("AWSDYNAMODB"))
      super.resetBeforeAll();
#end
#elseif( $framework.equals("QUARKUS"))
#if( $backends.contains("SQL") || $backends.contains("JPA") || $interfaces.contains("WEBSOCKET") || $backends.contains("CASSANDRA") || $backends.contains("MONGODB") || $backends.contains("AWSDYNAMODB"))
      super.resetBeforeAll();
#end
#end
  }


  protected void setupListOrdersSuccessScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("LSO"))
    captureListOrdersRest.expectedMessageCount(1);
#end

#if($backendSoapOperations.contains("LSO"))
    captureListOrdersSoap.expectedMessageCount(1);
#end

#if($backendGrpcOperations.contains("LSO"))
      captureListOrdersGrpc.expectedMessageCount(1);
#end

#if($backendSqlOperations.contains("LSO"))
    captureListOrdersSql.expectedMessageCount(1);
#end

#if($backendJpaOperations.contains("LSO"))
    captureListOrdersJpa.expectedMessageCount(1);
#end

#if($backendCassandraOperations.contains("LSO"))
    captureListOrdersCassandra.expectedMessageCount(1);
#end

#if($backendMongoDbOperations.contains("LSO"))
    captureListOrdersMongoDb.expectedMessageCount(1);
#end

#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
    captureListOrdersLangChain4jEmbedding.expectedMessageCount(1);

    clearLangChain4jEmbeddingStore();
    seedEmbeddingForOrderId("1");
    seedEmbeddingForOrderId("2");
#end

#if($backendAwsDynamoDbOperations.contains("LSO"))
    captureListOrdersAwsDynamoDb.expectedMessageCount(1);
#end

#if($backendMockOperations.contains("LSO"))
    captureListOrdersMock.expectedMessageCount(1);
#end
  }


  protected void validateListOrdersSuccessScenario(String fileName, String page, String pageSize, String salesChannel, int expectedOrders) throws Exception {

    String requestFile = LISTORDERS_BASE_PATH_INFRA + fileName.replace("createorder", "createpurchase");

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("LSO"))

    captureListOrdersRest.assertIsSatisfied();
    assertThat((List<Order>) captureListOrdersRest.getReceivedExchanges().get(0).getIn().getBody()).hasSize(expectedOrders);

    wireMock.verify(getRequestedFor(urlPathEqualTo(purchaseRestApiUri))
        .withQueryParam("page", equalTo(page))
        .withQueryParam("pageSize", equalTo(pageSize))
        .withQueryParam("salesChannel", equalTo(salesChannel)));
#end


#if($backendSoapOperations.contains("LSO"))
    captureListOrdersSoap.assertIsSatisfied();
    assertThat((List<Order>) captureListOrdersSoap.getReceivedExchanges().get(0).getIn().getBody()).hasSize(expectedOrders);

    wireMock.verify(postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("LSO"))
    captureListOrdersGrpc.assertIsSatisfied();
    wireMock.verify(
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ListPurchases"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true))
    );
#end

#if($backendSqlOperations.contains("LSO"))
    captureListOrdersSql.assertIsSatisfied();
    assertThat((List<Order>) captureListOrdersSql.getReceivedExchanges().get(0).getIn().getBody()).hasSize(expectedOrders);
#end

#if($backendJpaOperations.contains("LSO"))
    captureListOrdersJpa.assertIsSatisfied();
    assertThat((List<Order>) captureListOrdersJpa.getReceivedExchanges().get(0).getIn().getBody()).hasSize(expectedOrders);
#end

## Determine which NoSQL backend is last in the chain (Cassandra -> MongoDB -> DynamoDB).
## Only the last one receives a valid cursor when multiple NoSQL backends coexist.
#set($isLastNoSqlCassandra = $backendCassandraOperations.contains("LSO") && !$backendMongoDbOperations.contains("LSO") && !$backendAwsDynamoDbOperations.contains("LSO"))
#set($isLastNoSqlMongodb = $backendMongoDbOperations.contains("LSO") && !$backendAwsDynamoDbOperations.contains("LSO"))
#set($isLastNoSqlDynamodb = $backendAwsDynamoDbOperations.contains("LSO"))
#if($backendCassandraOperations.contains("LSO"))
    captureListOrdersCassandra.assertIsSatisfied();
#if($isLastNoSqlCassandra)
    // Cursor-based backends restart from beginning when cursor is empty on page > 1, so skip hasSize check in that case
    if ((expectedOrders > 0 || Integer.parseInt(page) <= 1) && (Integer.parseInt(page) <= 1 || !lastNextCursor.isEmpty())) {
      assertThat((List<Order>) captureListOrdersCassandra.getReceivedExchanges().get(0).getIn().getBody()).hasSize(expectedOrders);
    }
#end
#end

#if($backendMongoDbOperations.contains("LSO"))
    captureListOrdersMongoDb.assertIsSatisfied();
#if($isLastNoSqlMongodb)
    if ((expectedOrders > 0 || Integer.parseInt(page) <= 1) && (Integer.parseInt(page) <= 1 || !lastNextCursor.isEmpty())) {
      assertThat((List<Order>) captureListOrdersMongoDb.getReceivedExchanges().get(0).getIn().getBody()).hasSize(expectedOrders);
    }
#end
#end

#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
    captureListOrdersLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
    // Top-k similarity search has no offset/limit pagination, so "page"/"pageSize" don't apply —
    // only the salesChannel metadata filter does. The seeded segments are salesChannel "ONLINE"
    // (see seedEmbeddingForOrderId): a matching query returns at least both (>= because vendors
    // without removeAll() support may retain earlier segments); any other salesChannel is an
    // exact, deterministic empty result via the metadata filter.
    if ("ONLINE".equals(salesChannel)) {
      assertThat((List<Order>) captureListOrdersLangChain4jEmbedding.getReceivedExchanges().get(0).getIn().getBody())
          .as("Embedding LSO should return the seeded segments").hasSizeGreaterThanOrEqualTo(2);
    } else {
      assertThat((List<Order>) captureListOrdersLangChain4jEmbedding.getReceivedExchanges().get(0).getIn().getBody())
          .as("Embedding LSO should return no segments for a salesChannel mismatch").isEmpty();
    }
#end

#if($backendAwsDynamoDbOperations.contains("LSO"))
    captureListOrdersAwsDynamoDb.assertIsSatisfied();
#if($isLastNoSqlDynamodb)
    if ((expectedOrders > 0 || Integer.parseInt(page) <= 1) && (Integer.parseInt(page) <= 1 || !lastNextCursor.isEmpty())) {
      assertThat((List<Order>) captureListOrdersAwsDynamoDb.getReceivedExchanges().get(0).getIn().getBody()).hasSize(expectedOrders);
    }
#end
#end

#if($backendMockOperations.contains("LSO"))
    captureListOrdersMock.assertIsSatisfied();
    assertThat((List<Order>) captureListOrdersMock.getReceivedExchanges().get(0).getIn().getBody()).hasSize(expectedOrders);
#end

  }

#if( $interfaces.contains("SOAP"))
  protected void setupListOrdersBadRequestFromTheCxfInterfaceScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("LSO"))
      captureListOrdersRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("LSO"))
      captureListOrdersSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("LSO"))
      captureListOrdersGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("LSO"))
      captureListOrdersSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("LSO"))
      captureListOrdersJpa.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("LSO"))
      captureListOrdersCassandra.expectedMessageCount(0);
#end

#if($backendMongoDbOperations.contains("LSO"))
      captureListOrdersMongoDb.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
    captureListOrdersLangChain4jEmbedding.expectedMessageCount(0);
#end

#if($backendAwsDynamoDbOperations.contains("LSO"))
      captureListOrdersAwsDynamoDb.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("LSO"))
      captureListOrdersMock.expectedMessageCount(0);
#end
  }

  protected void validateBadRequestFromTheCxfInterfaceScenario() throws Exception {

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("LSO"))
    captureListOrdersRest.assertIsSatisfied();
    wireMock.verify(0, getRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end

#if($backendSoapOperations.contains("LSO"))
    captureListOrdersSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("LSO"))
    captureListOrdersGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ListPurchases"))
    );
#end

#if($backendSqlOperations.contains("LSO"))
      captureListOrdersSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("LSO"))
      captureListOrdersJpa.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("LSO"))
      captureListOrdersCassandra.assertIsSatisfied();
#end

#if($backendMongoDbOperations.contains("LSO"))
      captureListOrdersMongoDb.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
    captureListOrdersLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendAwsDynamoDbOperations.contains("LSO"))
      captureListOrdersAwsDynamoDb.assertIsSatisfied();
#end

#if($backendMockOperations.contains("LSO"))
      captureListOrdersMock.assertIsSatisfied();
#end
  }
#end


  protected void setupListOrdersBadRequestFromTheInterfaceScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(1);

#if($backendRestOperations.contains("LSO"))
    captureListOrdersRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("LSO"))
    captureListOrdersSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("LSO"))
    captureListOrdersGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("LSO"))
    captureListOrdersSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("LSO"))
    captureListOrdersJpa.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("LSO"))
    captureListOrdersCassandra.expectedMessageCount(0);
#end

#if($backendMongoDbOperations.contains("LSO"))
    captureListOrdersMongoDb.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
    captureListOrdersLangChain4jEmbedding.expectedMessageCount(0);
#end

#if($backendAwsDynamoDbOperations.contains("LSO"))
    captureListOrdersAwsDynamoDb.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("LSO"))
    captureListOrdersMock.expectedMessageCount(0);
#end
  }

  protected void validateBadRequestFromTheInterfaceScenario() throws Exception {

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("LSO"))
    captureListOrdersRest.assertIsSatisfied();
    wireMock.verify(0, getRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end

#if($backendSoapOperations.contains("LSO"))
    captureListOrdersSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("LSO"))
    captureListOrdersGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ListPurchases"))
    );
#end

#if($backendSqlOperations.contains("LSO"))
      captureListOrdersSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("LSO"))
      captureListOrdersJpa.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("LSO"))
      captureListOrdersCassandra.assertIsSatisfied();
#end

#if($backendMongoDbOperations.contains("LSO"))
      captureListOrdersMongoDb.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
    captureListOrdersLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendAwsDynamoDbOperations.contains("LSO"))
      captureListOrdersAwsDynamoDb.assertIsSatisfied();
#end

#if($backendMockOperations.contains("LSO"))
      captureListOrdersMock.assertIsSatisfied();
#end
  }


#if($backendRestOperations.contains("LSO"))
  protected void setupListOrdersErrorFromTheRestBackendScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(1);

#if($backendRestOperations.contains("LSO"))
    captureListOrdersRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("LSO"))
    captureListOrdersSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("LSO"))
    captureListOrdersGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("LSO"))
    captureListOrdersSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("LSO"))
    captureListOrdersJpa.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("LSO"))
    captureListOrdersCassandra.expectedMessageCount(0);
#end

#if($backendMongoDbOperations.contains("LSO"))
    captureListOrdersMongoDb.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
    captureListOrdersLangChain4jEmbedding.expectedMessageCount(0);
#end

#if($backendAwsDynamoDbOperations.contains("LSO"))
    captureListOrdersAwsDynamoDb.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("LSO"))
    captureListOrdersMock.expectedMessageCount(0);
#end
  }


  protected void validateErrorFromTheRestBackendScenario(String page, String pageSize, String salesChannel) throws Exception {

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("LSO"))
    captureListOrdersRest.assertIsSatisfied();

    wireMock.verify(getRequestedFor(urlPathEqualTo(purchaseRestApiUri))
        .withQueryParam("page", equalTo(page))
        .withQueryParam("pageSize", equalTo(pageSize))
        .withQueryParam("salesChannel", equalTo(salesChannel)));
#end

#if($backendSoapOperations.contains("LSO"))
    captureListOrdersSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("LSO"))
    captureListOrdersGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ListPurchases"))
    );
#end

#if($backendSqlOperations.contains("LSO"))
    captureListOrdersSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("LSO"))
    captureListOrdersJpa.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("LSO"))
    captureListOrdersCassandra.assertIsSatisfied();
#end

#if($backendMongoDbOperations.contains("LSO"))
    captureListOrdersMongoDb.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
    captureListOrdersLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendAwsDynamoDbOperations.contains("LSO"))
    captureListOrdersAwsDynamoDb.assertIsSatisfied();
#end

#if($backendMockOperations.contains("LSO"))
    captureListOrdersMock.assertIsSatisfied();
#end
  }
#end

#if($backendSoapOperations.contains("LSO"))
  protected void setupListOrdersSoapFaultFromTheSoapBackendScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(1);

#if($backendRestOperations.contains("LSO"))
    captureListOrdersRest.expectedMessageCount(1);
#end

#if($backendSoapOperations.contains("LSO"))
    captureListOrdersSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("LSO"))
    captureListOrdersGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("LSO"))
    captureListOrdersSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("LSO"))
    captureListOrdersJpa.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("LSO"))
    captureListOrdersCassandra.expectedMessageCount(0);
#end

#if($backendMongoDbOperations.contains("LSO"))
    captureListOrdersMongoDb.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
    captureListOrdersLangChain4jEmbedding.expectedMessageCount(0);
#end

#if($backendAwsDynamoDbOperations.contains("LSO"))
    captureListOrdersAwsDynamoDb.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("LSO"))
    captureListOrdersMock.expectedMessageCount(0);
#end
  }


  protected void validateSoapFaultFromTheSoapBackendScenario(String fileName, String page, String pageSize, String salesChannel, int expectedOrders) throws Exception {

    String requestFile = LISTORDERS_BASE_PATH_INFRA + fileName.replace("createorder", "createpurchase");

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("LSO"))
    captureListOrdersRest.assertIsSatisfied();
    assertThat((List<Order>) captureListOrdersRest.getReceivedExchanges().get(0).getIn().getBody()).hasSize(expectedOrders);

    wireMock.verify(getRequestedFor(urlPathEqualTo(purchaseRestApiUri))
        .withQueryParam("page", equalTo(page))
        .withQueryParam("pageSize", equalTo(pageSize))
        .withQueryParam("salesChannel", equalTo(salesChannel)));
#end


#if($backendSoapOperations.contains("LSO"))
    captureListOrdersSoap.assertIsSatisfied();

    wireMock.verify(postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("LSO"))
    captureListOrdersGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ListPurchases"))
    );
#end

#if($backendSqlOperations.contains("LSO"))
      captureListOrdersSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("LSO"))
      captureListOrdersJpa.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("LSO"))
    captureListOrdersCassandra.assertIsSatisfied();
#end

#if($backendMongoDbOperations.contains("LSO"))
    captureListOrdersMongoDb.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
    captureListOrdersLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendAwsDynamoDbOperations.contains("LSO"))
    captureListOrdersAwsDynamoDb.assertIsSatisfied();
#end

#if($backendMockOperations.contains("LSO"))
    captureListOrdersMock.assertIsSatisfied();
#end
  }
#end


#if($backendGrpcOperations.contains("LSO"))
  protected void setupListOrdersErrorFromTheGrpcBackendScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(1);

#if($backendRestOperations.contains("LSO"))
      captureListOrdersRest.expectedMessageCount(1);
#end

#if($backendSoapOperations.contains("LSO"))
      captureListOrdersSoap.expectedMessageCount(1);
#end

#if($backendGrpcOperations.contains("LSO"))
      captureListOrdersGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("LSO"))
      captureListOrdersSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("LSO"))
      captureListOrdersJpa.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("LSO"))
      captureListOrdersCassandra.expectedMessageCount(0);
#end

#if($backendMongoDbOperations.contains("LSO"))
      captureListOrdersMongoDb.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
    captureListOrdersLangChain4jEmbedding.expectedMessageCount(0);
#end

#if($backendAwsDynamoDbOperations.contains("LSO"))
      captureListOrdersAwsDynamoDb.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("LSO"))
      captureListOrdersMock.expectedMessageCount(0);
#end
  }


  protected void validateErrorFromTheGrpcBackendScenario(String fileName, String page, String pageSize, String salesChannel, int expectedOrders) throws Exception {

    String requestFile = LISTORDERS_BASE_PATH_INFRA + fileName.replace("createorder", "createpurchase");

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("LSO"))
      captureListOrdersRest.assertIsSatisfied();
    assertThat((List<Order>) captureListOrdersRest.getReceivedExchanges().get(0).getIn().getBody()).hasSize(expectedOrders);

    wireMock.verify(getRequestedFor(urlPathEqualTo(purchaseRestApiUri))
        .withQueryParam("page", equalTo(page))
        .withQueryParam("pageSize", equalTo(pageSize))
        .withQueryParam("salesChannel", equalTo(salesChannel)));
#end


#if($backendSoapOperations.contains("LSO"))
      captureListOrdersSoap.assertIsSatisfied();

    wireMock.verify(postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("LSO"))
      captureListOrdersGrpc.assertIsSatisfied();
    wireMock.verify(
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ListPurchases"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true))
    );
#end

#if($backendSqlOperations.contains("LSO"))
      captureListOrdersSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("LSO"))
      captureListOrdersJpa.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("LSO"))
      captureListOrdersCassandra.assertIsSatisfied();
#end

#if($backendMongoDbOperations.contains("LSO"))
      captureListOrdersMongoDb.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
    captureListOrdersLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendAwsDynamoDbOperations.contains("LSO"))
      captureListOrdersAwsDynamoDb.assertIsSatisfied();
#end

#if($backendMockOperations.contains("LSO"))
      captureListOrdersMock.assertIsSatisfied();
#end
  }
#end



}

