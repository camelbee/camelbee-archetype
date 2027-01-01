#parse("/__docker_compose_helper.vm")
#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#if($interfaces.contains("MCP"))
package ${package}.utils.clients;

import tools.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
#if( $interfaceMcpDetails.contains("OAUTH"))
import java.util.function.Supplier;
#end
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * MCP client for black-box tests.
 * Connects to the MCP endpoint via HTTP and calls tools.
 */
public class McpTestClient {

  private static final Logger log = LoggerFactory.getLogger(McpTestClient.class);
  private static final String MCP_URL = "http://localhost:8080/mcp";
  private static final ObjectMapper objectMapper = new ObjectMapper();

  private McpSyncClient client;
#if( $interfaceMcpDetails.contains("OAUTH"))
  private final Supplier<String> accessToken;

  /**
   * A client that logs in with a valid token.
   */
  public McpTestClient() {
    this.accessToken = this::obtainAccessToken;
  }

  /**
   * A client with the given token, or without a login when it is null.
   */
  public McpTestClient(String accessToken) {
    this.accessToken = () -> accessToken;
  }
#end

  /**
   * Initializes the MCP client connection.
   */
  public void connect() {
    try {
      var transportBuilder = HttpClientStreamableHttpTransport.builder(MCP_URL);
#if( $interfaceMcpDetails.contains("OAUTH"))
      transportBuilder.httpRequestCustomizer((reqBuilder, method, uri, body, context) -> {
        String token = accessToken.get();
        if (token != null) {
          reqBuilder.header("Authorization", "Bearer " + token);
        }
      });
#end
      client = io.modelcontextprotocol.client.McpClient.sync(transportBuilder.build()).build();
      client.initialize();
      log.info("MCP client connected to {}", MCP_URL);
    } catch (Exception e) {
      throw new RuntimeException("Failed to connect MCP client", e);
    }
  }

  /**
   * Calls an MCP tool with the given arguments.
   */
  public CallToolResult callTool(String toolName, Map<String, Object> args) {
    if (client == null) {
      connect();
    }
    try {
      return client.callTool(new CallToolRequest(toolName, args));
    } catch (Exception e) {
      throw new RuntimeException("Failed to call MCP tool: " + toolName, e);
    }
  }

  /**
   * Calls a create/replace/update/delete tool with order data from a resource file.
   * Uses named argument style (e.g. "order", "orders", "transactionId") — both frameworks
   * expose the real Java parameter names.
   */
  public CallToolResult callToolWithOrderNamed(String toolName, String orderParamName, String resourcePath, String transactionId) {
    String json = readResource(resourcePath);
    try {
      Object order = objectMapper.readValue(json, Object.class);
      Map<String, Object> args = new HashMap<>();
      args.put(orderParamName, order);
      args.put("transactionId", transactionId);
      return callTool(toolName, args);
    } catch (Exception e) {
      throw new RuntimeException("Failed to prepare MCP tool call", e);
    }
  }

  /**
   * Closes the MCP client.
   */
  public void close() {
    if (client != null) {
      try {
        client.close();
      } catch (Exception e) {
        log.warn("Failed to close MCP client", e);
      }
    }
  }

#if( $interfaceMcpDetails.contains("OAUTH"))
  private String obtainAccessToken() {
    try {
      return io.restassured.RestAssured.given()
          .formParam("grant_type", "client_credentials")
          .formParam("client_id", "camelbee-app")
          .formParam("client_secret", "camelbee-secret")
          .post("http://localhost:8085/realms/camelbee/protocol/openid-connect/token")
          .then().statusCode(200).extract().path("access_token");
    } catch (Exception e) {
      throw new RuntimeException("Failed to obtain OAuth token for MCP", e);
    }
  }
#end

  public String readResource(String path) {
    try (InputStream is = getClass().getResourceAsStream(path)) {
      if (is == null) throw new RuntimeException("Resource not found: " + path);
      return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) { throw new RuntimeException(e); }
  }
}
#end
