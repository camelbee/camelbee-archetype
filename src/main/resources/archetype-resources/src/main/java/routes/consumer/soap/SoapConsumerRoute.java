#parse("/__interface_details_operations.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "SOAP")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package  ${package}.routes.consumer.soap;

import java.util.List;
import org.apache.camel.builder.RouteBuilder;
import static org.apache.camel.component.cxf.common.message.CxfConstants.OPERATION_NAME;
import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;
import ${package}.mapper.api.SoapOrderMapper;
#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("CRB") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO")  || $interfaceOperations.contains("GEO"))
import ${package}.model.api.soap.Order;
#end
import jakarta.xml.ws.Holder;
import org.apache.cxf.message.MessageContentsList;

#if( $framework.equals("SPRINGBOOT"))
  import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
  import jakarta.enterprise.context.ApplicationScoped;
#end
  import lombok.RequiredArgsConstructor;
  import lombok.extern.slf4j.Slf4j;

/**
 * Soap/Cxf Listener Route.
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
public class SoapConsumerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
  final SoapOrderMapper soapOrderMapper;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(genericExceptionHandler.appErrorHandler());

    from("cxf:bean:cxfBean").id("soapOrderServiceRoute")
     .choice()
#if($interfaceOperations.contains("CRO"))
        .when(header(OPERATION_NAME).isEqualTo("CreateOrder"))
        .convertBodyTo(${package}.model.domain.Order.class)
        .to("direct:centralCreateOrder")
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO")) 
        .convertBodyTo(Order.class)
#else
        .process(e -> e.getIn().setBody(new Order()))
#end
#end
#if($interfaceOperations.contains("CRB"))
        .when(header(OPERATION_NAME).isEqualTo("CreateOrdersBatch"))
        .process(e -> {
          List<Order> orders = (List<Order>) e.getIn().getBody(MessageContentsList.class).get(0);
          e.getIn().setBody(soapOrderMapper.soapToDomainOrders(orders));
        })
        .to("direct:centralCreateOrdersBatch")
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO")) 
        .process(e -> {
          MessageContentsList messageContentsList = new MessageContentsList();
          messageContentsList.set(0, soapOrderMapper.domainToSoapOrders((List<${package}.model.domain.Order>)e.getIn().getBody()));
          e.getIn().setBody(messageContentsList);
        })
#else
        .process(e -> {
          MessageContentsList messageContentsList = new MessageContentsList();
          messageContentsList.set(0, List.of());
          e.getIn().setBody(messageContentsList);
        })
#end
#end
#if($interfaceOperations.contains("GEO"))
        .when(header(OPERATION_NAME).isEqualTo("GetOrder"))
        .process(e -> {

          MessageContentsList getOrderRequest = e.getIn().getBody(MessageContentsList.class);
          /*
          for delete operation we are creating an order object to send the delete order event for messaging backends,
          for rest, db, or soap header values are enough
           */
          e.getIn().setBody(${package}.model.domain.Order.builder()
              .id((String) getOrderRequest.get(0))
              .salesChannel((String) getOrderRequest.get(1))
              .build());

          e.getIn().setHeader("id", getOrderRequest.get(0));
          e.getIn().setHeader("salesChannel", getOrderRequest.get(1));

        })
        .convertBodyTo(${package}.model.domain.Order.class)
        .to("direct:centralGetOrder")
        .convertBodyTo(Order.class)
#end
#if($interfaceOperations.contains("LSO"))
        .when(header(OPERATION_NAME).isEqualTo("ListOrders"))
        .process(e -> {

          MessageContentsList listOrdersRequest = e.getIn().getBody(MessageContentsList.class);

          e.getIn().setHeader("salesChannel", listOrdersRequest.get(0));
          e.getIn().setHeader("page", listOrdersRequest.get(1));
          e.getIn().setHeader("pageSize", listOrdersRequest.get(2));
          e.getIn().setHeader("cursor", listOrdersRequest.get(3));

          e.setProperty("totalPages",listOrdersRequest.get(4));
          e.setProperty("totalOrders",listOrdersRequest.get(5));
          e.setProperty("nextCursor",listOrdersRequest.get(6));

        })
        .to("direct:centralListOrders")
        .process(e -> {

          e.getProperty("totalPages",Holder.class).value = e.getIn().getHeader("totalPages", Integer.class);
          e.getProperty("totalOrders",Holder.class).value = e.getIn().getHeader("totalOrders", Integer.class);
          e.getProperty("nextCursor",Holder.class).value = e.getIn().getHeader("nextCursor", String.class);

          Object[] response = new Object[7];
          response[0] = soapOrderMapper.domainToSoapOrders((List<${package}.model.domain.Order>) e.getIn().getBody());    // Main return value
          response[1] =  e.getProperty("totalPages",Holder.class);
          response[2] =  e.getProperty("totalOrders",Holder.class);
          response[3] =  e.getProperty("nextCursor",Holder.class);

          e.getIn().setBody(response);

        })
#end
#if($interfaceOperations.contains("REO"))
        .when(header(OPERATION_NAME).isEqualTo("ReplaceOrder"))
        .process(e -> {
          Order order = e.getIn().getBody(Order.class);

          e.getIn().setHeader("id", order.getId());
          e.getIn().setHeader("salesChannel", order.getSalesChannel());
        })
        .convertBodyTo(${package}.model.domain.Order.class)
        .to("direct:centralReplaceOrder")
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
        .convertBodyTo(Order.class)
#else
        .process(e -> e.getIn().setBody(new Order()))
#end
#end
#if($interfaceOperations.contains("UPO"))
        .when(header(OPERATION_NAME).isEqualTo("UpdateOrder"))
        .process(e -> {
          Order order = e.getIn().getBody(Order.class);

          e.getIn().setHeader("id", order.getId());
          e.getIn().setHeader("salesChannel", order.getSalesChannel());
        })
        .convertBodyTo(${package}.model.domain.Order.class)
        .to("direct:centralUpdateOrder")
#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendSqlOperations.contains("UPO") || $backendJpaOperations.contains("UPO") || $backendGrpcOperations.contains("UPO") || $backendMockOperations.contains("UPO"))
        .convertBodyTo(Order.class)
#else
        .process(e -> e.getIn().setBody(new Order()))
#end
#end
#if($interfaceOperations.contains("DEO"))
        .when(header(OPERATION_NAME).isEqualTo("DeleteOrder"))
        .process(e -> {

          MessageContentsList deleteOrderRequest = e.getIn().getBody(MessageContentsList.class);
          /*
          for delete operation we are creating an order object to send the delete order event for messaging backends,
          for rest, db, or soap header values are enough
           */
          e.getIn().setBody(${package}.model.domain.Order.builder()
              .id((String)deleteOrderRequest.get(0))
              .salesChannel((String)deleteOrderRequest.get(1))
              .build());

          e.getIn().setHeader("id", deleteOrderRequest.get(0));
          e.getIn().setHeader("salesChannel", deleteOrderRequest.get(1));

        })
        .convertBodyTo(${package}.model.domain.Order.class)
        .to("direct:centralDeleteOrder")
#end
        .otherwise()
        .throwException( new RuntimeException());

  }
}
