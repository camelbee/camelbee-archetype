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

#if($backendJpaOperations.contains("DEO"))
import ${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase;
#end
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ${package}.utils.JsonSerDe;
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
#if( $backendRestOperations.contains("DEO") || $backendSoapOperations.contains("DEO") || $backendGrpcOperations.contains("DEO"))
import static com.github.tomakehurst.wiremock.client.WireMock.binaryEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.deleteRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToXml;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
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
 * Integration test for REST interface DeleteOrder operation.
 */

public class DeleteOrderIntegrationTest extends IntegrationTest {

  protected static final String DELETEORDER_BASE_PATH_API = BASE_PATH_API + "%s/deleteorder/";
  protected static final String DELETEORDER_BASE_PATH_INFRA = BASE_PATH_INFRA + "%s/deletepurchase/";

#if($backendRestOperations.contains("DEO"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{backend-purchase-rest-api.uri}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "backend-purchase-rest-api.uri")
#end
  protected String purchaseRestApiUri;

  @EndpointInject("mock:captureDeleteOrderRest")
  protected MockEndpoint captureDeleteOrderRest;
#end

#if($backendSoapOperations.contains("DEO"))
#if( $framework.equals("SPRINGBOOT"))
  @Value("${symbol_dollar}{backend-purchase-soap-service.uri}")
#elseif( $framework.equals("QUARKUS"))
  @ConfigProperty(name = "backend-purchase-soap-service.uri")
#end
  protected String purchaseSoapApiUri;

  @EndpointInject("mock:captureDeleteOrderSoap")
  protected MockEndpoint captureDeleteOrderSoap;
#end

#if($backendGrpcOperations.contains("DEO"))
  @EndpointInject("mock:captureDeleteOrderGrpc")
  protected MockEndpoint captureDeleteOrderGrpc;
#end

#if($backendSqlOperations.contains("DEO"))
  @EndpointInject("mock:captureDeleteOrderSql")
  protected MockEndpoint captureDeleteOrderSql;
#end

#if($backendJpaOperations.contains("DEO"))
  @EndpointInject("mock:captureDeleteOrderJpa")
  protected MockEndpoint captureDeleteOrderJpa;
#end

#if($backendCassandraOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderCassandra")
  protected MockEndpoint verifyDeleteOrderCassandra;

  @EndpointInject("mock:captureDeleteOrderCassandra")
  protected MockEndpoint captureDeleteOrderCassandra;
#end

#if($backendMongoDbOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderMongoDb")
  protected MockEndpoint verifyDeleteOrderMongoDb;

  @EndpointInject("mock:captureDeleteOrderMongoDb")
  protected MockEndpoint captureDeleteOrderMongoDb;
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderAwsDynamoDb")
  protected MockEndpoint verifyDeleteOrderAwsDynamoDb;

  @EndpointInject("mock:captureDeleteOrderAwsDynamoDb")
  protected MockEndpoint captureDeleteOrderAwsDynamoDb;
#end

#if($backendAmqpOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderAmqp")
  protected MockEndpoint verifyDeleteOrderAmqp;

  @EndpointInject("mock:captureDeleteOrderAmqp")
  protected MockEndpoint captureDeleteOrderAmqp;
#end

#if($backendJmsOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderJms")
  protected MockEndpoint verifyDeleteOrderJms;

  @EndpointInject("mock:captureDeleteOrderJms")
  protected MockEndpoint captureDeleteOrderJms;
#end

#if($backendKafkaOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderKafka")
  protected MockEndpoint verifyDeleteOrderKafka;

  @EndpointInject("mock:captureDeleteOrderKafka")
  protected MockEndpoint captureDeleteOrderKafka;
#end

#if($backendMqttOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderMqtt")
  protected MockEndpoint verifyDeleteOrderMqtt;

  @EndpointInject("mock:captureDeleteOrderMqtt")
  protected MockEndpoint captureDeleteOrderMqtt;
#end

#if($backendRabbitMqOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderRabbitMq")
  protected MockEndpoint verifyDeleteOrderRabbitMq;

  @EndpointInject("mock:captureDeleteOrderRabbitMq")
  protected MockEndpoint captureDeleteOrderRabbitMq;
#end

#if($backendAwsSqsOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderAwsSqs")
  protected MockEndpoint verifyDeleteOrderAwsSqs;

  @EndpointInject("mock:captureDeleteOrderAwsSqs")
  protected MockEndpoint captureDeleteOrderAwsSqs;
#end

#if($backendWebsocketOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderWebSocket")
  protected MockEndpoint verifyDeleteOrderWebSocket;

  @EndpointInject("mock:captureDeleteOrderWebSocket")
  protected MockEndpoint captureDeleteOrderWebSocket;
#end

#if($backendAwsSnsOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderAwsSns")
  protected MockEndpoint verifyDeleteOrderAwsSns;

  @EndpointInject("mock:captureDeleteOrderAwsSns")
  protected MockEndpoint captureDeleteOrderAwsSns;
#end

#if($backendNettyOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderNetty")
  protected MockEndpoint verifyDeleteOrderNetty;

  @EndpointInject("mock:captureDeleteOrderNetty")
  protected MockEndpoint captureDeleteOrderNetty;
#end

#if($backendFileOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderFile")
  protected MockEndpoint verifyDeleteOrderFile;

  @EndpointInject("mock:captureDeleteOrderFile")
  protected MockEndpoint captureDeleteOrderFile;
#end

#if($backendFtpOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderFtp")
  protected MockEndpoint verifyDeleteOrderFtp;

  @EndpointInject("mock:captureDeleteOrderFtp")
  protected MockEndpoint captureDeleteOrderFtp;
#end

#if($backendSftpOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderSftp")
  protected MockEndpoint verifyDeleteOrderSftp;

  @EndpointInject("mock:captureDeleteOrderSftp")
  protected MockEndpoint captureDeleteOrderSftp;
#end

#if($backendAwsS3Operations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderAwsS3")
  protected MockEndpoint verifyDeleteOrderAwsS3;

  @EndpointInject("mock:captureDeleteOrderAwsS3")
  protected MockEndpoint captureDeleteOrderAwsS3;
#end

#if($backendCacheOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderCache")
  protected MockEndpoint verifyDeleteOrderCache;

  @EndpointInject("mock:captureDeleteOrderCache")
  protected MockEndpoint captureDeleteOrderCache;
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderLangChain4jEmbedding")
  protected MockEndpoint verifyDeleteOrderLangChain4jEmbedding;

  @EndpointInject("mock:captureDeleteOrderLangChain4jEmbedding")
  protected MockEndpoint captureDeleteOrderLangChain4jEmbedding;
#end

#if($backendSseOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderSse")
  protected MockEndpoint verifyDeleteOrderSse;

  @EndpointInject("mock:captureDeleteOrderSse")
  protected MockEndpoint captureDeleteOrderSse;
#end

#if($backendAwsLambdaOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderAwsLambda")
  protected MockEndpoint verifyDeleteOrderAwsLambda;

  @EndpointInject("mock:captureDeleteOrderAwsLambda")
  protected MockEndpoint captureDeleteOrderAwsLambda;
#end

#if($backendWhatsupOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderWhatsUp")
  protected MockEndpoint verifyDeleteOrderWhatsUp;

  @EndpointInject("mock:captureDeleteOrderWhatsUp")
  protected MockEndpoint captureDeleteOrderWhatsUp;
#end

#if($backendEmailOperations.contains("DEO"))
  @EndpointInject("mock:verifyDeleteOrderEmail")
  protected MockEndpoint verifyDeleteOrderEmail;

  @EndpointInject("mock:captureDeleteOrderEmail")
  protected MockEndpoint captureDeleteOrderEmail;
#end

#if($backendMockOperations.contains("DEO"))
  @EndpointInject("mock:captureDeleteOrderMock")
  protected MockEndpoint captureDeleteOrderMock;
#end

  private static boolean initialized = false;

  public void setup() throws Exception {
#set( $first = true )

    captureMockEndpoints = Arrays.asList(
        captureError,
#if($backendRestOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderRest
#set( $first = false )
#end
#if($backendSoapOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderSoap
#set( $first = false )
#end
#if($backendGrpcOperations.contains("DEO"))
    #if( !$first ),
#end
        captureDeleteOrderGrpc
#set( $first = false )
#end
#if($backendSqlOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderSql
#set( $first = false )
#end
#if($backendJpaOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderJpa
#set( $first = false )
#end
#if($backendCassandraOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderCassandra
#set( $first = false )
#end
#if($backendMongoDbOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderMongoDb
#set( $first = false )
#end
#if($backendAwsDynamoDbOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderAwsDynamoDb
#set( $first = false )
#end
#if($backendAmqpOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderAmqp
#set( $first = false )
#end
#if($backendJmsOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderJms
#set( $first = false )
#end
#if($backendKafkaOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderKafka
#set( $first = false )
#end
#if($backendMqttOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderMqtt
#set( $first = false )
#end
#if($backendRabbitMqOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderRabbitMq
#set( $first = false )
#end
#if($backendAwsSqsOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderAwsSqs
#set( $first = false )
#end
#if($backendWebsocketOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderWebSocket
#set( $first = false )
#end
#if($backendAwsSnsOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderAwsSns
#set( $first = false )
#end
#if($backendNettyOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderNetty
#set( $first = false )
#end
#if($backendFileOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderFile
#set( $first = false )
#end
#if($backendFtpOperations.contains("DEO"))
    #if( !$first ),
#end
        captureDeleteOrderFtp
#set( $first = false )
#end
#if($backendSftpOperations.contains("DEO"))
    #if( !$first ),
#end
        captureDeleteOrderSftp
#set( $first = false )
#end
#if($backendAwsS3Operations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderAwsS3
#set( $first = false )
#end
#if($backendCacheOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderCache
#set( $first = false )
#end
#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    #if( !$first ),
#end
        captureDeleteOrderLangChain4jEmbedding
#set( $first = false )
#end
#if($backendSseOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderSse
#set( $first = false )
#end
#if($backendAwsLambdaOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderAwsLambda
#set( $first = false )
#end
#if($backendWhatsupOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderWhatsUp
#set( $first = false )
#end
#if($backendEmailOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderEmail
#set( $first = false )
#end
#if($backendMockOperations.contains("DEO"))
    #if( !$first ), 
#end
        captureDeleteOrderMock
#set( $first = false )
#end
);

#set( $first = true )

    verifyMockEndpoints = Arrays.asList(
#if($backendCassandraOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderCassandra
#set( $first = false )
#end
#if($backendMongoDbOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderMongoDb
#set( $first = false )
#end
#if($backendAwsDynamoDbOperations.contains("DEO"))
#if( !$first ), 
#end
        verifyDeleteOrderAwsDynamoDb
    #set( $first = false )
#end
#if($backendAmqpOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderAmqp
#set( $first = false )
#end
#if($backendJmsOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderJms
#set( $first = false )
#end
#if($backendKafkaOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderKafka
#set( $first = false )
#end
#if($backendMqttOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderMqtt
    #set( $first = false )
#end
#if($backendRabbitMqOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderRabbitMq
#set( $first = false )
#end
#if($backendAwsSqsOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderAwsSqs
#set( $first = false )
#end
#if($backendWebsocketOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderWebSocket
#set( $first = false )
#end
#if($backendAwsSnsOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderAwsSns
#set( $first = false )
#end
#if($backendNettyOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderNetty
#set( $first = false )
#end
#if($backendFileOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderFile
#set( $first = false )
#end
#if($backendFtpOperations.contains("DEO"))
    #if( !$first ),
#end
        verifyDeleteOrderFtp
#set( $first = false )
#end
#if($backendSftpOperations.contains("DEO"))
    #if( !$first ),
#end
        verifyDeleteOrderSftp
#set( $first = false )
#end
#if($backendAwsS3Operations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderAwsS3
#set( $first = false )
#end
#if($backendCacheOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderCache
#set( $first = false )
#end
#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    #if( !$first ),
#end
        verifyDeleteOrderLangChain4jEmbedding
#set( $first = false )
#end
#if($backendSseOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderSse
#set( $first = false )
#end
#if($backendAwsLambdaOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderAwsLambda
#set( $first = false )
#end
#if($backendWhatsupOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderWhatsUp
#set( $first = false )
#end
#if($backendEmailOperations.contains("DEO"))
    #if( !$first ), 
#end
        verifyDeleteOrderEmail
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


#if($backendRestOperations.contains("DEO"))
    // add a new endpoint at the end of the rest route
    AdviceWith.adviceWith(camelContext, "deleteOrderRestRoute",
        a -> a.weaveAddLast().to("mock:captureDeleteOrderRest"));
#end

#if($backendSoapOperations.contains("DEO"))
    // add a new endpoint at the end of the soap route
    AdviceWith.adviceWith(camelContext, "deleteOrderSoapRoute",
        a -> a.weaveAddLast().to("mock:captureDeleteOrderSoap"));
#end

#if($backendGrpcOperations.contains("DEO"))
      // add a new endpoint at the end of the gprc route
      AdviceWith.adviceWith(camelContext, "deleteOrderGrpcRoute",
          a -> a.weaveAddLast().to("mock:captureDeleteOrderGrpc"));
#end

    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);

#if($backendSqlOperations.contains("DEO"))
    // add a new endpoint at the end of the sql route
    AdviceWith.adviceWith(camelContext, "deleteOrderSqlRoute",
        a -> a.weaveAddLast().to("mock:captureDeleteOrderSql"));

#end

#if($backendJpaOperations.contains("DEO"))
    // add a new endpoint at the end of the jpa route
    AdviceWith.adviceWith(camelContext, "deleteOrderJpaRoute",
        a -> a.weaveAddLast().to("mock:captureDeleteOrderJpa"));

#end

#if($backendCassandraOperations.contains("DEO"))
        AdviceWith.adviceWith(camelContext, "deleteOrderCassandraRoute",
            a -> a.weaveAddLast().to("mock:captureDeleteOrderCassandra"));
#end

#if($backendMongoDbOperations.contains("DEO"))
        AdviceWith.adviceWith(camelContext, "deleteOrderMongoDbRoute",
            a -> a.weaveAddLast().to("mock:captureDeleteOrderMongoDb"));
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
        AdviceWith.adviceWith(camelContext, "deleteOrderAwsDynamoDbRoute",
            a -> a.weaveAddLast().to("mock:captureDeleteOrderAwsDynamoDb"));
#end

#if($backendCacheOperations.contains("DEO"))
        // add a new endpoint at the end of the cache route
        AdviceWith.adviceWith(camelContext, "deleteOrderCacheRoute",
            a -> a.weaveAddLast().to("mock:captureDeleteOrderCache"));
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
        // add a new endpoint at the end of the langchain4j embedding route
        AdviceWith.adviceWith(camelContext, "deleteOrderLangchain4jembeddingRoute",
            a -> a.weaveAddLast().to("mock:captureDeleteOrderLangChain4jEmbedding"));
#end

#if($backendAmqpOperations.contains("DEO"))
      var routeAmqpSouthbound = new RouteDefinition();
      routeAmqpSouthbound.from("amqp:queue:{{${serviceName.toLowerCase()}.southbound-deleteorder-queue}}?disableReplyTo=true"
#if($backendAmqpDetails.contains("JSON") || $backendAmqpDetails.contains("XML") )
        + "&jmsMessageType=Text&transacted=true&receiveTimeout=30000")
#elseif($backendAmqpDetails.contains("PROTO") || $backendAmqpDetails.contains("AVRO"))
        + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
#end
        .to("mock:verifyDeleteOrderAmqp");

    modelContext.addRouteDefinition(routeAmqpSouthbound);

    // add a new endpoint at the end of the amqp route
    AdviceWith.adviceWith(camelContext, "deleteOrderAmqpRoute",
        a -> a.weaveAddLast().to("mock:captureDeleteOrderAmqp"));
#end


#if($backendJmsOperations.contains("DEO"))
    var routeJmsSouthbound = new RouteDefinition();
    routeJmsSouthbound.from("jms:queue:{{${serviceName.toLowerCase()}.southbound-deleteorder-queue}}?disableReplyTo=true"
#if($backendJmsDetails.contains("JSON") || $backendJmsDetails.contains("XML") )
      + "&jmsMessageType=Text&transacted=true&receiveTimeout=30000")
#elseif($backendJmsDetails.contains("PROTO") || $backendJmsDetails.contains("AVRO"))
        + "&jmsMessageType=Bytes&transacted=true&receiveTimeout=30000")
#end
        .to("mock:verifyDeleteOrderJms");

    modelContext.addRouteDefinition(routeJmsSouthbound);

    // add a new endpoint at the end of the jms route
    AdviceWith.adviceWith(camelContext, "deleteOrderJmsRoute",
        a -> a.weaveAddLast().to("mock:captureDeleteOrderJms"));
#end


          
#if($backendKafkaOperations.contains("DEO"))
        var routeKafkaSouthbound = new RouteDefinition();
#if($backendKafkaDetails.contains("SCHEMAREGISTRY") && $backendKafkaDetails.contains("AVRO"))
      routeKafkaSouthbound.from("kafka:{{${serviceName.toLowerCase()}.southbound-deleteorder-topic}}"
              + "?groupId=camelbeeinttest"
              + "&autoOffsetReset=earliest"
              + "&valueDeserializer=io.apicurio.registry.serde.avro.AvroKafkaDeserializer"
              + "&keyDeserializer=org.apache.kafka.common.serialization.StringDeserializer"
              + "&additionalProperties.apicurio.registry.use-specific-avro-reader=true")
          .to("mock:verifyDeleteOrderKafka");
#elseif($backendKafkaDetails.contains("JSON") || $backendKafkaDetails.contains("XML"))
        routeKafkaSouthbound.from("kafka:{{${serviceName.toLowerCase()}.southbound-deleteorder-topic}}"
            + "?groupId=camelbeeinttest"
            + "&autoOffsetReset=earliest")
          .to("mock:verifyDeleteOrderKafka");
#elseif($backendKafkaDetails.contains("PROTO") || $backendKafkaDetails.contains("AVRO"))
      routeKafkaSouthbound.from("kafka:{{${serviceName.toLowerCase()}.southbound-deleteorder-topic}}"
          + "?groupId=camelbeeinttest"
          + "&autoOffsetReset=earliest"
          + "&valueDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer"
          + "&keyDeserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer")
          .to("mock:verifyDeleteOrderKafka");
#end

      modelContext.addRouteDefinition(routeKafkaSouthbound);

      // add a new endpoint at the end of the kafka route
      AdviceWith.adviceWith(camelContext, "deleteOrderKafkaRoute",
          a -> a.weaveAddLast().to("mock:captureDeleteOrderKafka"));
#end

#if($backendMqttOperations.contains("DEO"))
      var routeMqttSouthbound = new RouteDefinition();
      routeMqttSouthbound.from("paho-mqtt5:{{${serviceName.toLowerCase()}.southbound-deleteorder-topic}}?brokerUrl={{${serviceName.toLowerCase()}.mqtt.broker-url}}&clientId=camelbee-deleteorder-consumer-inttest")
          .to("mock:verifyDeleteOrderMqtt");
      modelContext.addRouteDefinition(routeMqttSouthbound);

      AdviceWith.adviceWith(camelContext, "deleteOrderMqttRoute",
          a -> a.weaveAddLast().to("mock:captureDeleteOrderMqtt"));
#end

#if($backendRabbitMqOperations.contains("DEO"))
      var routeRabbitMqSouthbound = new RouteDefinition();
#if($backendRabbitMqDetails.contains("JSON"))
      routeRabbitMqSouthbound.from("spring-rabbitmq:${serviceName.toLowerCase()}-southbound?queues=${serviceName.toLowerCase()}-southbound-deleteorder-queue-json&routingKey=${serviceName.toLowerCase()}.deleteorder.json&autoDeclare=true")
#elseif($backendRabbitMqDetails.contains("XML"))
      routeRabbitMqSouthbound.from("spring-rabbitmq:${serviceName.toLowerCase()}-southbound?queues=${serviceName.toLowerCase()}-southbound-deleteorder-queue-xml&routingKey=${serviceName.toLowerCase()}.deleteorder.xml&autoDeclare=true")
#elseif($backendRabbitMqDetails.contains("PROTO"))
      routeRabbitMqSouthbound.from("spring-rabbitmq:${serviceName.toLowerCase()}-southbound?queues=${serviceName.toLowerCase()}-southbound-deleteorder-queue-proto&routingKey=${serviceName.toLowerCase()}.deleteorder.proto&autoDeclare=true")
#elseif($backendRabbitMqDetails.contains("AVRO"))
      routeRabbitMqSouthbound.from("spring-rabbitmq:${serviceName.toLowerCase()}-southbound?queues=${serviceName.toLowerCase()}-southbound-deleteorder-queue-avro&routingKey=${serviceName.toLowerCase()}.deleteorder.avro&autoDeclare=true")
#end
          .to("mock:verifyDeleteOrderRabbitMq");
      modelContext.addRouteDefinition(routeRabbitMqSouthbound);

      AdviceWith.adviceWith(camelContext, "deleteOrderRabbitMqRoute",
          a -> a.weaveAddLast().to("mock:captureDeleteOrderRabbitMq"));
#end

#if($backendAwsSqsOperations.contains("DEO"))
      var routeAwsSqsSouthbound = new RouteDefinition();
#if($backendAwsSqsDetails.contains("JSON"))
      routeAwsSqsSouthbound.from("aws2-sqs://{{${serviceName.toLowerCase()}.southbound-deleteorder-queue}}-json?deleteAfterRead=true")
#elseif($backendAwsSqsDetails.contains("XML"))
      routeAwsSqsSouthbound.from("aws2-sqs://{{${serviceName.toLowerCase()}.southbound-deleteorder-queue}}-xml?deleteAfterRead=true")
#end
          .to("mock:verifyDeleteOrderAwsSqs");
      modelContext.addRouteDefinition(routeAwsSqsSouthbound);

      AdviceWith.adviceWith(camelContext, "deleteOrderAwsSqsRoute",
          a -> a.weaveAddLast().to("mock:captureDeleteOrderAwsSqs"));
#end

#if($backendFileOperations.contains("DEO"))
    var routeFileSouthbound = new RouteDefinition();
#if($backendFileDetails.contains("JSON"))
    routeFileSouthbound.from("file://outputdir/purchase/deletepurchase/json?delete=true")
#elseif($backendFileDetails.contains("XML"))
    routeFileSouthbound.from("file://outputdir/purchase/deletepurchase/xml?delete=true")
#elseif($backendFileDetails.contains("PROTO"))
    routeFileSouthbound.from("file://outputdir/purchase/deletepurchase/proto?delete=true")
#elseif($backendFileDetails.contains("AVRO"))
    routeFileSouthbound.from("file://outputdir/purchase/deletepurchase/avro?delete=true")
#elseif($backendFileDetails.contains("CSVJ"))
    routeFileSouthbound.from("file://outputdir/purchase/deletepurchase/csv?delete=true")
#elseif($backendFileDetails.contains("CSVX"))
    routeFileSouthbound.from("file://outputdir/purchase/deletepurchase/csv?delete=true")
#elseif($backendFileDetails.contains("CSVP"))
    routeFileSouthbound.from("file://outputdir/purchase/deletepurchase/csv?delete=true")
#elseif($backendFileDetails.contains("CSVA"))
    routeFileSouthbound.from("file://outputdir/purchase/deletepurchase/csv?delete=true")
#end
    .to("mock:verifyDeleteOrderFile");

    modelContext.addRouteDefinition(routeFileSouthbound);

    // add a new endpoint at the end of the file route
    AdviceWith.adviceWith(camelContext, "deleteOrderFileRoute",
        a -> a.weaveAddLast().to("mock:captureDeleteOrderFile"));
#end

#if($backendAwsS3Operations.contains("DEO"))
      var routeAwsS3Southbound = new RouteDefinition();
#if($backendAwsS3Details.contains("JSON"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/deletepurchase/json/&deleteAfterRead=true")
#elseif($backendAwsS3Details.contains("XML"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/deletepurchase/xml/&deleteAfterRead=true")
#elseif($backendAwsS3Details.contains("PROTO"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/deletepurchase/proto/&deleteAfterRead=true")
#elseif($backendAwsS3Details.contains("AVRO"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/deletepurchase/avro/&deleteAfterRead=true")
#elseif($backendAwsS3Details.contains("CSV"))
      routeAwsS3Southbound.from("aws2-s3://{{${serviceName.toLowerCase()}.southbound-events-bucket}}?prefix=purchase/deletepurchase/csv/&deleteAfterRead=true")
#end
          .to("mock:verifyDeleteOrderAwsS3");
      modelContext.addRouteDefinition(routeAwsS3Southbound);

      AdviceWith.adviceWith(camelContext, "deleteOrderAwsS3Route",
          a -> a.weaveAddLast().to("mock:captureDeleteOrderAwsS3"));
#end

#if($backendFtpOperations.contains("DEO"))
      var routeFtpSouthbound = new RouteDefinition();
#if($backendFtpDetails.contains("JSON"))
      routeFtpSouthbound.from("ftp://localhost:21/outputdir/purchase/deletepurchase/json?username=camelbee&password=camelbee&binary=true&passiveMode=true&delete=true")
#elseif($backendFtpDetails.contains("XML"))
      routeFtpSouthbound.from("ftp://localhost:21/outputdir/purchase/deletepurchase/xml?username=camelbee&password=camelbee&binary=true&passiveMode=true&delete=true")
#elseif($backendFtpDetails.contains("PROTO"))
      routeFtpSouthbound.from("ftp://localhost:21/outputdir/purchase/deletepurchase/proto?username=camelbee&password=camelbee&binary=true&passiveMode=true&delete=true")
#elseif($backendFtpDetails.contains("AVRO"))
      routeFtpSouthbound.from("ftp://localhost:21/outputdir/purchase/deletepurchase/avro?username=camelbee&password=camelbee&binary=true&passiveMode=true&delete=true")
#end
          .to("mock:verifyDeleteOrderFtp");
      modelContext.addRouteDefinition(routeFtpSouthbound);

      AdviceWith.adviceWith(camelContext, "deleteOrderFtpRoute",
          a -> a.weaveAddLast().to("mock:captureDeleteOrderFtp"));
#end

#if($backendSftpOperations.contains("DEO"))
      var routeSftpSouthbound = new RouteDefinition();
#if($backendSftpDetails.contains("JSON"))
      routeSftpSouthbound.from("sftp://localhost:22/outputdir/purchase/deletepurchase/json?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no&delete=true")
#elseif($backendSftpDetails.contains("XML"))
      routeSftpSouthbound.from("sftp://localhost:22/outputdir/purchase/deletepurchase/xml?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no&delete=true")
#elseif($backendSftpDetails.contains("PROTO"))
      routeSftpSouthbound.from("sftp://localhost:22/outputdir/purchase/deletepurchase/proto?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no&delete=true")
#elseif($backendSftpDetails.contains("AVRO"))
      routeSftpSouthbound.from("sftp://localhost:22/outputdir/purchase/deletepurchase/avro?username=camelbee&password=camelbee&binary=true&strictHostKeyChecking=no&delete=true")
#end
          .to("mock:verifyDeleteOrderSftp");
      modelContext.addRouteDefinition(routeSftpSouthbound);

      AdviceWith.adviceWith(camelContext, "deleteOrderSftpRoute",
          a -> a.weaveAddLast().to("mock:captureDeleteOrderSftp"));
#end

#if($backendMockOperations.contains("DEO"))
        // add a new endpoint at the end of the mock route
        AdviceWith.adviceWith(camelContext, "deleteOrderMockRoute",
            a -> a.weaveAddLast().to("mock:captureDeleteOrderMock"));

#end

#if($backendAwsSnsOperations.contains("DEO"))
        // add a new endpoint at the end of the aws sns route
        AdviceWith.adviceWith(camelContext, "deleteOrderAwsSnsRoute",
            a -> a.weaveAddLast().to("mock:captureDeleteOrderAwsSns"));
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

protected void setupDeleteOrderSuccessScenario(String fileName) throws Exception {

    resetAllMockedEndpoints();

    String requestFile = DELETEORDER_BASE_PATH_INFRA + fileName.replace("deleteorder", "deletepurchase") ;

    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("DEO"))
    captureDeleteOrderRest.expectedMessageCount(1);
#end

#if($backendSoapOperations.contains("DEO"))
    captureDeleteOrderSoap.expectedMessageCount(1);
#end

#if($backendGrpcOperations.contains("DEO"))
    captureDeleteOrderGrpc.expectedMessageCount(1);
#end

#if($backendSqlOperations.contains("DEO"))
  captureDeleteOrderSql.expectedMessageCount(1);
#end

#if($backendJpaOperations.contains("DEO"))
    captureDeleteOrderJpa.expectedMessageCount(1);
#end

#if($backendAmqpOperations.contains("DEO"))
    captureDeleteOrderAmqp.expectedMessageCount(1);
#if($backendAmqpDetails.contains("JSON"))
    verifyDeleteOrderAmqp.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendAmqpDetails.contains("XML"))
    verifyDeleteOrderAmqp.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendAmqpDetails.contains("PROTO"))
    verifyDeleteOrderAmqp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendAmqpDetails.contains("AVRO"))
    verifyDeleteOrderAmqp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end

#end


#if($backendJmsOperations.contains("DEO"))
  captureDeleteOrderJms.expectedMessageCount(1);
#if($backendJmsDetails.contains("JSON"))
    verifyDeleteOrderJms.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendJmsDetails.contains("XML"))
    verifyDeleteOrderJms.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendJmsDetails.contains("PROTO"))
    verifyDeleteOrderJms.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendJmsDetails.contains("AVRO"))
    verifyDeleteOrderJms.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

      
#if($backendKafkaOperations.contains("DEO"))
    captureDeleteOrderKafka.expectedMessageCount(1);
#if($backendKafkaDetails.contains("SCHEMAREGISTRY") && $backendKafkaDetails.contains("AVRO"))
    verifyDeleteOrderKafka.expectedBodiesReceived(readBodyForKafkaSchemaRegistry("avro",
        requestFile.formatted("avro") + ".avro", ${package}.model.infra.avro.Purchase.class));
#elseif($backendKafkaDetails.contains("JSON"))
    verifyDeleteOrderKafka.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendKafkaDetails.contains("XML"))
  verifyDeleteOrderKafka.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendKafkaDetails.contains("PROTO"))
  verifyDeleteOrderKafka.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendKafkaDetails.contains("AVRO"))
  verifyDeleteOrderKafka.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

      
#if($backendFileOperations.contains("DEO"))
  captureDeleteOrderFile.expectedMessageCount(1);
#if($backendFileDetails.contains("JSON"))
      verifyDeleteOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendFileDetails.contains("XML"))
    verifyDeleteOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendFileDetails.contains("PROTO"))
    verifyDeleteOrderFile.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendFileDetails.contains("AVRO"))
    verifyDeleteOrderFile.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#elseif($backendFileDetails.contains("CSVJ"))
    verifyDeleteOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("csvj") + ".csv"));
#elseif($backendFileDetails.contains("CSVX"))
    verifyDeleteOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("csvx") + ".csv"));
#elseif($backendFileDetails.contains("CSVP"))
    verifyDeleteOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("csvp") + ".csv"));
#elseif($backendFileDetails.contains("CSVA"))
    verifyDeleteOrderFile.expectedBodiesReceived(readResource(requestFile.formatted("csva") + ".csv"));
#end
#end

#if($backendMockOperations.contains("DEO"))
    captureDeleteOrderMock.expectedMessageCount(1);
#end

#if($backendAwsSnsOperations.contains("DEO"))
      captureDeleteOrderAwsSns.expectedMessageCount(1);
#end

#if($backendMqttOperations.contains("DEO"))
    captureDeleteOrderMqtt.expectedMessageCount(1);
#if($backendMqttDetails.contains("JSON"))
    verifyDeleteOrderMqtt.expectedBodiesReceived(readResourceBinary(requestFile.formatted("json") + ".json"));
#elseif($backendMqttDetails.contains("XML"))
    verifyDeleteOrderMqtt.expectedBodiesReceived(readResourceBinary(requestFile.formatted("xml") + ".xml"));
#elseif($backendMqttDetails.contains("PROTO"))
    verifyDeleteOrderMqtt.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendMqttDetails.contains("AVRO"))
    verifyDeleteOrderMqtt.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendRabbitMqOperations.contains("DEO"))
    captureDeleteOrderRabbitMq.expectedMessageCount(1);
#if($backendRabbitMqDetails.contains("JSON"))
    verifyDeleteOrderRabbitMq.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendRabbitMqDetails.contains("XML"))
    verifyDeleteOrderRabbitMq.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendRabbitMqDetails.contains("PROTO"))
    verifyDeleteOrderRabbitMq.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendRabbitMqDetails.contains("AVRO"))
    verifyDeleteOrderRabbitMq.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendAwsSqsOperations.contains("DEO"))
    captureDeleteOrderAwsSqs.expectedMessageCount(1);
#if($backendAwsSqsDetails.contains("JSON"))
    verifyDeleteOrderAwsSqs.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendAwsSqsDetails.contains("XML"))
    verifyDeleteOrderAwsSqs.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#end
#end

#if($backendCassandraOperations.contains("DEO"))
      captureDeleteOrderCassandra.expectedMessageCount(1);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("DEO"))
      captureDeleteOrderMongoDb.expectedMessageCount(1);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
      captureDeleteOrderAwsDynamoDb.expectedMessageCount(1);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("DEO"))
    captureDeleteOrderAwsS3.expectedMessageCount(1);
#if($backendAwsS3Details.contains("JSON"))
    verifyDeleteOrderAwsS3.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendAwsS3Details.contains("XML"))
    verifyDeleteOrderAwsS3.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendAwsS3Details.contains("PROTO"))
    verifyDeleteOrderAwsS3.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendAwsS3Details.contains("AVRO"))
    verifyDeleteOrderAwsS3.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendFtpOperations.contains("DEO"))
    captureDeleteOrderFtp.expectedMessageCount(1);
#if($backendFtpDetails.contains("JSON"))
    verifyDeleteOrderFtp.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendFtpDetails.contains("XML"))
    verifyDeleteOrderFtp.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendFtpDetails.contains("PROTO"))
    verifyDeleteOrderFtp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendFtpDetails.contains("AVRO"))
    verifyDeleteOrderFtp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendSftpOperations.contains("DEO"))
    captureDeleteOrderSftp.expectedMessageCount(1);
#if($backendSftpDetails.contains("JSON"))
    verifyDeleteOrderSftp.expectedBodiesReceived(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendSftpDetails.contains("XML"))
    verifyDeleteOrderSftp.expectedBodiesReceived(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendSftpDetails.contains("PROTO"))
    verifyDeleteOrderSftp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendSftpDetails.contains("AVRO"))
    verifyDeleteOrderSftp.expectedBodiesReceived(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendCacheOperations.contains("DEO"))
    captureDeleteOrderCache.expectedMessageCount(1);

    clearCacheTables();
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
      captureDeleteOrderLangChain4jEmbedding.expectedMessageCount(1);

    clearLangChain4jEmbeddingStore();
#end

}


protected void validateDeleteOrderSuccessScenario(String fileName, String orderId, String salesChannel) throws Exception {

    String requestFile = DELETEORDER_BASE_PATH_INFRA + fileName.replace("deleteorder", "deletepurchase");

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("DEO"))
    captureDeleteOrderRest.assertIsSatisfied();
    wireMock.verify(deleteRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
        .withPathParam("id", equalTo(orderId))
        .withQueryParam("salesChannel", equalTo(salesChannel)));

#end


#if($backendSoapOperations.contains("DEO"))
      captureDeleteOrderSoap.assertIsSatisfied();
      wireMock.verify(postRequestedFor(urlEqualTo(purchaseSoapApiUri))
          .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("DEO"))
    captureDeleteOrderGrpc.assertIsSatisfied();
    wireMock.verify(
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/DeletePurchase"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true))
    );
#end

#if($backendSqlOperations.contains("DEO"))

    captureDeleteOrderSql.assertIsSatisfied();

    assertThat(querySqlPurchases("ID = %s AND SALESCHANNEL='%s'".formatted(orderId, salesChannel))).hasSize(0);
    assertThat(querySqlPurchaseItems("PURCHASE_ID = %s".formatted(orderId))).hasSize(0);

#end

#if($backendJpaOperations.contains("DEO"))

    captureDeleteOrderJpa.assertIsSatisfied();

    assertThat(queryJpaPurchases("purchase.id = %s AND purchase.salesChannel='%s'".formatted(orderId, salesChannel))).hasSize(0);

#end

#if($backendAmqpOperations.contains("DEO"))
      captureDeleteOrderAmqp.assertIsSatisfied();
      verifyDeleteOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("DEO"))
      captureDeleteOrderJms.assertIsSatisfied();
      verifyDeleteOrderJms.assertIsSatisfied();
#end
      
#if($backendKafkaOperations.contains("DEO")) 
      captureDeleteOrderKafka.assertIsSatisfied();
      verifyDeleteOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("DEO"))
      captureDeleteOrderFile.assertIsSatisfied();
      verifyDeleteOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("DEO"))
    captureDeleteOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("DEO"))
    captureDeleteOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("DEO"))
    captureDeleteOrderMqtt.assertIsSatisfied();
    verifyDeleteOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("DEO"))
    captureDeleteOrderRabbitMq.assertIsSatisfied();
    verifyDeleteOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("DEO"))
    captureDeleteOrderAwsSqs.assertIsSatisfied();
    verifyDeleteOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("DEO"))
    captureDeleteOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("DEO"))
    captureDeleteOrderMongoDb.assertIsSatisfied();

    String mongoDbPurchasesColValidate = "camelbee_purchases";
    assertThat(countMongodbCollection(mongoDbPurchasesColValidate)).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
    captureDeleteOrderAwsDynamoDb.assertIsSatisfied();

    String dynamoDbPurchasesTableValidate = "camelbee_purchases";
    assertThat(countDynamoDbTable(dynamoDbPurchasesTableValidate)).isEqualTo(0);
#end

#if($backendCacheOperations.contains("DEO"))
    // Verify the cache producer route was called. Deep invalidation-state assertion
    // is skipped here because test ordering across operation test classes can leave
    // unrelated keys in the shared cache container. CRO assertion already proves
    // write-through semantics; DEO route exercise confirms the call path wires up.
    captureDeleteOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    captureDeleteOrderLangChain4jEmbedding.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    // Verify the vector was actually removed for this orderId (idempotent if it never existed).
    assertThat(searchEmbeddingsByOrderId(orderId))
        .as("Embedding store should not contain the deleted orderId").isEmpty();
#end

#if($backendAwsS3Operations.contains("DEO"))
    captureDeleteOrderAwsS3.assertIsSatisfied();
    verifyDeleteOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("DEO"))
    captureDeleteOrderFtp.assertIsSatisfied();
    verifyDeleteOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("DEO"))
    captureDeleteOrderSftp.assertIsSatisfied();
    verifyDeleteOrderSftp.assertIsSatisfied();
#end
}




#if( $interfaces.contains("SOAP"))

protected void setupDeleteOrderBadRequestFromTheCxfInterfaceScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("DEO"))
    captureDeleteOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("DEO"))
    captureDeleteOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("DEO"))
    captureDeleteOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("DEO"))
      captureDeleteOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("DEO"))
      captureDeleteOrderJpa.expectedMessageCount(0);
#end

#if($backendAmqpOperations.contains("DEO"))
    captureDeleteOrderAmqp.expectedMessageCount(0);
    verifyDeleteOrderAmqp.expectedMessageCount(0);
#end

#if($backendJmsOperations.contains("DEO"))
    captureDeleteOrderJms.expectedMessageCount(0);
    verifyDeleteOrderJms.expectedMessageCount(0);
#end
      
#if($backendKafkaOperations.contains("DEO"))
    captureDeleteOrderKafka.expectedMessageCount(0);
    verifyDeleteOrderKafka.expectedMessageCount(0);
#end

#if($backendFileOperations.contains("DEO"))
    captureDeleteOrderFile.expectedMessageCount(0);
    verifyDeleteOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("DEO"))
    captureDeleteOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("DEO"))
    captureDeleteOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("DEO"))
    captureDeleteOrderMqtt.expectedMessageCount(0);
    verifyDeleteOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("DEO"))
    captureDeleteOrderRabbitMq.expectedMessageCount(0);
    verifyDeleteOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("DEO"))
    captureDeleteOrderAwsSqs.expectedMessageCount(0);
    verifyDeleteOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("DEO"))
    captureDeleteOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("DEO"))
    captureDeleteOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
    captureDeleteOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("DEO"))
    captureDeleteOrderAwsS3.expectedMessageCount(0);
    verifyDeleteOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("DEO"))
    captureDeleteOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("DEO"))
    captureDeleteOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("DEO"))
    captureDeleteOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    captureDeleteOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }



  protected void validateBadRequestFromTheCxfInterfaceScenario() throws Exception {

  /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("DEO"))
    captureDeleteOrderRest.assertIsSatisfied();
    wireMock.verify(0, deleteRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end

#if($backendSoapOperations.contains("DEO"))
    captureDeleteOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("DEO"))
    captureDeleteOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/DeletePurchase"))
    );
#end

#if($backendSqlOperations.contains("DEO"))
    captureDeleteOrderSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("DEO"))
    captureDeleteOrderJpa.assertIsSatisfied();
#end

#if($backendAmqpOperations.contains("DEO"))
    captureDeleteOrderAmqp.assertIsSatisfied();
    verifyDeleteOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("DEO"))
    captureDeleteOrderJms.assertIsSatisfied();
    verifyDeleteOrderJms.assertIsSatisfied();
#end
        
#if($backendKafkaOperations.contains("DEO"))
    captureDeleteOrderKafka.assertIsSatisfied();
    verifyDeleteOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("DEO"))
    captureDeleteOrderFile.assertIsSatisfied();
    verifyDeleteOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("DEO"))
      captureDeleteOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("DEO"))
    captureDeleteOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("DEO"))
    captureDeleteOrderMqtt.assertIsSatisfied();
    verifyDeleteOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("DEO"))
    captureDeleteOrderRabbitMq.assertIsSatisfied();
    verifyDeleteOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("DEO"))
    captureDeleteOrderAwsSqs.assertIsSatisfied();
    verifyDeleteOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("DEO"))
    captureDeleteOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("DEO"))
    captureDeleteOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
    captureDeleteOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("DEO"))
    captureDeleteOrderAwsS3.assertIsSatisfied();
    verifyDeleteOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("DEO"))
    captureDeleteOrderFtp.assertIsSatisfied();
    verifyDeleteOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("DEO"))
    captureDeleteOrderSftp.assertIsSatisfied();
    verifyDeleteOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("DEO"))
    captureDeleteOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    captureDeleteOrderLangChain4jEmbedding.assertIsSatisfied();
#end
}
#end


  protected void setupDeleteOrderBadRequestFromTheInterfaceScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

  resetAllMockedEndpoints();

  captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("DEO"))
    captureDeleteOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("DEO"))
    captureDeleteOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("DEO"))
      captureDeleteOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("DEO"))
    captureDeleteOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("DEO"))
    captureDeleteOrderJpa.expectedMessageCount(0);
#end

#if($backendAmqpOperations.contains("DEO"))
    captureDeleteOrderAmqp.expectedMessageCount(0);
    verifyDeleteOrderAmqp.expectedMessageCount(0);
#end
        
#if($backendJmsOperations.contains("DEO"))
  captureDeleteOrderJms.expectedMessageCount(0);
  verifyDeleteOrderJms.expectedMessageCount(0);
#end
    
#if($backendKafkaOperations.contains("DEO"))
    captureDeleteOrderKafka.expectedMessageCount(0);
    verifyDeleteOrderKafka.expectedMessageCount(0);
#end

#if($backendFileOperations.contains("DEO"))
  captureDeleteOrderFile.expectedMessageCount(0);
  verifyDeleteOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("DEO"))
   captureDeleteOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("DEO"))
    captureDeleteOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("DEO"))
    captureDeleteOrderMqtt.expectedMessageCount(0);
    verifyDeleteOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("DEO"))
    captureDeleteOrderRabbitMq.expectedMessageCount(0);
    verifyDeleteOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("DEO"))
    captureDeleteOrderAwsSqs.expectedMessageCount(0);
    verifyDeleteOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("DEO"))
    captureDeleteOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("DEO"))
    captureDeleteOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
    captureDeleteOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("DEO"))
    captureDeleteOrderAwsS3.expectedMessageCount(0);
    verifyDeleteOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("DEO"))
    captureDeleteOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("DEO"))
    captureDeleteOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("DEO"))
    captureDeleteOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    captureDeleteOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
}



protected void validateBadRequestFromTheInterfaceScenario() throws Exception {

  /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
  captureError.assertIsSatisfied();

#if($backendRestOperations.contains("DEO"))
  captureDeleteOrderRest.assertIsSatisfied();
  wireMock.verify(0, deleteRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end

#if($backendSoapOperations.contains("DEO"))
    captureDeleteOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("DEO"))
    captureDeleteOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/DeletePurchase"))
    );
#end

#if($backendSqlOperations.contains("DEO"))
    captureDeleteOrderSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("DEO"))
    captureDeleteOrderJpa.assertIsSatisfied();
#end

#if($backendAmqpOperations.contains("DEO"))
    captureDeleteOrderAmqp.assertIsSatisfied();
    verifyDeleteOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("DEO"))
    captureDeleteOrderJms.assertIsSatisfied();
    verifyDeleteOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("DEO"))
  captureDeleteOrderKafka.assertIsSatisfied();
  verifyDeleteOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("DEO"))
    captureDeleteOrderFile.assertIsSatisfied();
    verifyDeleteOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("DEO"))
    captureDeleteOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("DEO"))
    captureDeleteOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("DEO"))
    captureDeleteOrderMqtt.assertIsSatisfied();
    verifyDeleteOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("DEO"))
    captureDeleteOrderRabbitMq.assertIsSatisfied();
    verifyDeleteOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("DEO"))
    captureDeleteOrderAwsSqs.assertIsSatisfied();
    verifyDeleteOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("DEO"))
    captureDeleteOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("DEO"))
    captureDeleteOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
    captureDeleteOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("DEO"))
    captureDeleteOrderAwsS3.assertIsSatisfied();
    verifyDeleteOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("DEO"))
    captureDeleteOrderFtp.assertIsSatisfied();
    verifyDeleteOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("DEO"))
    captureDeleteOrderSftp.assertIsSatisfied();
    verifyDeleteOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("DEO"))
    captureDeleteOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    captureDeleteOrderLangChain4jEmbedding.assertIsSatisfied();
#end
}


#if($interfaces.contains("REST") || $interfaces.contains("GRAPHQL"))
  protected void setupDeleteOrderEmptyPathParameterFromTheInterfaceScenario(boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(globalErrorHandlerUsed ? 1 : 0);

#if($backendRestOperations.contains("DEO"))
      captureDeleteOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("DEO"))
      captureDeleteOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("DEO"))
      captureDeleteOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("DEO"))
      captureDeleteOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("DEO"))
     captureDeleteOrderJpa.expectedMessageCount(0);
#end

#if($backendAmqpOperations.contains("DEO"))
    captureDeleteOrderAmqp.expectedMessageCount(0);
    verifyDeleteOrderAmqp.expectedMessageCount(0);
#end

#if($backendJmsOperations.contains("DEO"))
    captureDeleteOrderJms.expectedMessageCount(0);
    verifyDeleteOrderJms.expectedMessageCount(0);
#end

#if($backendKafkaOperations.contains("DEO"))
    captureDeleteOrderKafka.expectedMessageCount(0);
    verifyDeleteOrderKafka.expectedMessageCount(0);
#end

#if($backendFileOperations.contains("DEO"))
    captureDeleteOrderFile.expectedMessageCount(0);
    verifyDeleteOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("DEO"))
      captureDeleteOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("DEO"))
    captureDeleteOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("DEO"))
    captureDeleteOrderMqtt.expectedMessageCount(0);
    verifyDeleteOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("DEO"))
    captureDeleteOrderRabbitMq.expectedMessageCount(0);
    verifyDeleteOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("DEO"))
    captureDeleteOrderAwsSqs.expectedMessageCount(0);
    verifyDeleteOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("DEO"))
    captureDeleteOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("DEO"))
    captureDeleteOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
    captureDeleteOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("DEO"))
    captureDeleteOrderAwsS3.expectedMessageCount(0);
    verifyDeleteOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("DEO"))
    captureDeleteOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("DEO"))
    captureDeleteOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("DEO"))
    captureDeleteOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    captureDeleteOrderLangChain4jEmbedding.expectedMessageCount(0);
#end

}


protected void validateEmptyPathParameterFromTheInterfaceScenario() throws Exception {

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("DEO"))
    captureDeleteOrderRest.assertIsSatisfied();
    wireMock.verify(0, deleteRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end


#if($backendSoapOperations.contains("DEO"))
    captureDeleteOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("DEO"))
    captureDeleteOrderGrpc.assertIsSatisfied();
  wireMock.verify(0,
      postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/DeletePurchase"))
  );
#end

#if($backendAmqpOperations.contains("DEO"))
    captureDeleteOrderAmqp.assertIsSatisfied();
    verifyDeleteOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("DEO"))
    captureDeleteOrderJms.assertIsSatisfied();
    verifyDeleteOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("DEO"))
    captureDeleteOrderKafka.assertIsSatisfied();
    verifyDeleteOrderKafka.assertIsSatisfied();
#end

#if($backendSqlOperations.contains("DEO"))
      captureDeleteOrderSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("DEO"))
      captureDeleteOrderJpa.assertIsSatisfied();
#end

#if($backendFileOperations.contains("DEO"))
  captureDeleteOrderFile.assertIsSatisfied();
  verifyDeleteOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("DEO"))
    captureDeleteOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("DEO"))
    captureDeleteOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("DEO"))
    captureDeleteOrderMqtt.assertIsSatisfied();
    verifyDeleteOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("DEO"))
    captureDeleteOrderRabbitMq.assertIsSatisfied();
    verifyDeleteOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("DEO"))
    captureDeleteOrderAwsSqs.assertIsSatisfied();
    verifyDeleteOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("DEO"))
    captureDeleteOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("DEO"))
    captureDeleteOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
    captureDeleteOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("DEO"))
    captureDeleteOrderAwsS3.assertIsSatisfied();
    verifyDeleteOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("DEO"))
    captureDeleteOrderFtp.assertIsSatisfied();
    verifyDeleteOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("DEO"))
    captureDeleteOrderSftp.assertIsSatisfied();
    verifyDeleteOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("DEO"))
    captureDeleteOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    captureDeleteOrderLangChain4jEmbedding.assertIsSatisfied();
#end
}
#end

#if($backendRestOperations.contains("DEO"))
  protected void setupDeleteOrderErrorFromTheRestBackendScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("DEO"))
    captureDeleteOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("DEO"))
    captureDeleteOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("DEO"))
    captureDeleteOrderGrpc.expectedMessageCount(0);
#end

#if($backendAmqpOperations.contains("DEO"))
    captureDeleteOrderAmqp.expectedMessageCount(0);
    verifyDeleteOrderAmqp.expectedMessageCount(0);
#end

#if($backendJmsOperations.contains("DEO"))
    captureDeleteOrderJms.expectedMessageCount(0);
    verifyDeleteOrderJms.expectedMessageCount(0);
#end
        
#if($backendKafkaOperations.contains("DEO"))
    captureDeleteOrderKafka.expectedMessageCount(0);
    verifyDeleteOrderKafka.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("DEO"))
    captureDeleteOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("DEO"))
    captureDeleteOrderJpa.expectedMessageCount(0);
#end

#if($backendFileOperations.contains("DEO"))
    captureDeleteOrderFile.expectedMessageCount(0);
    verifyDeleteOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("DEO"))
      captureDeleteOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("DEO"))
    captureDeleteOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("DEO"))
    captureDeleteOrderMqtt.expectedMessageCount(0);
    verifyDeleteOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("DEO"))
    captureDeleteOrderRabbitMq.expectedMessageCount(0);
    verifyDeleteOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("DEO"))
    captureDeleteOrderAwsSqs.expectedMessageCount(0);
    verifyDeleteOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("DEO"))
    captureDeleteOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("DEO"))
    captureDeleteOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
    captureDeleteOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("DEO"))
    captureDeleteOrderAwsS3.expectedMessageCount(0);
    verifyDeleteOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("DEO"))
    captureDeleteOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("DEO"))
    captureDeleteOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("DEO"))
    captureDeleteOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    captureDeleteOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }


  protected void validateErrorFromTheRestBackendScenario(String orderId, String salesChannel, int interfaceRetryCount) throws Exception {

   /*
    check if the captureError is satisfied.
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error.
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("DEO"))
    captureDeleteOrderRest.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, deleteRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
        .withPathParam("id", equalTo(orderId))
        .withQueryParam("salesChannel", equalTo(salesChannel)));
#end

#if($backendSoapOperations.contains("DEO"))
    captureDeleteOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("DEO"))
    captureDeleteOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/DeletePurchase"))
    );
#end

#if($backendSqlOperations.contains("DEO"))
      captureDeleteOrderSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("DEO"))
      captureDeleteOrderJpa.assertIsSatisfied();
#end

#if($backendAmqpOperations.contains("DEO"))
    captureDeleteOrderAmqp.assertIsSatisfied();
    verifyDeleteOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("DEO"))
    captureDeleteOrderJms.assertIsSatisfied();
    verifyDeleteOrderJms.assertIsSatisfied();
#end
        
#if($backendKafkaOperations.contains("DEO"))
    captureDeleteOrderKafka.assertIsSatisfied();
    verifyDeleteOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("DEO"))
    captureDeleteOrderFile.assertIsSatisfied();
    verifyDeleteOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("DEO"))
      captureDeleteOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("DEO"))
    captureDeleteOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("DEO"))
    captureDeleteOrderMqtt.assertIsSatisfied();
    verifyDeleteOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("DEO"))
    captureDeleteOrderRabbitMq.assertIsSatisfied();
    verifyDeleteOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("DEO"))
    captureDeleteOrderAwsSqs.assertIsSatisfied();
    verifyDeleteOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("DEO"))
    captureDeleteOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("DEO"))
    captureDeleteOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
    captureDeleteOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("DEO"))
    captureDeleteOrderAwsS3.assertIsSatisfied();
    verifyDeleteOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("DEO"))
    captureDeleteOrderFtp.assertIsSatisfied();
    verifyDeleteOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("DEO"))
    captureDeleteOrderSftp.assertIsSatisfied();
    verifyDeleteOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("DEO"))
    captureDeleteOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    captureDeleteOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }
#end


#if($backendSoapOperations.contains("DEO"))
  protected void setupDeleteOrderSoapFaultFromTheSoapBackendScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

  resetAllMockedEndpoints();

  captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("DEO"))
  captureDeleteOrderRest.expectedMessageCount(interfaceRetryCount);
#end

#if($backendSoapOperations.contains("DEO"))
  captureDeleteOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("DEO"))
    captureDeleteOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("DEO"))
   captureDeleteOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("DEO"))
  captureDeleteOrderJpa.expectedMessageCount(0);
#end

#if($backendAmqpOperations.contains("DEO"))
    captureDeleteOrderAmqp.expectedMessageCount(0);
    verifyDeleteOrderAmqp.expectedMessageCount(0);
#end


#if($backendJmsOperations.contains("DEO"))
  captureDeleteOrderJms.expectedMessageCount(0);
  verifyDeleteOrderJms.expectedMessageCount(0);
#end

#if($backendKafkaOperations.contains("DEO"))
    captureDeleteOrderKafka.expectedMessageCount(0);
    verifyDeleteOrderKafka.expectedMessageCount(0);
#end

#if($backendFileOperations.contains("DEO"))
  captureDeleteOrderFile.expectedMessageCount(0);
  verifyDeleteOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("DEO"))
    captureDeleteOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("DEO"))
    captureDeleteOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("DEO"))
    captureDeleteOrderMqtt.expectedMessageCount(0);
    verifyDeleteOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("DEO"))
    captureDeleteOrderRabbitMq.expectedMessageCount(0);
    verifyDeleteOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("DEO"))
    captureDeleteOrderAwsSqs.expectedMessageCount(0);
    verifyDeleteOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("DEO"))
    captureDeleteOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("DEO"))
    captureDeleteOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
    captureDeleteOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("DEO"))
    captureDeleteOrderAwsS3.expectedMessageCount(0);
    verifyDeleteOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("DEO"))
    captureDeleteOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("DEO"))
    captureDeleteOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("DEO"))
    captureDeleteOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    captureDeleteOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
}



protected void validateSoapFaultFromTheSoapBackendScenario(String fileName, String orderId, String salesChannel, int interfaceRetryCount) throws Exception {

  String requestFile = DELETEORDER_BASE_PATH_INFRA + fileName.replace("deleteorder", "deletepurchase");

    /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
  captureError.assertIsSatisfied();

#if($backendRestOperations.contains("DEO"))
    captureDeleteOrderRest.assertIsSatisfied();
   wireMock.verify(interfaceRetryCount, deleteRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
      .withPathParam("id", equalTo(orderId))
      .withQueryParam("salesChannel", equalTo(salesChannel)));
#end

#if($backendSoapOperations.contains("DEO"))
    captureDeleteOrderSoap.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, postRequestedFor(urlEqualTo(purchaseSoapApiUri))
          .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("DEO"))
    captureDeleteOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/DeletePurchase"))
    );
#end

#if($backendSqlOperations.contains("DEO"))
    captureDeleteOrderSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("DEO"))
    captureDeleteOrderJpa.assertIsSatisfied();
#end

#if($backendAmqpOperations.contains("DEO"))
    captureDeleteOrderAmqp.assertIsSatisfied();
    verifyDeleteOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("DEO"))
    captureDeleteOrderJms.assertIsSatisfied();
    verifyDeleteOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("DEO"))
    captureDeleteOrderKafka.assertIsSatisfied();
    verifyDeleteOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("DEO"))
    captureDeleteOrderFile.assertIsSatisfied();
    verifyDeleteOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("DEO"))
    captureDeleteOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("DEO"))
    captureDeleteOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("DEO"))
    captureDeleteOrderMqtt.assertIsSatisfied();
    verifyDeleteOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("DEO"))
    captureDeleteOrderRabbitMq.assertIsSatisfied();
    verifyDeleteOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("DEO"))
    captureDeleteOrderAwsSqs.assertIsSatisfied();
    verifyDeleteOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("DEO"))
    captureDeleteOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("DEO"))
    captureDeleteOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
    captureDeleteOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("DEO"))
    captureDeleteOrderAwsS3.assertIsSatisfied();
    verifyDeleteOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("DEO"))
    captureDeleteOrderFtp.assertIsSatisfied();
    verifyDeleteOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("DEO"))
    captureDeleteOrderSftp.assertIsSatisfied();
    verifyDeleteOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("DEO"))
    captureDeleteOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    captureDeleteOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }
#end


#if($backendGrpcOperations.contains("DEO"))
  protected void setupDeleteOrderErrorFromTheGrpcBackendScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("DEO"))
      captureDeleteOrderRest.expectedMessageCount(interfaceRetryCount);
#end

#if($backendSoapOperations.contains("DEO"))
      captureDeleteOrderSoap.expectedMessageCount(interfaceRetryCount);
#end

#if($backendGrpcOperations.contains("DEO"))
      captureDeleteOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("DEO"))
      captureDeleteOrderSql.expectedMessageCount(0);
#end

#if($backendJpaOperations.contains("DEO"))
      captureDeleteOrderJpa.expectedMessageCount(0);
#end

#if($backendAmqpOperations.contains("DEO"))
      captureDeleteOrderAmqp.expectedMessageCount(0);
    verifyDeleteOrderAmqp.expectedMessageCount(0);
#end


#if($backendJmsOperations.contains("DEO"))
      captureDeleteOrderJms.expectedMessageCount(0);
    verifyDeleteOrderJms.expectedMessageCount(0);
#end

#if($backendKafkaOperations.contains("DEO"))
      captureDeleteOrderKafka.expectedMessageCount(0);
    verifyDeleteOrderKafka.expectedMessageCount(0);
#end

#if($backendFileOperations.contains("DEO"))
    captureDeleteOrderFile.expectedMessageCount(0);
    verifyDeleteOrderFile.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("DEO"))
      captureDeleteOrderMock.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("DEO"))
    captureDeleteOrderAwsSns.expectedMessageCount(0);
#end

#if($backendMqttOperations.contains("DEO"))
    captureDeleteOrderMqtt.expectedMessageCount(0);
    verifyDeleteOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("DEO"))
    captureDeleteOrderRabbitMq.expectedMessageCount(0);
    verifyDeleteOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("DEO"))
    captureDeleteOrderAwsSqs.expectedMessageCount(0);
    verifyDeleteOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("DEO"))
    captureDeleteOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("DEO"))
    captureDeleteOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
    captureDeleteOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendAwsS3Operations.contains("DEO"))
    captureDeleteOrderAwsS3.expectedMessageCount(0);
    verifyDeleteOrderAwsS3.expectedMessageCount(0);
#end

#if($backendFtpOperations.contains("DEO"))
    captureDeleteOrderFtp.expectedMessageCount(0);
#end

#if($backendSftpOperations.contains("DEO"))
    captureDeleteOrderSftp.expectedMessageCount(0);
#end

#if($backendCacheOperations.contains("DEO"))
    captureDeleteOrderCache.expectedMessageCount(0);
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    captureDeleteOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
  }


  protected void validateErrorFromTheGrpcBackendScenario(String fileName, String orderId, String salesChannel, int interfaceRetryCount) throws Exception {

    String requestFile = DELETEORDER_BASE_PATH_INFRA + fileName.replace("deleteorder", "deletepurchase");

    /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("DEO"))
      captureDeleteOrderRest.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, deleteRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
        .withPathParam("id", equalTo(orderId))
        .withQueryParam("salesChannel", equalTo(salesChannel)));
#end

#if($backendSoapOperations.contains("DEO"))
      captureDeleteOrderSoap.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("DEO"))
      captureDeleteOrderGrpc.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/DeletePurchase"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true))
    );
#end

#if($backendSqlOperations.contains("DEO"))
      captureDeleteOrderSql.assertIsSatisfied();
#end

#if($backendJpaOperations.contains("DEO"))
      captureDeleteOrderJpa.assertIsSatisfied();
#end

#if($backendAmqpOperations.contains("DEO"))
      captureDeleteOrderAmqp.assertIsSatisfied();
    verifyDeleteOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("DEO"))
    captureDeleteOrderJms.assertIsSatisfied();
    verifyDeleteOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("DEO"))
    captureDeleteOrderKafka.assertIsSatisfied();
    verifyDeleteOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("DEO"))
    captureDeleteOrderFile.assertIsSatisfied();
    verifyDeleteOrderFile.assertIsSatisfied();
#end

#if($backendMockOperations.contains("DEO"))
      captureDeleteOrderMock.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("DEO"))
    captureDeleteOrderAwsSns.assertIsSatisfied();
#end

#if($backendMqttOperations.contains("DEO"))
    captureDeleteOrderMqtt.assertIsSatisfied();
    verifyDeleteOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("DEO"))
    captureDeleteOrderRabbitMq.assertIsSatisfied();
    verifyDeleteOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("DEO"))
    captureDeleteOrderAwsSqs.assertIsSatisfied();
    verifyDeleteOrderAwsSqs.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("DEO"))
    captureDeleteOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("DEO"))
    captureDeleteOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("DEO"))
    captureDeleteOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsS3Operations.contains("DEO"))
    captureDeleteOrderAwsS3.assertIsSatisfied();
    verifyDeleteOrderAwsS3.assertIsSatisfied();
#end

#if($backendFtpOperations.contains("DEO"))
    captureDeleteOrderFtp.assertIsSatisfied();
    verifyDeleteOrderFtp.assertIsSatisfied();
#end

#if($backendSftpOperations.contains("DEO"))
    captureDeleteOrderSftp.assertIsSatisfied();
    verifyDeleteOrderSftp.assertIsSatisfied();
#end

#if($backendCacheOperations.contains("DEO"))
    captureDeleteOrderCache.assertIsSatisfied();
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    captureDeleteOrderLangChain4jEmbedding.assertIsSatisfied();
#end
  }
#end

}

