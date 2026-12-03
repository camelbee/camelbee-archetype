#parse("/__interface_details_operations.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "MCP")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.mcp;

#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("CRB") || $interfaceOperations.contains("LSO") || $interfaceOperations.contains("GEO") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO"))
import ${package}.model.api.mcp.Order;
#end
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.apache.camel.FluentProducerTemplate;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.customizer.McpSyncServerCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
#if($interfaceDetails.contains("OAUTH"))
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
#end

/**
 * MCP (Model Context Protocol) Tools for handling order management operations.
 *
 * <p>This class exposes MCP tools for order operations including:
 * - Order creation (single and batch)
 * - Order retrieval and listing
 * - Order updates and replacements
 * - Order deletion
 *
 * @author camelbee
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class McpTools {

  private final FluentProducerTemplate fluentProducerTemplate;


#if($interfaceOperations.contains("GEO"))
  // =========================================================================
  // GET ORDER
  // =========================================================================

  @McpTool(name = "getOrder", description = "Retrieve a specific order by its ID and sales channel")
  Order getOrder(
      @McpToolParam(description = "The order ID") String id,
      @McpToolParam(description = "Sales channel (e.g. ONLINE, MOBILE, STORE)") String salesChannel,
      @McpToolParam(description = "Client-generated correlation ID for distributed tracing and logging", required = false) String transactionId,
      @McpToolParam(description = "Business process correlation ID for end-to-end transaction tracing across systems", required = false) String businessTransactionId
  ) throws Exception {
    log.debug("MCP Tool: getOrder(id: {}, salesChannel: {})", id, salesChannel);

#if($interfaceDetails.contains("OAUTH"))
    ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    String authorization = null;
    if (attributes != null) {
      HttpServletRequest request = attributes.getRequest();
      authorization = request.getHeader("Authorization");
    }
#end

    var result = fluentProducerTemplate
        .to("direct:mcpGetOrder")
        .withHeader("id", id)
        .withHeader("salesChannel", salesChannel)
        .withHeader("transactionId", transactionId)
#if($interfaceDetails.contains("OAUTH"))
        .withHeader("Authorization", authorization)
#end
        .send();

    if (result.getMessage().getBody() instanceof Exception) {
      throw result.getMessage().getBody(Exception.class);
    } else {
      return result.getMessage().getBody(Order.class);
    }
  }
#end

#if($interfaceOperations.contains("LSO"))
  // =========================================================================
  // LIST ORDERS
  // =========================================================================

  @McpTool(name = "listOrders", description = "List orders with pagination, filtered by sales channel")
  List<Order> listOrders(
      @McpToolParam(description = "Sales channel to filter by") String salesChannel,
      @McpToolParam(description = "Page number", required = false) int page,
      @McpToolParam(description = "Number of orders per page", required = false) int pageSize,
      @McpToolParam(description = "Cursor for cursor-based pagination (returned as nextCursor from previous page)", required = false) String cursor,
      @McpToolParam(description = "Client-generated correlation ID for distributed tracing and logging", required = false) String transactionId,
      @McpToolParam(description = "Business process correlation ID for end-to-end transaction tracing across systems", required = false) String businessTransactionId
  ) throws Exception {
    log.debug("MCP Tool: listOrders(salesChannel: {}, page: {}, pageSize: {})", salesChannel, page, pageSize);

#if($interfaceDetails.contains("OAUTH"))
      ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
      String authorization = null;
      if (attributes != null) {
        HttpServletRequest request = attributes.getRequest();
        authorization = request.getHeader("Authorization");
      }
#end

    var result = fluentProducerTemplate
        .to("direct:mcpListOrders")
        .withHeader("salesChannel", salesChannel)
        .withHeader("page", page)
        .withHeader("pageSize", pageSize)
        .withHeader("cursor", cursor)
        .withHeader("transactionId", transactionId)
#if($interfaceDetails.contains("OAUTH"))
        .withHeader("Authorization", authorization)
#end
        .send();

    if (result.getMessage().getBody() instanceof Exception) {
      throw result.getMessage().getBody(Exception.class);
    } else {
      return result.getMessage().getBody(List.class);
    }
  }
#end

#if($interfaceOperations.contains("CRO"))
  // =========================================================================
  // CREATE ORDER
  // =========================================================================

  @McpTool(name = "createOrder", description = "Create a new order with customer details, product information, and shipping preferences")
  Order createOrder(
      @McpToolParam(description = "Order object containing salesChannel, items with productName, quantity, and price") Order order,
      @McpToolParam(description = "Client-generated correlation ID for distributed tracing and logging", required = false) String transactionId,
      @McpToolParam(description = "Business process correlation ID for end-to-end transaction tracing across systems", required = false) String businessTransactionId
  ) throws Exception {
    log.debug("MCP Tool: createOrder(salesChannel: {}, items: {}, transactionId: {}, businessTransactionId: {})",
        order.getSalesChannel(), order.getItems(), transactionId, businessTransactionId);

#if($interfaceDetails.contains("OAUTH"))
      ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
      String authorization = null;
      if (attributes != null) {
        HttpServletRequest request = attributes.getRequest();
        authorization = request.getHeader("Authorization");
      }
#end

    var result = fluentProducerTemplate
        .to("direct:mcpCreateOrder")
        .withHeader("transactionId", transactionId)
#if($interfaceDetails.contains("OAUTH"))
        .withHeader("Authorization", authorization)
#end
        .withBody(order)
        .send();

    if (result.getMessage().getBody() instanceof Exception) {
      throw result.getMessage().getBody(Exception.class);
    } else {
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
        return result.getMessage().getBody(Order.class);
#else
      // a null tool result cannot be encoded by the MCP server, so fall back to the input order
      var body = result.getMessage().getBody(Order.class);
      return body != null ? body : order;
#end
    }
  }
#end

#if($interfaceOperations.contains("CRB"))
  // =========================================================================
  // BATCH CREATE ORDERS
  // =========================================================================

  @McpTool(name = "batchCreateOrders", description = "Create multiple orders in a single batch operation")
  List<Order> batchCreateOrders(
      @McpToolParam(description = "List of order objects, each containing salesChannel, items with productName, quantity, and price") List<Order> orders,
      @McpToolParam(description = "Client-generated correlation ID for distributed tracing and logging", required = false) String transactionId,
      @McpToolParam(description = "Business process correlation ID for end-to-end transaction tracing across systems", required = false) String businessTransactionId
  ) throws Exception {
    log.debug("MCP Tool: batchCreateOrders(orderCount: {}, transactionId: {}, businessTransactionId: {})",
        orders.size(), transactionId, businessTransactionId);

#if($interfaceDetails.contains("OAUTH"))
      ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
      String authorization = null;
      if (attributes != null) {
        HttpServletRequest request = attributes.getRequest();
        authorization = request.getHeader("Authorization");
      }
#end

    var result = fluentProducerTemplate
        .to("direct:mcpCreateOrdersBatch")
        .withHeader("transactionId", transactionId)
#if($interfaceDetails.contains("OAUTH"))
        .withHeader("Authorization", authorization)
#end
        .withBody(orders)
        .send();

    if (result.getMessage().getBody() instanceof Exception) {
      throw result.getMessage().getBody(Exception.class);
    } else {
#if ($backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO")
          || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
        return result.getMessage().getBody(List.class);
#else
      // a null tool result cannot be encoded by the MCP server, so fall back to the input list
      var body = result.getMessage().getBody(List.class);
      return body != null ? body : orders;
#end
    }
  }
#end

#if($interfaceOperations.contains("UPO"))
  // =========================================================================
  // UPDATE ORDER
  // =========================================================================

  @McpTool(name = "updateOrder", description = "Partially update an existing order by providing only the fields to change")
  Order updateOrder(
      @McpToolParam(description = "Order object with id of the order to update and only the fields to modify (salesChannel, status, items)") Order order,
      @McpToolParam(description = "Client-generated correlation ID for distributed tracing and logging", required = false) String transactionId,
      @McpToolParam(description = "Business process correlation ID for end-to-end transaction tracing across systems", required = false) String businessTransactionId
  ) throws Exception {
    log.debug("MCP Tool: updateOrder(id: {})", order.getId());

#if($interfaceDetails.contains("OAUTH"))
      ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
      String authorization = null;
      if (attributes != null) {
        HttpServletRequest request = attributes.getRequest();
        authorization = request.getHeader("Authorization");
      }
#end

    var result = fluentProducerTemplate
        .to("direct:mcpUpdateOrder")
        .withHeader("id", order.getId())
        .withHeader("transactionId", transactionId)
#if($interfaceDetails.contains("OAUTH"))
        .withHeader("Authorization", authorization)
#end
        .withBody(order)
        .send();

    if (result.getMessage().getBody() instanceof Exception) {
      throw result.getMessage().getBody(Exception.class);
    } else {
#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendSqlOperations.contains("UPO") || $backendJpaOperations.contains("UPO") || $backendGrpcOperations.contains("UPO") || $backendMockOperations.contains("UPO"))
        return result.getMessage().getBody(Order.class);
#else
      // a null tool result cannot be encoded by the MCP server, so fall back to the input order
      var body = result.getMessage().getBody(Order.class);
      return body != null ? body : order;
#end
    }
  }
#end

#if($interfaceOperations.contains("REO"))
  // =========================================================================
  // REPLACE ORDER
  // =========================================================================

  @McpTool(name = "replaceOrder", description = "Completely replace an existing order with new data. All fields must be provided.")
  Order replaceOrder(
      @McpToolParam(description = "Complete order object with id of the order to replace, salesChannel, and items with productName, quantity, and price")
      Order order,
      @McpToolParam(description = "Client-generated correlation ID for distributed tracing and logging", required = false) String transactionId,
      @McpToolParam(description = "Business process correlation ID for end-to-end transaction tracing across systems", required = false) String businessTransactionId
  ) throws Exception {
    log.debug("MCP Tool: replaceOrder(id: {})", order.getId());

#if($interfaceDetails.contains("OAUTH"))
      ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
      String authorization = null;
      if (attributes != null) {
        HttpServletRequest request = attributes.getRequest();
        authorization = request.getHeader("Authorization");
      }
#end

    var result = fluentProducerTemplate
        .to("direct:mcpReplaceOrder")
        .withHeader("id", order.getId())
        .withHeader("transactionId", transactionId)
#if($interfaceDetails.contains("OAUTH"))
        .withHeader("Authorization", authorization)
#end
        .withBody(order)
        .send();

    if (result.getMessage().getBody() instanceof Exception) {
      throw result.getMessage().getBody(Exception.class);
    } else {
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
        return result.getMessage().getBody(Order.class);
#else
      // a null tool result cannot be encoded by the MCP server, so fall back to the input order
      var body = result.getMessage().getBody(Order.class);
      return body != null ? body : order;
#end
    }
  }
#end

#if($interfaceOperations.contains("DEO"))
  // =========================================================================
  // DELETE ORDER
  // =========================================================================

  @McpTool(name = "deleteOrder", description = "Delete an existing order by its ID and sales channel")
  String deleteOrder(
      @McpToolParam(description = "The order ID to delete") String id,
      @McpToolParam(description = "Sales channel") String salesChannel,
      @McpToolParam(description = "Client-generated correlation ID for distributed tracing and logging", required = false) String transactionId,
      @McpToolParam(description = "Business process correlation ID for end-to-end transaction tracing across systems", required = false) String businessTransactionId
  ) throws Exception {
    log.debug("MCP Tool: deleteOrder(id: {}, salesChannel: {})", id, salesChannel);

#if($interfaceDetails.contains("OAUTH"))
      ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    String authorization = null;
    if (attributes != null) {
      HttpServletRequest request = attributes.getRequest();
      authorization = request.getHeader("Authorization");
    }
#end

    var result = fluentProducerTemplate
        .to("direct:mcpDeleteOrder")
        .withHeader("id", id)
        .withHeader("salesChannel", salesChannel)
        .withHeader("transactionId", transactionId)
#if($interfaceDetails.contains("OAUTH"))
        .withHeader("Authorization", authorization)
#end
        .send();

    if (result.getMessage().getBody() instanceof Exception) {
      throw result.getMessage().getBody(Exception.class);
    } else {
      return "Order deleted successfully! OrderId: " + id;
    }
  }
#end

#if(!$interfaceOperations.contains("LSO") && !$interfaceOperations.contains("GEO") && !$interfaceOperations.contains("CRO") && !$interfaceOperations.contains("DEO") && !$interfaceOperations.contains("UPO") && !$interfaceOperations.contains("REO") && !$interfaceOperations.contains("CRB"))
  @McpTool(name = "ping", description = "Ping the MCP server to check if it is running")
  String ping() {
    return "pong";
  }
#end

  /**
   * Customizes the spring-ai MCP sync server.
   *
   * <p>Disables the MCP layer's JSON-schema input validation so that request validation happens in
   * the Camel routes (which throw ValidationException / DataNotFoundException handled by the global
   * error handler) — the behaviour the integration tests exercise. It is disabled because the
   * generated MCP model enums (e.g. {@code Order.status}) serialize via Jackson {@code @JsonValue}
   * (e.g. {@code "Pending"}), whereas the tool input schema is generated from the enum constant
   * names (e.g. {@code "PENDING"}); schema validation would otherwise wrongly reject every valid
   * order.
   *
   * <p>spring-ai injects a single {@code Optional<McpSyncServerCustomizer>} into its
   * {@code mcpSyncServer} bean and already registers a servlet customizer that sets
   * {@code immediateExecution(true)}. This {@link Primary} customizer takes that single slot, so it
   * re-applies {@code immediateExecution(true)} to preserve the servlet behaviour in addition to
   * disabling input validation.
   */
  @Configuration
  static class McpServerCustomizerConfig {

    @Bean
    @Primary
    McpSyncServerCustomizer camelBeeMcpSyncServerCustomizer() {
      return spec -> spec.immediateExecution(true).validateToolInputs(false);
    }
  }
}
