#parse("/__docker_compose_helper.vm")
#parse("/__dbvendor_variables.vm")
#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.clients;

#if($interfaces.contains("SQL") || $interfaces.contains("JPA"))
import java.sql.Connection;
import java.sql.DriverManager;
 import java.sql.PreparedStatement;
import java.sql.Statement;
#end
#if($interfaces.contains("CASSANDRA"))
import com.datastax.oss.driver.api.core.CqlSession;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
#end
#if($interfaces.contains("MONGODB"))
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
#end
#if($interfaces.contains("AWSDYNAMODB"))
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
#end
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client helper for inserting records into databases to trigger consumer routes in black-box tests.
 * Inserts into the outbound events tables that the consumer routes poll.
 */
public class DatabaseClient {

  private static final Logger log = LoggerFactory.getLogger(DatabaseClient.class);

#if($interfaces.contains("SQL"))
  /**
   * Inserts a record into the SQL outbound events table to trigger the SQL consumer route.
   * Delegates to the binary overload — the payload column is BLOB/BYTEA/VARBINARY across all
   * supported vendors, and only the binary path uses a parameter binding that every JDBC driver
   * accepts (DB2 in particular rejects string-literal inserts into a BLOB column).
   */
  public void insertSqlOrderEvent(String transactionId, String eventType, String contentType, String payload) {
    insertSqlOrderEvent(transactionId, eventType, contentType, payload.getBytes(StandardCharsets.UTF_8));
  }

  /**
   * Inserts a binary (proto/avro) record into the SQL outbound events table to trigger the SQL consumer route.
   */
  public void insertSqlOrderEvent(String transactionId, String eventType, String contentType, byte[] payload) {
#if($interfaceSqlVendor.equals("POSTGRESQL"))
    String jdbcUrl = "jdbc:postgresql://localhost:5432/CAMELBEE_DATABASE";
    String user = "camelbee_user";
    String password = "secret";
    String schema = "camelbee_user";
#elseif($interfaceSqlVendor.equals("MYSQL"))
    String jdbcUrl = "jdbc:mysql://localhost:3307/CAMELBEE_DATABASE?allowPublicKeyRetrieval=true";
    String user = "root";
    String password = "secret";
    String schema = null;
#elseif($interfaceSqlVendor.equals("MARIADB"))
    String jdbcUrl = "jdbc:mariadb://localhost:3306/CAMELBEE_DATABASE";
    String user = "root";
    String password = "secret";
    String schema = null;
#elseif($interfaceSqlVendor.equals("MSSQL"))
    String jdbcUrl = "jdbc:sqlserver://localhost:1433;databaseName=CAMELBEE_DATABASE;encrypt=false";
    String user = "camelbee_user";
    String password = "Str0ngP@ssw0rd2024!";
    String schema = null;
#elseif($interfaceSqlVendor.equals("ORACLE"))
    String jdbcUrl = "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
    String user = "camelbee_user";
    String password = "secret";
    String schema = null;
#elseif($interfaceSqlVendor.equals("DB2"))
    String jdbcUrl = "jdbc:db2://localhost:50000/CAMELDB";
    String user = "db2inst1";
    String password = "secret";
    String schema = "CAMELBEE_USER";
#end
    try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password)) {
      if (schema != null) {
        try (Statement s = conn.createStatement()) {
#if($interfaceSqlVendor.equals("DB2"))
          s.execute("SET CURRENT SCHEMA = " + schema);
#else
          s.execute("SET search_path TO " + schema);
#end
        }
      }
      try (PreparedStatement ps = conn.prepareStatement(
          "INSERT INTO CAMELBEE_ORDER_EVENTS_OUTBOUND_SQL (transactionId, eventType, status, contentType, payload) VALUES (?, ?, 'READY', ?, ?)")) {
        ps.setString(1, transactionId);
        ps.setString(2, eventType);
        ps.setString(3, contentType);
        ps.setBytes(4, payload);
        ps.executeUpdate();
      }
      log.info("Inserted SQL order event (binary): {} {}", eventType, transactionId);
    } catch (Exception e) {
      throw new RuntimeException("Failed to insert SQL order event", e);
    }
  }
#end

#if($interfaces.contains("JPA"))
  /**
   * Inserts a record into the JPA outbound events table to trigger the JPA consumer route.
   * Delegates to the binary overload — the payload column is BLOB/BYTEA/VARBINARY across all
   * supported vendors, and only the binary path uses a parameter binding that every JDBC driver
   * accepts (DB2 in particular rejects string-literal inserts into a BLOB column).
   */
  public void insertJpaOrderEvent(String transactionId, String eventType, String contentType, String payload) {
    insertJpaOrderEvent(transactionId, eventType, contentType, payload.getBytes(StandardCharsets.UTF_8));
  }

  /**
   * Inserts a binary (proto/avro) record into the JPA outbound events table to trigger the JPA consumer route.
   */
  public void insertJpaOrderEvent(String transactionId, String eventType, String contentType, byte[] payload) {
#if($interfaceJpaVendor.equals("POSTGRESQL"))
    String jdbcUrl = "jdbc:postgresql://localhost:5432/CAMELBEE_DATABASE";
    String user = "camelbee_user";
    String password = "secret";
    String schema = "camelbee_user";
#elseif($interfaceJpaVendor.equals("MYSQL"))
    String jdbcUrl = "jdbc:mysql://localhost:3307/CAMELBEE_DATABASE?allowPublicKeyRetrieval=true";
    String user = "root";
    String password = "secret";
    String schema = null;
#elseif($interfaceJpaVendor.equals("MARIADB"))
    String jdbcUrl = "jdbc:mariadb://localhost:3306/CAMELBEE_DATABASE";
    String user = "root";
    String password = "secret";
    String schema = null;
#elseif($interfaceJpaVendor.equals("MSSQL"))
    String jdbcUrl = "jdbc:sqlserver://localhost:1433;databaseName=CAMELBEE_DATABASE;encrypt=false";
    String user = "camelbee_user";
    String password = "Str0ngP@ssw0rd2024!";
    String schema = null;
#elseif($interfaceJpaVendor.equals("ORACLE"))
    String jdbcUrl = "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
    String user = "camelbee_user";
    String password = "secret";
    String schema = null;
#elseif($interfaceJpaVendor.equals("DB2"))
    String jdbcUrl = "jdbc:db2://localhost:50000/CAMELDB";
    String user = "db2inst1";
    String password = "secret";
    String schema = "CAMELBEE_USER";
#end
    try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password)) {
      if (schema != null) {
        try (Statement s = conn.createStatement()) {
#if($interfaceJpaVendor.equals("DB2"))
          s.execute("SET CURRENT SCHEMA = " + schema);
#else
          s.execute("SET search_path TO " + schema);
#end
        }
      }
      try (PreparedStatement ps = conn.prepareStatement(
          "INSERT INTO CAMELBEE_ORDER_EVENTS_OUTBOUND_JPA (transactionId, eventType, status, contentType, payload) VALUES (?, ?, 'READY', ?, ?)")) {
        ps.setString(1, transactionId);
        ps.setString(2, eventType);
        ps.setString(3, contentType);
        ps.setBytes(4, payload);
        ps.executeUpdate();
      }
      log.info("Inserted JPA order event (binary): {} {}", eventType, transactionId);
    } catch (Exception e) {
      throw new RuntimeException("Failed to insert JPA order event", e);
    }
  }
#end

#if($interfaces.contains("CASSANDRA"))
  private static CqlSession cassandraSession;

  private static synchronized CqlSession getCassandraSession() {
    if (cassandraSession == null || cassandraSession.isClosed()) {
      cassandraSession = CqlSession.builder()
          .addContactPoint(new InetSocketAddress("localhost", 9042))
          .withLocalDatacenter("datacenter1")
          .withKeyspace("camelbee_database")
          .build();
    }
    return cassandraSession;
  }

  /**
   * Inserts a record into the Cassandra order_events table to trigger the Cassandra consumer route.
   */
  public void insertCassandraOrderEvent(String transactionId, String eventType, String contentType, String payload) {
    try {
      CqlSession session = getCassandraSession();
      var prepared = session.prepare(
          "INSERT INTO camelbee_order_events (id, transactionid, eventtype, status, contenttype, payload) VALUES (uuid(), ?, ?, 'READY', ?, ?)");
      session.execute(prepared.bind(
          transactionId,
          eventType,
          contentType,
          ByteBuffer.wrap(payload.getBytes(StandardCharsets.UTF_8))));
      log.info("Inserted Cassandra order event: {} {}", eventType, transactionId);
    } catch (Exception e) {
      throw new RuntimeException("Failed to insert Cassandra order event", e);
    }
  }
#end

#if($interfaces.contains("MONGODB"))
  /**
   * Inserts a document into the MongoDB order_events collection to trigger the MongoDB consumer route.
   */
  public void insertMongodbOrderEvent(String transactionId, String eventType, String contentType, String payload) {
    try (MongoClient client = MongoClients.create("mongodb://root:example@localhost:27017/?authSource=admin")) {
      MongoDatabase db = client.getDatabase("camelbee");
      Document doc = new Document()
          .append("transactionId", transactionId)
          .append("eventType", eventType)
          .append("status", "READY")
          .append("contentType", contentType)
          .append("payload", payload);
      db.getCollection("order_events").insertOne(doc);
      log.info("Inserted MongoDB order event: {} {}", eventType, transactionId);
    } catch (Exception e) {
      throw new RuntimeException("Failed to insert MongoDB order event", e);
    }
  }

  /**
   * Inserts a binary (proto/avro) document into the MongoDB order_events collection to trigger the MongoDB consumer route.
   */
  public void insertMongodbOrderEvent(String transactionId, String eventType, String contentType, byte[] payload) {
    try (MongoClient client = MongoClients.create("mongodb://root:example@localhost:27017/?authSource=admin")) {
      MongoDatabase db = client.getDatabase("camelbee");
      Document doc = new Document()
          .append("transactionId", transactionId)
          .append("eventType", eventType)
          .append("status", "READY")
          .append("contentType", contentType)
          .append("payload", payload);
      db.getCollection("order_events").insertOne(doc);
      log.info("Inserted MongoDB order event (binary): {} {}", eventType, transactionId);
    } catch (Exception e) {
      throw new RuntimeException("Failed to insert MongoDB order event", e);
    }
  }
#end

#if($interfaces.contains("AWSDYNAMODB"))
  /**
   * Inserts an item into the DynamoDB order_events table to trigger the DynamoDB consumer route.
   * Payload is stored as a binary attribute to match what the consumer route expects.
   */
  public void insertDynamoDbOrderEvent(String transactionId, String eventType, String contentType, byte[] payload) {
    try (DynamoDbClient client = DynamoDbClient.builder()
        .endpointOverride(URI.create("http://localhost:4566"))
        .region(Region.US_EAST_1)
        .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("test", "test")))
        .build()) {
      Map<String, AttributeValue> item = new HashMap<>();
      item.put("id", AttributeValue.builder().s(java.util.UUID.randomUUID().toString()).build());
      item.put("transactionId", AttributeValue.builder().s(transactionId).build());
      item.put("eventType", AttributeValue.builder().s(eventType).build());
      item.put("status", AttributeValue.builder().s("READY").build());
      item.put("contentType", AttributeValue.builder().s(contentType).build());
      item.put("payload", AttributeValue.builder().b(SdkBytes.fromByteArray(payload)).build());
      client.putItem(PutItemRequest.builder().tableName("camelbee_order_events").item(item).build());
      log.info("Inserted DynamoDB order event: {} {}", eventType, transactionId);
    } catch (Exception e) {
      throw new RuntimeException("Failed to insert DynamoDB order event", e);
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

#if($interfaces.contains("CASSANDRA"))
  /**
   * Inserts a binary (proto/avro) record into the Cassandra order_events table.
   */
  public void insertCassandraOrderEvent(String transactionId, String eventType, String contentType, byte[] payload) {
    try {
      CqlSession session = getCassandraSession();
      var prepared = session.prepare(
          "INSERT INTO camelbee_order_events (id, transactionid, eventtype, status, contenttype, payload) VALUES (uuid(), ?, ?, 'READY', ?, ?)");
      session.execute(prepared.bind(
          transactionId,
          eventType,
          contentType,
          ByteBuffer.wrap(payload)));
      log.info("Inserted Cassandra order event (binary): {} {}", eventType, transactionId);
    } catch (Exception e) {
      throw new RuntimeException("Failed to insert Cassandra order event", e);
    }
  }
#end
}
