#parse("/__docker_compose_helper.vm")
#parse("/__dbvendor_variables.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils;

import java.util.HashMap;
import java.util.Map;
#if($backends.contains("SQL") || $backends.contains("JPA"))
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
#end
#if($backends.contains("CASSANDRA"))
import com.datastax.oss.driver.api.core.CqlSession;
import java.net.InetSocketAddress;
#end
#if($backends.contains("MONGODB"))
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import java.util.List;
#end
#if($backends.contains("AWSDYNAMODB"))
import tools.jackson.databind.ObjectMapper;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.DeleteItemRequest;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.ScanRequest;
import software.amazon.awssdk.services.dynamodb.model.ScanResponse;
import java.net.URI;
import java.util.ArrayList;
#end
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Seeds test data into backend databases for black-box tests.
 * Uses direct JDBC/driver connections (no Camel context required).
 * Mirrors the resetBeforeAll() logic from IntegrationTest.
 */
public class DataSeeder implements AutoCloseable {

  private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

  /**
   * Resets and seeds all backend databases with test data.
   */
  public void resetData() {
    log.info("Resetting and seeding test data...");

#if($backends.contains("SQL"))
    resetSqlData();
#end

#if($backends.contains("JPA"))
#if( $backendJpaVendor != $backendSqlVendor )
    resetJpaData();
#end
#end

#if($backends.contains("CASSANDRA"))
    resetCassandraData();
#end

#if($backends.contains("MONGODB"))
    resetMongodbData();
#end

#if($backends.contains("AWSDYNAMODB"))
    resetDynamoDbData();
#end

#if($backends.contains("LANGCHAIN4JEMBEDDING"))
#if($backendsDetails.contains("QDRANT") || $backendsDetails.contains("WEAVIATE") || $backendsDetails.contains("PGVECTOR"))
    resetEmbeddingStoreData();
#end
#end

    log.info("Test data seeding completed.");
  }

#if($backends.contains("LANGCHAIN4JEMBEDDING"))
#if($backendsDetails.contains("QDRANT") || $backendsDetails.contains("WEAVIATE") || $backendsDetails.contains("PGVECTOR"))
  private dev.langchain4j.store.embedding.EmbeddingStore<dev.langchain4j.data.segment.TextSegment> embeddingStore;

  private dev.langchain4j.model.embedding.EmbeddingModel embeddingModel;

  private dev.langchain4j.store.embedding.EmbeddingStore<dev.langchain4j.data.segment.TextSegment> getEmbeddingStore() {
    if (embeddingStore == null) {
#if($backendsDetails.contains("QDRANT"))
      embeddingStore = dev.langchain4j.store.embedding.qdrant.QdrantEmbeddingStore.builder()
          .host("localhost")
          .port(6334)
          .collectionName("${serviceName.toLowerCase()}-purchases")
          .build();
#elseif($backendsDetails.contains("WEAVIATE"))
      embeddingStore = dev.langchain4j.store.embedding.weaviate.WeaviateEmbeddingStore.builder()
          .scheme("http")
          .host("localhost:8087")
          .objectClass("Purchase")
          .avoidDups(true)
          .consistencyLevel("ALL")
          // Without this whitelist the client SILENTLY DROPS all segment metadata on add() —
          // seeded objects then carry no orderId, so the app's GEO/LSO lookups find nothing
          // (bbtest GEO returned 404, LSO counted 0). Must match LangChain4jEmbeddingConfig.
          .metadataKeys(java.util.List.of("orderId", "salesChannel"))
          .build();
#elseif($backendsDetails.contains("PGVECTOR"))
      embeddingStore = dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore.builder()
          .host("localhost")
          .port(5433)
          .database("vectordb")
          .user("postgres")
          .password("postgres")
          .table("embeddings")
          .dimension(384)
          .createTable(false)
          .build();
#end
    }
    return embeddingStore;
  }

  private dev.langchain4j.model.embedding.EmbeddingModel getEmbeddingModel() {
    if (embeddingModel == null) {
      embeddingModel = new dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel();
    }
    return embeddingModel;
  }

  /**
   * Seeds the vector store with the purchase ids the GEO/LSO bbtest scenarios fetch — the
   * embedding GEO route throws DataNotFoundException when an orderId has no stored segment.
   * The INMEMORY vendor is not seedable from the bbtest JVM (it lives inside the app container).
   * Segments are tagged with salesChannel "ONLINE" — the GEO/LSO bbtest success scenarios only
   * ever query with salesChannel "ONLINE", and the producer route's GEO/LSO filter requires both
   * orderId and salesChannel to match.
   */
  private void resetEmbeddingStoreData() {
    try {
#if($backendsDetails.contains("WEAVIATE"))
      // WeaviateEmbeddingStore.removeAll() only deletes one page of objects per call — loop
      // generously until the store is actually empty (see the itest IntegrationTest.java
      // equivalent for the full explanation).
      for (int i = 0; i < 100; i++) {
        getEmbeddingStore().removeAll();
      }
#else
      getEmbeddingStore().removeAll();
#end
    } catch (UnsupportedOperationException e) {
      // vendor store without removeAll support — seeding below still upserts the needed ids
    }
    for (String orderId : new String[] {"1", "2", "3"}) {
      var segment = dev.langchain4j.data.segment.TextSegment.from("Seeded purchase " + orderId,
          dev.langchain4j.data.document.Metadata.from("orderId", orderId).put("salesChannel", "ONLINE"));
      getEmbeddingStore().add(getEmbeddingModel().embed(segment).content(), segment);
    }
  }
#end
#end

#if($backends.contains("SQL") || $backends.contains("JPA"))
  private final Map<String, Connection> sqlSeederConnections = new HashMap<>();

  private Connection getOrCreateConnection(String jdbcUrl, String user, String password) throws Exception {
    Connection conn = sqlSeederConnections.get(jdbcUrl);
    if (conn != null && !conn.isClosed()) {
      return conn;
    }
    conn = DriverManager.getConnection(jdbcUrl, user, password);
    sqlSeederConnections.put(jdbcUrl, conn);
    return conn;
  }

  /** The standard SQL state for a transaction that was rolled back, such as by a deadlock. */
  private static final String DEADLOCK_SQL_STATE = "40001";
  private static final int MAX_ATTEMPTS = 3;

  private void executeSqlScript(String jdbcUrl, String user, String password, String scriptPath, boolean multiLineSupported) {
    String sql = readResource(scriptPath)
        .replaceAll("/\\*.*?\\*/", "")
        .replaceAll("--.*", "")
        .replaceAll("#.*", "");

    try {
      Connection conn = getOrCreateConnection(jdbcUrl, user, password);
      for (int attempt = 1; ; attempt++) {
        try {
          executeStatements(conn, sql, multiLineSupported);
          break;
        } catch (SQLException e) {
          // The application reads the same tables while they are reset. The script starts with
          // deleting everything, so it can simply run again.
          if (!DEADLOCK_SQL_STATE.equals(e.getSQLState()) || attempt == MAX_ATTEMPTS) {
            throw e;
          }
          log.warn("Deadlock in SQL script {}, trying again", scriptPath);
        }
      }
      log.info("Executed SQL script: {}", scriptPath);
    } catch (Exception e) {
      log.error("Failed to execute SQL script: {}", scriptPath, e);
      throw new RuntimeException("Failed to execute SQL script: " + scriptPath, e);
    }
  }

  private static void executeStatements(Connection conn, String sql, boolean multiLineSupported) throws SQLException {
    try (Statement stmt = conn.createStatement()) {
      if (multiLineSupported) {
        stmt.execute(sql);
      } else {
        for (String statement : sql.split(";")) {
          if (!statement.trim().isEmpty()) {
            stmt.execute(statement.trim());
          }
        }
      }
    }
  }
#end

#if($backends.contains("SQL"))
  private void resetSqlData() {
    log.info("Resetting SQL backend data (${backendSqlVendor})...");
#if($backendSqlVendor.equals("POSTGRESQL"))
    executeSqlScript("jdbc:postgresql://localhost:5432/CAMELBEE_DATABASE", "camelbee_user", "secret",
        "/backend/sql/reset-postgresql.sql", true);
#elseif($backendSqlVendor.equals("MYSQL"))
    executeSqlScript("jdbc:mysql://localhost:3307/CAMELBEE_DATABASE?allowPublicKeyRetrieval=true", "root", "secret",
        "/backend/sql/reset-mysql.sql", false);
#elseif($backendSqlVendor.equals("MARIADB"))
    executeSqlScript("jdbc:mariadb://localhost:3306/CAMELBEE_DATABASE", "root", "secret",
        "/backend/sql/reset-mariadb.sql", false);
#elseif($backendSqlVendor.equals("MSSQL"))
    executeSqlScript("jdbc:sqlserver://localhost:1433;databaseName=CAMELBEE_DATABASE;encrypt=false", "camelbee_user", "Str0ngP@ssw0rd2024!",
        "/backend/sql/reset-mssql.sql", true);
#elseif($backendSqlVendor.equals("ORACLE"))
    executeSqlScript("jdbc:oracle:thin:@//localhost:1521/FREEPDB1", "camelbee_user", "secret",
        "/backend/sql/reset-oracle.sql", false);
#elseif($backendSqlVendor.equals("DB2"))
    executeSqlScript("jdbc:db2://localhost:50000/CAMELDB", "camelbee_user", "secret",
        "/backend/sql/reset-db2.sql", false);
#end
  }
#end

#if($backends.contains("JPA"))
#if( $backendJpaVendor != $backendSqlVendor )
  private void resetJpaData() {
    log.info("Resetting JPA backend data (${backendJpaVendor})...");
#if($backendJpaVendor.equals("POSTGRESQL"))
    executeSqlScript("jdbc:postgresql://localhost:5432/CAMELBEE_DATABASE", "camelbee_user", "secret",
        "/backend/sql/reset-postgresql.sql", true);
#elseif($backendJpaVendor.equals("MYSQL"))
    executeSqlScript("jdbc:mysql://localhost:3307/CAMELBEE_DATABASE?allowPublicKeyRetrieval=true", "root", "secret",
        "/backend/sql/reset-mysql.sql", false);
#elseif($backendJpaVendor.equals("MARIADB"))
    executeSqlScript("jdbc:mariadb://localhost:3306/CAMELBEE_DATABASE", "root", "secret",
        "/backend/sql/reset-mariadb.sql", false);
#elseif($backendJpaVendor.equals("MSSQL"))
    executeSqlScript("jdbc:sqlserver://localhost:1433;databaseName=CAMELBEE_DATABASE;encrypt=false", "camelbee_user", "Str0ngP@ssw0rd2024!",
        "/backend/sql/reset-mssql.sql", true);
#elseif($backendJpaVendor.equals("ORACLE"))
    executeSqlScript("jdbc:oracle:thin:@//localhost:1521/FREEPDB1", "camelbee_user", "secret",
        "/backend/sql/reset-oracle.sql", false);
#elseif($backendJpaVendor.equals("DB2"))
    executeSqlScript("jdbc:db2://localhost:50000/CAMELDB", "camelbee_user", "secret",
        "/backend/sql/reset-db2.sql", false);
#end
  }
#end
#end

#if($backends.contains("CASSANDRA"))
  private CqlSession cassandraSeederSession;

  private CqlSession getCassandraSeederSession() {
    if (cassandraSeederSession != null && !cassandraSeederSession.isClosed()) {
      return cassandraSeederSession;
    }
    cassandraSeederSession = CqlSession.builder()
        .addContactPoint(new InetSocketAddress("localhost", 9042))
        .withLocalDatacenter("datacenter1")
        .withKeyspace("camelbee_database")
        .build();
    return cassandraSeederSession;
  }

  private void resetCassandraData() {
    log.info("Resetting Cassandra backend data...");
    try {
      CqlSession session = getCassandraSeederSession();
      String cqlScript = readResource("/backend/cassandra/reset-cassandra.cql")
          .replaceAll("/\\*.*?\\*/", "")
          .replaceAll("--.*", "");

      for (String statement : cqlScript.split(";")) {
        if (!statement.trim().isEmpty()) {
          session.execute(statement.trim());
        }
      }
      log.info("Cassandra data reset completed.");
    } catch (Exception e) {
      log.error("Failed to reset Cassandra data", e);
      throw new RuntimeException("Failed to reset Cassandra data", e);
    }
  }
#end

#if($backends.contains("MONGODB"))
  private MongoClient mongoSeederClient;

  private MongoClient getMongoSeederClient() {
    if (mongoSeederClient == null) {
      mongoSeederClient = MongoClients.create("mongodb://root:example@localhost:27017/?authSource=admin");
    }
    return mongoSeederClient;
  }

  private void resetMongodbData() {
    log.info("Resetting MongoDB backend data...");
    try {
      MongoDatabase db = getMongoSeederClient().getDatabase("camelbee");
      MongoCollection<Document> collection = db.getCollection("camelbee_purchases");

      // Remove all documents
      collection.deleteMany(new Document());

      // Read and insert seed data
      String json = readResource("/backend/mongodb/reset-mongodb.json");
      List<Document> purchases = Document.parse("{\"d\":" + json + "}").getList("d", Document.class);
      for (Document doc : purchases) {
        collection.insertOne(doc);
      }
      log.info("MongoDB data reset completed. Inserted {} documents.", purchases.size());
    } catch (Exception e) {
      log.error("Failed to reset MongoDB data", e);
      throw new RuntimeException("Failed to reset MongoDB data", e);
    }
  }
#end

#if($backends.contains("AWSDYNAMODB"))
  private DynamoDbClient dynamoDbSeederClient;

  private DynamoDbClient getDynamoDbSeederClient() {
    if (dynamoDbSeederClient == null) {
      dynamoDbSeederClient = DynamoDbClient.builder()
          .endpointOverride(URI.create("http://localhost:4566"))
          .region(Region.US_EAST_1)
          .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("test", "test")))
          .build();
    }
    return dynamoDbSeederClient;
  }

  @SuppressWarnings("unchecked")
  private void resetDynamoDbData() {
    log.info("Resetting DynamoDB backend data...");
    try {
      DynamoDbClient client = getDynamoDbSeederClient();
      String tableName = "camelbee_purchases";

      // Clear existing data
      ScanResponse scanResponse = client.scan(ScanRequest.builder().tableName(tableName).build());
      for (Map<String, AttributeValue> item : scanResponse.items()) {
        Map<String, AttributeValue> key = new HashMap<>();
        key.put("id", item.get("id"));
        client.deleteItem(DeleteItemRequest.builder().tableName(tableName).key(key).build());
      }

      // Read and insert seed data
      String json = readResource("/backend/awsdynamodb/reset-awsdynamodb.json");
      Map<String, Object> data = new ObjectMapper().readValue(json, Map.class);
      java.util.List<Map<String, Object>> purchases = (java.util.List<Map<String, Object>>) data.get("purchases");

      for (Map<String, Object> p : purchases) {
        Map<String, AttributeValue> item = new HashMap<>();
        for (Map.Entry<String, Object> entry : p.entrySet()) {
          if ("items".equals(entry.getKey())) {
            java.util.List<Map<String, Object>> itemsList = (java.util.List<Map<String, Object>>) entry.getValue();
            java.util.List<AttributeValue> ddbItems = new ArrayList<>();
            for (Map<String, Object> it : itemsList) {
              Map<String, AttributeValue> itemMap = new HashMap<>();
              for (Map.Entry<String, Object> ie : it.entrySet()) {
                if ("quantity".equals(ie.getKey()) || "price".equals(ie.getKey())) {
                  itemMap.put(ie.getKey(), AttributeValue.builder().n(String.valueOf(ie.getValue())).build());
                } else {
                  itemMap.put(ie.getKey(), AttributeValue.builder().s(String.valueOf(ie.getValue())).build());
                }
              }
              ddbItems.add(AttributeValue.builder().m(itemMap).build());
            }
            item.put("items", AttributeValue.builder().l(ddbItems).build());
          } else {
            item.put(entry.getKey(), AttributeValue.builder().s(String.valueOf(entry.getValue())).build());
          }
        }
        client.putItem(PutItemRequest.builder().tableName(tableName).item(item).build());
      }
      log.info("DynamoDB data reset completed. Inserted {} items.", purchases.size());
    } catch (Exception e) {
      log.error("Failed to reset DynamoDB data", e);
      throw new RuntimeException("Failed to reset DynamoDB data", e);
    }
  }
#end

  private String readResource(String path) {
    try (InputStream is = getClass().getResourceAsStream(path)) {
      if (is == null) {
        throw new RuntimeException("Resource not found: " + path);
      }
      return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new RuntimeException("Failed to read resource: " + path, e);
    }
  }

  @Override
  public void close() {
#if($backends.contains("SQL") || $backends.contains("JPA"))
    for (Connection conn : sqlSeederConnections.values()) {
      try {
        if (conn != null && !conn.isClosed())
          conn.close();
      } catch (Exception e) {
        log.error("Failed to close SQL seeder connection: {}", e.getMessage());
      }
    }
    sqlSeederConnections.clear();
#end
#if($backends.contains("CASSANDRA"))
    try { if (cassandraSeederSession != null && !cassandraSeederSession.isClosed()) cassandraSeederSession.close(); }
    catch (Exception e) { log.error("Failed to close Cassandra seeder session: {}", e.getMessage()); }
#end
#if($backends.contains("MONGODB"))
    try { if (mongoSeederClient != null) mongoSeederClient.close(); }
    catch (Exception e) { log.error("Failed to close MongoDB seeder client: {}", e.getMessage()); }
#end
#if($backends.contains("AWSDYNAMODB"))
    try { if (dynamoDbSeederClient != null) dynamoDbSeederClient.close(); }
    catch (Exception e) { log.error("Failed to close DynamoDB seeder client: {}", e.getMessage()); }
#end
  }
}
