#parse("/__dbvendor_variables.vm")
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
import java.util.Objects;
import org.apache.camel.builder.AdviceWith;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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

#if( $backendRestOperations.contains("GEO") || $backendSoapOperations.contains("GEO") || $backendGrpcOperations.contains("GEO"))
import static com.github.tomakehurst.wiremock.client.WireMock.binaryEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToXml;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathTemplate;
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
 * Integration test for REST interface GetOrder operation.
 */

public class GetOrderIntegrationTest extends IntegrationTest {

  protected static final String GETORDER_BASE_PATH_API = BASE_PATH_API + "%s/getorder/";
  protected static final String GETORDER_BASE_PATH_INFRA = BASE_PATH_INFRA + "%s/getpurchase/";

#if($backendRestOperations.contains("GEO"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{backend-purchase-rest-api.uri}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "backend-purchase-rest-api.uri")
#end
  protected String purchaseRestApiUri;

  @EndpointInject("mock:captureGetOrderRest")
  protected MockEndpoint captureGetOrderRest;
#end

#if($backendSoapOperations.contains("GEO"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{backend-purchase-soap-service.uri}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "backend-purchase-soap-service.uri")
#end
  protected String purchaseSoapApiUri;

  @EndpointInject("mock:captureGetOrderSoap")
  protected MockEndpoint captureGetOrderSoap;
#end

#if($backendGrpcOperations.contains("GEO"))
  @EndpointInject("mock:captureGetOrderGrpc")
  protected MockEndpoint captureGetOrderGrpc;
#end

#if($backendSqlOperations.contains("GEO"))
  @EndpointInject("mock:captureGetOrderSql")
  protected MockEndpoint captureGetOrderSql;
#end

#if($backendJpaOperations.contains("GEO"))
  @EndpointInject("mock:captureGetOrderJpa")
  protected MockEndpoint captureGetOrderJpa;
#end

#if($backendCassandraOperations.contains("GEO"))
  @EndpointInject("mock:captureGetOrderCassandra")
  protected MockEndpoint captureGetOrderCassandra;
#end

#if($backendMongoDbOperations.contains("GEO"))
  @EndpointInject("mock:captureGetOrderMongoDb")
  protected MockEndpoint captureGetOrderMongoDb;
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
  @EndpointInject("mock:captureGetOrderLangChain4jEmbedding")
  protected MockEndpoint captureGetOrderLangChain4jEmbedding;
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
  @EndpointInject("mock:captureGetOrderAwsDynamoDb")
  protected MockEndpoint captureGetOrderAwsDynamoDb;
#end

#if($backendWebsocketOperations.contains("GEO"))
  @EndpointInject("mock:verifyGetOrderWebSocket")
  protected MockEndpoint verifyGetOrderWebSocket;

  @EndpointInject("mock:captureGetOrderWebSocket")
  protected MockEndpoint captureGetOrderWebSocket;
#end

#if($backendNettyOperations.contains("GEO"))
  @EndpointInject("mock:verifyGetOrderNetty")
  protected MockEndpoint verifyGetOrderNetty;

  @EndpointInject("mock:captureGetOrderNetty")
  protected MockEndpoint captureGetOrderNetty;
#end

#if($backendMockOperations.contains("GEO"))
  @EndpointInject("mock:captureGetOrderMock")
  protected MockEndpoint captureGetOrderMock;
#end

  private static boolean initialized = false;

  public void setup() throws Exception {
#set( $first = true )

    captureMockEndpoints = Arrays.asList(
        captureError,
#if($backendRestOperations.contains("GEO"))
    #if( !$first ), 
#end
        captureGetOrderRest
#set( $first = false )
#end
#if($backendSoapOperations.contains("GEO"))
    #if( !$first ), 
#end
        captureGetOrderSoap
#set( $first = false )
#end
#if($backendGrpcOperations.contains("GEO"))
    #if( !$first ),
#end
        captureGetOrderGrpc
#set( $first = false )
#end
#if($backendSqlOperations.contains("GEO"))
    #if( !$first ), 
#end
        captureGetOrderSql
#set( $first = false )
#end
#if($backendJpaOperations.contains("GEO"))
    #if( !$first ), 
#end
        captureGetOrderJpa
#set( $first = false )
#end
#if($backendCassandraOperations.contains("GEO"))
    #if( !$first ), 
#end
        captureGetOrderCassandra
#set( $first = false )
#end
#if($backendMongoDbOperations.contains("GEO"))
    #if( !$first ), 
#end
        captureGetOrderMongoDb
#set( $first = false )
#end
#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    #if( !$first ),
#end
        captureGetOrderLangChain4jEmbedding
#set( $first = false )
#end
#if($backendAwsDynamoDbOperations.contains("GEO"))
    #if( !$first ), 
#end
        captureGetOrderAwsDynamoDb
#set( $first = false )
#end
#if($backendWebsocketOperations.contains("GEO"))
    #if( !$first ), 
#end
        captureGetOrderWebSocket
#set( $first = false )
#end
#if($backendNettyOperations.contains("GEO"))
    #if( !$first ), 
#end
        captureGetOrderNetty
#set( $first = false )
#end
#if($backendMockOperations.contains("GEO"))
    #if( !$first ), 
#end
        captureGetOrderMock
#set( $first = false )
#end
);

#set( $first = true )

    verifyMockEndpoints = Arrays.asList(
#if($backendWebsocketOperations.contains("GEO"))
    #if( !$first ), 
#end
        verifyGetOrderWebSocket
#set( $first = false )
#end
#if($backendNettyOperations.contains("GEO"))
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


#if($backendRestOperations.contains("GEO"))
      // add a new endpoint at the end of the rest route
      AdviceWith.adviceWith(camelContext, "getOrderRestRoute",
          a -> a.weaveAddLast().to("mock:captureGetOrderRest"));
#end

#if($backendSoapOperations.contains("GEO"))
      // add a new endpoint at the end of the soap route
      AdviceWith.adviceWith(camelContext, "getOrderSoapRoute",
          a -> a.weaveAddLast().to("mock:captureGetOrderSoap"));
#end

#if($backendGrpcOperations.contains("GEO"))
      // add a new endpoint at the end of the soap grpc
      AdviceWith.adviceWith(camelContext, "getOrderGrpcRoute",
          a -> a.weaveAddLast().to("mock:captureGetOrderGrpc"));
#end

#if($backendSqlOperations.contains("GEO"))
    // add a new endpoint at the end of the sql route
    AdviceWith.adviceWith(camelContext, "getOrderSqlRoute",
        a -> a.weaveAddLast().to("mock:captureGetOrderSql"));
#end

#if($backendJpaOperations.contains("GEO"))
    // add a new endpoint at the end of the jpa route
    AdviceWith.adviceWith(camelContext, "getOrderJpaRoute",
        a -> a.weaveAddLast().to("mock:captureGetOrderJpa"));
#end

#if($backendCassandraOperations.contains("GEO"))
        AdviceWith.adviceWith(camelContext, "getOrderCassandraRoute",
            a -> a.weaveAddLast().to("mock:captureGetOrderCassandra"));
#end

#if($backendMongoDbOperations.contains("GEO"))
        AdviceWith.adviceWith(camelContext, "getOrderMongoDbRoute",
            a -> a.weaveAddLast().to("mock:captureGetOrderMongoDb"));
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
        // add a new endpoint at the end of the langchain4j embedding route
        AdviceWith.adviceWith(camelContext, "getOrderLangchain4jembeddingRoute",
            a -> a.weaveAddLast().to("mock:captureGetOrderLangChain4jEmbedding"));
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
        AdviceWith.adviceWith(camelContext, "getOrderAwsDynamoDbRoute",
            a -> a.weaveAddLast().to("mock:captureGetOrderAwsDynamoDb"));
#end

#if($backendMockOperations.contains("GEO"))
    // add a new endpoint at the end of the mock route
    AdviceWith.adviceWith(camelContext, "getOrderMockRoute",
        a -> a.weaveAddLast().to("mock:captureGetOrderMock"));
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



  protected void setupGetOrderSuccessScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("GEO"))
    captureGetOrderRest.expectedMessageCount(1);
#end

#if($backendSoapOperations.contains("GEO"))
    captureGetOrderSoap.expectedMessageCount(1);
#end

#if($backendGrpcOperations.contains("GEO"))
    captureGetOrderGrpc.expectedMessageCount(1);
#end

#if($backendSqlOperations.contains("GEO"))
    captureGetOrderSql.expectedMessageCount(1);
#end

#if($backendJpaOperations.contains("GEO"))
    captureGetOrderJpa.expectedMessageCount(1);
#end

#if($backendCassandraOperations.contains("GEO"))
    captureGetOrderCassandra.expectedMessageCount(1);
#end

#if($backendMongoDbOperations.contains("GEO"))
    captureGetOrderMongoDb.expectedMessageCount(1);
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    captureGetOrderLangChain4jEmbedding.expectedMessageCount(1);

    // The embedding GEO route throws DataNotFoundException when the orderId is absent,
    // so the store must be seeded with the id the success scenarios fetch.
    clearLangChain4jEmbeddingStore();
    seedEmbeddingForOrderId("1");
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
    captureGetOrderAwsDynamoDb.expectedMessageCount(1);
#end

#if($backendMockOperations.contains("GEO"))
    captureGetOrderMock.expectedMessageCount(1);
#end

  }


  protected void validateGetOrderSuccessScenario(String fileName, String orderId, String salesChannel) throws Exception {

    String requestFile = GETORDER_BASE_PATH_INFRA + fileName.replace("createorder", "createpurchase");

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("GEO"))
    captureGetOrderRest.assertIsSatisfied();
    validateOrder(captureGetOrderRest.getReceivedExchanges().get(0).getIn().getBody(${package}.model.domain.Order.class));

    wireMock.verify(getRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
        .withPathParam("id", equalTo(orderId))
        .withQueryParam("salesChannel", equalTo(salesChannel)));
#end


#if($backendSoapOperations.contains("GEO"))
    captureGetOrderSoap.assertIsSatisfied();
    validateOrder(captureGetOrderSoap.getReceivedExchanges().get(0).getIn().getBody(${package}.model.domain.Order.class));

    wireMock.verify(postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("GEO"))
    captureGetOrderGrpc.assertIsSatisfied();
    wireMock.verify(
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/GetPurchase"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true))
    );
#end

#if($backendSqlOperations.contains("GEO"))
     captureGetOrderSql.assertIsSatisfied();
     validateOrder(captureGetOrderSql.getReceivedExchanges().get(0).getIn().getBody(${package}.model.domain.Order.class));
#end

#if($backendJpaOperations.contains("GEO"))
     captureGetOrderJpa.assertIsSatisfied();
     validateOrder(captureGetOrderJpa.getReceivedExchanges().get(0).getIn().getBody(${package}.model.domain.Order.class));
#end

#if($backendCassandraOperations.contains("GEO"))
      captureGetOrderCassandra.assertIsSatisfied();
      validateOrder(captureGetOrderCassandra.getReceivedExchanges().get(0).getIn().getBody(${package}.model.domain.Order.class));
#end

#if($backendMongoDbOperations.contains("GEO"))
      captureGetOrderMongoDb.assertIsSatisfied();
      validateOrder(captureGetOrderMongoDb.getReceivedExchanges().get(0).getIn().getBody(${package}.model.domain.Order.class));
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    captureGetOrderLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    // The seeded segment should still be present after the read.
    assertThat(searchEmbeddingsByOrderId(orderId))
        .as("Embedding store should still contain the fetched orderId").isNotEmpty();
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
      captureGetOrderAwsDynamoDb.assertIsSatisfied();
      validateOrder(captureGetOrderAwsDynamoDb.getReceivedExchanges().get(0).getIn().getBody(${package}.model.domain.Order.class));
#end

#if($backendMockOperations.contains("GEO"))
      captureGetOrderMock.assertIsSatisfied();
#end
  }



  protected void setupGetOrderNotFoundScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(1);

#if($backendRestOperations.contains("GEO"))
    captureGetOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("GEO"))
    captureGetOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("GEO"))
    captureGetOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("GEO"))
    captureGetOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("GEO"))
    captureGetOrderJpa.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("GEO"))
    captureGetOrderCassandra.expectedMessageCount(0);
#end

#if($backendMongoDbOperations.contains("GEO"))
    captureGetOrderMongoDb.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    captureGetOrderLangChain4jEmbedding.expectedMessageCount(0);
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
    captureGetOrderAwsDynamoDb.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("GEO"))
    captureGetOrderMock.expectedMessageCount(0);
#end
  }

  protected void validateGetOrderNotFoundScenario(String orderId, String salesChannel) throws Exception {

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("GEO"))
    captureGetOrderRest.assertIsSatisfied();

    wireMock.verify(getRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
        .withPathParam("id", equalTo(orderId))
        .withQueryParam("salesChannel", equalTo(salesChannel)));
#end


#if($backendSoapOperations.contains("GEO"))
      captureGetOrderSoap.assertIsSatisfied();

#if($backendRestOperations.contains("GEO"))
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#else
    wireMock.verify(1, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end
#end

#if($backendGrpcOperations.contains("GEO"))
    captureGetOrderGrpc.assertIsSatisfied();
#if($backendRestOperations.contains("GEO") || $backendSoapOperations.contains("GEO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/GetPurchase"))
    );
#else
    wireMock.verify(1,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/GetPurchase"))
    );
#end
#end

#if($backendSqlOperations.contains("GEO"))
      captureGetOrderSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("GEO"))
      captureGetOrderJpa.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("GEO"))
      captureGetOrderCassandra.assertIsSatisfied();
#end

#if($backendMongoDbOperations.contains("GEO"))
      captureGetOrderMongoDb.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
      captureGetOrderLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
      captureGetOrderAwsDynamoDb.assertIsSatisfied();
#end

#if($backendMockOperations.contains("GEO"))
      captureGetOrderMock.assertIsSatisfied();
#end
  }

#if( $interfaces.contains("SOAP"))
  protected void setupGetOrderBadRequestFromTheCxfInterfaceScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("GEO"))
      captureGetOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("GEO"))
      captureGetOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("GEO"))
      captureGetOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("GEO"))
      captureGetOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("GEO"))
      captureGetOrderJpa.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("GEO"))
      captureGetOrderCassandra.expectedMessageCount(0);
#end

#if($backendMongoDbOperations.contains("GEO"))
      captureGetOrderMongoDb.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    captureGetOrderLangChain4jEmbedding.expectedMessageCount(0);
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
      captureGetOrderAwsDynamoDb.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("GEO"))
      captureGetOrderMock.expectedMessageCount(0);
#end
  }


  protected void validateBadRequestFromTheCxfInterfaceScenario() throws Exception {

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("GEO"))
    captureGetOrderRest.assertIsSatisfied();
    wireMock.verify(0, getRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end

#if($backendSoapOperations.contains("GEO"))
      captureGetOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("GEO"))
    captureGetOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/GetPurchase"))
    );
#end

#if($backendSqlOperations.contains("GEO"))
      captureGetOrderSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("GEO"))
      captureGetOrderJpa.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("GEO"))
      captureGetOrderCassandra.assertIsSatisfied();
#end

#if($backendMongoDbOperations.contains("GEO"))
      captureGetOrderMongoDb.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    captureGetOrderLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
      captureGetOrderAwsDynamoDb.assertIsSatisfied();
#end

#if($backendMockOperations.contains("GEO"))
      captureGetOrderMock.assertIsSatisfied();
#end
  }
#end


  protected void setupGetOrderBadRequestFromTheInterfaceScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(1);

#if($backendRestOperations.contains("GEO"))
    captureGetOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("GEO"))
    captureGetOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("GEO"))
    captureGetOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("GEO"))
    captureGetOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("GEO"))
    captureGetOrderJpa.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("GEO"))
      captureGetOrderCassandra.expectedMessageCount(0);
#end

#if($backendMongoDbOperations.contains("GEO"))
      captureGetOrderMongoDb.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    captureGetOrderLangChain4jEmbedding.expectedMessageCount(0);
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
      captureGetOrderAwsDynamoDb.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("GEO"))
      captureGetOrderMock.expectedMessageCount(0);
#end
  }


  protected void validateBadRequestFromTheInterfaceScenario() throws Exception {

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("GEO"))
    captureGetOrderRest.assertIsSatisfied();
    wireMock.verify(0, getRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end

#if($backendSoapOperations.contains("GEO"))
    captureGetOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("GEO"))
    captureGetOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/GetPurchase"))
    );
#end

#if($backendSqlOperations.contains("GEO"))
      captureGetOrderSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("GEO"))
      captureGetOrderJpa.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("GEO"))
      captureGetOrderCassandra.assertIsSatisfied();
#end

#if($backendMongoDbOperations.contains("GEO"))
      captureGetOrderMongoDb.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    captureGetOrderLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
      captureGetOrderAwsDynamoDb.assertIsSatisfied();
#end

#if($backendMockOperations.contains("GEO"))
      captureGetOrderMock.assertIsSatisfied();
#end
  }


#if($interfaces.contains("REST") || $interfaces.contains("GRAPHQL"))
protected void setupGetOrderEmptyPathParameterFromTheInterfaceScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(1);

#if($backendRestOperations.contains("GEO"))
    captureGetOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("GEO"))
    captureGetOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("GEO"))
    captureGetOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("GEO"))
    captureGetOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("GEO"))
    captureGetOrderJpa.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("GEO"))
    captureGetOrderCassandra.expectedMessageCount(0);
#end

#if($backendMongoDbOperations.contains("GEO"))
    captureGetOrderMongoDb.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    captureGetOrderLangChain4jEmbedding.expectedMessageCount(0);
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
    captureGetOrderAwsDynamoDb.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("GEO"))
    captureGetOrderMock.expectedMessageCount(0);
#end
}

  protected void validateEmptyPathParameterFromTheInterfaceScenario() throws Exception {

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("GEO"))
    captureGetOrderRest.assertIsSatisfied();
    wireMock.verify(0, getRequestedFor(urlEqualTo(purchaseRestApiUri)));

#end

#if($backendSoapOperations.contains("GEO"))
      captureGetOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("GEO"))
    captureGetOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/GetPurchase"))
    );
#end

#if($backendSqlOperations.contains("GEO"))
      captureGetOrderSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("GEO"))
      captureGetOrderJpa.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("GEO"))
      captureGetOrderCassandra.assertIsSatisfied();
#end

#if($backendMongoDbOperations.contains("GEO"))
      captureGetOrderMongoDb.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    captureGetOrderLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
      captureGetOrderAwsDynamoDb.assertIsSatisfied();
#end

#if($backendMockOperations.contains("GEO"))
      captureGetOrderMock.assertIsSatisfied();
#end
  }
#end

#if($backendRestOperations.contains("GEO"))
  protected void setupGetOrderErrorFromTheRestBackendScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(1);

#if($backendRestOperations.contains("GEO"))
    captureGetOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("GEO"))
    captureGetOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("GEO"))
    captureGetOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("GEO"))
    captureGetOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("GEO"))
    captureGetOrderJpa.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("GEO"))
    captureGetOrderCassandra.expectedMessageCount(0);
#end

#if($backendMongoDbOperations.contains("GEO"))
    captureGetOrderMongoDb.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    captureGetOrderLangChain4jEmbedding.expectedMessageCount(0);
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
    captureGetOrderAwsDynamoDb.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("GEO"))
    captureGetOrderMock.expectedMessageCount(0);
#end
  }


  protected void validateErrorFromTheRestBackendScenario(String orderId, String salesChannel) throws Exception {

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("GEO"))
    captureGetOrderRest.assertIsSatisfied();

    wireMock.verify(getRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
        .withPathParam("id", equalTo(orderId))
        .withQueryParam("salesChannel", equalTo(salesChannel)));
#end


#if($backendSoapOperations.contains("GEO"))
    captureGetOrderSoap.assertIsSatisfied();

    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("GEO"))
    captureGetOrderGrpc.assertIsSatisfied();

    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/GetPurchase"))
    );
#end

#if($backendSqlOperations.contains("GEO"))
      captureGetOrderSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("GEO"))
      captureGetOrderJpa.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("GEO"))
      captureGetOrderCassandra.assertIsSatisfied();
#end

#if($backendMongoDbOperations.contains("GEO"))
      captureGetOrderMongoDb.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    captureGetOrderLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
      captureGetOrderAwsDynamoDb.assertIsSatisfied();
#end

#if($backendMockOperations.contains("GEO"))
      captureGetOrderMock.assertIsSatisfied();
#end
  }
#end

#if($backendSoapOperations.contains("GEO"))
protected void setupGetOrderSoapFaultFromTheSoapBackendScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(1);

#if($backendRestOperations.contains("GEO"))
    captureGetOrderRest.expectedMessageCount(1);
#end

#if($backendSoapOperations.contains("GEO"))
    captureGetOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("GEO"))
    captureGetOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("GEO"))
    captureGetOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("GEO"))
    captureGetOrderJpa.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("GEO"))
    captureGetOrderCassandra.expectedMessageCount(0);
#end

#if($backendMongoDbOperations.contains("GEO"))
    captureGetOrderMongoDb.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    captureGetOrderLangChain4jEmbedding.expectedMessageCount(0);
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
    captureGetOrderAwsDynamoDb.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("GEO"))
    captureGetOrderMock.expectedMessageCount(0);
#end
  }


  protected void validateSoapFaultFromTheSoapBackendScenario(String fileName, String orderId, String salesChannel) throws Exception {

    String requestFile = GETORDER_BASE_PATH_INFRA + fileName.replace("createorder", "createpurchase");

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("GEO"))
    captureGetOrderRest.assertIsSatisfied();
    validateOrder(captureGetOrderRest.getReceivedExchanges().get(0).getIn().getBody(${package}.model.domain.Order.class));

    wireMock.verify(getRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
        .withPathParam("id", equalTo(orderId))
        .withQueryParam("salesChannel", equalTo(salesChannel)));
#end


#if($backendSoapOperations.contains("GEO"))
    captureGetOrderSoap.assertIsSatisfied();

    wireMock.verify(postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("GEO"))
    captureGetOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/GetPurchase"))
    );
#end

#if($backendSqlOperations.contains("GEO"))
      captureGetOrderSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("GEO"))
      captureGetOrderJpa.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("GEO"))
      captureGetOrderCassandra.assertIsSatisfied();
#end

#if($backendMongoDbOperations.contains("GEO"))
      captureGetOrderMongoDb.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    captureGetOrderLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
      captureGetOrderAwsDynamoDb.assertIsSatisfied();
#end

#if($backendMockOperations.contains("GEO"))
      captureGetOrderMock.assertIsSatisfied();
#end
  }
#end


#if($backendGrpcOperations.contains("GEO"))
  protected void setupGetOrderErrorFromTheGrpcBackendScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(1);

#if($backendRestOperations.contains("GEO"))
      captureGetOrderRest.expectedMessageCount(1);
#end

#if($backendSoapOperations.contains("GEO"))
      captureGetOrderSoap.expectedMessageCount(1);
#end

#if($backendGrpcOperations.contains("GEO"))
      captureGetOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("GEO"))
      captureGetOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("GEO"))
      captureGetOrderJpa.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("GEO"))
      captureGetOrderCassandra.expectedMessageCount(0);
#end

#if($backendMongoDbOperations.contains("GEO"))
      captureGetOrderMongoDb.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    captureGetOrderLangChain4jEmbedding.expectedMessageCount(0);
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
      captureGetOrderAwsDynamoDb.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("GEO"))
      captureGetOrderMock.expectedMessageCount(0);
#end
  }


  protected void validateErrorFromTheGrpcBackendScenario(String fileName, String orderId, String salesChannel) throws Exception {

    String requestFile = GETORDER_BASE_PATH_INFRA + fileName.replace("createorder", "createpurchase");

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("GEO"))
      captureGetOrderRest.assertIsSatisfied();
    validateOrder(captureGetOrderRest.getReceivedExchanges().get(0).getIn().getBody(${package}.model.domain.Order.class));

    wireMock.verify(getRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
        .withPathParam("id", equalTo(orderId))
        .withQueryParam("salesChannel", equalTo(salesChannel)));
#end


#if($backendSoapOperations.contains("GEO"))
      captureGetOrderSoap.assertIsSatisfied();

    wireMock.verify(postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("GEO"))
      captureGetOrderGrpc.assertIsSatisfied();
    wireMock.verify(
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/GetPurchase"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true))
    );
#end

#if($backendSqlOperations.contains("GEO"))
      captureGetOrderSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("GEO"))
      captureGetOrderJpa.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("GEO"))
      captureGetOrderCassandra.assertIsSatisfied();
#end

#if($backendMongoDbOperations.contains("GEO"))
      captureGetOrderMongoDb.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
    captureGetOrderLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
      captureGetOrderAwsDynamoDb.assertIsSatisfied();
#end

#if($backendMockOperations.contains("GEO"))
      captureGetOrderMock.assertIsSatisfied();
#end
  }
#end


  private void validateOrder(
      ${package}.model.domain.Order order) {

    assertThat(order.getId()).isNotEmpty();
    assertThat(order.getOrderDate()).isNotNull();
    assertThat(order.getLastUpdateTimestamp()).isNotNull();
    assertThat(order.getItems()).hasSize(5);
    assertThat(order.getItems().stream().map(item -> item.getId().toString()).toList()).allMatch(Objects::nonNull);
  }



}

