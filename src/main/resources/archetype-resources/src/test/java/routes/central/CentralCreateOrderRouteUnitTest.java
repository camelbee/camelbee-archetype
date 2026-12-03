#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.routes.central;

import static org.assertj.core.api.Assertions.assertThat;

import ${package}.model.domain.Order;
import ${package}.routes.UnitTest;
import ${package}.utils.testdata.CreateOrderDomainTestDataProducer;
import ${package}.utils.testdata.CreateOrderDomainTestDataProducer.RequestScenarios;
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
    CentralCreateOrderRoute.class,
    CamelBeeRouteConfigurer.class,
    CamelBeeTracingConfiguration.class
})
class CentralCreateOrderRouteUnitTest extends UnitTest {
#elseif( $framework.equals("QUARKUS"))
@QuarkusTest
@TestProfile(CentralCreateOrderRouteUnitTest.class)
@TestInstance(Lifecycle.PER_CLASS)
public class CentralCreateOrderRouteUnitTest extends UnitTest {
#end


#if($backendRestOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderRestEndpoint")
  protected MockEndpoint mockCreateOrderRestEndpoint;
#end

#if($backendSoapOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderSoapEndpoint")
  protected MockEndpoint mockCreateOrderSoapEndpoint;
#end

#if($backendGrpcOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderGrpcEndpoint")
  protected MockEndpoint mockCreateOrderGrpcEndpoint;
#end

#if($backendSqlOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderSqlEndpoint")
  protected MockEndpoint mockCreateOrderSqlEndpoint;
#end

#if($backendJpaOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderJpaEndpoint")
  protected MockEndpoint mockCreateOrderJpaEndpoint;
#end

#if($backendCassandraOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderCassandraEndpoint")
  protected MockEndpoint mockCreateOrderCassandraEndpoint;
#end

#if($backendMongoDbOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderMongoDbEndpoint")
  protected MockEndpoint mockCreateOrderMongoDbEndpoint;
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderAwsDynamoDbEndpoint")
  protected MockEndpoint mockCreateOrderAwsDynamoDbEndpoint;
#end

#if($backendAmqpOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderAmqpEndpoint")
  protected MockEndpoint mockCreateOrderAmqpEndpoint;
#end

#if($backendJmsOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderJmsEndpoint")
  protected MockEndpoint mockCreateOrderJmsEndpoint;
#end

#if($backendKafkaOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderKafkaEndpoint")
  protected MockEndpoint mockCreateOrderKafkaEndpoint;
#end

#if($backendMqttOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderMqttEndpoint")
  protected MockEndpoint mockCreateOrderMqttEndpoint;
#end

#if($backendRabbitMqOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderRabbitMqEndpoint")
  protected MockEndpoint mockCreateOrderRabbitMqEndpoint;
#end

#if($backendAwsSqsOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderAwsSqsEndpoint")
  protected MockEndpoint mockCreateOrderAwsSqsEndpoint;
#end

#if($backendWebSocketOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderWebSocketEndpoint")
  protected MockEndpoint mockCreateOrderWebSocketEndpoint;
#end

#if($backendAwsSnsOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderAwsSnsEndpoint")
  protected MockEndpoint mockCreateOrderAwsSnsEndpoint;
#end

#if($backendNettyOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderNettyEndpoint")
  protected MockEndpoint mockCreateOrderNettyEndpoint;
#end

#if($backendFileOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderFileEndpoint")
  protected MockEndpoint mockCreateOrderFileEndpoint;
#end

#if($backendFtpOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderFtpEndpoint")
  protected MockEndpoint mockCreateOrderFtpEndpoint;
#end
#if($backendSftpOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderSftpEndpoint")
  protected MockEndpoint mockCreateOrderSftpEndpoint;
#end

#if($backendAwsS3Operations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderAwsS3Endpoint")
  protected MockEndpoint mockCreateOrderAwsS3Endpoint;
#end

#if($backendCacheOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderCacheEndpoint")
  protected MockEndpoint mockCreateOrderCacheEndpoint;
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderLangchain4jagentEndpoint")
  protected MockEndpoint mockCreateOrderLangchain4jagentEndpoint;
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderLangchain4jembeddingEndpoint")
  protected MockEndpoint mockCreateOrderLangchain4jembeddingEndpoint;
#end

#if($backendSseOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderSseEndpoint")
  protected MockEndpoint mockCreateOrderSseEndpoint;
#end

#if($backendAwsLambdaOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderAwsLambdaEndpoint")
  protected MockEndpoint mockCreateOrderAwsLambdaEndpoint;
#end

#if($backendWhatsUpOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderWhatsUpEndpoint")
  protected MockEndpoint mockCreateOrderWhatsUpEndpoint;
#end

#if($backendEmailOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderEmailEndpoint")
  protected MockEndpoint mockCreateOrderEmailEndpoint;
#end

#if($backendMockOperations.contains("CRO"))
  @EndpointInject(value = "mock:createOrderMockEndpoint")
  protected MockEndpoint mockCreateOrderMockEndpoint;
#end

  private final List<RequestResponseScenario> createOrderScenarios = CreateOrderDomainTestDataProducer.generateCreateOrderRequests();



#if( $framework.equals("SPRINGBOOT"))
  @BeforeEach
  public void setup() throws Exception {
#elseif( $framework.equals("QUARKUS"))
    @Inject
    CamelBeeRouteConfigurer camelBeeRouteConfigurer;

    @BeforeAll
    public void setup() throws Exception {
      CentralCreateOrderRoute orderRoute = new CentralCreateOrderRoute(camelBeeRouteConfigurer);
      camelContext.addRoutes(orderRoute);
#end



      AdviceWith.adviceWith(camelContext, "centralCreateOrderRoute", a -> {
#if($backendRestOperations.contains("CRO"))
          a.weaveById("createOrderRestEndpoint").replace().to("mock:createOrderRestEndpoint");
#end
#if($backendSoapOperations.contains("CRO"))
          a.weaveById("createOrderSoapEndpoint").replace().to("mock:createOrderSoapEndpoint");
#end
#if($backendGrpcOperations.contains("CRO"))
          a.weaveById("createOrderGrpcEndpoint").replace().to("mock:createOrderGrpcEndpoint");
#end
#if($backendSqlOperations.contains("CRO"))
          a.weaveById("createOrderSqlEndpoint").replace().to("mock:createOrderSqlEndpoint");
#end
#if($backendJpaOperations.contains("CRO"))
          a.weaveById("createOrderJpaEndpoint").replace().to("mock:createOrderJpaEndpoint");
#end
#if($backendCassandraOperations.contains("CRO"))
          a.weaveById("createOrderCassandraEndpoint").replace().to("mock:createOrderCassandraEndpoint");
#end
#if($backendMongoDbOperations.contains("CRO"))
          a.weaveById("createOrderMongoDbEndpoint").replace().to("mock:createOrderMongoDbEndpoint");
#end
#if($backendAwsDynamoDbOperations.contains("CRO"))
          a.weaveById("createOrderAwsDynamoDbEndpoint").replace().to("mock:createOrderAwsDynamoDbEndpoint");
#end
#if($backendAmqpOperations.contains("CRO"))
          a.weaveById("createOrderAmqpEndpoint").replace().to("mock:createOrderAmqpEndpoint");
#end
#if($backendJmsOperations.contains("CRO"))
          a.weaveById("createOrderJmsEndpoint").replace().to("mock:createOrderJmsEndpoint");
#end
#if($backendKafkaOperations.contains("CRO"))
          a.weaveById("createOrderKafkaEndpoint").replace().to("mock:createOrderKafkaEndpoint");
#end
#if($backendMqttOperations.contains("CRO"))
          a.weaveById("createOrderMqttEndpoint").replace().to("mock:createOrderMqttEndpoint");
#end
#if($backendRabbitMqOperations.contains("CRO"))
          a.weaveById("createOrderRabbitMqEndpoint").replace().to("mock:createOrderRabbitMqEndpoint");
#end
#if($backendAwsSqsOperations.contains("CRO"))
          a.weaveById("createOrderAwsSqsEndpoint").replace().to("mock:createOrderAwsSqsEndpoint");
#end
#if($backendWebSocketOperations.contains("CRO"))
          a.weaveById("createOrderWebSocketEndpoint").replace().to("mock:createOrderWebSocketEndpoint");
#end
#if($backendAwsSnsOperations.contains("CRO"))
          a.weaveById("createOrderAwsSnsEndpoint").replace().to("mock:createOrderAwsSnsEndpoint");
#end
#if($backendNettyOperations.contains("CRO"))
          a.weaveById("createOrderNettyEndpoint").replace().to("mock:createOrderNettyEndpoint");
#end
#if($backendFileOperations.contains("CRO"))
          a.weaveById("createOrderFileEndpoint").replace().to("mock:createOrderFileEndpoint");
#end
#if($backendFtpOperations.contains("CRO"))
          a.weaveById("createOrderFtpEndpoint").replace().to("mock:createOrderFtpEndpoint");
#end
#if($backendSftpOperations.contains("CRO"))
          a.weaveById("createOrderSftpEndpoint").replace().to("mock:createOrderSftpEndpoint");
#end
#if($backendAwsS3Operations.contains("CRO"))
          a.weaveById("createOrderAwsS3Endpoint").replace().to("mock:createOrderAwsS3Endpoint");
#end
#if($backendCacheOperations.contains("CRO"))
          a.weaveById("createOrderCacheEndpoint").replace().to("mock:createOrderCacheEndpoint");
#end
#if($backendLangChain4jAgentOperations.contains("CRO"))
          a.weaveById("createOrderLangchain4jagentEndpoint").replace().to("mock:createOrderLangchain4jagentEndpoint");
#end
#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
          a.weaveById("createOrderLangchain4jembeddingEndpoint").replace().to("mock:createOrderLangchain4jembeddingEndpoint");
#end
#if($backendSseOperations.contains("CRO"))
          a.weaveById("createOrderSseEndpoint").replace().to("mock:createOrderSseEndpoint");
#end
#if($backendAwsLambdaOperations.contains("CRO"))
          a.weaveById("createOrderAwsLambdaEndpoint").replace().to("mock:createOrderAwsLambdaEndpoint");
#end
#if($backendWhatsUpOperations.contains("CRO"))
          a.weaveById("createOrderWhatsUpEndpoint").replace().to("mock:createOrderWhatsUpEndpoint");
#end
#if($backendEmailOperations.contains("CRO"))
          a.weaveById("createOrderEmailEndpoint").replace().to("mock:createOrderEmailEndpoint");
#end
#if($backendMockOperations.contains("CRO"))
          a.weaveById("createOrderMockEndpoint").replace().to("mock:createOrderMockEndpoint");
#end
      });

      camelContext.start();
    }


  @Test
  @org.junit.jupiter.api.Order(1)
  void given_InvalidOrder_When_CreateOrderRouteCalled_And_ValidationFailed_Then_ResultIsValidationError() throws Exception {

    // Verify mock expectations
    MockEndpoint.expectsMessageCount(0);

    var result = callTestRoute(RequestScenarios.CREATE_ORDER_ERROR_NO_ITEMS);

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

    var result = callTestRoute(RequestScenarios.CREATE_ORDER_SUCCESS);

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
        .to("direct:centralCreateOrder")
        .withExchange(exchange)
        .send();
  }
}
