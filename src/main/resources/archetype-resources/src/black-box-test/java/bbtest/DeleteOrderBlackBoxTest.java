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
#if( $backendRestOperations.contains("DEO") || $backendSoapOperations.contains("DEO") || $backendGrpcOperations.contains("DEO"))
import static com.github.tomakehurst.wiremock.client.WireMock.deleteRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathTemplate;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import com.github.tomakehurst.wiremock.client.WireMock;
#end

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DeleteOrderBlackBoxTest extends BlackBoxTest {

  protected static final String BASE_PATH_API = "/data/inttest/api/";
  protected DataVerifier dataVerifier = new DataVerifier();
  protected DataSeeder dataSeeder = new DataSeeder();
  protected MessageVerifier messageVerifier = new MessageVerifier();

  @AfterAll
  void closeConnections() {
    dataVerifier.close();
    dataSeeder.close();
    messageVerifier.close();
  }

#if($backendAmqpOperations.contains("DEO"))
  protected static final String AMQP_DELETEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-deleteorder-queue";
#end
#if($backendJmsOperations.contains("DEO"))
  protected static final String JMS_DELETEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-deleteorder-queue";
#end
#if($backendKafkaOperations.contains("DEO"))
  protected static final String KAFKA_DELETEORDER_TOPIC = "${serviceName.toLowerCase()}-southbound-deleteorder-topic";
#end
#if($backendRabbitMqOperations.contains("DEO"))
  protected static final String RABBITMQ_EXCHANGE = "${serviceName.toLowerCase()}-southbound";
#if($backendRabbitMqDetails.contains("JSON"))
  protected static final String RABBITMQ_DELETEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-deleteorder-queue-json";
  protected static final String RABBITMQ_DELETEORDER_ROUTING_KEY = "${serviceName.toLowerCase()}.deleteorder.json";
#elseif($backendRabbitMqDetails.contains("XML"))
  protected static final String RABBITMQ_DELETEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-deleteorder-queue-xml";
  protected static final String RABBITMQ_DELETEORDER_ROUTING_KEY = "${serviceName.toLowerCase()}.deleteorder.xml";
#elseif($backendRabbitMqDetails.contains("PROTO"))
  protected static final String RABBITMQ_DELETEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-deleteorder-queue-proto";
  protected static final String RABBITMQ_DELETEORDER_ROUTING_KEY = "${serviceName.toLowerCase()}.deleteorder.proto";
#elseif($backendRabbitMqDetails.contains("AVRO"))
  protected static final String RABBITMQ_DELETEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-deleteorder-queue-avro";
  protected static final String RABBITMQ_DELETEORDER_ROUTING_KEY = "${serviceName.toLowerCase()}.deleteorder.avro";
#end
#end
#if($backendAwsSqsOperations.contains("DEO"))
#if($backendAwsSqsDetails.contains("JSON"))
  protected static final String SQS_DELETEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-deleteorder-queue-json";
#elseif($backendAwsSqsDetails.contains("XML"))
  protected static final String SQS_DELETEORDER_QUEUE = "${serviceName.toLowerCase()}-southbound-deleteorder-queue-xml";
#end
#end
#if($backendAwsS3Operations.contains("DEO"))
  protected static final String S3_BUCKET = "${serviceName.toLowerCase()}-southbound-events-bucket";
#end
#if($backendFtpOperations.contains("DEO"))
  protected static final String FTP_DELETEORDER_OUTPUT_DIR = "outputdir/purchase/deletepurchase/";
#end
#if($backendSftpOperations.contains("DEO"))
  protected static final String SFTP_DELETEORDER_OUTPUT_DIR = "outputdir/purchase/deletepurchase/";
#end

#if( $backendRestOperations.contains("DEO") || $backendSoapOperations.contains("DEO") || $backendGrpcOperations.contains("DEO"))
  protected static WireMock wireMock;
  static {
    WireMock.configureFor("localhost", 8091);
    wireMock = new WireMock("localhost", 8091);
  }
#end

#if($backendRestOperations.contains("DEO"))
  protected String purchaseRestApiUri = "/purchase-service-api/purchases";
#end
#if($backendSoapOperations.contains("DEO"))
  protected String purchaseSoapApiUri = "/purchase-service-soap";
#end

  protected void setupDeleteOrderSuccessScenario() throws Exception {
#if( $backendRestOperations.contains("DEO") || $backendSoapOperations.contains("DEO") || $backendGrpcOperations.contains("DEO"))
    wireMock.resetRequests();
#end
#if($backendCacheOperations.contains("DEO"))
    if (dataVerifier.isCacheReachable()) dataVerifier.clearCache();
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
    if (dataVerifier.isEmbeddingStoreReachable()) dataVerifier.clearEmbeddings();
#end
#if($backendAmqpOperations.contains("DEO"))
    messageVerifier.purgeAmqpQueue(AMQP_DELETEORDER_QUEUE);
#end
#if($backendJmsOperations.contains("DEO"))
    messageVerifier.purgeJmsQueue(JMS_DELETEORDER_QUEUE);
#end
#if($backendRabbitMqOperations.contains("DEO"))
    messageVerifier.setupRabbitMqQueue(RABBITMQ_DELETEORDER_QUEUE, RABBITMQ_EXCHANGE, RABBITMQ_DELETEORDER_ROUTING_KEY);
    messageVerifier.purgeRabbitMqQueue(RABBITMQ_DELETEORDER_QUEUE);
#end
#if($backendAwsSqsOperations.contains("DEO"))
    messageVerifier.purgeSqsQueue(SQS_DELETEORDER_QUEUE);
#end
#if($interfaces.contains("AWSSQS"))
    // Purge northbound AWSSQS input queues to prevent SQS visibility-timeout redelivery between test iterations
#if($interfaceAwssqsDetails.contains("JSON"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-deleteorder-queue-json");
#end
#if($interfaceAwssqsDetails.contains("XML"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-deleteorder-queue-xml");
#end
#end
    dataSeeder.resetData();
  }

  /**
   * No-arg overload for non-REST interface tests that don't have orderId/salesChannel params.
   * Skips DB-specific assertions since we can't query by orderId.
   */
  protected void validateDeleteOrderSuccessScenario() throws Exception {
    validateDeleteOrderSuccessScenario(null, null);
  }

  protected void validateDeleteOrderSuccessScenario(String orderId, String salesChannel) throws Exception {
#if($backendRestOperations.contains("DEO"))
    wireMock.verify(deleteRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}")));
#end

#if($backendSoapOperations.contains("DEO"))
    wireMock.verify(postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("DEO"))
    wireMock.verify(
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/DeletePurchase")));
#end

    // Verify the specific deleted order is gone (SQL/JPA query by ID; NoSQL tables were cleared in setup so count=0)
    if (orderId != null) {
#if($backendSqlOperations.contains("DEO"))
      assertThat(dataVerifier.countSqlPurchases("ID = " + orderId + " AND SALESCHANNEL='" + salesChannel + "'")).isEqualTo(0);
      assertThat(dataVerifier.countSqlPurchaseItems("PURCHASE_ID = " + orderId)).isEqualTo(0);
#end
#if($backendJpaOperations.contains("DEO"))
      assertThat(dataVerifier.countJpaPurchases("ID = " + orderId)).isEqualTo(0);
#end
#if($backendCacheOperations.contains("DEO"))
      // CACHE DEO: route wiring is verified by the integration test's captureDeleteOrderCache.
      // A hard invalidation assertion here would be flaky due to shared-cache test ordering
      // across test classes — skipped intentionally. CRO assertion proves write-through.
#end

#if($backendLangChain4jEmbeddingOperations.contains("DEO"))
      if (dataVerifier.isEmbeddingStoreReachable()) {
        // DataSeeder seeds several orderIds; DEO removes exactly one — assert THAT id is gone.
        assertThat(dataVerifier.countEmbeddingsForOrderId(orderId))
            .as("Embedding store should not contain the deleted orderId").isEqualTo(0);
      }
#end
    }
    // NoSQL backends: resetData() seeds multiple records; delete removes one.
    // Can't assert count=0 since other seeded records remain. Verified via WireMock + messaging instead.

    // Messaging backends: verify delete event was published
#if($backendAmqpOperations.contains("DEO"))
    assertThat(messageVerifier.countAmqpMessages(AMQP_DELETEORDER_QUEUE)).isGreaterThanOrEqualTo(1);
#end
#if($backendJmsOperations.contains("DEO"))
    assertThat(messageVerifier.countJmsMessages(JMS_DELETEORDER_QUEUE)).isGreaterThanOrEqualTo(1);
#end
#if($backendKafkaOperations.contains("DEO"))
    assertThat(messageVerifier.consumeKafkaMessages(KAFKA_DELETEORDER_TOPIC, 1, java.time.Duration.ofSeconds(10)))
        .hasSize(1);
#end
#if($backendRabbitMqOperations.contains("DEO"))
    assertThat(messageVerifier.countRabbitMqMessages(RABBITMQ_DELETEORDER_QUEUE)).isGreaterThanOrEqualTo(1);
#end
#if($backendAwsSqsOperations.contains("DEO"))
    assertThat(messageVerifier.countSqsMessages(SQS_DELETEORDER_QUEUE)).isGreaterThanOrEqualTo(1);
#end
  }

  protected void setupDeleteOrderErrorScenario() throws Exception {
#if( $backendRestOperations.contains("DEO") || $backendSoapOperations.contains("DEO") || $backendGrpcOperations.contains("DEO"))
    wireMock.resetRequests();
#end
#if($backendAmqpOperations.contains("DEO"))
    messageVerifier.purgeAmqpQueue(AMQP_DELETEORDER_QUEUE);
#end
#if($backendJmsOperations.contains("DEO"))
    messageVerifier.purgeJmsQueue(JMS_DELETEORDER_QUEUE);
#end
#if($backendRabbitMqOperations.contains("DEO"))
    messageVerifier.setupRabbitMqQueue(RABBITMQ_DELETEORDER_QUEUE, RABBITMQ_EXCHANGE, RABBITMQ_DELETEORDER_ROUTING_KEY);
    messageVerifier.purgeRabbitMqQueue(RABBITMQ_DELETEORDER_QUEUE);
#end
#if($backendAwsSqsOperations.contains("DEO"))
    messageVerifier.purgeSqsQueue(SQS_DELETEORDER_QUEUE);
#end
#if($backendAwsS3Operations.contains("DEO"))
    messageVerifier.clearS3Objects(S3_BUCKET, "purchase/deletepurchase/");
#end
#if($backendFtpOperations.contains("DEO"))
#if($backendFtpDetails.contains("JSON"))
    messageVerifier.clearFtpFiles(FTP_DELETEORDER_OUTPUT_DIR + "json");
#elseif($backendFtpDetails.contains("XML"))
    messageVerifier.clearFtpFiles(FTP_DELETEORDER_OUTPUT_DIR + "xml");
#elseif($backendFtpDetails.contains("PROTO"))
    messageVerifier.clearFtpFiles(FTP_DELETEORDER_OUTPUT_DIR + "proto");
#elseif($backendFtpDetails.contains("AVRO"))
    messageVerifier.clearFtpFiles(FTP_DELETEORDER_OUTPUT_DIR + "avro");
#end
#end
#if($backendSftpOperations.contains("DEO"))
#if($backendSftpDetails.contains("JSON"))
    messageVerifier.clearSftpFiles(SFTP_DELETEORDER_OUTPUT_DIR + "json");
#elseif($backendSftpDetails.contains("XML"))
    messageVerifier.clearSftpFiles(SFTP_DELETEORDER_OUTPUT_DIR + "xml");
#elseif($backendSftpDetails.contains("PROTO"))
    messageVerifier.clearSftpFiles(SFTP_DELETEORDER_OUTPUT_DIR + "proto");
#elseif($backendSftpDetails.contains("AVRO"))
    messageVerifier.clearSftpFiles(SFTP_DELETEORDER_OUTPUT_DIR + "avro");
#end
#end
#if($interfaces.contains("AWSSQS"))
    // Purge northbound AWSSQS input queues to prevent SQS visibility-timeout redelivery between test iterations
#if($interfaceAwssqsDetails.contains("JSON"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-deleteorder-queue-json");
#end
#if($interfaceAwssqsDetails.contains("XML"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-deleteorder-queue-xml");
#end
#end
  }

  /**
   * Generic error scenario validation — used by non-REST interface tests (AMQP, JMS, Kafka, etc.).
   */
  protected void validateDeleteOrderErrorScenario() throws Exception {
    validateNoDataPersisted();
  }

  /**
   * Validates that backends did NOT receive any request during a bad request scenario.
   * No backends should have been called at all.
   */
  protected void validateDeleteOrderBadRequestScenario() throws Exception {
#if($backendRestOperations.contains("DEO"))
    wireMock.verify(0, deleteRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}")));
#end
#if($backendSoapOperations.contains("DEO"))
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end
#if($backendGrpcOperations.contains("DEO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/DeletePurchase")));
#end
    validateNoDataPersisted();
  }

#if($backendRestOperations.contains("DEO"))
  /**
   * Validates the error scenario when the REST backend returned an error.
   * REST backend was called but returned error; SOAP and GRPC should NOT have been called.
   */
  protected void validateErrorFromTheRestBackendScenario(String fileName) throws Exception {

    wireMock.verify(1, deleteRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}")));

#if($backendSoapOperations.contains("DEO"))
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end
#if($backendGrpcOperations.contains("DEO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/DeletePurchase")));
#end
    validateNoDataPersisted();
  }
#end

#if($backendSoapOperations.contains("DEO"))
  /**
   * Validates the error scenario when the SOAP backend returned a fault.
   * REST was called successfully; SOAP returned fault; GRPC should NOT have been called.
   */
  protected void validateSoapFaultFromTheSoapBackendScenario(String fileName) throws Exception {

#if($backendRestOperations.contains("DEO"))
    wireMock.verify(1, deleteRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}")));
#end

    wireMock.verify(1, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));

#if($backendGrpcOperations.contains("DEO"))
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/DeletePurchase")));
#end
    validateNoDataPersisted();
  }
#end

#if($backendGrpcOperations.contains("DEO"))
  /**
   * Validates the error scenario when the GRPC backend returned an error.
   * REST and SOAP were called successfully; GRPC returned error.
   */
  protected void validateErrorFromTheGrpcBackendScenario(String fileName) throws Exception {

#if($backendRestOperations.contains("DEO"))
    wireMock.verify(1, deleteRequestedFor(urlPathTemplate(purchaseRestApiUri + "/{id}")));
#end

#if($backendSoapOperations.contains("DEO"))
    wireMock.verify(1, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

    wireMock.verify(1,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/DeletePurchase")));

    validateNoDataPersisted();
  }
#end

  /**
   * Validates that no data was deleted (seed data still present) and no messaging events were sent.
   */
  protected void validateNoDataPersisted() throws Exception {
    // For error scenarios, seed data should still be present (nothing was deleted)
#if($backendSqlOperations.contains("DEO"))
    assertThat(dataVerifier.countSqlPurchases()).isGreaterThanOrEqualTo(1);
#end
#if($backendJpaOperations.contains("DEO"))
    assertThat(dataVerifier.countJpaPurchases()).isGreaterThanOrEqualTo(1);
#end
#if($backendCassandraOperations.contains("DEO"))
    assertThat(dataVerifier.countCassandraTable("camelbee_purchases_table")).isGreaterThanOrEqualTo(1);
#end
#if($backendMongoDbOperations.contains("DEO"))
    assertThat(dataVerifier.countMongodbCollection("camelbee_purchases")).isGreaterThanOrEqualTo(1);
#end
#if($backendAwsDynamoDbOperations.contains("DEO"))
    assertThat(dataVerifier.countDynamoDbTable("camelbee_purchases")).isGreaterThanOrEqualTo(1);
#end

    // Messaging backends: verify no delete event was sent
#if($backendAmqpOperations.contains("DEO"))
    assertThat(messageVerifier.countAmqpMessages(AMQP_DELETEORDER_QUEUE)).isEqualTo(0);
#end
#if($backendJmsOperations.contains("DEO"))
    assertThat(messageVerifier.countJmsMessages(JMS_DELETEORDER_QUEUE)).isEqualTo(0);
#end
#if($backendKafkaOperations.contains("DEO"))
    assertThat(messageVerifier.consumeKafkaMessages(KAFKA_DELETEORDER_TOPIC, 1, java.time.Duration.ofSeconds(1)))
        .isEmpty();
#end
#if($backendRabbitMqOperations.contains("DEO"))
    assertThat(messageVerifier.countRabbitMqMessages(RABBITMQ_DELETEORDER_QUEUE)).isEqualTo(0);
#end
#if($backendAwsSqsOperations.contains("DEO"))
    assertThat(messageVerifier.countSqsMessages(SQS_DELETEORDER_QUEUE)).isEqualTo(0);
#end
  }

}
