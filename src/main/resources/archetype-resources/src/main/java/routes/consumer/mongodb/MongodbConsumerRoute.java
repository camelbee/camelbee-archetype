#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "MONGODB")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
#set($totalFormats = 0)
#if($interfaceDetails.contains("JSON")) #set($totalFormats = $totalFormats + 1) #end
#if($interfaceDetails.contains("XML"))  #set($totalFormats = $totalFormats + 1) #end
#if($interfaceDetails.contains("AVRO")) #set($totalFormats = $totalFormats + 1) #end
#if($interfaceDetails.contains("PROTO")) #set($totalFormats = $totalFormats + 1) #end
package ${package}.routes.consumer.mongodb;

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
import ${package}.model.api.mongodb.OrderEventMongodb;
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
 * MongoDB Listener Route.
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
public class MongodbConsumerRoute extends RouteBuilder {


  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final GenericExceptionHandler genericExceptionHandler;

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
    OrderEventMongodb entity = exchange.getIn().getBody(OrderEventMongodb.class);
    return entity != null && eventType.equals(entity.getEventType());
  }

#if($totalFormats >= 2)
  /**
   * Helper method to check content type.
   */
  private boolean isContentType(Exchange exchange, String contentType) {
    OrderEventMongodb entity = exchange.getIn().getBody(OrderEventMongodb.class);
    return entity != null && contentType.equals(entity.getContentType());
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
    from("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}"
        + "&collection={{${serviceName.toLowerCase()}.mongodb.events-collection}}"
        + "&persistentTailTracking=true&persistentId=mongodbConsumerTracker"
        + "&tailTrackDb={{${serviceName.toLowerCase()}.mongodb.database}}"
        + "&tailTrackCollection=camel_tail_tracking")
        .routeId("mongodbConsumerRoute")
        .process(e -> {
            // Tailable cursor delivers a Document from the capped collection
            org.bson.Document doc = e.getIn().getBody(org.bson.Document.class);
            if (doc == null) {
                e.getIn().setBody(null);
                return;
            }
            Object idObj = doc.get("_id");
            OrderEventMongodb event = OrderEventMongodb.builder()
                .id(idObj != null ? idObj.toString() : null)
                .eventType(doc.getString("eventType"))
                .contentType(doc.getString("contentType"))
                .payload(doc.get("payload") instanceof byte[] ? (byte[]) doc.get("payload") :
                         doc.get("payload") instanceof org.bson.types.Binary ? ((org.bson.types.Binary) doc.get("payload")).getData() :
                         doc.get("payload") instanceof String ? ((String) doc.get("payload")).getBytes(java.nio.charset.StandardCharsets.UTF_8) : null)
                .transactionId(doc.getString("transactionId"))
                .build();
            e.getIn().setBody(event);
        })
        .filter(body().isNotNull())
        .to("direct:singleMongodbOrderEventHandler");

    from("direct:singleMongodbOrderEventHandler").routeId("singleMongodbOrderEventHandlerRoute")
        .setProperty(ORIGINAL_SPLIT_ITEM_BODY, body())
        .process(e -> {
          // since we are polling a mongodb collection, transactionId is coming from the document itself
          var orderEvent = e.getIn().getBody(OrderEventMongodb.class);
          e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
        })
        .doTry()
        .choice()
#if($interfaceOperations.contains("CRO"))
        .when(e -> isEventType(e, "createOrder"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
          .process(e -> {
      var entity = e.getIn().getBody(OrderEventMongodb.class);
      e.getIn().setBody(entity.getPayload());
    })
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventMongodb.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().jaxb("${package}.model.api.xml")
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventMongodb.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventMongodb.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Order.class)
#else
          .to("direct:unmarshalCreateMongodbOrder")
#end
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder")
#end
#if($interfaceOperations.contains("CRB"))
        .when(e -> isEventType(e, "createOrdersBatch"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
          .process(e -> {
      var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().jaxb("${package}.model.api.xml")
        .process(e -> {
          e.getIn().setBody(xmlOrderMapper.xmlToDomainOrders(e.getIn().getBody(${package}.model.api.xml.Orders.class).getOrder()));
        })
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventMongodb.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().protobuf("${package}.model.api.proto.Orders")
        .process(e -> {
          e.getIn().setBody(protoOrderMapper.protoToDomainOrders(
              e.getIn().getBody(${package}.model.api.proto.Orders.class).getOrderList()));
        })
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventMongodb.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Orders.class)
          .process(e -> {
            e.getIn().setBody(avroOrderMapper.avroToDomainOrders(
                e.getIn().getBody(${package}.model.api.avro.Orders.class).getOrder()));
          })
#else
          .to("direct:unmarshalMongodbOrders")
#end
          .to("direct:centralCreateOrdersBatch")
#end
#if($interfaceOperations.contains("REO"))
        .when(e -> isEventType(e, "replaceOrder"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
          .process(e -> {
      var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          .to("direct:unmarshalReplaceUpdateMongodbOrder")
#end
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralReplaceOrder")
#end
#if($interfaceOperations.contains("UPO"))
        .when(e -> isEventType(e, "updateOrder"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
          .process(e -> {
      var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          .to("direct:unmarshalReplaceUpdateMongodbOrder")
#end
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralUpdateOrder")
#end
#if($interfaceOperations.contains("DEO"))
        .when(e -> isEventType(e, "deleteOrder"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
          .process(e -> {
      var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          .to("direct:unmarshalDeleteMongodbOrder")
#end
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralDeleteOrder")
#end
        .otherwise()
          .throwException(new RuntimeException("unknown event type"))
        .end()
        .process(e -> {
          OrderEventMongodb orderEventMongodb = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, OrderEventMongodb.class);
          orderEventMongodb.setStatus("SUCCESS");
          e.getIn().setBody(orderEventMongodb);
        })
        .endDoTry()
        .doCatch(Exception.class)
        .process(e -> {
          Exception cause = e.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
          OrderEventMongodb orderEventMongodb = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, OrderEventMongodb.class);
          orderEventMongodb.setStatus("ERROR");
          orderEventMongodb.setError(cause.getLocalizedMessage().replaceAll("\\r|\\n", ""));
          e.getIn().setBody(orderEventMongodb);
        })
        .end()
        .process(e -> {
          OrderEventMongodb event = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, OrderEventMongodb.class);
          org.bson.Document resultDoc = new org.bson.Document()
              .append("eventType", event.getEventType())
              .append("status", event.getStatus())
              .append("contentType", event.getContentType())
              .append("error", event.getError())
              .append("transactionId", event.getTransactionId())
              .append("processedAt", new java.util.Date());
          e.getIn().setBody(resultDoc);
        })
        .to("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}"
            + "&collection={{${serviceName.toLowerCase()}.mongodb.results-collection}}"
            + "&operation=insert");


#if($totalFormats >= 2)
#if($interfaceOperations.contains("CRO"))
    from("direct:unmarshalCreateMongodbOrder")
        .errorHandler(noErrorHandler())
        // unmarshal request regarding the Content-Type
        .choice()
#if($interfaceDetails.contains("JSON"))
        .when(e -> isContentType(e, "json"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventMongodb.class);
          e.getIn().setBody(entity.getPayload());
        })
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
        .endChoice()
#end
#if($interfaceDetails.contains("XML"))
        .when(e -> isContentType(e, "xml"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventMongodb.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().jaxb("${package}.model.api.xml")
        .endChoice()
#end
#if($interfaceDetails.contains("PROTO"))
        .when(e -> isContentType(e, "proto"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventMongodb.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
        .endChoice()
#end
#if($interfaceDetails.contains("AVRO"))
        .when(e -> isContentType(e, "avro"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
    from("direct:unmarshalReplaceUpdateMongodbOrder")
        .errorHandler(noErrorHandler())
        // unmarshal request regarding the Content-Type
        .choice()
#if($interfaceDetails.contains("JSON"))
        .when(e -> isContentType(e, "json"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
    from("direct:unmarshalDeleteMongodbOrder")
        .errorHandler(noErrorHandler())
        // unmarshal request regarding the Content-Type
        .choice()
#if($interfaceDetails.contains("JSON"))
        .when(e -> isContentType(e, "json"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
    from("direct:unmarshalMongodbOrders")
        .errorHandler(noErrorHandler())
        // unmarshal request regarding the contentType
        .choice()
#if($interfaceDetails.contains("JSON"))
        .when(e -> isContentType(e, "json"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
          var entity = e.getIn().getBody(OrderEventMongodb.class);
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
