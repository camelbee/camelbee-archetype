#parse("/__ftp_flags_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils;

#if($backends.contains("AMQP"))
import org.apache.qpid.jms.JmsConnectionFactory;
#end
#if($backends.contains("JMS"))
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
#end
#if($backends.contains("KAFKA"))
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.ByteArrayDeserializer;
import org.apache.kafka.common.serialization.StringDeserializer;
#end
#if($backends.contains("MQTT"))
import org.eclipse.paho.mqttv5.client.MqttClient;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.eclipse.paho.mqttv5.client.IMqttToken;
import org.eclipse.paho.mqttv5.client.MqttCallback;
import org.eclipse.paho.mqttv5.client.MqttDisconnectResponse;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.eclipse.paho.mqttv5.common.MqttMessage;
import org.eclipse.paho.mqttv5.common.packet.MqttProperties;
#end
#if($backends.contains("RABBITMQ"))
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.GetResponse;
#end
#if($backends.contains("AWSSQS") || $interfaces.contains("AWSSQS"))
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import software.amazon.awssdk.services.sqs.model.PurgeQueueRequest;
#end
#if($backends.contains("AWSS3"))
#if(!$backends.contains("AWSSQS") && !$interfaces.contains("AWSSQS"))
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
#end
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.S3Object;
#end
#if($backends.contains("FILE") || $backends.contains("AWSS3"))
import java.nio.file.Files;
import java.nio.file.Path;
#end
#if($hasFtpBackend)
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
#end
#if($backends.contains("SFTP"))
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.SftpException;
#end
#if($backends.contains("AMQP") || $backends.contains("JMS"))
import jakarta.jms.BytesMessage;
import jakarta.jms.MessageConsumer;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;
#end
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Verifies messages published by producer routes to messaging backends.
 * Uses direct client connections to consume/check messages from queues, topics, buckets, and files.
 * Mirrors the verification logic from integration tests (captureXxx/verifyXxx mock endpoints).
 */
public class MessageVerifier implements AutoCloseable {

  private static final Logger log = LoggerFactory.getLogger(MessageVerifier.class);

#if($backends.contains("KAFKA"))
  // Unique per JVM run (fresh offsets each run), stable within run (iterations don't re-read)
  private static final String KAFKA_GROUP_ID = "bbtest-verifier-" + ProcessHandle.current().pid();
#end

#if($backends.contains("AMQP"))
  // --- AMQP (Apache Qpid) Verification ---

  private jakarta.jms.Connection amqpConnection;

  private jakarta.jms.Connection getAmqpConnection() throws Exception {
    if (amqpConnection == null) {
      JmsConnectionFactory factory = new JmsConnectionFactory("amqp://localhost:5672");
      factory.setUsername("camelbee");
      factory.setPassword("password");
      amqpConnection = factory.createConnection();
      amqpConnection.start();
    }
    return amqpConnection;
  }

  /**
   * Consumes a text message from an AMQP queue and returns its body.
   * Retries up to 10 seconds if the queue doesn't exist yet.
   */
  public String consumeAmqpTextMessage(String queueName) {
    long deadline = System.currentTimeMillis() + 10_000;
    while (System.currentTimeMillis() < deadline) {
      try {
        try (Session session = getAmqpConnection().createSession(false, Session.AUTO_ACKNOWLEDGE)) {
          MessageConsumer consumer = session.createConsumer(session.createQueue(queueName));
          jakarta.jms.Message message = consumer.receive(5000);
          if (message instanceof TextMessage textMessage) {
            return textMessage.getText();
          }
          return null;
        }
      } catch (Exception e) {
        if (e.getMessage() != null && e.getMessage().contains("not-found")) {
          log.debug("AMQP queue {} not found yet, retrying...", queueName);
          try { Thread.sleep(1000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
        } else {
          log.error("Failed to consume AMQP text message from {}: {}", queueName, e.getMessage());
          throw new RuntimeException(e);
        }
      }
    }
    log.warn("AMQP queue {} not found after timeout", queueName);
    return null;
  }

  /**
   * Consumes a binary message from an AMQP queue and returns its body.
   * Retries up to 10 seconds if the queue doesn't exist yet.
   */
  public byte[] consumeAmqpBinaryMessage(String queueName) {
    long deadline = System.currentTimeMillis() + 10_000;
    while (System.currentTimeMillis() < deadline) {
      try {
        try (Session session = getAmqpConnection().createSession(false, Session.AUTO_ACKNOWLEDGE)) {
          MessageConsumer consumer = session.createConsumer(session.createQueue(queueName));
          jakarta.jms.Message message = consumer.receive(5000);
          if (message instanceof BytesMessage bytesMessage) {
            byte[] body = new byte[(int) bytesMessage.getBodyLength()];
            bytesMessage.readBytes(body);
            return body;
          }
          return null;
        }
      } catch (Exception e) {
        if (e.getMessage() != null && e.getMessage().contains("not-found")) {
          log.debug("AMQP queue {} not found yet, retrying...", queueName);
          try { Thread.sleep(1000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
        } else {
          log.error("Failed to consume AMQP binary message from {}: {}", queueName, e.getMessage());
          throw new RuntimeException(e);
        }
      }
    }
    log.warn("AMQP queue {} not found after timeout", queueName);
    return null;
  }

  /**
   * Returns the count of messages available in an AMQP queue (non-destructive peek via JMS browse).
   * Retries up to 10 seconds to allow the queue to be created by the service.
   */
  public int countAmqpMessages(String queueName) {
    long deadline = System.currentTimeMillis() + 10_000;
    Exception lastException = null;
    while (System.currentTimeMillis() < deadline) {
      try {
        try (Session session = getAmqpConnection().createSession(false, Session.AUTO_ACKNOWLEDGE)) {
          jakarta.jms.QueueBrowser browser = session.createBrowser(session.createQueue(queueName));
          int count = 0;
          var enumeration = browser.getEnumeration();
          while (enumeration.hasMoreElements()) {
            enumeration.nextElement();
            count++;
          }
          return count;
        }
      } catch (Exception e) {
        lastException = e;
        if (e.getMessage() != null && e.getMessage().contains("not-found")) {
          log.debug("AMQP queue {} not found yet, retrying...", queueName);
          try { Thread.sleep(1000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
        } else {
          log.error("Failed to count AMQP messages in {}: {}", queueName, e.getMessage());
          throw new RuntimeException(e);
        }
      }
    }
    log.warn("AMQP queue {} not found after timeout, returning 0", queueName);
    return 0;
  }

  /**
   * Purges all messages from an AMQP queue.
   */
  public void purgeAmqpQueue(String queueName) {
    try {
      try (Session session = getAmqpConnection().createSession(false, Session.AUTO_ACKNOWLEDGE)) {
        MessageConsumer consumer = session.createConsumer(session.createQueue(queueName));
        while (consumer.receive(500) != null) {
          // drain
        }
      }
    } catch (Exception e) {
      if (e.getMessage() != null && e.getMessage().contains("not-found")) {
        log.debug("AMQP queue {} does not exist yet, nothing to purge", queueName);
      } else {
        log.error("Failed to purge AMQP queue {}: {}", queueName, e.getMessage());
      }
    }
  }
#end

#if($backends.contains("JMS"))
  // --- JMS (Apache ActiveMQ Artemis) Verification ---

  private jakarta.jms.Connection jmsConnection;

  private jakarta.jms.Connection getJmsConnection() throws Exception {
    if (jmsConnection == null) {
      ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");
      factory.setUser("artemis");
      factory.setPassword("artemis");
      jmsConnection = factory.createConnection();
      jmsConnection.start();
    }
    return jmsConnection;
  }

  /**
   * Consumes a text message from a JMS queue and returns its body.
   */
  public String consumeJmsTextMessage(String queueName) {
    try {
      try (Session session = getJmsConnection().createSession(false, Session.AUTO_ACKNOWLEDGE)) {
        MessageConsumer consumer = session.createConsumer(session.createQueue(queueName));
        jakarta.jms.Message message = consumer.receive(5000);
        if (message instanceof TextMessage textMessage) {
          return textMessage.getText();
        }
        return null;
      }
    } catch (Exception e) {
      log.error("Failed to consume JMS text message from {}: {}", queueName, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Consumes a binary message from a JMS queue and returns its body.
   */
  public byte[] consumeJmsBinaryMessage(String queueName) {
    try {
      try (Session session = getJmsConnection().createSession(false, Session.AUTO_ACKNOWLEDGE)) {
        MessageConsumer consumer = session.createConsumer(session.createQueue(queueName));
        jakarta.jms.Message message = consumer.receive(5000);
        if (message instanceof BytesMessage bytesMessage) {
          byte[] body = new byte[(int) bytesMessage.getBodyLength()];
          bytesMessage.readBytes(body);
          return body;
        }
        return null;
      }
    } catch (Exception e) {
      log.error("Failed to consume JMS binary message from {}: {}", queueName, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Returns the count of messages available in a JMS queue.
   */
  public int countJmsMessages(String queueName) {
    long deadline = System.currentTimeMillis() + 10_000;
    Exception lastException = null;
    while (System.currentTimeMillis() < deadline) {
      try {
        try (Session session = getJmsConnection().createSession(false, Session.AUTO_ACKNOWLEDGE)) {
          jakarta.jms.QueueBrowser browser = session.createBrowser(session.createQueue(queueName));
          int count = 0;
          var enumeration = browser.getEnumeration();
          while (enumeration.hasMoreElements()) {
            enumeration.nextElement();
            count++;
          }
          return count;
        }
      } catch (Exception e) {
        lastException = e;
        if (e.getMessage() != null && e.getMessage().contains("not-found")) {
          log.debug("JMS queue {} not found yet, retrying...", queueName);
          try { Thread.sleep(1000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
        } else {
          log.error("Failed to count JMS messages in {}: {}", queueName, e.getMessage());
          throw new RuntimeException(e);
        }
      }
    }
    log.warn("JMS queue {} not found after timeout, returning 0", queueName);
    return 0;
  }

  /**
   * Purges all messages from a JMS queue.
   */
  public void purgeJmsQueue(String queueName) {
    try {
      try (Session session = getJmsConnection().createSession(false, Session.AUTO_ACKNOWLEDGE)) {
        MessageConsumer consumer = session.createConsumer(session.createQueue(queueName));
        while (consumer.receive(500) != null) {
          // drain
        }
      }
    } catch (Exception e) {
      if (e.getMessage() != null && e.getMessage().contains("not-found")) {
        log.debug("JMS queue {} does not exist yet, nothing to purge", queueName);
      } else {
        log.error("Failed to purge JMS queue {}: {}", queueName, e.getMessage());
      }
    }
  }
#end

#if($backends.contains("KAFKA"))
  // --- Kafka Verification ---

  private KafkaConsumer<String, String> kafkaTextConsumer;
  private String kafkaTextConsumerTopic;
  private KafkaConsumer<String, byte[]> kafkaBinaryConsumer;
  private String kafkaBinaryConsumerTopic;

  private KafkaConsumer<String, String> getKafkaTextConsumer(String topic) {
    if (kafkaTextConsumer == null) {
      Properties props = new Properties();
      props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
      props.put(ConsumerConfig.GROUP_ID_CONFIG, KAFKA_GROUP_ID);
      props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
      props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
      props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
      props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
      kafkaTextConsumer = new KafkaConsumer<>(props);
    }
    if (!topic.equals(kafkaTextConsumerTopic)) {
      kafkaTextConsumer.subscribe(Collections.singletonList(topic));
      kafkaTextConsumerTopic = topic;
    }
    return kafkaTextConsumer;
  }

  private KafkaConsumer<String, byte[]> getKafkaBinaryConsumer(String topic) {
    if (kafkaBinaryConsumer == null) {
      Properties props = new Properties();
      props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
      props.put(ConsumerConfig.GROUP_ID_CONFIG, KAFKA_GROUP_ID);
      props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
      props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
      props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
      props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ByteArrayDeserializer.class.getName());
      kafkaBinaryConsumer = new KafkaConsumer<>(props);
    }
    if (!topic.equals(kafkaBinaryConsumerTopic)) {
      kafkaBinaryConsumer.subscribe(Collections.singletonList(topic));
      kafkaBinaryConsumerTopic = topic;
    }
    return kafkaBinaryConsumer;
  }

  /**
   * Consumes messages from a Kafka topic and returns their string values.
   */
  public List<String> consumeKafkaMessages(String topic, int expectedCount, Duration timeout) {
    List<String> messages = new ArrayList<>();
    try {
      KafkaConsumer<String, String> consumer = getKafkaTextConsumer(topic);
      long deadline = System.currentTimeMillis() + timeout.toMillis();
      while (messages.size() < expectedCount && System.currentTimeMillis() < deadline) {
        ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));
        for (ConsumerRecord<String, String> record : records) {
          messages.add(record.value());
        }
      }
      consumer.commitSync();
    } catch (Exception e) {
      log.error("Failed to consume Kafka messages from {}: {}", topic, e.getMessage());
      throw new RuntimeException(e);
    }
    return messages;
  }

  /**
   * Consumes binary messages from a Kafka topic and returns their byte values.
   */
  public List<byte[]> consumeKafkaBinaryMessages(String topic, int expectedCount, Duration timeout) {
    List<byte[]> messages = new ArrayList<>();
    try {
      KafkaConsumer<String, byte[]> consumer = getKafkaBinaryConsumer(topic);
      long deadline = System.currentTimeMillis() + timeout.toMillis();
      while (messages.size() < expectedCount && System.currentTimeMillis() < deadline) {
        ConsumerRecords<String, byte[]> records = consumer.poll(Duration.ofMillis(500));
        for (ConsumerRecord<String, byte[]> record : records) {
          messages.add(record.value());
        }
      }
      consumer.commitSync();
    } catch (Exception e) {
      log.error("Failed to consume Kafka binary messages from {}: {}", topic, e.getMessage());
      throw new RuntimeException(e);
    }
    return messages;
  }

#if($backendKafkaDetails.contains("SCHEMAREGISTRY") && $backendKafkaDetails.contains("AVRO"))
  /**
   * Consumes Schema Registry-encoded Avro messages from a Kafka topic via
   * Apicurio's AvroKafkaDeserializer. SR support in this archetype is Avro-only:
   * Apicurio's JSON Schema parser does not auto-derive schemas from POJOs, and
   * Apicurio's Protobuf serdes are incompatible with protobuf-java 4.x.
   * The targetType is embedded in the writer schema when specific-avro-reader=true.
   */
  @SuppressWarnings({"rawtypes", "unchecked"})
  public List<Object> consumeKafkaSchemaRegistryMessages(String topic, Class<?> targetType,
                                                        int expectedCount, Duration timeout) {
    if (!topic.endsWith("-avro")) {
      throw new IllegalArgumentException(
          "Topic " + topic + " has no -avro suffix; SR consume in this archetype is Avro-only");
    }
    var props = new java.util.Properties();
    props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
    props.put(ConsumerConfig.GROUP_ID_CONFIG, KAFKA_GROUP_ID + "-sr-" + System.nanoTime());
    props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
    props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
    props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
    props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, "io.apicurio.registry.serde.avro.AvroKafkaDeserializer");
    props.put("apicurio.registry.url",
        System.getenv().getOrDefault("KAFKA_SCHEMA_REGISTRY_URL", "http://localhost:8081/apis/registry/v2"));
    props.put("apicurio.registry.use-specific-avro-reader", "true");

    List<Object> messages = new ArrayList<>();
    try (KafkaConsumer<String, Object> consumer = new KafkaConsumer<>(props)) {
      consumer.subscribe(Collections.singletonList(topic));
      long deadline = System.currentTimeMillis() + timeout.toMillis();
      while (messages.size() < expectedCount && System.currentTimeMillis() < deadline) {
        ConsumerRecords<String, Object> records = consumer.poll(Duration.ofMillis(500));
        for (ConsumerRecord<String, Object> record : records) {
          messages.add(record.value());
        }
      }
      consumer.commitSync();
    } catch (Exception e) {
      log.error("Failed to consume Kafka SR messages from {}: {}", topic, e.getMessage());
      throw new RuntimeException(e);
    }
    return messages;
  }
#end
#end

#if($backends.contains("MQTT"))
  // --- MQTT Verification ---

  private MqttClient mqttSubscriberClient;
  private final List<byte[]> mqttCollectedMessages = new CopyOnWriteArrayList<>();

  /**
   * Starts a background MQTT subscriber that collects messages.
   * Must be called BEFORE the test sends a request, since MQTT is pub/sub (no message retention).
   */
  public void startMqttSubscriber(String topic) {
    mqttCollectedMessages.clear();
    try {
      mqttSubscriberClient = new MqttClient("tcp://localhost:1883", "bbtest-mqtt-" + System.currentTimeMillis());
      MqttConnectionOptions options = new MqttConnectionOptions();
      options.setCleanStart(true);
      mqttSubscriberClient.setCallback(new MqttCallback() {
        @Override
        public void disconnected(MqttDisconnectResponse response) {}
        @Override
        public void mqttErrorOccurred(MqttException exception) {}
        @Override
        public void messageArrived(String t, MqttMessage message) {
          mqttCollectedMessages.add(message.getPayload());
        }
        @Override
        public void deliveryComplete(IMqttToken token) {}
        @Override
        public void connectComplete(boolean reconnect, String serverURI) {}
        @Override
        public void authPacketArrived(int reasonCode, MqttProperties properties) {}
      });
      mqttSubscriberClient.connect(options);
      mqttSubscriberClient.subscribe(topic, 1);
    } catch (Exception e) {
      log.error("Failed to start MQTT subscriber for {}: {}", topic, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Returns collected MQTT messages and stops the subscriber.
   */
  public List<byte[]> stopMqttSubscriberAndGetMessages() {
    try {
      if (mqttSubscriberClient != null && mqttSubscriberClient.isConnected()) {
        mqttSubscriberClient.disconnect();
        mqttSubscriberClient.close();
      }
    } catch (Exception e) {
      log.error("Failed to stop MQTT subscriber: {}", e.getMessage());
    }
    return new ArrayList<>(mqttCollectedMessages);
  }
#end

#if($backends.contains("RABBITMQ"))
  // --- RabbitMQ Verification ---

  private Connection rabbitMqConnection;

  private Connection getRabbitMqConnection() throws Exception {
    if (rabbitMqConnection == null || !rabbitMqConnection.isOpen()) {
      ConnectionFactory factory = new ConnectionFactory();
      factory.setHost("localhost");
      factory.setPort(5674);
      factory.setUsername("guest");
      factory.setPassword("guest");
      rabbitMqConnection = factory.newConnection();
    }
    return rabbitMqConnection;
  }

  /**
   * Declares a durable queue and binds it to the exchange with the given routing key.
   * Must be called BEFORE the test sends a request, so messages are captured.
   */
  public void setupRabbitMqQueue(String queueName, String exchangeName, String routingKey) {
    try {
      try (Channel channel = getRabbitMqConnection().createChannel()) {
        channel.queueDeclare(queueName, true, false, false, null);
        channel.queueBind(queueName, exchangeName, routingKey);
      }
    } catch (Exception e) {
      log.error("Failed to setup RabbitMQ queue {} -> {}/{}: {}", queueName, exchangeName, routingKey, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Consumes a text message from a RabbitMQ queue and returns its body.
   */
  public String consumeRabbitMqTextMessage(String queueName) {
    try {
      try (Channel channel = getRabbitMqConnection().createChannel()) {
        GetResponse response = channel.basicGet(queueName, true);
        if (response != null) {
          return new String(response.getBody(), java.nio.charset.StandardCharsets.UTF_8);
        }
        return null;
      }
    } catch (Exception e) {
      log.error("Failed to consume RabbitMQ text message from {}: {}", queueName, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Consumes a binary message from a RabbitMQ queue and returns its body.
   */
  public byte[] consumeRabbitMqBinaryMessage(String queueName) {
    try {
      try (Channel channel = getRabbitMqConnection().createChannel()) {
        GetResponse response = channel.basicGet(queueName, true);
        if (response != null) {
          return response.getBody();
        }
        return null;
      }
    } catch (Exception e) {
      log.error("Failed to consume RabbitMQ binary message from {}: {}", queueName, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Returns the count of messages in a RabbitMQ queue.
   */
  public int countRabbitMqMessages(String queueName) {
    try {
      try (Channel channel = getRabbitMqConnection().createChannel()) {
        return channel.queueDeclarePassive(queueName).getMessageCount();
      }
    } catch (Exception e) {
      log.error("Failed to count RabbitMQ messages in {}: {}", queueName, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Purges all messages from a RabbitMQ queue.
   */
  public void purgeRabbitMqQueue(String queueName) {
    try {
      try (Channel channel = getRabbitMqConnection().createChannel()) {
        channel.queuePurge(queueName);
      }
    } catch (Exception e) {
      log.error("Failed to purge RabbitMQ queue {}: {}", queueName, e.getMessage());
    }
  }
#end

#if($backends.contains("AWSSQS") || $interfaces.contains("AWSSQS"))
  // --- AWS SQS (LocalStack) Verification ---

  private SqsClient sqsClient;

  private SqsClient getSqsClient() {
    if (sqsClient == null) {
      sqsClient = SqsClient.builder()
          .endpointOverride(URI.create("http://localhost:4566"))
          .region(Region.US_EAST_1)
          .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("test", "test")))
          .build();
    }
    return sqsClient;
  }

  /**
   * Receives a message from an SQS queue and returns its body.
   */
  public String consumeSqsMessage(String queueName) {
    try {
      String queueUrl = getSqsClient().getQueueUrl(r -> r.queueName(queueName)).queueUrl();
      List<Message> messages = getSqsClient().receiveMessage(ReceiveMessageRequest.builder()
          .queueUrl(queueUrl)
          .maxNumberOfMessages(1)
          .waitTimeSeconds(5)
          .build()).messages();
      if (!messages.isEmpty()) {
        return messages.get(0).body();
      }
      return null;
    } catch (Exception e) {
      log.error("Failed to consume SQS message from {}: {}", queueName, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Returns the approximate count of messages in an SQS queue.
   */
  public int countSqsMessages(String queueName) {
    try {
      String queueUrl = getSqsClient().getQueueUrl(r -> r.queueName(queueName)).queueUrl();
      String count = getSqsClient().getQueueAttributes(r -> r.queueUrl(queueUrl)
          .attributeNamesWithStrings("ApproximateNumberOfMessages"))
          .attributesAsStrings().get("ApproximateNumberOfMessages");
      return Integer.parseInt(count);
    } catch (Exception e) {
      log.error("Failed to count SQS messages in {}: {}", queueName, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Purges all messages from an SQS queue.
   */
  public void purgeSqsQueue(String queueName) {
    try {
      String queueUrl = getSqsClient().getQueueUrl(r -> r.queueName(queueName)).queueUrl();
      getSqsClient().purgeQueue(PurgeQueueRequest.builder().queueUrl(queueUrl).build());
    } catch (Exception e) {
      log.error("Failed to purge SQS queue {}: {}", queueName, e.getMessage());
    }
  }
#end

#if($backends.contains("AWSS3"))
  // --- AWS S3 (LocalStack) Verification ---

  private S3Client s3Client;

  private S3Client getS3Client() {
    if (s3Client == null) {
      s3Client = S3Client.builder()
          .endpointOverride(URI.create("http://localhost:4566"))
          .region(Region.US_EAST_1)
          .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("test", "test")))
          .forcePathStyle(true)
          .build();
    }
    return s3Client;
  }

  /**
   * Counts the number of objects in an S3 bucket with a given prefix.
   */
  public int countS3Objects(String bucket, String prefix) {
    try {
      ListObjectsV2Response response = getS3Client().listObjectsV2(ListObjectsV2Request.builder()
          .bucket(bucket)
          .prefix(prefix)
          .build());
      return response.keyCount();
    } catch (Exception e) {
      log.error("Failed to count S3 objects in {}/{}: {}", bucket, prefix, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Lists the keys of objects in an S3 bucket with a given prefix.
   */
  public List<String> listS3ObjectKeys(String bucket, String prefix) {
    try {
      ListObjectsV2Response response = getS3Client().listObjectsV2(ListObjectsV2Request.builder()
          .bucket(bucket)
          .prefix(prefix)
          .build());
      return response.contents().stream().map(S3Object::key).toList();
    } catch (Exception e) {
      log.error("Failed to list S3 objects in {}/{}: {}", bucket, prefix, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Reads the content of the latest S3 object with the given prefix as a string.
   */
  public String readLatestS3Object(String bucket, String prefix) {
    try {
      List<S3Object> objects = getS3Client().listObjectsV2(ListObjectsV2Request.builder()
          .bucket(bucket).prefix(prefix).build()).contents();
      if (objects.isEmpty()) return null;
      S3Object latest = objects.stream()
          .max(java.util.Comparator.comparing(S3Object::lastModified)).orElse(null);
      if (latest == null) return null;
      ResponseInputStream<GetObjectResponse> response = getS3Client().getObject(
          GetObjectRequest.builder().bucket(bucket).key(latest.key()).build());
      return new String(response.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
    } catch (Exception e) {
      log.error("Failed to read S3 object in {}/{}: {}", bucket, prefix, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Reads the content of the latest S3 object with the given prefix as binary.
   */
  public byte[] readLatestS3ObjectBinary(String bucket, String prefix) {
    try {
      List<S3Object> objects = getS3Client().listObjectsV2(ListObjectsV2Request.builder()
          .bucket(bucket).prefix(prefix).build()).contents();
      if (objects.isEmpty()) return null;
      S3Object latest = objects.stream()
          .max(java.util.Comparator.comparing(S3Object::lastModified)).orElse(null);
      if (latest == null) return null;
      ResponseInputStream<GetObjectResponse> response = getS3Client().getObject(
          GetObjectRequest.builder().bucket(bucket).key(latest.key()).build());
      return response.readAllBytes();
    } catch (Exception e) {
      log.error("Failed to read S3 binary object in {}/{}: {}", bucket, prefix, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Deletes all S3 objects with the given prefix.
   */
  public void clearS3Objects(String bucket, String prefix) {
    try {
      ListObjectsV2Response response = getS3Client().listObjectsV2(ListObjectsV2Request.builder()
          .bucket(bucket).prefix(prefix).build());
      for (S3Object obj : response.contents()) {
        getS3Client().deleteObject(DeleteObjectRequest.builder()
            .bucket(bucket).key(obj.key()).build());
      }
    } catch (Exception e) {
      log.error("Failed to clear S3 objects in {}/{}: {}", bucket, prefix, e.getMessage());
    }
  }
#end

#if($hasFtpBackend)
  // --- FTP Backend Verification (real ftp-server container) ---

  private FTPClient connectFtp() {
    try {
      FTPClient client = new FTPClient();
      client.connect("localhost", 21);
      client.login("camelbee", "camelbee");
      client.enterLocalPassiveMode();
      client.setFileType(FTP.BINARY_FILE_TYPE);
      return client;
    } catch (Exception e) {
      log.error("Failed to connect to FTP: {}", e.getMessage());
      throw new RuntimeException(e);
    }
  }

  private void disconnectFtp(FTPClient client) {
    try {
      if (client != null && client.isConnected()) {
        client.logout();
        client.disconnect();
      }
    } catch (Exception e) {
      log.error("Failed to disconnect from FTP: {}", e.getMessage());
    }
  }

  /**
   * Counts the number of files in the given FTP output directory.
   */
  public int countFtpFiles(String remoteDir) {
    FTPClient client = connectFtp();
    try {
      FTPFile[] files = client.listFiles(remoteDir);
      return files == null ? 0 : (int) java.util.Arrays.stream(files).filter(FTPFile::isFile).count();
    } catch (Exception e) {
      log.error("Failed to count FTP files in {}: {}", remoteDir, e.getMessage());
      throw new RuntimeException(e);
    } finally {
      disconnectFtp(client);
    }
  }

  /**
   * Reads the content of the most recently modified file in the given FTP directory as a string.
   */
  public String readLatestFtpFile(String remoteDir) {
    byte[] content = readLatestFtpFileBinary(remoteDir);
    return content == null ? null : new String(content, java.nio.charset.StandardCharsets.UTF_8);
  }

  /**
   * Reads the content of the most recently modified file in the given FTP directory as binary.
   */
  public byte[] readLatestFtpFileBinary(String remoteDir) {
    FTPClient client = connectFtp();
    try {
      FTPFile[] files = client.listFiles(remoteDir);
      if (files == null || files.length == 0) {
        return null;
      }
      FTPFile latest = java.util.Arrays.stream(files)
          .filter(FTPFile::isFile)
          .max(java.util.Comparator.comparing(f -> f.getTimestamp().getTimeInMillis()))
          .orElse(null);
      if (latest == null) {
        return null;
      }
      try (var os = new java.io.ByteArrayOutputStream()) {
        client.retrieveFile(remoteDir + "/" + latest.getName(), os);
        return os.toByteArray();
      }
    } catch (Exception e) {
      log.error("Failed to read FTP file in {}: {}", remoteDir, e.getMessage());
      throw new RuntimeException(e);
    } finally {
      disconnectFtp(client);
    }
  }

  /**
   * Deletes all files in the given FTP directory, then keeps clearing until the directory
   * stays empty for a stability window — a file written by the app near the end of the
   * previous test can land AFTER a single clear (polling latency) and pollute the next test.
   */
  public void clearFtpFiles(String remoteDir) {
    try {
      for (int attempt = 0; attempt < 10; attempt++) {
        doClearFtpFiles(remoteDir);
        Thread.sleep(1200);
        if (countFtpFiles(remoteDir) == 0) {
          return;
        }
      }
      log.warn("FTP directory {} kept receiving files during clear — proceeding anyway", remoteDir);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private void doClearFtpFiles(String remoteDir) {
    FTPClient client = connectFtp();
    try {
      FTPFile[] files = client.listFiles(remoteDir);
      if (files != null) {
        for (FTPFile f : files) {
          if (f.isFile()) {
            client.deleteFile(remoteDir + "/" + f.getName());
          }
        }
      }
    } catch (Exception e) {
      log.error("Failed to clear FTP files in {}: {}", remoteDir, e.getMessage());
    } finally {
      disconnectFtp(client);
    }
  }
#end

#if($backends.contains("SFTP"))
  // --- SFTP Backend Verification (real sftp-server container, via JSch) ---

  private ChannelSftp connectSftp() {
    try {
      JSch jsch = new JSch();
      com.jcraft.jsch.Session session = jsch.getSession("camelbee", "localhost", 22);
      session.setPassword("camelbee");
      session.setConfig("StrictHostKeyChecking", "no");
      session.connect(10000);
      ChannelSftp channel = (ChannelSftp) session.openChannel("sftp");
      channel.connect(10000);
      return channel;
    } catch (Exception e) {
      log.error("Failed to connect to SFTP: {}", e.getMessage());
      throw new RuntimeException(e);
    }
  }

  private void disconnectSftp(ChannelSftp channel) {
    try {
      if (channel != null) {
        com.jcraft.jsch.Session session = channel.getSession();
        if (channel.isConnected()) {
          channel.disconnect();
        }
        if (session != null && session.isConnected()) {
          session.disconnect();
        }
      }
    } catch (Exception e) {
      log.error("Failed to disconnect from SFTP: {}", e.getMessage());
    }
  }

  @SuppressWarnings("unchecked")
  private List<com.jcraft.jsch.ChannelSftp.LsEntry> listSftpFiles(ChannelSftp channel, String remoteDir) throws SftpException {
    List<com.jcraft.jsch.ChannelSftp.LsEntry> entries = new ArrayList<>();
    java.util.Vector<?> ls;
    try {
      ls = channel.ls(remoteDir);
    } catch (SftpException e) {
      if (e.id == ChannelSftp.SSH_FX_NO_SUCH_FILE) {
        // output directories are created lazily by the first backend write —
        // a missing directory just means "no files yet" (lets Awaitility keep polling)
        return entries;
      }
      throw e;
    }
    for (Object o : ls) {
      var entry = (com.jcraft.jsch.ChannelSftp.LsEntry) o;
      if (!entry.getAttrs().isDir()) {
        entries.add(entry);
      }
    }
    return entries;
  }

  /**
   * Counts the number of files in the given SFTP output directory.
   */
  public int countSftpFiles(String remoteDir) {
    ChannelSftp channel = connectSftp();
    try {
      return listSftpFiles(channel, remoteDir).size();
    } catch (Exception e) {
      log.error("Failed to count SFTP files in {}: {}", remoteDir, e.getMessage());
      throw new RuntimeException(e);
    } finally {
      disconnectSftp(channel);
    }
  }

  /**
   * Reads the content of the most recently modified file in the given SFTP directory as a string.
   */
  public String readLatestSftpFile(String remoteDir) {
    byte[] content = readLatestSftpFileBinary(remoteDir);
    return content == null ? null : new String(content, java.nio.charset.StandardCharsets.UTF_8);
  }

  /**
   * Reads the content of the most recently modified file in the given SFTP directory as binary.
   */
  public byte[] readLatestSftpFileBinary(String remoteDir) {
    ChannelSftp channel = connectSftp();
    try {
      var entries = listSftpFiles(channel, remoteDir);
      if (entries.isEmpty()) {
        return null;
      }
      var latest = entries.stream()
          .max(java.util.Comparator.comparingInt(e -> e.getAttrs().getMTime()))
          .orElse(null);
      if (latest == null) {
        return null;
      }
      try (var os = new java.io.ByteArrayOutputStream()) {
        channel.get(remoteDir + "/" + latest.getFilename(), os);
        return os.toByteArray();
      }
    } catch (Exception e) {
      log.error("Failed to read SFTP file in {}: {}", remoteDir, e.getMessage());
      throw new RuntimeException(e);
    } finally {
      disconnectSftp(channel);
    }
  }

  /**
   * Deletes all files in the given SFTP directory, then keeps clearing until the directory
   * stays empty for a stability window (see clearFtpFiles for why).
   */
  public void clearSftpFiles(String remoteDir) {
    try {
      for (int attempt = 0; attempt < 10; attempt++) {
        doClearSftpFiles(remoteDir);
        Thread.sleep(1200);
        if (countSftpFiles(remoteDir) == 0) {
          return;
        }
      }
      log.warn("SFTP directory {} kept receiving files during clear — proceeding anyway", remoteDir);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private void doClearSftpFiles(String remoteDir) {
    ChannelSftp channel = connectSftp();
    try {
      for (var entry : listSftpFiles(channel, remoteDir)) {
        channel.rm(remoteDir + "/" + entry.getFilename());
      }
    } catch (Exception e) {
      log.error("Failed to clear SFTP files in {}: {}", remoteDir, e.getMessage());
    } finally {
      disconnectSftp(channel);
    }
  }
#end

#if($backends.contains("FILE"))
  // --- File Backend Verification ---

  /**
   * Counts the number of files in the given output directory.
   */
  public int countOutputFiles(String outputDir) {
    try {
      Path dir = Path.of(outputDir);
      if (!Files.exists(dir)) return 0;
      return (int) Files.list(dir).count();
    } catch (Exception e) {
      log.error("Failed to count files in {}: {}", outputDir, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Lists file names in the given output directory.
   */
  /**
   * Deletes all files in the given output directory.
   */
  public void clearOutputDir(String outputDir) {
    try {
      Path dir = Path.of(outputDir);
      if (Files.exists(dir)) {
        Files.list(dir).forEach(p -> {
          try { Files.deleteIfExists(p); }
          catch (Exception e) { log.error("Failed to delete {}: {}", p, e.getMessage()); }
        });
      }
    } catch (Exception e) {
      log.error("Failed to clear output dir {}: {}", outputDir, e.getMessage());
    }
  }

  public List<String> listOutputFiles(String outputDir) {
    try {
      Path dir = Path.of(outputDir);
      if (!Files.exists(dir)) return List.of();
      return Files.list(dir).map(p -> p.getFileName().toString()).toList();
    } catch (Exception e) {
      log.error("Failed to list files in {}: {}", outputDir, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Reads the content of the latest file in the output directory as a string.
   */
  public String readLatestOutputFile(String outputDir) {
    try {
      Path dir = Path.of(outputDir);
      if (!Files.exists(dir)) return null;
      return Files.list(dir)
          .max(java.util.Comparator.comparing(p -> {
            try { return Files.getLastModifiedTime(p); }
            catch (Exception e) { throw new RuntimeException(e); }
          }))
          .map(p -> {
            try { return Files.readString(p); }
            catch (Exception e) { throw new RuntimeException(e); }
          })
          .orElse(null);
    } catch (Exception e) {
      log.error("Failed to read latest file in {}: {}", outputDir, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Reads the content of the latest file in the output directory as binary.
   */
  public byte[] readLatestOutputFileBinary(String outputDir) {
    try {
      Path dir = Path.of(outputDir);
      if (!Files.exists(dir)) return null;
      return Files.list(dir)
          .max(java.util.Comparator.comparing(p -> {
            try { return Files.getLastModifiedTime(p); }
            catch (Exception e) { throw new RuntimeException(e); }
          }))
          .map(p -> {
            try { return Files.readAllBytes(p); }
            catch (Exception e) { throw new RuntimeException(e); }
          })
          .orElse(null);
    } catch (Exception e) {
      log.error("Failed to read latest binary file in {}: {}", outputDir, e.getMessage());
      throw new RuntimeException(e);
    }
  }
#end

  @Override
  public void close() {
#if($backends.contains("AMQP"))
    try { if (amqpConnection != null) amqpConnection.close(); }
    catch (Exception e) { log.error("Failed to close AMQP connection: {}", e.getMessage()); }
#end
#if($backends.contains("JMS"))
    try { if (jmsConnection != null) jmsConnection.close(); }
    catch (Exception e) { log.error("Failed to close JMS connection: {}", e.getMessage()); }
#end
#if($backends.contains("KAFKA"))
    try { if (kafkaTextConsumer != null) kafkaTextConsumer.close(); }
    catch (Exception e) { log.error("Failed to close Kafka text consumer: {}", e.getMessage()); }
    try { if (kafkaBinaryConsumer != null) kafkaBinaryConsumer.close(); }
    catch (Exception e) { log.error("Failed to close Kafka binary consumer: {}", e.getMessage()); }
#end
#if($backends.contains("RABBITMQ"))
    try { if (rabbitMqConnection != null && rabbitMqConnection.isOpen()) rabbitMqConnection.close(); }
    catch (Exception e) { log.error("Failed to close RabbitMQ connection: {}", e.getMessage()); }
#end
#if($backends.contains("AWSSQS") || $interfaces.contains("AWSSQS"))
    try { if (sqsClient != null) sqsClient.close(); }
    catch (Exception e) { log.error("Failed to close SQS client: {}", e.getMessage()); }
#end
#if($backends.contains("AWSS3"))
    try { if (s3Client != null) s3Client.close(); }
    catch (Exception e) { log.error("Failed to close S3 client: {}", e.getMessage()); }
#end
  }

}
