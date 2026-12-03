#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.routes.central;

import static org.assertj.core.api.Assertions.assertThat;

import ${package}.model.domain.Order;
import ${package}.routes.UnitTest;
import ${package}.utils.testdata.ReplaceOrderDomainTestDataProducer;
import ${package}.utils.testdata.ReplaceOrderDomainTestDataProducer.RequestScenarios;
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
    CentralReplaceOrderRoute.class,
    CamelBeeRouteConfigurer.class,
    CamelBeeTracingConfiguration.class
})
class CentralReplaceOrderRouteUnitTest extends UnitTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(CentralReplaceOrderRouteUnitTest.class)
@TestInstance(Lifecycle.PER_CLASS)
public class CentralReplaceOrderRouteUnitTest extends UnitTest {
#end

#if($backendRestOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderRestEndpoint")
  protected MockEndpoint mockReplaceOrderRestEndpoint;
#end

#if($backendSoapOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderSoapEndpoint")
  protected MockEndpoint mockReplaceOrderSoapEndpoint;
#end

#if($backendGrpcOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderGrpcEndpoint")
  protected MockEndpoint mockReplaceOrderGrpcEndpoint;
#end

#if($backendSqlOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderSqlEndpoint")
  protected MockEndpoint mockReplaceOrderSqlEndpoint;
#end

#if($backendJpaOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderJpaEndpoint")
  protected MockEndpoint mockReplaceOrderJpaEndpoint;
#end

#if($backendCassandraOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderCassandraEndpoint")
  protected MockEndpoint mockReplaceOrderCassandraEndpoint;
#end

#if($backendMongoDbOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderMongoDbEndpoint")
  protected MockEndpoint mockReplaceOrderMongoDbEndpoint;
#end

#if($backendAwsDynamoDbOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderAwsDynamoDbEndpoint")
  protected MockEndpoint mockReplaceOrderAwsDynamoDbEndpoint;
#end

#if($backendAmqpOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderAmqpEndpoint")
  protected MockEndpoint mockReplaceOrderAmqpEndpoint;
#end

#if($backendJmsOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderJmsEndpoint")
  protected MockEndpoint mockReplaceOrderJmsEndpoint;
#end

#if($backendKafkaOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderKafkaEndpoint")
  protected MockEndpoint mockReplaceOrderKafkaEndpoint;
#end

#if($backendMqttOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderMqttEndpoint")
  protected MockEndpoint mockReplaceOrderMqttEndpoint;
#end

#if($backendRabbitMqOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderRabbitMqEndpoint")
  protected MockEndpoint mockReplaceOrderRabbitMqEndpoint;
#end

#if($backendAwsSqsOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderAwsSqsEndpoint")
  protected MockEndpoint mockReplaceOrderAwsSqsEndpoint;
#end

#if($backendWebSocketOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderWebSocketEndpoint")
  protected MockEndpoint mockReplaceOrderWebSocketEndpoint;
#end

#if($backendAwsSnsOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderAwsSnsEndpoint")
  protected MockEndpoint mockReplaceOrderAwsSnsEndpoint;
#end

#if($backendNettyOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderNettyEndpoint")
  protected MockEndpoint mockReplaceOrderNettyEndpoint;
#end

#if($backendFileOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderFileEndpoint")
  protected MockEndpoint mockReplaceOrderFileEndpoint;
#end

#if($backendFtpOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderFtpEndpoint")
  protected MockEndpoint mockReplaceOrderFtpEndpoint;
#end
#if($backendSftpOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderSftpEndpoint")
  protected MockEndpoint mockReplaceOrderSftpEndpoint;
#end

#if($backendAwsS3Operations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderAwsS3Endpoint")
  protected MockEndpoint mockReplaceOrderAwsS3Endpoint;
#end

#if($backendCacheOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderCacheEndpoint")
  protected MockEndpoint mockReplaceOrderCacheEndpoint;
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderLangchain4jembeddingEndpoint")
  protected MockEndpoint mockReplaceOrderLangchain4jembeddingEndpoint;
#end

#if($backendSseOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderSseEndpoint")
  protected MockEndpoint mockReplaceOrderSseEndpoint;
#end

#if($backendAwsLambdaOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderAwsLambdaEndpoint")
  protected MockEndpoint mockReplaceOrderAwsLambdaEndpoint;
#end

#if($backendWhatsUpOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderWhatsUpEndpoint")
  protected MockEndpoint mockReplaceOrderWhatsUpEndpoint;
#end

#if($backendEmailOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderEmailEndpoint")
  protected MockEndpoint mockReplaceOrderEmailEndpoint;
#end

#if($backendMockOperations.contains("REO"))
  @EndpointInject(value = "mock:replaceOrderMockEndpoint")
  protected MockEndpoint mockReplaceOrderMockEndpoint;
#end

  private final List<RequestResponseScenario> replaceOrderScenarios = ReplaceOrderDomainTestDataProducer.generateReplaceOrderRequests();

#if( $framework.equals("SPRINGBOOT"))
  @BeforeEach
  public void setup() throws Exception {
#elseif( $framework.equals("QUARKUS"))
    @Inject
    CamelBeeRouteConfigurer camelBeeRouteConfigurer;

    @BeforeAll
    public void setup() throws Exception {
      CentralReplaceOrderRoute orderRoute = new CentralReplaceOrderRoute(camelBeeRouteConfigurer);
      camelContext.addRoutes(orderRoute);
#end

      AdviceWith.adviceWith(camelContext, "centralReplaceOrderRoute", a -> {
#if($backendRestOperations.contains("REO"))
          a.weaveById("replaceOrderRestEndpoint").replace().to("mock:replaceOrderRestEndpoint");
#end
#if($backendSoapOperations.contains("REO"))
          a.weaveById("replaceOrderSoapEndpoint").replace().to("mock:replaceOrderSoapEndpoint");
#end
#if($backendGrpcOperations.contains("REO"))
          a.weaveById("replaceOrderGrpcEndpoint").replace().to("mock:replaceOrderGrpcEndpoint");
#end
#if($backendSqlOperations.contains("REO"))
          a.weaveById("replaceOrderSqlEndpoint").replace().to("mock:replaceOrderSqlEndpoint");
#end
#if($backendJpaOperations.contains("REO"))
          a.weaveById("replaceOrderJpaEndpoint").replace().to("mock:replaceOrderJpaEndpoint");
#end
#if($backendCassandraOperations.contains("REO"))
          a.weaveById("replaceOrderCassandraEndpoint").replace().to("mock:replaceOrderCassandraEndpoint");
#end
#if($backendMongoDbOperations.contains("REO"))
          a.weaveById("replaceOrderMongoDbEndpoint").replace().to("mock:replaceOrderMongoDbEndpoint");
#end
#if($backendAwsDynamoDbOperations.contains("REO"))
          a.weaveById("replaceOrderAwsDynamoDbEndpoint").replace().to("mock:replaceOrderAwsDynamoDbEndpoint");
#end
#if($backendAmqpOperations.contains("REO"))
          a.weaveById("replaceOrderAmqpEndpoint").replace().to("mock:replaceOrderAmqpEndpoint");
#end
#if($backendJmsOperations.contains("REO"))
          a.weaveById("replaceOrderJmsEndpoint").replace().to("mock:replaceOrderJmsEndpoint");
#end
#if($backendKafkaOperations.contains("REO"))
          a.weaveById("replaceOrderKafkaEndpoint").replace().to("mock:replaceOrderKafkaEndpoint");
#end
#if($backendMqttOperations.contains("REO"))
          a.weaveById("replaceOrderMqttEndpoint").replace().to("mock:replaceOrderMqttEndpoint");
#end
#if($backendRabbitMqOperations.contains("REO"))
          a.weaveById("replaceOrderRabbitMqEndpoint").replace().to("mock:replaceOrderRabbitMqEndpoint");
#end
#if($backendAwsSqsOperations.contains("REO"))
          a.weaveById("replaceOrderAwsSqsEndpoint").replace().to("mock:replaceOrderAwsSqsEndpoint");
#end
#if($backendWebSocketOperations.contains("REO"))
          a.weaveById("replaceOrderWebSocketEndpoint").replace().to("mock:replaceOrderWebSocketEndpoint");
#end
#if($backendAwsSnsOperations.contains("REO"))
          a.weaveById("replaceOrderAwsSnsEndpoint").replace().to("mock:replaceOrderAwsSnsEndpoint");
#end
#if($backendNettyOperations.contains("REO"))
          a.weaveById("replaceOrderNettyEndpoint").replace().to("mock:replaceOrderNettyEndpoint");
#end
#if($backendFileOperations.contains("REO"))
          a.weaveById("replaceOrderFileEndpoint").replace().to("mock:replaceOrderFileEndpoint");
#end
#if($backendFtpOperations.contains("REO"))
          a.weaveById("replaceOrderFtpEndpoint").replace().to("mock:replaceOrderFtpEndpoint");
#end
#if($backendSftpOperations.contains("REO"))
          a.weaveById("replaceOrderSftpEndpoint").replace().to("mock:replaceOrderSftpEndpoint");
#end
#if($backendAwsS3Operations.contains("REO"))
          a.weaveById("replaceOrderAwsS3Endpoint").replace().to("mock:replaceOrderAwsS3Endpoint");
#end
#if($backendCacheOperations.contains("REO"))
          a.weaveById("replaceOrderCacheEndpoint").replace().to("mock:replaceOrderCacheEndpoint");
#end
#if($backendLangChain4jEmbeddingOperations.contains("REO"))
          a.weaveById("replaceOrderLangchain4jembeddingEndpoint").replace().to("mock:replaceOrderLangchain4jembeddingEndpoint");
#end
#if($backendSseOperations.contains("REO"))
          a.weaveById("replaceOrderSseEndpoint").replace().to("mock:replaceOrderSseEndpoint");
#end
#if($backendAwsLambdaOperations.contains("REO"))
          a.weaveById("replaceOrderAwsLambdaEndpoint").replace().to("mock:replaceOrderAwsLambdaEndpoint");
#end
#if($backendWhatsUpOperations.contains("REO"))
          a.weaveById("replaceOrderWhatsUpEndpoint").replace().to("mock:replaceOrderWhatsUpEndpoint");
#end
#if($backendEmailOperations.contains("REO"))
          a.weaveById("replaceOrderEmailEndpoint").replace().to("mock:replaceOrderEmailEndpoint");
#end
#if($backendMockOperations.contains("REO"))
          a.weaveById("replaceOrderMockEndpoint").replace().to("mock:replaceOrderMockEndpoint");
#end
      });

      camelContext.start();
    }

  @Test
  @org.junit.jupiter.api.Order(1)
  void given_InvalidOrder_When_ReplaceOrderRouteCalled_And_ValidationFailed_Then_ResultIsValidationError() throws Exception {

    // Verify mock expectations
    MockEndpoint.expectsMessageCount(0);

    var result = callTestRoute(RequestScenarios.REPLACE_ORDER_ERROR_NO_ITEMS);

    // Verify result
    assertThat(result.getException()).isInstanceOf(ValidationException.class);

    // Verify mock expectations
    MockEndpoint.assertIsSatisfied(camelContext);

  }

  @Test
  @org.junit.jupiter.api.Order(2)
  void given_ValidOrder_When_ReplaceOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess() throws Exception {

    // Verify mock expectations
    MockEndpoint.expectsMessageCount(1);

    var result = callTestRoute(RequestScenarios.REPLACE_ORDER_SUCCESS_ID_FORMAT.formatted(1));

    // Verify mock expectations
    MockEndpoint.assertIsSatisfied(camelContext);

  }

  private Exchange callTestRoute(String scenarioName) throws Exception {
    Map<String, Object> headers = new HashMap<>();

    // Create a valid Order object for testing
    Order testOrder = getOrderByScenarioName(replaceOrderScenarios, scenarioName);

    // Create an exchange with the necessary data
    Exchange exchange = ExchangeBuilder.anExchange(camelContext).build();
    exchange.getIn().setHeaders(headers);
    exchange.getIn().setBody(testOrder);

    return fluentProducerTemplate
        .to("direct:centralReplaceOrder")
        .withExchange(exchange)
        .send();
  }

}
