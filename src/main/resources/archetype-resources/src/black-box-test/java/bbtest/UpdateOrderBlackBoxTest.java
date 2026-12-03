#parse("/__dbvendor_variables.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.bbtest;

import static org.assertj.core.api.Assertions.assertThat;
#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendGrpcOperations.contains("UPO"))
import static com.github.tomakehurst.wiremock.client.WireMock.patchRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathTemplate;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToXml;
import static com.github.tomakehurst.wiremock.client.WireMock.binaryEqualTo;
import com.github.tomakehurst.wiremock.client.WireMock;
#end

import ${package}.utils.DataVerifier;
import ${package}.utils.DataSeeder;
import ${package}.utils.MessageVerifier;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UpdateOrderBlackBoxTest extends BlackBoxTest {

  protected static final String BASE_PATH_API = "/data/inttest/api/";
  protected static final String BASE_PATH_INFRA = "/data/inttest/infra/";
  protected static final String UPDATEORDER_BASE_PATH_INFRA = BASE_PATH_INFRA + "%s/updatepurchase/";
  protected DataVerifier dataVerifier = new DataVerifier();
  protected DataSeeder dataSeeder = new DataSeeder();
  protected MessageVerifier messageVerifier = new MessageVerifier();

  @AfterAll
  void closeConnections() {
    dataVerifier.close();
    dataSeeder.close();
    messageVerifier.close();
  }

#if($backendAmqpOperations.contains("UPO"))
  protected static final String AMQP_UPDATEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-updateorder-queue";
#end
#if($backendJmsOperations.contains("UPO"))
  protected static final String JMS_UPDATEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-updateorder-queue";
#end
#if($backendKafkaOperations.contains("UPO"))
  protected static final String KAFKA_UPDATEORDER_TOPIC = "${serviceName.toLowerCase()}-southbound-updateorder-topic";
#end
#if($backendRabbitMqOperations.contains("UPO"))
  protected static final String RABBITMQ_EXCHANGE = "${serviceName.toLowerCase()}-southbound";
#if($backendRabbitMqDetails.contains("JSON"))
  protected static final String RABBITMQ_UPDATEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-updateorder-queue-json";
  protected static final String RABBITMQ_UPDATEORDER_ROUTING_KEY = "${serviceName.toLowerCase()}.updateorder.json";
#elseif($backendRabbitMqDetails.contains("XML"))
  protected static final String RABBITMQ_UPDATEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-updateorder-queue-xml";
  protected static final String RABBITMQ_UPDATEORDER_ROUTING_KEY = "${serviceName.toLowerCase()}.updateorder.xml";
#elseif($backendRabbitMqDetails.contains("PROTO"))
  protected static final String RABBITMQ_UPDATEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-updateorder-queue-proto";
  protected static final String RABBITMQ_UPDATEORDER_ROUTING_KEY = "${serviceName.toLowerCase()}.updateorder.proto";
#elseif($backendRabbitMqDetails.contains("AVRO"))
  protected static final String RABBITMQ_UPDATEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-updateorder-queue-avro";
  protected static final String RABBITMQ_UPDATEORDER_ROUTING_KEY = "${serviceName.toLowerCase()}.updateorder.avro";
#end
#end
#if($backendAwsSqsOperations.contains("UPO"))
#if($backendAwsSqsDetails.contains("JSON"))
  protected static final String SQS_UPDATEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-updateorder-queue-json";
#elseif($backendAwsSqsDetails.contains("XML"))
  protected static final String SQS_UPDATEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-updateorder-queue-xml";
#end
#end
#if($backendAwsS3Operations.contains("UPO"))
  protected static final String S3_BUCKET = "${serviceName.toLowerCase()}-southbound-events-bucket";
  protected static final String S3_UPDATEORDER_PREFIX = "purchase/updatepurchase/";
#end
#if($backendFtpOperations.contains("UPO"))
  protected static final String FTP_UPDATEORDER_OUTPUT_DIR = "outputdir/purchase/updatepurchase/";
#end
#if($backendSftpOperations.contains("UPO"))
  protected static final String SFTP_UPDATEORDER_OUTPUT_DIR = "outputdir/purchase/updatepurchase/";
#end

#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendGrpcOperations.contains("UPO"))
  protected static WireMock wireMock;
  static {
    WireMock.configureFor("localhost", 8091);
    wireMock = new WireMock("localhost", 8091);
  }
#end

#if($backendRestOperations.contains("UPO"))
  protected String purchaseRestApiUri = "/purchase-service-api/purchases";
#end
#if($backendSoapOperations.contains("UPO"))
  protected String purchaseSoapApiUri = "/purchase-service-soap";
#end

  protected void setupUpdateOrderSuccessScenario(String fileName) throws Exception {
#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendGrpcOperations.contains("UPO"))
    wireMock.resetRequests();
#end
#if($backendCacheOperations.contains("UPO"))
    if (dataVerifier.isCacheReachable()) dataVerifier.clearCache();
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    if (dataVerifier.isEmbeddingStoreReachable()) dataVerifier.clearEmbeddings();
#end
#if($backendAmqpOperations.contains("UPO"))
    messageVerifier.purgeAmqpQueue(AMQP_UPDATEORDER_QUEUE);
#end
#if($backendJmsOperations.contains("UPO"))
    messageVerifier.purgeJmsQueue(JMS_UPDATEORDER_QUEUE);
#end
#if($backendRabbitMqOperations.contains("UPO"))
    messageVerifier.setupRabbitMqQueue(RABBITMQ_UPDATEORDER_QUEUE, RABBITMQ_EXCHANGE, RABBITMQ_UPDATEORDER_ROUTING_KEY);
    messageVerifier.purgeRabbitMqQueue(RABBITMQ_UPDATEORDER_QUEUE);
#end
#if($backendAwsSqsOperations.contains("UPO"))
    messageVerifier.purgeSqsQueue(SQS_UPDATEORDER_QUEUE);
#end
#if($interfaces.contains("AWSSQS"))
    // Purge northbound AWSSQS input queues to prevent SQS visibility-timeout redelivery between test iterations
#if($interfaceAwssqsDetails.contains("JSON"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-updateorder-queue-json");
#end
#if($interfaceAwssqsDetails.contains("XML"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-updateorder-queue-xml");
#end
#end
    dataSeeder.resetData();
  }

  /**
   * No-arg overload for non-REST interface tests.
   */
  protected void validateUpdateOrderSuccessScenario(String fileName) throws Exception {
    validateUpdateOrderSuccessScenario(fileName, null);
  }

  protected void validateUpdateOrderSuccessScenario(String fileName, String orderId) throws Exception {
    String requestFile = UPDATEORDER_BASE_PATH_INFRA + fileName.replace("updateorder", "updatepurchase");

#if($backendRestOperations.contains("UPO"))
    wireMock.verify(patchRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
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
    wireMock.verify(postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

#if($backendGrpcOperations.contains("UPO"))
    wireMock.verify(
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/UpdatePurchase"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true)));
#end

    // Update adds items to existing — query by specific orderId (resetData seeds many)
    if (orderId != null) {
#if($backendSqlOperations.contains("UPO"))
      assertThat(dataVerifier.countSqlPurchases("ID=" + orderId)).isEqualTo(1);
      assertThat(dataVerifier.countSqlPurchaseItems("PURCHASE_ID=" + orderId)).isGreaterThanOrEqualTo(10);
#end
#if($backendJpaOperations.contains("UPO"))
      assertThat(dataVerifier.countJpaPurchases("ID=" + orderId)).isEqualTo(1);
#end
#if($backendCacheOperations.contains("UPO"))
      // Verify write-through on UPDATE: specific key should be cached.
      // Caffeine skipped (in-JVM, not reachable from bbtest).
      if (dataVerifier.isCacheReachable()) {
        assertThat(dataVerifier.getCachedPurchaseJson(orderId))
            .as("Cache should contain the updated purchase JSON after UPO")
            .isNotNull();
      }
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    if (dataVerifier.isEmbeddingStoreReachable()) {
      assertThat(dataVerifier.countEmbeddings())
          .as("Embedding store should contain the re-embedded vector after UPO")
          .isGreaterThanOrEqualTo(1);
    }
#end
    }
#if($backendCassandraOperations.contains("UPO"))
    assertThat(dataVerifier.countCassandraTable("camelbee_purchases_table")).isGreaterThanOrEqualTo(1);
#end
#if($backendMongoDbOperations.contains("UPO"))
    assertThat(dataVerifier.countMongodbCollection("camelbee_purchases")).isGreaterThanOrEqualTo(1);
#end
#if($backendAwsDynamoDbOperations.contains("UPO"))
    assertThat(dataVerifier.countDynamoDbTable("camelbee_purchases")).isGreaterThanOrEqualTo(1);
#end

#if($backendAmqpOperations.contains("UPO"))
    assertThat(messageVerifier.countAmqpMessages(AMQP_UPDATEORDER_QUEUE)).isGreaterThanOrEqualTo(1);
#end
#if($backendJmsOperations.contains("UPO"))
    assertThat(messageVerifier.countJmsMessages(JMS_UPDATEORDER_QUEUE)).isGreaterThanOrEqualTo(1);
#end
#if($backendKafkaOperations.contains("UPO"))
    assertThat(messageVerifier.consumeKafkaMessages(KAFKA_UPDATEORDER_TOPIC, 1, java.time.Duration.ofSeconds(10)))
        .hasSize(1);
#end
#if($backendRabbitMqOperations.contains("UPO"))
    assertThat(messageVerifier.countRabbitMqMessages(RABBITMQ_UPDATEORDER_QUEUE)).isGreaterThanOrEqualTo(1);
#end
#if($backendAwsSqsOperations.contains("UPO"))
    assertThat(messageVerifier.countSqsMessages(SQS_UPDATEORDER_QUEUE)).isGreaterThanOrEqualTo(1);
#end
#if($backendAwsS3Operations.contains("UPO"))
    assertThat(messageVerifier.countS3Objects(S3_BUCKET, S3_UPDATEORDER_PREFIX)).isGreaterThanOrEqualTo(1);
#end
#if($backendFtpOperations.contains("UPO"))
#if($backendFtpDetails.contains("JSON"))
    assertThat(messageVerifier.countFtpFiles(FTP_UPDATEORDER_OUTPUT_DIR + "json")).isGreaterThanOrEqualTo(1);
#elseif($backendFtpDetails.contains("XML"))
    assertThat(messageVerifier.countFtpFiles(FTP_UPDATEORDER_OUTPUT_DIR + "xml")).isGreaterThanOrEqualTo(1);
#elseif($backendFtpDetails.contains("PROTO"))
    assertThat(messageVerifier.countFtpFiles(FTP_UPDATEORDER_OUTPUT_DIR + "proto")).isGreaterThanOrEqualTo(1);
#elseif($backendFtpDetails.contains("AVRO"))
    assertThat(messageVerifier.countFtpFiles(FTP_UPDATEORDER_OUTPUT_DIR + "avro")).isGreaterThanOrEqualTo(1);
#end
#end
#if($backendSftpOperations.contains("UPO"))
#if($backendSftpDetails.contains("JSON"))
    assertThat(messageVerifier.countSftpFiles(SFTP_UPDATEORDER_OUTPUT_DIR + "json")).isGreaterThanOrEqualTo(1);
#elseif($backendSftpDetails.contains("XML"))
    assertThat(messageVerifier.countSftpFiles(SFTP_UPDATEORDER_OUTPUT_DIR + "xml")).isGreaterThanOrEqualTo(1);
#elseif($backendSftpDetails.contains("PROTO"))
    assertThat(messageVerifier.countSftpFiles(SFTP_UPDATEORDER_OUTPUT_DIR + "proto")).isGreaterThanOrEqualTo(1);
#elseif($backendSftpDetails.contains("AVRO"))
    assertThat(messageVerifier.countSftpFiles(SFTP_UPDATEORDER_OUTPUT_DIR + "avro")).isGreaterThanOrEqualTo(1);
#end
#end
  }

  protected void setupUpdateOrderErrorScenario() throws Exception {
#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendGrpcOperations.contains("UPO"))
    wireMock.resetRequests();
#end
#if($backendSqlOperations.contains("UPO"))
    dataVerifier.clearSqlTables();
#end
#if($backendJpaOperations.contains("UPO"))
    dataVerifier.clearJpaTables();
#end
#if($backendCassandraOperations.contains("UPO"))
    dataVerifier.clearCassandraTables();
#end
#if($backendMongoDbOperations.contains("UPO"))
    dataVerifier.clearMongoDbTables();
#end
#if($backendAwsDynamoDbOperations.contains("UPO"))
    dataVerifier.clearDynamoDbTable("camelbee_purchases");
#end
#if($backendCacheOperations.contains("UPO"))
    if (dataVerifier.isCacheReachable()) dataVerifier.clearCache();
#end

#if($backendLangChain4jEmbeddingOperations.contains("UPO"))
    if (dataVerifier.isEmbeddingStoreReachable()) dataVerifier.clearEmbeddings();
#end
#if($backendAmqpOperations.contains("UPO"))
    messageVerifier.purgeAmqpQueue(AMQP_UPDATEORDER_QUEUE);
#end
#if($backendJmsOperations.contains("UPO"))
    messageVerifier.purgeJmsQueue(JMS_UPDATEORDER_QUEUE);
#end
#if($backendRabbitMqOperations.contains("UPO"))
    messageVerifier.setupRabbitMqQueue(RABBITMQ_UPDATEORDER_QUEUE, RABBITMQ_EXCHANGE, RABBITMQ_UPDATEORDER_ROUTING_KEY);
    messageVerifier.purgeRabbitMqQueue(RABBITMQ_UPDATEORDER_QUEUE);
#end
#if($backendAwsSqsOperations.contains("UPO"))
    messageVerifier.purgeSqsQueue(SQS_UPDATEORDER_QUEUE);
#end
#if($backendAwsS3Operations.contains("UPO"))
    messageVerifier.clearS3Objects(S3_BUCKET, S3_UPDATEORDER_PREFIX);
#end
#if($backendFtpOperations.contains("UPO"))
#if($backendFtpDetails.contains("JSON"))
    messageVerifier.clearFtpFiles(FTP_UPDATEORDER_OUTPUT_DIR + "json");
#elseif($backendFtpDetails.contains("XML"))
    messageVerifier.clearFtpFiles(FTP_UPDATEORDER_OUTPUT_DIR + "xml");
#elseif($backendFtpDetails.contains("PROTO"))
    messageVerifier.clearFtpFiles(FTP_UPDATEORDER_OUTPUT_DIR + "proto");
#elseif($backendFtpDetails.contains("AVRO"))
    messageVerifier.clearFtpFiles(FTP_UPDATEORDER_OUTPUT_DIR + "avro");
#end
#end
#if($backendSftpOperations.contains("UPO"))
#if($backendSftpDetails.contains("JSON"))
    messageVerifier.clearSftpFiles(SFTP_UPDATEORDER_OUTPUT_DIR + "json");
#elseif($backendSftpDetails.contains("XML"))
    messageVerifier.clearSftpFiles(SFTP_UPDATEORDER_OUTPUT_DIR + "xml");
#elseif($backendSftpDetails.contains("PROTO"))
    messageVerifier.clearSftpFiles(SFTP_UPDATEORDER_OUTPUT_DIR + "proto");
#elseif($backendSftpDetails.contains("AVRO"))
    messageVerifier.clearSftpFiles(SFTP_UPDATEORDER_OUTPUT_DIR + "avro");
#end
#end
#if($interfaces.contains("AWSSQS"))
    // Purge northbound AWSSQS input queues to prevent SQS visibility-timeout redelivery between test iterations
#if($interfaceAwssqsDetails.contains("JSON"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-updateorder-queue-json");
#end
#if($interfaceAwssqsDetails.contains("XML"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-updateorder-queue-xml");
#end
#end
  }

  /**
   * Generic error scenario validation — used by non-REST interface tests (AMQP, JMS, Kafka, etc.).
   */
  protected void validateUpdateOrderErrorScenario() throws Exception {
    validateNoDataPersisted();
  }

  /**
   * Validates that backends did NOT receive any request during a bad request scenario.
   * No backends should have been called at all.
   */
  protected void validateUpdateOrderBadRequestScenario() throws Exception {
#if($backendRestOperations.contains("UPO"))
    wireMock.verify(0, patchRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}")));
#end
#if($backendSoapOperations.contains("UPO"))
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end
#if($backendGrpcOperations.contains("UPO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/UpdatePurchase")));
#end
    validateNoDataPersisted();
  }

#if($backendRestOperations.contains("UPO"))
  /**
   * Validates the error scenario when the REST backend returned an error.
   * REST backend was called but returned error; SOAP and GRPC should NOT have been called.
   */
  protected void validateErrorFromTheRestBackendScenario(String fileName) throws Exception {

    String requestFile = UPDATEORDER_BASE_PATH_INFRA + fileName.replace("updateorder", "updatepurchase");

    wireMock.verify(1, patchRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
#if($backendRestDetails.contains("JSON"))
        .withRequestBody(equalToJson(readResource(requestFile.formatted("json") + ".json"))));
#elseif($backendRestDetails.contains("XML"))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("xml") + ".xml"))));
#elseif($backendRestDetails.contains("PROTO"))
        .withRequestBody(binaryEqualTo(readResourceBinary(requestFile.formatted("proto") + ".pb"))));
#elseif($backendRestDetails.contains("AVRO"))
        .withRequestBody(binaryEqualTo(readResourceBinary(requestFile.formatted("avro") + ".avro"))));
#end

#if($backendSoapOperations.contains("UPO"))
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end
#if($backendGrpcOperations.contains("UPO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/UpdatePurchase")));
#end
    validateNoDataPersisted();
  }
#end

#if($backendSoapOperations.contains("UPO"))
  /**
   * Validates the error scenario when the SOAP backend returned a fault.
   * REST was called successfully; SOAP returned fault; GRPC should NOT have been called.
   */
  protected void validateSoapFaultFromTheSoapBackendScenario(String fileName) throws Exception {

    String requestFile = UPDATEORDER_BASE_PATH_INFRA + fileName.replace("updateorder", "updatepurchase");

#if($backendRestOperations.contains("UPO"))
    wireMock.verify(1, patchRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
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

#if($backendGrpcOperations.contains("UPO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/UpdatePurchase")));
#end
    validateNoDataPersisted();
  }
#end

#if($backendGrpcOperations.contains("UPO"))
  /**
   * Validates the error scenario when the GRPC backend returned an error.
   * REST and SOAP were called successfully; GRPC returned error.
   */
  protected void validateErrorFromTheGrpcBackendScenario(String fileName) throws Exception {

    String requestFile = UPDATEORDER_BASE_PATH_INFRA + fileName.replace("updateorder", "updatepurchase");

#if($backendRestOperations.contains("UPO"))
    wireMock.verify(1, patchRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}"))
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
    wireMock.verify(1, postRequestedFor(urlEqualTo(purchaseSoapApiUri))
        .withRequestBody(equalToXml(readResource(requestFile.formatted("soap") + ".xml"))));
#end

    wireMock.verify(1,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/UpdatePurchase"))
            .withRequestBody(equalToJson(readResource(requestFile.formatted("grpc") + ".pb.json"),
                true, true)));

    validateNoDataPersisted();
  }
#end

  /**
   * Validates that no data was persisted to any database or messaging backend.
   */
  protected void validateNoDataPersisted() throws Exception {
#if($backendSqlOperations.contains("UPO"))
    assertThat(dataVerifier.countSqlPurchases()).isEqualTo(0);
#end
#if($backendJpaOperations.contains("UPO"))
    assertThat(dataVerifier.countJpaPurchases()).isEqualTo(0);
#end
#if($backendCassandraOperations.contains("UPO"))
    assertThat(dataVerifier.countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
#end
#if($backendMongoDbOperations.contains("UPO"))
    assertThat(dataVerifier.countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end
#if($backendAwsDynamoDbOperations.contains("UPO"))
    assertThat(dataVerifier.countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

    // Messaging backends: verify no messages were sent
#if($backendAmqpOperations.contains("UPO"))
    assertThat(messageVerifier.countAmqpMessages(AMQP_UPDATEORDER_QUEUE)).isEqualTo(0);
#end
#if($backendJmsOperations.contains("UPO"))
    assertThat(messageVerifier.countJmsMessages(JMS_UPDATEORDER_QUEUE)).isEqualTo(0);
#end
#if($backendKafkaOperations.contains("UPO"))
    assertThat(messageVerifier.consumeKafkaMessages(KAFKA_UPDATEORDER_TOPIC, 1, java.time.Duration.ofSeconds(1)))
        .isEmpty();
#end
#if($backendRabbitMqOperations.contains("UPO"))
    assertThat(messageVerifier.countRabbitMqMessages(RABBITMQ_UPDATEORDER_QUEUE)).isEqualTo(0);
#end
#if($backendAwsSqsOperations.contains("UPO"))
    assertThat(messageVerifier.countSqsMessages(SQS_UPDATEORDER_QUEUE)).isEqualTo(0);
#end
#if($backendAwsS3Operations.contains("UPO"))
    assertThat(messageVerifier.countS3Objects(S3_BUCKET, S3_UPDATEORDER_PREFIX)).isEqualTo(0);
#end
#if($backendFtpOperations.contains("UPO"))
#if($backendFtpDetails.contains("JSON"))
    assertThat(messageVerifier.countFtpFiles(FTP_UPDATEORDER_OUTPUT_DIR + "json")).isEqualTo(0);
#elseif($backendFtpDetails.contains("XML"))
    assertThat(messageVerifier.countFtpFiles(FTP_UPDATEORDER_OUTPUT_DIR + "xml")).isEqualTo(0);
#elseif($backendFtpDetails.contains("PROTO"))
    assertThat(messageVerifier.countFtpFiles(FTP_UPDATEORDER_OUTPUT_DIR + "proto")).isEqualTo(0);
#elseif($backendFtpDetails.contains("AVRO"))
    assertThat(messageVerifier.countFtpFiles(FTP_UPDATEORDER_OUTPUT_DIR + "avro")).isEqualTo(0);
#end
#end
#if($backendSftpOperations.contains("UPO"))
#if($backendSftpDetails.contains("JSON"))
    assertThat(messageVerifier.countSftpFiles(SFTP_UPDATEORDER_OUTPUT_DIR + "json")).isEqualTo(0);
#elseif($backendSftpDetails.contains("XML"))
    assertThat(messageVerifier.countSftpFiles(SFTP_UPDATEORDER_OUTPUT_DIR + "xml")).isEqualTo(0);
#elseif($backendSftpDetails.contains("PROTO"))
    assertThat(messageVerifier.countSftpFiles(SFTP_UPDATEORDER_OUTPUT_DIR + "proto")).isEqualTo(0);
#elseif($backendSftpDetails.contains("AVRO"))
    assertThat(messageVerifier.countSftpFiles(SFTP_UPDATEORDER_OUTPUT_DIR + "avro")).isEqualTo(0);
#end
#end
  }

}
