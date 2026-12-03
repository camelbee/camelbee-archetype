#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.routes.central;

import static org.assertj.core.api.Assertions.assertThat;

import ${package}.model.domain.Order;
import ${package}.routes.UnitTest;
import ${package}.utils.testdata.RequestResponseScenario;
import ${package}.utils.testdata.UpdateOrderDomainTestDataProducer;
import ${package}.utils.testdata.UpdateOrderDomainTestDataProducer.RequestScenarios;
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
    CentralUpdateOrderRoute.class,
    CamelBeeRouteConfigurer.class,
    CamelBeeTracingConfiguration.class
})
class CentralUpdateOrderRouteUnitTest extends UnitTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(CentralUpdateOrderRouteUnitTest.class)
@TestInstance(Lifecycle.PER_CLASS)
public class CentralUpdateOrderRouteUnitTest extends UnitTest {
#end


#if($backendRestOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderRestEndpoint")
  protected MockEndpoint mockUpdateOrderRestEndpoint;
#end

#if($backendSoapOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderSoapEndpoint")
  protected MockEndpoint mockUpdateOrderSoapEndpoint;
#end

#if($backendGrpcOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderGrpcEndpoint")
  protected MockEndpoint mockUpdateOrderGrpcEndpoint;
#end

#if($backendSqlOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderSqlEndpoint")
  protected MockEndpoint mockUpdateOrderSqlEndpoint;
#end

#if($backendJpaOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderJpaEndpoint")
  protected MockEndpoint mockUpdateOrderJpaEndpoint;
#end

#if($backendCassandraOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderCassandraEndpoint")
  protected MockEndpoint mockUpdateOrderCassandraEndpoint;
#end

#if($backendMongoDbOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderMongoDbEndpoint")
  protected MockEndpoint mockUpdateOrderMongoDbEndpoint;
#end

#if($backendAwsDynamoDbOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderAwsDynamoDbEndpoint")
  protected MockEndpoint mockUpdateOrderAwsDynamoDbEndpoint;
#end

#if($backendAmqpOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderAmqpEndpoint")
  protected MockEndpoint mockUpdateOrderAmqpEndpoint;
#end

#if($backendJmsOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderJmsEndpoint")
  protected MockEndpoint mockUpdateOrderJmsEndpoint;
#end

#if($backendKafkaOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderKafkaEndpoint")
  protected MockEndpoint mockUpdateOrderKafkaEndpoint;
#end

#if($backendMqttOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderMqttEndpoint")
  protected MockEndpoint mockUpdateOrderMqttEndpoint;
#end

#if($backendRabbitMqOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderRabbitMqEndpoint")
  protected MockEndpoint mockUpdateOrderRabbitMqEndpoint;
#end

#if($backendAwsSqsOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderAwsSqsEndpoint")
  protected MockEndpoint mockUpdateOrderAwsSqsEndpoint;
#end

#if($backendWebSocketOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderWebSocketEndpoint")
  protected MockEndpoint mockUpdateOrderWebSocketEndpoint;
#end

#if($backendAwsSnsOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderAwsSnsEndpoint")
  protected MockEndpoint mockUpdateOrderAwsSnsEndpoint;
#end

#if($backendNettyOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderNettyEndpoint")
  protected MockEndpoint mockUpdateOrderNettyEndpoint;
#end

#if($backendFileOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderFileEndpoint")
  protected MockEndpoint mockUpdateOrderFileEndpoint;
#end

#if($backendFtpOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderFtpEndpoint")
  protected MockEndpoint mockUpdateOrderFtpEndpoint;
#end
#if($backendSftpOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderSftpEndpoint")
  protected MockEndpoint mockUpdateOrderSftpEndpoint;
#end

#if($backendAwsS3Operations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderAwsS3Endpoint")
  protected MockEndpoint mockUpdateOrderAwsS3Endpoint;
#end

#if($backendCacheOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderCacheEndpoint")
  protected MockEndpoint mockUpdateOrderCacheEndpoint;
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderLangchain4jembeddingEndpoint")
  protected MockEndpoint mockUpdateOrderLangchain4jembeddingEndpoint;
#end

#if($backendSseOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderSseEndpoint")
  protected MockEndpoint mockUpdateOrderSseEndpoint;
#end

#if($backendAwsLambdaOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderAwsLambdaEndpoint")
  protected MockEndpoint mockUpdateOrderAwsLambdaEndpoint;
#end

#if($backendWhatsUpOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderWhatsUpEndpoint")
  protected MockEndpoint mockUpdateOrderWhatsUpEndpoint;
#end

#if($backendEmailOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderEmailEndpoint")
  protected MockEndpoint mockUpdateOrderEmailEndpoint;
#end

#if($backendMockOperations.contains("UPO"))
  @EndpointInject(value = "mock:updateOrderMockEndpoint")
  protected MockEndpoint mockUpdateOrderMockEndpoint;
#end

  private final List<RequestResponseScenario> updateOrderScenarios = UpdateOrderDomainTestDataProducer.generateUpdateOrderRequests();

#if( $framework.equals("SPRINGBOOT"))
  @BeforeEach
  public void setup() throws Exception {
#elseif( $framework.equals("QUARKUS"))
    @Inject
    CamelBeeRouteConfigurer camelBeeRouteConfigurer;

    @BeforeAll
    public void setup() throws Exception {
      CentralUpdateOrderRoute orderRoute = new CentralUpdateOrderRoute(camelBeeRouteConfigurer);
      camelContext.addRoutes(orderRoute);
#end

      AdviceWith.adviceWith(camelContext, "centralUpdateOrderRoute", a -> {
#if($backendRestOperations.contains("UPO"))
          a.weaveById("updateOrderRestEndpoint").replace().to("mock:updateOrderRestEndpoint");
#end
#if($backendSoapOperations.contains("UPO"))
          a.weaveById("updateOrderSoapEndpoint").replace().to("mock:updateOrderSoapEndpoint");
#end
#if($backendGrpcOperations.contains("UPO"))
          a.weaveById("updateOrderGrpcEndpoint").replace().to("mock:updateOrderGrpcEndpoint");
#end
#if($backendSqlOperations.contains("UPO"))
          a.weaveById("updateOrderSqlEndpoint").replace().to("mock:updateOrderSqlEndpoint");
#end
#if($backendJpaOperations.contains("UPO"))
          a.weaveById("updateOrderJpaEndpoint").replace().to("mock:updateOrderJpaEndpoint");
#end
#if($backendCassandraOperations.contains("UPO"))
          a.weaveById("updateOrderCassandraEndpoint").replace().to("mock:updateOrderCassandraEndpoint");
#end
#if($backendMongoDbOperations.contains("UPO"))
          a.weaveById("updateOrderMongoDbEndpoint").replace().to("mock:updateOrderMongoDbEndpoint");
#end
#if($backendAwsDynamoDbOperations.contains("UPO"))
          a.weaveById("updateOrderAwsDynamoDbEndpoint").replace().to("mock:updateOrderAwsDynamoDbEndpoint");
#end
#if($backendAmqpOperations.contains("UPO"))
          a.weaveById("updateOrderAmqpEndpoint").replace().to("mock:updateOrderAmqpEndpoint");
#end
#if($backendJmsOperations.contains("UPO"))
          a.weaveById("updateOrderJmsEndpoint").replace().to("mock:updateOrderJmsEndpoint");
#end
#if($backendKafkaOperations.contains("UPO"))
          a.weaveById("updateOrderKafkaEndpoint").replace().to("mock:updateOrderKafkaEndpoint");
#end
#if($backendMqttOperations.contains("UPO"))
          a.weaveById("updateOrderMqttEndpoint").replace().to("mock:updateOrderMqttEndpoint");
#end
#if($backendRabbitMqOperations.contains("UPO"))
          a.weaveById("updateOrderRabbitMqEndpoint").replace().to("mock:updateOrderRabbitMqEndpoint");
#end
#if($backendAwsSqsOperations.contains("UPO"))
          a.weaveById("updateOrderAwsSqsEndpoint").replace().to("mock:updateOrderAwsSqsEndpoint");
#end
#if($backendWebSocketOperations.contains("UPO"))
          a.weaveById("updateOrderWebSocketEndpoint").replace().to("mock:updateOrderWebSocketEndpoint");
#end
#if($backendAwsSnsOperations.contains("UPO"))
          a.weaveById("updateOrderAwsSnsEndpoint").replace().to("mock:updateOrderAwsSnsEndpoint");
#end
#if($backendNettyOperations.contains("UPO"))
          a.weaveById("updateOrderNettyEndpoint").replace().to("mock:updateOrderNettyEndpoint");
#end
#if($backendFileOperations.contains("UPO"))
          a.weaveById("updateOrderFileEndpoint").replace().to("mock:updateOrderFileEndpoint");
#end
#if($backendFtpOperations.contains("UPO"))
          a.weaveById("updateOrderFtpEndpoint").replace().to("mock:updateOrderFtpEndpoint");
#end
#if($backendSftpOperations.contains("UPO"))
          a.weaveById("updateOrderSftpEndpoint").replace().to("mock:updateOrderSftpEndpoint");
#end
#if($backendAwsS3Operations.contains("UPO"))
          a.weaveById("updateOrderAwsS3Endpoint").replace().to("mock:updateOrderAwsS3Endpoint");
#end
#if($backendCacheOperations.contains("UPO"))
          a.weaveById("updateOrderCacheEndpoint").replace().to("mock:updateOrderCacheEndpoint");
#end
#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
          a.weaveById("updateOrderLangchain4jembeddingEndpoint").replace().to("mock:updateOrderLangchain4jembeddingEndpoint");
#end
#if($backendSseOperations.contains("UPO"))
          a.weaveById("updateOrderSseEndpoint").replace().to("mock:updateOrderSseEndpoint");
#end
#if($backendAwsLambdaOperations.contains("UPO"))
          a.weaveById("updateOrderAwsLambdaEndpoint").replace().to("mock:updateOrderAwsLambdaEndpoint");
#end
#if($backendWhatsUpOperations.contains("UPO"))
          a.weaveById("updateOrderWhatsUpEndpoint").replace().to("mock:updateOrderWhatsUpEndpoint");
#end
#if($backendEmailOperations.contains("UPO"))
          a.weaveById("updateOrderEmailEndpoint").replace().to("mock:updateOrderEmailEndpoint");
#end
#if($backendMockOperations.contains("UPO"))
          a.weaveById("updateOrderMockEndpoint").replace().to("mock:updateOrderMockEndpoint");
#end
      });

      camelContext.start();
    }

  @Test
  @org.junit.jupiter.api.Order(1)
  void given_InvalidOrder_When_UpdateOrderRouteCalled_And_ValidationFailed_Then_ResultIsValidationError() throws Exception {

    // Verify mock expectations
    MockEndpoint.expectsMessageCount(0);

    var result = callTestRoute(RequestScenarios.UPDATE_ORDER_ERROR_NO_ITEMS);

    // Verify result
    assertThat(result.getException()).isInstanceOf(ValidationException.class);

    // Verify mock expectations
    MockEndpoint.assertIsSatisfied(camelContext);

  }

  @Test
  @org.junit.jupiter.api.Order(2)
  void given_ValidOrder_When_UpdateOrderRouteCalled_And_AllBackendsSuccessful_Then_ResultIsSuccess() throws Exception {

    // Verify mock expectations
    MockEndpoint.expectsMessageCount(1);

    var result = callTestRoute(RequestScenarios.UPDATE_ORDER_SUCCESS_ID_FORMAT.formatted(1));

    // Verify mock expectations
    MockEndpoint.assertIsSatisfied(camelContext);

  }

  private Exchange callTestRoute(String scenarioName) throws Exception {
    Map<String, Object> headers = new HashMap<>();

    // Create a valid Order object for testing
    Order testOrder = getOrderByScenarioName(updateOrderScenarios, scenarioName);

    // Create an exchange with the necessary data
    Exchange exchange = ExchangeBuilder.anExchange(camelContext).build();
    exchange.getIn().setHeaders(headers);
    exchange.getIn().setBody(testOrder);

    return fluentProducerTemplate
        .to("direct:centralUpdateOrder")
        .withExchange(exchange)
        .send();
  }

}
