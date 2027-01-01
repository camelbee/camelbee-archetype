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
#if($backendJpaOperations.contains("CRO"))
import ${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase;
#end
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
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
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO"))
import static com.github.tomakehurst.wiremock.client.WireMock.binaryEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToXml;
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
#if( $interfacesDetails.contains("OAUTH"))
import java.util.concurrent.TimeUnit;
import org.apache.camel.builder.NotifyBuilder;
#end
import org.apache.camel.EndpointInject;
import org.apache.camel.Exchange;
import org.apache.camel.component.mock.MockEndpoint;

/**
 * Integration test for REST interface CreateOrder operation.
 */

public class CreateOrderIntegrationTest extends IntegrationTest {

  protected static final String CREATEORDER_BASE_PATH_API = BASE_PATH_API + "%s/createorder/";
  protected static final String CREATEORDER_BASE_PATH_INFRA = BASE_PATH_INFRA + "%s/createpurchase/";

#if($backendRestOperations.contains("CRO"))
  #if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{backend-purchase-rest-api.uri}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "backend-purchase-rest-api.uri")
#end
  protected String purchaseRestApiUri;

  @EndpointInject("mock:captureCreateOrderRest")
  protected MockEndpoint captureCreateOrderRest;
#end

#if($backendSoapOperations.contains("CRO"))
    #if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{backend-purchase-soap-service.uri}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "backend-purchase-soap-service.uri")
#end
  protected String purchaseSoapApiUri;

  @EndpointInject("mock:captureCreateOrderSoap")
  protected MockEndpoint captureCreateOrderSoap;
#end

#if($backendGrpcOperations.contains("CRO"))
  @EndpointInject("mock:captureCreateOrderGrpc")
  protected MockEndpoint captureCreateOrderGrpc;
#end

#if($backendSqlOperations.contains("CRO"))
  @EndpointInject("mock:captureCreateOrderSql")
  protected MockEndpoint captureCreateOrderSql;
#end

#if($backendJpaOperations.contains("CRO"))
  @EndpointInject("mock:captureCreateOrderJpa")
  protected MockEndpoint captureCreateOrderJpa;
#end

#if($backendCassandraOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderCassandra")
  protected MockEndpoint verifyCreateOrderCassandra;

  @EndpointInject("mock:captureCreateOrderCassandra")
  protected MockEndpoint captureCreateOrderCassandra;
#end

#if($backendMongoDbOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderMongoDb")
  protected MockEndpoint verifyCreateOrderMongoDb;

  @EndpointInject("mock:captureCreateOrderMongoDb")
  protected MockEndpoint captureCreateOrderMongoDb;
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderAwsDynamoDb")
  protected MockEndpoint verifyCreateOrderAwsDynamoDb;

  @EndpointInject("mock:captureCreateOrderAwsDynamoDb")
  protected MockEndpoint captureCreateOrderAwsDynamoDb;
#end

#if($backendAmqpOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderAmqp")
  protected MockEndpoint verifyCreateOrderAmqp;

  @EndpointInject("mock:captureCreateOrderAmqp")
  protected MockEndpoint captureCreateOrderAmqp;
#end

#if($backendJmsOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderJms")
  protected MockEndpoint verifyCreateOrderJms;

  @EndpointInject("mock:captureCreateOrderJms")
  protected MockEndpoint captureCreateOrderJms;
#end

#if($backendKafkaOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderKafka")
  protected MockEndpoint verifyCreateOrderKafka;

  @EndpointInject("mock:captureCreateOrderKafka")
  protected MockEndpoint captureCreateOrderKafka;
#end

#if($backendMqttOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderMqtt")
  protected MockEndpoint verifyCreateOrderMqtt;

  @EndpointInject("mock:captureCreateOrderMqtt")
  protected MockEndpoint captureCreateOrderMqtt;
#end

#if($backendRabbitMqOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderRabbitMq")
  protected MockEndpoint verifyCreateOrderRabbitMq;

  @EndpointInject("mock:captureCreateOrderRabbitMq")
  protected MockEndpoint captureCreateOrderRabbitMq;
#end

#if($backendAwsSqsOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderAwsSqs")
  protected MockEndpoint verifyCreateOrderAwsSqs;

  @EndpointInject("mock:captureCreateOrderAwsSqs")
  protected MockEndpoint captureCreateOrderAwsSqs;
#end

#if($backendWebsocketOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderWebSocket")
  protected MockEndpoint verifyCreateOrderWebSocket;

  @EndpointInject("mock:captureCreateOrderWebSocket")
  protected MockEndpoint captureCreateOrderWebSocket;
#end

#if($backendAwsSnsOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderAwsSns")
  protected MockEndpoint verifyCreateOrderAwsSns;

  @EndpointInject("mock:captureCreateOrderAwsSns")
  protected MockEndpoint captureCreateOrderAwsSns;
#end

#if($backendNettyOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderNetty")
  protected MockEndpoint verifyCreateOrderNetty;

  @EndpointInject("mock:captureCreateOrderNetty")
  protected MockEndpoint captureCreateOrderNetty;
#end

#if($backendFileOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderFile")
  protected MockEndpoint verifyCreateOrderFile;

  @EndpointInject("mock:captureCreateOrderFile")
  protected MockEndpoint captureCreateOrderFile;
#end

#if($backendFtpOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderFtp")
  protected MockEndpoint verifyCreateOrderFtp;

  @EndpointInject("mock:captureCreateOrderFtp")
  protected MockEndpoint captureCreateOrderFtp;
#end

#if($backendSftpOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderSftp")
  protected MockEndpoint verifyCreateOrderSftp;

  @EndpointInject("mock:captureCreateOrderSftp")
  protected MockEndpoint captureCreateOrderSftp;
#end

#if($backendAwsS3Operations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderAwsS3")
  protected MockEndpoint verifyCreateOrderAwsS3;

  @EndpointInject("mock:captureCreateOrderAwsS3")
  protected MockEndpoint captureCreateOrderAwsS3;
#end

#if($backendCacheOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderCache")
  protected MockEndpoint verifyCreateOrderCache;

  @EndpointInject("mock:captureCreateOrderCache")
  protected MockEndpoint captureCreateOrderCache;
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderLangChain4jAgent")
  protected MockEndpoint verifyCreateOrderLangChain4jAgent;

  @EndpointInject("mock:captureCreateOrderLangChain4jAgent")
  protected MockEndpoint captureCreateOrderLangChain4jAgent;
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderLangChain4jEmbedding")
  protected MockEndpoint verifyCreateOrderLangChain4jEmbedding;

  @EndpointInject("mock:captureCreateOrderLangChain4jEmbedding")
  protected MockEndpoint captureCreateOrderLangChain4jEmbedding;
#end

#if($backendSseOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderSse")
  protected MockEndpoint verifyCreateOrderSse;

  @EndpointInject("mock:captureCreateOrderSse")
  protected MockEndpoint captureCreateOrderSse;
#end

#if($backendAwsLambdaOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderAwsLambda")
  protected MockEndpoint verifyCreateOrderAwsLambda;

  @EndpointInject("mock:captureCreateOrderAwsLambda")
  protected MockEndpoint captureCreateOrderAwsLambda;
#end

#if($backendWhatsupOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderWhatsUp")
  protected MockEndpoint verifyCreateOrderWhatsUp;

  @EndpointInject("mock:captureCreateOrderWhatsUp")
  protected MockEndpoint captureCreateOrderWhatsUp;
#end

#if($backendEmailOperations.contains("CRO"))
  @EndpointInject("mock:verifyCreateOrderEmail")
  protected MockEndpoint verifyCreateOrderEmail;

  @EndpointInject("mock:captureCreateOrderEmail")
  protected MockEndpoint captureCreateOrderEmail;
#end

#if($backendMockOperations.contains("CRO"))
  @EndpointInject("mock:captureCreateOrderMock")
  protected MockEndpoint captureCreateOrderMock;
#end

  private static boolean initialized = false;

  public void setup() throws Exception {
#set( $first = true )

    captureMockEndpoints = Arrays.asList(
        captureError,
#if($backendRestOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderRest
#set( $first = false )
#end
#if($backendSoapOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderSoap
#set( $first = false )
#end
#if($backendGrpcOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderGrpc
#set( $first = false )
#end
#if($backendSqlOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderSql
#set( $first = false )
#end
#if($backendJpaOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderJpa
#set( $first = false )
#end
#if($backendCassandraOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderCassandra
#set( $first = false )
#end
#if($backendMongoDbOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderMongoDb
#set( $first = false )
#end
#if($backendAwsDynamoDbOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderAwsDynamoDb
#set( $first = false )
#end
#if($backendAmqpOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderAmqp
#set( $first = false )
#end
#if($backendJmsOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderJms
#set( $first = false )
#end
#if($backendKafkaOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderKafka
#set( $first = false )
#end
#if($backendMqttOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderMqtt
#set( $first = false )
#end
#if($backendRabbitMqOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderRabbitMq
#set( $first = false )
#end
#if($backendAwsSqsOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderAwsSqs
#set( $first = false )
#end
#if($backendWebsocketOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderWebSocket
#set( $first = false )
#end
#if($backendAwsSnsOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderAwsSns
#set( $first = false )
#end
#if($backendNettyOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderNetty
#set( $first = false )
#end
#if($backendFileOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderFile
#set( $first = false )
#end
#if($backendFtpOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderFtp
#set( $first = false )
#end
#if($backendSftpOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderSftp
#set( $first = false )
#end
#if($backendAwsS3Operations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderAwsS3
#set( $first = false )
#end
#if($backendCacheOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderCache
#set( $first = false )
#end
#if($backendLangChain4jAgentOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderLangChain4jAgent
#set( $first = false )
#end
#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderLangChain4jEmbedding
#set( $first = false )
#end
#if($backendSseOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderSse
#set( $first = false )
#end
#if($backendAwsLambdaOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderAwsLambda
#set( $first = false )
#end
#if($backendWhatsupOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderWhatsUp
#set( $first = false )
#end
#if($backendEmailOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderEmail
#set( $first = false )
#end
#if($backendMockOperations.contains("CRO"))
    #if( !$first ),
#end
        captureCreateOrderMock
#set( $first = false )
#end
);

#set( $first = true )

    verifyMockEndpoints = Arrays.asList(
#if($backendCassandraOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderCassandra
#set( $first = false )
#end
#if($backendMongoDbOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderMongoDb
#set( $first = false )
#end
#if($backendAwsDynamoDbOperations.contains("CRO"))
#if( !$first ),
#end
        verifyCreateOrderAwsDynamoDb
    #set( $first = false )
#end
#if($backendAmqpOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderAmqp
#set( $first = false )
#end
#if($backendJmsOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderJms
#set( $first = false )
#end
#if($backendKafkaOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderKafka
#set( $first = false )
#end
#if($backendMqttOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderMqtt
    #set( $first = false )
#end
#if($backendRabbitMqOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderRabbitMq
#set( $first = false )
#end
#if($backendAwsSqsOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderAwsSqs
#set( $first = false )
#end
#if($backendWebsocketOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderWebSocket
#set( $first = false )
#end
#if($backendAwsSnsOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderAwsSns
#set( $first = false )
#end
#if($backendNettyOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderNetty
#set( $first = false )
#end
#if($backendFileOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderFile
#set( $first = false )
#end
#if($backendFtpOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderFtp
#set( $first = false )
#end
#if($backendSftpOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderSftp
#set( $first = false )
#end
#if($backendAwsS3Operations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderAwsS3
#set( $first = false )
#end
#if($backendCacheOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderCache
#set( $first = false )
#end
#if($backendLangChain4jAgentOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderLangChain4jAgent
#set( $first = false )
#end
#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderLangChain4jEmbedding
#set( $first = false )
#end
#if($backendSseOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderSse
#set( $first = false )
#end
#if($backendAwsLambdaOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderAwsLambda
#set( $first = false )
#end
#if($backendWhatsupOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderWhatsUp
#set( $first = false )
#end
#if($backendEmailOperations.contains("CRO"))
    #if( !$first ),
#end
        verifyCreateOrderEmail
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

#if($backendRestOperations.contains("CRO"))
        // add a new endpoint at the end of the rest route
        AdviceWith.adviceWith(camelContext, "createOrderRestRoute",
            a -> a.weaveAddLast().to("mock:captureCreateOrderRest"));
#end

#if($backendSoapOperations.contains("CRO"))
        // add a new endpoint at the end of the soap route
        AdviceWith.adviceWith(camelContext, "createOrderSoapRoute",
            a -> a.weaveAddLast().to("mock:captureCreateOrderSoap"));
#end

#if($backendGrpcOperations.contains("CRO"))
        // add a new endpoint at the end of the grpc route
        AdviceWith.adviceWith(camelContext, "createOrderGrpcRoute",
            a -> a.weaveAddLast().to("mock:captureCreateOrderGrpc"));
#end

      var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

#if($backendAmqpOperations.contains("CRO"))

        var routeAmqpSouthbound = new RouteDefinition();
      routeAmqpSouthbound.from("amqp:queue:{{${serviceName.toLowerCase()}.southbound-createorder-queue}}?disableReplyTo=true"
#if($backendAmqpDetails.contains("JSON") || $backendAmqpDetails.contains("XML") )
        + "&jmsMessageType=Text&transacted=true&receiveTimeout=30000")
#elseif($backendAmqpDetails.contains("PROTO") || $backendAmqpDetails.contains("AVRO"))
          + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
#end
          .to("mock:verifyCreateOrderAmqp");

      modelContext.addRouteDefinition(routeAmqpSouthbound);

      // add a new endpoint at the end of the amqp route
      AdviceWith.adviceWith(camelContext, "createOrderAmqpRoute",
          a -> a.weaveAddLast().to("mock:captureCreateOrderAmqp"));
#end


#if($backendJmsOperations.contains("CRO"))
        var routeJmsSouthbound = new RouteDefinition();
      routeJmsSouthbound.from("jms:queue:{{${serviceName.toLowerCase()}.southbound-createorder-queue}}?disableReplyTo=true"
#if($backendJmsDetails.contains("JSON") || $backendJmsDetails.contains("XML") )
        + "&jmsMessageType=Text&transacted=true&receiveTimeout=30000")
#elseif($backendJmsDetails.contains("PROTO") || $backendJmsDetails.contains("AVRO"))
          + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
#end
          .to("mock:verifyCreateOrderJms");

      modelContext.addRouteDefinition(routeJmsSouthbound);

      // add a new endpoint at the end of the jms route
      AdviceWith.adviceWith(camelContext, "createOrderJmsRoute",
          a -> a.weaveAddLast().to("mock:captureCreateOrderJms"));
#end

#if($backendKafkaOperations.contains("CRO"))
        var routeKafkaSouthbound = new RouteDefinition();
#if($backendKafkaDetails.contains("SCHEMAREGISTRY") && $backendKafkaDetails.contains("AVRO"))
      routeKafkaSouthbound.from("kafka:{{${serviceName.toLowerCase()}.southbound-createorder-topic}}"
              + "?groupId=camelbeeinttest"
              + "&autoOffsetReset=earliest"
              + "&valueDeserializer=io.apicurio.registry.serde.avro.AvroKafkaDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.StringDeserializer"
              + "&additionalProperties.apicurio.registry.use-specific-avro-reader=true")
          .to("mock:verifyCreateOrderKafka");
#elseif($backendKafkaDetails.contains("JSON") || $backendKafkaDetails.contains("XML"))
      routeKafkaSouthbound.from("kafka:{{${serviceName.toLowerCase()}.southbound-createorder-topic}}"
          + "?groupId=camelbeeinttest"
          + "&autoOffsetReset=earliest")
          .to("mock:verifyCreateOrderKafka");
#elseif($backendKafkaDetails.contains("PROTO") || $backendKafkaDetails.contains("AVRO"))
      routeKafkaSouthbound.from("kafka:{{${serviceName.toLowerCase()}.southbound-createorder-topic}}"
              + "?groupId=camelbeeinttest"
              + "&autoOffsetReset=earliest"
              + "&valueDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer")
          .to("mock:verifyCreateOrderKafka");
#end

      modelContext.addRouteDefinition(routeKafkaSouthbound);

      // add a new endpoint at the end of the kafka route
      AdviceWith.adviceWith(camelContext, "createOrderKafkaRoute",
          a -> a.weaveAddLast().to("mock:captureCreateOrderKafka"));
#end

#if($backendMqttOperations.contains("CRO"))
      var routeMqttSouthbound = new RouteDefinition();
      routeMqttSouthbound.from("paho-mqtt5:{{${serviceName.toLowerCase()}.southbound-createorder-topic}}?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=camelbee-createorder-consumer-inttest")
          .to("mock:verifyCreateOrderMqtt");
      modelContext.addRouteDefinition(routeMqttSouthbound);

      AdviceWith.adviceWith(camelContext, "createOrderMqttRoute",
          a -> a.weaveAddLast().to("mock:captureCreateOrderMqtt"));
#end

#if($backendRabbitMqOperations.contains("CRO"))
      var routeRabbitMqSouthbound = new RouteDefinition();
#if($backendRabbitMqDetails.contains("JSON"))
      routeRabbitMqSouthbound.from("spring-rabbitmq:${serviceName.toLowerCase()}-southbound?queues=${serviceName.toLowerCase()}-southbound-createorder-queue-json&routingKey=${serviceName.toLowerCase()}.createorder.json&autoDeclare=true")
#elseif($backendRabbitMqDetails.contains("XML"))
      routeRabbitMqSouthbound.from("spring-rabbitmq:${serviceName.toLowerCase()}-southbound?queues=${serviceName.toLowerCase()}-southbound-createorder-queue-xml&routingKey=${serviceName.toLowerCase()}.createorder.xml&autoDeclare=true")
#elseif($backendRabbitMqDetails.contains("PROTO"))
      routeRabbitMqSouthbound.from("spring-rabbitmq:${serviceName.toLowerCase()}-southbound?queues=${serviceName.toLowerCase()}-southbound-createorder-queue-proto&routingKey=${serviceName.toLowerCase()}.createorder.proto&autoDeclare=true")
#elseif($backendRabbitMqDetails.contains("AVRO"))
      routeRabbitMqSouthbound.from("spring-rabbitmq:${serviceName.toLowerCase()}-southbound?queues=${serviceName.toLowerCase()}-southbound-createorder-queue-avro&routingKey=${serviceName.toLowerCase()}.createorder.avro&autoDeclare=true")
#end
          .to("mock:verifyCreateOrderRabbitMq");
      modelContext.addRouteDefinition(routeRabbitMqSouthbound);

      AdviceWith.adviceWith(camelContext, "createOrderRabbitMqRoute",
          a -> a.weaveAddLast().to("mock:captureCreateOrderRabbitMq"));
#end

#if($backendAwsSqsOperations.contains("CRO"))
      var routeAwsSqsSouthbound = new RouteDefinition();
#if($backendAwsSqsDetails.contains("JSON"))
      routeAwsSqsSouthbound.from("aws2-sqs://{{${serviceName.toLowerCase()}.southbound-createorder-queue}}-json?deleteAfterRead=true")
#elseif($backendAwsSqsDetails.contains("XML"))
      routeAwsSqsSouthbound.from("aws2-sqs://{{${serviceName.toLowerCase()}.southbound-createorder-queue}}-xml?deleteAfterRead=true")
#end
          .to("mock:verifyCreateOrderAwsSqs");
      modelContext.addRouteDefinition(routeAwsSqsSouthbound);

      AdviceWith.adviceWith(camelContext, "createOrderAwsSqsRoute",
          a -> a.weaveAddLast().to("mock:captureCreateOrderAwsSqs"));
#end

#if($backendSqlOperations.contains("CRO"))

        // add a new endpoint at the end of the sql route
        AdviceWith.adviceWith(camelContext, "createOrderSqlRoute",
            a -> a.weaveAddLast().to("mock:captureCreateOrderSql"));
#end

#if($backendJpaOperations.contains("CRO"))

        // add a new endpoint at the end of the jpa route
        AdviceWith.adviceWith(camelContext, "createOrderJpaRoute",
            a -> a.weaveAddLast().to("mock:captureCreateOrderJpa"));

#end

#if($backendCassandraOperations.contains("CRO"))
        // add a new endpoint at the end of the cassandra route
        AdviceWith.adviceWith(camelContext, "createOrderCassandraRoute",
            a -> a.weaveAddLast().to("mock:captureCreateOrderCassandra"));
#end

#if($backendMongoDbOperations.contains("CRO"))
        // add a new endpoint at the end of the mongodb route
        AdviceWith.adviceWith(camelContext, "createOrderMongoDbRoute",
            a -> a.weaveAddLast().to("mock:captureCreateOrderMongoDb"));
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
        // add a new endpoint at the end of the dynamodb route
        AdviceWith.adviceWith(camelContext, "createOrderAwsDynamoDbRoute",
            a -> a.weaveAddLast().to("mock:captureCreateOrderAwsDynamoDb"));
#end

#if($backendCacheOperations.contains("CRO"))
        // add a new endpoint at the end of the cache route
        AdviceWith.adviceWith(camelContext, "createOrderCacheRoute",
            a -> a.weaveAddLast().to("mock:captureCreateOrderCache"));
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
        // add a new endpoint at the end of the langchain4j agent route
        AdviceWith.adviceWith(camelContext, "createOrderLangchain4jagentRoute",
            a -> a.weaveAddLast().to("mock:captureCreateOrderLangChain4jAgent"));
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
        // add a new endpoint at the end of the langchain4j embedding route
        AdviceWith.adviceWith(camelContext, "createOrderLangchain4jembeddingRoute",
            a -> a.weaveAddLast().to("mock:captureCreateOrderLangChain4jEmbedding"));
#end

#if($backendFileOperations.contains("CRO"))

      var routeFileSouthbound = new RouteDefinition();
#if($backendFileDetails.contains("JSON"))
        routeFileSouthbound.from("file://outputdir/purchase/createpurchase/json?delete=true")
#elseif($backendFileDetails.contains("XML"))
      routeFileSouthbound.from("file://outputdir/purchase/createpurchase/xml?delete=true")
#elseif($backendFileDetails.contains("PROTO"))
      routeFileSouthbound.from("file://outputdir/purchase/createpurchase/proto?delete=true")
#elseif($backendFileDetails.contains("AVRO"))
      routeFileSouthbound.from("file://outputdir/purchase/createpurchase/avro?delete=true")
#elseif($backendFileDetails.contains("CSVJ"))
      routeFileSouthbound.from("file://outputdir/purchase/createpurchase/csv?delete=true")
#elseif($backendFileDetails.contains("CSVX"))
      routeFileSouthbound.from("file://outputdir/purchase/createpurchase/csv?delete=true")
#elseif($backendFileDetails.contains("CSVP"))
      routeFileSouthbound.from("file://outputdir/purchase/createpurchase/csv?delete=true")
#elseif($backendFileDetails.contains("CSVA"))
      routeFileSouthbound.from("file://outputdir/purchase/createpurchase/csv?delete=true")
#end
          .to("mock:verifyCreateOrderFile");

      modelContext.addRouteDefinition(routeFileSouthbound);

      // add a new endpoint at the end of the file route
      AdviceWith.adviceWith(camelContext, "createOrderFileRoute",
          a -> a.weaveAddLast().to("mock:captureCreateOrderFile"));
#end

#if($backendAwsS3Operations.contains("CRO"))
      var routeAwsS3Southbound = new RouteDefinition();
#if($backendAwsS3Details.contains("JSON"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/createpurchase/json/&deleteAfterRead=true")
#elseif($backendAwsS3Details.contains("XML"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/createpurchase/xml/&deleteAfterRead=true")
#elseif($backendAwsS3Details.contains("PROTO"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/createpurchase/proto/&deleteAfterRead=true")
#elseif($backendAwsS3Details.contains("AVRO"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/createpurchase/avro/&deleteAfterRead=true")
#elseif($backendAwsS3Details.contains("CSV"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/createpurchase/csv/&deleteAfterRead=true")
#end
          .to("mock:verifyCreateOrderAwsS3");
      modelContext.addRouteDefinition(routeAwsS3Southbound);

      AdviceWith.adviceWith(camelContext, "createOrderAwsS3Route",
          a -> a.weaveAddLast().to("mock:captureCreateOrderAwsS3"));
#end

#if($backendFtpOperations.contains("CRO"))
      var routeFtpSouthbound = new RouteDefinition();
#if($backendFtpDetails.contains("JSON"))
      routeFtpSouthbound.from("ftp://localhost:21/outputdir/purchase/createpurchase/json?username=camelbee&password=camelbee&binary=true&passiveMode=true&delete=true")
#elseif($backendFtpDetails.contains("XML"))
      routeFtpSouthbound.from("ftp://localhost:21/outputdir/purchase/createpurchase/xml?username=camelbee&password=camelbee&binary=true&passiveMode=true&delete=true")
#elseif($backendFtpDetails.contains("PROTO"))
      routeFtpSouthbound.from("ftp://localhost:21/outputdir/purchase/createpurchase/proto?username=camelbee&password=camelbee&binary=true&passiveMode=true&delete=true")
#elseif($backendFtpDetails.contains("AVRO"))
      routeFtpSouthbound.from("ftp://localhost:21/outputdir/purchase/createpurchase/avro?username=camelbee&password=camelbee&binary=true&passiveMode=true&delete=true")
#end
          .to("mock:verifyCreateOrderFtp");
      modelContext.addRouteDefinition(routeFtpSouthbound);

      AdviceWith.adviceWith(camelContext, "createOrderFtpRoute",
          a -> a.weaveAddLast().to("mock:captureCreateOrderFtp"));
#end

#if($backendSftpOperations.contains("CRO"))
      var routeSftpSouthbound = new RouteDefinition();
#if($backendSftpDetails.contains("JSON"))
      routeSftpSouthbound.from("sftp://localhost:22/outputdir/purchase/createpurchase/json?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no&delete=true")
#elseif($backendSftpDetails.contains("XML"))
      routeSftpSouthbound.from("sftp://localhost:22/outputdir/purchase/createpurchase/xml?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no&delete=true")
#elseif($backendSftpDetails.contains("PROTO"))
      routeSftpSouthbound.from("sftp://localhost:22/outputdir/purchase/createpurchase/proto?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no&delete=true")
#elseif($backendSftpDetails.contains("AVRO"))
      routeSftpSouthbound.from("sftp://localhost:22/outputdir/purchase/createpurchase/avro?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no&delete=true")
#end
          .to("mock:verifyCreateOrderSftp");
      modelContext.addRouteDefinition(routeSftpSouthbound);

      AdviceWith.adviceWith(camelContext, "createOrderSftpRoute",
          a -> a.weaveAddLast().to("mock:captureCreateOrderSftp"));
#end

#if($backendMockOperations.contains("CRO"))

        // add a new endpoint at the end of the mock route
        AdviceWith.adviceWith(camelContext, "createOrderMockRoute",
            a -> a.weaveAddLast().to("mock:captureCreateOrderMock"));

#end

#if($backendAwsSnsOperations.contains("CRO"))
        // add a new endpoint at the end of the aws sns route
        AdviceWith.adviceWith(camelContext, "createOrderAwsSnsRoute",
            a -> a.weaveAddLast().to("mock:captureCreateOrderAwsSns"));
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


  protected void setupCreateOrderSuccessScenario(String fileName) throws Exception {

    resetAllMockedEndpoints();

    String requestFile = CREATEORDER_BASE_PATH_INFRA + fileName.replace("createorder", "createpurchase") ;

    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("CRO"))
      captureCreateOrderRest.expectedMessageCount(1);
#end

#if($backendSoapOperations.contains("CRO"))
      captureCreateOrderSoap.expectedMessageCount(1);
#end

#if($backendGrpcOperations.contains("CRO"))
      captureCreateOrderGrpc.expectedMessageCount(1);
#end

#if($backendSqlOperations.contains("CRO"))
      captureCreateOrderSql.expectedMessageCount(1);

    clearSqlTables();

#end

#if($backendJpaOperations.contains("CRO"))
      captureCreateOrderJpa.expectedMessageCount(1);

    clearJpaTables();
#end

#if($backendAmqpOperations.contains("CRO"))
      captureCreateOrderAmqp.expectedMessageCount(1);
#if($backendAmqpDetails.contains("JSON"))
      verifyCreateOrderAmqp.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendAmqpDetails.contains("XML"))
    verifyCreateOrderAmqp.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendAmqpDetails.contains("PROTO"))
    verifyCreateOrderAmqp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendAmqpDetails.contains("AVRO"))
    verifyCreateOrderAmqp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end

#end


#if($backendJmsOperations.contains("CRO"))
      captureCreateOrderJms.expectedMessageCount(1);
#if($backendJmsDetails.contains("JSON"))
      verifyCreateOrderJms.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendJmsDetails.contains("XML"))
    verifyCreateOrderJms.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendJmsDetails.contains("PROTO"))
    verifyCreateOrderJms.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendJmsDetails.contains("AVRO"))
    verifyCreateOrderJms.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end
    
        
#if($backendKafkaOperations.contains("CRO"))
      captureCreateOrderKafka.expectedMessageCount(1);
#if($backendKafkaDetails.contains("SCHEMAREGISTRY") && $backendKafkaDetails.contains("AVRO"))
      verifyCreateOrderKafka.expectedBodiesReceived(readBodyForKafkaSchemaRegistry("avro",
          requestFile.formatted("avro") + ".avro", ${package}.model.infra.avro.Purchase.class));
#elseif($backendKafkaDetails.contains("JSON"))
      verifyCreateOrderKafka.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendKafkaDetails.contains("XML"))
    verifyCreateOrderKafka.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendKafkaDetails.contains("PROTO"))
    verifyCreateOrderKafka.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendKafkaDetails.contains("AVRO"))
    verifyCreateOrderKafka.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

        
#if($backendFileOperations.contains("CRO"))
      captureCreateOrderFile.expectedMessageCount(1);
#if($backendFileDetails.contains("JSON"))
      verifyCreateOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendFileDetails.contains("XML"))
    verifyCreateOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendFileDetails.contains("PROTO"))
    verifyCreateOrderFile.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendFileDetails.contains("AVRO"))
    verifyCreateOrderFile.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#elseif($backendFileDetails.contains("CSVJ"))
    verifyCreateOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("csvj") + ".csv"));
#elseif($backendFileDetails.contains("CSVX"))
    verifyCreateOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("csvx") + ".csv"));
#elseif($backendFileDetails.contains("CSVP"))
    verifyCreateOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("csvp") + ".csv"));
#elseif($backendFileDetails.contains("CSVA"))
    verifyCreateOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("csva") + ".csv"));
#end
#end

#if($backendMockOperations.contains("CRO"))
      captureCreateOrderMock.expectedMessageCount(1);
#end

#if($backendAwsSnsOperations.contains("CRO"))
      captureCreateOrderAwsSns.expectedMessageCount(1);
#end

#if($backendMqttOperations.contains("CRO"))
      captureCreateOrderMqtt.expectedMessageCount(1);
#if($backendMqttDetails.contains("JSON"))
      verifyCreateOrderMqtt.expectedBodiesReceived(readResourceBinary(requestFile.formatted("json") + ".json"));
#elseif($backendMqttDetails.contains("XML"))
      verifyCreateOrderMqtt.expectedBodiesReceived(readResourceBinary(requestFile.formatted("xml") + ".xml"));
#elseif($backendMqttDetails.contains("PROTO"))
      verifyCreateOrderMqtt.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendMqttDetails.contains("AVRO"))
      verifyCreateOrderMqtt.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendRabbitMqOperations.contains("CRO"))
      captureCreateOrderRabbitMq.expectedMessageCount(1);
#if($backendRabbitMqDetails.contains("JSON"))
      verifyCreateOrderRabbitMq.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendRabbitMqDetails.contains("XML"))
      verifyCreateOrderRabbitMq.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendRabbitMqDetails.contains("PROTO"))
      verifyCreateOrderRabbitMq.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendRabbitMqDetails.contains("AVRO"))
      verifyCreateOrderRabbitMq.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendAwsSqsOperations.contains("CRO"))
      captureCreateOrderAwsSqs.expectedMessageCount(1);
#if($backendAwsSqsDetails.contains("JSON"))
      verifyCreateOrderAwsSqs.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendAwsSqsDetails.contains("XML"))
      verifyCreateOrderAwsSqs.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#end
#end

#if($backendCassandraOperations.contains("CRO"))
      captureCreateOrderCassandra.expectedMessageCount(1);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("CRO"))
      captureCreateOrderMongoDb.expectedMessageCount(1);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
      captureCreateOrderAwsDynamoDb.expectedMessageCount(1);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("CRO"))
      captureCreateOrderAwsS3.expectedMessageCount(1);
#if($backendAwsS3Details.contains("JSON"))
      verifyCreateOrderAwsS3.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendAwsS3Details.contains("XML"))
      verifyCreateOrderAwsS3.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendAwsS3Details.contains("PROTO"))
      verifyCreateOrderAwsS3.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendAwsS3Details.contains("AVRO"))
      verifyCreateOrderAwsS3.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendFtpOperations.contains("CRO"))
      captureCreateOrderFtp.expectedMessageCount(1);
#if($backendFtpDetails.contains("JSON"))
      verifyCreateOrderFtp.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendFtpDetails.contains("XML"))
      verifyCreateOrderFtp.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendFtpDetails.contains("PROTO"))
      verifyCreateOrderFtp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendFtpDetails.contains("AVRO"))
      verifyCreateOrderFtp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendSftpOperations.contains("CRO"))
      captureCreateOrderSftp.expectedMessageCount(1);
#if($backendSftpDetails.contains("JSON"))
      verifyCreateOrderSftp.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendSftpDetails.contains("XML"))
      verifyCreateOrderSftp.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendSftpDetails.contains("PROTO"))
      verifyCreateOrderSftp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendSftpDetails.contains("AVRO"))
      verifyCreateOrderSftp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendCacheOperations.contains("CRO"))
      captureCreateOrderCache.expectedMessageCount(1);

    clearCacheTables();
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
      captureCreateOrderLangChain4jAgent.expectedMessageCount(1);
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
      captureCreateOrderLangChain4jEmbedding.expectedMessageCount(1);

    clearLangChain4jEmbeddingStore();
#end

  }

  protected void validateCreateOrderSuccessScenario(String fileName) throws Exception {

    String requestFile = CREATEORDER_BASE_PATH_INFRA + fileName.replace("createorder", "createpurchase");

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("CRO"))
      captureCreateOrderRest.assertIsSatisfied();

    wireMock.verify(postRequestedFor(urlEqualTo(purchaseRestApiUri))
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


#if($backendSoapOperations.contains("CRO"))
    captureCreateOrderSoap.assertIsSatisfied();
    wireMock.verify(postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("CRO"))
    captureCreateOrderGrpc.assertIsSatisfied();
    wireMock.verify(
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true))
    );
#end

#if($backendSqlOperations.contains("CRO"))

      captureCreateOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases()).hasSize(1);
    assertThat(querySqlPurchaseItems()).hasSize(10);
#end

#if($backendJpaOperations.contains("CRO"))

    captureCreateOrderJpa.assertIsSatisfied();

    var jpaResult = queryJpaPurchases();
    assertThat(jpaResult).hasSize(1);
    assertThat(((List<Purchase>) jpaResult).get(0).getItems()).hasSize(10);
#end

#if($backendAmqpOperations.contains("CRO"))
    captureCreateOrderAmqp.assertIsSatisfied();
    verifyCreateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("CRO"))
    captureCreateOrderJms.assertIsSatisfied();
    verifyCreateOrderJms.assertIsSatisfied();
#end
        
#if($backendKafkaOperations.contains("CRO"))
    captureCreateOrderKafka.assertIsSatisfied();
    verifyCreateOrderKafka.assertIsSatisfied();
#end


#if($backendFileOperations.contains("CRO"))
    captureCreateOrderFile.assertIsSatisfied();
    verifyCreateOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("CRO"))
      captureCreateOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.assertIsSatisfied();
    verifyCreateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.assertIsSatisfied();
    verifyCreateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.assertIsSatisfied();
    verifyCreateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(1);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(10);
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.assertIsSatisfied();

    String mongoDbPurchasesColValidate = "camelbee_purchases";
    assertThat(countMongodbCollection(mongoDbPurchasesColValidate)).isEqualTo(1);
    assertThat(countMongodbItems(mongoDbPurchasesColValidate)).isEqualTo(10);
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.assertIsSatisfied();

    String dynamoDbPurchasesTableValidate = "camelbee_purchases";
    assertThat(countDynamoDbTable(dynamoDbPurchasesTableValidate)).isEqualTo(1);
    assertThat(countAllDynamoDbEmbeddedItems(dynamoDbPurchasesTableValidate)).isEqualTo(10);
#end

#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.assertIsSatisfied();
    // Verify write-through: read the value straight out of the cache via its Camel component.
    ${package}.model.domain.Order cachedOrder =
        (${package}.model.domain.Order) captureCreateOrderCache.getReceivedExchanges().get(0).getIn().getBody();
    String cachedJson = getCachedPurchaseJson(cachedOrder.getId());
    assertThat(cachedJson).as("Cache should contain the purchase after write-through").isNotNull();
    assertThat(cachedJson).contains(cachedOrder.getId());
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    String agentReply = captureCreateOrderLangChain4jAgent.getReceivedExchanges().get(0).getIn().getHeader("agentReply", String.class);
#if($backendLangChain4jAgentDetails.contains("OPENAI") || $backendLangChain4jAgentDetails.contains("ANTHROPIC") || $backendLangChain4jAgentDetails.contains("MISTRALAI"))
    assertThat(agentReply).as("agent reply should be the WireMock-stubbed completion").isEqualTo(AGENT_STUB_REPLY);
#else
    assertThat(agentReply).as("agent reply from the local Ollama model").isNotBlank();
#end
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    // Verify the vector really landed: exact metadata-filtered search on the embedding store bean.
    // The route generates a fallback orderId when the incoming order has none — read the id it
    // actually used from the exchange property instead of the (possibly null) body id.
    String embeddedOrderId = captureCreateOrderLangChain4jEmbedding.getReceivedExchanges().get(0)
        .getProperty("langchain4jEmbeddingOrderId", String.class);
    assertThat(searchEmbeddingsByOrderId(embeddedOrderId))
        .as("Embedding store should contain a segment tagged with the orderId").isNotEmpty();
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.assertIsSatisfied();
    verifyCreateOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("CRO"))
    captureCreateOrderFtp.assertIsSatisfied();
    verifyCreateOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("CRO"))
    captureCreateOrderSftp.assertIsSatisfied();
    verifyCreateOrderSftp.assertIsSatisfied();
#end

  }


  protected void setupCreateOrderBadRequestFromTheInterfaceScenario(String fileName, int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    String requestFile = CREATEORDER_BASE_PATH_INFRA + fileName.replace("createorder", "createpurchase");

    captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("CRO"))
      captureCreateOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("CRO"))
      captureCreateOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("CRO"))
      captureCreateOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("CRO"))
      captureCreateOrderSql.expectedMessageCount(0);

    clearSqlTables();
#end

#if($backendJpaOperations.contains("CRO"))
      captureCreateOrderJpa.expectedMessageCount(0);

    clearJpaTables();
#end

#if($backendAmqpOperations.contains("CRO"))
    captureCreateOrderAmqp.expectedMessageCount(0);
    verifyCreateOrderAmqp.expectedMessageCount(0);
#end


#if($backendJmsOperations.contains("CRO"))
    captureCreateOrderJms.expectedMessageCount(0);
    verifyCreateOrderJms.expectedMessageCount(0);
#end

        
#if($backendKafkaOperations.contains("CRO"))
    captureCreateOrderKafka.expectedMessageCount(0);
    verifyCreateOrderKafka.expectedMessageCount(0);
#end



#if($backendFileOperations.contains("CRO"))
    captureCreateOrderFile.expectedMessageCount(0);
    verifyCreateOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("CRO"))
      captureCreateOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.expectedMessageCount(0);
    verifyCreateOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.expectedMessageCount(0);
    verifyCreateOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.expectedMessageCount(0);
    verifyCreateOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.expectedMessageCount(0);
    verifyCreateOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("CRO"))
    captureCreateOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("CRO"))
    captureCreateOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.expectedMessageCount(0);
#end

  }


  protected void validateBadRequestFromTheInterfaceScenario() throws Exception {
  /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("CRO"))
    captureCreateOrderRest.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end


#if($backendSoapOperations.contains("CRO"))
   captureCreateOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("CRO"))
    captureCreateOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase")));
#end

#if($backendSqlOperations.contains("CRO"))
      captureCreateOrderSql.assertIsSatisfied();
    assertThat(querySqlPurchases()).hasSize(0);
    assertThat(querySqlPurchaseItems()).hasSize(0);

#end

#if($backendJpaOperations.contains("CRO"))
      captureCreateOrderJpa.assertIsSatisfied();
    var jpaResult = queryJpaPurchases();
    assertThat(jpaResult).hasSize(0);

#end

#if($backendAmqpOperations.contains("CRO"))
    captureCreateOrderAmqp.assertIsSatisfied();
    verifyCreateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("CRO"))
    captureCreateOrderJms.assertIsSatisfied();
    verifyCreateOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("CRO"))
    captureCreateOrderKafka.assertIsSatisfied();
    verifyCreateOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("CRO"))
  captureCreateOrderFile.assertIsSatisfied();
    verifyCreateOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("CRO"))
    captureCreateOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.assertIsSatisfied();
    verifyCreateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.assertIsSatisfied();
    verifyCreateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.assertIsSatisfied();
    verifyCreateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.assertIsSatisfied();
    verifyCreateOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("CRO"))
    captureCreateOrderFtp.assertIsSatisfied();
    verifyCreateOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("CRO"))
    captureCreateOrderSftp.assertIsSatisfied();
    verifyCreateOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.assertIsSatisfied();
#end

  }


#if($interfaceSoapOperations.contains("CRO") || $interfaceSoapOperations.contains("CRB"))

  protected void setupCreateOrderBadRequestFromTheCxfInterfaceScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("CRO"))
      captureCreateOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("CRO"))
      captureCreateOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("CRO"))
      captureCreateOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("CRO"))
      captureCreateOrderSql.expectedMessageCount(0);

    clearSqlTables();
#end

#if($backendJpaOperations.contains("CRO"))
      captureCreateOrderJpa.expectedMessageCount(0);

    clearJpaTables();
#end

#if($backendAmqpOperations.contains("CRO"))
    captureCreateOrderAmqp.expectedMessageCount(0);
    verifyCreateOrderAmqp.expectedMessageCount(0);
#end

#if($backendJmsOperations.contains("CRO"))
    captureCreateOrderJms.expectedMessageCount(0);
    verifyCreateOrderJms.expectedMessageCount(0);
#end
        
#if($backendKafkaOperations.contains("CRO"))
    captureCreateOrderKafka.expectedMessageCount(0);
    verifyCreateOrderKafka.expectedMessageCount(0);
#end
        
#if($backendFileOperations.contains("CRO"))
    captureCreateOrderFile.expectedMessageCount(0);
    verifyCreateOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("CRO"))
    captureCreateOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.expectedMessageCount(0);
    verifyCreateOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.expectedMessageCount(0);
    verifyCreateOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.expectedMessageCount(0);
    verifyCreateOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.expectedMessageCount(0);
    verifyCreateOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("CRO"))
    captureCreateOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("CRO"))
    captureCreateOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }



  protected void validateBadRequestFromTheCxfInterfaceScenario() throws Exception {

  /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("CRO"))
      captureCreateOrderRest.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end

#if($backendSoapOperations.contains("CRO"))
      captureCreateOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("CRO"))
    captureCreateOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase")));
#end

#if($backendSqlOperations.contains("CRO"))
      captureCreateOrderSql.assertIsSatisfied();
    assertThat(querySqlPurchases()).hasSize(0);
    assertThat(querySqlPurchaseItems()).hasSize(0);

#end

#if($backendJpaOperations.contains("CRO"))
      captureCreateOrderJpa.assertIsSatisfied();
    var jpaResult = queryJpaPurchases();
    assertThat(jpaResult).hasSize(0);

#end

#if($backendAmqpOperations.contains("CRO"))
    captureCreateOrderAmqp.assertIsSatisfied();
    verifyCreateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("CRO"))
    captureCreateOrderJms.assertIsSatisfied();
    verifyCreateOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("CRO"))
    captureCreateOrderKafka.assertIsSatisfied();
    verifyCreateOrderKafka.assertIsSatisfied();
#end
        
#if($backendFileOperations.contains("CRO"))
    captureCreateOrderFile.assertIsSatisfied();
    verifyCreateOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("CRO"))
    captureCreateOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.assertIsSatisfied();
    verifyCreateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.assertIsSatisfied();
    verifyCreateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.assertIsSatisfied();
    verifyCreateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.assertIsSatisfied();
    verifyCreateOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("CRO"))
    captureCreateOrderFtp.assertIsSatisfied();
    verifyCreateOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("CRO"))
    captureCreateOrderSftp.assertIsSatisfied();
    verifyCreateOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }


#end

#if($backendRestOperations.contains("CRO"))

  protected void setupCreateOrderErrorFromTheRestBackendScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("CRO"))
      captureCreateOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("CRO"))
      captureCreateOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("CRO"))
      captureCreateOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("CRO"))
      captureCreateOrderSql.expectedMessageCount(0);

    clearSqlTables();
#end

#if($backendJpaOperations.contains("CRO"))
      captureCreateOrderJpa.expectedMessageCount(0);

    clearJpaTables();
#end

#if($backendAmqpOperations.contains("CRO"))
    captureCreateOrderAmqp.expectedMessageCount(0);
    verifyCreateOrderAmqp.expectedMessageCount(0);
#end

#if($backendJmsOperations.contains("CRO"))
    captureCreateOrderJms.expectedMessageCount(0);
    verifyCreateOrderJms.expectedMessageCount(0);
#end

#if($backendKafkaOperations.contains("CRO"))
    captureCreateOrderKafka.expectedMessageCount(0);
    verifyCreateOrderKafka.expectedMessageCount(0);
#end
        
#if($backendFileOperations.contains("CRO"))
    captureCreateOrderFile.expectedMessageCount(0);
    verifyCreateOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("CRO"))
    captureCreateOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.expectedMessageCount(0);
    verifyCreateOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.expectedMessageCount(0);
    verifyCreateOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.expectedMessageCount(0);
    verifyCreateOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.expectedMessageCount(0);
    verifyCreateOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("CRO"))
    captureCreateOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("CRO"))
    captureCreateOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }


  protected void validateErrorFromTheRestBackendScenario(String fileName, int interfaceRetryCount) throws Exception {

    String requestFile = CREATEORDER_BASE_PATH_INFRA + fileName.replace("createorder", "createpurchase");

   /*
    check if the captureError is satisfied.
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error.
   */
    captureError.assertIsSatisfied();


#if($backendRestOperations.contains("CRO"))
      captureCreateOrderRest.assertIsSatisfied();
     wireMock.verify(interfaceRetryCount, postRequestedFor(urlEqualTo(purchaseRestApiUri))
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

#if($backendSoapOperations.contains("CRO"))
    captureCreateOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("CRO"))
    captureCreateOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase")));
#end

#if($backendSqlOperations.contains("CRO"))
      captureCreateOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases()).hasSize(0);
    assertThat(querySqlPurchaseItems()).hasSize(0);
#end

#if($backendJpaOperations.contains("CRO"))
      captureCreateOrderJpa.assertIsSatisfied();

    var jpaResult = queryJpaPurchases();
    assertThat(jpaResult).hasSize(0);
#end

#if($backendAmqpOperations.contains("CRO"))
    captureCreateOrderAmqp.assertIsSatisfied();
    verifyCreateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("CRO"))
    captureCreateOrderJms.assertIsSatisfied();
    verifyCreateOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("CRO"))
    captureCreateOrderKafka.assertIsSatisfied();
    verifyCreateOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("CRO"))
    captureCreateOrderFile.assertIsSatisfied();
    verifyCreateOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("CRO"))
    captureCreateOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.assertIsSatisfied();
    verifyCreateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.assertIsSatisfied();
    verifyCreateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.assertIsSatisfied();
    verifyCreateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.assertIsSatisfied();
    verifyCreateOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("CRO"))
    captureCreateOrderFtp.assertIsSatisfied();
    verifyCreateOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("CRO"))
    captureCreateOrderSftp.assertIsSatisfied();
    verifyCreateOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }
#end


#if($backendSoapOperations.contains("CRO"))

  protected void setupCreateOrderSoapFaultFromTheSoapBackendScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("CRO"))
      captureCreateOrderRest.expectedMessageCount(interfaceRetryCount);
#end

#if($backendSoapOperations.contains("CRO"))
      captureCreateOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("CRO"))
      captureCreateOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("CRO"))
    clearSqlTables();
#end

#if($backendJpaOperations.contains("CRO"))
    clearJpaTables();
#end

#if($backendAmqpOperations.contains("CRO"))
    captureCreateOrderAmqp.expectedMessageCount(0);
    verifyCreateOrderAmqp.expectedMessageCount(0);
#end

#if($backendJmsOperations.contains("CRO"))
    captureCreateOrderJms.expectedMessageCount(0);
    verifyCreateOrderJms.expectedMessageCount(0);
#end
        
#if($backendKafkaOperations.contains("CRO"))
    captureCreateOrderKafka.expectedMessageCount(0);
    verifyCreateOrderKafka.expectedMessageCount(0);
#end

#if($backendFileOperations.contains("CRO"))
    captureCreateOrderFile.expectedMessageCount(0);
    verifyCreateOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("CRO"))
    captureCreateOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.expectedMessageCount(0);
    verifyCreateOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.expectedMessageCount(0);
    verifyCreateOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.expectedMessageCount(0);
    verifyCreateOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.expectedMessageCount(0);
    verifyCreateOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("CRO"))
    captureCreateOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("CRO"))
    captureCreateOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }

  protected void validateSoapFaultFromTheSoapBackendScenario(String fileName, int interfaceRetryCount) throws Exception {

    String requestFile = CREATEORDER_BASE_PATH_INFRA + fileName.replace("createorder", "createpurchase");

    /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("CRO"))
      captureCreateOrderRest.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, postRequestedFor(urlEqualTo(purchaseRestApiUri))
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

#if($backendSoapOperations.contains("CRO"))
    captureCreateOrderSoap.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("CRO"))
    captureCreateOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase")));
#end

#if($backendSqlOperations.contains("CRO"))
      captureCreateOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases()).hasSize(0);
    assertThat(querySqlPurchaseItems()).hasSize(0);
#end

#if($backendJpaOperations.contains("CRO"))
      captureCreateOrderJpa.assertIsSatisfied();

    var jpaResult = queryJpaPurchases();
    assertThat(jpaResult).hasSize(0);
#end

#if($backendAmqpOperations.contains("CRO"))
    captureCreateOrderAmqp.assertIsSatisfied();
    verifyCreateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("CRO"))
    captureCreateOrderJms.assertIsSatisfied();
    verifyCreateOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("CRO"))
    captureCreateOrderKafka.assertIsSatisfied();
    verifyCreateOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("CRO"))
    captureCreateOrderFile.assertIsSatisfied();
    verifyCreateOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("CRO"))
      captureCreateOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.assertIsSatisfied();
    verifyCreateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.assertIsSatisfied();
    verifyCreateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.assertIsSatisfied();
    verifyCreateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.assertIsSatisfied();
    verifyCreateOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("CRO"))
    captureCreateOrderFtp.assertIsSatisfied();
    verifyCreateOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("CRO"))
    captureCreateOrderSftp.assertIsSatisfied();
    verifyCreateOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }
#end


#if($backendGrpcOperations.contains("CRO"))

  protected void setupCreateOrderErrorFromTheGrpcBackendScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("CRO"))
      captureCreateOrderRest.expectedMessageCount(interfaceRetryCount);
#end

#if($backendSoapOperations.contains("CRO"))
      captureCreateOrderSoap.expectedMessageCount(interfaceRetryCount);
#end

#if($backendGrpcOperations.contains("CRO"))
      captureCreateOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("CRO"))
    clearSqlTables();
#end

#if($backendJpaOperations.contains("CRO"))
    clearJpaTables();
#end

#if($backendAmqpOperations.contains("CRO"))
    captureCreateOrderAmqp.expectedMessageCount(0);
    verifyCreateOrderAmqp.expectedMessageCount(0);
#end

#if($backendJmsOperations.contains("CRO"))
    captureCreateOrderJms.expectedMessageCount(0);
    verifyCreateOrderJms.expectedMessageCount(0);
#end

#if($backendKafkaOperations.contains("CRO"))
    captureCreateOrderKafka.expectedMessageCount(0);
    verifyCreateOrderKafka.expectedMessageCount(0);
#end

#if($backendFileOperations.contains("CRO"))
    captureCreateOrderFile.expectedMessageCount(0);
    verifyCreateOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("CRO"))
      captureCreateOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.expectedMessageCount(0);
    verifyCreateOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.expectedMessageCount(0);
    verifyCreateOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.expectedMessageCount(0);
    verifyCreateOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.expectedMessageCount(0);
    verifyCreateOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("CRO"))
    captureCreateOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("CRO"))
    captureCreateOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }

  protected void validateErrorFromTheGrpcBackendScenario(String fileName, int interfaceRetryCount) throws Exception {

    String requestFile = CREATEORDER_BASE_PATH_INFRA + fileName.replace("createorder", "createpurchase");

    /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("CRO"))
      captureCreateOrderRest.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, postRequestedFor(urlEqualTo(purchaseRestApiUri))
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

#if($backendSoapOperations.contains("CRO"))
      captureCreateOrderSoap.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("CRO"))
    captureCreateOrderGrpc.assertIsSatisfied();
    wireMock.verify(
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true))
    );
#end

#if($backendSqlOperations.contains("CRO"))
      captureCreateOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases()).hasSize(0);
    assertThat(querySqlPurchaseItems()).hasSize(0);
#end

#if($backendJpaOperations.contains("CRO"))
      captureCreateOrderJpa.assertIsSatisfied();

    var jpaResult = queryJpaPurchases();
    assertThat(jpaResult).hasSize(0);
#end

#if($backendAmqpOperations.contains("CRO"))
      captureCreateOrderAmqp.assertIsSatisfied();
    verifyCreateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("CRO"))
      captureCreateOrderJms.assertIsSatisfied();
    verifyCreateOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("CRO"))
      captureCreateOrderKafka.assertIsSatisfied();
    verifyCreateOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("CRO"))
      captureCreateOrderFile.assertIsSatisfied();
    verifyCreateOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("CRO"))
      captureCreateOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.assertIsSatisfied();
    verifyCreateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.assertIsSatisfied();
    verifyCreateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.assertIsSatisfied();
    verifyCreateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.assertIsSatisfied();
    verifyCreateOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("CRO"))
    captureCreateOrderFtp.assertIsSatisfied();
    verifyCreateOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("CRO"))
    captureCreateOrderSftp.assertIsSatisfied();
    verifyCreateOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }
#end


#if( $interfacesDetails.contains("OAUTH"))
  /**
   * A token that has every role, but with the signature of another token.
   */
  protected String tokenWithWrongSignature() {
    String token = obtainAccessToken(CLIENT_ID, CLIENT_SECRET);
    String otherToken = obtainAccessToken(CLIENT_ID_WITHOUT_ROLES, CLIENT_SECRET);
    return token.substring(0, token.lastIndexOf('.')) + otherToken.substring(otherToken.lastIndexOf('.'));
  }

  /**
   * Notices from now on whether an order reaches the central route, where orders are created.
   */
  protected NotifyBuilder watchCreatedOrders() {
    return new NotifyBuilder(camelContext).wereSentTo("direct:centralCreateOrder").whenDone(1).create();
  }

  /**
   * Checks that no order reached the central route, also not shortly after the answer.
   */
  protected void assertNoOrderCreated(NotifyBuilder createdOrders) {
    assertThat(createdOrders.matches(1, TimeUnit.SECONDS)).isFalse();
  }
#end
}
