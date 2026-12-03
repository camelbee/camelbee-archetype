#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.routes.central;

import static org.assertj.core.api.Assertions.assertThat;

import ${package}.model.domain.Order;
import ${package}.routes.UnitTest;
import ${package}.utils.testdata.GetOrderDomainTestDataProducer;
import ${package}.utils.testdata.GetOrderDomainTestDataProducer.RequestScenarios;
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
    CentralGetOrderRoute.class,
    CamelBeeRouteConfigurer.class,
    CamelBeeTracingConfiguration.class
})
class CentralGetOrderRouteUnitTest extends UnitTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(CentralGetOrderRouteUnitTest.class)
@TestInstance(Lifecycle.PER_CLASS)
public class CentralGetOrderRouteUnitTest extends UnitTest {
#end

#if($backendRestOperations.contains("GEO"))
  @EndpointInject(value = "mock:getOrderRestEndpoint")
  protected MockEndpoint mockGetOrderRestEndpoint;
#end

#if($backendSoapOperations.contains("GEO"))
  @EndpointInject(value = "mock:getOrderSoapEndpoint")
  protected MockEndpoint mockGetOrderSoapEndpoint;
#end

#if($backendGrpcOperations.contains("GEO"))
  @EndpointInject(value = "mock:getOrderGrpcEndpoint")
  protected MockEndpoint mockGetOrderGrpcEndpoint;
#end

#if($backendSqlOperations.contains("GEO"))
  @EndpointInject(value = "mock:getOrderSqlEndpoint")
  protected MockEndpoint mockGetOrderSqlEndpoint;
#end

#if($backendJpaOperations.contains("GEO"))
  @EndpointInject(value = "mock:getOrderJpaEndpoint")
  protected MockEndpoint mockGetOrderJpaEndpoint;
#end

#if($backendCassandraOperations.contains("GEO"))
  @EndpointInject(value = "mock:getOrderCassandraEndpoint")
  protected MockEndpoint mockGetOrderCassandraEndpoint;
#end

#if($backendMongoDbOperations.contains("GEO"))
  @EndpointInject(value = "mock:getOrderMongoDbEndpoint")
  protected MockEndpoint mockGetOrderMongoDbEndpoint;
#end

#if($backendAwsDynamoDbOperations.contains("GEO"))
  @EndpointInject(value = "mock:getOrderAwsDynamoDbEndpoint")
  protected MockEndpoint mockGetOrderAwsDynamoDbEndpoint;
#end

#if($backendWebSocketOperations.contains("GEO"))
  @EndpointInject(value = "mock:getOrderWebSocketEndpoint")
  protected MockEndpoint mockGetOrderWebSocketEndpoint;
#end

#if($backendNettyOperations.contains("GEO"))
  @EndpointInject(value = "mock:getOrderNettyEndpoint")
  protected MockEndpoint mockGetOrderNettyEndpoint;
#end

#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
  @EndpointInject(value = "mock:getOrderLangchain4jembeddingEndpoint")
  protected MockEndpoint mockGetOrderLangchain4jembeddingEndpoint;
#end

#if($backendMockOperations.contains("GEO"))
  @EndpointInject(value = "mock:getOrderMockEndpoint")
  protected MockEndpoint mockGetOrderMockEndpoint;
#end

  private final List<RequestResponseScenario> getOrderScenarios = GetOrderDomainTestDataProducer.generateGetOrderRequests();

#if( $framework.equals("SPRINGBOOT"))
  @BeforeEach
  public void setup() throws Exception {
#elseif( $framework.equals("QUARKUS"))
    @Inject
    CamelBeeRouteConfigurer camelBeeRouteConfigurer;

    @BeforeAll
    public void setup() throws Exception {
      CentralGetOrderRoute orderRoute = new CentralGetOrderRoute(camelBeeRouteConfigurer);
      camelContext.addRoutes(orderRoute);
#end

      AdviceWith.adviceWith(camelContext, "centralGetOrderRoute", a -> {
#if($backendRestOperations.contains("GEO"))
          a.weaveById("getOrderRestEndpoint").replace().to("mock:getOrderRestEndpoint");
#end
#if($backendSoapOperations.contains("GEO"))
          a.weaveById("getOrderSoapEndpoint").replace().to("mock:getOrderSoapEndpoint");
#end
#if($backendGrpcOperations.contains("GEO"))
          a.weaveById("getOrderGrpcEndpoint").replace().to("mock:getOrderGrpcEndpoint");
#end
#if($backendSqlOperations.contains("GEO"))
          a.weaveById("getOrderSqlEndpoint").replace().to("mock:getOrderSqlEndpoint");
#end
#if($backendJpaOperations.contains("GEO"))
          a.weaveById("getOrderJpaEndpoint").replace().to("mock:getOrderJpaEndpoint");
#end
#if($backendCassandraOperations.contains("GEO"))
          a.weaveById("getOrderCassandraEndpoint").replace().to("mock:getOrderCassandraEndpoint");
#end
#if($backendMongoDbOperations.contains("GEO"))
          a.weaveById("getOrderMongoDbEndpoint").replace().to("mock:getOrderMongoDbEndpoint");
#end
#if($backendAwsDynamoDbOperations.contains("GEO"))
          a.weaveById("getOrderAwsDynamoDbEndpoint").replace().to("mock:getOrderAwsDynamoDbEndpoint");
#end
#if($backendWebSocketOperations.contains("GEO"))
          a.weaveById("getOrderWebSocketEndpoint").replace().to("mock:getOrderWebSocketEndpoint");
#end
#if($backendNettyOperations.contains("GEO"))
          a.weaveById("getOrderNettyEndpoint").replace().to("mock:getOrderNettyEndpoint");
#end
#if($backendLangChain4jEmbeddingOperations.contains("GEO"))
          a.weaveById("getOrderLangchain4jembeddingEndpoint").replace().to("mock:getOrderLangchain4jembeddingEndpoint");
#end
#if($backendMockOperations.contains("GEO"))
          a.weaveById("getOrderMockEndpoint").replace().to("mock:getOrderMockEndpoint");
#end
      });

      camelContext.start();
    }

  @Test
  @org.junit.jupiter.api.Order(1)
  void given_InvalidOrder_When_GetOrderRouteCalled_And_ValidationFailed_Then_ResultIsValidationError() throws Exception {

    // Verify mock expectations
    MockEndpoint.expectsMessageCount(0);

    var result = callTestRoute(RequestScenarios.GET_ORDER_ERROR_NULL_ID);

    // Verify result
    assertThat(result.getException()).isInstanceOf(ValidationException.class);

    // Verify mock expectations
    MockEndpoint.assertIsSatisfied(camelContext);

  }

  @Test
  @org.junit.jupiter.api.Order(2)
  void given_ValidOrder_When_GetOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess() throws Exception {

    // Verify mock expectations
    MockEndpoint.expectsMessageCount(1);

    var result = callTestRoute(RequestScenarios.GET_ORDER_SUCCESS);

    // Verify mock expectations
    MockEndpoint.assertIsSatisfied(camelContext);

  }

  private Exchange callTestRoute(String scenarioName) throws Exception {
    Map<String, Object> headers = new HashMap<>();

    // Create a valid Order object for testing
    Order testOrder = getOrderByScenarioName(getOrderScenarios, scenarioName);

    // Create an exchange with the necessary data
    Exchange exchange = ExchangeBuilder.anExchange(camelContext).build();
    exchange.getIn().setHeaders(headers);
    exchange.getIn().setBody(testOrder);

    return fluentProducerTemplate
        .to("direct:centralGetOrder")
        .withExchange(exchange)
        .send();
  }

}
