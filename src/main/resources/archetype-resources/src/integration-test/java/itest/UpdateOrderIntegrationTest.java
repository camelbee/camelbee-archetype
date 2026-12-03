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

#if($backendJpaOperations.contains("UPO"))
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
#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendGrpcOperations.contains("UPO"))
import static com.github.tomakehurst.wiremock.client.WireMock.binaryEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.patchRequestedFor;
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
 * Integration test for REST interface UpdateOrder operation.
 */

public class UpdateOrderIntegrationTest extends IntegrationTest {

  protected static final String UPDATEORDER_BASE_PATH_API = BASE_PATH_API + "%s/updateorder/";
  protected static final String UPDATEORDER_BASE_PATH_INFRA = BASE_PATH_INFRA + "%s/updatepurchase/";

#if($backendRestOperations.contains("UPO"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{backend-purchase-rest-api.uri}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "backend-purchase-rest-api.uri")
#end
  protected String purchaseRestApiUri;

  @EndpointInject("mock:captureUpdateOrderRest")
  protected MockEndpoint captureUpdateOrderRest;
#end

#if($backendSoapOperations.contains("UPO"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{backend-purchase-soap-service.uri}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "backend-purchase-soap-service.uri")
#end
  protected String purchaseSoapApiUri;

  @EndpointInject("mock:captureUpdateOrderSoap")
  protected MockEndpoint captureUpdateOrderSoap;
#end

#if($backendGrpcOperations.contains("UPO"))
  @EndpointInject("mock:captureUpdateOrderGrpc")
  protected MockEndpoint captureUpdateOrderGrpc;
#end

#if($backendSqlOperations.contains("UPO"))
  @EndpointInject("mock:captureUpdateOrderSql")
  protected MockEndpoint captureUpdateOrderSql;
#end

#if($backendJpaOperations.contains("UPO"))
  @EndpointInject("mock:captureUpdateOrderJpa")
  protected MockEndpoint captureUpdateOrderJpa;
#end

#if($backendCassandraOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderCassandra")
  protected MockEndpoint verifyUpdateOrderCassandra;

  @EndpointInject("mock:captureUpdateOrderCassandra")
  protected MockEndpoint captureUpdateOrderCassandra;
#end

#if($backendMongoDbOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderMongoDb")
  protected MockEndpoint verifyUpdateOrderMongoDb;

  @EndpointInject("mock:captureUpdateOrderMongoDb")
  protected MockEndpoint captureUpdateOrderMongoDb;
#end

#if($backendAwsDynamoDbOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderAwsDynamoDb")
  protected MockEndpoint verifyUpdateOrderAwsDynamoDb;

  @EndpointInject("mock:captureUpdateOrderAwsDynamoDb")
  protected MockEndpoint captureUpdateOrderAwsDynamoDb;
#end

#if($backendAmqpOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderAmqp")
  protected MockEndpoint verifyUpdateOrderAmqp;

  @EndpointInject("mock:captureUpdateOrderAmqp")
  protected MockEndpoint captureUpdateOrderAmqp;
#end

#if($backendJmsOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderJms")
  protected MockEndpoint verifyUpdateOrderJms;

  @EndpointInject("mock:captureUpdateOrderJms")
  protected MockEndpoint captureUpdateOrderJms;
#end

#if($backendKafkaOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderKafka")
  protected MockEndpoint verifyUpdateOrderKafka;

  @EndpointInject("mock:captureUpdateOrderKafka")
  protected MockEndpoint captureUpdateOrderKafka;
#end

#if($backendMqttOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderMqtt")
  protected MockEndpoint verifyUpdateOrderMqtt;

  @EndpointInject("mock:captureUpdateOrderMqtt")
  protected MockEndpoint captureUpdateOrderMqtt;
#end

#if($backendRabbitMqOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderRabbitMq")
  protected MockEndpoint verifyUpdateOrderRabbitMq;

  @EndpointInject("mock:captureUpdateOrderRabbitMq")
  protected MockEndpoint captureUpdateOrderRabbitMq;
#end

#if($backendAwsSqsOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderAwsSqs")
  protected MockEndpoint verifyUpdateOrderAwsSqs;

  @EndpointInject("mock:captureUpdateOrderAwsSqs")
  protected MockEndpoint captureUpdateOrderAwsSqs;
#end

#if($backendWebsocketOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderWebSocket")
  protected MockEndpoint verifyUpdateOrderWebSocket;

  @EndpointInject("mock:captureUpdateOrderWebSocket")
  protected MockEndpoint captureUpdateOrderWebSocket;
#end

#if($backendAwsSnsOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderAwsSns")
  protected MockEndpoint verifyUpdateOrderAwsSns;

  @EndpointInject("mock:captureUpdateOrderAwsSns")
  protected MockEndpoint captureUpdateOrderAwsSns;
#end

#if($backendNettyOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderNetty")
  protected MockEndpoint verifyUpdateOrderNetty;

  @EndpointInject("mock:captureUpdateOrderNetty")
  protected MockEndpoint captureUpdateOrderNetty;
#end

#if($backendFileOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderFile")
  protected MockEndpoint verifyUpdateOrderFile;

  @EndpointInject("mock:captureUpdateOrderFile")
  protected MockEndpoint captureUpdateOrderFile;
#end

#if($backendFtpOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderFtp")
  protected MockEndpoint verifyUpdateOrderFtp;

  @EndpointInject("mock:captureUpdateOrderFtp")
  protected MockEndpoint captureUpdateOrderFtp;
#end

#if($backendSftpOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderSftp")
  protected MockEndpoint verifyUpdateOrderSftp;

  @EndpointInject("mock:captureUpdateOrderSftp")
  protected MockEndpoint captureUpdateOrderSftp;
#end

#if($backendAwsS3Operations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderAwsS3")
  protected MockEndpoint verifyUpdateOrderAwsS3;

  @EndpointInject("mock:captureUpdateOrderAwsS3")
  protected MockEndpoint captureUpdateOrderAwsS3;
#end

#if($backendCacheOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderCache")
  protected MockEndpoint verifyUpdateOrderCache;

  @EndpointInject("mock:captureUpdateOrderCache")
  protected MockEndpoint captureUpdateOrderCache;
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderLangChain4jEmbedding")
  protected MockEndpoint verifyUpdateOrderLangChain4jEmbedding;

  @EndpointInject("mock:captureUpdateOrderLangChain4jEmbedding")
  protected MockEndpoint captureUpdateOrderLangChain4jEmbedding;
#end

#if($backendSseOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderSse")
  protected MockEndpoint verifyUpdateOrderSse;

  @EndpointInject("mock:captureUpdateOrderSse")
  protected MockEndpoint captureUpdateOrderSse;
#end

#if($backendAwsLambdaOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderAwsLambda")
  protected MockEndpoint verifyUpdateOrderAwsLambda;

  @EndpointInject("mock:captureUpdateOrderAwsLambda")
  protected MockEndpoint captureUpdateOrderAwsLambda;
#end

#if($backendWhatsupOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderWhatsUp")
  protected MockEndpoint verifyUpdateOrderWhatsUp;

  @EndpointInject("mock:captureUpdateOrderWhatsUp")
  protected MockEndpoint captureUpdateOrderWhatsUp;
#end

#if($backendEmailOperations.contains("UPO"))
  @EndpointInject("mock:verifyUpdateOrderEmail")
  protected MockEndpoint verifyUpdateOrderEmail;

  @EndpointInject("mock:captureUpdateOrderEmail")
  protected MockEndpoint captureUpdateOrderEmail;
#end

#if($backendMockOperations.contains("UPO"))
  @EndpointInject("mock:captureUpdateOrderMock")
  protected MockEndpoint captureUpdateOrderMock;
#end

  private static boolean initialized = false;

  public void setup() throws Exception {
#set( $first = true )

    captureMockEndpoints = Arrays.asList(
        captureError,
        #if($backendRestOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderRest
#set( $first = false )
#end
#if($backendSoapOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderSoap
#set( $first = false )
#end
#if($backendGrpcOperations.contains("UPO"))
    #if( !$first ),
#end
        captureUpdateOrderGrpc
#set( $first = false )
#end
#if($backendSqlOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderSql
#set( $first = false )
#end
#if($backendJpaOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderJpa
#set( $first = false )
#end
#if($backendCassandraOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderCassandra
#set( $first = false )
#end
#if($backendMongoDbOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderMongoDb
#set( $first = false )
#end
#if($backendAwsDynamoDbOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderAwsDynamoDb
#set( $first = false )
#end
#if($backendAmqpOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderAmqp
#set( $first = false )
#end
#if($backendJmsOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderJms
#set( $first = false )
#end
#if($backendKafkaOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderKafka
#set( $first = false )
#end
#if($backendMqttOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderMqtt
#set( $first = false )
#end
#if($backendRabbitMqOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderRabbitMq
#set( $first = false )
#end
#if($backendAwsSqsOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderAwsSqs
#set( $first = false )
#end
#if($backendWebsocketOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderWebSocket
#set( $first = false )
#end
#if($backendAwsSnsOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderAwsSns
#set( $first = false )
#end
#if($backendNettyOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderNetty
#set( $first = false )
#end
#if($backendFileOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderFile
#set( $first = false )
#end
#if($backendFtpOperations.contains("UPO"))
    #if( !$first ),
#end
        captureUpdateOrderFtp
#set( $first = false )
#end
#if($backendSftpOperations.contains("UPO"))
    #if( !$first ),
#end
        captureUpdateOrderSftp
#set( $first = false )
#end
#if($backendAwsS3Operations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderAwsS3
#set( $first = false )
#end
#if($backendCacheOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderCache
#set( $first = false )
#end
#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    #if( !$first ),
#end
        captureUpdateOrderLangChain4jEmbedding
#set( $first = false )
#end
#if($backendSseOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderSse
#set( $first = false )
#end
#if($backendAwsLambdaOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderAwsLambda
#set( $first = false )
#end
#if($backendWhatsupOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderWhatsUp
#set( $first = false )
#end
#if($backendEmailOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderEmail
#set( $first = false )
#end
#if($backendMockOperations.contains("UPO"))
    #if( !$first ), 
#end
        captureUpdateOrderMock
#set( $first = false )
#end
);

#set( $first = true )

    verifyMockEndpoints = Arrays.asList(
        #if($backendCassandraOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderCassandra
#set( $first = false )
#end
#if($backendMongoDbOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderMongoDb
#set( $first = false )
#end
#if($backendAwsDynamoDbOperations.contains("UPO"))
#if( !$first ), 
#end
        verifyUpdateOrderAwsDynamoDb
    #set( $first = false )
#end
#if($backendAmqpOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderAmqp
#set( $first = false )
#end
#if($backendJmsOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderJms
#set( $first = false )
#end
#if($backendKafkaOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderKafka
#set( $first = false )
#end
#if($backendMqttOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderMqtt
    #set( $first = false )
#end
#if($backendRabbitMqOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderRabbitMq
#set( $first = false )
#end
#if($backendAwsSqsOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderAwsSqs
#set( $first = false )
#end
#if($backendWebsocketOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderWebSocket
#set( $first = false )
#end
#if($backendAwsSnsOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderAwsSns
#set( $first = false )
#end
#if($backendNettyOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderNetty
#set( $first = false )
#end
#if($backendFileOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderFile
#set( $first = false )
#end
#if($backendFtpOperations.contains("UPO"))
    #if( !$first ),
#end
        verifyUpdateOrderFtp
#set( $first = false )
#end
#if($backendSftpOperations.contains("UPO"))
    #if( !$first ),
#end
        verifyUpdateOrderSftp
#set( $first = false )
#end
#if($backendAwsS3Operations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderAwsS3
#set( $first = false )
#end
#if($backendCacheOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderCache
#set( $first = false )
#end
#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    #if( !$first ),
#end
        verifyUpdateOrderLangChain4jEmbedding
#set( $first = false )
#end
#if($backendSseOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderSse
#set( $first = false )
#end
#if($backendAwsLambdaOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderAwsLambda
#set( $first = false )
#end
#if($backendWhatsupOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderWhatsUp
#set( $first = false )
#end
#if($backendEmailOperations.contains("UPO"))
    #if( !$first ), 
#end
        verifyUpdateOrderEmail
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

#if($backendRestOperations.contains("UPO"))
      // add a new endpoint at the end of the rest route
      AdviceWith.adviceWith(camelContext, "updateOrderRestRoute",
          a -> a.weaveAddLast().to("mock:captureUpdateOrderRest"));
#end

#if($backendSoapOperations.contains("UPO"))
      // add a new endpoint at the end of the soap route
      AdviceWith.adviceWith(camelContext, "updateOrderSoapRoute",
          a -> a.weaveAddLast().to("mock:captureUpdateOrderSoap"));
#end

#if($backendGrpcOperations.contains("UPO"))
      // add a new endpoint at the end of the grpc route
      AdviceWith.adviceWith(camelContext, "updateOrderGrpcRoute",
          a -> a.weaveAddLast().to("mock:captureUpdateOrderGrpc"));
#end

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

#if($backendAmqpOperations.contains("UPO"))

    var routeAmqpSouthbound = new RouteDefinition();
    routeAmqpSouthbound.from("amqp:queue:{{${serviceName.toLowerCase()}.southbound-updateorder-queue}}?disableReplyTo=true"
#if($backendAmqpDetails.contains("JSON") || $backendAmqpDetails.contains("XML") )
      + "&jmsMessageType=Text&transacted=true&receiveTimeout=30000")
#elseif($backendAmqpDetails.contains("PROTO") || $backendAmqpDetails.contains("AVRO"))
        + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
#end
        .to("mock:verifyUpdateOrderAmqp");

    modelContext.addRouteDefinition(routeAmqpSouthbound);

    // add a new endpoint at the end of the amqp route
    AdviceWith.adviceWith(camelContext, "updateOrderAmqpRoute",
        a -> a.weaveAddLast().to("mock:captureUpdateOrderAmqp"));
#end


#if($backendJmsOperations.contains("UPO"))

    var routeJmsSouthbound = new RouteDefinition();
    routeJmsSouthbound.from("jms:queue:{{${serviceName.toLowerCase()}.southbound-updateorder-queue}}?disableReplyTo=true"
#if($backendJmsDetails.contains("JSON") || $backendJmsDetails.contains("XML") )
      + "&jmsMessageType=Text&transacted=true&receiveTimeout=30000")
#elseif($backendJmsDetails.contains("PROTO") || $backendJmsDetails.contains("AVRO"))
        + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
#end
        .to("mock:verifyUpdateOrderJms");

    modelContext.addRouteDefinition(routeJmsSouthbound);

    // add a new endpoint at the end of the jms route
    AdviceWith.adviceWith(camelContext, "updateOrderJmsRoute",
        a -> a.weaveAddLast().to("mock:captureUpdateOrderJms"));
#end

          
#if($backendKafkaOperations.contains("UPO"))

        var routeKafkaSouthbound = new RouteDefinition();
#if($backendKafkaDetails.contains("SCHEMAREGISTRY") && $backendKafkaDetails.contains("AVRO"))
      routeKafkaSouthbound.from("kafka:{{${serviceName.toLowerCase()}.southbound-updateorder-topic}}"
              + "?groupId=camelbeeinttest"
              + "&autoOffsetReset=earliest"
              + "&valueDeserializer=io.apicurio.registry.serde.avro.AvroKafkaDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.StringDeserializer"
              + "&additionalProperties.apicurio.registry.use-specific-avro-reader=true")
          .to("mock:verifyUpdateOrderKafka");
#elseif($backendKafkaDetails.contains("JSON") || $backendKafkaDetails.contains("XML"))
        routeKafkaSouthbound.from("kafka:{{${serviceName.toLowerCase()}.southbound-updateorder-topic}}"
            + "?groupId=camelbeeinttest"
            + "&autoOffsetReset=earliest")
          .to("mock:verifyUpdateOrderKafka");
#elseif($backendKafkaDetails.contains("PROTO") || $backendKafkaDetails.contains("AVRO"))
      routeKafkaSouthbound.from("kafka:{{${serviceName.toLowerCase()}.southbound-updateorder-topic}}"
          + "?groupId=camelbeeinttest"
          + "&autoOffsetReset=earliest"
          + "&valueDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer"
          + "&keyDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer")
          .to("mock:verifyUpdateOrderKafka");
#end

      modelContext.addRouteDefinition(routeKafkaSouthbound);

      // add a new endpoint at the end of the kafka route
      AdviceWith.adviceWith(camelContext, "updateOrderKafkaRoute",
          a -> a.weaveAddLast().to("mock:captureUpdateOrderKafka"));
#end

#if($backendMqttOperations.contains("UPO"))
      var routeMqttSouthbound = new RouteDefinition();
      routeMqttSouthbound.from("paho-mqtt5:{{${serviceName.toLowerCase()}.southbound-updateorder-topic}}?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=camelbee-updateorder-consumer-inttest")
          .to("mock:verifyUpdateOrderMqtt");
      modelContext.addRouteDefinition(routeMqttSouthbound);

      AdviceWith.adviceWith(camelContext, "updateOrderMqttRoute",
          a -> a.weaveAddLast().to("mock:captureUpdateOrderMqtt"));
#end

#if($backendRabbitMqOperations.contains("UPO"))
      var routeRabbitMqSouthbound = new RouteDefinition();
#if($backendRabbitMqDetails.contains("JSON"))
      routeRabbitMqSouthbound.from("spring-rabbitmq:${serviceName.toLowerCase()}-southbound?queues=${serviceName.toLowerCase()}-southbound-updateorder-queue-json&routingKey=${serviceName.toLowerCase()}.updateorder.json&autoDeclare=true")
#elseif($backendRabbitMqDetails.contains("XML"))
      routeRabbitMqSouthbound.from("spring-rabbitmq:${serviceName.toLowerCase()}-southbound?queues=${serviceName.toLowerCase()}-southbound-updateorder-queue-xml&routingKey=${serviceName.toLowerCase()}.updateorder.xml&autoDeclare=true")
#elseif($backendRabbitMqDetails.contains("PROTO"))
      routeRabbitMqSouthbound.from("spring-rabbitmq:${serviceName.toLowerCase()}-southbound?queues=${serviceName.toLowerCase()}-southbound-updateorder-queue-proto&routingKey=${serviceName.toLowerCase()}.updateorder.proto&autoDeclare=true")
#elseif($backendRabbitMqDetails.contains("AVRO"))
      routeRabbitMqSouthbound.from("spring-rabbitmq:${serviceName.toLowerCase()}-southbound?queues=${serviceName.toLowerCase()}-southbound-updateorder-queue-avro&routingKey=${serviceName.toLowerCase()}.updateorder.avro&autoDeclare=true")
#end
          .to("mock:verifyUpdateOrderRabbitMq");
      modelContext.addRouteDefinition(routeRabbitMqSouthbound);

      AdviceWith.adviceWith(camelContext, "updateOrderRabbitMqRoute",
          a -> a.weaveAddLast().to("mock:captureUpdateOrderRabbitMq"));
#end

#if($backendAwsSqsOperations.contains("UPO"))
      var routeAwsSqsSouthbound = new RouteDefinition();
#if($backendAwsSqsDetails.contains("JSON"))
      routeAwsSqsSouthbound.from("aws2-sqs://{{${serviceName.toLowerCase()}.southbound-updateorder-queue}}-json?deleteAfterRead=true")
#elseif($backendAwsSqsDetails.contains("XML"))
      routeAwsSqsSouthbound.from("aws2-sqs://{{${serviceName.toLowerCase()}.southbound-updateorder-queue}}-xml?deleteAfterRead=true")
#end
          .to("mock:verifyUpdateOrderAwsSqs");
      modelContext.addRouteDefinition(routeAwsSqsSouthbound);

      AdviceWith.adviceWith(camelContext, "updateOrderAwsSqsRoute",
          a -> a.weaveAddLast().to("mock:captureUpdateOrderAwsSqs"));
#end

#if($backendFileOperations.contains("UPO"))

    var routeFileSouthbound = new RouteDefinition();
#if($backendFileDetails.contains("JSON"))
      routeFileSouthbound.from("file://outputdir/purchase/updatepurchase/json?delete=true")
#elseif($backendFileDetails.contains("XML"))
    routeFileSouthbound.from("file://outputdir/purchase/updatepurchase/xml?delete=true")
#elseif($backendFileDetails.contains("PROTO"))
    routeFileSouthbound.from("file://outputdir/purchase/updatepurchase/proto?delete=true")
#elseif($backendFileDetails.contains("AVRO"))
    routeFileSouthbound.from("file://outputdir/purchase/updatepurchase/avro?delete=true")
#elseif($backendFileDetails.contains("CSVJ"))
    routeFileSouthbound.from("file://outputdir/purchase/updatepurchase/csv?delete=true")
#elseif($backendFileDetails.contains("CSVX"))
    routeFileSouthbound.from("file://outputdir/purchase/updatepurchase/csv?delete=true")
#elseif($backendFileDetails.contains("CSVP"))
    routeFileSouthbound.from("file://outputdir/purchase/updatepurchase/csv?delete=true")
#elseif($backendFileDetails.contains("CSVA"))
    routeFileSouthbound.from("file://outputdir/purchase/updatepurchase/csv?delete=true")
#end
        .to("mock:verifyUpdateOrderFile");

    modelContext.addRouteDefinition(routeFileSouthbound);

    // add a new endpoint at the end of the file route
    AdviceWith.adviceWith(camelContext, "updateOrderFileRoute",
        a -> a.weaveAddLast().to("mock:captureUpdateOrderFile"));
#end

#if($backendAwsS3Operations.contains("UPO"))
      var routeAwsS3Southbound = new RouteDefinition();
#if($backendAwsS3Details.contains("JSON"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/updatepurchase/json/&deleteAfterRead=true")
#elseif($backendAwsS3Details.contains("XML"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/updatepurchase/xml/&deleteAfterRead=true")
#elseif($backendAwsS3Details.contains("PROTO"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/updatepurchase/proto/&deleteAfterRead=true")
#elseif($backendAwsS3Details.contains("AVRO"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/updatepurchase/avro/&deleteAfterRead=true")
#elseif($backendAwsS3Details.contains("CSV"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/updatepurchase/csv/&deleteAfterRead=true")
#end
          .to("mock:verifyUpdateOrderAwsS3");
      modelContext.addRouteDefinition(routeAwsS3Southbound);

      AdviceWith.adviceWith(camelContext, "updateOrderAwsS3Route",
          a -> a.weaveAddLast().to("mock:captureUpdateOrderAwsS3"));
#end

#if($backendFtpOperations.contains("UPO"))
      var routeFtpSouthbound = new RouteDefinition();
#if($backendFtpDetails.contains("JSON"))
      routeFtpSouthbound.from("ftp://localhost:21/outputdir/purchase/updatepurchase/json?username=camelbee&password=camelbee&binary=true&passiveMode=true&delete=true")
#elseif($backendFtpDetails.contains("XML"))
      routeFtpSouthbound.from("ftp://localhost:21/outputdir/purchase/updatepurchase/xml?username=camelbee&password=camelbee&binary=true&passiveMode=true&delete=true")
#elseif($backendFtpDetails.contains("PROTO"))
      routeFtpSouthbound.from("ftp://localhost:21/outputdir/purchase/updatepurchase/proto?username=camelbee&password=camelbee&binary=true&passiveMode=true&delete=true")
#elseif($backendFtpDetails.contains("AVRO"))
      routeFtpSouthbound.from("ftp://localhost:21/outputdir/purchase/updatepurchase/avro?username=camelbee&password=camelbee&binary=true&passiveMode=true&delete=true")
#end
          .to("mock:verifyUpdateOrderFtp");
      modelContext.addRouteDefinition(routeFtpSouthbound);

      AdviceWith.adviceWith(camelContext, "updateOrderFtpRoute",
          a -> a.weaveAddLast().to("mock:captureUpdateOrderFtp"));
#end

#if($backendSftpOperations.contains("UPO"))
      var routeSftpSouthbound = new RouteDefinition();
#if($backendSftpDetails.contains("JSON"))
      routeSftpSouthbound.from("sftp://localhost:22/outputdir/purchase/updatepurchase/json?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no&delete=true")
#elseif($backendSftpDetails.contains("XML"))
      routeSftpSouthbound.from("sftp://localhost:22/outputdir/purchase/updatepurchase/xml?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no&delete=true")
#elseif($backendSftpDetails.contains("PROTO"))
      routeSftpSouthbound.from("sftp://localhost:22/outputdir/purchase/updatepurchase/proto?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no&delete=true")
#elseif($backendSftpDetails.contains("AVRO"))
      routeSftpSouthbound.from("sftp://localhost:22/outputdir/purchase/updatepurchase/avro?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no&delete=true")
#end
          .to("mock:verifyUpdateOrderSftp");
      modelContext.addRouteDefinition(routeSftpSouthbound);

      AdviceWith.adviceWith(camelContext, "updateOrderSftpRoute",
          a -> a.weaveAddLast().to("mock:captureUpdateOrderSftp"));
#end

#if($backendSqlOperations.contains("UPO"))

    // add a new endpoint at the end of the sql route
    AdviceWith.adviceWith(camelContext, "updateOrderSqlRoute",
        a -> a.weaveAddLast().to("mock:captureUpdateOrderSql"));

#end

#if($backendJpaOperations.contains("UPO"))

    // add a new endpoint at the end of the jpa route
    AdviceWith.adviceWith(camelContext, "updateOrderJpaRoute",
        a -> a.weaveAddLast().to("mock:captureUpdateOrderJpa"));

#end

#if($backendCassandraOperations.contains("UPO"))
        // add a new endpoint at the end of the cassandra route
        AdviceWith.adviceWith(camelContext, "updateOrderCassandraRoute",
            a -> a.weaveAddLast().to("mock:captureUpdateOrderCassandra"));
#end

#if($backendMongoDbOperations.contains("UPO"))
        // add a new endpoint at the end of the mongodb route
        AdviceWith.adviceWith(camelContext, "updateOrderMongoDbRoute",
            a -> a.weaveAddLast().to("mock:captureUpdateOrderMongoDb"));
#end

#if($backendAwsDynamoDbOperations.contains("UPO"))
        // add a new endpoint at the end of the dynamodb route
        AdviceWith.adviceWith(camelContext, "updateOrderAwsDynamoDbRoute",
            a -> a.weaveAddLast().to("mock:captureUpdateOrderAwsDynamoDb"));
#end

#if($backendCacheOperations.contains("UPO"))
        // add a new endpoint at the end of the cache route
        AdviceWith.adviceWith(camelContext, "updateOrderCacheRoute",
            a -> a.weaveAddLast().to("mock:captureUpdateOrderCache"));
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
        // add a new endpoint at the end of the langchain4j embedding route
        AdviceWith.adviceWith(camelContext, "updateOrderLangchain4jembeddingRoute",
            a -> a.weaveAddLast().to("mock:captureUpdateOrderLangChain4jEmbedding"));
#end

#if($backendMockOperations.contains("UPO"))

    // add a new endpoint at the end of the mock route
    AdviceWith.adviceWith(camelContext, "updateOrderMockRoute",
        a -> a.weaveAddLast().to("mock:captureUpdateOrderMock"));

#end

#if($backendAwsSnsOperations.contains("UPO"))
        // add a new endpoint at the end of the aws sns route
        AdviceWith.adviceWith(camelContext, "updateOrderAwsSnsRoute",
            a -> a.weaveAddLast().to("mock:captureUpdateOrderAwsSns"));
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

  protected void setupUpdateOrderSuccessScenario(String fileName) throws Exception {

    resetAllMockedEndpoints();

    String requestFile = UPDATEORDER_BASE_PATH_INFRA + fileName.replace("updateorder", "updatepurchase") ;

    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("UPO"))
      captureUpdateOrderRest.expectedMessageCount(1);
#end

#if($backendSoapOperations.contains("UPO"))
      captureUpdateOrderSoap.expectedMessageCount(1);
#end

#if($backendGrpcOperations.contains("UPO"))
      captureUpdateOrderGrpc.expectedMessageCount(1);
#end

#if($backendSqlOperations.contains("UPO"))
      captureUpdateOrderSql.expectedMessageCount(1);
#end

#if($backendJpaOperations.contains("UPO"))
      captureUpdateOrderJpa.expectedMessageCount(1);
#end

#if($backendAmqpOperations.contains("UPO"))
    captureUpdateOrderAmqp.expectedMessageCount(1);
#if($backendAmqpDetails.contains("JSON"))
      verifyUpdateOrderAmqp.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendAmqpDetails.contains("XML"))
    verifyUpdateOrderAmqp.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendAmqpDetails.contains("PROTO"))
    verifyUpdateOrderAmqp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendAmqpDetails.contains("AVRO"))
    verifyUpdateOrderAmqp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end

#end


#if($backendJmsOperations.contains("UPO"))
    captureUpdateOrderJms.expectedMessageCount(1);
#if($backendJmsDetails.contains("JSON"))
      verifyUpdateOrderJms.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendJmsDetails.contains("XML"))
    verifyUpdateOrderJms.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendJmsDetails.contains("PROTO"))
    verifyUpdateOrderJms.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendJmsDetails.contains("AVRO"))
    verifyUpdateOrderJms.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end
        
#if($backendKafkaOperations.contains("UPO"))
      captureUpdateOrderKafka.expectedMessageCount(1);
#if($backendKafkaDetails.contains("SCHEMAREGISTRY") && $backendKafkaDetails.contains("AVRO"))
      verifyUpdateOrderKafka.expectedBodiesReceived(readBodyForKafkaSchemaRegistry("avro",
          requestFile.formatted("avro") + ".avro", ${package}.model.infra.avro.Purchase.class));
#elseif($backendKafkaDetails.contains("JSON"))
      verifyUpdateOrderKafka.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendKafkaDetails.contains("XML"))
    verifyUpdateOrderKafka.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendKafkaDetails.contains("PROTO"))
    verifyUpdateOrderKafka.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendKafkaDetails.contains("AVRO"))
    verifyUpdateOrderKafka.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendFileOperations.contains("UPO"))
    captureUpdateOrderFile.expectedMessageCount(1);
#if($backendFileDetails.contains("JSON"))
      verifyUpdateOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendFileDetails.contains("XML"))
    verifyUpdateOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendFileDetails.contains("PROTO"))
    verifyUpdateOrderFile.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendFileDetails.contains("AVRO"))
    verifyUpdateOrderFile.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#elseif($backendFileDetails.contains("CSVJ"))
    verifyUpdateOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("csvj") + ".csv"));
#elseif($backendFileDetails.contains("CSVX"))
    verifyUpdateOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("csvx") + ".csv"));
#elseif($backendFileDetails.contains("CSVP"))
    verifyUpdateOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("csvp") + ".csv"));
#elseif($backendFileDetails.contains("CSVA"))
    verifyUpdateOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("csva") + ".csv"));
#end
#end

#if($backendMockOperations.contains("UPO"))
      captureUpdateOrderMock.expectedMessageCount(1);
#end

#if($backendAwsSnsOperations.contains("UPO"))
      captureUpdateOrderAwsSns.expectedMessageCount(1);
#end

#if($backendMqttOperations.contains("UPO"))
      captureUpdateOrderMqtt.expectedMessageCount(1);
#if($backendMqttDetails.contains("JSON"))
      verifyUpdateOrderMqtt.expectedBodiesReceived(readResourceBinary(requestFile.formatted("json") + ".json"));
#elseif($backendMqttDetails.contains("XML"))
      verifyUpdateOrderMqtt.expectedBodiesReceived(readResourceBinary(requestFile.formatted("xml") + ".xml"));
#elseif($backendMqttDetails.contains("PROTO"))
      verifyUpdateOrderMqtt.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendMqttDetails.contains("AVRO"))
      verifyUpdateOrderMqtt.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendRabbitMqOperations.contains("UPO"))
      captureUpdateOrderRabbitMq.expectedMessageCount(1);
#if($backendRabbitMqDetails.contains("JSON"))
      verifyUpdateOrderRabbitMq.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendRabbitMqDetails.contains("XML"))
      verifyUpdateOrderRabbitMq.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendRabbitMqDetails.contains("PROTO"))
      verifyUpdateOrderRabbitMq.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendRabbitMqDetails.contains("AVRO"))
      verifyUpdateOrderRabbitMq.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendAwsSqsOperations.contains("UPO"))
      captureUpdateOrderAwsSqs.expectedMessageCount(1);
#if($backendAwsSqsDetails.contains("JSON"))
      verifyUpdateOrderAwsSqs.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendAwsSqsDetails.contains("XML"))
      verifyUpdateOrderAwsSqs.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#end
#end

#if($backendCassandraOperations.contains("UPO"))
      captureUpdateOrderCassandra.expectedMessageCount(1);
#end

#if($backendMongoDbOperations.contains("UPO"))
      captureUpdateOrderMongoDb.expectedMessageCount(1);
#end

#if($backendAwsDynamoDbOperations.contains("UPO"))
      captureUpdateOrderAwsDynamoDb.expectedMessageCount(1);
#end

#if($backendAwsS3Operations.contains("UPO"))
      captureUpdateOrderAwsS3.expectedMessageCount(1);
#if($backendAwsS3Details.contains("JSON"))
      verifyUpdateOrderAwsS3.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendAwsS3Details.contains("XML"))
      verifyUpdateOrderAwsS3.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendAwsS3Details.contains("PROTO"))
      verifyUpdateOrderAwsS3.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendAwsS3Details.contains("AVRO"))
      verifyUpdateOrderAwsS3.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendFtpOperations.contains("UPO"))
      captureUpdateOrderFtp.expectedMessageCount(1);
#if($backendFtpDetails.contains("JSON"))
      verifyUpdateOrderFtp.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendFtpDetails.contains("XML"))
      verifyUpdateOrderFtp.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendFtpDetails.contains("PROTO"))
      verifyUpdateOrderFtp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendFtpDetails.contains("AVRO"))
      verifyUpdateOrderFtp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendSftpOperations.contains("UPO"))
      captureUpdateOrderSftp.expectedMessageCount(1);
#if($backendSftpDetails.contains("JSON"))
      verifyUpdateOrderSftp.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendSftpDetails.contains("XML"))
      verifyUpdateOrderSftp.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendSftpDetails.contains("PROTO"))
      verifyUpdateOrderSftp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendSftpDetails.contains("AVRO"))
      verifyUpdateOrderSftp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendCacheOperations.contains("UPO"))
      captureUpdateOrderCache.expectedMessageCount(1);

    clearCacheTables();
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
      captureUpdateOrderLangChain4jEmbedding.expectedMessageCount(1);

    clearLangChain4jEmbeddingStore();
#end
  }

  protected void validateUpdateOrderSuccessScenario(String fileName, String orderId) throws Exception {

    String requestFile = UPDATEORDER_BASE_PATH_INFRA + fileName.replace("updateorder", "updatepurchase");

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("UPO"))
    captureUpdateOrderRest.assertIsSatisfied();

    wireMock.verify(patchRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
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


#if($backendSoapOperations.contains("UPO"))
    captureUpdateOrderSoap.assertIsSatisfied();
    wireMock.verify(postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("UPO"))
    captureUpdateOrderGrpc.assertIsSatisfied();
    wireMock.verify(
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/UpdatePurchase"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true))
    );
#end

#if($backendSqlOperations.contains("UPO"))


      captureUpdateOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases("ID=%s".formatted(orderId))).hasSize(1);
    assertThat(querySqlPurchaseItems("PURCHASE_ID=%s".formatted(orderId))).hasSize(15);

#end

#if($backendJpaOperations.contains("UPO"))

      captureUpdateOrderJpa.assertIsSatisfied();

    var jpaResult = queryJpaPurchases("purchase.id=%s".formatted(orderId));
    assertThat(jpaResult).hasSize(1);
    assertThat(((List<Purchase>) jpaResult).get(0).getItems()).hasSize(15);
#end

#if($backendAmqpOperations.contains("UPO"))
      captureUpdateOrderAmqp.assertIsSatisfied();
    verifyUpdateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("UPO"))
      captureUpdateOrderJms.assertIsSatisfied();
    verifyUpdateOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("UPO"))
    captureUpdateOrderKafka.assertIsSatisfied();
    verifyUpdateOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("UPO"))
    captureUpdateOrderFile.assertIsSatisfied();
    verifyUpdateOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("UPO"))
    captureUpdateOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("UPO"))
    captureUpdateOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("UPO"))
    captureUpdateOrderMqtt.assertIsSatisfied();
    verifyUpdateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("UPO"))
    captureUpdateOrderRabbitMq.assertIsSatisfied();
    verifyUpdateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("UPO"))
    captureUpdateOrderAwsSqs.assertIsSatisfied();
    verifyUpdateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("UPO"))
    captureUpdateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraItemsByPurchase(orderId)).isEqualTo(17);
#end

#if($backendMongoDbOperations.contains("UPO"))
    captureUpdateOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbItemsForPurchase("camelbee_purchases", orderId)).isEqualTo(15);
#end

#if($backendAwsDynamoDbOperations.contains("UPO"))
    captureUpdateOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbEmbeddedItemsByPurchase("camelbee_purchases", orderId)).isEqualTo(12);
#end

#if($backendCacheOperations.contains("UPO"))
    captureUpdateOrderCache.assertIsSatisfied();
    // Verify write-through on UPDATE: cache should contain the updated purchase JSON.
    ${package}.model.domain.Order updatedCachedOrder =
        (${package}.model.domain.Order) captureUpdateOrderCache.getReceivedExchanges().get(0).getIn().getBody();
    String updatedCachedJson = getCachedPurchaseJson(updatedCachedOrder.getId());
    assertThat(updatedCachedJson).as("Cache should contain the purchase after UPO write-through").isNotNull();
    assertThat(updatedCachedJson).contains(updatedCachedOrder.getId());
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    captureUpdateOrderLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    // Verify the vector really landed: exact metadata-filtered search on the embedding store bean.
    ${package}.model.domain.Order reembeddedOrder =
        (${package}.model.domain.Order) captureUpdateOrderLangChain4jEmbedding.getReceivedExchanges().get(0).getIn().getBody();
    assertThat(searchEmbeddingsByOrderId(reembeddedOrder.getId()))
        .as("Embedding store should contain a segment tagged with the orderId").isNotEmpty();
#end

#if($backendAwsS3Operations.contains("UPO"))
    captureUpdateOrderAwsS3.assertIsSatisfied();
    verifyUpdateOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("UPO"))
    captureUpdateOrderFtp.assertIsSatisfied();
    verifyUpdateOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("UPO"))
    captureUpdateOrderSftp.assertIsSatisfied();
    verifyUpdateOrderSftp.assertIsSatisfied();
#end
  }


#if( $interfaces.contains("SOAP"))
  protected void setupUpdateOrderBadRequestFromTheCxfInterfaceScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("UPO"))
      captureUpdateOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("UPO"))
      captureUpdateOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("UPO"))
      captureUpdateOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("UPO"))
      captureUpdateOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("UPO"))
      captureUpdateOrderJpa.expectedMessageCount(0);
#end

#if($backendAmqpOperations.contains("UPO"))
    captureUpdateOrderAmqp.expectedMessageCount(0);
    verifyUpdateOrderAmqp.expectedMessageCount(0);
#end

#if($backendJmsOperations.contains("UPO"))
    captureUpdateOrderJms.expectedMessageCount(0);
    verifyUpdateOrderJms.expectedMessageCount(0);
#end

#if($backendKafkaOperations.contains("UPO"))
    captureUpdateOrderKafka.expectedMessageCount(0);
    verifyUpdateOrderKafka.expectedMessageCount(0);
#end
        
#if($backendFileOperations.contains("UPO"))
    captureUpdateOrderFile.expectedMessageCount(0);
    verifyUpdateOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("UPO"))
    captureUpdateOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("UPO"))
    captureUpdateOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("UPO"))
    captureUpdateOrderMqtt.expectedMessageCount(0);
    verifyUpdateOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("UPO"))
    captureUpdateOrderRabbitMq.expectedMessageCount(0);
    verifyUpdateOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("UPO"))
    captureUpdateOrderAwsSqs.expectedMessageCount(0);
    verifyUpdateOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("UPO"))
    captureUpdateOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("UPO"))
    captureUpdateOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("UPO"))
    captureUpdateOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("UPO"))
    captureUpdateOrderAwsS3.expectedMessageCount(0);
    verifyUpdateOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("UPO"))
    captureUpdateOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("UPO"))
    captureUpdateOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("UPO"))
    captureUpdateOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    captureUpdateOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }



  protected void validateBadRequestFromTheCxfInterfaceScenario(String fileName, String orderId) throws Exception {

    String requestFile = UPDATEORDER_BASE_PATH_INFRA + fileName.replace("updateorder", "updatepurchase");

  /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("UPO"))
      captureUpdateOrderRest.assertIsSatisfied();

    wireMock.verify(0, patchRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
        .withPathParam("id", equalTo(orderId)));
#end


#if($backendSoapOperations.contains("UPO"))
      captureUpdateOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("UPO"))
    captureUpdateOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/UpdatePurchase"))
    );
#end

#if($backendSqlOperations.contains("UPO"))

      captureUpdateOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases("ID=%s".formatted(orderId))).hasSize(1);
    assertThat(querySqlPurchaseItems("PURCHASE_ID=%s".formatted(orderId))).hasSize(5);

#end

#if($backendJpaOperations.contains("UPO"))

      captureUpdateOrderJpa.assertIsSatisfied();

    var jpaResult = queryJpaPurchases("purchase.id=%s".formatted(orderId));
    assertThat(jpaResult).hasSize(1);
    assertThat(((List<Purchase>) jpaResult).get(0).getItems()).hasSize(5);

#end

#if($backendAmqpOperations.contains("UPO"))
      captureUpdateOrderAmqp.assertIsSatisfied();
    verifyUpdateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("UPO"))
    captureUpdateOrderJms.assertIsSatisfied();
    verifyUpdateOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("UPO"))
    captureUpdateOrderKafka.assertIsSatisfied();
    verifyUpdateOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("UPO"))
    captureUpdateOrderFile.assertIsSatisfied();
    verifyUpdateOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("UPO"))
    captureUpdateOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("UPO"))
    captureUpdateOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("UPO"))
    captureUpdateOrderMqtt.assertIsSatisfied();
    verifyUpdateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("UPO"))
    captureUpdateOrderRabbitMq.assertIsSatisfied();
    verifyUpdateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("UPO"))
    captureUpdateOrderAwsSqs.assertIsSatisfied();
    verifyUpdateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("UPO"))
    captureUpdateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("UPO"))
    captureUpdateOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("UPO"))
    captureUpdateOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("UPO"))
    captureUpdateOrderAwsS3.assertIsSatisfied();
    verifyUpdateOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("UPO"))
    captureUpdateOrderFtp.assertIsSatisfied();
    verifyUpdateOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("UPO"))
    captureUpdateOrderSftp.assertIsSatisfied();
    verifyUpdateOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("UPO"))
    captureUpdateOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    captureUpdateOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }
#end





  protected void setupUpdateOrderBadRequestFromTheInterfaceScenario(String fileName, int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("UPO"))
      captureUpdateOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("UPO"))
      captureUpdateOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("UPO"))
      captureUpdateOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("UPO"))
      captureUpdateOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("UPO"))
      captureUpdateOrderJpa.expectedMessageCount(0);
#end

#if($backendAmqpOperations.contains("UPO"))
    captureUpdateOrderAmqp.expectedMessageCount(0);
    verifyUpdateOrderAmqp.expectedMessageCount(0);
#end

#if($backendJmsOperations.contains("UPO"))
    captureUpdateOrderJms.expectedMessageCount(0);
    verifyUpdateOrderJms.expectedMessageCount(0);
#end
        
#if($backendKafkaOperations.contains("UPO"))
    captureUpdateOrderKafka.expectedMessageCount(0);
    verifyUpdateOrderKafka.expectedMessageCount(0);
#end

#if($backendFileOperations.contains("UPO"))
    captureUpdateOrderFile.expectedMessageCount(0);
    verifyUpdateOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("UPO"))
    captureUpdateOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("UPO"))
    captureUpdateOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("UPO"))
    captureUpdateOrderMqtt.expectedMessageCount(0);
    verifyUpdateOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("UPO"))
    captureUpdateOrderRabbitMq.expectedMessageCount(0);
    verifyUpdateOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("UPO"))
    captureUpdateOrderAwsSqs.expectedMessageCount(0);
    verifyUpdateOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("UPO"))
    captureUpdateOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("UPO"))
    captureUpdateOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("UPO"))
    captureUpdateOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("UPO"))
    captureUpdateOrderAwsS3.expectedMessageCount(0);
    verifyUpdateOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("UPO"))
    captureUpdateOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("UPO"))
    captureUpdateOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("UPO"))
    captureUpdateOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    captureUpdateOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }



  protected void validateBadRequestFromTheInterfaceScenario(String fileName, String orderId) throws Exception {

    String requestFile = UPDATEORDER_BASE_PATH_INFRA + fileName.replace("updateorder", "updatepurchase");

  /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("UPO"))
    captureUpdateOrderRest.assertIsSatisfied();

    wireMock.verify(0, patchRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
        .withPathParam("id", equalTo(orderId)));
#end


#if($backendSoapOperations.contains("UPO"))
    captureUpdateOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("UPO"))
    captureUpdateOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/UpdatePurchase"))
    );
#end

#if($backendSqlOperations.contains("UPO"))

    captureUpdateOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases("ID=%s".formatted(orderId))).hasSize(1);
    assertThat(querySqlPurchaseItems("PURCHASE_ID=%s".formatted(orderId))).hasSize(5);

#end

#if($backendJpaOperations.contains("UPO"))

    captureUpdateOrderJpa.assertIsSatisfied();

    var jpaResult = queryJpaPurchases("purchase.id=%s".formatted(orderId));
    assertThat(jpaResult).hasSize(1);
    assertThat(((List<Purchase>) jpaResult).get(0).getItems()).hasSize(5);

#end

#if($backendAmqpOperations.contains("UPO"))
    captureUpdateOrderAmqp.assertIsSatisfied();
    verifyUpdateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("UPO"))
    captureUpdateOrderJms.assertIsSatisfied();
    verifyUpdateOrderJms.assertIsSatisfied();
#end
        
#if($backendKafkaOperations.contains("UPO"))
    captureUpdateOrderKafka.assertIsSatisfied();
    verifyUpdateOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("UPO"))
    captureUpdateOrderFile.assertIsSatisfied();
    verifyUpdateOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("UPO"))
    captureUpdateOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("UPO"))
    captureUpdateOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("UPO"))
    captureUpdateOrderMqtt.assertIsSatisfied();
    verifyUpdateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("UPO"))
    captureUpdateOrderRabbitMq.assertIsSatisfied();
    verifyUpdateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("UPO"))
    captureUpdateOrderAwsSqs.assertIsSatisfied();
    verifyUpdateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("UPO"))
    captureUpdateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("UPO"))
    captureUpdateOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("UPO"))
    captureUpdateOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("UPO"))
    captureUpdateOrderAwsS3.assertIsSatisfied();
    verifyUpdateOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("UPO"))
    captureUpdateOrderFtp.assertIsSatisfied();
    verifyUpdateOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("UPO"))
    captureUpdateOrderSftp.assertIsSatisfied();
    verifyUpdateOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("UPO"))
    captureUpdateOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    captureUpdateOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }

#if($backendRestOperations.contains("UPO"))
  protected void setupUpdateOrderErrorFromTheRestBackendScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("UPO"))
      captureUpdateOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("UPO"))
      captureUpdateOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("UPO"))
      captureUpdateOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("UPO"))
      captureUpdateOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("UPO"))
      captureUpdateOrderJpa.expectedMessageCount(0);
#end

#if($backendAmqpOperations.contains("UPO"))
    captureUpdateOrderAmqp.expectedMessageCount(0);
    verifyUpdateOrderAmqp.expectedMessageCount(0);
#end

#if($backendJmsOperations.contains("UPO"))
    captureUpdateOrderJms.expectedMessageCount(0);
    verifyUpdateOrderJms.expectedMessageCount(0);
#end

#if($backendKafkaOperations.contains("UPO"))
    captureUpdateOrderKafka.expectedMessageCount(0);
    verifyUpdateOrderKafka.expectedMessageCount(0);
#end

#if($backendFileOperations.contains("UPO"))
    captureUpdateOrderFile.expectedMessageCount(0);
    verifyUpdateOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("UPO"))
    captureUpdateOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("UPO"))
    captureUpdateOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("UPO"))
    captureUpdateOrderMqtt.expectedMessageCount(0);
    verifyUpdateOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("UPO"))
    captureUpdateOrderRabbitMq.expectedMessageCount(0);
    verifyUpdateOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("UPO"))
    captureUpdateOrderAwsSqs.expectedMessageCount(0);
    verifyUpdateOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("UPO"))
    captureUpdateOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("UPO"))
    captureUpdateOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("UPO"))
    captureUpdateOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("UPO"))
    captureUpdateOrderAwsS3.expectedMessageCount(0);
    verifyUpdateOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("UPO"))
    captureUpdateOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("UPO"))
    captureUpdateOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("UPO"))
    captureUpdateOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    captureUpdateOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }

  protected void validateErrorFromTheRestBackendScenario(String fileName, String orderId, int interfaceRetryCount) throws Exception {

    String requestFile = UPDATEORDER_BASE_PATH_INFRA + fileName.replace("updateorder", "updatepurchase");

   /*
    check if the captureError is satisfied.
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error.
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("UPO"))
    captureUpdateOrderRest.assertIsSatisfied();

    wireMock.verify(interfaceRetryCount, patchRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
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


#if($backendSoapOperations.contains("UPO"))
    captureUpdateOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("UPO"))
    captureUpdateOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/UpdatePurchase"))
    );
#end


#if($backendSqlOperations.contains("UPO"))

      captureUpdateOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases("ID=%s".formatted(orderId))).hasSize(1);
    assertThat(querySqlPurchaseItems("PURCHASE_ID=%s".formatted(orderId))).hasSize(5);
#end

#if($backendJpaOperations.contains("UPO"))

      captureUpdateOrderJpa.assertIsSatisfied();

    var jpaResult = queryJpaPurchases("purchase.id=%s".formatted(orderId));
    assertThat(jpaResult).hasSize(1);
    assertThat(((List<Purchase>) jpaResult).get(0).getItems()).hasSize(5);
#end

#if($backendAmqpOperations.contains("UPO"))
    captureUpdateOrderAmqp.assertIsSatisfied();
    verifyUpdateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("UPO"))
    captureUpdateOrderJms.assertIsSatisfied();
    verifyUpdateOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("UPO"))
    captureUpdateOrderKafka.assertIsSatisfied();
    verifyUpdateOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("UPO"))
    captureUpdateOrderFile.assertIsSatisfied();
    verifyUpdateOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("UPO"))
    captureUpdateOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("UPO"))
    captureUpdateOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("UPO"))
    captureUpdateOrderMqtt.assertIsSatisfied();
    verifyUpdateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("UPO"))
    captureUpdateOrderRabbitMq.assertIsSatisfied();
    verifyUpdateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("UPO"))
    captureUpdateOrderAwsSqs.assertIsSatisfied();
    verifyUpdateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("UPO"))
    captureUpdateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("UPO"))
    captureUpdateOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("UPO"))
    captureUpdateOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("UPO"))
    captureUpdateOrderAwsS3.assertIsSatisfied();
    verifyUpdateOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("UPO"))
    captureUpdateOrderFtp.assertIsSatisfied();
    verifyUpdateOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("UPO"))
    captureUpdateOrderSftp.assertIsSatisfied();
    verifyUpdateOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("UPO"))
    captureUpdateOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    captureUpdateOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }
#end


#if($backendSoapOperations.contains("UPO"))
  protected void setupUpdateOrderSoapFaultFromTheSoapBackendScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("UPO"))
      captureUpdateOrderRest.expectedMessageCount(interfaceRetryCount);
#end

#if($backendSoapOperations.contains("UPO"))
      captureUpdateOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("UPO"))
      captureUpdateOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("UPO"))
      captureUpdateOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("UPO"))
      captureUpdateOrderJpa.expectedMessageCount(0);
#end


#if($backendAmqpOperations.contains("UPO"))
    captureUpdateOrderAmqp.expectedMessageCount(0);
    verifyUpdateOrderAmqp.expectedMessageCount(0);
#end

#if($backendJmsOperations.contains("UPO"))
    captureUpdateOrderJms.expectedMessageCount(0);
    verifyUpdateOrderJms.expectedMessageCount(0);
#end

#if($backendKafkaOperations.contains("UPO"))
    captureUpdateOrderKafka.expectedMessageCount(0);
    verifyUpdateOrderKafka.expectedMessageCount(0);
#end
        
#if($backendFileOperations.contains("UPO"))
    captureUpdateOrderFile.expectedMessageCount(0);
    verifyUpdateOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("UPO"))
    captureUpdateOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("UPO"))
    captureUpdateOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("UPO"))
    captureUpdateOrderMqtt.expectedMessageCount(0);
    verifyUpdateOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("UPO"))
    captureUpdateOrderRabbitMq.expectedMessageCount(0);
    verifyUpdateOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("UPO"))
    captureUpdateOrderAwsSqs.expectedMessageCount(0);
    verifyUpdateOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("UPO"))
    captureUpdateOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("UPO"))
    captureUpdateOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("UPO"))
    captureUpdateOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("UPO"))
    captureUpdateOrderAwsS3.expectedMessageCount(0);
    verifyUpdateOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("UPO"))
    captureUpdateOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("UPO"))
    captureUpdateOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("UPO"))
    captureUpdateOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    captureUpdateOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }

  protected void validateSoapFaultFromTheSoapBackendScenario(String fileName, String orderId, int interfaceRetryCount) throws Exception {

    String requestFile = UPDATEORDER_BASE_PATH_INFRA + fileName.replace("updateorder", "updatepurchase");

    /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("UPO"))
    captureUpdateOrderRest.assertIsSatisfied();

    wireMock.verify(interfaceRetryCount, patchRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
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


#if($backendSoapOperations.contains("UPO"))
      captureUpdateOrderSoap.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("UPO"))
    captureUpdateOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/UpdatePurchase"))
    );
#end

#if($backendSqlOperations.contains("UPO"))

      captureUpdateOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases("ID=%s".formatted(orderId))).hasSize(1);
    assertThat(querySqlPurchaseItems("PURCHASE_ID=%s".formatted(orderId))).hasSize(5);
#end

#if($backendJpaOperations.contains("UPO"))
      captureUpdateOrderJpa.assertIsSatisfied();

    var jpaResult = queryJpaPurchases("purchase.id=%s".formatted(orderId));
    assertThat(jpaResult).hasSize(1);
    assertThat(((List<Purchase>) jpaResult).get(0).getItems()).hasSize(5);
#end

#if($backendAmqpOperations.contains("UPO"))
    captureUpdateOrderAmqp.assertIsSatisfied();
    verifyUpdateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("UPO"))
    captureUpdateOrderJms.assertIsSatisfied();
    verifyUpdateOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("UPO"))
    captureUpdateOrderKafka.assertIsSatisfied();
    verifyUpdateOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("UPO"))
    captureUpdateOrderFile.assertIsSatisfied();
    verifyUpdateOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("UPO"))
    captureUpdateOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("UPO"))
    captureUpdateOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("UPO"))
    captureUpdateOrderMqtt.assertIsSatisfied();
    verifyUpdateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("UPO"))
    captureUpdateOrderRabbitMq.assertIsSatisfied();
    verifyUpdateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("UPO"))
    captureUpdateOrderAwsSqs.assertIsSatisfied();
    verifyUpdateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("UPO"))
    captureUpdateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("UPO"))
    captureUpdateOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("UPO"))
    captureUpdateOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("UPO"))
    captureUpdateOrderAwsS3.assertIsSatisfied();
    verifyUpdateOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("UPO"))
    captureUpdateOrderFtp.assertIsSatisfied();
    verifyUpdateOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("UPO"))
    captureUpdateOrderSftp.assertIsSatisfied();
    verifyUpdateOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("UPO"))
    captureUpdateOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    captureUpdateOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }
#end


#if($backendGrpcOperations.contains("UPO"))
  protected void setupUpdateOrderErrorFromTheGrpcBackendScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("UPO"))
      captureUpdateOrderRest.expectedMessageCount(interfaceRetryCount);
#end

#if($backendSoapOperations.contains("UPO"))
      captureUpdateOrderSoap.expectedMessageCount(interfaceRetryCount);
#end

#if($backendGrpcOperations.contains("UPO"))
      captureUpdateOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("UPO"))
      captureUpdateOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("UPO"))
      captureUpdateOrderJpa.expectedMessageCount(0);
#end


#if($backendAmqpOperations.contains("UPO"))
    captureUpdateOrderAmqp.expectedMessageCount(0);
    verifyUpdateOrderAmqp.expectedMessageCount(0);
#end

#if($backendJmsOperations.contains("UPO"))
    captureUpdateOrderJms.expectedMessageCount(0);
    verifyUpdateOrderJms.expectedMessageCount(0);
#end

#if($backendKafkaOperations.contains("UPO"))
    captureUpdateOrderKafka.expectedMessageCount(0);
    verifyUpdateOrderKafka.expectedMessageCount(0);
#end

#if($backendFileOperations.contains("UPO"))
    captureUpdateOrderFile.expectedMessageCount(0);
    verifyUpdateOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("UPO"))
    captureUpdateOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("UPO"))
    captureUpdateOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("UPO"))
    captureUpdateOrderMqtt.expectedMessageCount(0);
    verifyUpdateOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("UPO"))
    captureUpdateOrderRabbitMq.expectedMessageCount(0);
    verifyUpdateOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("UPO"))
    captureUpdateOrderAwsSqs.expectedMessageCount(0);
    verifyUpdateOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("UPO"))
    captureUpdateOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("UPO"))
    captureUpdateOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("UPO"))
    captureUpdateOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("UPO"))
    captureUpdateOrderAwsS3.expectedMessageCount(0);
    verifyUpdateOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("UPO"))
    captureUpdateOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("UPO"))
    captureUpdateOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("UPO"))
    captureUpdateOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    captureUpdateOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }

  protected void validateErrorFromTheGrpcBackendScenario(String fileName, String orderId, int interfaceRetryCount) throws Exception {

    String requestFile = UPDATEORDER_BASE_PATH_INFRA + fileName.replace("updateorder", "updatepurchase");

    /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("UPO"))
      captureUpdateOrderRest.assertIsSatisfied();

    wireMock.verify(interfaceRetryCount, patchRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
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


#if($backendSoapOperations.contains("UPO"))
      captureUpdateOrderSoap.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("UPO"))
      captureUpdateOrderGrpc.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/UpdatePurchase"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true))
    );
#end

#if($backendSqlOperations.contains("UPO"))

      captureUpdateOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases("ID=%s".formatted(orderId))).hasSize(1);
    assertThat(querySqlPurchaseItems("PURCHASE_ID=%s".formatted(orderId))).hasSize(5);
#end

#if($backendJpaOperations.contains("UPO"))
      captureUpdateOrderJpa.assertIsSatisfied();

    var jpaResult = queryJpaPurchases("purchase.id=%s".formatted(orderId));
    assertThat(jpaResult).hasSize(1);
    assertThat(((List<Purchase>) jpaResult).get(0).getItems()).hasSize(5);
#end

#if($backendAmqpOperations.contains("UPO"))
    captureUpdateOrderAmqp.assertIsSatisfied();
    verifyUpdateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("UPO"))
    captureUpdateOrderJms.assertIsSatisfied();
    verifyUpdateOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("UPO"))
    captureUpdateOrderKafka.assertIsSatisfied();
    verifyUpdateOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("UPO"))
    captureUpdateOrderFile.assertIsSatisfied();
    verifyUpdateOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("UPO"))
    captureUpdateOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("UPO"))
    captureUpdateOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("UPO"))
    captureUpdateOrderMqtt.assertIsSatisfied();
    verifyUpdateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("UPO"))
    captureUpdateOrderRabbitMq.assertIsSatisfied();
    verifyUpdateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("UPO"))
    captureUpdateOrderAwsSqs.assertIsSatisfied();
    verifyUpdateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("UPO"))
    captureUpdateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("UPO"))
    captureUpdateOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("UPO"))
    captureUpdateOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("UPO"))
    captureUpdateOrderAwsS3.assertIsSatisfied();
    verifyUpdateOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("UPO"))
    captureUpdateOrderFtp.assertIsSatisfied();
    verifyUpdateOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("UPO"))
    captureUpdateOrderSftp.assertIsSatisfied();
    verifyUpdateOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("UPO"))
    captureUpdateOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    captureUpdateOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }
#end


}

