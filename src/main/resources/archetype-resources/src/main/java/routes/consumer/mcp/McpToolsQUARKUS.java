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
import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;
import io.quarkiverse.mcp.server.ToolCallException;
import io.smallrye.common.annotation.Blocking;
import io.vertx.ext.web.RoutingContext;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.FluentProducerTemplate;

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
@Singleton
@Blocking  // FluentProducerTemplate.send() is blocking; must not run on the vert.x event loop
@Slf4j
public class McpTools {

  @Inject
  FluentProducerTemplate fluentProducerTemplate;

  @Inject
  RoutingContext routingContext;

#if($interfaceOperations.contains("GEO"))
  // =========================================================================
  // GET ORDER
  // =========================================================================

  @Tool(description = "Retrieve a specific order by its ID and sales channel")
  Order getOrder(
      @ToolArg(description = "The order ID") String id,
      @ToolArg(description = "Sales channel (e.g. WEB, MOBILE, STORE)") String salesChannel,
      @ToolArg(description = "Client-generated correlation ID for distributed tracing and logging", required = false) String transactionId,
      @ToolArg(description = "Business process correlation ID for end-to-end transaction tracing across systems", required = false) String businessTransactionId
  ) {
    log.debug("MCP Tool: getOrder(id: {}, salesChannel: {})", id, salesChannel);

#if($interfaceDetails.contains("OAUTH"))
      String authorization = routingContext.request().getHeader("Authorization");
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

    if (result.getMessage().getBody() instanceof ToolCallException) {
      throw result.getMessage().getBody(ToolCallException.class);
    } else {
      return result.getMessage().getBody(Order.class);
    }
  }
#end

#if($interfaceOperations.contains("LSO"))
  // =========================================================================
  // LIST ORDERS
  // =========================================================================

  @Tool(description = "List orders with pagination, filtered by sales channel")
  List<Order> listOrders(
      @ToolArg(description = "Sales channel to filter by") String salesChannel,
      @ToolArg(description = "Page number", defaultValue = "1") int page,
      @ToolArg(description = "Number of orders per page", defaultValue = "10") int pageSize,
      @ToolArg(description = "Cursor for cursor-based pagination (returned as nextCursor from previous page)", required = false) String cursor,
      @ToolArg(description = "Client-generated correlation ID for distributed tracing and logging", required = false) String transactionId,
      @ToolArg(description = "Business process correlation ID for end-to-end transaction tracing across systems", required = false) String businessTransactionId
  ) {
    log.debug("MCP Tool: listOrders(salesChannel: {}, page: {}, pageSize: {})", salesChannel, page, pageSize);

#if($interfaceDetails.contains("OAUTH"))
      String authorization = routingContext.request().getHeader("Authorization");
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

    if (result.getMessage().getBody() instanceof ToolCallException) {
      throw result.getMessage().getBody(ToolCallException.class);
    } else {
      return result.getMessage().getBody(List.class);
    }

  }
#end

#if($interfaceOperations.contains("CRO"))
  // =========================================================================
  // CREATE ORDER
  // =========================================================================

  @Tool(description = "Create a new order with customer details, product information, and shipping preferences")
  Order createOrder(
      @ToolArg(description = "Order object containing salesChannel, items with productName, quantity, and price") Order order,
      @ToolArg(description = "Client-generated correlation ID for distributed tracing and logging", required = false) String transactionId,
      @ToolArg(description = "Business process correlation ID for end-to-end transaction tracing across systems", required = false) String businessTransactionId
  ) {
    log.debug("MCP Tool: createOrder(salesChannel: {}, items: {}, transactionId: {}, businessTransactionId: {})",
        order.getSalesChannel(), order.getItems(), transactionId, businessTransactionId);

#if($interfaceDetails.contains("OAUTH"))
      String authorization = routingContext.request().getHeader("Authorization");
#end

    var result = fluentProducerTemplate
        .to("direct:mcpCreateOrder")
        .withHeader("transactionId", transactionId)
#if($interfaceDetails.contains("OAUTH"))
        .withHeader("Authorization", authorization)
#end
        .withBody(order)
        .send();

    if (result.getMessage().getBody() instanceof ToolCallException) {
      throw result.getMessage().getBody(ToolCallException.class);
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

  @Tool(description = "Create multiple orders in a single batch operation")
  List<Order> batchCreateOrders(
      @ToolArg(description = "List of order objects, each containing salesChannel, items with productName, quantity, and price") List<Order> orders,
      @ToolArg(description = "Client-generated correlation ID for distributed tracing and logging", required = false) String transactionId,
      @ToolArg(description = "Business process correlation ID for end-to-end transaction tracing across systems", required = false) String businessTransactionId
  ) {
    log.debug("MCP Tool: batchCreateOrders(orderCount: {}, transactionId: {}, businessTransactionId: {})",
        orders.size(), transactionId, businessTransactionId);

#if($interfaceDetails.contains("OAUTH"))
      String authorization = routingContext.request().getHeader("Authorization");
#end

    var result = fluentProducerTemplate
        .to("direct:mcpCreateOrdersBatch")
        .withHeader("transactionId", transactionId)
#if($interfaceDetails.contains("OAUTH"))
        .withHeader("Authorization", authorization)
#end
        .withBody(orders)
        .send();

    if (result.getMessage().getBody() instanceof ToolCallException) {
      throw result.getMessage().getBody(ToolCallException.class);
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

  @Tool(description = "Partially update an existing order by providing only the fields to change")
  Order updateOrder(
      @ToolArg(description = "Order object with id of the order to update and only the fields to modify (salesChannel, status, items)") Order order,
      @ToolArg(description = "Client-generated correlation ID for distributed tracing and logging", required = false) String transactionId,
      @ToolArg(description = "Business process correlation ID for end-to-end transaction tracing across systems", required = false) String businessTransactionId
  ) {
    log.debug("MCP Tool: updateOrder(id: {})", order.getId());

#if($interfaceDetails.contains("OAUTH"))
      String authorization = routingContext.request().getHeader("Authorization");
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

      if (result.getMessage().getBody() instanceof ToolCallException) {
        throw result.getMessage().getBody(ToolCallException.class);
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

  @Tool(description = "Completely replace an existing order with new data. All fields must be provided.")
  Order replaceOrder(
      @ToolArg(description = "Complete order object with id of the order to replace, salesChannel, and items with productName, quantity, and price")
      Order order,
      @ToolArg(description = "Client-generated correlation ID for distributed tracing and logging", required = false) String transactionId,
      @ToolArg(description = "Business process correlation ID for end-to-end transaction tracing across systems", required = false) String businessTransactionId
  ) {
    log.debug("MCP Tool: replaceOrder(id: {})", order.getId());

#if($interfaceDetails.contains("OAUTH"))
      String authorization = routingContext.request().getHeader("Authorization");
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

    if (result.getMessage().getBody() instanceof ToolCallException) {
      throw result.getMessage().getBody(ToolCallException.class);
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

  @Tool(description = "Delete an existing order by its ID and sales channel")
  String deleteOrder(
      @ToolArg(description = "The order ID to delete") String id,
      @ToolArg(description = "Sales channel") String salesChannel,
      @ToolArg(description = "Client-generated correlation ID for distributed tracing and logging", required = false) String transactionId,
      @ToolArg(description = "Business process correlation ID for end-to-end transaction tracing across systems", required = false) String businessTransactionId
  ) {
    log.debug("MCP Tool: deleteOrder(id: {}, salesChannel: {})", id, salesChannel);

#if($interfaceDetails.contains("OAUTH"))
      String authorization = routingContext.request().getHeader("Authorization");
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

    if (result.getMessage().getBody() instanceof ToolCallException) {
      throw result.getMessage().getBody(ToolCallException.class);
    } else {
      return "Order deleted successfully! OrderId: " + id;
    }

  }
#end

#if(!$interfaceOperations.contains("LSO") && !$interfaceOperations.contains("GEO") && !$interfaceOperations.contains("CRO") && !$interfaceOperations.contains("DEO") && !$interfaceOperations.contains("UPO") && !$interfaceOperations.contains("REO") && !$interfaceOperations.contains("CRB"))
  @Tool(description = "Ping the MCP server to check if it is running")
  String ping() {
    return "pong";
  }
#end
}