#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.routes.central;

import static org.assertj.core.api.Assertions.assertThat;

import ${package}.model.domain.Order;
import ${package}.routes.UnitTest;
import ${package}.utils.testdata.ListOrdersDomainTestDataProducer;
import ${package}.utils.testdata.ListOrdersDomainTestDataProducer.RequestScenarios;
import ${package}.utils.testdata.RequestResponseScenario;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.camel.EndpointInject;
import org.apache.camel.Exchange;
import org.apache.camel.ValidationException;
import org.apache.camel.builder.AdviceWith;
import org.apache.camel.builder.ExchangeBuilder;
import org.apache.camel.component.mock.MockEndpoint;
import org.camelbee.config.CamelBeeRouteConfigurer;
import org.junit.jupiter.api.Test;

#if( $framework.equals("SPRINGBOOT"))
import org.camelbee.config.CamelBeeTracingConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.BeforeEach;
#elseif( $framework.equals("QUARKUS"))
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
#end

/**
 * Unit Test for testing sunny and rainy day scenarios for the Ubuy Rest backend
 * in the Order Route.
 *
 * @author camelbee
 *
 */
#if( $framework.equals("SPRINGBOOT"))
@SpringBootTest(classes = {
    CentralListOrdersRoute.class,
    CamelBeeRouteConfigurer.class,
    CamelBeeTracingConfiguration.class
})
class CentralListOrdersRouteUnitTest extends UnitTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(CentralListOrdersRouteUnitTest.class)
@TestInstance(Lifecycle.PER_CLASS)
public class CentralListOrdersRouteUnitTest extends UnitTest {
#end

#if($backendRestOperations.contains("LSO"))
  @EndpointInject(value = "mock:listOrdersRestEndpoint")
  protected MockEndpoint mockListOrdersRestEndpoint;
#end

#if($backendSoapOperations.contains("LSO"))
  @EndpointInject(value = "mock:listOrdersSoapEndpoint")
  protected MockEndpoint mockListOrdersSoapEndpoint;
#end

#if($backendGrpcOperations.contains("LSO"))
  @EndpointInject(value = "mock:listOrdersGrpcEndpoint")
  protected MockEndpoint mockListOrdersGrpcEndpoint;
#end

#if($backendSqlOperations.contains("LSO"))
  @EndpointInject(value = "mock:listOrdersSqlEndpoint")
  protected MockEndpoint mockListOrdersSqlEndpoint;
#end

#if($backendJpaOperations.contains("LSO"))
  @EndpointInject(value = "mock:listOrdersJpaEndpoint")
  protected MockEndpoint mockListOrdersJpaEndpoint;
#end

#if($backendCassandraOperations.contains("LSO"))
  @EndpointInject(value = "mock:listOrdersCassandraEndpoint")
  protected MockEndpoint mockListOrdersCassandraEndpoint;
#end

#if($backendMongoDbOperations.contains("LSO"))
  @EndpointInject(value = "mock:listOrdersMongoDbEndpoint")
  protected MockEndpoint mockListOrdersMongoDbEndpoint;
#end

#if($backendAwsDynamoDbOperations.contains("LSO"))
  @EndpointInject(value = "mock:listOrdersAwsDynamoDbEndpoint")
  protected MockEndpoint mockListOrdersAwsDynamoDbEndpoint;
#end

#if($backendWebSocketOperations.contains("LSO"))
  @EndpointInject(value = "mock:listOrdersWebSocketEndpoint")
  protected MockEndpoint mockListOrdersWebSocketEndpoint;
#end

#if($backendNettyOperations.contains("LSO"))
  @EndpointInject(value = "mock:listOrdersNettyEndpoint")
  protected MockEndpoint mockListOrdersNettyEndpoint;
#end

#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
  @EndpointInject(value = "mock:listOrdersLangchain4jembeddingEndpoint")
  protected MockEndpoint mockListOrdersLangchain4jembeddingEndpoint;
#end

#if($backendMockOperations.contains("LSO"))
  @EndpointInject(value = "mock:listOrdersMockEndpoint")
  protected MockEndpoint mockListOrdersMockEndpoint;
#end

  private final List<RequestResponseScenario> listOrdersScenarios = ListOrdersDomainTestDataProducer.generateListOrdersRequests();

#if( $framework.equals("SPRINGBOOT"))
  @BeforeEach
  public void setup() throws Exception {
#elseif( $framework.equals("QUARKUS"))
    @Inject
    CamelBeeRouteConfigurer camelBeeRouteConfigurer;

    @BeforeAll
    public void setup() throws Exception {
      CentralListOrdersRoute orderRoute = new CentralListOrdersRoute(camelBeeRouteConfigurer);
      camelContext.addRoutes(orderRoute);
#end

      AdviceWith.adviceWith(camelContext, "centralListOrdersRoute", a -> {
#if($backendRestOperations.contains("LSO"))
          a.weaveById("listOrdersRestEndpoint").replace().to("mock:listOrdersRestEndpoint");
#end
#if($backendSoapOperations.contains("LSO"))
          a.weaveById("listOrdersSoapEndpoint").replace().to("mock:listOrdersSoapEndpoint");
#end
#if($backendGrpcOperations.contains("LSO"))
          a.weaveById("listOrdersGrpcEndpoint").replace().to("mock:listOrdersGrpcEndpoint");
#end
#if($backendSqlOperations.contains("LSO"))
          a.weaveById("listOrdersSqlEndpoint").replace().to("mock:listOrdersSqlEndpoint");
#end
#if($backendJpaOperations.contains("LSO"))
          a.weaveById("listOrdersJpaEndpoint").replace().to("mock:listOrdersJpaEndpoint");
#end
#if($backendCassandraOperations.contains("LSO"))
          a.weaveById("listOrdersCassandraEndpoint").replace().to("mock:listOrdersCassandraEndpoint");
#end
#if($backendMongoDbOperations.contains("LSO"))
          a.weaveById("listOrdersMongoDbEndpoint").replace().to("mock:listOrdersMongoDbEndpoint");
#end
#if($backendAwsDynamoDbOperations.contains("LSO"))
          a.weaveById("listOrdersAwsDynamoDbEndpoint").replace().to("mock:listOrdersAwsDynamoDbEndpoint");
#end
#if($backendWebSocketOperations.contains("LSO"))
          a.weaveById("listOrdersWebSocketEndpoint").replace().to("mock:listOrdersWebSocketEndpoint");
#end
#if($backendNettyOperations.contains("LSO"))
          a.weaveById("listOrdersNettyEndpoint").replace().to("mock:listOrdersNettyEndpoint");
#end
#if($backendLangChain4jEmbeddingOperations.contains("LSO"))
          a.weaveById("listOrdersLangchain4jembeddingEndpoint").replace().to("mock:listOrdersLangchain4jembeddingEndpoint");
#end
#if($backendMockOperations.contains("LSO"))
          a.weaveById("listOrdersMockEndpoint").replace().to("mock:listOrdersMockEndpoint");
#end
      });

      camelContext.start();
    }

  @Test
  @org.junit.jupiter.api.Order(1)
  void given_InvalidOrder_When_ListOrderRouteCalled_And_ValidationFailed_Then_ResultIsValidationError() throws Exception {

    // Verify mock expectations
    MockEndpoint.expectsMessageCount(0);

    var result = callTestRoute(RequestScenarios.LIST_ORDERS_ERROR_EMPTY_SALES_CHANNEL);

    // Verify result
    assertThat(result.getException()).isInstanceOf(ValidationException.class);

    // Verify mock expectations
    MockEndpoint.assertIsSatisfied(camelContext);

  }

  @Test
  @org.junit.jupiter.api.Order(2)
  void given_ValidOrder_When_ListOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess() throws Exception {

    // Verify mock expectations
    MockEndpoint.expectsMessageCount(1);

    var result = callTestRoute(RequestScenarios.LIST_ORDERS_SUCCESS_PAGE_1);

    // Verify mock expectations
    MockEndpoint.assertIsSatisfied(camelContext);

  }

  private Exchange callTestRoute(String scenarioName) throws Exception {
    Map<String, Object> headers = new HashMap<>();

    // Create a valid Order object for testing
    Order testOrder = getOrderByScenarioName(listOrdersScenarios, scenarioName);

    // Create an exchange with the necessary data
    Exchange exchange = ExchangeBuilder.anExchange(camelContext).build();
    exchange.getIn().setHeaders(headers);
    exchange.getIn().setBody(testOrder);

    return fluentProducerTemplate
        .to("direct:centralListOrders")
        .withExchange(exchange)
        .send();
  }


}
