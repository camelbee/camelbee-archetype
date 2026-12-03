#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

#if($backendJpaOperations.contains("REO"))
import ${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase;
#end
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.inject.Inject;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.ExchangeBuilder;
import org.apache.camel.model.ModelCamelContext;
import org.apache.camel.model.RouteDefinition;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendGrpcOperations.contains("REO"))
import static com.github.tomakehurst.wiremock.client.WireMock.binaryEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.putRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToXml;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathTemplate;
#end
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.beans.factory.annotation.Value;
#elseif( $framework.equals("QUARKUS"))
import org.eclipse.microprofile.config.inject.ConfigProperty;
#end
import jakarta.inject.Inject;
import java.util.List;
import org.apache.camel.FluentProducerTemplate;
import org.apache.camel.builder.AdviceWith;
import org.apache.camel.EndpointInject;
import org.apache.camel.Exchange;
import org.apache.camel.component.mock.MockEndpoint;

/**
 * Integration test for REST interface ReplaceOrder operation.
 */

public class ReplaceOrderIntegrationTest extends IntegrationTest {

  protected static final String REPLACEORDER_BASE_PATH_API = BASE_PATH_API + "%s/replaceorder/";
  protected static final String REPLACEORDER_BASE_PATH_INFRA = BASE_PATH_INFRA + "%s/replacepurchase/";

#if($backendRestOperations.contains("REO"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{backend-purchase-rest-api.uri}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "backend-purchase-rest-api.uri")
#end
  protected String purchaseRestApiUri;

  @EndpointInject("mock:captureReplaceOrderRest")
  protected MockEndpoint captureReplaceOrderRest;
#end

#if($backendSoapOperations.contains("REO"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{backend-purchase-soap-service.uri}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "backend-purchase-soap-service.uri")
#end
  protected String purchaseSoapApiUri;

  @EndpointInject("mock:captureReplaceOrderSoap")
  protected MockEndpoint captureReplaceOrderSoap;
#end

#if($backendGrpcOperations.contains("REO"))
  @EndpointInject("mock:captureReplaceOrderGrpc")
  protected MockEndpoint captureReplaceOrderGrpc;
#end

#if($backendSqlOperations.contains("REO"))
  @EndpointInject("mock:captureReplaceOrderSql")
  protected MockEndpoint captureReplaceOrderSql;
#end

#if($backendJpaOperations.contains("REO"))
  @EndpointInject("mock:captureReplaceOrderJpa")
  protected MockEndpoint captureReplaceOrderJpa;
#end

#if($backendCassandraOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderCassandra")
  protected MockEndpoint verifyReplaceOrderCassandra;

  @EndpointInject("mock:captureReplaceOrderCassandra")
  protected MockEndpoint captureReplaceOrderCassandra;
#end

#if($backendMongoDbOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderMongoDb")
  protected MockEndpoint verifyReplaceOrderMongoDb;

  @EndpointInject("mock:captureReplaceOrderMongoDb")
  protected MockEndpoint captureReplaceOrderMongoDb;
#end

#if($backendAwsDynamoDbOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderAwsDynamoDb")
  protected MockEndpoint verifyReplaceOrderAwsDynamoDb;

  @EndpointInject("mock:captureReplaceOrderAwsDynamoDb")
  protected MockEndpoint captureReplaceOrderAwsDynamoDb;
#end

#if($backendAmqpOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderAmqp")
  protected MockEndpoint verifyReplaceOrderAmqp;

  @EndpointInject("mock:captureReplaceOrderAmqp")
  protected MockEndpoint captureReplaceOrderAmqp;
#end

#if($backendJmsOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderJms")
  protected MockEndpoint verifyReplaceOrderJms;

  @EndpointInject("mock:captureReplaceOrderJms")
  protected MockEndpoint captureReplaceOrderJms;
#end

#if($backendKafkaOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderKafka")
  protected MockEndpoint verifyReplaceOrderKafka;

  @EndpointInject("mock:captureReplaceOrderKafka")
  protected MockEndpoint captureReplaceOrderKafka;
#end

#if($backendMqttOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderMqtt")
  protected MockEndpoint verifyReplaceOrderMqtt;

  @EndpointInject("mock:captureReplaceOrderMqtt")
  protected MockEndpoint captureReplaceOrderMqtt;
#end

#if($backendRabbitMqOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderRabbitMq")
  protected MockEndpoint verifyReplaceOrderRabbitMq;

  @EndpointInject("mock:captureReplaceOrderRabbitMq")
  protected MockEndpoint captureReplaceOrderRabbitMq;
#end

#if($backendAwsSqsOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderAwsSqs")
  protected MockEndpoint verifyReplaceOrderAwsSqs;

  @EndpointInject("mock:captureReplaceOrderAwsSqs")
  protected MockEndpoint captureReplaceOrderAwsSqs;
#end

#if($backendWebsocketOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderWebSocket")
  protected MockEndpoint verifyReplaceOrderWebSocket;

  @EndpointInject("mock:captureReplaceOrderWebSocket")
  protected MockEndpoint captureReplaceOrderWebSocket;
#end

#if($backendAwsSnsOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderAwsSns")
  protected MockEndpoint verifyReplaceOrderAwsSns;

  @EndpointInject("mock:captureReplaceOrderAwsSns")
  protected MockEndpoint captureReplaceOrderAwsSns;
#end

#if($backendNettyOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderNetty")
  protected MockEndpoint verifyReplaceOrderNetty;

  @EndpointInject("mock:captureReplaceOrderNetty")
  protected MockEndpoint captureReplaceOrderNetty;
#end

#if($backendFileOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderFile")
  protected MockEndpoint verifyReplaceOrderFile;

  @EndpointInject("mock:captureReplaceOrderFile")
  protected MockEndpoint captureReplaceOrderFile;
#end

#if($backendFtpOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderFtp")
  protected MockEndpoint verifyReplaceOrderFtp;

  @EndpointInject("mock:captureReplaceOrderFtp")
  protected MockEndpoint captureReplaceOrderFtp;
#end

#if($backendSftpOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderSftp")
  protected MockEndpoint verifyReplaceOrderSftp;

  @EndpointInject("mock:captureReplaceOrderSftp")
  protected MockEndpoint captureReplaceOrderSftp;
#end

#if($backendAwsS3Operations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderAwsS3")
  protected MockEndpoint verifyReplaceOrderAwsS3;

  @EndpointInject("mock:captureReplaceOrderAwsS3")
  protected MockEndpoint captureReplaceOrderAwsS3;
#end

#if($backendCacheOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderCache")
  protected MockEndpoint verifyReplaceOrderCache;

  @EndpointInject("mock:captureReplaceOrderCache")
  protected MockEndpoint captureReplaceOrderCache;
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderLangChain4jEmbedding")
  protected MockEndpoint verifyReplaceOrderLangChain4jEmbedding;

  @EndpointInject("mock:captureReplaceOrderLangChain4jEmbedding")
  protected MockEndpoint captureReplaceOrderLangChain4jEmbedding;
#end

#if($backendSseOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderSse")
  protected MockEndpoint verifyReplaceOrderSse;

  @EndpointInject("mock:captureReplaceOrderSse")
  protected MockEndpoint captureReplaceOrderSse;
#end

#if($backendAwsLambdaOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderAwsLambda")
  protected MockEndpoint verifyReplaceOrderAwsLambda;

  @EndpointInject("mock:captureReplaceOrderAwsLambda")
  protected MockEndpoint captureReplaceOrderAwsLambda;
#end

#if($backendWhatsupOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderWhatsUp")
  protected MockEndpoint verifyReplaceOrderWhatsUp;

  @EndpointInject("mock:captureReplaceOrderWhatsUp")
  protected MockEndpoint captureReplaceOrderWhatsUp;
#end

#if($backendEmailOperations.contains("REO"))
  @EndpointInject("mock:verifyReplaceOrderEmail")
  protected MockEndpoint verifyReplaceOrderEmail;

  @EndpointInject("mock:captureReplaceOrderEmail")
  protected MockEndpoint captureReplaceOrderEmail;
#end

#if($backendMockOperations.contains("REO"))
  @EndpointInject("mock:captureReplaceOrderMock")
  protected MockEndpoint captureReplaceOrderMock;
#end

  private static boolean initialized = false;

  public void setup() throws Exception {
#set( $first = true )

    captureMockEndpoints = Arrays.asList(
        captureError,
#if($backendRestOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderRest
#set( $first = false )
#end
#if($backendSoapOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderSoap
#set( $first = false )
#end
#if($backendGrpcOperations.contains("REO"))
    #if( !$first ),
#end
        captureReplaceOrderGrpc
#set( $first = false )
#end
#if($backendSqlOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderSql
#set( $first = false )
#end
#if($backendJpaOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderJpa
#set( $first = false )
#end
#if($backendCassandraOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderCassandra
#set( $first = false )
#end
#if($backendMongoDbOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderMongoDb
#set( $first = false )
#end
#if($backendAwsDynamoDbOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderAwsDynamoDb
#set( $first = false )
#end
#if($backendAmqpOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderAmqp
#set( $first = false )
#end
#if($backendJmsOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderJms
#set( $first = false )
#end
#if($backendKafkaOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderKafka
#set( $first = false )
#end
#if($backendMqttOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderMqtt
#set( $first = false )
#end
#if($backendRabbitMqOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderRabbitMq
#set( $first = false )
#end
#if($backendAwsSqsOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderAwsSqs
#set( $first = false )
#end
#if($backendWebsocketOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderWebSocket
#set( $first = false )
#end
#if($backendAwsSnsOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderAwsSns
#set( $first = false )
#end
#if($backendNettyOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderNetty
#set( $first = false )
#end
#if($backendFileOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderFile
#set( $first = false )
#end
#if($backendFtpOperations.contains("REO"))
    #if( !$first ),
#end
        captureReplaceOrderFtp
#set( $first = false )
#end
#if($backendSftpOperations.contains("REO"))
    #if( !$first ),
#end
        captureReplaceOrderSftp
#set( $first = false )
#end
#if($backendAwsS3Operations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderAwsS3
#set( $first = false )
#end
#if($backendCacheOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderCache
#set( $first = false )
#end
#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    #if( !$first ),
#end
        captureReplaceOrderLangChain4jEmbedding
#set( $first = false )
#end
#if($backendSseOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderSse
#set( $first = false )
#end
#if($backendAwsLambdaOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderAwsLambda
#set( $first = false )
#end
#if($backendWhatsupOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderWhatsUp
#set( $first = false )
#end
#if($backendEmailOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderEmail
#set( $first = false )
#end
#if($backendMockOperations.contains("REO"))
    #if( !$first ), 
#end
        captureReplaceOrderMock
#set( $first = false )
#end
);

#set( $first = true )

    verifyMockEndpoints = Arrays.asList(
        #if($backendCassandraOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderCassandra
#set( $first = false )
#end
#if($backendMongoDbOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderMongoDb
#set( $first = false )
#end
#if($backendAwsDynamoDbOperations.contains("REO"))
#if( !$first ), 
#end
        verifyReplaceOrderAwsDynamoDb
    #set( $first = false )
#end
#if($backendAmqpOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderAmqp
#set( $first = false )
#end
#if($backendJmsOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderJms
#set( $first = false )
#end
#if($backendKafkaOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderKafka
#set( $first = false )
#end
#if($backendMqttOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderMqtt
    #set( $first = false )
#end
#if($backendRabbitMqOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderRabbitMq
#set( $first = false )
#end
#if($backendAwsSqsOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderAwsSqs
#set( $first = false )
#end
#if($backendWebsocketOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderWebSocket
#set( $first = false )
#end
#if($backendAwsSnsOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderAwsSns
#set( $first = false )
#end
#if($backendNettyOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderNetty
#set( $first = false )
#end
#if($backendFileOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderFile
#set( $first = false )
#end
#if($backendFtpOperations.contains("REO"))
    #if( !$first ),
#end
        verifyReplaceOrderFtp
#set( $first = false )
#end
#if($backendSftpOperations.contains("REO"))
    #if( !$first ),
#end
        verifyReplaceOrderSftp
#set( $first = false )
#end
#if($backendAwsS3Operations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderAwsS3
#set( $first = false )
#end
#if($backendCacheOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderCache
#set( $first = false )
#end
#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    #if( !$first ),
#end
        verifyReplaceOrderLangChain4jEmbedding
#set( $first = false )
#end
#if($backendSseOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderSse
#set( $first = false )
#end
#if($backendAwsLambdaOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderAwsLambda
#set( $first = false )
#end
#if($backendWhatsupOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderWhatsUp
#set( $first = false )
#end
#if($backendEmailOperations.contains("REO"))
    #if( !$first ), 
#end
        verifyReplaceOrderEmail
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


#if($backendRestOperations.contains("REO"))
      // add a new endpoint at the end of the rest route
      AdviceWith.adviceWith(camelContext, "replaceOrderRestRoute",
          a -> a.weaveAddLast().to("mock:captureReplaceOrderRest"));
#end

#if($backendSoapOperations.contains("REO"))
      // add a new endpoint at the end of the soap route
      AdviceWith.adviceWith(camelContext, "replaceOrderSoapRoute",
          a -> a.weaveAddLast().to("mock:captureReplaceOrderSoap"));
#end

#if($backendGrpcOperations.contains("REO"))
      // add a new endpoint at the end of the grpc route
      AdviceWith.adviceWith(camelContext, "replaceOrderGrpcRoute",
          a -> a.weaveAddLast().to("mock:captureReplaceOrderGrpc"));
#end

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

#if($backendAmqpOperations.contains("REO"))

    var routeAmqpSouthbound = new RouteDefinition();
    routeAmqpSouthbound.from("amqp:queue:{{${serviceName.toLowerCase()}.southbound-replaceorder-queue}}?disableReplyTo=true"
#if($backendAmqpDetails.contains("JSON") || $backendAmqpDetails.contains("XML") )
      + "&jmsMessageType=Text&transacted=true&receiveTimeout=30000")
#elseif($backendAmqpDetails.contains("PROTO") || $backendAmqpDetails.contains("AVRO"))
        + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
#end
        .to("mock:verifyReplaceOrderAmqp");

    modelContext.addRouteDefinition(routeAmqpSouthbound);

    // add a new endpoint at the end of the amqp route
    AdviceWith.adviceWith(camelContext, "replaceOrderAmqpRoute",
        a -> a.weaveAddLast().to("mock:captureReplaceOrderAmqp"));
#end


#if($backendJmsOperations.contains("REO"))

    var routeJmsSouthbound = new RouteDefinition();
    routeJmsSouthbound.from("jms:queue:{{${serviceName.toLowerCase()}.southbound-replaceorder-queue}}?disableReplyTo=true"
#if($backendJmsDetails.contains("JSON") || $backendJmsDetails.contains("XML") )
      + "&jmsMessageType=Text&transacted=true&receiveTimeout=30000")
#elseif($backendJmsDetails.contains("PROTO") || $backendJmsDetails.contains("AVRO"))
        + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
#end
        .to("mock:verifyReplaceOrderJms");

    modelContext.addRouteDefinition(routeJmsSouthbound);

    // add a new endpoint at the end of the jms route
    AdviceWith.adviceWith(camelContext, "replaceOrderJmsRoute",
        a -> a.weaveAddLast().to("mock:captureReplaceOrderJms"));
#end
          
#if($backendKafkaOperations.contains("REO"))

      var routeKafkaSouthbound = new RouteDefinition();
#if($backendKafkaDetails.contains("SCHEMAREGISTRY") && $backendKafkaDetails.contains("AVRO"))
      routeKafkaSouthbound.from("kafka:{{${serviceName.toLowerCase()}.southbound-replaceorder-topic}}"
              + "?groupId=camelbeeinttest"
              + "&autoOffsetReset=earliest"
              + "&valueDeserializer=io.apicurio.registry.serde.avro.AvroKafkaDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.StringDeserializer"
              + "&additionalProperties.apicurio.registry.use-specific-avro-reader=true")
          .to("mock:verifyReplaceOrderKafka");
#elseif($backendKafkaDetails.contains("JSON") || $backendKafkaDetails.contains("XML"))
        routeKafkaSouthbound.from("kafka:{{${serviceName.toLowerCase()}.southbound-replaceorder-topic}}"
            + "?groupId=camelbeeinttest"
            + "&autoOffsetReset=earliest")
          .to("mock:verifyReplaceOrderKafka");
#elseif($backendKafkaDetails.contains("PROTO") || $backendKafkaDetails.contains("AVRO"))
      routeKafkaSouthbound.from("kafka:{{${serviceName.toLowerCase()}.southbound-replaceorder-topic}}"
          + "?groupId=camelbeeinttest"
          + "&autoOffsetReset=earliest"
          + "&valueDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer"
          + "&keyDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer")
          .to("mock:verifyReplaceOrderKafka");
#end

      modelContext.addRouteDefinition(routeKafkaSouthbound);

      // add a new endpoint at the end of the kafka route
      AdviceWith.adviceWith(camelContext, "replaceOrderKafkaRoute",
          a -> a.weaveAddLast().to("mock:captureReplaceOrderKafka"));
#end

#if($backendMqttOperations.contains("REO"))
      var routeMqttSouthbound = new RouteDefinition();
      routeMqttSouthbound.from("paho-mqtt5:{{${serviceName.toLowerCase()}.southbound-replaceorder-topic}}?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=camelbee-replaceorder-consumer-inttest")
          .to("mock:verifyReplaceOrderMqtt");
      modelContext.addRouteDefinition(routeMqttSouthbound);

      AdviceWith.adviceWith(camelContext, "replaceOrderMqttRoute",
          a -> a.weaveAddLast().to("mock:captureReplaceOrderMqtt"));
#end

#if($backendRabbitMqOperations.contains("REO"))
      var routeRabbitMqSouthbound = new RouteDefinition();
#if($backendRabbitMqDetails.contains("JSON"))
      routeRabbitMqSouthbound.from("spring-rabbitmq:${serviceName.toLowerCase()}-southbound?queues=${serviceName.toLowerCase()}-southbound-replaceorder-queue-json&routingKey=${serviceName.toLowerCase()}.replaceorder.json&autoDeclare=true")
#elseif($backendRabbitMqDetails.contains("XML"))
      routeRabbitMqSouthbound.from("spring-rabbitmq:${serviceName.toLowerCase()}-southbound?queues=${serviceName.toLowerCase()}-southbound-replaceorder-queue-xml&routingKey=${serviceName.toLowerCase()}.replaceorder.xml&autoDeclare=true")
#elseif($backendRabbitMqDetails.contains("PROTO"))
      routeRabbitMqSouthbound.from("spring-rabbitmq:${serviceName.toLowerCase()}-southbound?queues=${serviceName.toLowerCase()}-southbound-replaceorder-queue-proto&routingKey=${serviceName.toLowerCase()}.replaceorder.proto&autoDeclare=true")
#elseif($backendRabbitMqDetails.contains("AVRO"))
      routeRabbitMqSouthbound.from("spring-rabbitmq:${serviceName.toLowerCase()}-southbound?queues=${serviceName.toLowerCase()}-southbound-replaceorder-queue-avro&routingKey=${serviceName.toLowerCase()}.replaceorder.avro&autoDeclare=true")
#end
          .to("mock:verifyReplaceOrderRabbitMq");
      modelContext.addRouteDefinition(routeRabbitMqSouthbound);

      AdviceWith.adviceWith(camelContext, "replaceOrderRabbitMqRoute",
          a -> a.weaveAddLast().to("mock:captureReplaceOrderRabbitMq"));
#end

#if($backendAwsSqsOperations.contains("REO"))
      var routeAwsSqsSouthbound = new RouteDefinition();
#if($backendAwsSqsDetails.contains("JSON"))
      routeAwsSqsSouthbound.from("aws2-sqs://{{${serviceName.toLowerCase()}.southbound-replaceorder-queue}}-json?deleteAfterRead=true")
#elseif($backendAwsSqsDetails.contains("XML"))
      routeAwsSqsSouthbound.from("aws2-sqs://{{${serviceName.toLowerCase()}.southbound-replaceorder-queue}}-xml?deleteAfterRead=true")
#end
          .to("mock:verifyReplaceOrderAwsSqs");
      modelContext.addRouteDefinition(routeAwsSqsSouthbound);

      AdviceWith.adviceWith(camelContext, "replaceOrderAwsSqsRoute",
          a -> a.weaveAddLast().to("mock:captureReplaceOrderAwsSqs"));
#end

#if($backendFileOperations.contains("REO"))

    var routeFileSouthbound = new RouteDefinition();
#if($backendFileDetails.contains("JSON"))
      routeFileSouthbound.from("file://outputdir/purchase/replacepurchase/json?delete=true")
#elseif($backendFileDetails.contains("XML"))
    routeFileSouthbound.from("file://outputdir/purchase/replacepurchase/xml?delete=true")
#elseif($backendFileDetails.contains("PROTO"))
    routeFileSouthbound.from("file://outputdir/purchase/replacepurchase/proto?delete=true")
#elseif($backendFileDetails.contains("AVRO"))
    routeFileSouthbound.from("file://outputdir/purchase/replacepurchase/avro?delete=true")
#elseif($backendFileDetails.contains("CSVJ"))
    routeFileSouthbound.from("file://outputdir/purchase/replacepurchase/csv?delete=true")
#elseif($backendFileDetails.contains("CSVX"))
    routeFileSouthbound.from("file://outputdir/purchase/replacepurchase/csv?delete=true")
#elseif($backendFileDetails.contains("CSVP"))
    routeFileSouthbound.from("file://outputdir/purchase/replacepurchase/csv?delete=true")
#elseif($backendFileDetails.contains("CSVA"))
    routeFileSouthbound.from("file://outputdir/purchase/replacepurchase/csv?delete=true")
#end
        .to("mock:verifyReplaceOrderFile");

    modelContext.addRouteDefinition(routeFileSouthbound);

    // add a new endpoint at the end of the file route
    AdviceWith.adviceWith(camelContext, "replaceOrderFileRoute",
        a -> a.weaveAddLast().to("mock:captureReplaceOrderFile"));
#end

#if($backendAwsS3Operations.contains("REO"))
      var routeAwsS3Southbound = new RouteDefinition();
#if($backendAwsS3Details.contains("JSON"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/replacepurchase/json/&deleteAfterRead=true")
#elseif($backendAwsS3Details.contains("XML"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/replacepurchase/xml/&deleteAfterRead=true")
#elseif($backendAwsS3Details.contains("PROTO"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/replacepurchase/proto/&deleteAfterRead=true")
#elseif($backendAwsS3Details.contains("AVRO"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/replacepurchase/avro/&deleteAfterRead=true")
#elseif($backendAwsS3Details.contains("CSV"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/replacepurchase/csv/&deleteAfterRead=true")
#end
          .to("mock:verifyReplaceOrderAwsS3");
      modelContext.addRouteDefinition(routeAwsS3Southbound);

      AdviceWith.adviceWith(camelContext, "replaceOrderAwsS3Route",
          a -> a.weaveAddLast().to("mock:captureReplaceOrderAwsS3"));
#end

#if($backendFtpOperations.contains("REO"))
      var routeFtpSouthbound = new RouteDefinition();
#if($backendFtpDetails.contains("JSON"))
      routeFtpSouthbound.from("ftp://localhost:21/outputdir/purchase/replacepurchase/json?username=camelbee&password=camelbee&binary=true&passiveMode=true&delete=true")
#elseif($backendFtpDetails.contains("XML"))
      routeFtpSouthbound.from("ftp://localhost:21/outputdir/purchase/replacepurchase/xml?username=camelbee&password=camelbee&binary=true&passiveMode=true&delete=true")
#elseif($backendFtpDetails.contains("PROTO"))
      routeFtpSouthbound.from("ftp://localhost:21/outputdir/purchase/replacepurchase/proto?username=camelbee&password=camelbee&binary=true&passiveMode=true&delete=true")
#elseif($backendFtpDetails.contains("AVRO"))
      routeFtpSouthbound.from("ftp://localhost:21/outputdir/purchase/replacepurchase/avro?username=camelbee&password=camelbee&binary=true&passiveMode=true&delete=true")
#end
          .to("mock:verifyReplaceOrderFtp");
      modelContext.addRouteDefinition(routeFtpSouthbound);

      AdviceWith.adviceWith(camelContext, "replaceOrderFtpRoute",
          a -> a.weaveAddLast().to("mock:captureReplaceOrderFtp"));
#end

#if($backendSftpOperations.contains("REO"))
      var routeSftpSouthbound = new RouteDefinition();
#if($backendSftpDetails.contains("JSON"))
      routeSftpSouthbound.from("sftp://localhost:22/outputdir/purchase/replacepurchase/json?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no&delete=true")
#elseif($backendSftpDetails.contains("XML"))
      routeSftpSouthbound.from("sftp://localhost:22/outputdir/purchase/replacepurchase/xml?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no&delete=true")
#elseif($backendSftpDetails.contains("PROTO"))
      routeSftpSouthbound.from("sftp://localhost:22/outputdir/purchase/replacepurchase/proto?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no&delete=true")
#elseif($backendSftpDetails.contains("AVRO"))
      routeSftpSouthbound.from("sftp://localhost:22/outputdir/purchase/replacepurchase/avro?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no&delete=true")
#end
          .to("mock:verifyReplaceOrderSftp");
      modelContext.addRouteDefinition(routeSftpSouthbound);

      AdviceWith.adviceWith(camelContext, "replaceOrderSftpRoute",
          a -> a.weaveAddLast().to("mock:captureReplaceOrderSftp"));
#end

#if($backendSqlOperations.contains("REO"))

    // add a new endpoint at the end of the sql route
    AdviceWith.adviceWith(camelContext, "replaceOrderSqlRoute",
        a -> a.weaveAddLast().to("mock:captureReplaceOrderSql"));

#end

#if($backendJpaOperations.contains("REO"))

    // add a new endpoint at the end of the jpa route
    AdviceWith.adviceWith(camelContext, "replaceOrderJpaRoute",
        a -> a.weaveAddLast().to("mock:captureReplaceOrderJpa"));

#end

#if($backendCassandraOperations.contains("REO"))
        // add a new endpoint at the end of the cassandra route
        AdviceWith.adviceWith(camelContext, "replaceOrderCassandraRoute",
            a -> a.weaveAddLast().to("mock:captureReplaceOrderCassandra"));
#end

#if($backendMongoDbOperations.contains("REO"))
        // add a new endpoint at the end of the mongodb route
        AdviceWith.adviceWith(camelContext, "replaceOrderMongoDbRoute",
            a -> a.weaveAddLast().to("mock:captureReplaceOrderMongoDb"));
#end

#if($backendAwsDynamoDbOperations.contains("REO"))
        // add a new endpoint at the end of the dynamodb route
        AdviceWith.adviceWith(camelContext, "replaceOrderAwsDynamoDbRoute",
            a -> a.weaveAddLast().to("mock:captureReplaceOrderAwsDynamoDb"));
#end

#if($backendCacheOperations.contains("REO"))
        // add a new endpoint at the end of the cache route
        AdviceWith.adviceWith(camelContext, "replaceOrderCacheRoute",
            a -> a.weaveAddLast().to("mock:captureReplaceOrderCache"));
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
        // add a new endpoint at the end of the langchain4j embedding route
        AdviceWith.adviceWith(camelContext, "replaceOrderLangchain4jembeddingRoute",
            a -> a.weaveAddLast().to("mock:captureReplaceOrderLangChain4jEmbedding"));
#end

#if($backendMockOperations.contains("REO"))

    // add a new endpoint at the end of the mock route
    AdviceWith.adviceWith(camelContext, "replaceOrderMockRoute",
        a -> a.weaveAddLast().to("mock:captureReplaceOrderMock"));
#end

#if($backendAwsSnsOperations.contains("REO"))
        // add a new endpoint at the end of the aws sns route
        AdviceWith.adviceWith(camelContext, "replaceOrderAwsSnsRoute",
            a -> a.weaveAddLast().to("mock:captureReplaceOrderAwsSns"));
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


  protected void setupReplaceOrderSuccessScenario(String fileName) throws Exception {

    resetAllMockedEndpoints();

    String requestFile = REPLACEORDER_BASE_PATH_INFRA + fileName.replace("replaceorder", "replacepurchase") ;

    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("REO"))
      captureReplaceOrderRest.expectedMessageCount(1);
#end

#if($backendSoapOperations.contains("REO"))
      captureReplaceOrderSoap.expectedMessageCount(1);
#end

#if($backendGrpcOperations.contains("REO"))
      captureReplaceOrderGrpc.expectedMessageCount(1);
#end

#if($backendSqlOperations.contains("REO"))
      captureReplaceOrderSql.expectedMessageCount(1);
#end

#if($backendJpaOperations.contains("REO"))
      captureReplaceOrderJpa.expectedMessageCount(1);
#end

#if($backendAmqpOperations.contains("REO"))

    captureReplaceOrderAmqp.expectedMessageCount(1);
#if($backendAmqpDetails.contains("JSON"))
    verifyReplaceOrderAmqp.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendAmqpDetails.contains("XML"))
    verifyReplaceOrderAmqp.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendAmqpDetails.contains("PROTO"))
    verifyReplaceOrderAmqp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendAmqpDetails.contains("AVRO"))
    verifyReplaceOrderAmqp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end

#end


#if($backendJmsOperations.contains("REO"))
    captureReplaceOrderJms.expectedMessageCount(1);
#if($backendJmsDetails.contains("JSON"))
      verifyReplaceOrderJms.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendJmsDetails.contains("XML"))
    verifyReplaceOrderJms.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendJmsDetails.contains("PROTO"))
    verifyReplaceOrderJms.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendJmsDetails.contains("AVRO"))
    verifyReplaceOrderJms.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end
        
#if($backendKafkaOperations.contains("REO"))
      captureReplaceOrderKafka.expectedMessageCount(1);
#if($backendKafkaDetails.contains("SCHEMAREGISTRY") && $backendKafkaDetails.contains("AVRO"))
      verifyReplaceOrderKafka.expectedBodiesReceived(readBodyForKafkaSchemaRegistry("avro",
          requestFile.formatted("avro") + ".avro", ${package}.model.infra.avro.Purchase.class));
#elseif($backendKafkaDetails.contains("JSON"))
      verifyReplaceOrderKafka.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendKafkaDetails.contains("XML"))
    verifyReplaceOrderKafka.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendKafkaDetails.contains("PROTO"))
    verifyReplaceOrderKafka.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendKafkaDetails.contains("AVRO"))
    verifyReplaceOrderKafka.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendFileOperations.contains("REO"))
    captureReplaceOrderFile.expectedMessageCount(1);
#if($backendFileDetails.contains("JSON"))
      verifyReplaceOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendFileDetails.contains("XML"))
    verifyReplaceOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendFileDetails.contains("PROTO"))
    verifyReplaceOrderFile.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendFileDetails.contains("AVRO"))
    verifyReplaceOrderFile.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#elseif($backendFileDetails.contains("CSVJ"))
    verifyReplaceOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("csvj") + ".csv"));
#elseif($backendFileDetails.contains("CSVX"))
    verifyReplaceOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("csvx") + ".csv"));
#elseif($backendFileDetails.contains("CSVP"))
    verifyReplaceOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("csvp") + ".csv"));
#elseif($backendFileDetails.contains("CSVA"))
    verifyReplaceOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("csva") + ".csv"));
#end
#end

#if($backendMockOperations.contains("REO"))
      captureReplaceOrderMock.expectedMessageCount(1);
#end

#if($backendAwsSnsOperations.contains("REO"))
      captureReplaceOrderAwsSns.expectedMessageCount(1);
#end

#if($backendMqttOperations.contains("REO"))
      captureReplaceOrderMqtt.expectedMessageCount(1);
#if($backendMqttDetails.contains("JSON"))
      verifyReplaceOrderMqtt.expectedBodiesReceived(readResourceBinary(requestFile.formatted("json") + ".json"));
#elseif($backendMqttDetails.contains("XML"))
      verifyReplaceOrderMqtt.expectedBodiesReceived(readResourceBinary(requestFile.formatted("xml") + ".xml"));
#elseif($backendMqttDetails.contains("PROTO"))
      verifyReplaceOrderMqtt.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendMqttDetails.contains("AVRO"))
      verifyReplaceOrderMqtt.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendRabbitMqOperations.contains("REO"))
      captureReplaceOrderRabbitMq.expectedMessageCount(1);
#if($backendRabbitMqDetails.contains("JSON"))
      verifyReplaceOrderRabbitMq.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendRabbitMqDetails.contains("XML"))
      verifyReplaceOrderRabbitMq.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendRabbitMqDetails.contains("PROTO"))
      verifyReplaceOrderRabbitMq.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendRabbitMqDetails.contains("AVRO"))
      verifyReplaceOrderRabbitMq.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendAwsSqsOperations.contains("REO"))
      captureReplaceOrderAwsSqs.expectedMessageCount(1);
#if($backendAwsSqsDetails.contains("JSON"))
      verifyReplaceOrderAwsSqs.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendAwsSqsDetails.contains("XML"))
      verifyReplaceOrderAwsSqs.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#end
#end

#if($backendCassandraOperations.contains("REO"))
      captureReplaceOrderCassandra.expectedMessageCount(1);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("REO"))
      captureReplaceOrderMongoDb.expectedMessageCount(1);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("REO"))
      captureReplaceOrderAwsDynamoDb.expectedMessageCount(1);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("REO"))
      captureReplaceOrderAwsS3.expectedMessageCount(1);
#if($backendAwsS3Details.contains("JSON"))
      verifyReplaceOrderAwsS3.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendAwsS3Details.contains("XML"))
      verifyReplaceOrderAwsS3.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendAwsS3Details.contains("PROTO"))
      verifyReplaceOrderAwsS3.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendAwsS3Details.contains("AVRO"))
      verifyReplaceOrderAwsS3.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendFtpOperations.contains("REO"))
      captureReplaceOrderFtp.expectedMessageCount(1);
#if($backendFtpDetails.contains("JSON"))
      verifyReplaceOrderFtp.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendFtpDetails.contains("XML"))
      verifyReplaceOrderFtp.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendFtpDetails.contains("PROTO"))
      verifyReplaceOrderFtp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendFtpDetails.contains("AVRO"))
      verifyReplaceOrderFtp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendSftpOperations.contains("REO"))
      captureReplaceOrderSftp.expectedMessageCount(1);
#if($backendSftpDetails.contains("JSON"))
      verifyReplaceOrderSftp.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendSftpDetails.contains("XML"))
      verifyReplaceOrderSftp.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendSftpDetails.contains("PROTO"))
      verifyReplaceOrderSftp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendSftpDetails.contains("AVRO"))
      verifyReplaceOrderSftp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendCacheOperations.contains("REO"))
      captureReplaceOrderCache.expectedMessageCount(1);

    clearCacheTables();
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
      captureReplaceOrderLangChain4jEmbedding.expectedMessageCount(1);

    clearLangChain4jEmbeddingStore();
#end

  }

  protected void validateReplaceOrderSuccessScenario(String fileName, String orderId) throws Exception {

    String requestFile = REPLACEORDER_BASE_PATH_INFRA + fileName.replace("replaceorder", "replacepurchase");

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("REO"))
    captureReplaceOrderRest.assertIsSatisfied();

    wireMock.verify(putRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
        .withPathParam("id", equalTo(orderId))
#if($backendRestDetails.contains("JSON"))
        .withRequestBody(equalToJson(readResource(requestFile.formatted("json") + ".json"))));
#elseif($backendRestDetails.contains("XML"))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("xml") + ".xml"))));
#elseif($backendRestDetails.contains("PROTO"))
        .withRequestBody(binaryEqualTo(readResourceBinary(requestFile.formatted("proto") + ".pb"))));
#elseif($backendRestDetails.contains("AVRO"))
        .withRequestBody(binaryEqualTo(readResourceBinary(requestFile.formatted("avro") + ".avro"))));
#end
#end


#if($backendSoapOperations.contains("REO"))
    captureReplaceOrderSoap.assertIsSatisfied();
    wireMock.verify(postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("REO"))
    captureReplaceOrderGrpc.assertIsSatisfied();
    wireMock.verify(
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ReplacePurchase"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true))
    );
#end

#if($backendSqlOperations.contains("REO"))

      captureReplaceOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases("ID=%s".formatted(orderId))).hasSize(1);
    assertThat(querySqlPurchaseItems("PURCHASE_ID=%s".formatted(orderId))).hasSize(10);

#end

#if($backendJpaOperations.contains("REO"))

      captureReplaceOrderJpa.assertIsSatisfied();

    var jpaResult = queryJpaPurchases("purchase.id=%s".formatted(orderId));
    assertThat(jpaResult).hasSize(1);
    assertThat(((List<Purchase>) jpaResult).get(0).getItems()).hasSize(10);
#end

#if($backendAmqpOperations.contains("REO"))
    captureReplaceOrderAmqp.assertIsSatisfied();
    verifyReplaceOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("REO"))
    captureReplaceOrderJms.assertIsSatisfied();
    verifyReplaceOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("REO"))
    captureReplaceOrderKafka.assertIsSatisfied();
    verifyReplaceOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("REO"))
    captureReplaceOrderFile.assertIsSatisfied();
    verifyReplaceOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("REO"))
    captureReplaceOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("REO"))
    captureReplaceOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("REO"))
    captureReplaceOrderMqtt.assertIsSatisfied();
    verifyReplaceOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("REO"))
    captureReplaceOrderRabbitMq.assertIsSatisfied();
    verifyReplaceOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("REO"))
    captureReplaceOrderAwsSqs.assertIsSatisfied();
    verifyReplaceOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("REO"))
    captureReplaceOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(1);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(10);
#end

#if($backendMongoDbOperations.contains("REO"))
    captureReplaceOrderMongoDb.assertIsSatisfied();

    String mongoDbPurchasesColValidate = "camelbee_purchases";
    assertThat(countMongodbCollection(mongoDbPurchasesColValidate)).isEqualTo(1);
    assertThat(countMongodbItems(mongoDbPurchasesColValidate)).isEqualTo(10);
#end

#if($backendAwsDynamoDbOperations.contains("REO"))
    captureReplaceOrderAwsDynamoDb.assertIsSatisfied();

    String dynamoDbPurchasesTableValidate = "camelbee_purchases";
    assertThat(countDynamoDbTable(dynamoDbPurchasesTableValidate)).isEqualTo(1);
    assertThat(countAllDynamoDbEmbeddedItems(dynamoDbPurchasesTableValidate)).isEqualTo(10);
#end

#if($backendCacheOperations.contains("REO"))
    captureReplaceOrderCache.assertIsSatisfied();
    // Verify write-through on REPLACE: cache should contain the replaced purchase JSON.
    ${package}.model.domain.Order replacedCachedOrder =
        (${package}.model.domain.Order) captureReplaceOrderCache.getReceivedExchanges().get(0).getIn().getBody();
    String replacedCachedJson = getCachedPurchaseJson(replacedCachedOrder.getId());
    assertThat(replacedCachedJson).as("Cache should contain the purchase after REO write-through").isNotNull();
    assertThat(replacedCachedJson).contains(replacedCachedOrder.getId());
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    captureReplaceOrderLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    // Verify the vector really landed: exact metadata-filtered search on the embedding store bean.
    ${package}.model.domain.Order reembeddedOrder =
        (${package}.model.domain.Order) captureReplaceOrderLangChain4jEmbedding.getReceivedExchanges().get(0).getIn().getBody();
    assertThat(searchEmbeddingsByOrderId(reembeddedOrder.getId()))
        .as("Embedding store should contain a segment tagged with the orderId").isNotEmpty();
#end

#if($backendAwsS3Operations.contains("REO"))
    captureReplaceOrderAwsS3.assertIsSatisfied();
    verifyReplaceOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("REO"))
    captureReplaceOrderFtp.assertIsSatisfied();
    verifyReplaceOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("REO"))
    captureReplaceOrderSftp.assertIsSatisfied();
    verifyReplaceOrderSftp.assertIsSatisfied();
#end
  }


#if( $interfaces.contains("SOAP"))
  protected void setupReplaceOrderBadRequestFromTheCxfInterfaceScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("REO"))
      captureReplaceOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("REO"))
      captureReplaceOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("REO"))
      captureReplaceOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("REO"))
      captureReplaceOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("REO"))
      captureReplaceOrderJpa.expectedMessageCount(0);
#end

#if($backendAmqpOperations.contains("REO"))
    captureReplaceOrderAmqp.expectedMessageCount(0);
    verifyReplaceOrderAmqp.expectedMessageCount(0);
#end

#if($backendJmsOperations.contains("REO"))
    captureReplaceOrderJms.expectedMessageCount(0);
    verifyReplaceOrderJms.expectedMessageCount(0);
#end
        
#if($backendKafkaOperations.contains("REO"))
    captureReplaceOrderKafka.expectedMessageCount(0);
    verifyReplaceOrderKafka.expectedMessageCount(0);
#end

#if($backendFileOperations.contains("REO"))
    captureReplaceOrderFile.expectedMessageCount(0);
    verifyReplaceOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("REO"))
    captureReplaceOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("REO"))
    captureReplaceOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("REO"))
    captureReplaceOrderMqtt.expectedMessageCount(0);
    verifyReplaceOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("REO"))
    captureReplaceOrderRabbitMq.expectedMessageCount(0);
    verifyReplaceOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("REO"))
    captureReplaceOrderAwsSqs.expectedMessageCount(0);
    verifyReplaceOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("REO"))
    captureReplaceOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("REO"))
    captureReplaceOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("REO"))
    captureReplaceOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("REO"))
    captureReplaceOrderAwsS3.expectedMessageCount(0);
    verifyReplaceOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("REO"))
    captureReplaceOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("REO"))
    captureReplaceOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("REO"))
    captureReplaceOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    captureReplaceOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }


  protected void validateBadRequestFromTheCxfInterfaceScenario(String orderId) throws Exception {

  /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("REO"))
      captureReplaceOrderRest.assertIsSatisfied();

    wireMock.verify(0, putRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
        .withPathParam("id", equalTo(orderId)));
#end


#if($backendSoapOperations.contains("REO"))
    captureReplaceOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("REO"))
    captureReplaceOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ReplacePurchase"))
    );
#end

#if($backendSqlOperations.contains("REO"))

      captureReplaceOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases("ID=%s".formatted(orderId))).hasSize(1);
    assertThat(querySqlPurchaseItems("PURCHASE_ID=%s".formatted(orderId))).hasSize(5);

#end

#if($backendJpaOperations.contains("REO"))

      captureReplaceOrderJpa.assertIsSatisfied();

    var jpaResult = queryJpaPurchases("purchase.id=%s".formatted(orderId));
    assertThat(jpaResult).hasSize(1);
    assertThat(((List<Purchase>) jpaResult).get(0).getItems()).hasSize(5);

#end

#if($backendAmqpOperations.contains("REO"))
    captureReplaceOrderAmqp.assertIsSatisfied();
    verifyReplaceOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("REO"))
    captureReplaceOrderJms.assertIsSatisfied();
    verifyReplaceOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("REO"))
    captureReplaceOrderKafka.assertIsSatisfied();
    verifyReplaceOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("REO"))
    captureReplaceOrderFile.assertIsSatisfied();
    verifyReplaceOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("REO"))
    captureReplaceOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("REO"))
    captureReplaceOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("REO"))
    captureReplaceOrderMqtt.assertIsSatisfied();
    verifyReplaceOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("REO"))
    captureReplaceOrderRabbitMq.assertIsSatisfied();
    verifyReplaceOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("REO"))
    captureReplaceOrderAwsSqs.assertIsSatisfied();
    verifyReplaceOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("REO"))
    captureReplaceOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("REO"))
    captureReplaceOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("REO"))
    captureReplaceOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("REO"))
    captureReplaceOrderAwsS3.assertIsSatisfied();
    verifyReplaceOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("REO"))
    captureReplaceOrderFtp.assertIsSatisfied();
    verifyReplaceOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("REO"))
    captureReplaceOrderSftp.assertIsSatisfied();
    verifyReplaceOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("REO"))
    captureReplaceOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    captureReplaceOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }
#end


  protected void setupReplaceOrderBadRequestFromTheInterfaceScenario(String fileName, int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("REO"))
      captureReplaceOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("REO"))
      captureReplaceOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("REO"))
      captureReplaceOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("REO"))
      captureReplaceOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("REO"))
      captureReplaceOrderJpa.expectedMessageCount(0);
#end

#if($backendAmqpOperations.contains("REO"))
    captureReplaceOrderAmqp.expectedMessageCount(0);
    verifyReplaceOrderAmqp.expectedMessageCount(0);
#end
        
#if($backendJmsOperations.contains("REO"))
    captureReplaceOrderJms.expectedMessageCount(0);
    verifyReplaceOrderJms.expectedMessageCount(0);
#end
        
#if($backendKafkaOperations.contains("REO"))
    captureReplaceOrderKafka.expectedMessageCount(0);
    verifyReplaceOrderKafka.expectedMessageCount(0);
#end

#if($backendFileOperations.contains("REO"))
    captureReplaceOrderFile.expectedMessageCount(0);
    verifyReplaceOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("REO"))
    captureReplaceOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("REO"))
    captureReplaceOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("REO"))
    captureReplaceOrderMqtt.expectedMessageCount(0);
    verifyReplaceOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("REO"))
    captureReplaceOrderRabbitMq.expectedMessageCount(0);
    verifyReplaceOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("REO"))
    captureReplaceOrderAwsSqs.expectedMessageCount(0);
    verifyReplaceOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("REO"))
    captureReplaceOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("REO"))
    captureReplaceOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("REO"))
    captureReplaceOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("REO"))
    captureReplaceOrderAwsS3.expectedMessageCount(0);
    verifyReplaceOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("REO"))
    captureReplaceOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("REO"))
    captureReplaceOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("REO"))
    captureReplaceOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    captureReplaceOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }


  protected void validateBadRequestFromTheInterfaceScenario(String fileName, String orderId) throws Exception {

    String requestFile = REPLACEORDER_BASE_PATH_INFRA + fileName.replace("replaceorder", "replacepurchase");

  /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("REO"))
    captureReplaceOrderRest.assertIsSatisfied();

    wireMock.verify(0, putRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
        .withPathParam("id", equalTo(orderId)));
#end


#if($backendSoapOperations.contains("REO"))
    captureReplaceOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("REO"))
    captureReplaceOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ReplacePurchase"))
    );
#end

#if($backendSqlOperations.contains("REO"))

    captureReplaceOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases("ID=%s".formatted(orderId))).hasSize(1);
    assertThat(querySqlPurchaseItems("PURCHASE_ID=%s".formatted(orderId))).hasSize(5);

#end

#if($backendJpaOperations.contains("REO"))

    captureReplaceOrderJpa.assertIsSatisfied();

    var jpaResult = queryJpaPurchases("purchase.id=%s".formatted(orderId));
    assertThat(jpaResult).hasSize(1);
    assertThat(((List<Purchase>) jpaResult).get(0).getItems()).hasSize(5);

#end

#if($backendAmqpOperations.contains("REO"))
    captureReplaceOrderAmqp.assertIsSatisfied();
    verifyReplaceOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("REO"))
    captureReplaceOrderJms.assertIsSatisfied();
    verifyReplaceOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("REO"))
    captureReplaceOrderKafka.assertIsSatisfied();
    verifyReplaceOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("REO"))
    captureReplaceOrderFile.assertIsSatisfied();
    verifyReplaceOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("REO"))
    captureReplaceOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("REO"))
    captureReplaceOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("REO"))
    captureReplaceOrderMqtt.assertIsSatisfied();
    verifyReplaceOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("REO"))
    captureReplaceOrderRabbitMq.assertIsSatisfied();
    verifyReplaceOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("REO"))
    captureReplaceOrderAwsSqs.assertIsSatisfied();
    verifyReplaceOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("REO"))
    captureReplaceOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("REO"))
    captureReplaceOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("REO"))
    captureReplaceOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("REO"))
    captureReplaceOrderAwsS3.assertIsSatisfied();
    verifyReplaceOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("REO"))
    captureReplaceOrderFtp.assertIsSatisfied();
    verifyReplaceOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("REO"))
    captureReplaceOrderSftp.assertIsSatisfied();
    verifyReplaceOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("REO"))
    captureReplaceOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    captureReplaceOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }


#if($backendRestOperations.contains("REO"))
  protected void setupReplaceOrderErrorFromTheRestBackendScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("REO"))
    captureReplaceOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("REO"))
    captureReplaceOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("REO"))
    captureReplaceOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("REO"))
    captureReplaceOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("REO"))
    captureReplaceOrderJpa.expectedMessageCount(0);
#end


#if($backendAmqpOperations.contains("REO"))
    captureReplaceOrderAmqp.expectedMessageCount(0);
    verifyReplaceOrderAmqp.expectedMessageCount(0);
#end
        
#if($backendJmsOperations.contains("REO"))
    captureReplaceOrderJms.expectedMessageCount(0);
    verifyReplaceOrderJms.expectedMessageCount(0);
#end
        
#if($backendKafkaOperations.contains("REO"))
    captureReplaceOrderKafka.expectedMessageCount(0);
    verifyReplaceOrderKafka.expectedMessageCount(0);
#end

#if($backendFileOperations.contains("REO"))
    captureReplaceOrderFile.expectedMessageCount(0);
    verifyReplaceOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("REO"))
    captureReplaceOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("REO"))
    captureReplaceOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("REO"))
    captureReplaceOrderMqtt.expectedMessageCount(0);
    verifyReplaceOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("REO"))
    captureReplaceOrderRabbitMq.expectedMessageCount(0);
    verifyReplaceOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("REO"))
    captureReplaceOrderAwsSqs.expectedMessageCount(0);
    verifyReplaceOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("REO"))
    captureReplaceOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("REO"))
    captureReplaceOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("REO"))
    captureReplaceOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("REO"))
    captureReplaceOrderAwsS3.expectedMessageCount(0);
    verifyReplaceOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("REO"))
    captureReplaceOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("REO"))
    captureReplaceOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("REO"))
    captureReplaceOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    captureReplaceOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }


  protected void validateErrorFromTheRestBackendScenario(String fileName, String orderId, int interfaceRetryCount) throws Exception {

    String requestFile = REPLACEORDER_BASE_PATH_INFRA + fileName.replace("replaceorder", "replacepurchase");

   /*
    check if the captureError is satisfied.
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error.
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("REO"))
    captureReplaceOrderRest.assertIsSatisfied();

    wireMock.verify(interfaceRetryCount, putRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
            .withPathParam("id", equalTo(orderId))
#if($backendRestDetails.contains("JSON"))
        .withRequestBody(equalToJson(readResource(requestFile.formatted("json") + ".json"))));
#elseif($backendRestDetails.contains("XML"))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("xml") + ".xml"))));
#elseif($backendRestDetails.contains("PROTO"))
        .withRequestBody(binaryEqualTo(readResourceBinary(requestFile.formatted("proto") + ".pb"))));
#elseif($backendRestDetails.contains("AVRO"))
        .withRequestBody(binaryEqualTo(readResourceBinary(requestFile.formatted("avro") + ".avro"))));
#end
#end


#if($backendSoapOperations.contains("REO"))
    captureReplaceOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("REO"))
    captureReplaceOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ReplacePurchase"))
    );
#end


#if($backendSqlOperations.contains("REO"))

    captureReplaceOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases("ID=%s".formatted(orderId))).hasSize(1);
    assertThat(querySqlPurchaseItems("PURCHASE_ID=%s".formatted(orderId))).hasSize(5);
#end

#if($backendJpaOperations.contains("REO"))

    captureReplaceOrderJpa.assertIsSatisfied();

    var jpaResult = queryJpaPurchases("purchase.id=%s".formatted(orderId));
    assertThat(jpaResult).hasSize(1);
    assertThat(((List<Purchase>) jpaResult).get(0).getItems()).hasSize(5);
#end

#if($backendAmqpOperations.contains("REO"))
    captureReplaceOrderAmqp.assertIsSatisfied();
    verifyReplaceOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("REO"))
    captureReplaceOrderJms.assertIsSatisfied();
    verifyReplaceOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("REO"))
    captureReplaceOrderKafka.assertIsSatisfied();
    verifyReplaceOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("REO"))
    captureReplaceOrderFile.assertIsSatisfied();
    verifyReplaceOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("REO"))
    captureReplaceOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("REO"))
    captureReplaceOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("REO"))
    captureReplaceOrderMqtt.assertIsSatisfied();
    verifyReplaceOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("REO"))
    captureReplaceOrderRabbitMq.assertIsSatisfied();
    verifyReplaceOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("REO"))
    captureReplaceOrderAwsSqs.assertIsSatisfied();
    verifyReplaceOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("REO"))
    captureReplaceOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("REO"))
    captureReplaceOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("REO"))
    captureReplaceOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("REO"))
    captureReplaceOrderAwsS3.assertIsSatisfied();
    verifyReplaceOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("REO"))
    captureReplaceOrderFtp.assertIsSatisfied();
    verifyReplaceOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("REO"))
    captureReplaceOrderSftp.assertIsSatisfied();
    verifyReplaceOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("REO"))
    captureReplaceOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    captureReplaceOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }
#end


#if($backendSoapOperations.contains("REO"))
  protected void setupReplaceOrderSoapFaultFromTheSoapBackendScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("REO"))
    captureReplaceOrderRest.expectedMessageCount(interfaceRetryCount);
#end

#if($backendSoapOperations.contains("REO"))
    captureReplaceOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("REO"))
    captureReplaceOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("REO"))
    captureReplaceOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("REO"))
    captureReplaceOrderJpa.expectedMessageCount(0);
#end

#if($backendAmqpOperations.contains("REO"))
    captureReplaceOrderAmqp.expectedMessageCount(0);
    verifyReplaceOrderAmqp.expectedMessageCount(0);
#end

#if($backendJmsOperations.contains("REO"))
    captureReplaceOrderJms.expectedMessageCount(0);
    verifyReplaceOrderJms.expectedMessageCount(0);
#end
        
#if($backendKafkaOperations.contains("REO"))
    captureReplaceOrderKafka.expectedMessageCount(0);
    verifyReplaceOrderKafka.expectedMessageCount(0);
#end

#if($backendFileOperations.contains("REO"))
    captureReplaceOrderFile.expectedMessageCount(0);
    verifyReplaceOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("REO"))
    captureReplaceOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("REO"))
    captureReplaceOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("REO"))
    captureReplaceOrderMqtt.expectedMessageCount(0);
    verifyReplaceOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("REO"))
    captureReplaceOrderRabbitMq.expectedMessageCount(0);
    verifyReplaceOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("REO"))
    captureReplaceOrderAwsSqs.expectedMessageCount(0);
    verifyReplaceOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("REO"))
    captureReplaceOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("REO"))
    captureReplaceOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("REO"))
    captureReplaceOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("REO"))
    captureReplaceOrderAwsS3.expectedMessageCount(0);
    verifyReplaceOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("REO"))
    captureReplaceOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("REO"))
    captureReplaceOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("REO"))
    captureReplaceOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    captureReplaceOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }

  protected void validateSoapFaultFromTheSoapBackendScenario(String fileName, String orderId, int interfaceRetryCount) throws Exception {

    String requestFile = REPLACEORDER_BASE_PATH_INFRA + fileName.replace("replaceorder", "replacepurchase");

    /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("REO"))

    captureReplaceOrderRest.assertIsSatisfied();

    wireMock.verify(interfaceRetryCount, putRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
            .withPathParam("id", equalTo(orderId))
#if($backendRestDetails.contains("JSON"))
        .withRequestBody(equalToJson(readResource(requestFile.formatted("json") + ".json"))));
#elseif($backendRestDetails.contains("XML"))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("xml") + ".xml"))));
#elseif($backendRestDetails.contains("PROTO"))
        .withRequestBody(binaryEqualTo(readResourceBinary(requestFile.formatted("proto") + ".pb"))));
#elseif($backendRestDetails.contains("AVRO"))
        .withRequestBody(binaryEqualTo(readResourceBinary(requestFile.formatted("avro") + ".avro"))));
#end
#end


#if($backendSoapOperations.contains("REO"))
    captureReplaceOrderSoap.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("REO"))
    captureReplaceOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ReplacePurchase"))
    );
#end

#if($backendSqlOperations.contains("REO"))

      captureReplaceOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases("ID=%s".formatted(orderId))).hasSize(1);
    assertThat(querySqlPurchaseItems("PURCHASE_ID=%s".formatted(orderId))).hasSize(5);
#end

#if($backendJpaOperations.contains("REO"))
      captureReplaceOrderJpa.assertIsSatisfied();

    var jpaResult = queryJpaPurchases("purchase.id=%s".formatted(orderId));
    assertThat(jpaResult).hasSize(1);
    assertThat(((List<Purchase>) jpaResult).get(0).getItems()).hasSize(5);

#end

#if($backendAmqpOperations.contains("REO"))
      captureReplaceOrderAmqp.assertIsSatisfied();
    verifyReplaceOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("REO"))
      captureReplaceOrderJms.assertIsSatisfied();
    verifyReplaceOrderJms.assertIsSatisfied();
#end
        
#if($backendKafkaOperations.contains("REO"))
    captureReplaceOrderKafka.assertIsSatisfied();
    verifyReplaceOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("REO"))
    captureReplaceOrderFile.assertIsSatisfied();
    verifyReplaceOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("REO"))
      captureReplaceOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("REO"))
    captureReplaceOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("REO"))
    captureReplaceOrderMqtt.assertIsSatisfied();
    verifyReplaceOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("REO"))
    captureReplaceOrderRabbitMq.assertIsSatisfied();
    verifyReplaceOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("REO"))
    captureReplaceOrderAwsSqs.assertIsSatisfied();
    verifyReplaceOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("REO"))
    captureReplaceOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("REO"))
    captureReplaceOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("REO"))
    captureReplaceOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("REO"))
    captureReplaceOrderAwsS3.assertIsSatisfied();
    verifyReplaceOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("REO"))
    captureReplaceOrderFtp.assertIsSatisfied();
    verifyReplaceOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("REO"))
    captureReplaceOrderSftp.assertIsSatisfied();
    verifyReplaceOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("REO"))
    captureReplaceOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    captureReplaceOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }
#end


#if($backendGrpcOperations.contains("REO"))
  protected void setupReplaceOrderErrorFromTheGrpcBackendScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("REO"))
      captureReplaceOrderRest.expectedMessageCount(interfaceRetryCount);
#end

#if($backendSoapOperations.contains("REO"))
      captureReplaceOrderSoap.expectedMessageCount(interfaceRetryCount);
#end

#if($backendGrpcOperations.contains("REO"))
      captureReplaceOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("REO"))
      captureReplaceOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("REO"))
      captureReplaceOrderJpa.expectedMessageCount(0);
#end

#if($backendAmqpOperations.contains("REO"))
      captureReplaceOrderAmqp.expectedMessageCount(0);
    verifyReplaceOrderAmqp.expectedMessageCount(0);
#end

#if($backendJmsOperations.contains("REO"))
      captureReplaceOrderJms.expectedMessageCount(0);
    verifyReplaceOrderJms.expectedMessageCount(0);
#end

#if($backendKafkaOperations.contains("REO"))
      captureReplaceOrderKafka.expectedMessageCount(0);
    verifyReplaceOrderKafka.expectedMessageCount(0);
#end

#if($backendFileOperations.contains("REO"))
      captureReplaceOrderFile.expectedMessageCount(0);
    verifyReplaceOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("REO"))
    captureReplaceOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("REO"))
    captureReplaceOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("REO"))
    captureReplaceOrderMqtt.expectedMessageCount(0);
    verifyReplaceOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("REO"))
    captureReplaceOrderRabbitMq.expectedMessageCount(0);
    verifyReplaceOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("REO"))
    captureReplaceOrderAwsSqs.expectedMessageCount(0);
    verifyReplaceOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("REO"))
    captureReplaceOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("REO"))
    captureReplaceOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("REO"))
    captureReplaceOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("REO"))
    captureReplaceOrderAwsS3.expectedMessageCount(0);
    verifyReplaceOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("REO"))
    captureReplaceOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("REO"))
    captureReplaceOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("REO"))
    captureReplaceOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    captureReplaceOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }

  protected void validateErrorFromTheGrpcBackendScenario(String fileName, String orderId, int interfaceRetryCount) throws Exception {

    String requestFile = REPLACEORDER_BASE_PATH_INFRA + fileName.replace("replaceorder", "replacepurchase");

    /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("REO"))

      captureReplaceOrderRest.assertIsSatisfied();

    wireMock.verify(interfaceRetryCount, putRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
            .withPathParam("id", equalTo(orderId))
        #if($backendRestDetails.contains("JSON"))
        .withRequestBody(equalToJson(readResource(requestFile.formatted("json") + ".json"))));
#elseif($backendRestDetails.contains("XML"))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("xml") + ".xml"))));
#elseif($backendRestDetails.contains("PROTO"))
        .withRequestBody(binaryEqualTo(readResourceBinary(requestFile.formatted("proto") + ".pb"))));
#elseif($backendRestDetails.contains("AVRO"))
        .withRequestBody(binaryEqualTo(readResourceBinary(requestFile.formatted("avro") + ".avro"))));
#end
#end


#if($backendSoapOperations.contains("REO"))
    captureReplaceOrderSoap.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("REO"))
    captureReplaceOrderGrpc.assertIsSatisfied();
    wireMock.verify(
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ReplacePurchase"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true))
    );
#end

#if($backendSqlOperations.contains("REO"))

      captureReplaceOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases("ID=%s".formatted(orderId))).hasSize(1);
    assertThat(querySqlPurchaseItems("PURCHASE_ID=%s".formatted(orderId))).hasSize(5);
#end

#if($backendJpaOperations.contains("REO"))
      captureReplaceOrderJpa.assertIsSatisfied();

    var jpaResult = queryJpaPurchases("purchase.id=%s".formatted(orderId));
    assertThat(jpaResult).hasSize(1);
    assertThat(((List<Purchase>) jpaResult).get(0).getItems()).hasSize(5);

#end

#if($backendAmqpOperations.contains("REO"))
      captureReplaceOrderAmqp.assertIsSatisfied();
    verifyReplaceOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("REO"))
      captureReplaceOrderJms.assertIsSatisfied();
    verifyReplaceOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("REO"))
      captureReplaceOrderKafka.assertIsSatisfied();
    verifyReplaceOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("REO"))
      captureReplaceOrderFile.assertIsSatisfied();
    verifyReplaceOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("REO"))
      captureReplaceOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("REO"))
    captureReplaceOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("REO"))
    captureReplaceOrderMqtt.assertIsSatisfied();
    verifyReplaceOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("REO"))
    captureReplaceOrderRabbitMq.assertIsSatisfied();
    verifyReplaceOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("REO"))
    captureReplaceOrderAwsSqs.assertIsSatisfied();
    verifyReplaceOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("REO"))
    captureReplaceOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("REO"))
    captureReplaceOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("REO"))
    captureReplaceOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("REO"))
    captureReplaceOrderAwsS3.assertIsSatisfied();
    verifyReplaceOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("REO"))
    captureReplaceOrderFtp.assertIsSatisfied();
    verifyReplaceOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("REO"))
    captureReplaceOrderSftp.assertIsSatisfied();
    verifyReplaceOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("REO"))
    captureReplaceOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    captureReplaceOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }
#end


}

