#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.routes.central;

import static org.assertj.core.api.Assertions.assertThat;

import ${package}.model.domain.Order;
import ${package}.routes.UnitTest;
import ${package}.utils.testdata.CreateOrdersBatchDomainTestDataProducer;
import ${package}.utils.testdata.CreateOrdersBatchDomainTestDataProducer.RequestScenarios;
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
    CentralCreateOrdersBatchRoute.class,
    CamelBeeRouteConfigurer.class,
    CamelBeeTracingConfiguration.class
})
class CentralCreateOrdersBatchRouteUnitTest extends UnitTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(CentralCreateOrdersBatchRouteUnitTest.class)
@TestInstance(Lifecycle.PER_CLASS)
public class CentralCreateOrdersBatchRouteUnitTest extends UnitTest {
#end

  @EndpointInject(value = "mock:centralCreateOrderEndpoint")
  protected MockEndpoint mockCentralCreateOrderEndpoint;

  private final List<RequestResponseScenario> createOrderScenarios = CreateOrdersBatchDomainTestDataProducer.generateCreateOrdersRequests();

#if( $framework.equals("SPRINGBOOT"))
  @BeforeEach
  public void setup() throws Exception {
#elseif( $framework.equals("QUARKUS"))
  @Inject
  CamelBeeRouteConfigurer camelBeeRouteConfigurer;

  @BeforeAll
  public void setup() throws Exception {
    CentralCreateOrdersBatchRoute orderRoute = new CentralCreateOrdersBatchRoute(camelBeeRouteConfigurer);
    camelContext.addRoutes(orderRoute);
#end


    AdviceWith.adviceWith(camelContext, "centralCreateOrdersBatchRoute", a -> {
      a.weaveById("centralCreateOrderEndpoint").replace().to("mock:centralCreateOrderEndpoint");
    });

    camelContext.start();
  }

  @Test
  @org.junit.jupiter.api.Order(1)
  void given_InvalidOrder_When_CreateOrdersBatchRouteCalled_And_ValidationFailed_Then_ResultIsValidationError() throws Exception {

    // Verify mock expectations
    MockEndpoint.expectsMessageCount(0);

    var result = callTestRoute(RequestScenarios.CREATE_ORDERS_BATCH_ERROR_NO_ITEMS);

    // Verify result
    assertThat(result.getException()).isInstanceOf(ValidationException.class);

    // Verify mock expectations
    MockEndpoint.assertIsSatisfied(camelContext);

  }

  @Test
  @org.junit.jupiter.api.Order(2)
  void given_ValidOrder_When_CreateOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess() throws Exception {

    // Verify mock expectations
    MockEndpoint.expectsMessageCount(1);

    var result = callTestRoute(RequestScenarios.CREATE_ORDERS_BATCH_SUCCESS);

    // Verify mock expectations
    MockEndpoint.assertIsSatisfied(camelContext);

  }

  private Exchange callTestRoute(String scenarioName) throws Exception {
    Map<String, Object> headers = new HashMap<>();

    // Create a valid Order object for testing
    List<Order> testOrders = getOrdersByScenarioName(createOrderScenarios, scenarioName);

    // Create an exchange with the necessary data
    Exchange exchange = ExchangeBuilder.anExchange(camelContext).build();
    exchange.getIn().setBody(testOrders);
    exchange.getIn().setHeaders(headers);

    return fluentProducerTemplate
        .to("direct:centralCreateOrdersBatch")
        .withExchange(exchange)
        .send();
  }

}
