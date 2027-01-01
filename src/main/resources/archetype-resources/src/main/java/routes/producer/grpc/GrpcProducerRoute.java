#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "GRPC")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.grpc;

import java.util.List;
import org.apache.camel.builder.RouteBuilder;
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.component.jackson3.JacksonDataFormat;
#end

import tools.jackson.databind.ObjectMapper;
import ${package}.constants.Constants;
#if($backendOperations.contains("LSO"))
import ${package}.mapper.infra.GrpcPurchaseMapper;
#end
#if($backendOperations.contains("CRO") || $backendOperations.contains("UPO") || $backendOperations.contains("REO") || $backendOperations.contains("LSO"))
import ${package}.purchase.grpc.Purchase;
#end
import org.camelbee.config.CamelBeeRouteConfigurer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Order Route.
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
public class GrpcProducerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
#if($backendOperations.contains("LSO"))
  final GrpcPurchaseMapper grpcPurchaseMapper;
#end

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

#if($backendOperations.contains("CRO"))
      from("direct:createOrderGrpc").routeId("createOrderGrpcRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
          .convertBodyTo(Purchase.class)
          .process(e -> {

            ${package}.purchase.grpc.CreatePurchaseRequest createPurchaseRequest = ${package}.purchase.grpc.CreatePurchaseRequest.newBuilder()
                .setPurchase(e
                    .getIn().getBody(Purchase.class))
                .setTransactionId(e.getIn().getHeader("transactionId", String.class))
                .build();

            e.getIn().setBody(createPurchaseRequest);

          })
          .to("grpc://{{backend-purchase-grpc-api.url}}/${package}.purchase.grpc.PurchaseService?method=CreatePurchase")
          .process(e -> {
            var createPurchaseResponse = (${package}.purchase.grpc.CreatePurchaseResponse) e.getIn().getBody(
                List.class).get(0);

            e.getIn().setBody(createPurchaseResponse.getPurchase());
          })
          .convertBodyTo(${package}.model.domain.Order.class)
          .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("UPO"))
      from("direct:updateOrderGrpc").routeId("updateOrderGrpcRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
          .convertBodyTo(Purchase.class)
          .process(e -> {

            ${package}.purchase.grpc.UpdatePurchaseRequest updatePurchaseRequest = ${package}.purchase.grpc.UpdatePurchaseRequest.newBuilder()
                .setPurchase(e
                    .getIn().getBody(Purchase.class))
                .setId(e.getIn().getHeader("id", String.class))
                .setTransactionId(e.getIn().getHeader("transactionId", String.class))
                .build();

            e.getIn().setBody(updatePurchaseRequest);

          })
          .to("grpc://{{backend-purchase-grpc-api.url}}/${package}.purchase.grpc.PurchaseService?method=UpdatePurchase")
          .process(e -> {
            var updatePurchaseResponse = (${package}.purchase.grpc.UpdatePurchaseResponse) e.getIn().getBody(
                List.class).get(0);

            e.getIn().setBody(updatePurchaseResponse.getPurchase());
          })
          .convertBodyTo(${package}.model.domain.Order.class)
          .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("REO"))
      from("direct:replaceOrderGrpc").routeId("replaceOrderGrpcRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
          .convertBodyTo(Purchase.class)
          .process(e -> {

            ${package}.purchase.grpc.ReplacePurchaseRequest replacePurchaseRequest = ${package}.purchase.grpc.ReplacePurchaseRequest.newBuilder()
                .setPurchase(e
                    .getIn().getBody(Purchase.class))
                .setId(e.getIn().getHeader("id", String.class))
                .setTransactionId(e.getIn().getHeader("transactionId", String.class))
                .build();

            e.getIn().setBody(replacePurchaseRequest);

          })
          .to("grpc://{{backend-purchase-grpc-api.url}}/${package}.purchase.grpc.PurchaseService?method=ReplacePurchase")
          .process(e -> {
            var replacePurchaseResponse = (${package}.purchase.grpc.ReplacePurchaseResponse) e.getIn().getBody(
                List.class).get(0);

            e.getIn().setBody(replacePurchaseResponse.getPurchase());
          })
          .convertBodyTo(${package}.model.domain.Order.class)
          .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("LSO"))
      from("direct:listOrdersGrpc").routeId("listOrdersGrpcRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
          .process(e -> {

            ${package}.purchase.grpc.ListPurchasesRequest listPurchasesRequest = ${package}.purchase.grpc.ListPurchasesRequest.newBuilder()
                .setPage(e.getIn().getHeader("page", 1, Integer.class))
                .setPageSize(e.getIn().getHeader("pageSize", 30, Integer.class))
                .setSalesChannel(e.getIn().getHeader("salesChannel", String.class))
                .setTransactionId(e.getIn().getHeader("transactionId", String.class))
                .build();

            e.getIn().setBody(listPurchasesRequest);

          })
          .to("grpc://{{backend-purchase-grpc-api.url}}/${package}.purchase.grpc.PurchaseService?method=ListPurchases")
          .process(e -> {
            var listPurchasesResponse = (${package}.purchase.grpc.ListPurchasesResponse) e.getIn().getBody(
                List.class).get(0);

            e.getIn().setHeader("totalPages", listPurchasesResponse.getTotalPages());
            e.getIn().setHeader("totalPurchases", listPurchasesResponse.getTotalPurchases());
            e.getIn().setHeader("totalOrders", listPurchasesResponse.getTotalPurchases());
            e.getIn().setBody(grpcPurchaseMapper.protoPurchasesToDomainOrders(listPurchasesResponse.getPurchasesList()));
          })
          .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("GEO"))
      from("direct:getOrderGrpc").routeId("getOrderGrpcRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
          .process(e -> {

            ${package}.purchase.grpc.GetPurchaseRequest getPurchaseRequest = ${package}.purchase.grpc.GetPurchaseRequest.newBuilder()
                .setId(e.getIn().getHeader("id", String.class))
                .setSalesChannel(e.getIn().getHeader("salesChannel", String.class))
                .setTransactionId(e.getIn().getHeader("transactionId", String.class))
                .build();

            e.getIn().setBody(getPurchaseRequest);

          })
          .to("grpc://{{backend-purchase-grpc-api.url}}/${package}.purchase.grpc.PurchaseService?method=GetPurchase")
          .process(e -> {
            var getPurchaseResponse = (${package}.purchase.grpc.GetPurchaseResponse) e.getIn().getBody(
                List.class).get(0);

            e.getIn().setBody(getPurchaseResponse.getPurchase());
          })
          .convertBodyTo(${package}.model.domain.Order.class)
          .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("DEO"))
      from("direct:deleteOrderGrpc").routeId("deleteOrderGrpcRoute")
          .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
          .process(e -> {

            ${package}.purchase.grpc.DeletePurchaseRequest deletePurchaseRequest = ${package}.purchase.grpc.DeletePurchaseRequest.newBuilder()
                .setId(e.getIn().getHeader("id", String.class))
                .setSalesChannel(e.getIn().getHeader("salesChannel", String.class))
                .setTransactionId(e.getIn().getHeader("transactionId", String.class))
                .build();

            e.getIn().setBody(deletePurchaseRequest);

          })
          .to("grpc://{{backend-purchase-grpc-api.url}}/${package}.purchase.grpc.PurchaseService?method=DeletePurchase")
          .process(e -> {
            e.getIn().setBody(null);
          })
          .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

  }



}
