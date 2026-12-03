#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.routes.central;

import static org.assertj.core.api.Assertions.assertThat;

import ${package}.model.domain.Order;
import ${package}.routes.UnitTest;
import ${package}.utils.testdata.DeleteOrderDomainTestDataProducer;
import ${package}.utils.testdata.DeleteOrderDomainTestDataProducer.RequestScenarios;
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
    CentralDeleteOrderRoute.class,
    CamelBeeRouteConfigurer.class,
    CamelBeeTracingConfiguration.class
})
class CentralDeleteOrderRouteUnitTest extends UnitTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(CentralDeleteOrderRouteUnitTest.class)
@TestInstance(Lifecycle.PER_CLASS)
public class CentralDeleteOrderRouteUnitTest extends UnitTest {
#end

#if($backendRestOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderRestEndpoint")
  protected MockEndpoint mockDeleteOrderRestEndpoint;
#end

#if($backendSoapOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderSoapEndpoint")
  protected MockEndpoint mockDeleteOrderSoapEndpoint;
#end

#if($backendGrpcOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderGrpcEndpoint")
  protected MockEndpoint mockDeleteOrderGrpcEndpoint;
#end

#if($backendSqlOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderSqlEndpoint")
  protected MockEndpoint mockDeleteOrderSqlEndpoint;
#end

#if($backendJpaOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderJpaEndpoint")
  protected MockEndpoint mockDeleteOrderJpaEndpoint;
#end

#if($backendCassandraOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderCassandraEndpoint")
  protected MockEndpoint mockDeleteOrderCassandraEndpoint;
#end

#if($backendMongoDbOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderMongoDbEndpoint")
  protected MockEndpoint mockDeleteOrderMongoDbEndpoint;
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderAwsDynamoDbEndpoint")
  protected MockEndpoint mockDeleteOrderAwsDynamoDbEndpoint;
#end

#if($backendAmqpOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderAmqpEndpoint")
  protected MockEndpoint mockDeleteOrderAmqpEndpoint;
#end

#if($backendJmsOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderJmsEndpoint")
  protected MockEndpoint mockDeleteOrderJmsEndpoint;
#end

#if($backendKafkaOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderKafkaEndpoint")
  protected MockEndpoint mockDeleteOrderKafkaEndpoint;
#end

#if($backendMqttOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderMqttEndpoint")
  protected MockEndpoint mockDeleteOrderMqttEndpoint;
#end

#if($backendRabbitMqOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderRabbitMqEndpoint")
  protected MockEndpoint mockDeleteOrderRabbitMqEndpoint;
#end

#if($backendAwsSqsOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderAwsSqsEndpoint")
  protected MockEndpoint mockDeleteOrderAwsSqsEndpoint;
#end

#if($backendWebSocketOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderWebSocketEndpoint")
  protected MockEndpoint mockDeleteOrderWebSocketEndpoint;
#end

#if($backendAwsSnsOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderAwsSnsEndpoint")
  protected MockEndpoint mockDeleteOrderAwsSnsEndpoint;
#end

#if($backendNettyOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderNettyEndpoint")
  protected MockEndpoint mockDeleteOrderNettyEndpoint;
#end

#if($backendFileOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderFileEndpoint")
  protected MockEndpoint mockDeleteOrderFileEndpoint;
#end

#if($backendFtpOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderFtpEndpoint")
  protected MockEndpoint mockDeleteOrderFtpEndpoint;
#end
#if($backendSftpOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderSftpEndpoint")
  protected MockEndpoint mockDeleteOrderSftpEndpoint;
#end

#if($backendAwsS3Operations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderAwsS3Endpoint")
  protected MockEndpoint mockDeleteOrderAwsS3Endpoint;
#end

#if($backendCacheOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderCacheEndpoint")
  protected MockEndpoint mockDeleteOrderCacheEndpoint;
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderLangchain4jembeddingEndpoint")
  protected MockEndpoint mockDeleteOrderLangchain4jembeddingEndpoint;
#end

#if($backendSseOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderSseEndpoint")
  protected MockEndpoint mockDeleteOrderSseEndpoint;
#end

#if($backendAwsLambdaOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderAwsLambdaEndpoint")
  protected MockEndpoint mockDeleteOrderAwsLambdaEndpoint;
#end

#if($backendWhatsUpOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderWhatsUpEndpoint")
  protected MockEndpoint mockDeleteOrderWhatsUpEndpoint;
#end

#if($backendEmailOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderEmailEndpoint")
  protected MockEndpoint mockDeleteOrderEmailEndpoint;
#end

#if($backendMockOperations.contains("DEO"))
  @EndpointInject(value = "mock:deleteOrderMockEndpoint")
  protected MockEndpoint mockDeleteOrderMockEndpoint;
#end

  private final List<RequestResponseScenario> createOrderScenarios = DeleteOrderDomainTestDataProducer.generateDeleteOrderRequests();

#if( $framework.equals("SPRINGBOOT"))
  @BeforeEach
  public void setup() throws Exception {
#elseif( $framework.equals("QUARKUS"))
    @Inject
    CamelBeeRouteConfigurer camelBeeRouteConfigurer;

    @BeforeAll
    public void setup() throws Exception {
      CentralDeleteOrderRoute orderRoute = new CentralDeleteOrderRoute(camelBeeRouteConfigurer);
      camelContext.addRoutes(orderRoute);
#end

      AdviceWith.adviceWith(camelContext, "centralDeleteOrderRoute", a -> {
#if($backendRestOperations.contains("DEO"))
          a.weaveById("deleteOrderRestEndpoint").replace().to("mock:deleteOrderRestEndpoint");
#end
#if($backendSoapOperations.contains("DEO"))
          a.weaveById("deleteOrderSoapEndpoint").replace().to("mock:deleteOrderSoapEndpoint");
#end
#if($backendGrpcOperations.contains("DEO"))
          a.weaveById("deleteOrderGrpcEndpoint").replace().to("mock:deleteOrderGrpcEndpoint");
#end
#if($backendSqlOperations.contains("DEO"))
          a.weaveById("deleteOrderSqlEndpoint").replace().to("mock:deleteOrderSqlEndpoint");
#end
#if($backendJpaOperations.contains("DEO"))
          a.weaveById("deleteOrderJpaEndpoint").replace().to("mock:deleteOrderJpaEndpoint");
#end
#if($backendCassandraOperations.contains("DEO"))
          a.weaveById("deleteOrderCassandraEndpoint").replace().to("mock:deleteOrderCassandraEndpoint");
#end
#if($backendMongoDbOperations.contains("DEO"))
          a.weaveById("deleteOrderMongoDbEndpoint").replace().to("mock:deleteOrderMongoDbEndpoint");
#end
#if($backendAwsDynamoDbOperations.contains("DEO"))
          a.weaveById("deleteOrderAwsDynamoDbEndpoint").replace().to("mock:deleteOrderAwsDynamoDbEndpoint");
#end
#if($backendAmqpOperations.contains("DEO"))
          a.weaveById("deleteOrderAmqpEndpoint").replace().to("mock:deleteOrderAmqpEndpoint");
#end
#if($backendJmsOperations.contains("DEO"))
          a.weaveById("deleteOrderJmsEndpoint").replace().to("mock:deleteOrderJmsEndpoint");
#end
#if($backendKafkaOperations.contains("DEO"))
          a.weaveById("deleteOrderKafkaEndpoint").replace().to("mock:deleteOrderKafkaEndpoint");
#end
#if($backendMqttOperations.contains("DEO"))
          a.weaveById("deleteOrderMqttEndpoint").replace().to("mock:deleteOrderMqttEndpoint");
#end
#if($backendRabbitMqOperations.contains("DEO"))
          a.weaveById("deleteOrderRabbitMqEndpoint").replace().to("mock:deleteOrderRabbitMqEndpoint");
#end
#if($backendAwsSqsOperations.contains("DEO"))
          a.weaveById("deleteOrderAwsSqsEndpoint").replace().to("mock:deleteOrderAwsSqsEndpoint");
#end
#if($backendWebSocketOperations.contains("DEO"))
          a.weaveById("deleteOrderWebSocketEndpoint").replace().to("mock:deleteOrderWebSocketEndpoint");
#end
#if($backendAwsSnsOperations.contains("DEO"))
          a.weaveById("deleteOrderAwsSnsEndpoint").replace().to("mock:deleteOrderAwsSnsEndpoint");
#end
#if($backendNettyOperations.contains("DEO"))
          a.weaveById("deleteOrderNettyEndpoint").replace().to("mock:deleteOrderNettyEndpoint");
#end
#if($backendFileOperations.contains("DEO"))
          a.weaveById("deleteOrderFileEndpoint").replace().to("mock:deleteOrderFileEndpoint");
#end
#if($backendFtpOperations.contains("DEO"))
          a.weaveById("deleteOrderFtpEndpoint").replace().to("mock:deleteOrderFtpEndpoint");
#end
#if($backendSftpOperations.contains("DEO"))
          a.weaveById("deleteOrderSftpEndpoint").replace().to("mock:deleteOrderSftpEndpoint");
#end
#if($backendAwsS3Operations.contains("DEO"))
          a.weaveById("deleteOrderAwsS3Endpoint").replace().to("mock:deleteOrderAwsS3Endpoint");
#end
#if($backendCacheOperations.contains("DEO"))
          a.weaveById("deleteOrderCacheEndpoint").replace().to("mock:deleteOrderCacheEndpoint");
#end
#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
          a.weaveById("deleteOrderLangchain4jembeddingEndpoint").replace().to("mock:deleteOrderLangchain4jembeddingEndpoint");
#end
#if($backendSseOperations.contains("DEO"))
          a.weaveById("deleteOrderSseEndpoint").replace().to("mock:deleteOrderSseEndpoint");
#end
#if($backendAwsLambdaOperations.contains("DEO"))
          a.weaveById("deleteOrderAwsLambdaEndpoint").replace().to("mock:deleteOrderAwsLambdaEndpoint");
#end
#if($backendWhatsUpOperations.contains("DEO"))
          a.weaveById("deleteOrderWhatsUpEndpoint").replace().to("mock:deleteOrderWhatsUpEndpoint");
#end
#if($backendEmailOperations.contains("DEO"))
          a.weaveById("deleteOrderEmailEndpoint").replace().to("mock:deleteOrderEmailEndpoint");
#end
#if($backendMockOperations.contains("DEO"))
          a.weaveById("deleteOrderMockEndpoint").replace().to("mock:deleteOrderMockEndpoint");
#end
      });

      camelContext.start();
    }

  @Test
  @org.junit.jupiter.api.Order(1)
  void given_InvalidOrder_When_DeleteOrderRouteCalled_And_ValidationFailed_Then_ResultIsValidationError() throws Exception {

    // Verify mock expectations
    MockEndpoint.expectsMessageCount(0);

    var result = callTestRoute(RequestScenarios.DELETE_ORDER_ERROR_NULL_ID);

    // Verify result
    assertThat(result.getException()).isInstanceOf(ValidationException.class);

    // Verify mock expectations
    MockEndpoint.assertIsSatisfied(camelContext);

  }

  @Test
  @org.junit.jupiter.api.Order(2)
  void given_ValidOrder_When_DeleteOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess() throws Exception {

    // Verify mock expectations
    MockEndpoint.expectsMessageCount(1);

    var result = callTestRoute(RequestScenarios.DELETE_ORDER_SUCCESS_ID_1);

    // Verify mock expectations
    MockEndpoint.assertIsSatisfied(camelContext);

  }

  private Exchange callTestRoute(String scenarioName) throws Exception {
    Map<String, Object> headers = new HashMap<>();

    // Create a valid Order object for testing
    Order testOrder = getOrderByScenarioName(createOrderScenarios, scenarioName);

    // Create an exchange with the necessary data
    Exchange exchange = ExchangeBuilder.anExchange(camelContext).build();
    exchange.getIn().setHeaders(headers);
    exchange.getIn().setBody(testOrder);

    return fluentProducerTemplate
        .to("direct:centralDeleteOrder")
        .withExchange(exchange)
        .send();
  }

}
