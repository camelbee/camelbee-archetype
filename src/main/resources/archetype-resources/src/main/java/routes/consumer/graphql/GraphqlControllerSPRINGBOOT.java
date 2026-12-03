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
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.FluentProducerTemplate;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Order Service GraphQL.
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class GraphqlController {

  @Inject
  protected FluentProducerTemplate fluentProducerTemplate;

#if($interfaceOperations.contains("GEO"))
  /**
   * GetOrder Query Operations.
   */
  @QueryMapping
  public Order order(@Argument("id") String id, @Argument("salesChannel") String salesChannel) {
    log.debug("GraphQL Query: order(id: {}, salesChannel: {})", id, salesChannel);

    ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    String transactionId = attrs.getRequest().getHeader("transactionId");
#if($interfaceDetails.contains("OAUTH"))
      String authorization = attrs.getRequest().getHeader("Authorization");
#end


    var result = fluentProducerTemplate
        .to("direct:graphqlGetOrder")
        .withHeader("transactionId", transactionId)
        .withHeader("id", id)
        .withHeader("salesChannel", salesChannel)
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
  @QueryMapping
  public OrderConnection orders(@Argument("salesChannel") String salesChannel,
      @Argument("pagination") PaginationInput pagination) {
    log.debug("GraphQL Query: orders(salesChannel: {}, pagination: {})", salesChannel, pagination);

    ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    String transactionId = attrs.getRequest().getHeader("transactionId");
#if($interfaceDetails.contains("OAUTH"))
      String authorization = attrs.getRequest().getHeader("Authorization");
#end

    if (pagination == null) {
      pagination = new PaginationInput(); // Use default values
    }

    var result = fluentProducerTemplate
        .to("direct:graphqlListOrders")
        .withHeader("salesChannel", salesChannel)
        .withHeader("page", pagination.getPage())
        .withHeader("pageSize", pagination.getPageSize())
        .withHeader("cursor", pagination.getCursor())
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

#if($interfaceOperations.contains("CRO"))
  /**
   * CreateOrder Mutation Operations.
   */
  @MutationMapping
  public Order createOrder(@Argument("order") @Valid OrderInput order) {
    log.debug("GraphQL Mutation: createOrder(order: {})", order);

    ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    String transactionId = attrs.getRequest().getHeader("transactionId");
#if($interfaceDetails.contains("OAUTH"))
    String authorization = attrs.getRequest().getHeader("Authorization");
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
      return result.getMessage().getBody(Order.class);
    }

  }
#end

#if($interfaceOperations.contains("CRB"))
  /**
   * CreateOrdersBatch Mutation Operations.
   */
  @MutationMapping
  public List<Order> createOrdersBatch(@Argument("orders") @Valid List<OrderInput> orders) {
    log.debug("GraphQL Mutation: createOrdersBatch with {} orders", orders.size());

    ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    String transactionId = attrs.getRequest().getHeader("transactionId");
#if($interfaceDetails.contains("OAUTH"))
      String authorization = attrs.getRequest().getHeader("Authorization");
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
      return result.getMessage().getBody(List.class);
    }

  }
#end

#if($interfaceOperations.contains("UPO"))
  /**
   * UpdateOrder.
   */
  @MutationMapping
  public Order updateOrder(@Argument("id") String id, @Argument("order") @Valid OrderInput order) {
    log.debug("GraphQL Mutation: updateOrder(id: {}, order: {})", id, order);

    ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    String transactionId = attrs.getRequest().getHeader("transactionId");
#if($interfaceDetails.contains("OAUTH"))
      String authorization = attrs.getRequest().getHeader("Authorization");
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
      return result.getMessage().getBody(Order.class);
    }

  }
#end

#if($interfaceOperations.contains("REO"))
  /**
   * ReplaceOrder.
   */
  @MutationMapping
  public Order replaceOrder(@Argument("id") String id, @Argument("order") @Valid OrderInput order) {
    log.debug("GraphQL Mutation: replaceOrder(id: {}, order: {})", id, order);

    ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    String transactionId = attrs.getRequest().getHeader("transactionId");
#if($interfaceDetails.contains("OAUTH"))
      String authorization = attrs.getRequest().getHeader("Authorization");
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
      return result.getMessage().getBody(Order.class);
    }
  }
#end

#if($interfaceOperations.contains("DEO"))
  /**
   * DeleteOrder.
   */
  @MutationMapping
  public Boolean deleteOrder(@Argument("id") String id, @Argument("salesChannel") String salesChannel) {
    log.debug("GraphQL Mutation: deleteOrder(id: {}, salesChannel: {})", id, salesChannel);

    ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    String transactionId = attrs.getRequest().getHeader("transactionId");
#if($interfaceDetails.contains("OAUTH"))
      String authorization = attrs.getRequest().getHeader("Authorization");
#end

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
