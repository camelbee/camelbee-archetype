#parse("/__interface_details_operations.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "GRAPHQL")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.graphql;

import static org.apache.camel.Exchange.HTTP_RESPONSE_CODE;

import ${package}.exception.GenericExceptionHandler;
import ${package}.mapper.api.GraphqlOrderMapper;
import ${package}.model.api.graphql.OrderInput;
import ${package}.model.api.graphql.OrderConnection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.builder.RouteBuilder;
import org.camelbee.config.CamelBeeRouteConfigurer;
#if($interfaceDetails.contains("OAUTH"))
import org.camelbee.security.routes.utils.JwtAuthorizationUtils;
import org.camelbee.security.routes.exception.InsufficientPrivilegesException;
#end
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Grpahql Listener Route.
 *
 * @author camelbee
 */
#if( $framework.equals("SPRINGBOOT"))
@Component
#elseif( $framework.equals("QUARKUS"))
@ApplicationScoped
#end
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("PMD.TooManyStaticImports")
public class GraphqlConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;

  final GraphqlOrderMapper graphqlOrderMapper;

  /**
   * Configure.
   *
   * @throws Exception the exception
   */
  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(genericExceptionHandler.appErrorHandler());

#if($interfaceOperations.contains("LSO"))
    from("direct:graphqlListOrders")
        .routeId("graphqlListOrdersRoute")
#if($interfaceDetails.contains("OAUTH"))
        .to("direct:validateJWT")
        .process(exchange -> {
          if (!JwtAuthorizationUtils.hasAllRoles(exchange, "app-service", "listOrders")) {
            throw new InsufficientPrivilegesException("ERROR-AUTH010", "Insufficient privileges");
          }
          if (!JwtAuthorizationUtils.hasScope(exchange, "camelbee-scope")) {
            throw new InsufficientPrivilegesException("ERROR-AUTH011", "Insufficient privileges");
          }
        })
#end
        .to("direct:centralListOrders")
        .process(e -> {

          OrderConnection orderConnection = new OrderConnection();
#if( $framework.equals("SPRINGBOOT"))
          orderConnection.setTotalOrders(e.getIn().getHeader("totalPages", Long.class));
          orderConnection.setTotalOrders( e.getIn().getHeader("totalOrders", Long.class));
          orderConnection.setCurrentPage(e.getIn().getHeader("page", Integer.class));
          orderConnection.setPageSize(e.getIn().getHeader("pageSize", Integer.class));
          orderConnection.setNextCursor(e.getIn().getHeader("nextCursor", String.class));

          orderConnection.setOrders(graphqlOrderMapper.domainToGraphqlOrders((List<${package}.model.domain.Order>) e.getIn().getBody()));
#elseif( $framework.equals("QUARKUS"))
          orderConnection.totalPages = e.getIn().getHeader("totalPages", Long.class).intValue();
          orderConnection.totalOrders = e.getIn().getHeader("totalOrders", Long.class).intValue();
          orderConnection.currentPage = e.getIn().getHeader("page", Integer.class);
          orderConnection.pageSize = e.getIn().getHeader("pageSize", Integer.class);
          orderConnection.nextCursor = e.getIn().getHeader("nextCursor", String.class);

          orderConnection.orders = graphqlOrderMapper.domainToGraphqlOrders((List<${package}.model.domain.Order>) e.getIn().getBody());
#end

          e.getIn().setBody(orderConnection);
        });
#end


#if($interfaceOperations.contains("CRO"))
    from("direct:graphqlCreateOrder")
        .routeId("graphqlCreateOrderRoute")
#if($interfaceDetails.contains("OAUTH"))
        .to("direct:validateJWT")
        .process(exchange -> {
          if (!JwtAuthorizationUtils.hasAllRoles(exchange, "app-service", "createOrder")) {
            throw new InsufficientPrivilegesException("ERROR-AUTH010", "Insufficient privileges");
          }
          if (!JwtAuthorizationUtils.hasScope(exchange, "camelbee-scope")) {
            throw new InsufficientPrivilegesException("ERROR-AUTH011", "Insufficient privileges");
          }
        })
#end
        .convertBodyTo(${package}.model.domain.Order.class)
        .to("direct:centralCreateOrder")
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
        .convertBodyTo(${package}.model.api.graphql.Order.class);
#else
        .setBody(constant((Object) null));
#end
#end

#if($interfaceOperations.contains("CRB"))
    from("direct:graphqlCreateOrdersBatch")
        .routeId("graphqlCreateOrdersBatchRoute")
#if($interfaceDetails.contains("OAUTH"))
        .to("direct:validateJWT")
        .process(exchange -> {
          if (!JwtAuthorizationUtils.hasAllRoles(exchange, "app-service", "createOrderBatch")) {
            throw new InsufficientPrivilegesException("ERROR-AUTH010", "Insufficient privileges");
          }
          if (!JwtAuthorizationUtils.hasScope(exchange, "camelbee-scope")) {
            throw new InsufficientPrivilegesException("ERROR-AUTH011", "Insufficient privileges");
          }
        })
#end
        .process(e -> {
          e.getIn().setBody(graphqlOrderMapper.orderInputToDomainOrders(List.of(e.getIn().getBody(OrderInput[].class))));
        })
        // call the central create Order Route
        .to("direct:centralCreateOrdersBatch")
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO") || $backendCassandraOperations.contains("CRO") || $backendMongoDbOperations.contains("CRO") || $backendAwsDynamoDbOperations.contains("CRO"))
      .process(e -> {
        Object body = e.getIn().getBody();
        List<${package}.model.domain.Order> domainOrders = (body instanceof List) ? (List<${package}.model.domain.Order>) body : java.util.Collections.emptyList();
        e.getIn().setBody(graphqlOrderMapper.domainToGraphqlOrders(domainOrders));
       });
#else
      .process(e -> e.getIn().setBody(java.util.Collections.emptyList()));
#end

#end

#if($interfaceOperations.contains("GEO"))
    from("direct:graphqlGetOrder")
        .routeId("graphqlGetOrderRoute")
#if($interfaceDetails.contains("OAUTH"))
        .to("direct:validateJWT")
        .process(exchange -> {
          if (!JwtAuthorizationUtils.hasAllRoles(exchange, "app-service", "getOrder")) {
            throw new InsufficientPrivilegesException("ERROR-AUTH010", "Insufficient privileges");
          }
          if (!JwtAuthorizationUtils.hasScope(exchange, "camelbee-scope")) {
            throw new InsufficientPrivilegesException("ERROR-AUTH011", "Insufficient privileges");
          }
        })
#end
        .to("direct:centralGetOrder")
        .convertBodyTo(${package}.model.api.graphql.Order.class);
#end

#if($interfaceOperations.contains("REO"))
    from("direct:graphqlReplaceOrder")
        .routeId("graphqlReplaceOrderRoute")
#if($interfaceDetails.contains("OAUTH"))
        .to("direct:validateJWT")
        .process(exchange -> {
          if (!JwtAuthorizationUtils.hasAllRoles(exchange, "app-service", "replaceOrder")) {
            throw new InsufficientPrivilegesException("ERROR-AUTH010", "Insufficient privileges");
          }
          if (!JwtAuthorizationUtils.hasScope(exchange, "camelbee-scope")) {
            throw new InsufficientPrivilegesException("ERROR-AUTH011", "Insufficient privileges");
          }
        })
#end
        .convertBodyTo(${package}.model.domain.Order.class)
        .to("direct:centralReplaceOrder")
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
        .convertBodyTo(${package}.model.api.graphql.Order.class);
#else
        .setBody(constant((Object) null));
#end
#end

#if($interfaceOperations.contains("UPO"))
    from("direct:graphqlUpdateOrder")
        .routeId("graphqlUpdateOrderRoute")
#if($interfaceDetails.contains("OAUTH"))
        .to("direct:validateJWT")
        .process(exchange -> {
          if (!JwtAuthorizationUtils.hasAllRoles(exchange, "app-service", "updateOrder")) {
            throw new InsufficientPrivilegesException("ERROR-AUTH010", "Insufficient privileges");
          }
          if (!JwtAuthorizationUtils.hasScope(exchange, "camelbee-scope")) {
            throw new InsufficientPrivilegesException("ERROR-AUTH011", "Insufficient privileges");
          }
        })
#end
        .convertBodyTo(${package}.model.domain.Order.class)
        .to("direct:centralUpdateOrder")
#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendSqlOperations.contains("UPO") || $backendJpaOperations.contains("UPO") || $backendGrpcOperations.contains("UPO") || $backendMockOperations.contains("UPO"))
        .convertBodyTo(${package}.model.api.graphql.Order.class);
#else
        .setBody(constant((Object) null));
#end
#end

#if($interfaceOperations.contains("DEO"))
    // CPD-OFF
    from("direct:graphqlDeleteOrder")
        .routeId("graphqlDeleteOrderRoute")
#if($interfaceDetails.contains("OAUTH"))
        .to("direct:validateJWT")
        .process(exchange -> {
          if (!JwtAuthorizationUtils.hasAllRoles(exchange, "app-service", "deleteOrder")) {
            throw new InsufficientPrivilegesException("ERROR-AUTH010", "Insufficient privileges");
          }
          if (!JwtAuthorizationUtils.hasScope(exchange, "camelbee-scope")) {
            throw new InsufficientPrivilegesException("ERROR-AUTH011", "Insufficient privileges");
          }
        })
#end
        .process(e -> {
          /*
          for delete operation we are creating an order object to send the delete order event for messaging backends,
          for rest, db, or soap header values are enough
           */
          e.getIn().setBody(${package}.model.domain.Order.builder()
              .id(e.getIn().getHeader("id", String.class))
              .salesChannel(e.getIn().getHeader("salesChannel", String.class))
              .build());
        })
        .convertBodyTo(${package}.model.domain.Order.class)
        .to("direct:centralDeleteOrder")
        .setBody(constant((Object) null));
#end

  }

}
