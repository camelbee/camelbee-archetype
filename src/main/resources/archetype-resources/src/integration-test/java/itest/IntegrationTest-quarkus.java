#parse("/__dbvendor_variables.vm")
#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest;

#if( $interfacesDetails.contains("OAUTH") )
import java.time.format.DateTimeFormatter;
import java.util.Set;
import org.apache.camel.builder.ExchangeBuilder;
import static org.apache.camel.builder.Builder.constant;
import static org.apache.camel.builder.Builder.simple;
import java.util.Map;
#end
import java.util.Set;
#if( $backends.contains("REST") || $backends.contains("SOAP") || $backends.contains("GRPC") || ($backends.contains("LANGCHAIN4JAGENT") && ($backendsDetails.contains("OPENAI") || $backendsDetails.contains("ANTHROPIC") || $backendsDetails.contains("MISTRALAI"))))
import com.github.tomakehurst.wiremock.client.WireMock;
#end
import java.nio.charset.StandardCharsets;
import jakarta.inject.Inject;
#if( $interfaces.contains("SOAP"))
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;
import jakarta.xml.soap.MessageFactory;
import jakarta.xml.soap.SOAPBody;
import jakarta.xml.soap.SOAPConstants;
import jakarta.xml.soap.SOAPMessage;
import java.io.ByteArrayInputStream;
import java.util.Iterator;
import javax.xml.namespace.QName;
import org.w3c.dom.Node;
#end
import java.util.List;
import javax.xml.namespace.QName;
import org.apache.camel.CamelContext;
import org.apache.camel.EndpointInject;
import org.apache.camel.Exchange;
import org.apache.camel.FluentProducerTemplate;
import org.apache.camel.builder.AdviceWith;
import org.apache.camel.component.mock.MockEndpoint;
import org.apache.camel.model.ModelCamelContext;
import org.apache.camel.model.RouteDefinition;
import org.apache.camel.quarkus.test.CamelQuarkusTestSupport;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
#if( $interfaces.contains("GRAPHQL") || $interfaces.contains("MCP") || ($interfaces.contains("KAFKA") && $interfaceKafkaDetails.contains("SCHEMAREGISTRY")) || ($backends.contains("KAFKA") && $backendKafkaDetails.contains("SCHEMAREGISTRY")))
import java.time.format.DateTimeFormatter;
import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.ext.javatime.ser.LocalDateSerializer;
import tools.jackson.databind.ext.javatime.ser.OffsetDateTimeSerializer;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;
#end
#if( $interfaces.contains("MCP"))
import org.apache.camel.builder.RouteBuilder;
#end
#if( $interfaces.contains("WEBSOCKET"))
import io.vertx.core.Vertx;
import org.apache.camel.component.vertx.websocket.VertxWebsocketComponent;
#end

/**
 * Integration Tester with TestContainers.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(Lifecycle.PER_CLASS)
public abstract class IntegrationTest extends CamelQuarkusTestSupport{

#if( $interfacesDetails.contains("OAUTH") || $backendsDetails.contains("OAUTH"))
  // Keycloak auth endpoint
  static final String AUTH_TOKEN_URL = "http://localhost:8085/realms/camelbee/protocol/openid-connect/token";

  // Auth credentials from the Keycloak realm configuration
  protected static final String CLIENT_ID = "camelbee-app";
  protected static final String CLIENT_ID_WITHOUT_SCOPE = "camelbee-app-noscope";
  protected static final String CLIENT_ID_WITHOUT_ROLES = "camelbee-app-noroles";

  protected static final String CLIENT_SECRET = "camelbee-secret";

  protected String accessToken;
#end

  protected static final String BASE_PATH_API = "/data/inttest/api/";
  protected static final String BASE_PATH_INFRA = "/data/inttest/infra/";

  @Inject
  protected CamelContext camelContext;

  @Inject
  protected FluentProducerTemplate fluentProducerTemplate;


#if( $interfaces.contains("WEBSOCKET"))

  @Inject
  Vertx vertx;

  @EndpointInject("mock:captureWebSocketClient")
  protected MockEndpoint captureWebSocketClient;
#end

  @EndpointInject("mock:error")
  protected MockEndpoint captureError;

  protected List<MockEndpoint> captureMockEndpoints;
  protected List<MockEndpoint> verifyMockEndpoints;

#if( $backends.contains("REST") || $backends.contains("SOAP") || $backends.contains("GRPC") || ($backends.contains("LANGCHAIN4JAGENT") && ($backendsDetails.contains("OPENAI") || $backendsDetails.contains("ANTHROPIC") || $backendsDetails.contains("MISTRALAI"))))
  protected static WireMock wireMock;

  static {

    WireMock.configureFor("localhost", 8091);

    wireMock = new WireMock("localhost", 8091);

  }
#end

  private static boolean initialized = false;

#if( $interfaces.contains("GRAPHQL") || $interfaces.contains("MCP") || ($interfaces.contains("KAFKA") && $interfaceKafkaDetails.contains("SCHEMAREGISTRY")) || ($backends.contains("KAFKA") && $backendKafkaDetails.contains("SCHEMAREGISTRY")))
  protected static final ObjectMapper objectMapper = createObjectMapper();
#end

  public void setup() throws Exception {

    /*
     * We use a flag to ensure routes are create or advised only once across all test classes
     * that extend this base class. A static initialization block cannot be used here
     * because it would run before Spring injects the camelContext, making it
     * unavailable during class loading.
     */
    if (initialized) {
      return;
    }

    initialized = true;

    // add a new mock endpoint to the beginning of errorHandlerRoute to capture the errors
    AdviceWith.adviceWith(camelContext, "errorHandlerRoute",
        a -> a.weaveAddFirst().to("mock:error"));


#if( $backends.contains("SQL") || $backends.contains("JPA") || $interfacesDetails.contains("OAUTH") || $interfaces.contains("WEBSOCKET") || $backends.contains("CASSANDRA") || $backends.contains("MONGODB") || $backends.contains("AWSDYNAMODB") || $backends.contains("CACHE"))
    var modelContext = camelContext.getCamelContextExtension().getContextPlugin(ModelCamelContext.class);
#if($backends.contains("SQL"))

#if($uniqueVendorsCount == 1 ||  $backendSqlUsesDefault)
    var routeSqlPurchaseSouthbound = new RouteDefinition();
    routeSqlPurchaseSouthbound.from("direct:queryDatabaseSql")
        .toD("sql:${body}");
#else
    var routeSqlPurchaseSouthbound = new RouteDefinition();
    routeSqlPurchaseSouthbound.from("direct:queryDatabaseSql")
        .choice()
        .when(exchange -> exchange.getIn().getBody(String.class).contains("?"))
        .toD("sql:${body}&dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
        .otherwise()
        .toD("sql:${body}?dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
        .end();
#end


    modelContext.addRouteDefinition(routeSqlPurchaseSouthbound);
#end
#if($backends.contains("JPA"))

    var routeJpaPurchaseSouthbound = new RouteDefinition();
    routeJpaPurchaseSouthbound.from("direct:queryDatabaseJpa")
#if($uniqueVendorsCount == 1 || $backendJpaUsesDefault)
        .toD("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?query=${body}");
#else
        .toD("jpa-${backendJpaVendor.toLowerCase()}:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?query=${body}");
#end

    modelContext.addRouteDefinition(routeJpaPurchaseSouthbound);
#end

#if( $backends.contains("SQL") || $backends.contains("JPA"))
    var routeJdbcPurchaseSouthbound = new RouteDefinition();

    routeJdbcPurchaseSouthbound.from("direct:queryDatabaseJdbc")
#if($uniqueVendorsCount == 1 || $backendSqlUsesDefault)
        .to("jdbc:default?useHeadersAsParameters=true");
#else
        .toD("jdbc:${symbol_dollar}{header.dataSourceName}?useHeadersAsParameters=true");
#end
    modelContext.addRouteDefinition(routeJdbcPurchaseSouthbound);
#end

#if( $interfacesDetails.contains("OAUTH"))
    // Auth token route using client_credentials grant
    var authRouteDefinition = new RouteDefinition();

    authRouteDefinition.from("direct:getClientCredentialsToken")
        .setHeader(Exchange.HTTP_METHOD, constant("POST"))
        .setHeader(Exchange.CONTENT_TYPE, constant("application/x-www-form-urlencoded"))
        .setBody(simple("grant_type=client_credentials&client_id=" + CLIENT_ID +
            "&client_secret=" + CLIENT_SECRET))
        .to(AUTH_TOKEN_URL)
        .unmarshal().json(Map.class);

    modelContext.addRouteDefinition(authRouteDefinition);

#end


#if( $interfaces.contains("WEBSOCKET"))
    var webSocketUri = "vertx-websocket:localhost:{{quarkus.http.test-port}}/camelbee?consumeAsClient=true&reconnectInitialDelay=1000"
#if( $interfaceWebsocketDetails.contains("OAUTH"))
        + "&handshake.Authorization=RAW(Bearer " + obtainAccessToken(CLIENT_ID, CLIENT_SECRET) + ")"
#end
        ;

    var webSocketClientRouteDefinition = new RouteDefinition();

    webSocketClientRouteDefinition.from("direct:testWebSocketOrder")
        .to(webSocketUri);

    modelContext.addRouteDefinition(webSocketClientRouteDefinition);

    var webSocketClientConsumerRouteDefinition = new RouteDefinition();

    webSocketClientConsumerRouteDefinition.from(webSocketUri)
        .to("mock:captureWebSocketClient");

    // the answer to the connection must not be taken for the reply to the first test
    captureWebSocketClient.expectedMinimumMessageCount(1);
    modelContext.addRouteDefinition(webSocketClientConsumerRouteDefinition);
    captureWebSocketClient.assertIsSatisfied(15_000);
#end

#if($backends.contains("CASSANDRA"))
    var routeCassandraReset = new RouteDefinition();
    routeCassandraReset.from("direct:resetCassandra")
        .toD("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}/{{${serviceName.toLowerCase()}.cassandra.keyspace}}?cql=${symbol_dollar}{header.cql}");
    modelContext.addRouteDefinition(routeCassandraReset);
#end

#if($backends.contains("MONGODB"))
    var routeMongodbResetRemove = new RouteDefinition();
    routeMongodbResetRemove.from("direct:resetMongodbRemove")
        .toD("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}&collection=${symbol_dollar}{header.collection}&operation=remove");
    modelContext.addRouteDefinition(routeMongodbResetRemove);

    var routeMongodbResetInsert = new RouteDefinition();
    routeMongodbResetInsert.from("direct:resetMongodbInsert")
        .toD("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}&collection=${symbol_dollar}{header.collection}&operation=insert");
    modelContext.addRouteDefinition(routeMongodbResetInsert);

    var routeMongodbQueryFindAll = new RouteDefinition();
    routeMongodbQueryFindAll.from("direct:queryMongodbFindAll")
        .toD("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}&collection=${symbol_dollar}{header.collection}&operation=findAll");
    modelContext.addRouteDefinition(routeMongodbQueryFindAll);
#end

#if($backends.contains("AWSDYNAMODB"))
    var routeDynamoDbResetScan = new RouteDefinition();
    routeDynamoDbResetScan.from("direct:resetDynamoDbScan")
        .toD("aws2-ddb:${symbol_dollar}{header.tableName}?operation=Scan");
    modelContext.addRouteDefinition(routeDynamoDbResetScan);

    var routeDynamoDbResetDelete = new RouteDefinition();
    routeDynamoDbResetDelete.from("direct:resetDynamoDbDelete")
        .toD("aws2-ddb:${symbol_dollar}{header.tableName}?operation=DeleteItem");
    modelContext.addRouteDefinition(routeDynamoDbResetDelete);

    var routeDynamoDbResetPut = new RouteDefinition();
    routeDynamoDbResetPut.from("direct:resetDynamoDbPut")
        .toD("aws2-ddb:${symbol_dollar}{header.tableName}?operation=PutItem");
    modelContext.addRouteDefinition(routeDynamoDbResetPut);
#end

#if($backends.contains("CACHE"))
    // Route that fetches a value from the cache by key — used by tests to verify write-through.
    var routeCacheGet = new RouteDefinition();
    routeCacheGet.from("direct:queryCache")
#if($backendsDetails.contains("REDIS") || $backendsDetails.contains("VALKEY"))
        .toD("spring-redis://{{${serviceName.toLowerCase()}.cache.host}}:{{${serviceName.toLowerCase()}.cache.port}}?command=GET&redisTemplate=${symbol_pound}stringRedisTemplate");
#elseif($backendsDetails.contains("CAFFEINE"))
        .toD("caffeine-cache://${serviceName.toLowerCase()}-purchases?action=GET&createCacheIfNotExist=true&maximumSize={{${serviceName.toLowerCase()}.cache.max-size:10000}}");
#elseif($backendsDetails.contains("INFINISPAN"))
        .toD("infinispan:${serviceName.toLowerCase()}-purchases?hosts={{${serviceName.toLowerCase()}.cache.hosts}}&embeddingStoreEnabled=false&operation=GET");
#end
    modelContext.addRouteDefinition(routeCacheGet);

    // Route that wipes the cache — used by tests to guarantee a clean state between scenarios.
    var routeCacheClear = new RouteDefinition();
    routeCacheClear.from("direct:clearCache")
#if($backendsDetails.contains("REDIS") || $backendsDetails.contains("VALKEY"))
        // Camel's spring-redis component refuses FLUSHDB and FLUSHALL since 4.24, so the template does it.
        .process(exchange -> exchange.getContext().getRegistry()
            .lookupByNameAndType("stringRedisTemplate",
                org.springframework.data.redis.core.StringRedisTemplate.class)
            .execute((org.springframework.data.redis.core.RedisCallback<Object>) connection -> {
              connection.serverCommands().flushDb();
              return null;
            }));
#elseif($backendsDetails.contains("CAFFEINE"))
        .toD("caffeine-cache://${serviceName.toLowerCase()}-purchases?action=INVALIDATE_ALL&createCacheIfNotExist=true&maximumSize={{${serviceName.toLowerCase()}.cache.max-size:10000}}");
#elseif($backendsDetails.contains("INFINISPAN"))
        .toD("infinispan:${serviceName.toLowerCase()}-purchases?hosts={{${serviceName.toLowerCase()}.cache.hosts}}&embeddingStoreEnabled=false&operation=CLEAR");
#end
    modelContext.addRouteDefinition(routeCacheClear);
#end
#end
}



  protected void resetAllMockedEndpoints() {
#if($interfaces.contains("FTP") || $backends.contains("FTP") || $interfaces.contains("SFTP") || $backends.contains("SFTP"))
    // FTP/SFTP backend outputs are observed via polling verify consumers (delete=true). Files
    // written near the end of a previous test can still be in flight and would land AFTER the
    // reset below, inflating this test's counts — wait until deliveries stabilize first.
    try {
      int previous;
      int current = totalReceivedOnMocks();
      do {
        Thread.sleep(1200);
        previous = current;
        current = totalReceivedOnMocks();
      } while (current != previous);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
#end
    // Reset all endpoints and set wait time
    captureMockEndpoints.forEach(endpoint -> {
      endpoint.reset();
      endpoint.setResultWaitTime(100);
    });

    verifyMockEndpoints.forEach(endpoint -> {
      endpoint.reset();
      endpoint.setResultWaitTime(5000);
    });
  }

#if($interfaces.contains("FTP") || $backends.contains("FTP") || $interfaces.contains("SFTP") || $backends.contains("SFTP"))
  private int totalReceivedOnMocks() {
    int total = 0;
    for (MockEndpoint endpoint : captureMockEndpoints) {
      total += endpoint.getReceivedCounter();
    }
    for (MockEndpoint endpoint : verifyMockEndpoints) {
      total += endpoint.getReceivedCounter();
    }
    return total;
  }
#end



#if( $backends.contains("SQL") || $backends.contains("JPA") || $interfaces.contains("WEBSOCKET") || $backends.contains("CASSANDRA") || $backends.contains("MONGODB") || $backends.contains("AWSDYNAMODB") || $backends.contains("CACHE"))

  protected void resetBeforeAll() throws Exception {

#if( $interfaces.contains("WEBSOCKET"))
      resetVertxComponent();
#end

#if($backends.contains("SQL"))
#if( $backendSqlVendor.equals("POSTGRESQL") || $backendSqlVendor.equals("MSSQL"))
#if($backendSqlUsesDefault)
    resetPersistenceLayers("reset-${backendSqlVendor.toLowerCase()}.sql", "default", true);
#else
    resetPersistenceLayers("reset-${backendSqlVendor.toLowerCase()}.sql", "${backendSqlVendor.toLowerCase()}DataSource", true);
#end
#else
#if($backendSqlUsesDefault)
    resetPersistenceLayers("reset-${backendSqlVendor.toLowerCase()}.sql", "default", false);
#else
    resetPersistenceLayers("reset-${backendSqlVendor.toLowerCase()}.sql", "${backendSqlVendor.toLowerCase()}DataSource", false);
#end
#end
#end

#if($backends.contains("JPA"))
#if( $backendJpaVendor != $backendSqlVendor )
#if( $backendJpaVendor.equals("POSTGRESQL") || $backendJpaVendor.equals("MSSQL"))
#if($backendJpaUsesDefault)
    resetPersistenceLayers("reset-${backendJpaVendor.toLowerCase()}.sql", "default", true);
#else
    resetPersistenceLayers("reset-${backendJpaVendor.toLowerCase()}.sql", "${backendJpaVendor.toLowerCase()}DataSource", true);
#end
#else
#if($backendJpaUsesDefault)
    resetPersistenceLayers("reset-${backendJpaVendor.toLowerCase()}.sql", "default", false);
#else
    resetPersistenceLayers("reset-${backendJpaVendor.toLowerCase()}.sql", "${backendJpaVendor.toLowerCase()}DataSource", false);
#end
#end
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
  }

#if( $interfaces.contains("WEBSOCKET"))
  private void resetVertxComponent() {
    // We need to explicitly reset the Vertx instance on the vertx-websocket component in each separate integration test class.
    VertxWebsocketComponent component = camelContext.getComponent("vertx-websocket", VertxWebsocketComponent.class);
    component.setVertx(vertx);
  }
#end

#if( $backends.contains("SQL") || $backends.contains("JPA"))
  private void resetPersistenceLayers(String fileName,String dataSource, boolean isMultiLinesSupported) throws Exception {

    // Remove comments (block, line, and hash-based)
    String cleanedSql = readResource("/backend/sql/%s".formatted(fileName))
        .replaceAll("/\\*.*?\\*/", "")  // Remove block comments /* ... */
        .replaceAll("--.*", "")        // Remove single-line comments --
        .replaceAll("#.*", "");        // Remove single-line comments #

    if(isMultiLinesSupported)
    {

      var result = fluentProducerTemplate.to("direct:queryDatabaseJdbc")
          .withBody(cleanedSql).withHeader("dataSourceName", dataSource).request();

    } else {
        // Split SQL statements to execute them individually
        for (String statement : cleanedSql.split(";")) {
          if (!statement.trim().isEmpty()) {
            var result = fluentProducerTemplate.to("direct:queryDatabaseJdbc")
                .withBody(statement.trim()).withHeader("dataSourceName", dataSource).request();

          }
        }
      }

  }
#end

#if($backends.contains("SQL"))
  protected void clearSqlTables() throws Exception {
    fluentProducerTemplate.to("direct:queryDatabaseSql")
        .withBody("DELETE FROM CAMELBEE_PURCHASEITEMS_TABLE_SQL")
        .request();
    fluentProducerTemplate.to("direct:queryDatabaseSql")
        .withBody("DELETE FROM CAMELBEE_PURCHASES_TABLE_SQL")
        .request();
  }

  @SuppressWarnings("unchecked")
  protected List querySqlPurchases() throws Exception {
    return (List) fluentProducerTemplate.to("direct:queryDatabaseSql")
        .withBody("select * from CAMELBEE_PURCHASES_TABLE_SQL?outputType=SelectList&outputClass=${package}.model.infra.sql.Purchase")
        .request();
  }

  @SuppressWarnings("unchecked")
  protected List querySqlPurchases(String whereClause) throws Exception {
    return (List) fluentProducerTemplate.to("direct:queryDatabaseSql")
        .withBody("select * from CAMELBEE_PURCHASES_TABLE_SQL WHERE " + whereClause + "?outputType=SelectList&outputClass=${package}.model.infra.sql.Purchase")
        .request();
  }

  @SuppressWarnings("unchecked")
  protected List querySqlPurchaseItems() throws Exception {
    return (List) fluentProducerTemplate.to("direct:queryDatabaseSql")
        .withBody("select * from CAMELBEE_PURCHASEITEMS_TABLE_SQL?outputType=SelectList&outputClass=${package}.model.infra.sql.PurchaseItem")
        .request();
  }

  @SuppressWarnings("unchecked")
  protected List querySqlPurchaseItems(String whereClause) throws Exception {
    return (List) fluentProducerTemplate.to("direct:queryDatabaseSql")
        .withBody("select * from CAMELBEE_PURCHASEITEMS_TABLE_SQL WHERE " + whereClause + "?outputType=SelectList&outputClass=${package}.model.infra.sql.PurchaseItem")
        .request();
  }
#end

#if($backends.contains("JPA"))
  protected void clearJpaTables() throws Exception {
    fluentProducerTemplate.to("direct:queryDatabaseJpa")
        .withBody("DELETE FROM PurchaseItem purchaseItem")
        .request();
    fluentProducerTemplate.to("direct:queryDatabaseJpa")
        .withBody("DELETE FROM Purchase purchase")
        .request();
  }

  @SuppressWarnings("unchecked")
  protected List queryJpaPurchases() throws Exception {
    return (List) fluentProducerTemplate.to("direct:queryDatabaseJpa")
        .withBody("select purchase from Purchase purchase")
        .request();
  }

  @SuppressWarnings("unchecked")
  protected List queryJpaPurchases(String whereClause) throws Exception {
    return (List) fluentProducerTemplate.to("direct:queryDatabaseJpa")
        .withBody("select purchase from Purchase purchase WHERE " + whereClause)
        .request();
  }
#end

#if($backends.contains("CASSANDRA"))

  protected void clearCassandraTables() {
    fluentProducerTemplate.to("direct:resetCassandra")
        .withHeader("cql", "TRUNCATE camelbee_purchases_table")
        .withBody(null).request();
    fluentProducerTemplate.to("direct:resetCassandra")
        .withHeader("cql", "TRUNCATE camelbee_purchaseitems_table")
        .withBody(null).request();
  }

  private void resetCassandraData() throws Exception {
    String cqlScript = readResource("/backend/cassandra/reset-cassandra.cql")
        .replaceAll("/\\*.*?\\*/", "")
        .replaceAll("--.*", "");
    for (String statement : cqlScript.split(";")) {
      if (!statement.trim().isEmpty()) {
        fluentProducerTemplate.to("direct:resetCassandra")
            .withHeader("cql", statement.trim())
            .withBody(null).request();
      }
    }
  }
#end

#if($backends.contains("MONGODB"))
  protected void clearMongoDbTables() {
    String mongoDbPurchasesCol = "camelbee_purchases";
    fluentProducerTemplate.to("direct:resetMongodbRemove")
        .withHeader("collection", mongoDbPurchasesCol)
        .withBody(new org.bson.Document()).request();
  }

  private void resetMongodbData() throws Exception {
    String purchasesCol = "camelbee_purchases";

    // Remove all documents from purchases collection
    fluentProducerTemplate.to("direct:resetMongodbRemove")
        .withHeader("collection", purchasesCol)
        .withBody(new org.bson.Document()).request();

    // Read seed data from JSON file and insert
    String json = readResource("/backend/mongodb/reset-mongodb.json");
    List<org.bson.Document> purchases = org.bson.Document.parse("{\"d\":" + json + "}").getList("d", org.bson.Document.class);
    for (org.bson.Document doc : purchases) {
      fluentProducerTemplate.to("direct:resetMongodbInsert")
          .withHeader("collection", purchasesCol)
          .withBody(doc).request();
    }
  }
#end

#if($backends.contains("CACHE"))
  protected void clearCacheTables() {
    fluentProducerTemplate.to("direct:clearCache").withBody(null).request();
  }
#end


#if($backends.contains("AWSDYNAMODB"))
  protected void clearAwsDynamodbTables() throws Exception {
    String dynamoDbPurchasesTable = "camelbee_purchases";
    clearDynamoDbTable(dynamoDbPurchasesTable);
  }

  @SuppressWarnings("unchecked")
  private void resetDynamoDbData() throws Exception {
    String purchasesTable = "camelbee_purchases";

    // Clear backend table
    clearDynamoDbTable(purchasesTable);

    // Read seed data from JSON file
    String json = readResource("/backend/awsdynamodb/reset-awsdynamodb.json");
    java.util.Map<String, Object> data = new tools.jackson.databind.ObjectMapper().readValue(json, java.util.Map.class);

    // Insert purchases with embedded items
    List<java.util.Map<String, Object>> purchases = (List<java.util.Map<String, Object>>) data.get("purchases");
    for (java.util.Map<String, Object> p : purchases) {
      java.util.Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue> item = new java.util.HashMap<>();
      for (java.util.Map.Entry<String, Object> entry : p.entrySet()) {
        if ("items".equals(entry.getKey())) {
          List<java.util.Map<String, Object>> itemsList = (List<java.util.Map<String, Object>>) entry.getValue();
          List<software.amazon.awssdk.services.dynamodb.model.AttributeValue> ddbItems = new java.util.ArrayList<>();
          for (java.util.Map<String, Object> it : itemsList) {
            java.util.Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue> itemMap = new java.util.HashMap<>();
            for (java.util.Map.Entry<String, Object> ie : it.entrySet()) {
              if ("quantity".equals(ie.getKey()) || "price".equals(ie.getKey())) {
                itemMap.put(ie.getKey(), software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder().n(String.valueOf(ie.getValue())).build());
              } else {
                itemMap.put(ie.getKey(), software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder().s(String.valueOf(ie.getValue())).build());
              }
            }
            ddbItems.add(software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder().m(itemMap).build());
          }
          item.put("items", software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder().l(ddbItems).build());
        } else {
          item.put(entry.getKey(), software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder().s(String.valueOf(entry.getValue())).build());
        }
      }
      fluentProducerTemplate.to("direct:resetDynamoDbPut")
          .withHeader("tableName", purchasesTable)
          .withHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.ITEM, item)
          .withBody(null).request();
    }
  }

  @SuppressWarnings("unchecked")
  protected void clearDynamoDbTable(String tableName) throws Exception {
    Exchange scanResult = fluentProducerTemplate.to("direct:resetDynamoDbScan")
        .withHeader("tableName", tableName)
        .withBody(null).send();

    Object bodyObj = scanResult.getMessage().getBody();
    java.util.List<java.util.Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue>> items = null;
    if (bodyObj instanceof software.amazon.awssdk.services.dynamodb.model.ScanResponse) {
        items = ((software.amazon.awssdk.services.dynamodb.model.ScanResponse) bodyObj).items();
    } else {
        items = (java.util.List<java.util.Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue>>)
            scanResult.getMessage().getHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.ITEMS);
    }

    if (items != null) {
      for (var item : items) {
        java.util.Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue> key = new java.util.HashMap<>();
        key.put("id", item.get("id"));
        fluentProducerTemplate.to("direct:resetDynamoDbDelete")
            .withHeader("tableName", tableName)
            .withHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.KEY, key)
            .withBody(null).request();
      }
    }
  }

  @SuppressWarnings("unchecked")
  protected int countDynamoDbTable(String tableName) throws Exception {
    Exchange scanResult = fluentProducerTemplate.to("direct:resetDynamoDbScan")
        .withHeader("tableName", tableName)
        .withBody(null).send();
    Object bodyObj = scanResult.getMessage().getBody();
    java.util.List<java.util.Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue>> items = null;
    if (bodyObj instanceof software.amazon.awssdk.services.dynamodb.model.ScanResponse) {
        items = ((software.amazon.awssdk.services.dynamodb.model.ScanResponse) bodyObj).items();
    } else {
        items = (java.util.List<java.util.Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue>>)
            scanResult.getMessage().getHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.ITEMS);
    }
    return items != null ? items.size() : 0;
  }

  @SuppressWarnings("unchecked")
  protected int countAllDynamoDbEmbeddedItems(String tableName) throws Exception {
    Exchange scanResult = fluentProducerTemplate.to("direct:resetDynamoDbScan")
        .withHeader("tableName", tableName)
        .withBody(null).send();
    Object bodyObj = scanResult.getMessage().getBody();
    java.util.List<java.util.Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue>> rows = null;
    if (bodyObj instanceof software.amazon.awssdk.services.dynamodb.model.ScanResponse) {
        rows = ((software.amazon.awssdk.services.dynamodb.model.ScanResponse) bodyObj).items();
    } else {
        rows = (java.util.List<java.util.Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue>>)
            scanResult.getMessage().getHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.ITEMS);
    }
    if (rows == null) return 0;
    int total = 0;
    for (var row : rows) {
      software.amazon.awssdk.services.dynamodb.model.AttributeValue itemsAttr = row.get("items");
      if (itemsAttr != null && itemsAttr.l() != null) {
        total += itemsAttr.l().size();
      }
    }
    return total;
  }

  @SuppressWarnings("unchecked")
  protected int countDynamoDbEmbeddedItemsByPurchase(String tableName, String purchaseId) throws Exception {
    String paddedId = ensureUuidFormatDynamoDbTest(purchaseId);
    Exchange scanResult = fluentProducerTemplate.to("direct:resetDynamoDbScan")
        .withHeader("tableName", tableName)
        .withBody(null).send();
    Object bodyObj = scanResult.getMessage().getBody();
    java.util.List<java.util.Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue>> rows = null;
    if (bodyObj instanceof software.amazon.awssdk.services.dynamodb.model.ScanResponse) {
        rows = ((software.amazon.awssdk.services.dynamodb.model.ScanResponse) bodyObj).items();
    } else {
        rows = (java.util.List<java.util.Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValue>>)
            scanResult.getMessage().getHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.ITEMS);
    }
    if (rows == null) return 0;
    for (var row : rows) {
      software.amazon.awssdk.services.dynamodb.model.AttributeValue idAttr = row.get("id");
      if (idAttr != null && paddedId.equals(idAttr.s())) {
        software.amazon.awssdk.services.dynamodb.model.AttributeValue itemsAttr = row.get("items");
        if (itemsAttr != null && itemsAttr.l() != null) {
          return itemsAttr.l().size();
        }
        return 0;
      }
    }
    return 0;
  }

  protected String ensureUuidFormatDynamoDbTest(String id) {
    if (id == null || id.contains("-")) return id;
    try {
      return String.format("00000000-0000-0000-0000-%012d", Long.parseLong(id));
    } catch (NumberFormatException ex) {
      return id;
    }
  }
#end

#if($backends.contains("CACHE"))
  private static final String CACHE_KEY_PREFIX_ITEST = "${serviceName.toLowerCase()}:purchase:";

  /**
   * Fetches the cached JSON Purchase for a given purchase id. Returns null if absent
   * (e.g., after DEO removed it). Used by integration tests to verify write-through semantics.
   */
  protected String getCachedPurchaseJson(String purchaseId) {
    return (String) fluentProducerTemplate.to("direct:queryCache")
#if($backendsDetails.contains("REDIS") || $backendsDetails.contains("VALKEY"))
        .withHeader(org.apache.camel.component.redis.RedisConstants.KEY, CACHE_KEY_PREFIX_ITEST + purchaseId)
#elseif($backendsDetails.contains("CAFFEINE"))
        .withHeader(org.apache.camel.component.caffeine.CaffeineConstants.KEY, CACHE_KEY_PREFIX_ITEST + purchaseId)
#elseif($backendsDetails.contains("INFINISPAN"))
        .withHeader(org.apache.camel.component.infinispan.InfinispanConstants.KEY, CACHE_KEY_PREFIX_ITEST + purchaseId)
#end
        .withBody(null).request(String.class);
  }
#end

#if($backends.contains("CASSANDRA"))
  @SuppressWarnings("unchecked")
  protected long countCassandraTable(String tableName) throws Exception {
    java.util.List<com.datastax.oss.driver.api.core.cql.Row> result =
        (java.util.List<com.datastax.oss.driver.api.core.cql.Row>) fluentProducerTemplate.to("direct:resetCassandra")
            .withHeader("cql", "SELECT COUNT(*) FROM " + tableName)
            .withBody(null).request();
    if (result != null && !result.isEmpty()) {
      return result.get(0).getLong(0);
    }
    return 0;
  }

  @SuppressWarnings("unchecked")
  protected long countCassandraItemsByPurchase(String purchaseId) throws Exception {
    String paddedId = ensureUuidFormatTest(purchaseId);
    java.util.List<com.datastax.oss.driver.api.core.cql.Row> result =
        (java.util.List<com.datastax.oss.driver.api.core.cql.Row>) fluentProducerTemplate.to("direct:resetCassandra")
            .withHeader("cql", "SELECT id,purchaseid FROM camelbee_purchaseitems_table")
            .withBody(null).request();
    if (result == null) return 0;
    return result.stream()
        .filter(row -> {
          java.util.UUID pid = row.getUuid("purchaseid");
          return pid != null && pid.toString().equals(paddedId);
        })
        .count();
  }

  protected String ensureUuidFormatTest(String id) {
    if (id == null || id.contains("-")) return id;
    try {
      return String.format("00000000-0000-0000-0000-%012d", Long.parseLong(id));
    } catch (NumberFormatException ex) {
      return id;
    }
  }
#end

#if($backends.contains("MONGODB"))
  @SuppressWarnings("unchecked")
  protected int countMongodbCollection(String collection) throws Exception {
    java.util.List<org.bson.Document> result =
        (java.util.List<org.bson.Document>) fluentProducerTemplate.to("direct:queryMongodbFindAll")
            .withHeader("collection", collection)
            .withBody(null).request();
    return result != null ? result.size() : 0;
  }

  @SuppressWarnings("unchecked")
  protected int countMongodbItems(String collection) throws Exception {
    java.util.List<org.bson.Document> result =
        (java.util.List<org.bson.Document>) fluentProducerTemplate.to("direct:queryMongodbFindAll")
            .withHeader("collection", collection)
            .withBody(null).request();
    if (result == null) return 0;
    return result.stream()
        .mapToInt(doc -> {
          java.util.List<?> items = doc.getList("items", org.bson.Document.class);
          return items != null ? items.size() : 0;
        })
        .sum();
  }

  protected String ensureObjectIdFormatTest(String id) {
    if (id == null || id.length() >= 24) return id;
    try {
      return String.format("%024d", Long.parseLong(id));
    } catch (NumberFormatException ex) {
      return id;
    }
  }

  @SuppressWarnings("unchecked")
  protected int countMongodbItemsForPurchase(String collection, String purchaseId) throws Exception {
    String paddedId = ensureObjectIdFormatTest(purchaseId);
    org.bson.Document query = new org.bson.Document("_id", new org.bson.types.ObjectId(paddedId));
    java.util.List<org.bson.Document> result =
        (java.util.List<org.bson.Document>) fluentProducerTemplate.to("direct:queryMongodbFindAll")
            .withHeader("collection", collection)
            .withBody(query).request();
    if (result == null || result.isEmpty()) return 0;
    java.util.List<?> items = result.get(0).getList("items", org.bson.Document.class);
    return items != null ? items.size() : 0;
  }
#end
#end

#if( $interfacesDetails.contains("OAUTH"))
  protected String obtainAccessToken(String clientId, String clientSecret) {

    String accessToken = null;

    try {
      Exchange authExchange = ExchangeBuilder.anExchange(camelContext).build();

      authExchange.getIn().setBody("grant_type=client_credentials&client_id=" + CLIENT_ID + "&client_secret=" + CLIENT_SECRET);

      Exchange authResult = fluentProducerTemplate
          .to("direct:getClientCredentialsToken")
          .withExchange(authExchange)
          .send();

      Map<String, Object> tokenResponse = authResult.getMessage().getBody(Map.class);

      // Check for error in the response
      if (tokenResponse.containsKey("error")) {
        String error = (String) tokenResponse.get("error");
        String errorDescription = (String) tokenResponse.get("error_description");
        throw new RuntimeException("Authentication failed: " + error + " - " + errorDescription);
      }

      accessToken = (String) tokenResponse.get("access_token");

      if (accessToken == null || accessToken.isEmpty()) {
        throw new RuntimeException("Failed to obtain access token from Keycloak");
      }

    } catch (Exception e) {
      // Failed to obtain access token from OAuth server, returning null
    }

    return accessToken;
  }
#end

  protected String readResource(String path) throws Exception {
    return IOUtils.resourceToString(path, StandardCharsets.UTF_8);
  }

  protected byte[] readResourceBinary(String path) throws Exception {
    return IOUtils.resourceToByteArray(path);
  }

  protected void setBody(Exchange exchange, String payloadFormat, String requestFile) throws Exception {
    if (isBinaryFormat(payloadFormat)) {
      byte[] data = readResourceBinary(requestFile);
      exchange.getIn().setBody(data);
      exchange.getIn().setHeader("Content-Length", data.length);
    } else {
      exchange.getIn().setBody(readResource(requestFile));
    }
  }

  protected boolean isBinaryFormat(String payloadFormat) {
    return Set.of("avro", "proto").contains(payloadFormat);
  }

#if( ($interfaces.contains("KAFKA") && $interfaceKafkaDetails.contains("SCHEMAREGISTRY")) || ($backends.contains("KAFKA") && $backendKafkaDetails.contains("SCHEMAREGISTRY")) )
  /**
   * Reads a fixture file and decodes it into the typed model class the Schema
   * Registry-aware Kafka serializer/deserializer works with. The Confluent
   * KafkaAvroSerializer / KafkaProtobufSerializer / KafkaJsonSchemaSerializer all
   * exchange typed in-memory objects, not the marshaled bytes that the plain
   * ByteArraySerializer carries — so both the test producer side (encode before
   * send) and the verifier mock side (compare against the auto-deserialized
   * incoming body) need this conversion.
   */
  protected Object readBodyForKafkaSchemaRegistry(String payloadFormat,
                                                  String requestFile, Class<?> targetType) throws Exception {
    switch (payloadFormat.toLowerCase()) {
      case "json" -> {
        return objectMapper.readValue(readResource(requestFile), targetType);
      }
      case "proto" -> {
        return targetType.getMethod("parseFrom", byte[].class)
            .invoke(null, (Object) readResourceBinary(requestFile));
      }
      case "avro" -> {
        var schema = (org.apache.avro.Schema) targetType.getMethod("getClassSchema").invoke(null);
        var datumReader = new org.apache.avro.specific.SpecificDatumReader<>(schema);
        var decoder = org.apache.avro.io.DecoderFactory.get()
            .binaryDecoder(readResourceBinary(requestFile), null);
        return datumReader.read(null, decoder);
      }
      default -> {
        return readResource(requestFile);
      }
    }
  }

  /**
   * Producer-side variant: decodes the fixture and sets it on the exchange so the
   * SR-aware serializer can encode it on send.
   */
  protected Object setBodyForKafkaSchemaRegistry(Exchange exchange, String payloadFormat,
                                                 String requestFile, Class<?> targetType) throws Exception {
    Object body = readBodyForKafkaSchemaRegistry(payloadFormat, requestFile, targetType);
    exchange.getIn().setBody(body);
    return body;
  }
#end


  protected String getFilePostFix(String payloadFormat) {
    if (payloadFormat == null || payloadFormat.isBlank()) {
      throw new IllegalArgumentException("payloadFormat must not be null or blank");
    }

    return switch (payloadFormat.toLowerCase()) {
      case "json" -> "json";
      case "xml" -> "xml";
      case "proto" -> "pb";
      case "avro" -> "avro";
      default -> throw new IllegalArgumentException(
          "Unsupported payload format: " + payloadFormat);
    };
  }

#if( $interfaces.contains("SOAP"))
  protected SOAPBody convertToSoapBody(String soapXml) throws Exception {
    // Create a MessageFactory
    MessageFactory messageFactory = MessageFactory.newInstance(SOAPConstants.SOAP_1_1_PROTOCOL);

    // Convert String to InputStream
    ByteArrayInputStream inputStream = new ByteArrayInputStream(
        soapXml.getBytes(StandardCharsets.UTF_8)
    );

    // Create SOAPMessage from input stream
    SOAPMessage soapMessage = messageFactory.createMessage(
        null,
        inputStream
    );

    // Return SOAPBody
    return soapMessage.getSOAPBody();
  }


  protected <T> T extractSoapResponse(SOAPBody soapBody, Class<T> responseType, String namespace, String localName) throws Exception {
    // Get the first child element with the correct namespace
    Iterator<?> children = soapBody.getChildElements(
        new QName(namespace, localName)
    );

    if (children.hasNext()) {
      Node responseNode = (Node) children.next();
      JAXBContext context = JAXBContext.newInstance(responseType);
      Unmarshaller unmarshaller = context.createUnmarshaller();
      return responseType.cast(unmarshaller.unmarshal(responseNode));
    }

    throw new IllegalStateException(localName + " element not found in SOAP body");
  }
#end


  #if( $interfaces.contains("GRAPHQL") || $interfaces.contains("MCP") || ($interfaces.contains("KAFKA") && $interfaceKafkaDetails.contains("SCHEMAREGISTRY")) || ($backends.contains("KAFKA") && $backendKafkaDetails.contains("SCHEMAREGISTRY")))
  private static ObjectMapper createObjectMapper() {
    return JsonMapper.builder()
        // Dates as "YYYY-MM-DD" and ISO-8601 with timezone offset
        .addModule(new SimpleModule()
            .addSerializer(java.time.LocalDate.class, new LocalDateSerializer(DateTimeFormatter.ISO_DATE))
            .addSerializer(java.time.OffsetDateTime.class, OffsetDateTimeSerializer.INSTANCE))
        .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
        .enable(SerializationFeature.INDENT_OUTPUT)
        .changeDefaultPropertyInclusion(inclusion -> inclusion.withValueInclusion(JsonInclude.Include.NON_NULL))
        .build();
  }

  protected ObjectMapper getObjectMapper() {
    return objectMapper;
  }
#end


  /* if needed for some port updates in the pipelines
    @Override
    public Map<String, String> getConfigOverrides() {
      var configOverrides = new HashMap<String, String>();
      configOverrides.put("wiremock.server.port", String.valueOf(ThreadLocalRandom.current().nextInt(10000, 65535 + 1)));
      return configOverrides;
    }
  */

#if($backends.contains("LANGCHAIN4JEMBEDDING"))
  @jakarta.inject.Inject
  protected dev.langchain4j.store.embedding.EmbeddingStore<dev.langchain4j.data.segment.TextSegment> embeddingStore;

  @jakarta.inject.Inject
  protected dev.langchain4j.model.embedding.EmbeddingModel embeddingModel;

  /**
   * Clears the vector store between tests. Vendors whose store doesn't implement removeAll()
   * are tolerated — assertions are keyed on per-scenario orderIds, so leftover segments from
   * earlier runs can't produce false positives.
   */
  protected void clearLangChain4jEmbeddingStore() {
    try {
#if($backendsDetails.contains("WEAVIATE"))
      // WeaviateEmbeddingStore.removeAll() only deletes one page of objects per call (its
      // ObjectsGetter has no explicit limit, observed to page ~10 objects at a time), and a full
      // itest suite run (Create/CreateBatch/Delete/Replace/Update all add segments before
      // GetOrder/ListOrders run) can leave hundreds of objects behind — loop generously until the
      // store is actually empty, or later GEO/LSO exact-match lookups miss the freshly-seeded
      // segment among stale leftovers from earlier tests.
      for (int i = 0; i < 100; i++) {
        embeddingStore.removeAll();
      }
#else
      embeddingStore.removeAll();
#end
    } catch (UnsupportedOperationException e) {
      // vendor store without removeAll support — per-orderId assertions still hold
    }
  }

  /**
   * Seeds one segment tagged with the given orderId and salesChannel "ONLINE" — the GEO/LSO
   * success scenarios in this base class only ever query with salesChannel "ONLINE", and the
   * producer route's GEO/LSO filter requires both to match.
   */
  protected void seedEmbeddingForOrderId(String orderId) {
    var segment = dev.langchain4j.data.segment.TextSegment.from("Seeded purchase " + orderId,
        dev.langchain4j.data.document.Metadata.from("orderId", orderId).put("salesChannel", "ONLINE"));
    embeddingStore.add(embeddingModel.embed(segment).content(), segment);
  }

  /** Finds stored segments for a domain orderId via an exact metadata-filtered search. */
  protected java.util.List<dev.langchain4j.store.embedding.EmbeddingMatch<dev.langchain4j.data.segment.TextSegment>>
      searchEmbeddingsByOrderId(String orderId) {
    var request = dev.langchain4j.store.embedding.EmbeddingSearchRequest.builder()
        .queryEmbedding(embeddingModel.embed(orderId).content())
        .filter(dev.langchain4j.store.embedding.filter.MetadataFilterBuilder.metadataKey("orderId").isEqualTo(orderId))
        .maxResults(1)
        .build();
    return embeddingStore.search(request).matches();
  }
#end

#if($backends.contains("LANGCHAIN4JAGENT") && $backendsDetails.contains("OPENAI"))
  // The OpenAI chat-completions API is stubbed by the static WireMock mapping files under
  // src/integration-test/resources/docker/wiremock/mappings/langchain4jagent/ — loaded when the
  // container starts, they survive request-journal resets. These constants only anchor the
  // wireMock.verify(...) and agent-reply assertions to the same URI and reply the mappings serve.
  protected static final String OPENAI_CHAT_COMPLETIONS_URI = "/openai/v1/chat/completions";

  protected static final String AGENT_STUB_REPLY = "Order acknowledged.";
#end

#if($backends.contains("LANGCHAIN4JAGENT") && $backendsDetails.contains("ANTHROPIC"))
  // The Anthropic messages API is stubbed by the static WireMock mapping files under
  // src/integration-test/resources/docker/wiremock/mappings/langchain4jagent/ — loaded when the
  // container starts, they survive request-journal resets. These constants only anchor the
  // wireMock.verify(...) and agent-reply assertions to the same URI and reply the mappings serve.
  protected static final String ANTHROPIC_MESSAGES_URI = "/anthropic/v1/messages";

  protected static final String AGENT_STUB_REPLY = "Order acknowledged.";
#end

#if($backends.contains("LANGCHAIN4JAGENT") && $backendsDetails.contains("MISTRALAI"))
  // The Mistral AI chat-completions API is stubbed by the static WireMock mapping files under
  // src/integration-test/resources/docker/wiremock/mappings/langchain4jagent/ — loaded when the
  // container starts, they survive request-journal resets. These constants only anchor the
  // wireMock.verify(...) and agent-reply assertions to the same URI and reply the mappings serve.
  protected static final String MISTRALAI_CHAT_COMPLETIONS_URI = "/mistralai/v1/chat/completions";

  protected static final String AGENT_STUB_REPLY = "Order acknowledged.";
#end

}

