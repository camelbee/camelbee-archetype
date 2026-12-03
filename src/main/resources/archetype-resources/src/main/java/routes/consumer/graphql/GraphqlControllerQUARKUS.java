#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "GRAPHQL")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.graphql;

import ${package}.exception.GraphQlErrorException;
#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("CRB") || $interfaceOperations.contains("GEO") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO"))
import ${package}.model.api.graphql.Order;
#end
#if($interfaceOperations.contains("LSO"))
import ${package}.model.api.graphql.OrderConnection;
import ${package}.model.api.graphql.PaginationInput;
#end
#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("CRB") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO"))
import ${package}.model.api.graphql.OrderInput;
#end
import io.vertx.ext.web.RoutingContext;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.FluentProducerTemplate;
import org.eclipse.microprofile.graphql.Description;
import org.eclipse.microprofile.graphql.GraphQLApi;
import org.eclipse.microprofile.graphql.Mutation;
import org.eclipse.microprofile.graphql.Name;
import org.eclipse.microprofile.graphql.NonNull;
import org.eclipse.microprofile.graphql.Query;

/**
 * Order Service GraphQL.
 */
@Slf4j
@GraphQLApi
public class GraphqlController {

  @Inject
  RoutingContext routingContext;

  @Inject
  protected FluentProducerTemplate fluentProducerTemplate;

#if($interfaceOperations.contains("GEO"))
  /**
   * GetOrder Query Operations.
   */
  @Query("order")
  @Description("Get a single order by ID and sales channel")
  public Order order(@Name("id") @NonNull String id, @Name("salesChannel") @NonNull String salesChannel) {
    log.debug("GraphQL Query: order(id: {}, salesChannel: {})", id, salesChannel);

    String transactionId = routingContext.request().getHeader("transactionId");
#if($interfaceDetails.contains("OAUTH"))
    String authorization = routingContext.request().getHeader("Authorization");
#end

    var result = fluentProducerTemplate
        .to("direct:graphqlGetOrder")
        .withHeader("id", id)
        .withHeader("salesChannel", salesChannel)
        .withHeader("transactionId", transactionId)
#if($interfaceDetails.contains("OAUTH"))
        .withHeader("Authorization", authorization)
#end
        .send();

    if (result.getMessage().getBody() instanceof GraphQlErrorException) {
      throw result.getMessage().getBody(GraphQlErrorException.class);
    } else {
      return result.getMessage().getBody(Order.class);
    }

}
#end

#if($interfaceOperations.contains("LSO"))
  /**
   * OrderConnection.
   */
  @Query("orders")
  @Description("List orders with pagination")
  public OrderConnection orders(@Name("salesChannel") @NonNull String salesChannel,
      @Name("pagination") PaginationInput pagination) {
    log.debug("GraphQL Query: orders(salesChannel: {}, pagination: {})", salesChannel, pagination);

    String transactionId = routingContext.request().getHeader("transactionId");
#if($interfaceDetails.contains("OAUTH"))
    String authorization = routingContext.request().getHeader("Authorization");
#end

    if (pagination == null) {
      pagination = new PaginationInput();
    }

    var result = fluentProducerTemplate
        .to("direct:graphqlListOrders")
        .withHeader("salesChannel", salesChannel)
        .withHeader("page", pagination.page)
        .withHeader("pageSize", pagination.pageSize)
        .withHeader("cursor", pagination.cursor)
        .withHeader("transactionId", transactionId)
#if($interfaceDetails.contains("OAUTH"))
        .withHeader("Authorization", authorization)
#end
        .send();

    if (result.getMessage().getBody() instanceof GraphQlErrorException) {
      throw result.getMessage().getBody(GraphQlErrorException.class);
    } else {
      return result.getMessage().getBody(OrderConnection.class);
    }

  }
#end


#if(!$interfaceOperations.contains("LSO") && !$interfaceOperations.contains("GEO"))
  @Query("ping")
  public String ping() {
    return "pong";
  }
#end


#if($interfaceOperations.contains("CRO"))
  /**
   * CreateOrder Mutation Operations.
   */
  @Mutation("createOrder")
  @Description("Create a new order")
  public Order createOrder(@Name("order") @Valid @NonNull OrderInput order) {
    log.debug("GraphQL Mutation: createOrder(order: {})", order);

    String transactionId = routingContext.request().getHeader("transactionId");
#if($interfaceDetails.contains("OAUTH"))
      String authorization = routingContext.request().getHeader("Authorization");
#end

    var result = fluentProducerTemplate
        .to("direct:graphqlCreateOrder")
        .withHeader("transactionId", transactionId)
#if($interfaceDetails.contains("OAUTH"))
        .withHeader("Authorization", authorization)
#end
        .withBody(order)
        .send();


    if (result.getMessage().getBody() instanceof GraphQlErrorException) {
      throw result.getMessage().getBody(GraphQlErrorException.class);
    } else {
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
        return result.getMessage().getBody(Order.class);
#else
        return null;
#end
    }

  }
#end

#if($interfaceOperations.contains("CRB"))
  /**
   * CreateOrdersBatch Mutation Operations.
   */
  @Mutation("createOrdersBatch")
  @Description("Create multiple orders in batch")
  public List<Order> createOrdersBatch(@Name("orders") @Valid @NonNull List<OrderInput> orders) {
    log.debug("GraphQL Mutation: createOrdersBatch with {} orders", orders.size());

    String transactionId = routingContext.request().getHeader("transactionId");
#if($interfaceDetails.contains("OAUTH"))
      String authorization = routingContext.request().getHeader("Authorization");
#end

    var result = fluentProducerTemplate
        .to("direct:graphqlCreateOrdersBatch")
        .withHeader("transactionId", transactionId)
#if($interfaceDetails.contains("OAUTH"))
        .withHeader("Authorization", authorization)
#end
        .withBody(orders)
        .send();


    if (result.getMessage().getBody() instanceof GraphQlErrorException) {
      throw result.getMessage().getBody(GraphQlErrorException.class);
    } else {
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
      return result.getMessage().getBody(List.class);
#else
      return null;
#end
    }

  }
#end

#if($interfaceOperations.contains("UPO"))
  /**
   * UpdateOrder.
   */
  @Mutation("updateOrder")
  @Description("Update an existing order (partial update)")
  public Order updateOrder(@Name("id") @NonNull String id, @Name("order") @Valid @NonNull OrderInput order) {
    log.debug("GraphQL Mutation: updateOrder(id: {}, order: {})", id, order);

    String transactionId = routingContext.request().getHeader("transactionId");
#if($interfaceDetails.contains("OAUTH"))
      String authorization = routingContext.request().getHeader("Authorization");
#end

    var result = fluentProducerTemplate
        .to("direct:graphqlUpdateOrder")
        .withHeader("id", id)
        .withHeader("transactionId", transactionId)
#if($interfaceDetails.contains("OAUTH"))
        .withHeader("Authorization", authorization)
#end
        .withBody(order)
        .send();

    if (result.getMessage().getBody() instanceof GraphQlErrorException) {
      throw result.getMessage().getBody(GraphQlErrorException.class);
    } else {
#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendSqlOperations.contains("UPO") || $backendJpaOperations.contains("UPO") || $backendGrpcOperations.contains("UPO") || $backendMockOperations.contains("UPO"))
      return result.getMessage().getBody(Order.class);
#else
      return null;
#end
    }

  }
#end

#if($interfaceOperations.contains("REO"))
  /**
   * ReplaceOrder.
   */
  @Mutation("replaceOrder")
  @Description("Replace an existing order (complete replacement)")
  public Order replaceOrder(@Name("id") @NonNull String id, @Name("order") @Valid @NonNull OrderInput order) {
    log.debug("GraphQL Mutation: replaceOrder(id: {}, order: {})", id, order);

    String transactionId = routingContext.request().getHeader("transactionId");
#if($interfaceDetails.contains("OAUTH"))
      String authorization = routingContext.request().getHeader("Authorization");
#end


    var result = fluentProducerTemplate
        .to("direct:graphqlReplaceOrder")
        .withHeader("id", id)
        .withHeader("transactionId", transactionId)
#if($interfaceDetails.contains("OAUTH"))
        .withHeader("Authorization", authorization)
#end
        .withBody(order)
        .send();


    if (result.getMessage().getBody() instanceof GraphQlErrorException) {
      throw result.getMessage().getBody(GraphQlErrorException.class);
    } else {
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
      return result.getMessage().getBody(Order.class);
#else
      return null;
#end
    }

  }
#end

#if($interfaceOperations.contains("DEO"))
  /**
   * DeleteOrder.
   */
  @Mutation("deleteOrder")
  @Description("Delete an order")
  public Boolean deleteOrder(@Name("id") @NonNull String id, @Name("salesChannel") @NonNull String salesChannel) {
    log.debug("GraphQL Mutation: deleteOrder(id: {}, salesChannel: {})", id, salesChannel);

    String transactionId = routingContext.request().getHeader("transactionId");
#if($interfaceDetails.contains("OAUTH"))
      String authorization = routingContext.request().getHeader("Authorization");
#end
    log.debug("GraphQL Query: order(id: {}, salesChannel: {})", id, salesChannel);

    var result = fluentProducerTemplate
        .to("direct:graphqlDeleteOrder")
        .withHeader("id", id)
        .withHeader("salesChannel", salesChannel)
        .withHeader("transactionId", transactionId)
#if($interfaceDetails.contains("OAUTH"))
        .withHeader("Authorization", authorization)
#end
        .send();


    if (result.getMessage().getBody() instanceof GraphQlErrorException) {
      throw result.getMessage().getBody(GraphQlErrorException.class);
    } else {
      return Boolean.TRUE;
    }

  }
#end
}