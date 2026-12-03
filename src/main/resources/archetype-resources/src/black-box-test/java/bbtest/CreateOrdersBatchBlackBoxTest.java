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
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO"))
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import com.github.tomakehurst.wiremock.client.WireMock;
#end

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CreateOrdersBatchBlackBoxTest extends BlackBoxTest {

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

#if($backendAmqpOperations.contains("CRO"))
## CRB splits into individual CRO calls, so messages land on createorder queues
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
  protected static final String S3_CREATEORDERSBATCH_PREFIX = "purchase/createpurchase/";
#end

#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO"))
  protected static WireMock wireMock;
  static {
    WireMock.configureFor("localhost", 8091);
    wireMock = new WireMock("localhost", 8091);
  }
#end

#if($backendRestOperations.contains("CRO"))
  protected String purchaseRestApiUri = "/purchase-service-api/purchases";
#end
#if($backendSoapOperations.contains("CRO"))
  protected String purchaseSoapApiUri = "/purchase-service-soap";
#end

  protected void setupCreateOrdersBatchSuccessScenario() throws Exception {
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO"))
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
#if($interfaces.contains("AWSSQS"))
    // Purge northbound AWSSQS input queues to prevent SQS visibility-timeout redelivery between test iterations
#if($interfaceAwssqsDetails.contains("JSON"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-createordersbatch-queue-json");
#end
#if($interfaceAwssqsDetails.contains("XML"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-createordersbatch-queue-xml");
#end
#end
  }

  protected void validateCreateOrdersBatchSuccessScenario() throws Exception {
    // Batch creates 3 orders
#if($backendRestOperations.contains("CRO"))
    wireMock.verify(3, postRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end
#if($backendSoapOperations.contains("CRO"))
    wireMock.verify(3, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end
#if($backendGrpcOperations.contains("CRO"))
    wireMock.verify(3, postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase")));
#end

#if($backendSqlOperations.contains("CRO"))
    assertThat(dataVerifier.countSqlPurchases()).isEqualTo(3);
    assertThat(dataVerifier.countSqlPurchaseItems()).isEqualTo(30);
#end
#if($backendJpaOperations.contains("CRO"))
    assertThat(dataVerifier.countJpaPurchases()).isEqualTo(3);
#end
#if($backendCassandraOperations.contains("CRO"))
    assertThat(dataVerifier.countCassandraTable("camelbee_purchases_table")).isEqualTo(3);
    assertThat(dataVerifier.countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(30);
#end
#if($backendMongoDbOperations.contains("CRO"))
    assertThat(dataVerifier.countMongodbCollection("camelbee_purchases")).isEqualTo(3);
    assertThat(dataVerifier.countMongodbItems("camelbee_purchases")).isEqualTo(30);
#end
#if($backendAwsDynamoDbOperations.contains("CRO"))
    assertThat(dataVerifier.countDynamoDbTable("camelbee_purchases")).isEqualTo(3);
    assertThat(dataVerifier.countAllDynamoDbEmbeddedItems("camelbee_purchases")).isEqualTo(30);
#end
#if($backendCacheOperations.contains("CRO"))
#if($backendsDetails.contains("REDIS") || $backendsDetails.contains("VALKEY") || $backendsDetails.contains("INFINISPAN"))
    // Verify write-through: cache should contain all 3 purchases after CRB.
    // Caffeine is in-JVM inside the app container and not reachable from bbtest — covered by integration tests.
    assertThat(dataVerifier.countCachedPurchases())
        .as("Cache should contain at least 3 purchases after CRB write-through")
        .isGreaterThanOrEqualTo(3);
#end
#end
#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    if (dataVerifier.isEmbeddingStoreReachable()) {
      assertThat(dataVerifier.countEmbeddings())
          .as("Embedding store should contain at least 3 vectors after CRB")
          .isGreaterThanOrEqualTo(3);
    }
#end

    // Messaging backends: verify messages were published (3 per batch)
#if($backendAmqpOperations.contains("CRO"))
    assertThat(messageVerifier.countAmqpMessages(AMQP_CREATEORDER_QUEUE)).isGreaterThanOrEqualTo(3);
#end
#if($backendJmsOperations.contains("CRO"))
    assertThat(messageVerifier.countJmsMessages(JMS_CREATEORDER_QUEUE)).isGreaterThanOrEqualTo(3);
#end
#if($backendKafkaOperations.contains("CRO"))
    assertThat(messageVerifier.consumeKafkaMessages(KAFKA_CREATEORDER_TOPIC, 3, java.time.Duration.ofSeconds(10)))
        .hasSize(3);
#end
#if($backendRabbitMqOperations.contains("CRO"))
    assertThat(messageVerifier.countRabbitMqMessages(RABBITMQ_CREATEORDER_QUEUE)).isGreaterThanOrEqualTo(3);
#end
#if($backendAwsSqsOperations.contains("CRO"))
    assertThat(messageVerifier.countSqsMessages(SQS_CREATEORDER_QUEUE)).isGreaterThanOrEqualTo(3);
#end
#if($backendAwsS3Operations.contains("CRO"))
    assertThat(messageVerifier.countS3Objects(S3_BUCKET, S3_CREATEORDERSBATCH_PREFIX)).isGreaterThanOrEqualTo(3);
#end
  }

  /**
   * Resets WireMock state before an error scenario test.
   */
  protected void setupCreateOrdersBatchErrorScenario() throws Exception {
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO"))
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
    messageVerifier.clearS3Objects(S3_BUCKET, S3_CREATEORDERSBATCH_PREFIX);
#end
#if($interfaces.contains("AWSSQS"))
    // Purge northbound AWSSQS input queues to prevent SQS visibility-timeout redelivery between test iterations
#if($interfaceAwssqsDetails.contains("JSON"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-createordersbatch-queue-json");
#end
#if($interfaceAwssqsDetails.contains("XML"))
    messageVerifier.purgeSqsQueue("${serviceName.toLowerCase()}-northbound-createordersbatch-queue-xml");
#end
#end
  }

  /**
   * Generic error scenario validation — used by non-REST interface tests (AMQP, JMS, Kafka, etc.).
   */
  protected void validateCreateOrdersBatchErrorScenario() throws Exception {
    validateNoDataPersisted();
  }

  /**
   * Validates that backends did NOT receive any request during a bad request scenario.
   * No backends should have been called at all.
   */
  protected void validateCreateOrdersBatchBadRequestScenario() throws Exception {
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
   * For batch, the first order triggers the error so REST is called 1 time.
   */
  protected void validateErrorFromTheRestBackendScenario(String fileName) throws Exception {

    wireMock.verify(1, postRequestedFor(urlEqualTo(purchaseRestApiUri)));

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
   * For batch, the first order triggers the error so each backend is called 1 time.
   */
  protected void validateSoapFaultFromTheSoapBackendScenario(String fileName) throws Exception {

#if($backendRestOperations.contains("CRO"))
    wireMock.verify(1, postRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end

    wireMock.verify(1, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));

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
   * For batch, the first order triggers the error so each backend is called 1 time.
   */
  protected void validateErrorFromTheGrpcBackendScenario(String fileName) throws Exception {

#if($backendRestOperations.contains("CRO"))
    wireMock.verify(1, postRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end

#if($backendSoapOperations.contains("CRO"))
    wireMock.verify(1, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

    wireMock.verify(1,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase")));

    validateNoDataPersisted();
  }
#end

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
#if($backendCacheOperations.contains("CRO"))
#if($backendsDetails.contains("REDIS") || $backendsDetails.contains("VALKEY") || $backendsDetails.contains("INFINISPAN"))
    assertThat(dataVerifier.countCachedPurchases()).isEqualTo(0);
#end
#end
#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    if (dataVerifier.isEmbeddingStoreReachable()) {
      assertThat(dataVerifier.countEmbeddings()).isEqualTo(0);
    }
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
#if($backendAwsS3Operations.contains("CRO"))
    assertThat(messageVerifier.countS3Objects(S3_BUCKET, S3_CREATEORDERSBATCH_PREFIX)).isEqualTo(0);
#end
  }

}
