#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "CASSANDRA")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
#set($totalFormats = 0)
#if($interfaceDetails.contains("JSON")) #set($totalFormats = $totalFormats + 1) #end
#if($interfaceDetails.contains("XML"))  #set($totalFormats = $totalFormats + 1) #end
#if($interfaceDetails.contains("AVRO")) #set($totalFormats = $totalFormats + 1) #end
#if($interfaceDetails.contains("PROTO")) #set($totalFormats = $totalFormats + 1) #end
package ${package}.routes.consumer.cassandra;

import static ${package}.constants.Constants.ORIGINAL_SPLIT_ITEM_BODY;

import ${package}.exception.GenericExceptionHandler;
#if($interfaceOperations.contains("CRB"))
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
#end
import ${package}.model.api.cassandra.OrderEventCassandra;
import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.SimpleStatement;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.camelbee.config.CamelBeeRouteConfigurer;

#if($interfaceDetails.contains("JSON"))
import ${package}.model.api.json.Order;
import org.apache.camel.model.dataformat.JsonLibrary;
#end
#if($interfaceDetails.contains("PROTO"))

#end
#if($interfaceDetails.contains("AVRO"))
import org.apache.camel.model.dataformat.AvroLibrary;
#end

#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end
#if($framework.equals("QUARKUS") && $interfaceDetails.contains("JSON"))
import org.apache.camel.component.jackson.JacksonDataFormat;
import com.fasterxml.jackson.databind.ObjectMapper;
#end

/**
 * Cassandra Listener Route.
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
public class CassandraConsumerRoute extends RouteBuilder {


  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;
  final CqlSession cqlSession;

#if($interfaceOperations.contains("CRB"))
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
#end

#if($framework.equals("QUARKUS") && $interfaceDetails.contains("JSON"))
  final ObjectMapper objectMapper;
#end

  /**
   * Helper method to check event type.
   */
  private boolean isEventType(Exchange exchange, String eventType) {
    OrderEventCassandra entity = exchange.getIn().getBody(OrderEventCassandra.class);
    return entity != null && eventType.equals(entity.getEventType());
  }

#if($totalFormats >= 2)
  /**
   * Helper method to check content type.
   */
  private boolean isContentType(Exchange exchange, String contentType) {
    OrderEventCassandra entity = exchange.getIn().getBody(OrderEventCassandra.class);
    return entity != null
        && contentType.equals(entity.getContentType());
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
#if($interfaceOperations.contains("CRO") || $interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO") || $interfaceOperations.contains("DEO") )
    final JacksonDataFormat orderFormat = new JacksonDataFormat(objectMapper, Order.class);
#end
#if($interfaceOperations.contains("CRB"))
    final JacksonDataFormat ordersFormat = new JacksonDataFormat(objectMapper, Order[].class);
#end
#end

    // CPD-OFF
    from("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
        + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
        + "?cql=SELECT id,eventtype,status,contenttype,payload,transactionid"
        + " FROM camelbee_order_events WHERE status='READY' LIMIT 10 ALLOW FILTERING"
        + "&delay={{${serviceName.toLowerCase()}.cassandra.poll.period:1000}}")
        .routeId("cassandraConsumerRoute")
        .process(e -> {
            List<?> rows = e.getIn().getBody(List.class);
            if (rows == null) {
                e.getIn().setBody(java.util.Collections.emptyList());
                return;
            }
            List<OrderEventCassandra> events = rows.stream()
                .map(row -> {
                    com.datastax.oss.driver.api.core.cql.Row cqlRow = (com.datastax.oss.driver.api.core.cql.Row) row;
                    java.nio.ByteBuffer buf = cqlRow.getByteBuffer("payload");
                    byte[] payloadBytes = null;
                    if (buf != null) {
                        payloadBytes = new byte[buf.remaining()];
                        buf.get(payloadBytes);
                    }
                    return OrderEventCassandra.builder()
                        .id(cqlRow.getUuid("id") != null ? cqlRow.getUuid("id").toString() : null)
                        .eventType(cqlRow.getString("eventtype"))
                        .status(cqlRow.getString("status"))
                        .contentType(cqlRow.getString("contenttype"))
                        .payload(payloadBytes)
                        .transactionId(cqlRow.getString("transactionid"))
                        .build();
                })
                .collect(java.util.stream.Collectors.toList());
            e.getIn().setBody(events);
        })
        .filter(e -> !((List<?>) e.getIn().getBody()).isEmpty())
        .split(body())
        .to("direct:singleCassandraOrderEventHandler");

    from("direct:singleCassandraOrderEventHandler").routeId("singleCassandraOrderEventHandlerRoute")
        .setProperty(ORIGINAL_SPLIT_ITEM_BODY, body())
        .process(e -> {
          // Mark event as IN_PROGRESS immediately to prevent re-pickup by concurrent poll ticks
          OrderEventCassandra orderEvent = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
          java.util.UUID id = java.util.UUID.fromString(orderEvent.getId());
          e.getIn().setBody(java.util.Arrays.asList(id));
        })
        .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
            + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
            + "?cql=UPDATE camelbee_order_events SET status='IN_PROGRESS' WHERE id=?")
        .setBody(exchangeProperty(ORIGINAL_SPLIT_ITEM_BODY))
        .doTry()
        .choice()
#if($interfaceOperations.contains("CRO"))
        .when(e -> isEventType(e, "createOrder"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
          .process(e -> {
      var entity = e.getIn().getBody(OrderEventCassandra.class);
      e.getIn().setBody(entity.getPayload());
    })
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().jaxb("${package}.model.api.xml")
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Order.class)
#else
          .to("direct:unmarshalCreateCassandraOrder")
#end
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder")
#end
#if($interfaceOperations.contains("CRB"))
        .when(e -> isEventType(e, "createOrdersBatch"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
          .process(e -> {
      var entity = e.getIn().getBody(OrderEventCassandra.class);
      e.getIn().setBody(entity.getPayload());
    })
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order[].class)#elseif( $framework.equals("QUARKUS")).unmarshal(ordersFormat)
#end
          .to("bean-validator://camelbee")
          .process(e -> {
            e.getIn().setBody(jsonOrderMapper.jsonToDomainOrders(List.of(e.getIn().getBody(Order[].class))));
          })
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().jaxb("${package}.model.api.xml")
        .process(e -> {
          e.getIn().setBody(xmlOrderMapper.xmlToDomainOrders(e.getIn().getBody(${package}.model.api.xml.Orders.class).getOrder()));
        })
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().protobuf("${package}.model.api.proto.Orders")
        .process(e -> {
          e.getIn().setBody(protoOrderMapper.protoToDomainOrders(
              e.getIn().getBody(${package}.model.api.proto.Orders.class).getOrderList()));
        })
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Orders.class)
          .process(e -> {
            e.getIn().setBody(avroOrderMapper.avroToDomainOrders(
                e.getIn().getBody(${package}.model.api.avro.Orders.class).getOrder()));
          })
#else
          .to("direct:unmarshalCassandraOrders")
#end
          .to("direct:centralCreateOrdersBatch")
#end
#if($interfaceOperations.contains("REO"))
        .when(e -> isEventType(e, "replaceOrder"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
          .process(e -> {
      var entity = e.getIn().getBody(OrderEventCassandra.class);
      e.getIn().setBody(entity.getPayload());
    })
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
          .process(e -> {
            var order = e.getIn().getBody(Order.class);

            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId());
            headers.put("salesChannel", order.getSalesChannel());
          })
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().jaxb("${package}.model.api.xml")
        .process(e -> {
          var order = e.getIn().getBody(${package}.model.api.xml.Order.class);

            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId());
            headers.put("salesChannel", order.getSalesChannel());
          })
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
          .process(e -> {
            var order = e.getIn().getBody(${package}.model.api.proto.Order.class);

            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId());
            headers.put("salesChannel", order.getSalesChannel());
          })
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Order.class)
          .process(e -> {
            var order = e.getIn().getBody(${package}.model.api.avro.Order.class);

            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId().toString());
            headers.put("salesChannel", order.getSalesChannel().toString());
          })
#else
          .to("direct:unmarshalReplaceUpdateCassandraOrder")
#end
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralReplaceOrder")
#end
#if($interfaceOperations.contains("UPO"))
        .when(e -> isEventType(e, "updateOrder"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
          .process(e -> {
      var entity = e.getIn().getBody(OrderEventCassandra.class);
      e.getIn().setBody(entity.getPayload());
    })
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
        .process(e -> {
          var order = e.getIn().getBody(Order.class);

            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId());
            headers.put("salesChannel", order.getSalesChannel());
          })
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().jaxb("${package}.model.api.xml")
        .process(e -> {
          var order = e.getIn().getBody(${package}.model.api.xml.Order.class);

            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId());
            headers.put("salesChannel", order.getSalesChannel());
          })
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
          .process(e -> {
            var order = e.getIn().getBody(${package}.model.api.proto.Order.class);

            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId());
            headers.put("salesChannel", order.getSalesChannel());
          })
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Order.class)
          .process(e -> {
            var order = e.getIn().getBody(${package}.model.api.avro.Order.class);

            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId().toString());
            headers.put("salesChannel", order.getSalesChannel().toString());
          })
#else
          .to("direct:unmarshalReplaceUpdateCassandraOrder")
#end
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralUpdateOrder")
#end
#if($interfaceOperations.contains("DEO"))
        .when(e -> isEventType(e, "deleteOrder"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
          .process(e -> {
      var entity = e.getIn().getBody(OrderEventCassandra.class);
      e.getIn().setBody(entity.getPayload());
    })
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
          .process(e -> {
            var order = e.getIn().getBody(Order.class);
            order.setItems(null);

            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId());
            headers.put("salesChannel", order.getSalesChannel());

            e.getIn().setBody(${package}.model.domain.Order.builder()
                .id(order.getId())
                .salesChannel(order.getSalesChannel())
                .build());
          })
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().jaxb("${package}.model.api.xml")
        .process(e -> {
          var order = e.getIn().getBody(${package}.model.api.xml.Order.class);

            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId());
            headers.put("salesChannel", order.getSalesChannel());

            e.getIn().setBody(${package}.model.domain.Order.builder()
                .id(order.getId())
                .salesChannel(order.getSalesChannel())
                .build());

          })
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
          .process(e -> {
            var order = e.getIn().getBody(${package}.model.api.proto.Order.class);
            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId());
            headers.put("salesChannel", order.getSalesChannel());

            e.getIn().setBody(${package}.model.domain.Order.builder()
                .id(order.getId())
                .salesChannel(order.getSalesChannel())
                .build());
          })
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Order.class)
          .process(e -> {
            var order = e.getIn().getBody(${package}.model.api.avro.Order.class);
            order.setItems(null);
            var headers = e.getIn().getHeaders();
            headers.put("id", order.getId().toString());
            headers.put("salesChannel", order.getSalesChannel().toString());

            e.getIn().setBody(${package}.model.domain.Order.builder()
                .id(order.getId().toString())
                .salesChannel(order.getSalesChannel().toString())
                .build());
          })
#else
          .to("direct:unmarshalDeleteCassandraOrder")
#end
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralDeleteOrder")
#end
        .otherwise()
          .throwException(new RuntimeException("unknown event type"))
        .end()
        .process(e -> {
          OrderEventCassandra orderEventCassandra = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, OrderEventCassandra.class);
          orderEventCassandra.setStatus("SUCCESS");
          e.getIn().setBody(orderEventCassandra);
        })
        .endDoTry()
        .doCatch(Exception.class)
        .process(e -> {
          Exception cause = e.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
          OrderEventCassandra orderEventCassandra = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, OrderEventCassandra.class);
          orderEventCassandra.setStatus("ERROR");
          orderEventCassandra.setError(cause.getLocalizedMessage().replaceAll("\\r|\\n", ""));
          e.getIn().setBody(orderEventCassandra);
        })
        .end()
        .process(e -> {
            OrderEventCassandra event = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, OrderEventCassandra.class);
            OrderEventCassandra current = e.getIn().getBody(OrderEventCassandra.class);
            if (current != null) {
                event.setStatus(current.getStatus());
                event.setError(current.getError());
            }
            java.util.UUID id = event.getId() != null ? java.util.UUID.fromString(event.getId()) : java.util.UUID.randomUUID();
            e.setProperty("cassandra_event_id", id);
            e.getIn().setBody(java.util.Arrays.asList(id));
        })
        .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
            + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
            + "?cql=DELETE FROM camelbee_order_events WHERE id=?")
        .process(e -> {
            OrderEventCassandra event = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, OrderEventCassandra.class);
            java.util.UUID id = e.getProperty("cassandra_event_id", java.util.UUID.class);
            e.getIn().setBody(java.util.Arrays.asList(
                id, event.getEventType(), event.getStatus(), event.getContentType(), event.getError(), event.getTransactionId()));
        })
        .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
            + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
            + "?cql=INSERT INTO camelbee_order_event_results"
            + " (id,eventtype,status,contenttype,error,transactionid,processedat)"
            + " VALUES (?,?,?,?,?,?,toTimestamp(now()))");


#if($totalFormats >= 2)
#if($interfaceOperations.contains("CRO"))
    from("direct:unmarshalCreateCassandraOrder")
        .errorHandler(noErrorHandler())
        // unmarshal request regarding the Content-Type
        .choice()
#if($interfaceDetails.contains("JSON"))
        .when(e -> isContentType(e, "json"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
        .endChoice()
#end
#if($interfaceDetails.contains("XML"))
        .when(e -> isContentType(e, "xml"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().jaxb("${package}.model.api.xml")
        .endChoice()
#end
#if($interfaceDetails.contains("PROTO"))
        .when(e -> isContentType(e, "proto"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
        .endChoice()
#end
#if($interfaceDetails.contains("AVRO"))
        .when(e -> isContentType(e, "avro"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Order.class)
        .endChoice()
#end
        .otherwise()
        .throwException(new RuntimeException("Unknown contentType"));
#end

#if($interfaceOperations.contains("REO") || $interfaceOperations.contains("UPO"))
    from("direct:unmarshalReplaceUpdateCassandraOrder")
        .errorHandler(noErrorHandler())
        // unmarshal request regarding the Content-Type
        .choice()
#if($interfaceDetails.contains("JSON"))
        .when(e -> isContentType(e, "json"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
        .process(e -> {
          var order = e.getIn().getBody(Order.class);

          var headers = e.getIn().getHeaders();
          headers.put("id", order.getId());
          headers.put("salesChannel", order.getSalesChannel());
        })
        .endChoice()
#end
#if($interfaceDetails.contains("XML"))
        .when(e -> isContentType(e, "xml"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().jaxb("${package}.model.api.xml")
        .process(e -> {
          var order = e.getIn().getBody(${package}.model.api.xml.Order.class);

          var headers = e.getIn().getHeaders();
          headers.put("id", order.getId());
          headers.put("salesChannel", order.getSalesChannel());
        })
        .endChoice()
#end
#if($interfaceDetails.contains("PROTO"))
        .when(e -> isContentType(e, "proto"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
        .process(e -> {
          var order = e.getIn().getBody(${package}.model.api.proto.Order.class);

          var headers = e.getIn().getHeaders();
          headers.put("id", order.getId());
          headers.put("salesChannel", order.getSalesChannel());
        })
        .endChoice()
#end
#if($interfaceDetails.contains("AVRO"))
        .when(e -> isContentType(e, "avro"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Order.class)
        .process(e -> {
          var order = e.getIn().getBody(${package}.model.api.avro.Order.class);

          var headers = e.getIn().getHeaders();
          headers.put("id", order.getId().toString());
          headers.put("salesChannel", order.getSalesChannel().toString());
        })
        .endChoice()
#end
        .otherwise()
        .throwException(new RuntimeException("Unknown contentType"));
#end

#if($interfaceOperations.contains("DEO"))
    from("direct:unmarshalDeleteCassandraOrder")
        .errorHandler(noErrorHandler())
        // unmarshal request regarding the Content-Type
        .choice()
#if($interfaceDetails.contains("JSON"))
        .when(e -> isContentType(e, "json"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
        .process(e -> {
          var order = e.getIn().getBody(Order.class);
          order.setItems(null);

          var headers = e.getIn().getHeaders();
          headers.put("id", order.getId());
          headers.put("salesChannel", order.getSalesChannel());

          e.getIn().setBody(${package}.model.domain.Order.builder()
              .id(order.getId())
              .salesChannel(order.getSalesChannel())
              .build());
        })
        .endChoice()
#end
#if($interfaceDetails.contains("XML"))
        .when(e -> isContentType(e, "xml"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().jaxb("${package}.model.api.xml")
        .process(e -> {
          var order = e.getIn().getBody(${package}.model.api.xml.Order.class);

          var headers = e.getIn().getHeaders();
          headers.put("id", order.getId());
          headers.put("salesChannel", order.getSalesChannel());

          e.getIn().setBody(${package}.model.domain.Order.builder()
              .id(order.getId())
              .salesChannel(order.getSalesChannel())
              .build());

        })
        .endChoice()
#end
#if($interfaceDetails.contains("PROTO"))
        .when(e -> isContentType(e, "proto"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
        .process(e -> {
          var order = e.getIn().getBody(${package}.model.api.proto.Order.class);
          var headers = e.getIn().getHeaders();
          headers.put("id", order.getId());
          headers.put("salesChannel", order.getSalesChannel());

          e.getIn().setBody(${package}.model.domain.Order.builder()
              .id(order.getId())
              .salesChannel(order.getSalesChannel())
              .build());
        })
        .endChoice()
#end
#if($interfaceDetails.contains("AVRO"))
        .when(e -> isContentType(e, "avro"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Order.class)
        .process(e -> {
          var order = e.getIn().getBody(${package}.model.api.avro.Order.class);
          order.setItems(null);
          var headers = e.getIn().getHeaders();
          headers.put("id", order.getId().toString());
          headers.put("salesChannel", order.getSalesChannel().toString());

          e.getIn().setBody(${package}.model.domain.Order.builder()
              .id(order.getId().toString())
              .salesChannel(order.getSalesChannel().toString())
              .build());
        })
        .endChoice()
#end
        .otherwise()
        .throwException(new RuntimeException("Unknown contentType"));
#end

#if($interfaceOperations.contains("CRB"))
    from("direct:unmarshalCassandraOrders")
        .errorHandler(noErrorHandler())
        // unmarshal request regarding the contentType
        .choice()
#if($interfaceDetails.contains("JSON"))
        .when(e -> isContentType(e, "json"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order[].class)#elseif( $framework.equals("QUARKUS")).unmarshal(ordersFormat)
#end
        .to("bean-validator://camelbee")
        .process(e -> {
          e.getIn().setBody(jsonOrderMapper.jsonToDomainOrders(List.of(e.getIn().getBody(Order[].class))));
        })
        .endChoice()
#end
#if($interfaceDetails.contains("XML"))
        .when(e -> isContentType(e, "xml"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().jaxb("${package}.model.api.xml")
        .process(e -> {
          e.getIn().setBody(xmlOrderMapper.xmlToDomainOrders(e.getIn().getBody(${package}.model.api.xml.Orders.class).getOrder()));
        })
        .endChoice()
#end
#if($interfaceDetails.contains("PROTO"))
        .when(e -> isContentType(e, "proto"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().protobuf("${package}.model.api.proto.Orders")
        .process(e -> {
          e.getIn().setBody(protoOrderMapper.protoToDomainOrders(
              e.getIn().getBody(${package}.model.api.proto.Orders.class).getOrderList()));
        })
        .endChoice()
#end
#if($interfaceDetails.contains("AVRO"))
        .when(e -> isContentType(e, "avro"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventCassandra.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Orders.class)
        .process(e -> {
          e.getIn().setBody(avroOrderMapper.avroToDomainOrders(
              e.getIn().getBody(${package}.model.api.avro.Orders.class).getOrder()));
        })
        .endChoice()
#end
        .otherwise()
        .throwException(new RuntimeException("Unknown contentType"));
#end
#end

  }
}
