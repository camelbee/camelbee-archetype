#parse("/__dbvendor_variables.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest;

import static org.assertj.core.api.Assertions.assertThat;
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || ($backendLangChain4jAgentOperations.contains("CRO") && ($backendLangChain4jAgentDetails.contains("OPENAI") || $backendLangChain4jAgentDetails.contains("ANTHROPIC") || $backendLangChain4jAgentDetails.contains("MISTRALAI"))))
import static com.github.tomakehurst.wiremock.client.WireMock.binaryEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToXml;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import com.github.tomakehurst.wiremock.client.WireMock;
#end

import ${package}.utils.DataVerifier;
import ${package}.utils.DataSeeder;
import ${package}.utils.MessageVerifier;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

/**
 * Parent class for CreateOrder black-box tests.
 * Provides setup/validation scenarios for all interfaces.
 * Mirrors CreateOrderIntegrationTest but uses direct connections instead of Camel.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CreateOrderBlackBoxTest extends BlackBoxTest {

  protected static final String BASE_PATH_API = "/data/inttest/api/";
  protected static final String BASE_PATH_INFRA = "/data/inttest/infra/";
  protected static final String CREATEORDER_BASE_PATH_API = BASE_PATH_API + "%s/createorder/";
  protected static final String CREATEORDER_BASE_PATH_INFRA = BASE_PATH_INFRA + "%s/createpurchase/";

  protected DataVerifier dataVerifier = new DataVerifier();
  protected DataSeeder dataSeeder = new DataSeeder();
  protected MessageVerifier messageVerifier = new MessageVerifier();

  @AfterAll
  void closeConnections() {
    dataVerifier.close();
    dataSeeder.close();
    messageVerifier.close();
  }

#if($backendAmqpOperations.contains("CRO"))
  protected static final String AMQP_CREATEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-createorder-queue";
#end
#if($backendJmsOperations.contains("CRO"))
  protected static final String JMS_CREATEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-createorder-queue";
#end
#if($backendKafkaOperations.contains("CRO"))
  protected static final String KAFKA_CREATEORDER_TOPIC = "${serviceName.toLowerCase()}-southbound-createorder-topic";
#end
#if($backendMqttOperations.contains("CRO"))
  protected static final String MQTT_CREATEORDER_TOPIC = "${serviceName.toLowerCase()}-southbound-createorder-topic";
#end
#if($backendRabbitMqOperations.contains("CRO"))
  protected static final String RABBITMQ_EXCHANGE = "${serviceName.toLowerCase()}-southbound";
#if($backendRabbitMqDetails.contains("JSON"))
  protected static final String RABBITMQ_CREATEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-createorder-queue-json";
  protected static final String RABBITMQ_CREATEORDER_ROUTING_KEY = "${serviceName.toLowerCase()}.createorder.json";
#elseif($backendRabbitMqDetails.contains("XML"))
  protected static final String RABBITMQ_CREATEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-createorder-queue-xml";
  protected static final String RABBITMQ_CREATEORDER_ROUTING_KEY = "${serviceName.toLowerCase()}.createorder.xml";
#elseif($backendRabbitMqDetails.contains("PROTO"))
  protected static final String RABBITMQ_CREATEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-createorder-queue-proto";
  protected static final String RABBITMQ_CREATEORDER_ROUTING_KEY = "${serviceName.toLowerCase()}.createorder.proto";
#elseif($backendRabbitMqDetails.contains("AVRO"))
  protected static final String RABBITMQ_CREATEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-createorder-queue-avro";
  protected static final String RABBITMQ_CREATEORDER_ROUTING_KEY = "${serviceName.toLowerCase()}.createorder.avro";
#end
#end
#if($backendAwsSqsOperations.contains("CRO"))
#if($backendAwsSqsDetails.contains("JSON"))
  protected static final String SQS_CREATEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-createorder-queue-json";
#elseif($backendAwsSqsDetails.contains("XML"))
  protected static final String SQS_CREATEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-createorder-queue-xml";
#end
#end
#if($backendAwsS3Operations.contains("CRO"))
  protected static final String S3_BUCKET = "${serviceName.toLowerCase()}-southbound-events-bucket";
  protected static final String S3_CREATEORDER_PREFIX = "purchase/createpurchase/";
#end
#if($backendFileOperations.contains("CRO"))
  // Volume-mounted from Docker container: compose maps /workspace/app/outputdir → ./bbtest-file-output
  protected static final String FILE_CREATEORDER_OUTPUT_DIR = "src/black-box-test/resources/bbtest-file-output/purchase/createpurchase/";
#end
#if($backendFtpOperations.contains("CRO"))
  protected static final String FTP_CREATEORDER_OUTPUT_DIR = "outputdir/purchase/createpurchase/";
#end
#if($backendSftpOperations.contains("CRO"))
  protected static final String SFTP_CREATEORDER_OUTPUT_DIR = "outputdir/purchase/createpurchase/";
#end

#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || ($backendLangChain4jAgentOperations.contains("CRO") && ($backendLangChain4jAgentDetails.contains("OPENAI") || $backendLangChain4jAgentDetails.contains("ANTHROPIC") || $backendLangChain4jAgentDetails.contains("MISTRALAI"))))
  protected static WireMock wireMock;

  static {
    WireMock.configureFor("localhost", 8091);
    wireMock = new WireMock("localhost", 8091);
  }
#end

#if($backendLangChain4jAgentOperations.contains("CRO") && $backendLangChain4jAgentDetails.contains("OPENAI"))
  // The OpenAI chat-completions API is stubbed by the static WireMock mapping files under
  // src/integration-test/resources/docker/wiremock/mappings/langchain4jagent/ — loaded when the
  // container starts, they survive the request-journal resets bbtest scenarios perform. These
  // constants only anchor the wireMock.verify(...) assertions to the same URI the mappings serve.
  protected static final String OPENAI_CHAT_COMPLETIONS_URI = "/openai/v1/chat/completions";

  protected static final String AGENT_STUB_REPLY = "Order acknowledged.";
#end

#if($backendLangChain4jAgentOperations.contains("CRO") && $backendLangChain4jAgentDetails.contains("ANTHROPIC"))
  // The Anthropic messages API is stubbed by the static WireMock mapping files under
  // src/integration-test/resources/docker/wiremock/mappings/langchain4jagent/ — loaded when the
  // container starts, they survive the request-journal resets bbtest scenarios perform. These
  // constants only anchor the wireMock.verify(...) assertions to the same URI the mappings serve.
  protected static final String ANTHROPIC_MESSAGES_URI = "/anthropic/v1/messages";

  protected static final String AGENT_STUB_REPLY = "Order acknowledged.";
#end

#if($backendLangChain4jAgentOperations.contains("CRO") && $backendLangChain4jAgentDetails.contains("MISTRALAI"))
  // The Mistral AI chat-completions API is stubbed by the static WireMock mapping files under
  // src/integration-test/resources/docker/wiremock/mappings/langchain4jagent/ — loaded when the
  // container starts, they survive the request-journal resets bbtest scenarios perform. These
  // constants only anchor the wireMock.verify(...) assertions to the same URI the mappings serve.
  protected static final String MISTRALAI_CHAT_COMPLETIONS_URI = "/mistralai/v1/chat/completions";

  protected static final String AGENT_STUB_REPLY = "Order acknowledged.";
#end

#if($backendRestOperations.contains("CRO"))
  protected String purchaseRestApiUri = "/purchase-service-api/purchases";
#end
#if($backendSoapOperations.contains("CRO"))
  protected String purchaseSoapApiUri = "/purchase-service-soap";
#end

  /**
   * Resets test data and WireMock state before a create order test.
   */
  protected void setupCreateOrderSuccessScenario(String fileName) throws Exception {
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || ($backendLangChain4jAgentOperations.contains("CRO") && ($backendLangChain4jAgentDetails.contains("OPENAI") || $backendLangChain4jAgentDetails.contains("ANTHROPIC") || $backendLangChain4jAgentDetails.contains("MISTRALAI"))))
    wireMock.resetRequests();
#end

#if($backendSqlOperations.contains("CRO"))
    dataVerifier.clearSqlTables();
#end
#if($backendJpaOperations.contains("CRO"))
    dataVerifier.clearJpaTables();
#end
#if($backendCassandraOperations.contains("CRO"))
    dataVerifier.clearCassandraTables();
#end
#if($backendMongoDbOperations.contains("CRO"))
    dataVerifier.clearMongoDbTables();
#end
#if($backendAwsDynamoDbOperations.contains("CRO"))
    dataVerifier.clearDynamoDbTable("camelbee_purchases");
#end
#if($backendCacheOperations.contains("CRO"))
    if (dataVerifier.isCacheReachable()) dataVerifier.clearCache();
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    if (dataVerifier.isEmbeddingStoreReachable()) dataVerifier.clearEmbeddings();
#end

    // Purge messaging queues
#if($backendAmqpOperations.contains("CRO"))
    messageVerifier.purgeAmqpQueue(AMQP_CREATEORDER_QUEUE);
#end
#if($backendJmsOperations.contains("CRO"))
    messageVerifier.purgeJmsQueue(JMS_CREATEORDER_QUEUE);
#end
#if($backendRabbitMqOperations.contains("CRO"))
    messageVerifier.setupRabbitMqQueue(RABBITMQ_CREATEORDER_QUEUE, RABBITMQ_EXCHANGE, RABBITMQ_CREATEORDER_ROUTING_KEY);
    messageVerifier.purgeRabbitMqQueue(RABBITMQ_CREATEORDER_QUEUE);
#end
#if($backendAwsSqsOperations.contains("CRO"))
    messageVerifier.purgeSqsQueue(SQS_CREATEORDER_QUEUE);
#end
#if($backendAwsS3Operations.contains("CRO"))
    messageVerifier.clearS3Objects(S3_BUCKET, S3_CREATEORDER_PREFIX);
#end
#if($backendFtpOperations.contains("CRO"))
#if($backendFtpDetails.contains("JSON"))
    messageVerifier.clearFtpFiles(FTP_CREATEORDER_OUTPUT_DIR + "json");
#elseif($backendFtpDetails.contains("XML"))
    messageVerifier.clearFtpFiles(FTP_CREATEORDER_OUTPUT_DIR + "xml");
#elseif($backendFtpDetails.contains("PROTO"))
    messageVerifier.clearFtpFiles(FTP_CREATEORDER_OUTPUT_DIR + "proto");
#elseif($backendFtpDetails.contains("AVRO"))
    messageVerifier.clearFtpFiles(FTP_CREATEORDER_OUTPUT_DIR + "avro");
#end
#end
#if($backendSftpOperations.contains("CRO"))
#if($backendSftpDetails.contains("JSON"))
    messageVerifier.clearSftpFiles(SFTP_CREATEORDER_OUTPUT_DIR + "json");
#elseif($backendSftpDetails.contains("XML"))
    messageVerifier.clearSftpFiles(SFTP_CREATEORDER_OUTPUT_DIR + "xml");
#elseif($backendSftpDetails.contains("PROTO"))
    messageVerifier.clearSftpFiles(SFTP_CREATEORDER_OUTPUT_DIR + "proto");
#elseif($backendSftpDetails.contains("AVRO"))
    messageVerifier.clearSftpFiles(SFTP_CREATEORDER_OUTPUT_DIR + "avro");
#end
#end
#if($backendFileOperations.contains("CRO"))
#if($backendFileDetails.contains("JSON"))
    messageVerifier.clearOutputDir(FILE_CREATEORDER_OUTPUT_DIR + "json/");
#elseif($backendFileDetails.contains("XML"))
    messageVerifier.clearOutputDir(FILE_CREATEORDER_OUTPUT_DIR + "xml/");
#elseif($backendFileDetails.contains("PROTO"))
    messageVerifier.clearOutputDir(FILE_CREATEORDER_OUTPUT_DIR + "proto/");
#elseif($backendFileDetails.contains("AVRO"))
    messageVerifier.clearOutputDir(FILE_CREATEORDER_OUTPUT_DIR + "avro/");
#end
#end
#if($backendMqttOperations.contains("CRO"))
    messageVerifier.startMqttSubscriber(MQTT_CREATEORDER_TOPIC);
#end
#if($interfaces.contains("AWSSQS"))
    // Purge northbound AWSSQS input queues to prevent SQS visibility-timeout redelivery between test iterations
#if($interfaceAwssqsDetails.contains("JSON"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-createorder-queue-json");
#end
#if($interfaceAwssqsDetails.contains("XML"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-createorder-queue-xml");
#end
#end
  }

  /**
   * Validates that all backends received and persisted the order correctly.
   */
  protected void validateCreateOrderSuccessScenario(String fileName) throws Exception {

    String requestFile = CREATEORDER_BASE_PATH_INFRA + fileName.replace("createorder", "createpurchase");

    // WireMock: verify HTTP backends received the request
#if($backendRestOperations.contains("CRO"))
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
    wireMock.verify(postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("CRO"))
    wireMock.verify(
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true)));
#end

    // Database: verify data was persisted
#if($backendSqlOperations.contains("CRO"))
    assertThat(dataVerifier.countSqlPurchases()).isEqualTo(1);
    assertThat(dataVerifier.countSqlPurchaseItems()).isEqualTo(10);
#end

#if($backendJpaOperations.contains("CRO"))
    assertThat(dataVerifier.countJpaPurchases()).isEqualTo(1);
    assertThat(dataVerifier.countJpaPurchaseItems()).isEqualTo(10);
#end

#if($backendCassandraOperations.contains("CRO"))
    assertThat(dataVerifier.countCassandraTable("camelbee_purchases_table")).isEqualTo(1);
    assertThat(dataVerifier.countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(10);
#end

#if($backendMongoDbOperations.contains("CRO"))
    assertThat(dataVerifier.countMongodbCollection("camelbee_purchases")).isEqualTo(1);
    assertThat(dataVerifier.countMongodbItems("camelbee_purchases")).isEqualTo(10);
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    assertThat(dataVerifier.countDynamoDbTable("camelbee_purchases")).isEqualTo(1);
    assertThat(dataVerifier.countAllDynamoDbEmbeddedItems("camelbee_purchases")).isEqualTo(10);
#end

#if($backendCacheOperations.contains("CRO"))
#if($backendsDetails.contains("REDIS") || $backendsDetails.contains("VALKEY") || $backendsDetails.contains("INFINISPAN"))
    // Verify write-through: cache should contain the purchase after CRO.
    // Caffeine is in-JVM inside the app container and not reachable from bbtest — covered by integration tests.
    assertThat(dataVerifier.countCachedPurchases())
        .as("Cache should contain at least one purchase after CRO write-through")
        .isGreaterThanOrEqualTo(1);
#end
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
#if($backendLangChain4jAgentDetails.contains("OPENAI"))
    // Verify the agent called the (stubbed) OpenAI chat-completions API — 2 calls when the MCP
    // tool-calling flag is active (tool_call phase + final completion after the MCP tool ran).
    wireMock.verify(com.github.tomakehurst.wiremock.client.WireMock.moreThanOrExactly(1),
        postRequestedFor(urlEqualTo(OPENAI_CHAT_COMPLETIONS_URI)));
#elseif($backendLangChain4jAgentDetails.contains("ANTHROPIC"))
    // Verify the agent called the (stubbed) Anthropic messages API — 2 calls when the MCP
    // tool-calling flag is active (tool_use phase + final completion after the MCP tool ran).
    wireMock.verify(com.github.tomakehurst.wiremock.client.WireMock.moreThanOrExactly(1),
        postRequestedFor(urlEqualTo(ANTHROPIC_MESSAGES_URI)));
#elseif($backendLangChain4jAgentDetails.contains("MISTRALAI"))
    // Verify the agent called the (stubbed) Mistral AI chat-completions API — 2 calls when the MCP
    // tool-calling flag is active (tool_call phase + final completion after the MCP tool ran).
    wireMock.verify(com.github.tomakehurst.wiremock.client.WireMock.moreThanOrExactly(1),
        postRequestedFor(urlEqualTo(MISTRALAI_CHAT_COMPLETIONS_URI)));
#else
    // OLLAMA provider: the agent reply is internal to the app container and the real model's
    // output is nondeterministic — route wiring is verified by the integration tests instead.
#end
#end
#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    if (dataVerifier.isEmbeddingStoreReachable()) {
      assertThat(dataVerifier.countEmbeddings())
          .as("Embedding store should contain at least one vector after CRO")
          .isGreaterThanOrEqualTo(1);
    }
#end

    // Messaging backends: verify messages were published with correct body
#if($backendAmqpOperations.contains("CRO"))
#if($backendAmqpDetails.contains("JSON"))
    assertThat(messageVerifier.consumeAmqpTextMessage(AMQP_CREATEORDER_QUEUE))
        .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendAmqpDetails.contains("XML"))
    assertThat(messageVerifier.consumeAmqpTextMessage(AMQP_CREATEORDER_QUEUE))
        .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendAmqpDetails.contains("PROTO"))
    assertThat(messageVerifier.consumeAmqpBinaryMessage(AMQP_CREATEORDER_QUEUE))
        .isEqualTo(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendAmqpDetails.contains("AVRO"))
    assertThat(messageVerifier.consumeAmqpBinaryMessage(AMQP_CREATEORDER_QUEUE))
        .isEqualTo(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendJmsOperations.contains("CRO"))
#if($backendJmsDetails.contains("JSON"))
    assertThat(messageVerifier.consumeJmsTextMessage(JMS_CREATEORDER_QUEUE))
        .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendJmsDetails.contains("XML"))
    assertThat(messageVerifier.consumeJmsTextMessage(JMS_CREATEORDER_QUEUE))
        .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendJmsDetails.contains("PROTO"))
    assertThat(messageVerifier.consumeJmsBinaryMessage(JMS_CREATEORDER_QUEUE))
        .isEqualTo(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendJmsDetails.contains("AVRO"))
    assertThat(messageVerifier.consumeJmsBinaryMessage(JMS_CREATEORDER_QUEUE))
        .isEqualTo(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendKafkaOperations.contains("CRO"))
#if($backendKafkaDetails.contains("JSON"))
    {
      var kafkaMessages = messageVerifier.consumeKafkaMessages(KAFKA_CREATEORDER_TOPIC, 1, java.time.Duration.ofSeconds(10));
      assertThat(kafkaMessages).hasSize(1);
      assertThat(kafkaMessages.get(0)).isEqualToIgnoringWhitespace(readResource(requestFile.formatted("json") + ".json"));
    }
#elseif($backendKafkaDetails.contains("XML"))
    {
      var kafkaMessages = messageVerifier.consumeKafkaMessages(KAFKA_CREATEORDER_TOPIC, 1, java.time.Duration.ofSeconds(10));
      assertThat(kafkaMessages).hasSize(1);
      assertThat(kafkaMessages.get(0)).isEqualToIgnoringWhitespace(readResource(requestFile.formatted("xml") + ".xml"));
    }
#elseif($backendKafkaDetails.contains("PROTO"))
    {
      var kafkaBinaryMessages = messageVerifier.consumeKafkaBinaryMessages(KAFKA_CREATEORDER_TOPIC, 1, java.time.Duration.ofSeconds(10));
      assertThat(kafkaBinaryMessages).hasSize(1);
      assertThat(kafkaBinaryMessages.get(0)).isEqualTo(readResourceBinary(requestFile.formatted("proto") + ".pb"));
    }
#elseif($backendKafkaDetails.contains("AVRO"))
    {
      var kafkaBinaryMessages = messageVerifier.consumeKafkaBinaryMessages(KAFKA_CREATEORDER_TOPIC, 1, java.time.Duration.ofSeconds(10));
      assertThat(kafkaBinaryMessages).hasSize(1);
      assertThat(kafkaBinaryMessages.get(0)).isEqualTo(readResourceBinary(requestFile.formatted("avro") + ".avro"));
    }
#end
#end

#if($backendRabbitMqOperations.contains("CRO"))
#if($backendRabbitMqDetails.contains("JSON"))
    assertThat(messageVerifier.consumeRabbitMqTextMessage(RABBITMQ_CREATEORDER_QUEUE))
        .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendRabbitMqDetails.contains("XML"))
    assertThat(messageVerifier.consumeRabbitMqTextMessage(RABBITMQ_CREATEORDER_QUEUE))
        .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendRabbitMqDetails.contains("PROTO"))
    assertThat(messageVerifier.consumeRabbitMqBinaryMessage(RABBITMQ_CREATEORDER_QUEUE))
        .isEqualTo(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendRabbitMqDetails.contains("AVRO"))
    assertThat(messageVerifier.consumeRabbitMqBinaryMessage(RABBITMQ_CREATEORDER_QUEUE))
        .isEqualTo(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendMqttOperations.contains("CRO"))
#if($backendMqttDetails.contains("JSON"))
    {
      var mqttMessages = messageVerifier.stopMqttSubscriberAndGetMessages();
      assertThat(mqttMessages).hasSize(1);
      assertThat(new String(mqttMessages.get(0), java.nio.charset.StandardCharsets.UTF_8))
          .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("json") + ".json"));
    }
#elseif($backendMqttDetails.contains("XML"))
    {
      var mqttMessages = messageVerifier.stopMqttSubscriberAndGetMessages();
      assertThat(mqttMessages).hasSize(1);
      assertThat(new String(mqttMessages.get(0), java.nio.charset.StandardCharsets.UTF_8))
          .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("xml") + ".xml"));
    }
#elseif($backendMqttDetails.contains("PROTO"))
    {
      var mqttMessages = messageVerifier.stopMqttSubscriberAndGetMessages();
      assertThat(mqttMessages).hasSize(1);
      assertThat(mqttMessages.get(0)).isEqualTo(readResourceBinary(requestFile.formatted("proto") + ".pb"));
    }
#elseif($backendMqttDetails.contains("AVRO"))
    {
      var mqttMessages = messageVerifier.stopMqttSubscriberAndGetMessages();
      assertThat(mqttMessages).hasSize(1);
      assertThat(mqttMessages.get(0)).isEqualTo(readResourceBinary(requestFile.formatted("avro") + ".avro"));
    }
#end
#end

#if($backendAwsSqsOperations.contains("CRO"))
#if($backendAwsSqsDetails.contains("JSON"))
    assertThat(messageVerifier.consumeSqsMessage(SQS_CREATEORDER_QUEUE))
        .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendAwsSqsDetails.contains("XML"))
    assertThat(messageVerifier.consumeSqsMessage(SQS_CREATEORDER_QUEUE))
        .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("xml") + ".xml"));
#end
#end

#if($backendFileOperations.contains("CRO"))
#if($backendFileDetails.contains("JSON"))
    assertThat(messageVerifier.readLatestOutputFile(FILE_CREATEORDER_OUTPUT_DIR + "json/"))
        .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendFileDetails.contains("XML"))
    assertThat(messageVerifier.readLatestOutputFile(FILE_CREATEORDER_OUTPUT_DIR + "xml/"))
        .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendFileDetails.contains("PROTO"))
    assertThat(messageVerifier.readLatestOutputFileBinary(FILE_CREATEORDER_OUTPUT_DIR + "proto/"))
        .isEqualTo(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendFileDetails.contains("AVRO"))
    assertThat(messageVerifier.readLatestOutputFileBinary(FILE_CREATEORDER_OUTPUT_DIR + "avro/"))
        .isEqualTo(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendAwsSnsOperations.contains("CRO"))
    // AWS SNS: fire-and-forget; no direct verification available without SQS subscription
#end

#if($backendAwsS3Operations.contains("CRO"))
#if($backendAwsS3Details.contains("JSON"))
    assertThat(messageVerifier.readLatestS3Object(S3_BUCKET, S3_CREATEORDER_PREFIX))
        .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendAwsS3Details.contains("XML"))
    assertThat(messageVerifier.readLatestS3Object(S3_BUCKET, S3_CREATEORDER_PREFIX))
        .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendAwsS3Details.contains("PROTO"))
    assertThat(messageVerifier.readLatestS3ObjectBinary(S3_BUCKET, S3_CREATEORDER_PREFIX))
        .isEqualTo(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendAwsS3Details.contains("AVRO"))
    assertThat(messageVerifier.readLatestS3ObjectBinary(S3_BUCKET, S3_CREATEORDER_PREFIX))
        .isEqualTo(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendFtpOperations.contains("CRO"))
#if($backendFtpDetails.contains("JSON"))
    assertThat(messageVerifier.readLatestFtpFile(FTP_CREATEORDER_OUTPUT_DIR + "json"))
        .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendFtpDetails.contains("XML"))
    assertThat(messageVerifier.readLatestFtpFile(FTP_CREATEORDER_OUTPUT_DIR + "xml"))
        .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendFtpDetails.contains("PROTO"))
    assertThat(messageVerifier.readLatestFtpFileBinary(FTP_CREATEORDER_OUTPUT_DIR + "proto"))
        .isEqualTo(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendFtpDetails.contains("AVRO"))
    assertThat(messageVerifier.readLatestFtpFileBinary(FTP_CREATEORDER_OUTPUT_DIR + "avro"))
        .isEqualTo(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end

#if($backendSftpOperations.contains("CRO"))
#if($backendSftpDetails.contains("JSON"))
    assertThat(messageVerifier.readLatestSftpFile(SFTP_CREATEORDER_OUTPUT_DIR + "json"))
        .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("json") + ".json"));
#elseif($backendSftpDetails.contains("XML"))
    assertThat(messageVerifier.readLatestSftpFile(SFTP_CREATEORDER_OUTPUT_DIR + "xml"))
        .isEqualToIgnoringWhitespace(readResource(requestFile.formatted("xml") + ".xml"));
#elseif($backendSftpDetails.contains("PROTO"))
    assertThat(messageVerifier.readLatestSftpFileBinary(SFTP_CREATEORDER_OUTPUT_DIR + "proto"))
        .isEqualTo(readResourceBinary(requestFile.formatted("proto") + ".pb"));
#elseif($backendSftpDetails.contains("AVRO"))
    assertThat(messageVerifier.readLatestSftpFileBinary(SFTP_CREATEORDER_OUTPUT_DIR + "avro"))
        .isEqualTo(readResourceBinary(requestFile.formatted("avro") + ".avro"));
#end
#end
  }

  /**
   * Resets WireMock state, clears databases and purges queues before an error scenario test.
   * Prevents stale data from success tests causing false positives.
   */
  protected void setupCreateOrderErrorScenario() throws Exception {
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || ($backendLangChain4jAgentOperations.contains("CRO") && ($backendLangChain4jAgentDetails.contains("OPENAI") || $backendLangChain4jAgentDetails.contains("ANTHROPIC") || $backendLangChain4jAgentDetails.contains("MISTRALAI"))))
    wireMock.resetRequests();
#end

#if($backendSqlOperations.contains("CRO"))
    dataVerifier.clearSqlTables();
#end
#if($backendJpaOperations.contains("CRO"))
    dataVerifier.clearJpaTables();
#end
#if($backendCassandraOperations.contains("CRO"))
    dataVerifier.clearCassandraTables();
#end
#if($backendMongoDbOperations.contains("CRO"))
    dataVerifier.clearMongoDbTables();
#end
#if($backendAwsDynamoDbOperations.contains("CRO"))
    dataVerifier.clearDynamoDbTable("camelbee_purchases");
#end

#if($backendAmqpOperations.contains("CRO"))
    messageVerifier.purgeAmqpQueue(AMQP_CREATEORDER_QUEUE);
#end
#if($backendJmsOperations.contains("CRO"))
    messageVerifier.purgeJmsQueue(JMS_CREATEORDER_QUEUE);
#end
#if($backendRabbitMqOperations.contains("CRO"))
    messageVerifier.setupRabbitMqQueue(RABBITMQ_CREATEORDER_QUEUE, RABBITMQ_EXCHANGE, RABBITMQ_CREATEORDER_ROUTING_KEY);
    messageVerifier.purgeRabbitMqQueue(RABBITMQ_CREATEORDER_QUEUE);
#end
#if($backendAwsSqsOperations.contains("CRO"))
    messageVerifier.purgeSqsQueue(SQS_CREATEORDER_QUEUE);
#end
#if($backendAwsS3Operations.contains("CRO"))
    messageVerifier.clearS3Objects(S3_BUCKET, S3_CREATEORDER_PREFIX);
#end
#if($backendFtpOperations.contains("CRO"))
#if($backendFtpDetails.contains("JSON"))
    messageVerifier.clearFtpFiles(FTP_CREATEORDER_OUTPUT_DIR + "json");
#elseif($backendFtpDetails.contains("XML"))
    messageVerifier.clearFtpFiles(FTP_CREATEORDER_OUTPUT_DIR + "xml");
#elseif($backendFtpDetails.contains("PROTO"))
    messageVerifier.clearFtpFiles(FTP_CREATEORDER_OUTPUT_DIR + "proto");
#elseif($backendFtpDetails.contains("AVRO"))
    messageVerifier.clearFtpFiles(FTP_CREATEORDER_OUTPUT_DIR + "avro");
#end
#end
#if($backendSftpOperations.contains("CRO"))
#if($backendSftpDetails.contains("JSON"))
    messageVerifier.clearSftpFiles(SFTP_CREATEORDER_OUTPUT_DIR + "json");
#elseif($backendSftpDetails.contains("XML"))
    messageVerifier.clearSftpFiles(SFTP_CREATEORDER_OUTPUT_DIR + "xml");
#elseif($backendSftpDetails.contains("PROTO"))
    messageVerifier.clearSftpFiles(SFTP_CREATEORDER_OUTPUT_DIR + "proto");
#elseif($backendSftpDetails.contains("AVRO"))
    messageVerifier.clearSftpFiles(SFTP_CREATEORDER_OUTPUT_DIR + "avro");
#end
#end
#if($backendFileOperations.contains("CRO"))
#if($backendFileDetails.contains("JSON"))
    messageVerifier.clearOutputDir(FILE_CREATEORDER_OUTPUT_DIR + "json/");
#elseif($backendFileDetails.contains("XML"))
    messageVerifier.clearOutputDir(FILE_CREATEORDER_OUTPUT_DIR + "xml/");
#elseif($backendFileDetails.contains("PROTO"))
    messageVerifier.clearOutputDir(FILE_CREATEORDER_OUTPUT_DIR + "proto/");
#elseif($backendFileDetails.contains("AVRO"))
    messageVerifier.clearOutputDir(FILE_CREATEORDER_OUTPUT_DIR + "avro/");
#end
#end
#if($backendMqttOperations.contains("CRO"))
    messageVerifier.startMqttSubscriber(MQTT_CREATEORDER_TOPIC);
#end
#if($interfaces.contains("AWSSQS"))
    // Purge northbound AWSSQS input queues to prevent SQS visibility-timeout redelivery between test iterations
#if($interfaceAwssqsDetails.contains("JSON"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-createorder-queue-json");
#end
#if($interfaceAwssqsDetails.contains("XML"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-createorder-queue-xml");
#end
#end
  }

  /**
   * Validates that backends did NOT persist data during a bad request scenario.
   * No backends should have been called at all.
   */
  protected void validateCreateOrderBadRequestScenario() throws Exception {
#if($backendRestOperations.contains("CRO"))
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end
#if($backendSoapOperations.contains("CRO"))
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end
#if($backendGrpcOperations.contains("CRO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase")));
#end
    validateNoDataPersisted();
  }

#if($backendRestOperations.contains("CRO"))
  /**
   * Validates the error scenario when the REST backend returned an error.
   * REST backend was called but returned error; SOAP and GRPC should NOT have been called.
   */
  protected void validateErrorFromTheRestBackendScenario(String fileName) throws Exception {

    String requestFile = CREATEORDER_BASE_PATH_INFRA + fileName.replace("createorder", "createpurchase");

    wireMock.verify(1, postRequestedFor(urlEqualTo(purchaseRestApiUri))
#if($backendRestDetails.contains("JSON"))
        .withRequestBody(equalToJson(readResource(requestFile.formatted("json") + ".json"))));
#elseif($backendRestDetails.contains("XML"))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("xml") + ".xml"))));
#elseif($backendRestDetails.contains("PROTO"))
        .withRequestBody(binaryEqualTo(readResourceBinary(requestFile.formatted("proto") + ".pb"))));
#elseif($backendRestDetails.contains("AVRO"))
        .withRequestBody(binaryEqualTo(readResourceBinary(requestFile.formatted("avro") + ".avro"))));
#end

#if($backendSoapOperations.contains("CRO"))
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end
#if($backendGrpcOperations.contains("CRO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase")));
#end
    validateNoDataPersisted();
  }
#end

#if($backendSoapOperations.contains("CRO"))
  /**
   * Validates the error scenario when the SOAP backend returned a fault.
   * REST was called successfully; SOAP returned fault; GRPC should NOT have been called.
   */
  protected void validateSoapFaultFromTheSoapBackendScenario(String fileName) throws Exception {

    String requestFile = CREATEORDER_BASE_PATH_INFRA + fileName.replace("createorder", "createpurchase");

#if($backendRestOperations.contains("CRO"))
    wireMock.verify(1, postRequestedFor(urlEqualTo(purchaseRestApiUri))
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

    wireMock.verify(1, postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));

#if($backendGrpcOperations.contains("CRO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase")));
#end
    validateNoDataPersisted();
  }
#end

#if($backendGrpcOperations.contains("CRO"))
  /**
   * Validates the error scenario when the GRPC backend returned an error.
   * REST and SOAP were called successfully; GRPC returned error.
   */
  protected void validateErrorFromTheGrpcBackendScenario(String fileName) throws Exception {

    String requestFile = CREATEORDER_BASE_PATH_INFRA + fileName.replace("createorder", "createpurchase");

#if($backendRestOperations.contains("CRO"))
    wireMock.verify(1, postRequestedFor(urlEqualTo(purchaseRestApiUri))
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
    wireMock.verify(1, postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

    wireMock.verify(1,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true)));

    validateNoDataPersisted();
  }
#end

  /**
   * Generic error scenario validation — used by non-REST interface tests (AMQP, JMS, Kafka, etc.).
   */
  protected void validateCreateOrderErrorScenario() throws Exception {
    validateNoDataPersisted();
  }

  /**
   * Validates that no data was persisted to any database or messaging backend.
   */
  protected void validateNoDataPersisted() throws Exception {
#if($backendSqlOperations.contains("CRO"))
    assertThat(dataVerifier.countSqlPurchases()).isEqualTo(0);
    assertThat(dataVerifier.countSqlPurchaseItems()).isEqualTo(0);
#end
#if($backendJpaOperations.contains("CRO"))
    assertThat(dataVerifier.countJpaPurchases()).isEqualTo(0);
#end
#if($backendCassandraOperations.contains("CRO"))
    assertThat(dataVerifier.countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(dataVerifier.countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end
#if($backendMongoDbOperations.contains("CRO"))
    assertThat(dataVerifier.countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end
#if($backendAwsDynamoDbOperations.contains("CRO"))
    assertThat(dataVerifier.countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

    // Messaging backends: verify no messages were sent
#if($backendAmqpOperations.contains("CRO"))
    assertThat(messageVerifier.countAmqpMessages(AMQP_CREATEORDER_QUEUE)).isEqualTo(0);
#end
#if($backendJmsOperations.contains("CRO"))
    assertThat(messageVerifier.countJmsMessages(JMS_CREATEORDER_QUEUE)).isEqualTo(0);
#end
#if($backendKafkaOperations.contains("CRO"))
    assertThat(messageVerifier.consumeKafkaMessages(KAFKA_CREATEORDER_TOPIC, 1, java.time.Duration.ofSeconds(1)))
        .isEmpty();
#end
#if($backendMqttOperations.contains("CRO"))
    assertThat(messageVerifier.stopMqttSubscriberAndGetMessages())
        .isEmpty();
#end
#if($backendRabbitMqOperations.contains("CRO"))
    assertThat(messageVerifier.countRabbitMqMessages(RABBITMQ_CREATEORDER_QUEUE)).isEqualTo(0);
#end
#if($backendAwsSqsOperations.contains("CRO"))
    assertThat(messageVerifier.countSqsMessages(SQS_CREATEORDER_QUEUE)).isEqualTo(0);
#end
#if($backendFileOperations.contains("CRO"))
#if($backendFileDetails.contains("JSON"))
    assertThat(messageVerifier.countOutputFiles(FILE_CREATEORDER_OUTPUT_DIR + "json/")).isEqualTo(0);
#elseif($backendFileDetails.contains("XML"))
    assertThat(messageVerifier.countOutputFiles(FILE_CREATEORDER_OUTPUT_DIR + "xml/")).isEqualTo(0);
#elseif($backendFileDetails.contains("PROTO"))
    assertThat(messageVerifier.countOutputFiles(FILE_CREATEORDER_OUTPUT_DIR + "proto/")).isEqualTo(0);
#elseif($backendFileDetails.contains("AVRO"))
    assertThat(messageVerifier.countOutputFiles(FILE_CREATEORDER_OUTPUT_DIR + "avro/")).isEqualTo(0);
#end
#end
#if($backendAwsS3Operations.contains("CRO"))
    assertThat(messageVerifier.countS3Objects(S3_BUCKET, S3_CREATEORDER_PREFIX)).isEqualTo(0);
#end
#if($backendFtpOperations.contains("CRO"))
#if($backendFtpDetails.contains("JSON"))
    assertThat(messageVerifier.countFtpFiles(FTP_CREATEORDER_OUTPUT_DIR + "json")).isEqualTo(0);
#elseif($backendFtpDetails.contains("XML"))
    assertThat(messageVerifier.countFtpFiles(FTP_CREATEORDER_OUTPUT_DIR + "xml")).isEqualTo(0);
#elseif($backendFtpDetails.contains("PROTO"))
    assertThat(messageVerifier.countFtpFiles(FTP_CREATEORDER_OUTPUT_DIR + "proto")).isEqualTo(0);
#elseif($backendFtpDetails.contains("AVRO"))
    assertThat(messageVerifier.countFtpFiles(FTP_CREATEORDER_OUTPUT_DIR + "avro")).isEqualTo(0);
#end
#end
#if($backendSftpOperations.contains("CRO"))
#if($backendSftpDetails.contains("JSON"))
    assertThat(messageVerifier.countSftpFiles(SFTP_CREATEORDER_OUTPUT_DIR + "json")).isEqualTo(0);
#elseif($backendSftpDetails.contains("XML"))
    assertThat(messageVerifier.countSftpFiles(SFTP_CREATEORDER_OUTPUT_DIR + "xml")).isEqualTo(0);
#elseif($backendSftpDetails.contains("PROTO"))
    assertThat(messageVerifier.countSftpFiles(SFTP_CREATEORDER_OUTPUT_DIR + "proto")).isEqualTo(0);
#elseif($backendSftpDetails.contains("AVRO"))
    assertThat(messageVerifier.countSftpFiles(SFTP_CREATEORDER_OUTPUT_DIR + "avro")).isEqualTo(0);
#end
#end
  }

}
