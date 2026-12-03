#parse("/__interface_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($interface = "AWSDYNAMODB")
#set($interfaceDetails = "#getInterfaceDetails($interface)")
#set($interfaceOperations = "#getInterfaceOperations($interface)")
#set($totalFormats = 0)
#if($interfaceDetails.contains("JSON")) #set($totalFormats = $totalFormats + 1) #end
#if($interfaceDetails.contains("XML"))  #set($totalFormats = $totalFormats + 1) #end
#if($interfaceDetails.contains("AVRO")) #set($totalFormats = $totalFormats + 1) #end
#if($interfaceDetails.contains("PROTO")) #set($totalFormats = $totalFormats + 1) #end
package ${package}.routes.consumer.awsdynamodb;

import static ${package}.constants.Constants.ORIGINAL_SPLIT_ITEM_BODY;

import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ScanResponse;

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
import ${package}.model.api.awsdynamodb.OrderEventAwsDynamoDb;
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
 * DynamoDB Listener Route.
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
public class AwsDynamoDbConsumerRoute extends RouteBuilder {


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
    OrderEventAwsDynamoDb entity = exchange.getIn().getBody(OrderEventAwsDynamoDb.class);
    return entity != null && eventType.equals(entity.getEventType());
  }

#if($totalFormats >= 2)
  /**
   * Helper method to check content type.
   */
  private boolean isContentType(Exchange exchange, String contentType) {
    OrderEventAwsDynamoDb entity = exchange.getIn().getBody(OrderEventAwsDynamoDb.class);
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
    from("timer:dynamodbOrderEventsPoller?period={{${serviceName.toLowerCase()}.awsdynamodb.poll.period:1000}}")
        .routeId("awsDynamoDbConsumerRoute")
        .to("aws2-ddb:{{${serviceName.toLowerCase()}.awsdynamodb.order-events-table}}?operation=Scan")
        .process(e -> {
            // DynamoDB Scan returns items in header Ddb2Constants.ITEMS (as List<Map<String,AttributeValue>>)
            // But in some Camel versions it's in the body
            Object bodyObj = e.getIn().getBody();
            List<java.util.Map<String, AttributeValue>> items = null;
            if (bodyObj instanceof ScanResponse) {
                items = ((ScanResponse) bodyObj).items();
            } else {
                items = e.getIn().getHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.ITEMS, List.class);
            }
            if (items == null) { e.getIn().setBody(java.util.Collections.emptyList()); return; }
            List<OrderEventAwsDynamoDb> events = items.stream()
                .filter(item -> "READY".equals(item.containsKey("status") ? item.get("status").s() : null))
                .map(item -> {
                    AttributeValue payloadAttr = item.get("payload");
                    byte[] payloadBytes = null;
                    if (payloadAttr != null && payloadAttr.b() != null) {
                        payloadBytes = payloadAttr.b().asByteArray();
                    } else if (payloadAttr != null && payloadAttr.s() != null) {
                        payloadBytes = payloadAttr.s().getBytes(java.nio.charset.StandardCharsets.UTF_8);
                    }
                    return OrderEventAwsDynamoDb.builder()
                        .id(item.containsKey("id") ? item.get("id").s() : null)
                        .eventType(item.containsKey("eventType") ? item.get("eventType").s() : null)
                        .status(item.containsKey("status") ? item.get("status").s() : null)
                        .contentType(item.containsKey("contentType") ? item.get("contentType").s() : null)
                        .payload(payloadBytes)
                        .transactionId(item.containsKey("transactionId") ? item.get("transactionId").s() : null)
                        .build();
                })
                .collect(java.util.stream.Collectors.toList());
            e.getIn().setBody(events);
        })
        .filter(e -> !((List<?>)e.getIn().getBody()).isEmpty())
        .split(body())
        .to("direct:singleAwsDynamoDbOrderEventHandler");

    from("direct:singleAwsDynamoDbOrderEventHandler").routeId("singleAwsDynamoDbOrderEventHandlerRoute")
        .setProperty(ORIGINAL_SPLIT_ITEM_BODY, body())
        .process(e -> {
          // Mark event as IN_PROGRESS immediately to prevent re-pickup by concurrent timer ticks
          OrderEventAwsDynamoDb orderEvent = e.getIn().getBody(OrderEventAwsDynamoDb.class);
          java.util.Map<String, AttributeValue> key = new java.util.HashMap<>();
          key.put("id", AttributeValue.builder().s(orderEvent.getId()).build());
          java.util.Map<String, software.amazon.awssdk.services.dynamodb.model.AttributeValueUpdate> updates = new java.util.HashMap<>();
          updates.put("status", software.amazon.awssdk.services.dynamodb.model.AttributeValueUpdate.builder()
              .value(AttributeValue.builder().s("IN_PROGRESS").build())
              .action(software.amazon.awssdk.services.dynamodb.model.AttributeAction.PUT)
              .build());
          e.getIn().setHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.KEY, key);
          e.getIn().setHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.UPDATE_VALUES, updates);
          e.getIn().setBody(null);
        })
        .to("aws2-ddb:{{${serviceName.toLowerCase()}.awsdynamodb.order-events-table}}?operation=UpdateItem")
        .process(e -> {
          // Restore event body and set transactionId header
          OrderEventAwsDynamoDb orderEvent = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, OrderEventAwsDynamoDb.class);
          e.getIn().setBody(orderEvent);
          e.getIn().setHeader("transactionId", orderEvent.getTransactionId());
        })
        .doTry()
        .choice()
#if($interfaceOperations.contains("CRO"))
        .when(e -> isEventType(e, "createOrder"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
          .process(e -> {
      var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
      e.getIn().setBody(entity.getPayload());
    })
          #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
#elseif(!$interfaceDetails.contains("JSON") && $interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().jaxb("${package}.model.api.xml")
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Order.class)
#else
          .to("direct:unmarshalCreateDynamodbOrder")
#end
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralCreateOrder")
#end
#if($interfaceOperations.contains("CRB"))
        .when(e -> isEventType(e, "createOrdersBatch"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
          .process(e -> {
      var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().jaxb("${package}.model.api.xml")
        .process(e -> {
          e.getIn().setBody(xmlOrderMapper.xmlToDomainOrders(e.getIn().getBody(${package}.model.api.xml.Orders.class).getOrder()));
        })
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && $interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().protobuf("${package}.model.api.proto.Orders")
        .process(e -> {
          e.getIn().setBody(protoOrderMapper.protoToDomainOrders(
              e.getIn().getBody(${package}.model.api.proto.Orders.class).getOrderList()));
        })
#elseif(!$interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && $interfaceDetails.contains("AVRO"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().avro(AvroLibrary.ApacheAvro, ${package}.model.api.avro.Orders.class)
          .process(e -> {
            e.getIn().setBody(avroOrderMapper.avroToDomainOrders(
                e.getIn().getBody(${package}.model.api.avro.Orders.class).getOrder()));
          })
#else
          .to("direct:unmarshalDynamodbOrders")
#end
          .to("direct:centralCreateOrdersBatch")
#end
#if($interfaceOperations.contains("REO"))
        .when(e -> isEventType(e, "replaceOrder"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
          .process(e -> {
      var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          .to("direct:unmarshalReplaceUpdateDynamodbOrder")
#end
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralReplaceOrder")
#end
#if($interfaceOperations.contains("UPO"))
        .when(e -> isEventType(e, "updateOrder"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
          .process(e -> {
      var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          .to("direct:unmarshalReplaceUpdateDynamodbOrder")
#end
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralUpdateOrder")
#end
#if($interfaceOperations.contains("DEO"))
        .when(e -> isEventType(e, "deleteOrder"))
#if($interfaceDetails.contains("JSON") && !$interfaceDetails.contains("XML") && !$interfaceDetails.contains("PROTO") && !$interfaceDetails.contains("AVRO"))
          .process(e -> {
      var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          .to("direct:unmarshalDeleteDynamodbOrder")
#end
          .convertBodyTo(${package}.model.domain.Order.class)
          .to("direct:centralDeleteOrder")
#end
        .otherwise()
          .throwException(new RuntimeException("unknown event type"))
        .end()
        .process(e -> {
          OrderEventAwsDynamoDb orderEventDynamodb = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, OrderEventAwsDynamoDb.class);
          orderEventDynamodb.setStatus("SUCCESS");
          e.getIn().setBody(orderEventDynamodb);
        })
        .endDoTry()
        .doCatch(Exception.class)
        .process(e -> {
          Exception cause = e.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
          OrderEventAwsDynamoDb orderEventDynamodb = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, OrderEventAwsDynamoDb.class);
          orderEventDynamodb.setStatus("ERROR");
          orderEventDynamodb.setError(cause.getLocalizedMessage().replaceAll("\\r|\\n", ""));
          e.getIn().setBody(orderEventDynamodb);
        })
        .end()
        .process(e -> {
            OrderEventAwsDynamoDb event = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, OrderEventAwsDynamoDb.class);
            // Set up delete key
            java.util.Map<String, AttributeValue> key = new java.util.HashMap<>();
            key.put("id", AttributeValue.builder().s(event.getId()).build());
            e.getIn().setHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.KEY, key);
            e.getIn().setBody(null);
        })
        .to("aws2-ddb:{{${serviceName.toLowerCase()}.awsdynamodb.order-events-table}}?operation=DeleteItem")
        .process(e -> {
            OrderEventAwsDynamoDb event = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, OrderEventAwsDynamoDb.class);
            java.util.Map<String, AttributeValue> item = new java.util.HashMap<>();
            item.put("id", AttributeValue.builder().s(java.util.UUID.randomUUID().toString()).build());
            item.put("sourceId", AttributeValue.builder().s(event.getId() != null ? event.getId() : "").build());
            item.put("eventType", AttributeValue.builder().s(event.getEventType() != null ? event.getEventType() : "").build());
            item.put("status", AttributeValue.builder().s(event.getStatus() != null ? event.getStatus() : "").build());
            item.put("contentType", AttributeValue.builder().s(event.getContentType() != null ? event.getContentType() : "").build());
            if (event.getError() != null) {
                item.put("error", AttributeValue.builder().s(event.getError()).build());
            }
            item.put("transactionId", AttributeValue.builder().s(event.getTransactionId() != null ? event.getTransactionId() : "").build());
            item.put("processedAt", AttributeValue.builder().s(java.time.Instant.now().toString()).build());
            e.getIn().setHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.ITEM, item);
            e.getIn().setBody(null);
        })
        .to("aws2-ddb:{{${serviceName.toLowerCase()}.awsdynamodb.order-event-results-table}}?operation=PutItem");


#if($totalFormats >= 2)
#if($interfaceOperations.contains("CRO"))
    from("direct:unmarshalCreateDynamodbOrder")
        .errorHandler(noErrorHandler())
        // unmarshal request regarding the Content-Type
        .choice()
#if($interfaceDetails.contains("JSON"))
        .when(e -> isContentType(e, "json"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
          e.getIn().setBody(entity.getPayload());
        })
        #if( $framework.equals("SPRINGBOOT")).unmarshal().json(JsonLibrary.Jackson, Order.class)#elseif( $framework.equals("QUARKUS")).unmarshal(orderFormat)
#end
        .endChoice()
#end
#if($interfaceDetails.contains("XML"))
        .when(e -> isContentType(e, "xml"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
          e.getIn().setBody(entity.getPayload());
        })
        .unmarshal().jaxb("${package}.model.api.xml")
        .endChoice()
#end
#if($interfaceDetails.contains("PROTO"))
        .when(e -> isContentType(e, "proto"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
          e.getIn().setBody(entity.getPayload());
        })
        .convertBodyTo(byte[].class)
        .unmarshal().protobuf(${package}.model.api.proto.Order.getDefaultInstance())
        .endChoice()
#end
#if($interfaceDetails.contains("AVRO"))
        .when(e -> isContentType(e, "avro"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
    from("direct:unmarshalReplaceUpdateDynamodbOrder")
        .errorHandler(noErrorHandler())
        // unmarshal request regarding the Content-Type
        .choice()
#if($interfaceDetails.contains("JSON"))
        .when(e -> isContentType(e, "json"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
    from("direct:unmarshalDeleteDynamodbOrder")
        .errorHandler(noErrorHandler())
        // unmarshal request regarding the Content-Type
        .choice()
#if($interfaceDetails.contains("JSON"))
        .when(e -> isContentType(e, "json"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
    from("direct:unmarshalDynamodbOrders")
        .errorHandler(noErrorHandler())
        // unmarshal request regarding the contentType
        .choice()
#if($interfaceDetails.contains("JSON"))
        .when(e -> isContentType(e, "json"))
        .process(e -> {
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
          var entity = e.getIn().getBody(OrderEventAwsDynamoDb.class);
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
