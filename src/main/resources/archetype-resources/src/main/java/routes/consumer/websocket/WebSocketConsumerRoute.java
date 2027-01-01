#parse("/__interface_details_operations.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "WEBSOCKET")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
package ${package}.routes.consumer.websocket;

import java.util.List;
#if($interfaceDetails.contains("OAUTH"))
import java.util.Map;
#end
import java.util.UUID;
import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.Message;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.vertx.websocket.VertxWebsocketConstants;
import org.apache.camel.builder.RouteBuilder;
import ${package}.model.domain.Order;
#if($interfaceDetails.contains("JSON"))
import org.apache.camel.model.dataformat.JsonLibrary;
import ${package}.mapper.api.JsonOrderMapper;
import ${package}.model.api.json.OrderEvent;
import ${package}.model.api.json.OrderEventResponse;
import ${package}.model.api.json.Orders;
import ${package}.model.api.json.Error;
#end
#if($interfaceDetails.contains("XML"))
import ${package}.mapper.api.XmlOrderMapper;
import ${package}.model.api.xml.OrderEvent;
import ${package}.model.api.xml.OrderEventResponse;
import ${package}.model.api.xml.Orders;
import ${package}.model.api.xml.Error;
#end
#if($interfaceDetails.contains("PROTO"))
import ${package}.mapper.api.ProtoOrderMapper;
import ${package}.model.api.proto.OrderEvent;
import ${package}.model.api.proto.OrderEventResponse;
import ${package}.model.api.proto.Orders;
import ${package}.model.api.proto.Error;
#end
#if($interfaceDetails.contains("AVRO"))
import ${package}.mapper.api.AvroOrderMapper;
import ${package}.model.api.avro.OrderEvent;
import ${package}.model.api.avro.OrderEventResponse;
import ${package}.model.api.avro.Error;
import org.apache.camel.model.dataformat.AvroLibrary;
#end

#if($framework.equals("QUARKUS") && $interfaceDetails.contains("JSON"))
import org.apache.camel.component.jackson3.JacksonDataFormat;
import tools.jackson.databind.ObjectMapper;
#end

import org.camelbee.config.CamelBeeRouteConfigurer;
import ${package}.exception.GenericExceptionHandler;
import org.camelbee.utils.UuidResolver;
#if($interfaceDetails.contains("OAUTH"))
import org.camelbee.security.routes.exception.InsufficientPrivilegesException;
import org.camelbee.security.routes.utils.JwtAuthorizationUtils;
#end

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * WebSocket Listener Route.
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
public class WebSocketConsumerRoute extends RouteBuilder {

#if($interfaceDetails.contains("OAUTH"))
  /** The role that each type of event needs. */
  private static final Map<String, String> ROLES = Map.of(
      "listOrders", "listOrders",
      "createOrder", "createOrder",
      "createOrdersBatch", "createOrderBatch",
      "getOrder", "getOrder",
      "replaceOrder", "replaceOrder",
      "updateOrder", "updateOrder",
      "deleteOrder", "deleteOrder");

#end
  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
  final WebSocketSessions webSocketSessions;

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
   * Helper method to check event type.
   */
  private boolean isEventType(Exchange exchange, String eventType) {
    OrderEvent orderEvent = exchange.getIn().getBody(OrderEvent.class);
    return orderEvent != null
        && orderEvent.getEventType() != null
        && eventType.equalsIgnoreCase(orderEvent.getEventType().name());
  }

#if($interfaceDetails.contains("OAUTH"))
  /**
   * Refuses an event that the logged-in client has no role for.
   */
  private void checkRole(Exchange exchange) {
    // so that the client can tell which of its messages is refused
    exchange.setProperty("transactionId", exchange.getIn().getBody(OrderEvent.class).getTransactionId());

    ROLES.forEach((eventType, role) -> {
      if (isEventType(exchange, eventType) && !JwtAuthorizationUtils.hasAllRoles(exchange, "app-service", role)) {
        throw new InsufficientPrivilegesException("ERROR-AUTH010", "Insufficient privileges");
      }
    });
    if (!JwtAuthorizationUtils.hasScope(exchange, "camelbee-scope")) {
      throw new InsufficientPrivilegesException("ERROR-AUTH011", "Insufficient privileges");
    }
  }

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
  final JacksonDataFormat orderEventFormat = new JacksonDataFormat(objectMapper, OrderEvent.class);
#end

  // CPD-OFF
  // WEBSOCKET LISTENER Configuration

#if( $framework.equals("SPRINGBOOT"))
    from("vertx-websocket:0.0.0.0:{{camelbee.websocket-server.port}}/camelbee?fireWebSocketConnectionEvents=true"
        + "&allowedOriginPattern=RAW({{camelbee.websocket-server.allowed-origin-pattern}})")
#elseif( $framework.equals("QUARKUS"))
    from("vertx-websocket:/camelbee?fireWebSocketConnectionEvents=true"
        + "&allowedOriginPattern=RAW({{camelbee.websocket-server.allowed-origin-pattern}})")
#end
      .routeId("websocket-endpoint")
      .choice()
      .when(header(VertxWebsocketConstants.EVENT).isEqualTo("OPEN"))
        .to("direct:webSocketOpen")
      .when(header(VertxWebsocketConstants.EVENT).isEqualTo("CLOSE"))
        .process(webSocketSessions::close)
        .log("disconnected.")
      .when(header(VertxWebsocketConstants.EVENT).isEqualTo("MESSAGE"))
        /*
         * Direct threading outperforms SEDA pattern (~12% faster, simpler code).
         * Vert.x WebSocket is already non-blocking - SEDA queues add overhead without benefit.
         */
        .threads()
        .to("direct:webSocketMessage")
        .endChoice()
      .otherwise()
      .log(LoggingLevel.WARN, "Unhandled WebSocket event type: ${symbol_dollar}{header." + VertxWebsocketConstants.EVENT + "}");

  from("direct:webSocketOpen")
      .routeId("webSocketOpenRoute")
      .process(webSocketSessions::open)
#if($interfaceDetails.contains("OAUTH"))
      // without the header the client still has to log in with its first message
      .filter(header("Authorization").isNotNull())
      .to("direct:webSocketLogin");
#else
      .setBody(constant("connected."))
      .to("direct:webSocketReply");
#end

  from("direct:webSocketMessage")
      .routeId("webSocketMessageRoute")
      .process(webSocketSessions::attach)
#if($interfaceDetails.contains("OAUTH"))
      .choice()
      .when(webSocketSessions::isLogin)
        .process(webSocketSessions::takeToken)
        .to("direct:webSocketLogin")
      .when(webSocketSessions::isLoggedIn)
        .to("direct:webSocketOrderEventHandler")
      .otherwise()
        .process(webSocketSessions::refuse);

  from("direct:webSocketLogin")
      .routeId("webSocketLoginRoute")
      .doTry()
        .to("direct:validateJWT")
        .process(webSocketSessions::login)
        .setBody(constant("connected."))
        .to("direct:webSocketReply")
      .doCatch(Exception.class)
        .process(webSocketSessions::refuse)
      .end()
      .removeHeader("Authorization");
#else
      .to("direct:webSocketOrderEventHandler");
#end

  from("direct:webSocketReply")
      .routeId("webSocketReplyRoute")
      .process(webSocketSessions::reply);

  from("direct:webSocketOrderEventHandler").id("webSocketOrderEventHandlerRoute")
      .process(this::setWebSocketHeaderProperties)
      /*
       * Manual error handling is required for the websocket component by calling the main error route.
       * Unlike REST and other components, websocket components do not automatically send error responses to clients.
       */
      .doTry()
      .to("direct:webSocketOrderEventMain")
      .doCatch(Exception.class)
      .to("direct:error")
#if($interfaceDetails.contains("JSON"))
      .convertBodyTo(Error.class)
#elseif($interfaceDetails.contains("XML"))
      .convertBodyTo(Error.class)
#elseif($interfaceDetails.contains("PROTO"))
      .convertBodyTo(Error.class)
#elseif($interfaceDetails.contains("AVRO"))
      .convertBodyTo(Error.class)
#end
      .process(e -> {

#if($interfaceDetails.contains("JSON"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)));
        orderEventResponse.setError(e.getIn().getBody(Error.class));
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("XML"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setError(e.getIn().getBody(Error.class));
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("PROTO"))
        OrderEventResponse.Builder orderEventResponse = OrderEventResponse.newBuilder();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setError(e.getIn().getBody(Error.class));
        e.getIn().setBody(orderEventResponse.build());
#elseif($interfaceDetails.contains("AVRO"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setError(e.getIn().getBody(Error.class));
        e.getIn().setBody(orderEventResponse);
#end
      })
      .doFinally()
      .process(this::setWebSocketHeaderPropertiesBack)
      .endDoTry()
#if($interfaceDetails.contains("JSON"))
      #if( $framework.equals("SPRINGBOOT")).marshal().json()#elseif( $framework.equals("QUARKUS")).marshal(dataFormat)#end

#elseif($interfaceDetails.contains("XML"))
      .marshal().jaxb()
#elseif($interfaceDetails.contains("PROTO"))
      .marshal().protobuf()
      .convertBodyTo(byte[].class)
#elseif($interfaceDetails.contains("AVRO"))
      .marshal().avro(AvroLibrary.ApacheAvro)
      .convertBodyTo(byte[].class)
#end
      .to("direct:webSocketReply");


  from("direct:webSocketOrderEventMain")
      .routeId("webSocketOrderEventMainRoute")
      .errorHandler(noErrorHandler())
#if($interfaceDetails.contains("JSON"))
    #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, OrderEvent.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderEventFormat)#end

#elseif($interfaceDetails.contains("XML"))
      .unmarshal().jaxb("${package}.model.api.xml")
#elseif($interfaceDetails.contains("PROTO"))
      .convertBodyTo(byte[].class)
      .unmarshal().protobuf(OrderEvent.getDefaultInstance())
#elseif($interfaceDetails.contains("AVRO"))
      .convertBodyTo(byte[].class)
      .unmarshal().avro(AvroLibrary.ApacheAvro,OrderEvent.class)
#end
#if($interfaceDetails.contains("OAUTH"))
      .process(this::checkRole)
#end
      .choice()
#if($interfaceOperations.contains("CRO"))
#if($interfaceDetails.contains("JSON"))
      .when(e -> isEventType(e, "createOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
        e.getIn().setBody(jsonOrderMapper.jsonToDomainOrder(orderEvent.getOrder()));
#elseif($interfaceDetails.contains("XML"))
      .when(e -> isEventType(e, "createOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
        e.getIn().setBody(xmlOrderMapper.xmlToDomainOrder(orderEvent.getOrder()));
#elseif($interfaceDetails.contains("PROTO"))
      .when(e -> isEventType(e, "createOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
        e.getIn().setBody(protoOrderMapper.protoToDomainOrder(orderEvent.getOrder()));
#elseif($interfaceDetails.contains("AVRO"))
      .when(e -> isEventType(e, "createOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.setProperty("transactionId", orderEvent.getTransactionId().toString());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId().toString());
        e.getIn().setBody(avroOrderMapper.avroToDomainOrder(orderEvent.getOrder()));
#end
      })
      .to("direct:centralCreateOrder")
      .process(e -> {
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO"))
#if($interfaceDetails.contains("JSON"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)));
        orderEventResponse.setOrder(jsonOrderMapper.domainToJsonOrder(e.getIn().getBody(Order.class)));
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("XML"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setOrder(xmlOrderMapper.domainToXmlOrder(e.getIn().getBody(Order.class)));
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("PROTO"))
        OrderEventResponse.Builder orderEventResponse = OrderEventResponse.newBuilder();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setOrder(protoOrderMapper.domainToProtoOrder(e.getIn().getBody(Order.class)));
        e.getIn().setBody(orderEventResponse.build());
#elseif($interfaceDetails.contains("AVRO"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setOrder(avroOrderMapper.domainToAvroOrder(e.getIn().getBody(Order.class)));
        e.getIn().setBody(orderEventResponse);
#end
#else
#if($interfaceDetails.contains("JSON"))
          OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)));
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("XML"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("PROTO"))
        OrderEventResponse.Builder orderEventResponse = OrderEventResponse.newBuilder();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        e.getIn().setBody(orderEventResponse.build());
#elseif($interfaceDetails.contains("AVRO"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        e.getIn().setBody(orderEventResponse);
#end
#end
      })
#end
#if($interfaceOperations.contains("CRB"))
#if($interfaceDetails.contains("JSON"))
      .when(e -> isEventType(e, "createOrdersBatch"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
        e.getIn().setBody(jsonOrderMapper.jsonToDomainOrders(orderEvent.getOrders().getOrder()));
#elseif($interfaceDetails.contains("XML"))
      .when(e -> isEventType(e, "createOrdersBatch"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
        e.getIn().setBody(xmlOrderMapper.xmlToDomainOrders(orderEvent.getOrders().getOrder()));
#elseif($interfaceDetails.contains("PROTO"))
      .when(e -> isEventType(e, "createOrdersBatch"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
        e.getIn().setBody(protoOrderMapper.protoToDomainOrders(orderEvent.getOrders().getOrderList()));
#elseif($interfaceDetails.contains("AVRO"))
      .when(e -> isEventType(e, "createOrdersBatch"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.setProperty("transactionId", orderEvent.getTransactionId().toString());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId().toString());
        e.getIn().setBody(avroOrderMapper.avroToDomainOrders(orderEvent.getOrders()));
#end
      })
      .to("direct:centralCreateOrdersBatch")
      .process(e -> {
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendSqlOperations.contains("CRO") || $backendJpaOperations.contains("CRO") || $backendGrpcOperations.contains("CRO") || $backendMockOperations.contains("CRO")) 
#if($interfaceDetails.contains("JSON"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)));
        Orders orders = new Orders();
        orders.setOrder(jsonOrderMapper.domainToJsonOrders(List.of(e.getIn().getBody(Order[].class))));
        orderEventResponse.setOrders(orders);
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("XML"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        Orders orders = new Orders();
        orders.getOrder().addAll(xmlOrderMapper.domainToXmlOrders(List.of(e.getIn().getBody(Order[].class))));
        orderEventResponse.setOrders(orders);
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("PROTO"))
        OrderEventResponse.Builder orderEventResponse = OrderEventResponse.newBuilder();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());

        Orders.Builder ordersBuilder = Orders.newBuilder();
        ordersBuilder.addAllOrder(protoOrderMapper.domainToProtoOrders(List.of(e.getIn().getBody(Order[].class))));
        orderEventResponse.setOrders(ordersBuilder.build());
        e.getIn().setBody(orderEventResponse.build());
#elseif($interfaceDetails.contains("AVRO"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setOrders(avroOrderMapper.domainToAvroOrders(List.of(e.getIn().getBody(Order[].class))));
        e.getIn().setBody(orderEventResponse);
#end
#else
#if($interfaceDetails.contains("JSON"))
          OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)));
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("XML"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("PROTO"))
        OrderEventResponse.Builder orderEventResponse = OrderEventResponse.newBuilder();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        e.getIn().setBody(orderEventResponse.build());
#elseif($interfaceDetails.contains("AVRO"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        e.getIn().setBody(orderEventResponse);
#end
#end
      })
#end
#if($interfaceOperations.contains("GEO"))
#if($interfaceDetails.contains("JSON"))
      .when(e -> isEventType(e, "getOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.getIn().setHeader("id", orderEvent.getId());
        e.getIn().setHeader("salesChannel", orderEvent.getSalesChannel());
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
#elseif($interfaceDetails.contains("XML"))
      .when(e -> isEventType(e, "getOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.getIn().setHeader("id", orderEvent.getId());
        e.getIn().setHeader("salesChannel", orderEvent.getSalesChannel());
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
#elseif($interfaceDetails.contains("PROTO"))
      .when(e -> isEventType(e, "getOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.getIn().setHeader("id", orderEvent.getId());
        e.getIn().setHeader("salesChannel", orderEvent.getSalesChannel());
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
#elseif($interfaceDetails.contains("AVRO"))
      .when(e -> isEventType(e, "getOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.getIn().setHeader("id", orderEvent.getId().toString());
        e.getIn().setHeader("salesChannel", orderEvent.getSalesChannel().toString());
        e.setProperty("transactionId", orderEvent.getTransactionId().toString());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId().toString());
#end
        e.getIn().setBody(null);
      })
      .to("direct:centralGetOrder")
      .process(e -> {


#if($interfaceDetails.contains("JSON"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)));
        orderEventResponse.setOrder(jsonOrderMapper.domainToJsonOrder(e.getIn().getBody(Order.class)));
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("XML"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setOrder(xmlOrderMapper.domainToXmlOrder(e.getIn().getBody(Order.class)));
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("PROTO"))
        OrderEventResponse.Builder orderEventResponse = OrderEventResponse.newBuilder();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setOrder(protoOrderMapper.domainToProtoOrder(e.getIn().getBody(Order.class)));
        e.getIn().setBody(orderEventResponse.build());
#elseif($interfaceDetails.contains("AVRO"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setOrder(avroOrderMapper.domainToAvroOrder(e.getIn().getBody(Order.class)));
        e.getIn().setBody(orderEventResponse);
#end


      })
#end
#if($interfaceOperations.contains("LSO"))
#if($interfaceDetails.contains("JSON"))
      .when(e -> isEventType(e, "listOrders"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.getIn().setHeader("salesChannel", orderEvent.getSalesChannel());
        e.getIn().setHeader("page", orderEvent.getPage());
        e.getIn().setHeader("pageSize", orderEvent.getPageSize());
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
#elseif($interfaceDetails.contains("XML"))
      .when(e -> isEventType(e, "listOrders"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.getIn().setHeader("salesChannel", orderEvent.getSalesChannel());
        e.getIn().setHeader("page", orderEvent.getPage());
        e.getIn().setHeader("pageSize", orderEvent.getPageSize());
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
#elseif($interfaceDetails.contains("PROTO"))
      .when(e -> isEventType(e, "listOrders"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.getIn().setHeader("salesChannel", orderEvent.getSalesChannel());
        e.getIn().setHeader("page", orderEvent.getPage());
        e.getIn().setHeader("pageSize", orderEvent.getPageSize());
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
#elseif($interfaceDetails.contains("AVRO"))
      .when(e -> isEventType(e, "listOrders"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.getIn().setHeader("salesChannel", orderEvent.getSalesChannel().toString());
        e.getIn().setHeader("page", orderEvent.getPage().toString());
        e.getIn().setHeader("pageSize", orderEvent.getPageSize().toString());
        e.setProperty("transactionId", orderEvent.getTransactionId().toString());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId().toString());
#end
      })
      .to("direct:centralListOrders")
      .process(e -> {

#if($interfaceDetails.contains("JSON"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)));
        Orders orders = new Orders();
        orders.setOrder(jsonOrderMapper.domainToJsonOrders(List.of(e.getIn().getBody(Order[].class))));
        orderEventResponse.setOrders(orders);
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("XML"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        Orders orders = new Orders();
        orders.getOrder().addAll(xmlOrderMapper.domainToXmlOrders(List.of(e.getIn().getBody(Order[].class))));
        orderEventResponse.setOrders(orders);
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("PROTO"))
        OrderEventResponse.Builder orderEventResponse = OrderEventResponse.newBuilder();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());

        Orders.Builder ordersBuilder = Orders.newBuilder();
        ordersBuilder.addAllOrder(protoOrderMapper.domainToProtoOrders(List.of(e.getIn().getBody(Order[].class))));
        orderEventResponse.setOrders(ordersBuilder.build());

        e.getIn().setBody(orderEventResponse.build());
#elseif($interfaceDetails.contains("AVRO"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setOrders(avroOrderMapper.domainToAvroOrders(List.of(e.getIn().getBody(Order[].class))));
        e.getIn().setBody(orderEventResponse);
#end

      })
#end
#if($interfaceOperations.contains("REO"))
#if($interfaceDetails.contains("JSON"))
      .when(e -> isEventType(e, "replaceOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.getIn().setHeader("id", orderEvent.getOrder().getId());
        e.getIn().setHeader("salesChannel", orderEvent.getOrder().getSalesChannel());
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
        e.getIn().setBody(jsonOrderMapper.jsonToDomainOrder(orderEvent.getOrder()));
#elseif($interfaceDetails.contains("XML"))
      .when(e -> isEventType(e, "replaceOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.getIn().setHeader("id", orderEvent.getOrder().getId());
        e.getIn().setHeader("salesChannel", orderEvent.getOrder().getSalesChannel());
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
        e.getIn().setBody(xmlOrderMapper.xmlToDomainOrder(orderEvent.getOrder()));
#elseif($interfaceDetails.contains("PROTO"))
      .when(e -> isEventType(e, "replaceOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.getIn().setHeader("id", orderEvent.getOrder().getId());
        e.getIn().setHeader("salesChannel", orderEvent.getOrder().getSalesChannel());
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
        e.getIn().setBody(protoOrderMapper.protoToDomainOrder(orderEvent.getOrder()));
#elseif($interfaceDetails.contains("AVRO"))
      .when(e -> isEventType(e, "replaceOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.getIn().setHeader("id", orderEvent.getOrder().getId().toString());
        e.getIn().setHeader("salesChannel", orderEvent.getOrder().getSalesChannel().toString());
        e.setProperty("transactionId", orderEvent.getTransactionId().toString());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId().toString());
        e.getIn().setBody(avroOrderMapper.avroToDomainOrder(orderEvent.getOrder()));
#end
      })
      .to("direct:centralReplaceOrder")
      .process(e -> {
#if( $backendRestOperations.contains("REO") || $backendSoapOperations.contains("REO") || $backendSqlOperations.contains("REO") || $backendJpaOperations.contains("REO") || $backendGrpcOperations.contains("REO") || $backendMockOperations.contains("REO"))
#if($interfaceDetails.contains("JSON"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)));
        orderEventResponse.setOrder(jsonOrderMapper.domainToJsonOrder(e.getIn().getBody(Order.class)));
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("XML"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setOrder(xmlOrderMapper.domainToXmlOrder(e.getIn().getBody(Order.class)));
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("PROTO"))
        OrderEventResponse.Builder orderEventResponse = OrderEventResponse.newBuilder();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setOrder(protoOrderMapper.domainToProtoOrder(e.getIn().getBody(Order.class)));
        e.getIn().setBody(orderEventResponse.build());
#elseif($interfaceDetails.contains("AVRO"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setOrder(avroOrderMapper.domainToAvroOrder(e.getIn().getBody(Order.class)));
        e.getIn().setBody(orderEventResponse);
#end
#else
#if($interfaceDetails.contains("JSON"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)));
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("XML"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("PROTO"))
        OrderEventResponse.Builder orderEventResponse = OrderEventResponse.newBuilder();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        e.getIn().setBody(orderEventResponse.build());
#elseif($interfaceDetails.contains("AVRO"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        e.getIn().setBody(orderEventResponse);
#end
#end
      })
#end
#if($interfaceOperations.contains("UPO"))
#if($interfaceDetails.contains("JSON"))
      .when(e -> isEventType(e, "updateOrder"))
      .process(e -> {
          OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
          e.getIn().setHeader("id", orderEvent.getOrder().getId());
          e.getIn().setHeader("salesChannel", orderEvent.getOrder().getSalesChannel());
          e.setProperty("transactionId", orderEvent.getTransactionId());
          e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
          e.getIn().setBody(jsonOrderMapper.jsonToDomainOrder(orderEvent.getOrder()));
#elseif($interfaceDetails.contains("XML"))
      .when(e -> isEventType(e, "updateOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.getIn().setHeader("id", orderEvent.getOrder().getId());
        e.getIn().setHeader("salesChannel", orderEvent.getOrder().getSalesChannel());
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
        e.getIn().setBody(xmlOrderMapper.xmlToDomainOrder(orderEvent.getOrder()));
#elseif($interfaceDetails.contains("PROTO"))
      .when(e -> isEventType(e, "updateOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.getIn().setHeader("id", orderEvent.getOrder().getId());
        e.getIn().setHeader("salesChannel", orderEvent.getOrder().getSalesChannel());
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
        e.getIn().setBody(protoOrderMapper.protoToDomainOrder(orderEvent.getOrder()));
#elseif($interfaceDetails.contains("AVRO"))
      .when(e -> isEventType(e, "updateOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.getIn().setHeader("id", orderEvent.getOrder().getId().toString());
        e.getIn().setHeader("salesChannel", orderEvent.getOrder().getSalesChannel().toString());
        e.setProperty("transactionId", orderEvent.getTransactionId().toString());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId().toString());
        e.getIn().setBody(avroOrderMapper.avroToDomainOrder(orderEvent.getOrder()));
#end
      })
      .to("direct:centralUpdateOrder")
      .process(e -> {
#if( $backendRestOperations.contains("UPO") || $backendSoapOperations.contains("UPO") || $backendSqlOperations.contains("UPO") || $backendJpaOperations.contains("UPO") || $backendGrpcOperations.contains("UPO") || $backendMockOperations.contains("UPO"))
#if($interfaceDetails.contains("JSON"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)));
        orderEventResponse.setOrder(jsonOrderMapper.domainToJsonOrder(e.getIn().getBody(Order.class)));
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("XML"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setOrder(xmlOrderMapper.domainToXmlOrder(e.getIn().getBody(Order.class)));
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("PROTO"))
        OrderEventResponse.Builder orderEventResponse = OrderEventResponse.newBuilder();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setOrder(protoOrderMapper.domainToProtoOrder(e.getIn().getBody(Order.class)));
        e.getIn().setBody(orderEventResponse.build());
#elseif($interfaceDetails.contains("AVRO"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        orderEventResponse.setOrder(avroOrderMapper.domainToAvroOrder(e.getIn().getBody(Order.class)));
        e.getIn().setBody(orderEventResponse);
#end
#else
#if($interfaceDetails.contains("JSON"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)));
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("XML"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("PROTO"))
        OrderEventResponse.Builder orderEventResponse = OrderEventResponse.newBuilder();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        e.getIn().setBody(orderEventResponse.build());
#elseif($interfaceDetails.contains("AVRO"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        e.getIn().setBody(orderEventResponse);
#end
#end
      })
#end
#if($interfaceOperations.contains("DEO"))
#if($interfaceDetails.contains("JSON"))
      .when(e -> isEventType(e, "deleteOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("id", orderEvent.getId());
        e.getIn().setHeader("salesChannel", orderEvent.getSalesChannel());
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
#elseif($interfaceDetails.contains("XML"))
      .when(e -> isEventType(e, "deleteOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("id", orderEvent.getId());
        e.getIn().setHeader("salesChannel", orderEvent.getSalesChannel());
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
#elseif($interfaceDetails.contains("PROTO"))
      .when(e -> isEventType(e, "deleteOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("id", orderEvent.getId());
        e.getIn().setHeader("salesChannel", orderEvent.getSalesChannel());
        e.setProperty("transactionId", orderEvent.getTransactionId());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
#elseif($interfaceDetails.contains("AVRO"))
      .when(e -> isEventType(e, "deleteOrder"))
      .process(e -> {
        OrderEvent orderEvent = e.getIn().getBody(OrderEvent.class);
        e.getIn().setHeader("id", orderEvent.getId().toString());
        e.getIn().setHeader("salesChannel", orderEvent.getSalesChannel().toString());
        e.setProperty("transactionId", orderEvent.getTransactionId().toString());
        e.getIn().setHeader("transactionId", orderEvent.getTransactionId().toString());
#end
          /*
          for delete operation we are creating an order object to send the delete order event for messaging backends,
          for rest, db, or soap header values are enough
           */
        e.getIn().setBody(Order.builder()
            .id(e.getIn().getHeader("id", String.class))
            .salesChannel(e.getIn().getHeader("salesChannel", String.class))
            .build());
      })
      .to("direct:centralDeleteOrder")
      .process(e -> {

#if($interfaceDetails.contains("JSON"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)));
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("XML"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        e.getIn().setBody(orderEventResponse);
#elseif($interfaceDetails.contains("PROTO"))
        OrderEventResponse.Builder orderEventResponse = OrderEventResponse.newBuilder();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        e.getIn().setBody(orderEventResponse.build());
#elseif($interfaceDetails.contains("AVRO"))
        OrderEventResponse orderEventResponse = new OrderEventResponse();
        orderEventResponse.setTransactionId(UuidResolver.resolveOrGenerate(e.getProperty("transactionId", String.class)).toString());
        e.getIn().setBody(orderEventResponse);
#end

    })
#end
      .otherwise()
      // rename the file with unknown eventtype and out it to error folder
      .end();


  }



  /**
   * Sets the original content type properties for the exchange.
   * If Accept header is missing, it uses the Content-Type as the Accept content type.
   *
   * @param exchange The Camel exchange
   */
  private void setWebSocketHeaderProperties(Exchange exchange) {
    Message message = exchange.getIn();

    exchange.setProperty(VertxWebsocketConstants.CONNECTION_KEY, message.getHeader(VertxWebsocketConstants.CONNECTION_KEY));
    exchange.setProperty(VertxWebsocketConstants.EVENT, message.getHeader(VertxWebsocketConstants.EVENT));
    exchange.setProperty(VertxWebsocketConstants.REMOTE_ADDRESS, message.getHeader(VertxWebsocketConstants.REMOTE_ADDRESS));

  }


  /**
   * Sets the original content type properties for the exchange.
   * If Accept header is missing, it uses the Content-Type as the Accept content type.
   *
   * @param exchange The Camel exchange
   */
  private void setWebSocketHeaderPropertiesBack(Exchange exchange) {
    Message message = exchange.getIn();

    message.setHeader(VertxWebsocketConstants.CONNECTION_KEY, exchange.getProperty(VertxWebsocketConstants.CONNECTION_KEY));
    message.setHeader(VertxWebsocketConstants.EVENT, exchange.getProperty(VertxWebsocketConstants.EVENT));
    message.setHeader(VertxWebsocketConstants.REMOTE_ADDRESS, exchange.getProperty(VertxWebsocketConstants.REMOTE_ADDRESS));

  }

}
