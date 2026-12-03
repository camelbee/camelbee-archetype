#parse("/__docker_compose_helper.vm")
#parse("/__dbvendor_variables.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils;

#if($backends.contains("SQL") || $backends.contains("JPA"))
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
#end
#if($backends.contains("CASSANDRA"))
import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.Row;
import java.net.InetSocketAddress;
#end
#if($backends.contains("MONGODB"))
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;
#end
#if($backends.contains("AWSDYNAMODB"))
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ScanRequest;
import software.amazon.awssdk.services.dynamodb.model.ScanResponse;
import java.net.URI;
#end
#if($backends.contains("CACHE") && ($backendsDetails.contains("REDIS") || $backendsDetails.contains("VALKEY")))
import redis.clients.jedis.Jedis;
#end
#if($backends.contains("CACHE") && $backendsDetails.contains("INFINISPAN"))
import org.infinispan.client.hotrod.RemoteCache;
import org.infinispan.client.hotrod.RemoteCacheManager;
import org.infinispan.client.hotrod.configuration.ConfigurationBuilder;
#end
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Verifies backend database state for black-box tests.
 * Uses direct JDBC/driver connections (no Camel context required).
 * Mirrors the query/count methods from IntegrationTest.
 *
 * <p>Connections are lazily initialized and reused across calls.
 * Call {@link #close()} (e.g. in {@code @AfterAll}) to release resources.</p>
 */
public class DataVerifier implements AutoCloseable {

  private static final Logger log = LoggerFactory.getLogger(DataVerifier.class);

#if($backends.contains("SQL") || $backends.contains("JPA"))
  private Connection sqlConnection;
#end

#if($backends.contains("SQL"))
  // --- SQL Backend Verification ---

#if($backendSqlVendor.equals("POSTGRESQL"))
  private static final String SQL_JDBC_URL = "jdbc:postgresql://localhost:5432/CAMELBEE_DATABASE";
  private static final String SQL_USER = "camelbee_user";
  private static final String SQL_PASSWORD = "secret";
  private static final String SQL_SCHEMA = "camelbee_user";
#elseif($backendSqlVendor.equals("MYSQL"))
  private static final String SQL_JDBC_URL = "jdbc:mysql://localhost:3307/CAMELBEE_DATABASE?allowPublicKeyRetrieval=true";
  private static final String SQL_USER = "root";
  private static final String SQL_PASSWORD = "secret";
  private static final String SQL_SCHEMA = null;
#elseif($backendSqlVendor.equals("MARIADB"))
  private static final String SQL_JDBC_URL = "jdbc:mariadb://localhost:3306/CAMELBEE_DATABASE";
  private static final String SQL_USER = "root";
  private static final String SQL_PASSWORD = "secret";
  private static final String SQL_SCHEMA = null;
#elseif($backendSqlVendor.equals("MSSQL"))
  private static final String SQL_JDBC_URL = "jdbc:sqlserver://localhost:1433;databaseName=CAMELBEE_DATABASE;encrypt=false";
  private static final String SQL_USER = "camelbee_user";
  private static final String SQL_PASSWORD = "Str0ngP@ssw0rd2024!";
  private static final String SQL_SCHEMA = null;
#elseif($backendSqlVendor.equals("ORACLE"))
  private static final String SQL_JDBC_URL = "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
  private static final String SQL_USER = "camelbee_user";
  private static final String SQL_PASSWORD = "secret";
  private static final String SQL_SCHEMA = null;
#elseif($backendSqlVendor.equals("DB2"))
  private static final String SQL_JDBC_URL = "jdbc:db2://localhost:50000/CAMELDB";
  private static final String SQL_USER = "camelbee_user";
  private static final String SQL_PASSWORD = "secret";
  private static final String SQL_SCHEMA = null;
#end



  public int countSqlPurchases() {
    return countTable(SQL_JDBC_URL, SQL_USER, SQL_PASSWORD, SQL_SCHEMA, "CAMELBEE_PURCHASES_TABLE_SQL", true);
  }

  public int countSqlPurchaseItems() {
    return countTable(SQL_JDBC_URL, SQL_USER, SQL_PASSWORD, SQL_SCHEMA, "CAMELBEE_PURCHASEITEMS_TABLE_SQL", true);
  }

  public int countSqlPurchases(String whereClause) {
    return countTableWhere(SQL_JDBC_URL, SQL_USER, SQL_PASSWORD, SQL_SCHEMA, "CAMELBEE_PURCHASES_TABLE_SQL", whereClause, true);
  }

  public int countSqlPurchaseItems(String whereClause) {
    return countTableWhere(SQL_JDBC_URL, SQL_USER, SQL_PASSWORD, SQL_SCHEMA, "CAMELBEE_PURCHASEITEMS_TABLE_SQL", whereClause, true);
  }

  public void clearSqlTables() {
    executeUpdate(SQL_JDBC_URL, SQL_USER, SQL_PASSWORD, SQL_SCHEMA, "DELETE FROM CAMELBEE_PURCHASEITEMS_TABLE_SQL", true);
    executeUpdate(SQL_JDBC_URL, SQL_USER, SQL_PASSWORD, SQL_SCHEMA, "DELETE FROM CAMELBEE_PURCHASES_TABLE_SQL", true);
  }
#end

#if($backends.contains("SQL") || $backends.contains("JPA"))
  private Connection jpaConnection;
#end

#if($backends.contains("JPA"))
  // --- JPA Backend Verification ---

#if($backendJpaVendor.equals("POSTGRESQL"))
  private static final String JPA_JDBC_URL = "jdbc:postgresql://localhost:5432/CAMELBEE_DATABASE";
  private static final String JPA_USER = "camelbee_user";
  private static final String JPA_PASSWORD = "secret";
  private static final String JPA_SCHEMA = "camelbee_user";
#elseif($backendJpaVendor.equals("MYSQL"))
  private static final String JPA_JDBC_URL = "jdbc:mysql://localhost:3307/CAMELBEE_DATABASE?allowPublicKeyRetrieval=true";
  private static final String JPA_USER = "root";
  private static final String JPA_PASSWORD = "secret";
  private static final String JPA_SCHEMA = null;
#elseif($backendJpaVendor.equals("MARIADB"))
  private static final String JPA_JDBC_URL = "jdbc:mariadb://localhost:3306/CAMELBEE_DATABASE";
  private static final String JPA_USER = "root";
  private static final String JPA_PASSWORD = "secret";
  private static final String JPA_SCHEMA = null;
#elseif($backendJpaVendor.equals("MSSQL"))
  private static final String JPA_JDBC_URL = "jdbc:sqlserver://localhost:1433;databaseName=CAMELBEE_DATABASE;encrypt=false";
  private static final String JPA_USER = "camelbee_user";
  private static final String JPA_PASSWORD = "Str0ngP@ssw0rd2024!";
  private static final String JPA_SCHEMA = null;
#elseif($backendJpaVendor.equals("ORACLE"))
  private static final String JPA_JDBC_URL = "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
  private static final String JPA_USER = "camelbee_user";
  private static final String JPA_PASSWORD = "secret";
  private static final String JPA_SCHEMA = null;
#elseif($backendJpaVendor.equals("DB2"))
  private static final String JPA_JDBC_URL = "jdbc:db2://localhost:50000/CAMELDB";
  private static final String JPA_USER = "camelbee_user";
  private static final String JPA_PASSWORD = "secret";
  private static final String JPA_SCHEMA = null;
#end

  public int countJpaPurchases() {
    return countTable(JPA_JDBC_URL, JPA_USER, JPA_PASSWORD, JPA_SCHEMA, "CAMELBEE_PURCHASES_TABLE_JPA", false);
  }

  public int countJpaPurchaseItems() {
    return countTable(JPA_JDBC_URL, JPA_USER, JPA_PASSWORD, JPA_SCHEMA, "CAMELBEE_PURCHASEITEMS_TABLE_JPA", false);
  }

  public int countJpaPurchases(String whereClause) {
    return countTableWhere(JPA_JDBC_URL, JPA_USER, JPA_PASSWORD, JPA_SCHEMA, "CAMELBEE_PURCHASES_TABLE_JPA", whereClause, false);
  }

  public void clearJpaTables() {
    executeUpdate(JPA_JDBC_URL, JPA_USER, JPA_PASSWORD, JPA_SCHEMA, "DELETE FROM CAMELBEE_PURCHASEITEMS_TABLE_JPA", false);
    executeUpdate(JPA_JDBC_URL, JPA_USER, JPA_PASSWORD, JPA_SCHEMA, "DELETE FROM CAMELBEE_PURCHASES_TABLE_JPA", false);
  }
#end

#if($backends.contains("SQL") || $backends.contains("JPA"))
  // --- Common JDBC helpers ---

  private Connection getOrCreateConnection(Connection cached, String jdbcUrl, String user, String password) throws Exception {
    if (cached != null && !cached.isClosed()) {
      return cached;
    }
    return DriverManager.getConnection(jdbcUrl, user, password);
  }

  private int countTable(String jdbcUrl, String user, String password, String schema, String tableName, boolean isSql) {
    String sql = "SELECT COUNT(*) FROM " + tableName;
    try {
      Connection conn = isSql
          ? (sqlConnection = getOrCreateConnection(sqlConnection, jdbcUrl, user, password))
          : (jpaConnection = getOrCreateConnection(jpaConnection, jdbcUrl, user, password));
      try (Statement stmt = conn.createStatement()) {
        if (schema != null) {
          stmt.execute("SET search_path TO " + schema);
        }
        ResultSet rs = stmt.executeQuery(sql);
        rs.next();
        return rs.getInt(1);
      }
    } catch (Exception e) {
      log.error("Failed to count table {}: {}", tableName, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  private int countTableWhere(String jdbcUrl, String user, String password, String schema, String tableName, String whereClause, boolean isSql) {
    String sql = "SELECT COUNT(*) FROM " + tableName + " WHERE " + whereClause;
    try {
      Connection conn = isSql
          ? (sqlConnection = getOrCreateConnection(sqlConnection, jdbcUrl, user, password))
          : (jpaConnection = getOrCreateConnection(jpaConnection, jdbcUrl, user, password));
      try (Statement stmt = conn.createStatement()) {
        if (schema != null) {
          stmt.execute("SET search_path TO " + schema);
        }
        ResultSet rs = stmt.executeQuery(sql);
        rs.next();
        return rs.getInt(1);
      }
    } catch (Exception e) {
      log.error("Failed to count table {} with where {}: {}", tableName, whereClause, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  private void executeUpdate(String jdbcUrl, String user, String password, String schema, String sql, boolean isSql) {
    try {
      Connection conn = isSql
          ? (sqlConnection = getOrCreateConnection(sqlConnection, jdbcUrl, user, password))
          : (jpaConnection = getOrCreateConnection(jpaConnection, jdbcUrl, user, password));
      try (Statement stmt = conn.createStatement()) {
        if (schema != null) {
          stmt.execute("SET search_path TO " + schema);
        }
        stmt.executeUpdate(sql);
      }
    } catch (Exception e) {
      log.error("Failed to execute SQL {}: {}", sql, e.getMessage());
      throw new RuntimeException(e);
    }
  }
#end

#if($backends.contains("CASSANDRA"))
  // --- Cassandra Backend Verification ---

  private CqlSession cassandraSession;

  private CqlSession getCassandraSession() {
    if (cassandraSession != null && !cassandraSession.isClosed()) {
      return cassandraSession;
    }
    cassandraSession = CqlSession.builder()
        .addContactPoint(new InetSocketAddress("localhost", 9042))
        .withLocalDatacenter("datacenter1")
        .withKeyspace("camelbee_database")
        .build();
    return cassandraSession;
  }

  public long countCassandraTable(String tableName) {
    try {
      Row row = getCassandraSession().execute("SELECT COUNT(*) FROM " + tableName).one();
      return row != null ? row.getLong(0) : 0;
    } catch (Exception e) {
      log.error("Failed to count Cassandra table {}: {}", tableName, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  public long countCassandraItemsByPurchase(String purchaseId) {
    String paddedId = ensureUuidFormat(purchaseId);
    try {
      List<Row> rows = getCassandraSession().execute("SELECT id, purchaseid FROM camelbee_purchaseitems_table").all();
      return rows.stream()
          .filter(row -> {
            java.util.UUID pid = row.getUuid("purchaseid");
            return pid != null && pid.toString().equals(paddedId);
          })
          .count();
    } catch (Exception e) {
      log.error("Failed to count Cassandra items for purchase {}: {}", purchaseId, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  public void clearCassandraTables() {
    try {
      getCassandraSession().execute("TRUNCATE camelbee_purchases_table");
      getCassandraSession().execute("TRUNCATE camelbee_purchaseitems_table");
    } catch (Exception e) {
      log.error("Failed to clear Cassandra tables: {}", e.getMessage());
      throw new RuntimeException(e);
    }
  }

  public String ensureUuidFormat(String id) {
    if (id == null || id.contains("-")) return id;
    try {
      return String.format("00000000-0000-0000-0000-%012d", Long.parseLong(id));
    } catch (NumberFormatException ex) {
      return id;
    }
  }
#end

#if($backends.contains("MONGODB"))
  // --- MongoDB Backend Verification ---

  private MongoClient mongoClient;

  private MongoClient getMongoClient() {
    if (mongoClient == null) {
      mongoClient = MongoClients.create("mongodb://root:example@localhost:27017/?authSource=admin");
    }
    return mongoClient;
  }

  public int countMongodbCollection(String collection) {
    try {
      MongoDatabase db = getMongoClient().getDatabase("camelbee");
      return (int) db.getCollection(collection).countDocuments();
    } catch (Exception e) {
      log.error("Failed to count MongoDB collection {}: {}", collection, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  public int countMongodbItems(String collection) {
    try {
      MongoDatabase db = getMongoClient().getDatabase("camelbee");
      int total = 0;
      for (Document doc : db.getCollection(collection).find()) {
        List<?> items = doc.getList("items", Document.class);
        if (items != null) {
          total += items.size();
        }
      }
      return total;
    } catch (Exception e) {
      log.error("Failed to count MongoDB items in {}: {}", collection, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  public int countMongodbItemsForPurchase(String collection, String purchaseId) {
    String paddedId = ensureObjectIdFormat(purchaseId);
    try {
      MongoDatabase db = getMongoClient().getDatabase("camelbee");
      Document query = new Document("_id", new ObjectId(paddedId));
      Document doc = db.getCollection(collection).find(query).first();
      if (doc == null) return 0;
      List<?> items = doc.getList("items", Document.class);
      return items != null ? items.size() : 0;
    } catch (Exception e) {
      log.error("Failed to count MongoDB items for purchase {}: {}", purchaseId, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  public void clearMongoDbTables() {
    try {
      MongoDatabase db = getMongoClient().getDatabase("camelbee");
      db.getCollection("camelbee_purchases").deleteMany(new Document());
    } catch (Exception e) {
      log.error("Failed to clear MongoDB tables: {}", e.getMessage());
      throw new RuntimeException(e);
    }
  }

  public String ensureObjectIdFormat(String id) {
    if (id == null || id.length() >= 24) return id;
    try {
      return String.format("%024d", Long.parseLong(id));
    } catch (NumberFormatException ex) {
      return id;
    }
  }
#end

#if($backends.contains("AWSDYNAMODB"))
  // --- AWS DynamoDB Backend Verification ---

  private DynamoDbClient dynamoDbClient;

  private DynamoDbClient getDynamoDbClient() {
    if (dynamoDbClient == null) {
      dynamoDbClient = DynamoDbClient.builder()
          .endpointOverride(URI.create("http://localhost:4566"))
          .region(Region.US_EAST_1)
          .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("test", "test")))
          .build();
    }
    return dynamoDbClient;
  }

  public int countDynamoDbTable(String tableName) {
    try {
      ScanResponse response = getDynamoDbClient().scan(ScanRequest.builder().tableName(tableName).build());
      return response.items().size();
    } catch (Exception e) {
      log.error("Failed to count DynamoDB table {}: {}", tableName, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  public int countAllDynamoDbEmbeddedItems(String tableName) {
    try {
      ScanResponse response = getDynamoDbClient().scan(ScanRequest.builder().tableName(tableName).build());
      int total = 0;
      for (java.util.Map<String, AttributeValue> row : response.items()) {
        AttributeValue itemsAttr = row.get("items");
        if (itemsAttr != null && itemsAttr.l() != null) {
          total += itemsAttr.l().size();
        }
      }
      return total;
    } catch (Exception e) {
      log.error("Failed to count DynamoDB embedded items in {}: {}", tableName, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  public int countDynamoDbEmbeddedItemsByPurchase(String tableName, String purchaseId) {
    String paddedId = ensureUuidFormatDynamoDb(purchaseId);
    try {
      ScanResponse response = getDynamoDbClient().scan(ScanRequest.builder().tableName(tableName).build());
      for (java.util.Map<String, AttributeValue> row : response.items()) {
        AttributeValue idAttr = row.get("id");
        if (idAttr != null && paddedId.equals(idAttr.s())) {
          AttributeValue itemsAttr = row.get("items");
          if (itemsAttr != null && itemsAttr.l() != null) {
            return itemsAttr.l().size();
          }
          return 0;
        }
      }
      return 0;
    } catch (Exception e) {
      log.error("Failed to count DynamoDB items for purchase {}: {}", purchaseId, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  public void clearDynamoDbTable(String tableName) {
    try {
      ScanResponse response = getDynamoDbClient().scan(ScanRequest.builder().tableName(tableName).build());
      for (java.util.Map<String, AttributeValue> item : response.items()) {
        java.util.Map<String, AttributeValue> key = new java.util.HashMap<>();
        key.put("id", item.get("id"));
        getDynamoDbClient().deleteItem(software.amazon.awssdk.services.dynamodb.model.DeleteItemRequest.builder()
            .tableName(tableName).key(key).build());
      }
    } catch (Exception e) {
      log.error("Failed to clear DynamoDB table {}: {}", tableName, e.getMessage());
      throw new RuntimeException(e);
    }
  }

  public String ensureUuidFormatDynamoDb(String id) {
    if (id == null || id.contains("-")) return id;
    try {
      return String.format("00000000-0000-0000-0000-%012d", Long.parseLong(id));
    } catch (NumberFormatException ex) {
      return id;
    }
  }
#end

#if($backends.contains("CACHE"))
  // --- Cache Backend Verification ---
  // Note: Caffeine is NOT verifiable from bbtest because the cache lives in-JVM inside
  // the app container and is not reachable from the host test process. Caffeine coverage
  // is provided by integration tests (which share the app's JVM / CamelContext).
  private static final String CACHE_KEY_PREFIX_BBTEST = "${serviceName.toLowerCase()}:purchase:";

#if($backendsDetails.contains("REDIS") || $backendsDetails.contains("VALKEY"))
  private Jedis jedisClient;

  private Jedis getJedis() {
    if (jedisClient == null) {
      jedisClient = new Jedis("localhost", 6379);
    }
    return jedisClient;
  }

  public String getCachedPurchaseJson(String purchaseId) {
    return getJedis().get(CACHE_KEY_PREFIX_BBTEST + purchaseId);
  }

  public int countCachedPurchases() {
    return getJedis().keys(CACHE_KEY_PREFIX_BBTEST + "*").size();
  }

  public void clearCache() {
    java.util.Set<String> keys = getJedis().keys(CACHE_KEY_PREFIX_BBTEST + "*");
    if (!keys.isEmpty()) {
      getJedis().del(keys.toArray(new String[0]));
    }
  }

  public boolean isCacheReachable() {
    return true;
  }
#elseif($backendsDetails.contains("INFINISPAN"))
  private RemoteCacheManager infinispanManager;

  private RemoteCache<String, String> getInfinispanCache() {
    if (infinispanManager == null) {
      ConfigurationBuilder builder = new ConfigurationBuilder();
      builder.addServer().host("localhost").port(11222);
      builder.security().authentication().enable().username("camelbee").password("camelbee");
      infinispanManager = new RemoteCacheManager(builder.build());
    }
    return infinispanManager.getCache("${serviceName.toLowerCase()}-purchases");
  }

  public String getCachedPurchaseJson(String purchaseId) {
    return getInfinispanCache().get(CACHE_KEY_PREFIX_BBTEST + purchaseId);
  }

  public int countCachedPurchases() {
    int count = 0;
    for (String key : getInfinispanCache().keySet()) {
      if (key.startsWith(CACHE_KEY_PREFIX_BBTEST)) count++;
    }
    return count;
  }

  public void clearCache() {
    getInfinispanCache().clear();
  }

  public boolean isCacheReachable() {
    return true;
  }
#elseif($backendsDetails.contains("CAFFEINE"))
  // Caffeine runs in-JVM inside the app container — not reachable from bbtest.
  // Integration tests cover Caffeine verification instead (shared JVM / CamelContext).
  public String getCachedPurchaseJson(String purchaseId) { return null; }
  public int countCachedPurchases() { return -1; }
  public void clearCache() { /* no-op */ }
  public boolean isCacheReachable() { return false; }
#end
#end

#if($backends.contains("LANGCHAIN4JEMBEDDING"))
  // --- LangChain4j Embedding Backend Verification ---
  // INMEMORY lives in-JVM inside the app container and is not reachable from bbtest —
  // covered by integration tests instead (shared JVM).
#if($backendsDetails.contains("QDRANT"))
  private static final String QDRANT_BASE_URL = "http://localhost:6333";
  private static final String QDRANT_COLLECTION = "${serviceName.toLowerCase()}-purchases";

  private String qdrantHttp(String method, String path, String body) {
    try {
      var client = java.net.http.HttpClient.newHttpClient();
      var publisher = body == null ? java.net.http.HttpRequest.BodyPublishers.noBody()
          : java.net.http.HttpRequest.BodyPublishers.ofString(body);
      var request = java.net.http.HttpRequest.newBuilder(java.net.URI.create(QDRANT_BASE_URL + path))
          .header("Content-Type", "application/json")
          .method(method, publisher)
          .build();
      return client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString()).body();
    } catch (Exception e) {
      throw new RuntimeException("Qdrant call failed: " + method + " " + path, e);
    }
  }

  public void clearEmbeddings() {
    // delete + recreate the collection (dimension 384 = AllMiniLmL6V2, matches qdrant-init)
    qdrantHttp("DELETE", "/collections/" + QDRANT_COLLECTION, null);
    qdrantHttp("PUT", "/collections/" + QDRANT_COLLECTION,
        "{\"vectors\":{\"size\":384,\"distance\":\"Cosine\"}}");
  }

  public int countEmbeddings() {
    try {
      String body = qdrantHttp("POST", "/collections/" + QDRANT_COLLECTION + "/points/count",
          "{\"exact\":true}");
      return new com.fasterxml.jackson.databind.ObjectMapper().readTree(body)
          .path("result").path("count").asInt();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public int countEmbeddingsForOrderId(String orderId) {
    try {
      // langchain4j's Qdrant store writes metadata entries as payload fields (key as-is)
      String body = qdrantHttp("POST", "/collections/" + QDRANT_COLLECTION + "/points/count",
          "{\"exact\":true,\"filter\":{\"must\":[{\"key\":\"orderId\",\"match\":{\"value\":\"" + orderId + "\"}}]}}");
      return new com.fasterxml.jackson.databind.ObjectMapper().readTree(body)
          .path("result").path("count").asInt();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public boolean isEmbeddingStoreReachable() {
    return true;
  }
#elseif($backendsDetails.contains("WEAVIATE"))
  private static final String WEAVIATE_BASE_URL = "http://localhost:8087";
  private static final String WEAVIATE_CLASS = "Purchase";

  public void clearEmbeddings() {
    try {
      // dropping the class removes all its objects...
      var client = java.net.http.HttpClient.newHttpClient();
      var request = java.net.http.HttpRequest.newBuilder(
              java.net.URI.create(WEAVIATE_BASE_URL + "/v1/schema/" + WEAVIATE_CLASS))
          .DELETE()
          .build();
      client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());
      // ...but Weaviate's GraphQL SEARCH errors on a class with no schema, so recreate the
      // class immediately, with the SAME properties as the weaviate-init compose service —
      // including the "_metadata" object property (nested orderId/salesChannel): the app's
      // WeaviateEmbeddingStore stores metadata under "_metadata" and its search query always
      // requests it, so a SEARCH between this clear and the next ADD would otherwise fail with
      // `Cannot query field "_metadata" on type "Purchase"`.
      var recreate = java.net.http.HttpRequest.newBuilder(
              java.net.URI.create(WEAVIATE_BASE_URL + "/v1/schema"))
          .header("Content-Type", "application/json")
          .POST(java.net.http.HttpRequest.BodyPublishers.ofString(
              "{\"class\":\"" + WEAVIATE_CLASS + "\",\"vectorizer\":\"none\","
              + "\"properties\":[{\"name\":\"text\",\"dataType\":[\"text\"]},"
              + "{\"name\":\"orderId\",\"dataType\":[\"text\"]},"
              + "{\"name\":\"salesChannel\",\"dataType\":[\"text\"]},"
              + "{\"name\":\"_metadata\",\"dataType\":[\"object\"],\"nestedProperties\":["
              + "{\"name\":\"orderId\",\"dataType\":[\"text\"]},"
              + "{\"name\":\"salesChannel\",\"dataType\":[\"text\"]}]}]}"))
          .build();
      client.send(recreate, java.net.http.HttpResponse.BodyHandlers.ofString());
    } catch (Exception e) {
      throw new RuntimeException("Weaviate clear failed", e);
    }
  }

  public int countEmbeddings() {
    try {
      var client = java.net.http.HttpClient.newHttpClient();
      var request = java.net.http.HttpRequest.newBuilder(
              java.net.URI.create(WEAVIATE_BASE_URL + "/v1/objects?class=" + WEAVIATE_CLASS + "&limit=200"))
          .GET()
          .build();
      String body = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString()).body();
      return new com.fasterxml.jackson.databind.ObjectMapper().readTree(body).path("objects").size();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public int countEmbeddingsForOrderId(String orderId) {
    try {
      var client = java.net.http.HttpClient.newHttpClient();
      var request = java.net.http.HttpRequest.newBuilder(
              java.net.URI.create(WEAVIATE_BASE_URL + "/v1/objects?class=" + WEAVIATE_CLASS + "&limit=200&include=vector"))
          .GET()
          .build();
      String body = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString()).body();
      // pragmatic: count objects whose serialized properties mention the orderId value
      int count = 0;
      for (com.fasterxml.jackson.databind.JsonNode obj
          : new com.fasterxml.jackson.databind.ObjectMapper().readTree(body).path("objects")) {
        if (obj.path("properties").toString().contains("\"" + orderId + "\"")) {
          count++;
        }
      }
      return count;
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public boolean isEmbeddingStoreReachable() {
    return true;
  }
#elseif($backendsDetails.contains("PGVECTOR"))
  private static final String PGVECTOR_JDBC_URL = "jdbc:postgresql://localhost:5433/vectordb";

  public void clearEmbeddings() {
    try (java.sql.Connection c = java.sql.DriverManager.getConnection(PGVECTOR_JDBC_URL, "postgres", "postgres");
         java.sql.Statement st = c.createStatement()) {
      // table is provisioned by docker/pgvector/init-pgvector.sql at container start
      st.execute("TRUNCATE TABLE embeddings");
    } catch (Exception e) {
      throw new RuntimeException("pgvector clear failed", e);
    }
  }

  public int countEmbeddings() {
    try (java.sql.Connection c = java.sql.DriverManager.getConnection(PGVECTOR_JDBC_URL, "postgres", "postgres");
         java.sql.Statement st = c.createStatement();
         java.sql.ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM embeddings")) {
      rs.next();
      return rs.getInt(1);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public int countEmbeddingsForOrderId(String orderId) {
    try (java.sql.Connection c = java.sql.DriverManager.getConnection(PGVECTOR_JDBC_URL, "postgres", "postgres");
         java.sql.PreparedStatement st = c.prepareStatement(
             "SELECT COUNT(*) FROM embeddings WHERE metadata->>'orderId' = ?")) {
      st.setString(1, orderId);
      try (java.sql.ResultSet rs = st.executeQuery()) {
        rs.next();
        return rs.getInt(1);
      }
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public boolean isEmbeddingStoreReachable() {
    return true;
  }
#else
  // INMEMORY — not verifiable from the bbtest JVM.
  public void clearEmbeddings() { /* no-op */ }
  public int countEmbeddings() { return -1; }
  public int countEmbeddingsForOrderId(String orderId) { return -1; }
  public boolean isEmbeddingStoreReachable() { return false; }
#end
#end

  @Override
  public void close() {
#if($backends.contains("SQL"))
    try { if (sqlConnection != null && !sqlConnection.isClosed()) sqlConnection.close(); }
    catch (Exception e) { log.error("Failed to close SQL connection: {}", e.getMessage()); }
#end
#if($backends.contains("JPA"))
    try { if (jpaConnection != null && !jpaConnection.isClosed()) jpaConnection.close(); }
    catch (Exception e) { log.error("Failed to close JPA connection: {}", e.getMessage()); }
#end
#if($backends.contains("CASSANDRA"))
    try { if (cassandraSession != null && !cassandraSession.isClosed()) cassandraSession.close(); }
    catch (Exception e) { log.error("Failed to close Cassandra session: {}", e.getMessage()); }
#end
#if($backends.contains("MONGODB"))
    try { if (mongoClient != null) mongoClient.close(); }
    catch (Exception e) { log.error("Failed to close MongoDB client: {}", e.getMessage()); }
#end
#if($backends.contains("AWSDYNAMODB"))
    try { if (dynamoDbClient != null) dynamoDbClient.close(); }
    catch (Exception e) { log.error("Failed to close DynamoDB client: {}", e.getMessage()); }
#end
#if($backends.contains("CACHE") && ($backendsDetails.contains("REDIS") || $backendsDetails.contains("VALKEY")))
    try { if (jedisClient != null) jedisClient.close(); }
    catch (Exception e) { log.error("Failed to close Jedis client: {}", e.getMessage()); }
#end
#if($backends.contains("CACHE") && $backendsDetails.contains("INFINISPAN"))
    try { if (infinispanManager != null) infinispanManager.close(); }
    catch (Exception e) { log.error("Failed to close Infinispan client: {}", e.getMessage()); }
#end
  }

}
