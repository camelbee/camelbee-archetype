#parse("/__interface_details_operations.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "GRPC")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package  ${package}.routes.consumer.grpc;

import java.util.List;
import org.apache.camel.builder.RouteBuilder;
import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;
import ${package}.model.domain.Order;
import ${package}.mapper.api.GrpcOrderMapper;
import org.apache.camel.component.grpc.GrpcConstants;


#if( $framework.equals("SPRINGBOOT"))
  import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
  import jakarta.enterprise.context.ApplicationScoped;
#end
  import lombok.RequiredArgsConstructor;
  import lombok.extern.slf4j.Slf4j;

/**
 * Grpc Listener Route.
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
public class GrpcConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
  final GrpcOrderMapper grpcOrderMapper;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);

    // camel-grpc 4.22.1+ mutes exception messages by default (clients get "Exchange processing
    // failed" instead of the ERROR-* code). Both frameworks run Camel 4.22.2 from CamelBee 4.2.0
    // (Quarkus via platform 3.40.2), so unmute for both.
    from("grpc://0.0.0.0:{{camelbee.grpc-server.port}}/${package}.order.grpc.OrderService?muteException=false").id("grpcOrderServiceRoute")
        .doTry()
        .to("direct:grpcMain")
        .doCatch(Exception.class)
        .to("direct:error")
        .end();

    from("direct:grpcMain")
        .choice()
#if($interfaceOperations.contains("CRO"))
        // CREATE ORDER
        .when(header(GrpcConstants.GRPC_METHOD_NAME_HEADER).isEqualTo("createOrder"))
        .process(e -> {
          ${package}.order.grpc.CreateOrderRequest createOrderRequest = e.getIn().getBody(${package}.order.grpc.CreateOrderRequest.class);
          e.getIn().setHeader("transactionId", createOrderRequest.getTransactionId());
          e.getIn().setBody(grpcOrderMapper.protoToDomainOrder(createOrderRequest.getOrder()));
        })
        .to("direct:centralCreateOrder")
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
        .process(e -> {
          ${package}.order.grpc.CreateOrderResponse createOrderResponse = ${package}.order.grpc.CreateOrderResponse.newBuilder()
              .setOrder(grpcOrderMapper.domainToProtoOrder(e.getIn().getBody(Order.class))).build();

          e.getIn().setBody(createOrderResponse);
        })
#else
        .process(e -> {
          ${package}.order.grpc.CreateOrderResponse createOrderResponse = ${package}.order.grpc.CreateOrderResponse.newBuilder().build();

          e.getIn().setBody(createOrderResponse);
        })
#end
#end
#if($interfaceOperations.contains("CRB"))
        // CREATE ORDERS BATCH
        .when(header(GrpcConstants.GRPC_METHOD_NAME_HEADER).isEqualTo("createOrdersBatch"))
        .process(e -> {
          ${package}.order.grpc.CreateOrdersBatchRequest createOrdersBatchRequest = e.getIn().getBody(
              ${package}.order.grpc.CreateOrdersBatchRequest.class);
          e.getIn().setHeader("transactionId", createOrdersBatchRequest.getTransactionId());
          e.getIn().setBody(grpcOrderMapper.protoToDomainOrders(createOrdersBatchRequest.getOrdersList()));
        })
        .to("direct:centralCreateOrdersBatch")
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO")) 
    .process(e -> {

      var createOrdersBatchResponse = ${package}.order.grpc.CreateOrdersBatchResponse.newBuilder()
          .addAllOrders(grpcOrderMapper.domainToProtoOrders((List<Order>) e.getIn().getBody())).build();

      e.getIn().setBody(createOrdersBatchResponse);
    })
#else
    .process(e -> {
      var createOrdersBatchResponse = ${package}.order.grpc.CreateOrdersBatchResponse.newBuilder().build();

      e.getIn().setBody(createOrdersBatchResponse);
    })
#end
#end
#if($interfaceOperations.contains("GEO"))
    // GET ORDER
        .when(header(GrpcConstants.GRPC_METHOD_NAME_HEADER).isEqualTo("getOrder"))
        .process(e -> {

          ${package}.order.grpc.GetOrderRequest getOrderRequest = e.getIn().getBody(${package}.order.grpc.GetOrderRequest.class);
          e.getIn().setHeader("transactionId", getOrderRequest.getTransactionId());

          e.getIn().setHeader("id", getOrderRequest.getId());
          e.getIn().setHeader("salesChannel", getOrderRequest.getSalesChannel());

          /*
          for delete operation we are creating an order object to send the delete order event for messaging backends,
          for rest, db, or soap header values are enough
          */
          e.getIn().setBody(grpcOrderMapper.domainToProtoOrder(Order.builder()
              .id(getOrderRequest.getId())
              .salesChannel(getOrderRequest.getSalesChannel())
              .build()));

        })
        .to("direct:centralGetOrder")
        .process(e -> {
          ${package}.order.grpc.GetOrderResponse getOrderResponse = ${package}.order.grpc.GetOrderResponse.newBuilder()
              .setOrder(grpcOrderMapper.domainToProtoOrder(e.getIn().getBody(Order.class))).build();

          e.getIn().setBody(getOrderResponse);
        })
#end
#if($interfaceOperations.contains("LSO"))
         // LIST ORDERS
        .when(header(GrpcConstants.GRPC_METHOD_NAME_HEADER).isEqualTo("listOrders"))
        .process(e -> {

          ${package}.order.grpc.ListOrdersRequest listOrdersRequest = e.getIn().getBody(${package}.order.grpc.ListOrdersRequest.class);
          e.getIn().setHeader("transactionId", listOrdersRequest.getTransactionId());

          e.getIn().setHeader("salesChannel", listOrdersRequest.getSalesChannel());
          e.getIn().setHeader("page", listOrdersRequest.getPage());
          e.getIn().setHeader("pageSize", listOrdersRequest.getPageSize());

        })
        .to("direct:centralListOrders")
        .process(e -> {

          ${package}.order.grpc.ListOrdersResponse listOrdersResponse = ${package}.order.grpc.ListOrdersResponse.newBuilder()
              .addAllOrders(grpcOrderMapper.domainToProtoOrders((List<Order>) e.getIn().getBody()))
              .setCurrentPage(e.getIn().getHeader("page", Integer.class))
              .setPageSize(e.getIn().getHeader("pageSize", Integer.class))
              .setTotalPages(e.getIn().getHeader("totalPages", Integer.class))
              .setTotalOrders(e.getIn().getHeader("totalOrders", Integer.class))
              .build();

          e.getIn().setBody(listOrdersResponse);

        })
#end
#if($interfaceOperations.contains("REO"))
        // REPLACE ORDER
        .when(header(GrpcConstants.GRPC_METHOD_NAME_HEADER).isEqualTo("replaceOrder"))
        .process(e -> {
          ${package}.order.grpc.ReplaceOrderRequest replaceOrderRequest = e.getIn().getBody(${package}.order.grpc.ReplaceOrderRequest.class);

          e.getIn().setHeader("transactionId", replaceOrderRequest.getTransactionId());
          e.getIn().setBody(grpcOrderMapper.protoToDomainOrder(replaceOrderRequest.getOrder()));

          e.getIn().setHeader("id", replaceOrderRequest.getOrder().getId());
          e.getIn().setHeader("salesChannel", replaceOrderRequest.getOrder().getSalesChannel());
        })
        .to("direct:centralReplaceOrder")
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
      .process(e -> {
         ${package}.order.grpc.ReplaceOrderResponse replaceOrderResponse = ${package}.order.grpc.ReplaceOrderResponse.newBuilder()
              .setOrder(grpcOrderMapper.domainToProtoOrder(e.getIn().getBody(Order.class))).build();

            e.getIn().setBody(replaceOrderResponse);
          })
#else
    .process(e -> {
      ${package}.order.grpc.ReplaceOrderResponse replaceOrderResponse = ${package}.order.grpc.ReplaceOrderResponse.newBuilder().build();

      e.getIn().setBody(replaceOrderResponse);
    })
#end
#end
#if($interfaceOperations.contains("UPO"))
    // UPDATE ORDER
        .when(header(GrpcConstants.GRPC_METHOD_NAME_HEADER).isEqualTo("updateOrder"))
        .process(e -> {
          ${package}.order.grpc.UpdateOrderRequest updateOrderRequest = e.getIn().getBody(${package}.order.grpc.UpdateOrderRequest.class);

          e.getIn().setHeader("transactionId", updateOrderRequest.getTransactionId());
          e.getIn().setBody(grpcOrderMapper.protoToDomainOrder(updateOrderRequest.getOrder()));

          e.getIn().setHeader("id", updateOrderRequest.getOrder().getId());
          e.getIn().setHeader("salesChannel", updateOrderRequest.getOrder().getSalesChannel());
        })
        .to("direct:centralUpdateOrder")
#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendSqlOperations.contains("UPO") || $backendJpaOperations.contains("UPO") || $backendGrpcOperations.contains("UPO") || $backendMockOperations.contains("UPO"))
        .process(e -> {
          ${package}.order.grpc.UpdateOrderResponse updateOrderResponse = ${package}.order.grpc.UpdateOrderResponse.newBuilder()
                .setOrder(grpcOrderMapper.domainToProtoOrder(e.getIn().getBody(Order.class))).build();

            e.getIn().setBody(updateOrderResponse);
          })
#else
        .process(e -> {
            ${package}.order.grpc.UpdateOrderResponse updateOrderResponse = ${package}.order.grpc.UpdateOrderResponse.newBuilder().build();

            e.getIn().setBody(updateOrderResponse);
          })
#end
#end
#if($interfaceOperations.contains("DEO"))
        // DELETE ORDER
        .when(header(GrpcConstants.GRPC_METHOD_NAME_HEADER).isEqualTo("deleteOrder"))
        .process(e -> {

          ${package}.order.grpc.DeleteOrderRequest deleteOrderRequest = e.getIn().getBody(${package}.order.grpc.DeleteOrderRequest.class);

          e.getIn().setHeader("transactionId", deleteOrderRequest.getTransactionId());

          e.getIn().setHeader("id", deleteOrderRequest.getId());
          e.getIn().setHeader("salesChannel", deleteOrderRequest.getSalesChannel());

          /*
           for delete operation we are creating an order object to send the delete order event for messaging backends,
           for rest, db, or soap header values are enough
            */
          e.getIn().setBody(Order.builder()
              .id(deleteOrderRequest.getId())
              .salesChannel(deleteOrderRequest.getSalesChannel())
              .build());

        })
        .convertBodyTo(Order.class)
        .to("direct:centralDeleteOrder")
        .process(e -> {
              e.getIn().setBody(com.google.protobuf.Empty.newBuilder().build());
        })
#end
        .otherwise()
        .throwException(new RuntimeException());

  }
}
