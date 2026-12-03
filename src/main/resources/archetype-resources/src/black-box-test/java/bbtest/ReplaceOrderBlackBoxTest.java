#parse("/__dbvendor_variables.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest;

import ${package}.utils.DataVerifier;
import ${package}.utils.DataSeeder;
import ${package}.utils.MessageVerifier;

import static org.assertj.core.api.Assertions.assertThat;
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendGrpcOperations.contains("REO"))
import static com.github.tomakehurst.wiremock.client.WireMock.putRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathTemplate;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToXml;
import static com.github.tomakehurst.wiremock.client.WireMock.binaryEqualTo;
import com.github.tomakehurst.wiremock.client.WireMock;
#end

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ReplaceOrderBlackBoxTest extends BlackBoxTest {

  protected static final String BASE_PATH_API = "/data/inttest/api/";
  protected static final String BASE_PATH_INFRA = "/data/inttest/infra/";
  protected static final String REPLACEORDER_BASE_PATH_INFRA = BASE_PATH_INFRA + "%s/replacepurchase/";
  protected DataVerifier dataVerifier = new DataVerifier();
  protected DataSeeder dataSeeder = new DataSeeder();
  protected MessageVerifier messageVerifier = new MessageVerifier();

  @AfterAll
  void closeConnections() {
    dataVerifier.close();
    dataSeeder.close();
    messageVerifier.close();
  }

#if($backendAmqpOperations.contains("REO"))
  protected static final String AMQP_REPLACEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-replaceorder-queue";
#end
#if($backendJmsOperations.contains("REO"))
  protected static final String JMS_REPLACEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-replaceorder-queue";
#end
#if($backendKafkaOperations.contains("REO"))
  protected static final String KAFKA_REPLACEORDER_TOPIC = "${serviceName.toLowerCase()}-southbound-replaceorder-topic";
#end
#if($backendRabbitMqOperations.contains("REO"))
  protected static final String RABBITMQ_EXCHANGE = "${serviceName.toLowerCase()}-southbound";
#if($backendRabbitMqDetails.contains("JSON"))
  protected static final String RABBITMQ_REPLACEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-replaceorder-queue-json";
  protected static final String RABBITMQ_REPLACEORDER_ROUTING_KEY = "${serviceName.toLowerCase()}.replaceorder.json";
#elseif($backendRabbitMqDetails.contains("XML"))
  protected static final String RABBITMQ_REPLACEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-replaceorder-queue-xml";
  protected static final String RABBITMQ_REPLACEORDER_ROUTING_KEY = "${serviceName.toLowerCase()}.replaceorder.xml";
#elseif($backendRabbitMqDetails.contains("PROTO"))
  protected static final String RABBITMQ_REPLACEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-replaceorder-queue-proto";
  protected static final String RABBITMQ_REPLACEORDER_ROUTING_KEY = "${serviceName.toLowerCase()}.replaceorder.proto";
#elseif($backendRabbitMqDetails.contains("AVRO"))
  protected static final String RABBITMQ_REPLACEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-replaceorder-queue-avro";
  protected static final String RABBITMQ_REPLACEORDER_ROUTING_KEY = "${serviceName.toLowerCase()}.replaceorder.avro";
#end
#end
#if($backendAwsSqsOperations.contains("REO"))
#if($backendAwsSqsDetails.contains("JSON"))
  protected static final String SQS_REPLACEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-replaceorder-queue-json";
#elseif($backendAwsSqsDetails.contains("XML"))
  protected static final String SQS_REPLACEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-replaceorder-queue-xml";
#end
#end
#if($backendAwsS3Operations.contains("REO"))
  protected static final String S3_BUCKET = "${serviceName.toLowerCase()}-southbound-events-bucket";
  protected static final String S3_REPLACEORDER_PREFIX = "purchase/replacepurchase/";
#end
#if($backendFtpOperations.contains("REO"))
  protected static final String FTP_REPLACEORDER_OUTPUT_DIR = "outputdir/purchase/replacepurchase/";
#end
#if($backendSftpOperations.contains("REO"))
  protected static final String SFTP_REPLACEORDER_OUTPUT_DIR = "outputdir/purchase/replacepurchase/";
#end

#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendGrpcOperations.contains("REO"))
  protected static WireMock wireMock;
  static {
    WireMock.configureFor("localhost", 8091);
    wireMock = new WireMock("localhost", 8091);
  }
#end

#if($backendRestOperations.contains("REO"))
  protected String purchaseRestApiUri = "/purchase-service-api/purchases";
#end
#if($backendSoapOperations.contains("REO"))
  protected String purchaseSoapApiUri = "/purchase-service-soap";
#end

  protected void setupReplaceOrderSuccessScenario(String fileName) throws Exception {
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendGrpcOperations.contains("REO"))
    wireMock.resetRequests();
#end
#if($backendSqlOperations.contains("REO"))
    dataVerifier.clearSqlTables();
#end
#if($backendJpaOperations.contains("REO"))
    dataVerifier.clearJpaTables();
#end
#if($backendCassandraOperations.contains("REO"))
    dataVerifier.clearCassandraTables();
#end
#if($backendMongoDbOperations.contains("REO"))
    dataVerifier.clearMongoDbTables();
#end
#if($backendAwsDynamoDbOperations.contains("REO"))
    dataVerifier.clearDynamoDbTable("camelbee_purchases");
#end
#if($backendCacheOperations.contains("REO"))
    if (dataVerifier.isCacheReachable()) dataVerifier.clearCache();
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    if (dataVerifier.isEmbeddingStoreReachable()) dataVerifier.clearEmbeddings();
#end
#if($backendAmqpOperations.contains("REO"))
    messageVerifier.purgeAmqpQueue(AMQP_REPLACEORDER_QUEUE);
#end
#if($backendJmsOperations.contains("REO"))
    messageVerifier.purgeJmsQueue(JMS_REPLACEORDER_QUEUE);
#end
#if($backendRabbitMqOperations.contains("REO"))
    messageVerifier.setupRabbitMqQueue(RABBITMQ_REPLACEORDER_QUEUE, RABBITMQ_EXCHANGE, RABBITMQ_REPLACEORDER_ROUTING_KEY);
    messageVerifier.purgeRabbitMqQueue(RABBITMQ_REPLACEORDER_QUEUE);
#end
#if($backendAwsSqsOperations.contains("REO"))
    messageVerifier.purgeSqsQueue(SQS_REPLACEORDER_QUEUE);
#end
#if($backendAwsS3Operations.contains("REO"))
    messageVerifier.clearS3Objects(S3_BUCKET, S3_REPLACEORDER_PREFIX);
#end
#if($backendFtpOperations.contains("REO"))
#if($backendFtpDetails.contains("JSON"))
    messageVerifier.clearFtpFiles(FTP_REPLACEORDER_OUTPUT_DIR + "json");
#elseif($backendFtpDetails.contains("XML"))
    messageVerifier.clearFtpFiles(FTP_REPLACEORDER_OUTPUT_DIR + "xml");
#elseif($backendFtpDetails.contains("PROTO"))
    messageVerifier.clearFtpFiles(FTP_REPLACEORDER_OUTPUT_DIR + "proto");
#elseif($backendFtpDetails.contains("AVRO"))
    messageVerifier.clearFtpFiles(FTP_REPLACEORDER_OUTPUT_DIR + "avro");
#end
#end
#if($backendSftpOperations.contains("REO"))
#if($backendSftpDetails.contains("JSON"))
    messageVerifier.clearSftpFiles(SFTP_REPLACEORDER_OUTPUT_DIR + "json");
#elseif($backendSftpDetails.contains("XML"))
    messageVerifier.clearSftpFiles(SFTP_REPLACEORDER_OUTPUT_DIR + "xml");
#elseif($backendSftpDetails.contains("PROTO"))
    messageVerifier.clearSftpFiles(SFTP_REPLACEORDER_OUTPUT_DIR + "proto");
#elseif($backendSftpDetails.contains("AVRO"))
    messageVerifier.clearSftpFiles(SFTP_REPLACEORDER_OUTPUT_DIR + "avro");
#end
#end
#if($interfaces.contains("AWSSQS"))
    // Purge northbound AWSSQS input queues to prevent SQS visibility-timeout redelivery between test iterations
#if($interfaceAwssqsDetails.contains("JSON"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-replaceorder-queue-json");
#end
#if($interfaceAwssqsDetails.contains("XML"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-replaceorder-queue-xml");
#end
#end
    dataSeeder.resetData();
  }

  /**
   * No-arg overload for non-REST interface tests.
   */
  protected void validateReplaceOrderSuccessScenario(String fileName) throws Exception {
    validateReplaceOrderSuccessScenario(fileName, null);
  }

  protected void validateReplaceOrderSuccessScenario(String fileName, String orderId) throws Exception {
    String requestFile = REPLACEORDER_BASE_PATH_INFRA + fileName.replace("replaceorder", "replacepurchase");

#if($backendRestOperations.contains("REO"))
    wireMock.verify(putRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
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
    wireMock.verify(postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("REO"))
    wireMock.verify(
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ReplacePurchase"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true)));
#end

    // Verify the specific replaced order exists (resetData seeds many; query by orderId for SQL/JPA)
    if (orderId != null) {
#if($backendSqlOperations.contains("REO"))
      assertThat(dataVerifier.countSqlPurchases("ID=" + orderId)).isEqualTo(1);
      assertThat(dataVerifier.countSqlPurchaseItems("PURCHASE_ID=" + orderId)).isEqualTo(10);
#end
#if($backendJpaOperations.contains("REO"))
      assertThat(dataVerifier.countJpaPurchases("ID=" + orderId)).isEqualTo(1);
#end
#if($backendCacheOperations.contains("REO"))
      // Verify write-through on REPLACE: specific key should be cached.
      // Caffeine skipped (in-JVM, not reachable from bbtest).
      if (dataVerifier.isCacheReachable()) {
        assertThat(dataVerifier.getCachedPurchaseJson(orderId))
            .as("Cache should contain the replaced purchase JSON after REO")
            .isNotNull();
      }
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    if (dataVerifier.isEmbeddingStoreReachable()) {
      assertThat(dataVerifier.countEmbeddings())
          .as("Embedding store should contain the re-embedded vector after REO")
          .isGreaterThanOrEqualTo(1);
    }
#end
    }
    // NoSQL backends: resetData() seeds multiple records; can't assert total count.
    // Verified via WireMock + messaging instead.

#if($backendAmqpOperations.contains("REO"))
    assertThat(messageVerifier.countAmqpMessages(AMQP_REPLACEORDER_QUEUE)).isGreaterThanOrEqualTo(1);
#end
#if($backendJmsOperations.contains("REO"))
    assertThat(messageVerifier.countJmsMessages(JMS_REPLACEORDER_QUEUE)).isGreaterThanOrEqualTo(1);
#end
#if($backendKafkaOperations.contains("REO"))
    assertThat(messageVerifier.consumeKafkaMessages(KAFKA_REPLACEORDER_TOPIC, 1, java.time.Duration.ofSeconds(10)))
        .hasSize(1);
#end
#if($backendRabbitMqOperations.contains("REO"))
    assertThat(messageVerifier.countRabbitMqMessages(RABBITMQ_REPLACEORDER_QUEUE)).isGreaterThanOrEqualTo(1);
#end
#if($backendAwsSqsOperations.contains("REO"))
    assertThat(messageVerifier.countSqsMessages(SQS_REPLACEORDER_QUEUE)).isGreaterThanOrEqualTo(1);
#end
#if($backendAwsS3Operations.contains("REO"))
    assertThat(messageVerifier.countS3Objects(S3_BUCKET, S3_REPLACEORDER_PREFIX)).isGreaterThanOrEqualTo(1);
#end

#if($backendFtpOperations.contains("REO"))
#if($backendFtpDetails.contains("JSON"))
    assertThat(messageVerifier.countFtpFiles(FTP_REPLACEORDER_OUTPUT_DIR + "json")).isGreaterThanOrEqualTo(1);
#elseif($backendFtpDetails.contains("XML"))
    assertThat(messageVerifier.countFtpFiles(FTP_REPLACEORDER_OUTPUT_DIR + "xml")).isGreaterThanOrEqualTo(1);
#elseif($backendFtpDetails.contains("PROTO"))
    assertThat(messageVerifier.countFtpFiles(FTP_REPLACEORDER_OUTPUT_DIR + "proto")).isGreaterThanOrEqualTo(1);
#elseif($backendFtpDetails.contains("AVRO"))
    assertThat(messageVerifier.countFtpFiles(FTP_REPLACEORDER_OUTPUT_DIR + "avro")).isGreaterThanOrEqualTo(1);
#end
#end
#if($backendSftpOperations.contains("REO"))
#if($backendSftpDetails.contains("JSON"))
    assertThat(messageVerifier.countSftpFiles(SFTP_REPLACEORDER_OUTPUT_DIR + "json")).isGreaterThanOrEqualTo(1);
#elseif($backendSftpDetails.contains("XML"))
    assertThat(messageVerifier.countSftpFiles(SFTP_REPLACEORDER_OUTPUT_DIR + "xml")).isGreaterThanOrEqualTo(1);
#elseif($backendSftpDetails.contains("PROTO"))
    assertThat(messageVerifier.countSftpFiles(SFTP_REPLACEORDER_OUTPUT_DIR + "proto")).isGreaterThanOrEqualTo(1);
#elseif($backendSftpDetails.contains("AVRO"))
    assertThat(messageVerifier.countSftpFiles(SFTP_REPLACEORDER_OUTPUT_DIR + "avro")).isGreaterThanOrEqualTo(1);
#end
#end
  }

  protected void setupReplaceOrderErrorScenario() throws Exception {
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendGrpcOperations.contains("REO"))
    wireMock.resetRequests();
#end
#if($backendSqlOperations.contains("REO"))
    dataVerifier.clearSqlTables();
#end
#if($backendJpaOperations.contains("REO"))
    dataVerifier.clearJpaTables();
#end
#if($backendCassandraOperations.contains("REO"))
    dataVerifier.clearCassandraTables();
#end
#if($backendMongoDbOperations.contains("REO"))
    dataVerifier.clearMongoDbTables();
#end
#if($backendAwsDynamoDbOperations.contains("REO"))
    dataVerifier.clearDynamoDbTable("camelbee_purchases");
#end
#if($backendCacheOperations.contains("REO"))
    if (dataVerifier.isCacheReachable()) dataVerifier.clearCache();
#end

#if($backendLangChain4jEmbeddingOperations.contains("REO"))
    if (dataVerifier.isEmbeddingStoreReachable()) dataVerifier.clearEmbeddings();
#end
#if($backendAmqpOperations.contains("REO"))
    messageVerifier.purgeAmqpQueue(AMQP_REPLACEORDER_QUEUE);
#end
#if($backendJmsOperations.contains("REO"))
    messageVerifier.purgeJmsQueue(JMS_REPLACEORDER_QUEUE);
#end
#if($backendRabbitMqOperations.contains("REO"))
    messageVerifier.setupRabbitMqQueue(RABBITMQ_REPLACEORDER_QUEUE, RABBITMQ_EXCHANGE, RABBITMQ_REPLACEORDER_ROUTING_KEY);
    messageVerifier.purgeRabbitMqQueue(RABBITMQ_REPLACEORDER_QUEUE);
#end
#if($backendAwsSqsOperations.contains("REO"))
    messageVerifier.purgeSqsQueue(SQS_REPLACEORDER_QUEUE);
#end
#if($backendAwsS3Operations.contains("REO"))
    messageVerifier.clearS3Objects(S3_BUCKET, S3_REPLACEORDER_PREFIX);
#end
#if($backendFtpOperations.contains("REO"))
#if($backendFtpDetails.contains("JSON"))
    messageVerifier.clearFtpFiles(FTP_REPLACEORDER_OUTPUT_DIR + "json");
#elseif($backendFtpDetails.contains("XML"))
    messageVerifier.clearFtpFiles(FTP_REPLACEORDER_OUTPUT_DIR + "xml");
#elseif($backendFtpDetails.contains("PROTO"))
    messageVerifier.clearFtpFiles(FTP_REPLACEORDER_OUTPUT_DIR + "proto");
#elseif($backendFtpDetails.contains("AVRO"))
    messageVerifier.clearFtpFiles(FTP_REPLACEORDER_OUTPUT_DIR + "avro");
#end
#end
#if($backendSftpOperations.contains("REO"))
#if($backendSftpDetails.contains("JSON"))
    messageVerifier.clearSftpFiles(SFTP_REPLACEORDER_OUTPUT_DIR + "json");
#elseif($backendSftpDetails.contains("XML"))
    messageVerifier.clearSftpFiles(SFTP_REPLACEORDER_OUTPUT_DIR + "xml");
#elseif($backendSftpDetails.contains("PROTO"))
    messageVerifier.clearSftpFiles(SFTP_REPLACEORDER_OUTPUT_DIR + "proto");
#elseif($backendSftpDetails.contains("AVRO"))
    messageVerifier.clearSftpFiles(SFTP_REPLACEORDER_OUTPUT_DIR + "avro");
#end
#end
#if($interfaces.contains("AWSSQS"))
    // Purge northbound AWSSQS input queues to prevent SQS visibility-timeout redelivery between test iterations
#if($interfaceAwssqsDetails.contains("JSON"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-replaceorder-queue-json");
#end
#if($interfaceAwssqsDetails.contains("XML"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-replaceorder-queue-xml");
#end
#end
  }

  /**
   * Generic error scenario validation — used by non-REST interface tests (AMQP, JMS, Kafka, etc.).
   */
  protected void validateReplaceOrderErrorScenario() throws Exception {
    validateNoDataPersisted();
  }

  /**
   * Validates that backends did NOT receive any request during a bad request scenario.
   * No backends should have been called at all.
   */
  protected void validateReplaceOrderBadRequestScenario() throws Exception {
#if($backendRestOperations.contains("REO"))
    wireMock.verify(0, putRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}")));
#end
#if($backendSoapOperations.contains("REO"))
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end
#if($backendGrpcOperations.contains("REO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ReplacePurchase")));
#end
    validateNoDataPersisted();
  }

#if($backendRestOperations.contains("REO"))
  /**
   * Validates the error scenario when the REST backend returned an error.
   * REST backend was called but returned error; SOAP and GRPC should NOT have been called.
   */
  protected void validateErrorFromTheRestBackendScenario(String fileName) throws Exception {

    String requestFile = REPLACEORDER_BASE_PATH_INFRA + fileName.replace("replaceorder", "replacepurchase");

    wireMock.verify(1, putRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
#if($backendRestDetails.contains("JSON"))
        .withRequestBody(equalToJson(readResource(requestFile.formatted("json") + ".json"))));
#elseif($backendRestDetails.contains("XML"))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("xml") + ".xml"))));
#elseif($backendRestDetails.contains("PROTO"))
        .withRequestBody(binaryEqualTo(readResourceBinary(requestFile.formatted("proto") + ".pb"))));
#elseif($backendRestDetails.contains("AVRO"))
        .withRequestBody(binaryEqualTo(readResourceBinary(requestFile.formatted("avro") + ".avro"))));
#end

#if($backendSoapOperations.contains("REO"))
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end
#if($backendGrpcOperations.contains("REO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ReplacePurchase")));
#end
    validateNoDataPersisted();
  }
#end

#if($backendSoapOperations.contains("REO"))
  /**
   * Validates the error scenario when the SOAP backend returned a fault.
   * REST was called successfully; SOAP returned fault; GRPC should NOT have been called.
   */
  protected void validateSoapFaultFromTheSoapBackendScenario(String fileName) throws Exception {

    String requestFile = REPLACEORDER_BASE_PATH_INFRA + fileName.replace("replaceorder", "replacepurchase");

#if($backendRestOperations.contains("REO"))
    wireMock.verify(1, putRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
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

#if($backendGrpcOperations.contains("REO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ReplacePurchase")));
#end
    validateNoDataPersisted();
  }
#end

#if($backendGrpcOperations.contains("REO"))
  /**
   * Validates the error scenario when the GRPC backend returned an error.
   * REST and SOAP were called successfully; GRPC returned error.
   */
  protected void validateErrorFromTheGrpcBackendScenario(String fileName) throws Exception {

    String requestFile = REPLACEORDER_BASE_PATH_INFRA + fileName.replace("replaceorder", "replacepurchase");

#if($backendRestOperations.contains("REO"))
    wireMock.verify(1, putRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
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
    wireMock.verify(1, postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

    wireMock.verify(1,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/ReplacePurchase"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true)));

    validateNoDataPersisted();
  }
#end

  /**
   * Validates that no data was persisted to any database or messaging backend.
   */
  protected void validateNoDataPersisted() throws Exception {
#if($backendSqlOperations.contains("REO"))
    assertThat(dataVerifier.countSqlPurchases()).isEqualTo(0);
    assertThat(dataVerifier.countSqlPurchaseItems()).isEqualTo(0);
#end
#if($backendJpaOperations.contains("REO"))
    assertThat(dataVerifier.countJpaPurchases()).isEqualTo(0);
#end
#if($backendCassandraOperations.contains("REO"))
    assertThat(dataVerifier.countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
#end
#if($backendMongoDbOperations.contains("REO"))
    assertThat(dataVerifier.countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end
#if($backendAwsDynamoDbOperations.contains("REO"))
    assertThat(dataVerifier.countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

    // Messaging backends: verify no messages were sent
#if($backendAmqpOperations.contains("REO"))
    assertThat(messageVerifier.countAmqpMessages(AMQP_REPLACEORDER_QUEUE)).isEqualTo(0);
#end
#if($backendJmsOperations.contains("REO"))
    assertThat(messageVerifier.countJmsMessages(JMS_REPLACEORDER_QUEUE)).isEqualTo(0);
#end
#if($backendKafkaOperations.contains("REO"))
    assertThat(messageVerifier.consumeKafkaMessages(KAFKA_REPLACEORDER_TOPIC, 1, java.time.Duration.ofSeconds(1)))
        .isEmpty();
#end
#if($backendRabbitMqOperations.contains("REO"))
    assertThat(messageVerifier.countRabbitMqMessages(RABBITMQ_REPLACEORDER_QUEUE)).isEqualTo(0);
#end
#if($backendAwsSqsOperations.contains("REO"))
    assertThat(messageVerifier.countSqsMessages(SQS_REPLACEORDER_QUEUE)).isEqualTo(0);
#end
#if($backendAwsS3Operations.contains("REO"))
    assertThat(messageVerifier.countS3Objects(S3_BUCKET, S3_REPLACEORDER_PREFIX)).isEqualTo(0);
#end
#if($backendFtpOperations.contains("REO"))
#if($backendFtpDetails.contains("JSON"))
    assertThat(messageVerifier.countFtpFiles(FTP_REPLACEORDER_OUTPUT_DIR + "json")).isEqualTo(0);
#elseif($backendFtpDetails.contains("XML"))
    assertThat(messageVerifier.countFtpFiles(FTP_REPLACEORDER_OUTPUT_DIR + "xml")).isEqualTo(0);
#elseif($backendFtpDetails.contains("PROTO"))
    assertThat(messageVerifier.countFtpFiles(FTP_REPLACEORDER_OUTPUT_DIR + "proto")).isEqualTo(0);
#elseif($backendFtpDetails.contains("AVRO"))
    assertThat(messageVerifier.countFtpFiles(FTP_REPLACEORDER_OUTPUT_DIR + "avro")).isEqualTo(0);
#end
#end
#if($backendSftpOperations.contains("REO"))
#if($backendSftpDetails.contains("JSON"))
    assertThat(messageVerifier.countSftpFiles(SFTP_REPLACEORDER_OUTPUT_DIR + "json")).isEqualTo(0);
#elseif($backendSftpDetails.contains("XML"))
    assertThat(messageVerifier.countSftpFiles(SFTP_REPLACEORDER_OUTPUT_DIR + "xml")).isEqualTo(0);
#elseif($backendSftpDetails.contains("PROTO"))
    assertThat(messageVerifier.countSftpFiles(SFTP_REPLACEORDER_OUTPUT_DIR + "proto")).isEqualTo(0);
#elseif($backendSftpDetails.contains("AVRO"))
    assertThat(messageVerifier.countSftpFiles(SFTP_REPLACEORDER_OUTPUT_DIR + "avro")).isEqualTo(0);
#end
#end
  }

}
