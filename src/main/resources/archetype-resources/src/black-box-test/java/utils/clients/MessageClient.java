#parse("/__docker_compose_helper.vm")
#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.clients;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client helper for sending messages to queues/topics in black-box tests.
 * Provides methods for each messaging technology using native client libraries.
 */
public class MessageClient {

  private static final Logger log = LoggerFactory.getLogger(MessageClient.class);

#if($interfaces.contains("JMS"))
  /**
   * Sends a message to an ActiveMQ Artemis JMS queue.
   */
  public void sendJmsMessage(String queueName, String body, String transactionId) {
    try {
      var factory = new org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory("tcp://localhost:61616");
      try (var connection = factory.createConnection("artemis", "artemis");
           var session = connection.createSession(false, jakarta.jms.Session.AUTO_ACKNOWLEDGE)) {
        var queue = session.createQueue(queueName);
        var producer = session.createProducer(queue);
        var message = session.createTextMessage(body);
        if (transactionId != null) {
          message.setStringProperty("transactionId", transactionId);
        }
        producer.send(message);
        log.info("Sent JMS message to queue: {} with transactionId: {}", queueName, transactionId);
      }
    } catch (Exception e) {
      throw new RuntimeException("Failed to send JMS message to " + queueName, e);
    }
  }

  /**
   * Sends a binary message to an ActiveMQ Artemis JMS queue (for PROTO/AVRO formats).
   */
  public void sendJmsBinaryMessage(String queueName, byte[] body, String transactionId) {
    try {
      var factory = new org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory("tcp://localhost:61616");
      try (var connection = factory.createConnection("artemis", "artemis");
           var session = connection.createSession(false, jakarta.jms.Session.AUTO_ACKNOWLEDGE)) {
        var queue = session.createQueue(queueName);
        var producer = session.createProducer(queue);
        var message = session.createBytesMessage();
        message.writeBytes(body);
        if (transactionId != null) {
          message.setStringProperty("transactionId", transactionId);
        }
        producer.send(message);
        log.info("Sent JMS binary message to queue: {} with transactionId: {}", queueName, transactionId);
      }
    } catch (Exception e) {
      throw new RuntimeException("Failed to send JMS binary message to " + queueName, e);
    }
  }
#end

#if($interfaces.contains("AMQP"))
  /**
   * Sends a message to a Qpid AMQP queue.
   */
  public void sendAmqpMessage(String queueName, String body, String transactionId) {
    try {
      var factory = new org.apache.qpid.jms.JmsConnectionFactory("amqp://localhost:5672");
      factory.setUsername("camelbee");
      factory.setPassword("password");
      try (var connection = factory.createConnection();
           var session = connection.createSession(false, jakarta.jms.Session.AUTO_ACKNOWLEDGE)) {
        var queue = session.createQueue(queueName);
        var producer = session.createProducer(queue);
        var message = session.createTextMessage(body);
        if (transactionId != null) {
          message.setStringProperty("transactionId", transactionId);
        }
        producer.send(message);
        log.info("Sent AMQP message to queue: {} with transactionId: {}", queueName, transactionId);
      }
    } catch (Exception e) {
      throw new RuntimeException("Failed to send AMQP message to " + queueName, e);
    }
  }

  /**
   * Blocks until the message with the given transactionId has been dead-lettered, and removes it.
   *
   * <p>The AMQP consumer is transacted, so a failed exchange is rolled back and the broker
   * redelivers it until {@code maximumDeliveryAttempts} is reached, then moves it to the queue's
   * DLQ. Every one of those attempts calls the backends again. An error scenario that returns
   * before this point leaves the redeliveries running into the next test, after it has reset
   * WireMock - e.g. a CreateOrdersBatch test seeing 13 gRPC calls instead of 3.
   */
  public void awaitAmqpDeadLettered(String dlqName, String transactionId, long timeoutMs) {
    try {
      var factory = new org.apache.qpid.jms.JmsConnectionFactory("amqp://localhost:5672");
      factory.setUsername("camelbee");
      factory.setPassword("password");
      try (var connection = factory.createConnection();
           var session = connection.createSession(false, jakarta.jms.Session.AUTO_ACKNOWLEDGE)) {
        connection.start();
        var consumer = session.createConsumer(session.createQueue(dlqName),
            "transactionId = '" + transactionId + "'");
        if (consumer.receive(timeoutMs) == null) {
          throw new IllegalStateException("Message " + transactionId + " did not reach " + dlqName
              + " within " + timeoutMs + " ms");
        }
        log.info("Message {} dead-lettered to {}", transactionId, dlqName);
      }
    } catch (jakarta.jms.JMSException e) {
      throw new RuntimeException("Failed to read AMQP queue " + dlqName, e);
    }
  }

  /**
   * Sends a binary message to a Qpid AMQP queue (for PROTO/AVRO formats).
   */
  public void sendAmqpBinaryMessage(String queueName, byte[] body, String transactionId) {
    try {
      var factory = new org.apache.qpid.jms.JmsConnectionFactory("amqp://localhost:5672");
      factory.setUsername("camelbee");
      factory.setPassword("password");
      try (var connection = factory.createConnection();
           var session = connection.createSession(false, jakarta.jms.Session.AUTO_ACKNOWLEDGE)) {
        var queue = session.createQueue(queueName);
        var producer = session.createProducer(queue);
        var message = session.createBytesMessage();
        message.writeBytes(body);
        if (transactionId != null) {
          message.setStringProperty("transactionId", transactionId);
        }
        producer.send(message);
        log.info("Sent AMQP binary message to queue: {} with transactionId: {}", queueName, transactionId);
      }
    } catch (Exception e) {
      throw new RuntimeException("Failed to send AMQP binary message to " + queueName, e);
    }
  }
#end

#if($interfaces.contains("KAFKA"))
  /**
   * Sends a message to a Kafka topic.
   */
  public void sendKafkaMessage(String topic, String key, String body, String transactionId) {
    var props = new java.util.Properties();
    props.put("bootstrap.servers", "localhost:9092");
    props.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
    props.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer");
    try (var producer = new org.apache.kafka.clients.producer.KafkaProducer<String, String>(props)) {
      var record = new org.apache.kafka.clients.producer.ProducerRecord<>(topic, key, body);
      if (transactionId != null) {
        record.headers().add("transactionId", transactionId.getBytes(StandardCharsets.UTF_8));
      }
      producer.send(record).get();
      log.info("Sent Kafka message to topic: {} with transactionId: {}", topic, transactionId);
    } catch (Exception e) {
      throw new RuntimeException("Failed to send Kafka message to " + topic, e);
    }
  }

  /**
   * Sends a binary message to a Kafka topic (for PROTO/AVRO formats).
   */
  public void sendKafkaBinaryMessage(String topic, String key, byte[] body, String transactionId) {
    var props = new java.util.Properties();
    props.put("bootstrap.servers", "localhost:9092");
    props.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
    props.put("value.serializer", "org.apache.kafka.common.serialization.ByteArraySerializer");
    try (var producer = new org.apache.kafka.clients.producer.KafkaProducer<String, byte[]>(props)) {
      var record = new org.apache.kafka.clients.producer.ProducerRecord<>(topic, key, body);
      if (transactionId != null) {
        record.headers().add("transactionId", transactionId.getBytes(StandardCharsets.UTF_8));
      }
      producer.send(record).get();
      log.info("Sent Kafka binary message to topic: {} with transactionId: {}", topic, transactionId);
    } catch (Exception e) {
      throw new RuntimeException("Failed to send Kafka binary message to " + topic, e);
    }
  }

#if($interfaceKafkaDetails.contains("SCHEMAREGISTRY") && $interfaceKafkaDetails.contains("AVRO"))
  /**
   * Sends a typed Avro payload to a Kafka topic via Apicurio Schema Registry.
   * SR support in this archetype is Avro-only — Apicurio's JSON Schema parser
   * does not auto-derive schemas from POJOs, and Apicurio's Protobuf serdes are
   * incompatible with protobuf-java 4.x. Body must be an Avro SpecificRecord;
   * the serializer auto-registers the schema with the registry on first publish.
   */
  public void sendKafkaSchemaRegistryMessage(String topic, String key, Object payload, String transactionId) {
    if (!topic.endsWith("-avro")) {
      throw new IllegalArgumentException(
          "Topic " + topic + " has no -avro suffix; SR send in this archetype is Avro-only");
    }
    var props = new java.util.Properties();
    props.put("bootstrap.servers", "localhost:9092");
    props.put("apicurio.registry.url",
        System.getenv().getOrDefault("KAFKA_SCHEMA_REGISTRY_URL", "http://localhost:8081/apis/registry/v2"));
    props.put("apicurio.registry.auto-register", "true");
    props.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
    props.put("value.serializer", "io.apicurio.registry.serde.avro.AvroKafkaSerializer");

    try (var producer = new org.apache.kafka.clients.producer.KafkaProducer<String, Object>(props)) {
      var record = new org.apache.kafka.clients.producer.ProducerRecord<>(topic, key, payload);
      if (transactionId != null) {
        record.headers().add("transactionId", transactionId.getBytes(StandardCharsets.UTF_8));
      }
      producer.send(record).get();
      log.info("Sent Kafka SR message to topic: {} with transactionId: {}", topic, transactionId);
    } catch (Exception e) {
      throw new RuntimeException("Failed to send Kafka SR message to " + topic, e);
    }
  }
#end
#end

#if($interfaces.contains("MQTT"))
  /**
   * Sends a message to an MQTT topic.
   */
  public void sendMqttMessage(String topic, String body, String transactionId) {
    try {
      var client = new org.eclipse.paho.mqttv5.client.MqttClient("tcp://localhost:1883", "bbtest-" + System.currentTimeMillis());
      client.connect();
      var message = new org.eclipse.paho.mqttv5.common.MqttMessage(body.getBytes(StandardCharsets.UTF_8));
      message.setQos(1);
      if (transactionId != null) {
        var mqttProps = new org.eclipse.paho.mqttv5.common.packet.MqttProperties();
        mqttProps.setUserProperties(java.util.List.of(
            new org.eclipse.paho.mqttv5.common.packet.UserProperty("transactionId", transactionId)));
        message.setProperties(mqttProps);
      }
      client.publish(topic, message);
      client.disconnect();
      client.close();
      log.info("Sent MQTT message to topic: {} with transactionId: {}", topic, transactionId);
    } catch (Exception e) {
      throw new RuntimeException("Failed to send MQTT message to " + topic, e);
    }
  }

  /**
   * Sends a binary message to an MQTT topic (for PROTO/AVRO formats).
   */
  public void sendMqttBinaryMessage(String topic, byte[] body, String transactionId) {
    try {
      var client = new org.eclipse.paho.mqttv5.client.MqttClient("tcp://localhost:1883", "bbtest-" + System.currentTimeMillis());
      client.connect();
      var message = new org.eclipse.paho.mqttv5.common.MqttMessage(body);
      message.setQos(1);
      if (transactionId != null) {
        var mqttProps = new org.eclipse.paho.mqttv5.common.packet.MqttProperties();
        mqttProps.setUserProperties(java.util.List.of(
            new org.eclipse.paho.mqttv5.common.packet.UserProperty("transactionId", transactionId)));
        message.setProperties(mqttProps);
      }
      client.publish(topic, message);
      client.disconnect();
      client.close();
      log.info("Sent MQTT binary message to topic: {} with transactionId: {}", topic, transactionId);
    } catch (Exception e) {
      throw new RuntimeException("Failed to send MQTT binary message to " + topic, e);
    }
  }
#end

#if($interfaces.contains("RABBITMQ"))
  /**
   * Sends a message to a RabbitMQ exchange.
   */
  public void sendRabbitMqMessage(String exchange, String routingKey, String body, String transactionId) {
    try {
      var factory = new com.rabbitmq.client.ConnectionFactory();
      factory.setHost("localhost");
      factory.setPort(5674);
      factory.setUsername("guest");
      factory.setPassword("guest");
      try (var connection = factory.newConnection();
           var channel = connection.createChannel()) {
        com.rabbitmq.client.AMQP.BasicProperties props = null;
        if (transactionId != null) {
          var headers = new java.util.HashMap<String, Object>();
          headers.put("transactionId", transactionId);
          props = new com.rabbitmq.client.AMQP.BasicProperties.Builder().headers(headers).build();
        }
        channel.basicPublish(exchange, routingKey, props, body.getBytes(StandardCharsets.UTF_8));
        log.info("Sent RabbitMQ message to exchange: {} routingKey: {} with transactionId: {}", exchange, routingKey, transactionId);
      }
    } catch (Exception e) {
      throw new RuntimeException("Failed to send RabbitMQ message", e);
    }
  }

  /**
   * Sends a binary message to a RabbitMQ exchange (for PROTO/AVRO formats).
   */
  public void sendRabbitMqBinaryMessage(String exchange, String routingKey, byte[] body, String transactionId) {
    try {
      var factory = new com.rabbitmq.client.ConnectionFactory();
      factory.setHost("localhost");
      factory.setPort(5674);
      factory.setUsername("guest");
      factory.setPassword("guest");
      try (var connection = factory.newConnection();
           var channel = connection.createChannel()) {
        com.rabbitmq.client.AMQP.BasicProperties props = null;
        if (transactionId != null) {
          var headers = new java.util.HashMap<String, Object>();
          headers.put("transactionId", transactionId);
          props = new com.rabbitmq.client.AMQP.BasicProperties.Builder().headers(headers).build();
        }
        channel.basicPublish(exchange, routingKey, props, body);
        log.info("Sent RabbitMQ binary message to exchange: {} routingKey: {} with transactionId: {}", exchange, routingKey, transactionId);
      }
    } catch (Exception e) {
      throw new RuntimeException("Failed to send RabbitMQ binary message", e);
    }
  }
#end

#if($interfaces.contains("AWSSQS"))
  /**
   * Sends a message to an AWS SQS queue via LocalStack.
   */
  public void sendSqsMessage(String queueUrl, String body) {
    try (var client = software.amazon.awssdk.services.sqs.SqsClient.builder()
        .endpointOverride(java.net.URI.create("http://localhost:4566"))
        .region(software.amazon.awssdk.regions.Region.US_EAST_1)
        .credentialsProvider(software.amazon.awssdk.auth.credentials.StaticCredentialsProvider.create(
            software.amazon.awssdk.auth.credentials.AwsBasicCredentials.create("test", "test")))
        .build()) {
      client.sendMessage(software.amazon.awssdk.services.sqs.model.SendMessageRequest.builder()
          .queueUrl(queueUrl)
          .messageBody(body)
          .build());
      log.info("Sent SQS message to queue: {}", queueUrl);
    } catch (Exception e) {
      throw new RuntimeException("Failed to send SQS message to " + queueUrl, e);
    }
  }
#end

  public String readResource(String path) {
    try (InputStream is = getClass().getResourceAsStream(path)) {
      if (is == null) throw new RuntimeException("Resource not found: " + path);
      return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) { throw new RuntimeException(e); }
  }

  public byte[] readResourceBinary(String path) {
    try (InputStream is = getClass().getResourceAsStream(path)) {
      if (is == null) throw new RuntimeException("Resource not found: " + path);
      return is.readAllBytes();
    } catch (IOException e) { throw new RuntimeException(e); }
  }
}
