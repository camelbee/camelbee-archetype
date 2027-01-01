#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "SOAP")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.soap;

import jakarta.xml.ws.Holder;
import java.util.List;
import org.apache.camel.builder.RouteBuilder;
import static org.apache.camel.component.cxf.common.message.CxfConstants.OPERATION_NAME;
import static org.apache.camel.component.cxf.common.message.CxfConstants.OPERATION_NAMESPACE;
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.component.jackson3.JacksonDataFormat;
#end

import tools.jackson.databind.ObjectMapper;
import ${package}.constants.Constants;
#if($backendOperations.contains("LSO"))
import ${package}.mapper.infra.SoapPurchaseMapper;
#end
#if($backendOperations.contains("CRO") || $backendOperations.contains("UPO") || $backendOperations.contains("REO") || $backendOperations.contains("LSO"))
import ${package}.model.infra.soap.Purchase;
#end
import org.camelbee.config.CamelBeeRouteConfigurer;
import org.apache.cxf.message.MessageContentsList;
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
public class SoapProducerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
#if($backendOperations.contains("LSO"))
  final SoapPurchaseMapper soapPurchaseMapper;
#end

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

#if($backendOperations.contains("CRO"))
      from("direct:createOrderSoap").routeId("createOrderSoapRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
        .setHeader(OPERATION_NAME, constant("CreatePurchase"))
        .setHeader(OPERATION_NAMESPACE, constant("http://www.camelbee.io/purchases/"))
        .setHeader("SOAPAction", constant("CreatePurchase"))
##in springboot if we have cxf as interface (SoapInterfaceConfig) and as backend (SoapBackendConfig)
##then using this .to("cxf:bean:cxfPurchaseBean") resets the registry bean of CXF
##and when you call the soap endpoint it gives the below error and only happens in integration tests!!!!
##org.apache.cxf.transport.servlet.ServletController
##LOG.warning("Can't find the request for " + request.getRequestURL() + "'s Observer ");
##to fix this in soringboot we use toD("cxf:bean:cxfPurchaseBean")
#if( $framework.equals("SPRINGBOOT") && $interfaces.contains("SOAP"))
        .toD("cxf:bean:cxfPurchaseBean")
#else
        .to("cxf:bean:cxfPurchaseBean")
#end
        .process(e -> {
          MessageContentsList messageContentsList =  e.getIn().getBody(MessageContentsList.class);
          e.getIn().setBody(messageContentsList.get(0));
        })
        .convertBodyTo(${package}.model.domain.Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("UPO"))
    from("direct:updateOrderSoap").routeId("updateOrderSoapRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
        .setHeader(OPERATION_NAME, constant("UpdatePurchase"))
        .setHeader(OPERATION_NAMESPACE, constant("http://www.camelbee.io/purchases/"))
        .setHeader("SOAPAction", constant("UpdatePurchase"))
#if( $framework.equals("SPRINGBOOT") && $interfaces.contains("SOAP"))
        .toD("cxf:bean:cxfPurchaseBean")
#else
        .to("cxf:bean:cxfPurchaseBean")
#end
        .process(e -> {
          MessageContentsList messageContentsList =  e.getIn().getBody(MessageContentsList.class);
          e.getIn().setBody(messageContentsList.get(0));
        })
        .convertBodyTo(${package}.model.domain.Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("REO"))
    from("direct:replaceOrderSoap").routeId("replaceOrderSoapRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
        .setHeader(OPERATION_NAME, constant("ReplacePurchase"))
        .setHeader(OPERATION_NAMESPACE, constant("http://www.camelbee.io/purchases/"))
        .setHeader("SOAPAction", constant("ReplacePurchase"))
#if( $framework.equals("SPRINGBOOT") && $interfaces.contains("SOAP"))
        .toD("cxf:bean:cxfPurchaseBean")
#else
        .to("cxf:bean:cxfPurchaseBean")
#end
        .process(e -> {
          MessageContentsList messageContentsList =  e.getIn().getBody(MessageContentsList.class);
          e.getIn().setBody(messageContentsList.get(0));
        })
        .convertBodyTo(${package}.model.domain.Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("LSO"))
    from("direct:listOrdersSoap").routeId("listOrdersSoapRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .process(exchange -> {
          // Create holders for OUT parameters
          Holder<Integer> totalPages = new Holder<>();
          Holder<Integer> totalPurchases = new Holder<>();

          // Get input parameters from exchange
          String salesChannel = exchange.getIn().getHeader("salesChannel",String.class);
          Integer page = exchange.getIn().getHeader("page", 1, Integer.class);
          Integer pageSize = exchange.getIn().getHeader("pageSize", 30, Integer.class);

          // Create parameters array for CXF
          Object[] params = new Object[]{
              salesChannel,
              page,
              pageSize,
              totalPages,
              totalPurchases
          };

          exchange.getIn().setBody(params);
        })
        .setHeader(OPERATION_NAME, constant("ListPurchases"))
        .setHeader(OPERATION_NAMESPACE, constant("http://www.camelbee.io/purchases/"))
        .setHeader("SOAPAction", constant("ListPurchases"))
#if( $framework.equals("SPRINGBOOT") && $interfaces.contains("SOAP"))
        .toD("cxf:bean:cxfPurchaseBean")
#else
        .to("cxf:bean:cxfPurchaseBean")
#end
        .process(e -> {
          MessageContentsList messageContentsList =  e.getIn().getBody(MessageContentsList.class);

          e.getIn().setHeader("totalPages", messageContentsList.get(1));
          e.getIn().setHeader("totalPurchases", messageContentsList.get(2));
          e.getIn().setHeader("totalOrders", messageContentsList.get(2));
          e.getIn().setBody(soapPurchaseMapper.soapPurchasesToDomainOrders((List<Purchase>)messageContentsList.get(0)));
        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("GEO"))
    from("direct:getOrderSoap").routeId("getOrderSoapRoute")
        .process(exchange -> {
          // Get input parameters from exchange
          String salesChannel = exchange.getIn().getHeader("salesChannel",String.class);
          String id = exchange.getIn().getHeader("id", 1, String.class);

          // Create parameters array for CXF
          Object[] params = new Object[]{
              id,
              salesChannel
          };
          exchange.getIn().setBody(params);
        })
        .setHeader(OPERATION_NAME, constant("GetPurchase"))
        .setHeader(OPERATION_NAMESPACE, constant("http://www.camelbee.io/purchases/"))
        .setHeader("SOAPAction", constant("GetPurchase"))
#if( $framework.equals("SPRINGBOOT") && $interfaces.contains("SOAP"))
        .toD("cxf:bean:cxfPurchaseBean")
#else
        .to("cxf:bean:cxfPurchaseBean")
#end
        .process(e -> {
          MessageContentsList messageContentsList =  e.getIn().getBody(MessageContentsList.class);
          e.getIn().setBody(messageContentsList.get(0));
        })
        .convertBodyTo(${package}.model.domain.Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("DEO"))
    from("direct:deleteOrderSoap").routeId("deleteOrderSoapRoute")
        .process(exchange -> {
          // Get input parameters from exchange
          String salesChannel = exchange.getIn().getHeader("salesChannel",String.class);
          String id = exchange.getIn().getHeader("id", 1, String.class);

          // Create parameters array for CXF
          Object[] params = new Object[]{
              id,
              salesChannel
          };
          exchange.getIn().setBody(params);
        })
        .setHeader(OPERATION_NAME, constant("DeletePurchase"))
        .setHeader(OPERATION_NAMESPACE, constant("http://www.camelbee.io/purchases/"))
        .setHeader("SOAPAction", constant("DeletePurchase"))
#if( $framework.equals("SPRINGBOOT") && $interfaces.contains("SOAP"))
        .toD("cxf:bean:cxfPurchaseBean")
#else
        .to("cxf:bean:cxfPurchaseBean")
#end
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

  }



}
