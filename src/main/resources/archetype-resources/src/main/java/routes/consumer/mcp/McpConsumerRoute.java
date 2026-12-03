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

import static org.apache.camel.Exchange.HTTP_RESPONSE_CODE;
import ${package}.mapper.api.McpOrderMapper;
import ${package}.exception.GenericExceptionHandler;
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
 * Mcp Listener Route.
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
public class McpConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;

  final McpOrderMapper mcpOrderMapper;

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
    from("direct:mcpListOrders")
        .routeId("mcpListOrdersRoute")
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
          e.getIn().setBody(mcpOrderMapper.domainToMcpOrders((List<${package}.model.domain.Order>) e.getIn().getBody()));
        });
#end


#if($interfaceOperations.contains("CRO"))
    from("direct:mcpCreateOrder")
        .routeId("mcpCreateOrderRoute")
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
        .convertBodyTo(${package}.model.api.mcp.Order.class);
#else
        .setBody(constant((Object) null));
#end
#end

#if($interfaceOperations.contains("CRB"))
    from("direct:mcpCreateOrdersBatch")
        .routeId("mcpCreateOrdersBatchRoute")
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
          e.getIn().setBody(mcpOrderMapper.mcpToDomainOrders((List<${package}.model.api.mcp.Order>) e.getIn().getBody()));
        })
        // call the central create Order Route
        .to("direct:centralCreateOrdersBatch")
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
      .process(e -> {
        e.getIn().setBody(mcpOrderMapper.domainToMcpOrders((List<${package}.model.domain.Order>) e.getIn().getBody()));
       });
#else
      .setBody(constant((Object) null));
#end

#end

#if($interfaceOperations.contains("GEO"))
    from("direct:mcpGetOrder")
        .routeId("mcpGetOrderRoute")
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
        .convertBodyTo(${package}.model.api.mcp.Order.class);
#end

#if($interfaceOperations.contains("REO"))
    from("direct:mcpReplaceOrder")
        .routeId("mcpReplaceOrderRoute")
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
        .convertBodyTo(${package}.model.api.mcp.Order.class);
#else
        .setBody(constant((Object) null));
#end
#end

#if($interfaceOperations.contains("UPO"))
    from("direct:mcpUpdateOrder")
        .routeId("mcpUpdateOrderRoute")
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
        .convertBodyTo(${package}.model.api.mcp.Order.class);
#else
        .setBody(constant((Object) null));
#end
#end

#if($interfaceOperations.contains("DEO"))
    // CPD-OFF
    from("direct:mcpDeleteOrder")
        .routeId("mcpDeleteOrderRoute")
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
