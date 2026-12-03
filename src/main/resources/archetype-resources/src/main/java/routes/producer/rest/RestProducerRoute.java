#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "REST")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.rest;

import static org.apache.camel.Exchange.CONTENT_TYPE;

import java.util.List;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.component.jackson.JacksonDataFormat;
#end

#if($backendDetails.contains("JSON"))
import static ${package}.constants.Constants.APPLICATION_JSON;
#end
#if($backendDetails.contains("XML"))
import static ${package}.constants.Constants.APPLICATION_XML;
#end
#if($backendDetails.contains("PROTO"))
import static ${package}.constants.Constants.APPLICATION_PROTOBUF;
#end
#if($backendDetails.contains("AVRO"))
import static ${package}.constants.Constants.APPLICATION_AVRO;
#end

#if ($backendDetails.contains("JSON"))
import ${package}.mapper.infra.JsonPurchaseMapper;
#elseif($backendDetails.contains("XML"))
import ${package}.mapper.infra.XmlPurchaseMapper;
#elseif($backendDetails.contains("PROTO"))
import ${package}.mapper.infra.ProtoPurchaseMapper;
#elseif($backendDetails.contains("AVRO"))
import ${package}.mapper.infra.AvroPurchaseMapper;
#end

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.http.HttpHeaders;
#elseif( $framework.equals("QUARKUS"))
import jakarta.ws.rs.core.HttpHeaders;
#end

import com.fasterxml.jackson.databind.ObjectMapper;
import ${package}.constants.Constants;
import org.camelbee.config.CamelBeeRouteConfigurer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.apache.camel.model.dataformat.AvroLibrary;
import org.apache.camel.model.dataformat.JsonLibrary;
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
public class RestProducerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
#if ($backendDetails.contains("JSON"))
  final JsonPurchaseMapper jsonPurchaseMapper;
#elseif($backendDetails.contains("XML"))
  final XmlPurchaseMapper xmlPurchaseMapper;
#elseif($backendDetails.contains("PROTO"))
  final ProtoPurchaseMapper protoPurchaseMapper;
#elseif($backendDetails.contains("AVRO"))
  final AvroPurchaseMapper avroPurchaseMapper;
#end
#if($framework.equals("QUARKUS") && $backendDetails.contains("JSON"))
#if($backendOperations.contains("CRO") || $backendOperations.contains("GEO") || $backendOperations.contains("REO") || $backendOperations.contains("UPO")  || $backendOperations.contains("LSO"))
  final ObjectMapper objectMapper;
#end
#end

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

#if($framework.equals("QUARKUS") && $backendDetails.contains("JSON"))
#if($backendOperations.contains("CRO") || $backendOperations.contains("GEO")  || $backendOperations.contains("REO") || $backendOperations.contains("UPO"))
    JacksonDataFormat dataFormat = new JacksonDataFormat();
    dataFormat.setObjectMapper(objectMapper);

    final JacksonDataFormat purchaseFormat = new JacksonDataFormat(objectMapper, ${package}.model.infra.json.Purchase.class);
#end
#if($backendOperations.contains("LSO"))
      final JacksonDataFormat purchasesFormat = new JacksonDataFormat(objectMapper, ${package}.model.infra.json.Purchase[].class);
#end
#end


#if($backendOperations.contains("CRO"))
    // CPD-OFF
    from("direct:createOrderRest").routeId("createOrderRestRoute")
        .removeHeader(Exchange.HTTP_PATH)
        .removeHeader(Exchange.HTTP_URL)
        .setHeader(Exchange.HTTP_METHOD, constant("POST"))
#if ($backendDetails.contains("JSON"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_JSON))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_JSON))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_XML))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_XML))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
#elseif($backendDetails.contains("PROTO"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_PROTOBUF))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_PROTOBUF))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_AVRO))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_AVRO))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
        .to("http:{{backend-purchase-rest-api.url}}?bridgeEndpoint=true")
        // The HTTP client auto-requests gzip; the backend may return a gzip-encoded
        // response which Camel decompresses here. Strip the now-stale Content-Encoding
        // (and Content-Length) so the decompressed body is not re-interpreted as gzip
        // by the downstream HTTP hop (java.util.zip.ZipException: Not in GZIP format).
        .removeHeaders("Content-Encoding|Content-Length")
        // Don't let the backend's own HTTP status leak into the caller's response — it belongs
        // to this internal call, not to whatever interface (REST/SOAP/...) is fronting it.
        .removeHeader(Exchange.HTTP_RESPONSE_CODE)
#if ($backendDetails.contains("JSON"))
    #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, ${package}.model.infra.json.Purchase.class)#elseif( $framework.equals("QUARKUS")).unmarshal(purchaseFormat)
#end
#elseif($backendDetails.contains("XML"))
        .unmarshal().jaxb("${package}.model.infra.xml")
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.infra.proto.Purchase.getDefaultInstance())
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.infra.avro.Purchase.class)
#end
        .convertBodyTo(${package}.model.domain.Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("UPO"))
    from("direct:updateOrderRest").routeId("updateOrderRestRoute")
        .removeHeader(Exchange.HTTP_URL)
        .setHeader(Exchange.HTTP_METHOD, constant("PATCH"))
        .setHeader(Exchange.HTTP_PATH, simple("${header.id}"))
#if ($backendDetails.contains("JSON"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_JSON))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_JSON))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_XML))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_XML))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
#elseif($backendDetails.contains("PROTO"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_PROTOBUF))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_PROTOBUF))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_AVRO))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_AVRO))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
        .to("http:{{backend-purchase-rest-api.url}}?bridgeEndpoint=true")
        // The HTTP client auto-requests gzip; the backend may return a gzip-encoded
        // response which Camel decompresses here. Strip the now-stale Content-Encoding
        // (and Content-Length) so the decompressed body is not re-interpreted as gzip
        // by the downstream HTTP hop (java.util.zip.ZipException: Not in GZIP format).
        .removeHeaders("Content-Encoding|Content-Length")
        // Don't let the backend's own HTTP status leak into the caller's response — it belongs
        // to this internal call, not to whatever interface (REST/SOAP/...) is fronting it.
        .removeHeader(Exchange.HTTP_RESPONSE_CODE)
#if ($backendDetails.contains("JSON"))
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, ${package}.model.infra.json.Purchase.class)#elseif( $framework.equals("QUARKUS")).unmarshal(purchaseFormat)
#end
#elseif($backendDetails.contains("XML"))
        .unmarshal().jaxb("${package}.model.infra.xml")
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.infra.proto.Purchase.getDefaultInstance())
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.infra.avro.Purchase.class)
#end
        .convertBodyTo(${package}.model.domain.Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("REO"))
    from("direct:replaceOrderRest").routeId("replaceOrderRestRoute")
        .removeHeader(Exchange.HTTP_URL)
        .setHeader(Exchange.HTTP_METHOD, constant("PUT"))
        .setHeader(Exchange.HTTP_PATH, simple("${header.id}"))
#if ($backendDetails.contains("JSON"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_JSON))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_JSON))
        .convertBodyTo(${package}.model.infra.json.Purchase.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end
#elseif($backendDetails.contains("XML"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_XML))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_XML))
        .convertBodyTo(${package}.model.infra.xml.Purchase.class)
#elseif($backendDetails.contains("PROTO"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_PROTOBUF))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_PROTOBUF))
        .convertBodyTo(${package}.model.infra.proto.Purchase.class)
        .marshal().protobuf()
#elseif($backendDetails.contains("AVRO"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_AVRO))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_AVRO))
        .convertBodyTo(${package}.model.infra.avro.Purchase.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#end
        .to("http:{{backend-purchase-rest-api.url}}?bridgeEndpoint=true")
        // The HTTP client auto-requests gzip; the backend may return a gzip-encoded
        // response which Camel decompresses here. Strip the now-stale Content-Encoding
        // (and Content-Length) so the decompressed body is not re-interpreted as gzip
        // by the downstream HTTP hop (java.util.zip.ZipException: Not in GZIP format).
        .removeHeaders("Content-Encoding|Content-Length")
        // Don't let the backend's own HTTP status leak into the caller's response — it belongs
        // to this internal call, not to whatever interface (REST/SOAP/...) is fronting it.
        .removeHeader(Exchange.HTTP_RESPONSE_CODE)
#if ($backendDetails.contains("JSON"))
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, ${package}.model.infra.json.Purchase.class)#elseif( $framework.equals("QUARKUS")).unmarshal(purchaseFormat)
#end
#elseif($backendDetails.contains("XML"))
        .unmarshal().jaxb("${package}.model.infra.xml")
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.infra.proto.Purchase.getDefaultInstance())
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.infra.avro.Purchase.class)
#end
        .convertBodyTo(${package}.model.domain.Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("LSO"))
    from("direct:listOrdersRest").routeId("listOrdersRestRoute")
        .removeHeader(Exchange.HTTP_PATH)
        .removeHeader(Exchange.HTTP_URL)
        .setHeader(Exchange.HTTP_METHOD, constant("GET"))
        .setHeader("CamelHttpQuery", simple("page=${header.page}&pageSize=${header.pageSize}&salesChannel=${header.salesChannel}"))
#if ($backendDetails.contains("JSON"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_JSON))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_JSON))
#elseif($backendDetails.contains("XML"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_XML))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_XML))
#elseif($backendDetails.contains("PROTO"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_PROTOBUF))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_PROTOBUF))
#elseif($backendDetails.contains("AVRO"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_AVRO))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_AVRO))
#end
        .to("http:{{backend-purchase-rest-api.url}}?bridgeEndpoint=true")
        // The HTTP client auto-requests gzip; the backend may return a gzip-encoded
        // response which Camel decompresses here. Strip the now-stale Content-Encoding
        // (and Content-Length) so the decompressed body is not re-interpreted as gzip
        // by the downstream HTTP hop (java.util.zip.ZipException: Not in GZIP format).
        .removeHeaders("Content-Encoding|Content-Length")
        // Don't let the backend's own HTTP status leak into the caller's response — it belongs
        // to this internal call, not to whatever interface (REST/SOAP/...) is fronting it.
        .removeHeader(Exchange.HTTP_RESPONSE_CODE)
        .setHeader("totalOrders", header("totalPurchases"))
#if ($backendDetails.contains("JSON"))
       #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, ${package}.model.infra.json.Purchase[].class)#elseif( $framework.equals("QUARKUS")).unmarshal(purchasesFormat)
#end
       .process(e -> {
          e.getIn().setBody(jsonPurchaseMapper.jsonPurchasesToDomainOrders(List.of(e.getIn().getBody(${package}.model.infra.json.Purchase[].class))));
       })
#elseif($backendDetails.contains("XML"))
        .unmarshal().jaxb("${package}.model.infra.xml")
        .process(e -> {
          e.getIn().setBody( xmlPurchaseMapper.xmlPurchasesToDomainOrders(e.getIn().getBody(${package}.model.infra.xml.Purchases.class).getPurchase()));
        })
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.infra.proto.Purchases.getDefaultInstance())
        .process(e -> {
           e.getIn().setBody( protoPurchaseMapper.protoPurchasesToDomainOrders(e.getIn().getBody(${package}.model.infra.proto.Purchases.class).getPurchaseList()));
         })
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.infra.avro.Purchases.class)
        .process(e -> {
          e.getIn().setBody( avroPurchaseMapper.avroPurchasesToDomainOrders(e.getIn().getBody(${package}.model.infra.avro.Purchases.class).getPurchase()));
        })
#end
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("GEO"))
    from("direct:getOrderRest").routeId("getOrderRestRoute")
        .removeHeader(Exchange.HTTP_URL)
        .setHeader(Exchange.HTTP_METHOD, constant("GET"))
        .setHeader("CamelHttpQuery", simple("salesChannel=${header.salesChannel}"))
        .setHeader(Exchange.HTTP_PATH, simple("${header.id}"))
#if ($backendDetails.contains("JSON"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_JSON))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_JSON))
#elseif($backendDetails.contains("XML"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_XML))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_XML))
#elseif($backendDetails.contains("PROTO"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_PROTOBUF))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_PROTOBUF))
#elseif($backendDetails.contains("AVRO"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_AVRO))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_AVRO))
#end
        .to("http:{{backend-purchase-rest-api.url}}?bridgeEndpoint=true")
        // The HTTP client auto-requests gzip; the backend may return a gzip-encoded
        // response which Camel decompresses here. Strip the now-stale Content-Encoding
        // (and Content-Length) so the decompressed body is not re-interpreted as gzip
        // by the downstream HTTP hop (java.util.zip.ZipException: Not in GZIP format).
        .removeHeaders("Content-Encoding|Content-Length")
        // Don't let the backend's own HTTP status leak into the caller's response — it belongs
        // to this internal call, not to whatever interface (REST/SOAP/...) is fronting it.
        .removeHeader(Exchange.HTTP_RESPONSE_CODE)
#if ($backendDetails.contains("JSON"))
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, ${package}.model.infra.json.Purchase.class)#elseif( $framework.equals("QUARKUS")).unmarshal(purchaseFormat)
#end
#elseif($backendDetails.contains("XML"))
        .unmarshal().jaxb("${package}.model.infra.xml")
#elseif($backendDetails.contains("PROTO"))
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.infra.proto.Purchase.getDefaultInstance())
#elseif($backendDetails.contains("AVRO"))
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.infra.avro.Purchase.class)
#end
        .convertBodyTo(${package}.model.domain.Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("DEO"))
    from("direct:deleteOrderRest").routeId("deleteOrderRestRoute")
        .removeHeader(Exchange.HTTP_URL)
        .setHeader(Exchange.HTTP_METHOD, constant("DELETE"))
        .setHeader("CamelHttpQuery", simple("salesChannel=${header.salesChannel}"))
        .setHeader(Exchange.HTTP_PATH, simple("${header.id}"))
#if ($backendDetails.contains("JSON"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_JSON))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_JSON))
#elseif($backendDetails.contains("XML"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_XML))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_XML))
#elseif($backendDetails.contains("PROTO"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_PROTOBUF))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_PROTOBUF))
#elseif($backendDetails.contains("AVRO"))
        .setHeader(CONTENT_TYPE, constant(APPLICATION_AVRO))
        .setHeader(HttpHeaders.ACCEPT, constant(APPLICATION_AVRO))
#end
        .to("http:{{backend-purchase-rest-api.url}}?bridgeEndpoint=true")
        // The HTTP client auto-requests gzip; the backend may return a gzip-encoded
        // response which Camel decompresses here. Strip the now-stale Content-Encoding
        // (and Content-Length) so the decompressed body is not re-interpreted as gzip
        // by the downstream HTTP hop (java.util.zip.ZipException: Not in GZIP format).
        .removeHeaders("Content-Encoding|Content-Length")
        // Don't let the backend's own HTTP status leak into the caller's response — it belongs
        // to this internal call, not to whatever interface (REST/SOAP/...) is fronting it.
        .removeHeader(Exchange.HTTP_RESPONSE_CODE)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end
  }


}
