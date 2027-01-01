#parse("/__interface_details_operations.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "REST")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
#set($totalFormats = 0)
#if($interfaceDetails.contains("JSON")) #set($totalFormats = $totalFormats + 1) #end
#if($interfaceDetails.contains("XML"))  #set($totalFormats = $totalFormats + 1) #end
#if($interfaceDetails.contains("AVRO")) #set($totalFormats = $totalFormats + 1) #end
#if($interfaceDetails.contains("PROTO")) #set($totalFormats = $totalFormats + 1) #end
#set($restFormats = "")
#if($interfaceDetails.contains("JSON"))#set($restFormats = "$restFormats, APPLICATION_JSON")#end
#if($interfaceDetails.contains("XML"))#set($restFormats = "$restFormats, APPLICATION_XML")#end
#if($interfaceDetails.contains("PROTO"))#set($restFormats = "$restFormats, APPLICATION_PROTOBUF")#end
#if($interfaceDetails.contains("AVRO"))#set($restFormats = "$restFormats, APPLICATION_AVRO")#end
package ${package}.routes.consumer.rest;

import static org.apache.camel.Exchange.HTTP_RESPONSE_CODE;
import static org.apache.camel.Exchange.CONTENT_TYPE;
import static ${package}.constants.Constants.ORIGINAL_CONTENT_TYPE;
import static ${package}.constants.Constants.ORIGINAL_ACCEPT_CONTENT_TYPE;


#if($interfaceDetails.contains("JSON"))
import static ${package}.constants.Constants.APPLICATION_JSON;
#end

#if($interfaceDetails.contains("XML"))
import static ${package}.constants.Constants.APPLICATION_XML;
#end
#if($interfaceDetails.contains("PROTO"))
import static ${package}.constants.Constants.APPLICATION_PROTOBUF;
#end
#if($interfaceDetails.contains("AVRO"))
import static ${package}.constants.Constants.APPLICATION_AVRO;
#end


#if($interfaceDetails.contains("OAUTH"))
import org.camelbee.security.routes.utils.JwtAuthorizationUtils;
import org.camelbee.security.routes.exception.InsufficientPrivilegesException;
#end
import tools.jackson.databind.ObjectMapper;
#if($interfaceOperations.contains("CRB") || $interfaceOperations.contains("CRO") || $interfaceOperations.contains("GEO") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO"))
#if($interfaceDetails.contains("JSON"))
import ${package}.model.api.json.Order;
#end
#end
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.apache.camel.Exchange;
import org.apache.camel.Message;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.jackson3.JacksonDataFormat;
#if($interfaceDetails.contains("PROTO") || $interfaceDetails.contains("AVRO"))
import org.apache.camel.component.platform.http.PlatformHttpEndpoint;
#end
import ${package}.exception.GenericExceptionHandler;
#if($interfaceDetails.contains("AVRO"))
import org.apache.camel.model.dataformat.AvroLibrary;
#end
#if($interfaceDetails.contains("JSON"))
import org.apache.camel.model.dataformat.JsonLibrary;
#end

import ${package}.exception.GenericExceptionHandler;
import org.camelbee.config.CamelBeeRouteConfigurer;
import org.apache.camel.model.rest.RestBindingMode;
#if( $framework.equals("SPRINGBOOT"))
  import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
  import jakarta.enterprise.context.ApplicationScoped;
#end
#if($framework.equals("QUARKUS") && $interfaceDetails.contains("JSON"))
import org.apache.camel.component.jackson3.JacksonDataFormat;
import tools.jackson.databind.ObjectMapper;
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
#if($interfaceDetails.contains("JSON"))
import ${package}.mapper.api.JsonOrderMapper;
#end
#if($interfaceDetails.contains("XML"))
import ${package}.mapper.api.XmlOrderMapper;
#end
#if($interfaceDetails.contains("PROTO"))
    import ${package}.mapper.api.ProtoOrderMapper;
#end
#if($interfaceDetails.contains("AVRO"))
import ${package}.mapper.api.AvroOrderMapper;
#end

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.http.HttpHeaders;
#elseif( $framework.equals("QUARKUS"))
import jakarta.ws.rs.core.HttpHeaders;
#end

/**
 * Rest Listener Route.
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
public class RestConsumerRoute extends RouteBuilder {

  /** What this service can read and write; the first one is used when the client names none. */
  private static final List<String> FORMATS = List.of(#if($restFormats != "")$restFormats.substring(2)#end);

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;

#if($interfaceDetails.contains("JSON"))
  final JsonOrderMapper jsonOrderMapper;
#end
#if($interfaceDetails.contains("XML"))
  final XmlOrderMapper xmlOrderMapper;
#end
#if($interfaceDetails.contains("PROTO"))
  final ProtoOrderMapper protoOrderMapper;
#end
#if($interfaceDetails.contains("AVRO"))
  final AvroOrderMapper avroOrderMapper;
#end
#if($framework.equals("QUARKUS") && $interfaceDetails.contains("JSON"))
  final ObjectMapper objectMapper;
#end
  /**
   * Configure.
   *
   * @throws Exception the exception
   */
  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(genericExceptionHandler.appErrorHandler());

#if($framework.equals("QUARKUS") && $interfaceDetails.contains("JSON"))
    JacksonDataFormat dataFormat = new JacksonDataFormat();
    dataFormat.setObjectMapper(objectMapper);
#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO"))
    final JacksonDataFormat orderFormat = new JacksonDataFormat(objectMapper, Order.class);
#end
#if($interfaceOperations.contains("CRB"))
    final JacksonDataFormat ordersFormat = new JacksonDataFormat(objectMapper, Order[].class);
#end
#end

#if($interfaceDetails.contains("PROTO") || $interfaceDetails.contains("AVRO"))
    // setUseStreaming to true not to apply encoding to the binary data for protobuf or avro
    PlatformHttpEndpoint endpoint = getContext().getEndpoint("platform-http:///camelbee-service?matchOnUriPrefix=true", PlatformHttpEndpoint.class);
    endpoint.setUseStreaming(true);
#end
    /*
     turn off binding for supporting json, xml and protobuf.
     even it is only json it is good to unmarshal the incoming data to objects
     in a controlled way, so you will handle parsing errors properly in your globalErrorProcessor
     */
    restConfiguration().bindingMode(RestBindingMode.off);

    rest().openApi().specification("openapi/order-api.yaml").missingOperation("ignore");

#if($interfaceOperations.contains("LSO"))
      from("direct:listOrders")
          .routeId("listOrdersRoute")
          .process(this::setOriginalContentTypeProperties)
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
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          e.getIn().setBody(jsonOrderMapper.domainToJsonOrders((List<${package}.model.domain.Order>) e.getIn().getBody()));
        })
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)
#end
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          ${package}.model.api.xml.Orders orders = new ${package}.model.api.xml.Orders();
          orders.getOrder().addAll(xmlOrderMapper.domainToXmlOrders((List<${package}.model.domain.Order>) e.getIn().getBody()));
          e.getIn().setBody(orders);
        })
        .marshal().jaxb()
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          ${package}.model.api.proto.Orders.Builder ordersBuilder = ${package}.model.api.proto.Orders.newBuilder();
          ordersBuilder.addAllOrder(((List<${package}.model.domain.Order>) e.getIn().getBody()).stream().map(protoOrderMapper::domainToProtoOrder).toList());
          e.getIn().setBody(ordersBuilder.build());
        })
        .marshal().protobuf()
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .process(e -> {
          ${package}.model.api.avro.Orders orders = new ${package}.model.api.avro.Orders();
          orders.setOrder(new ArrayList<>());
          orders.getOrder().addAll(((List<${package}.model.domain.Order>) e.getIn().getBody()).stream().map(avroOrderMapper::domainToAvroOrder).toList());
          e.getIn().setBody(orders);
        })
        .marshal().avro(AvroLibrary.ApacheAvro)
#else
       .to("direct:marshalOrders")
#end  
          .process(this::setOriginalContentTypePropertiesBack)
          .setHeader(HTTP_RESPONSE_CODE, constant(200));
#end

#if($interfaceOperations.contains("CRO"))
      from("direct:createOrder")
          .routeId("createOrderOperationRoute")
          .process(this::setOriginalContentTypeProperties)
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
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
        .to("bean-validator://camelbee")
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .unmarshal().jaxb("${package}.model.api.xml")
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Order.class)
#else
       .to("direct:unmarshalOrder")
#end   
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder")
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))  
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .convertBodyTo(Order.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)
#end
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.api.xml.Order.class)
        .marshal().jaxb()
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.api.proto.Order.class)
        .marshal().protobuf()
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.api.avro.Order.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#else
       .to("direct:marshalOrder")
#end 
          .process(this::setOriginalContentTypePropertiesBack)
          .setHeader(HTTP_RESPONSE_CODE, constant(201));
#else
          .setBody(constant((Object)null))
          .process(this::setOriginalContentTypePropertiesBack)
          .setHeader(HTTP_RESPONSE_CODE, constant(204));
#end
#end

#if($interfaceOperations.contains("CRB"))
      // CPD-OFF
      from("direct:createOrdersBatch")
          .routeId("createOrdersBatchRoute")
          .process(this::setOriginalContentTypeProperties)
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
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order[].class)#elseif( $framework.equals("QUARKUS")).unmarshal(ordersFormat)
#end
        .to("bean-validator://camelbee")
        .process(e -> {
          e.getIn().setBody(jsonOrderMapper.jsonToDomainOrders(List.of(e.getIn().getBody(Order[].class))));
        })
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .unmarshal().jaxb("${package}.model.api.xml")
        .process(e -> {
          e.getIn().setBody(xmlOrderMapper.xmlToDomainOrders(e.getIn().getBody(${package}.model.api.xml.Orders.class).getOrder()));
        })
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .unmarshal().protobuf("${package}.model.api.proto.Orders")
        .process(e -> {
          e.getIn().setBody(protoOrderMapper.protoToDomainOrders(
              e.getIn().getBody(${package}.model.api.proto.Orders.class).getOrderList()));
        })
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Orders.class)
        .process(e -> {
          e.getIn().setBody(avroOrderMapper.avroToDomainOrders(
              e.getIn().getBody(${package}.model.api.avro.Orders.class).getOrder()));
        })
#else
       .to("direct:unmarshalOrders")
#end   
          // call the central create Order Route
          .to("direct:centralCreateOrdersBatch")
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO")) 
          #if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          e.getIn().setBody(jsonOrderMapper.domainToJsonOrders((List<${package}.model.domain.Order>) e.getIn().getBody()));
        })
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)
#end
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          ${package}.model.api.xml.Orders orders = new ${package}.model.api.xml.Orders();
          orders.getOrder().addAll(xmlOrderMapper.domainToXmlOrders((List<${package}.model.domain.Order>) e.getIn().getBody()));
          e.getIn().setBody(orders);
        })
        .marshal().jaxb()
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          ${package}.model.api.proto.Orders.Builder ordersBuilder = ${package}.model.api.proto.Orders.newBuilder();
          ordersBuilder.addAllOrder(((List<${package}.model.domain.Order>) e.getIn().getBody()).stream().map(protoOrderMapper::domainToProtoOrder).toList());
          e.getIn().setBody(ordersBuilder.build());
        })
        .marshal().protobuf()
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .process(e -> {
          ${package}.model.api.avro.Orders orders = new ${package}.model.api.avro.Orders();
          orders.setOrder(new ArrayList<>());
          orders.getOrder().addAll(((List<${package}.model.domain.Order>) e.getIn().getBody()).stream().map(avroOrderMapper::domainToAvroOrder).toList());
          e.getIn().setBody(orders);
        })
        .marshal().avro(AvroLibrary.ApacheAvro)
#else
       .to("direct:marshalOrders")
#end  
          .process(this::setOriginalContentTypePropertiesBack)
          .setHeader(HTTP_RESPONSE_CODE, constant(201));
#else
          .setBody(constant((Object)null))
          .process(this::setOriginalContentTypePropertiesBack)
          .setHeader(HTTP_RESPONSE_CODE, constant(204));
#end
#end

#if($interfaceOperations.contains("GEO"))
      from("direct:getOrder")
          .routeId("getOrderOperationRoute")
          .process(this::setOriginalContentTypeProperties)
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
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .convertBodyTo(Order.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)
#end
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.api.xml.Order.class)
        .marshal().jaxb()
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.api.proto.Order.class)
        .marshal().protobuf()
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.api.avro.Order.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#else
       .to("direct:marshalOrder")
#end 
          .process(this::setOriginalContentTypePropertiesBack)
          .setHeader(HTTP_RESPONSE_CODE, constant(200));
#end

#if($interfaceOperations.contains("REO"))
      from("direct:replaceOrder")
          .routeId("replaceOrderOperationRoute")
          .process(this::setOriginalContentTypeProperties)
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
          #if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
        .to("bean-validator://camelbee")
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .unmarshal().jaxb("${package}.model.api.xml")
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Order.class)
#else
       .to("direct:unmarshalOrder")
#end   
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralReplaceOrder")
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .convertBodyTo(Order.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)
#end
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.api.xml.Order.class)
        .marshal().jaxb()
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.api.proto.Order.class)
        .marshal().protobuf()
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.api.avro.Order.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#else
       .to("direct:marshalOrder")
#end 
          .process(this::setOriginalContentTypePropertiesBack)
          .setHeader(HTTP_RESPONSE_CODE, constant(200));
#else
          .setBody(constant((Object)null))
          .process(this::setOriginalContentTypePropertiesBack)
          .setHeader(HTTP_RESPONSE_CODE, constant(204));
#end
#end

#if($interfaceOperations.contains("UPO"))
      from("direct:updateOrder")
          .routeId("updateOrderOperationRoute")
          .process(this::setOriginalContentTypeProperties)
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
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
        .to("bean-validator://camelbee")
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .unmarshal().jaxb("${package}.model.api.xml")
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Order.class)
#else
       .to("direct:unmarshalOrder")
#end   
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralUpdateOrder")
#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendSqlOperations.contains("UPO") || $backendJpaOperations.contains("UPO") || $backendGrpcOperations.contains("UPO") || $backendMockOperations.contains("UPO"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .convertBodyTo(Order.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)
#end
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.api.xml.Order.class)
        .marshal().jaxb()
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.api.proto.Order.class)
        .marshal().protobuf()
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .convertBodyTo(${package}.model.api.avro.Order.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
#else
       .to("direct:marshalOrder")
#end 
          .process(this::setOriginalContentTypePropertiesBack)
          .setHeader(HTTP_RESPONSE_CODE, constant(200));
#else
          .setBody(constant((Object)null))
          .process(this::setOriginalContentTypePropertiesBack)
          .setHeader(HTTP_RESPONSE_CODE, constant(204));
#end
#end

#if($interfaceOperations.contains("DEO"))
      from("direct:deleteOrder")
          .routeId("deleteOrderOperationRoute")
          .process(this::setOriginalContentTypeProperties)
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
          .setBody(constant((Object)null))
          .process(this::setOriginalContentTypePropertiesBack)
          .setHeader(HTTP_RESPONSE_CODE, constant(204));
#end

#if($totalFormats >= 2)
#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO"))
    from("direct:unmarshalOrder")
        // save original request header values
        .process(this::setOriginalContentTypeProperties)
        // unmarshal request regarding the Content-Type
        .choice()
#if($interfaceDetails.contains("JSON"))
        .when(exchangeProperty(ORIGINAL_CONTENT_TYPE).contains(APPLICATION_JSON))
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
        .to("bean-validator://camelbee")
        .endChoice()
#end
#if($interfaceDetails.contains("XML"))
        .when(exchangeProperty(ORIGINAL_CONTENT_TYPE).contains(APPLICATION_XML))
        .unmarshal().jaxb("${package}.model.api.xml")
        .endChoice()
#end
#if($interfaceDetails.contains("PROTO"))
        .when(exchangeProperty(ORIGINAL_CONTENT_TYPE).contains(APPLICATION_PROTOBUF))
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
        .endChoice()
#end
#if($interfaceDetails.contains("AVRO"))
        .when(exchangeProperty(ORIGINAL_CONTENT_TYPE).contains(APPLICATION_AVRO))
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Order.class)
        .endChoice()
#end
        .otherwise()
        .throwException(new RuntimeException("Unknown Content-Type"));
#end

#if($interfaceOperations.contains("CRB"))
    from("direct:unmarshalOrders")
        // save original request header values
        .process(this::setOriginalContentTypeProperties)
        // unmarshal request regarding the Content-Type
        .choice()
#if($interfaceDetails.contains("JSON"))
        .when(exchangeProperty(ORIGINAL_CONTENT_TYPE).contains(APPLICATION_JSON))
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order[].class)#elseif( $framework.equals("QUARKUS")).unmarshal(ordersFormat)
#end
        .to("bean-validator://camelbee")
        .process(e -> {
          e.getIn().setBody(jsonOrderMapper.jsonToDomainOrders(List.of(e.getIn().getBody(Order[].class))));
        })
        .endChoice()
#end
#if($interfaceDetails.contains("XML"))
        .when(exchangeProperty(ORIGINAL_CONTENT_TYPE).contains(APPLICATION_XML))
        .unmarshal().jaxb("${package}.model.api.xml")
        .process(e -> {
          e.getIn().setBody(xmlOrderMapper.xmlToDomainOrders(e.getIn().getBody(${package}.model.api.xml.Orders.class).getOrder()));
        })
        .endChoice()
#end
#if($interfaceDetails.contains("PROTO"))
        .when(exchangeProperty(ORIGINAL_CONTENT_TYPE).contains(APPLICATION_PROTOBUF))
        .unmarshal().protobuf("${package}.model.api.proto.Orders")
        .process(e -> {
          e.getIn().setBody(protoOrderMapper.protoToDomainOrders(
              e.getIn().getBody(${package}.model.api.proto.Orders.class).getOrderList()));
        })
        .endChoice()
#end
#if($interfaceDetails.contains("AVRO"))
        .when(exchangeProperty(ORIGINAL_CONTENT_TYPE).contains(APPLICATION_AVRO))
        .unmarshal().avro(AvroLibrary.ApacheAvro,${package}.model.api.avro.Orders.class)
        .process(e -> {
          e.getIn().setBody(avroOrderMapper.avroToDomainOrders(
              e.getIn().getBody(${package}.model.api.avro.Orders.class).getOrder()));
        })
        .endChoice()
#end
        .otherwise()
        .throwException(new RuntimeException("Unknown Content-Type"));
#end


#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("GEO") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO"))
    from("direct:marshalOrder")
        // marshal response regarding the Content-Type
        .choice()
#if($interfaceDetails.contains("JSON"))
        .when(exchangeProperty(ORIGINAL_ACCEPT_CONTENT_TYPE).contains(APPLICATION_JSON))
        .convertBodyTo(Order.class)
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)
#end
        .endChoice()
#end
#if($interfaceDetails.contains("XML"))
        .when(exchangeProperty(ORIGINAL_ACCEPT_CONTENT_TYPE).contains(APPLICATION_XML))
        .convertBodyTo(${package}.model.api.xml.Order.class)
        .marshal().jaxb()
        .endChoice()
#end
#if($interfaceDetails.contains("PROTO"))
        .when(exchangeProperty(ORIGINAL_ACCEPT_CONTENT_TYPE).contains(APPLICATION_PROTOBUF))
        .convertBodyTo(${package}.model.api.proto.Order.class)
        .marshal().protobuf()
        .endChoice()
#end
#if($interfaceDetails.contains("AVRO"))
        .when(exchangeProperty(ORIGINAL_ACCEPT_CONTENT_TYPE).contains(APPLICATION_AVRO))
        .convertBodyTo(${package}.model.api.avro.Order.class)
        .marshal().avro(AvroLibrary.ApacheAvro)
        .endChoice()
#end
        .otherwise()
        .throwException(new RuntimeException("Unknown Content-Type"));
#end

#if($interfaceOperations.contains("LSO") || $interfaceOperations.contains("CRB"))
    from("direct:marshalOrders")
        // marshal response regarding the Content-Type
        .choice()
#if($interfaceDetails.contains("JSON"))
        .when(exchangeProperty(ORIGINAL_ACCEPT_CONTENT_TYPE).contains(APPLICATION_JSON))
        .process(e -> {
          e.getIn().setBody(jsonOrderMapper.domainToJsonOrders((List<${package}.model.domain.Order>) e.getIn().getBody()));
        })
        #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)
#end
        .endChoice()
#end
#if($interfaceDetails.contains("XML"))
        .when(exchangeProperty(ORIGINAL_ACCEPT_CONTENT_TYPE).contains(APPLICATION_XML))
        .process(e -> {
          ${package}.model.api.xml.Orders orders = new ${package}.model.api.xml.Orders();
          orders.getOrder().addAll(xmlOrderMapper.domainToXmlOrders((List<${package}.model.domain.Order>) e.getIn().getBody()));
          e.getIn().setBody(orders);
        })
        .marshal().jaxb()
        .endChoice()
#end
#if($interfaceDetails.contains("PROTO"))
        .when(exchangeProperty(ORIGINAL_ACCEPT_CONTENT_TYPE).contains(APPLICATION_PROTOBUF))
        .process(e -> {
          ${package}.model.api.proto.Orders.Builder ordersBuilder = ${package}.model.api.proto.Orders.newBuilder();
          ordersBuilder.addAllOrder(((List<${package}.model.domain.Order>) e.getIn().getBody()).stream().map(protoOrderMapper::domainToProtoOrder).toList());
          e.getIn().setBody(ordersBuilder.build());
        })
        .marshal().protobuf()
        .endChoice()
#end
#if($interfaceDetails.contains("AVRO"))
        .when(exchangeProperty(ORIGINAL_ACCEPT_CONTENT_TYPE).contains(APPLICATION_AVRO))
        .process(e -> {
          ${package}.model.api.avro.Orders orders = new ${package}.model.api.avro.Orders();
          orders.setOrder(new ArrayList<>());
          orders.getOrder().addAll(((List<${package}.model.domain.Order>) e.getIn().getBody()).stream().map(avroOrderMapper::domainToAvroOrder).toList());
          e.getIn().setBody(orders);
        })
        .marshal().avro(AvroLibrary.ApacheAvro)
        .endChoice()
#end
        .otherwise()
        .throwException(new RuntimeException("Unknown Content-Type"));
#end
#end
  }

  /**
   * Sets the original content type properties for the exchange.
   * If Accept header is missing, it uses the Content-Type as the Accept content type.
   *
   * @param exchange The Camel exchange
   */
  private void setOriginalContentTypeProperties(Exchange exchange) {
    Message message = exchange.getIn();

    // Store original Content-Type
    String contentType = message.getHeader(CONTENT_TYPE, String.class);

    if (contentType == null){
      contentType = FORMATS.get(0);
    }

    exchange.setProperty(ORIGINAL_CONTENT_TYPE, contentType);

    // Ensure JAXB marshaling always uses UTF-8 regardless of JVM platform default encoding.
    // Quarkus containers (UBI/Alpine base images) default to ISO-8859-1, which causes
    // <?xml ... encoding="ISO-8859-1"?> in marshaled responses and backend messages.
    exchange.setProperty(Exchange.CHARSET_NAME, "UTF-8");

    // Get Accept header
    String acceptHeader = message.getHeader(HttpHeaders.ACCEPT, String.class);

    // If Accept header is missing, use Content-Type instead
    exchange.setProperty(ORIGINAL_ACCEPT_CONTENT_TYPE, responseFormat(
        acceptHeader == null || acceptHeader.isEmpty() ? "*/*" : acceptHeader, contentType));
  }

  /**
   * Chooses the one format of the response: the first one of the Accept header that this service has.
   *
   * @param accept      The Accept header, which can hold more than one format
   * @param contentType The format of the request, used when the client accepts everything
   */
  private static String responseFormat(String accept, String contentType) {
    return FORMATS.stream().filter(accept::contains).min(Comparator.comparingInt(accept::indexOf))
        .orElseGet(() -> {
          if (FORMATS.size() > 1 && !accept.contains("*/*") && !accept.contains("application/*")) {
            return accept;
          }
          return FORMATS.stream().filter(contentType::contains).findFirst().orElse(FORMATS.get(0));
        });
  }

  /**
   * Sets the original content type properties for the exchange.
   * If Accept header is missing, it uses the Content-Type as the Accept content type.
   *
   * @param exchange The Camel exchange
   */
  private void setOriginalContentTypePropertiesBack(Exchange exchange) {
    if (exchange.getProperty(ORIGINAL_ACCEPT_CONTENT_TYPE) != null) {
      exchange.getIn().setHeader(CONTENT_TYPE, exchange.getProperty(ORIGINAL_ACCEPT_CONTENT_TYPE));
    }
    exchange.getIn().removeHeader(HttpHeaders.ACCEPT);
  }
}
