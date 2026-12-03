#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "MOCK")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.mock;

import static org.apache.camel.Exchange.CONTENT_TYPE;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import ${package}.exception.DataNotFoundException;
#if($backendOperations.contains("CRO") || $backendOperations.contains("LSO") || $backendOperations.contains("GEO") || $backendOperations.contains("REO") || $backendOperations.contains("UPO"))
import ${package}.model.domain.Order;
#end
#if($backendOperations.contains("LSO") || $backendOperations.contains("GEO"))
import ${package}.model.domain.OrderItem;
import ${package}.model.domain.Order.StatusEnum;
#end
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
import lombok.SneakyThrows;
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
public class MockProducerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

#if($backendOperations.contains("CRO"))
    // CPD-OFF
    from("direct:createOrderMock").routeId("createOrderMockRoute")
        .process(e -> {

          Order order = e.getProperty(Constants.ORIGINAL_BODY, Order.class);
          order.setId("1");
          order.setOrderDate(LocalDate.now());
          order.setLastUpdateTimestamp(OffsetDateTime.now());

          AtomicInteger counter = new AtomicInteger(1);
          order.getItems().forEach(o -> o.setId(String.valueOf(counter.getAndIncrement())));

          e.getIn().setBody(order);

        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("UPO"))
    from("direct:updateOrderMock").routeId("updateOrderMockRoute")
        .process(e -> {
          Order order = e.getProperty(Constants.ORIGINAL_BODY, Order.class);
          order.setLastUpdateTimestamp(OffsetDateTime.now());

          e.getIn().setBody(order);
        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("REO"))
    from("direct:replaceOrderMock").routeId("replaceOrderMockRoute")
        .process(e -> {
          Order order = e.getProperty(Constants.ORIGINAL_BODY, Order.class);
          e.getIn().setBody(order);
        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("LSO"))
    from("direct:listOrdersMock").routeId("listOrdersMockRoute")
        .process(e -> {

          e.getIn().setHeader("totalPages","3");  // Fill indexes 1-3
          e.getIn().setHeader("totalOrders", "12");
          e.getIn().setHeader("currentPage",e.getIn().getHeader("page"));

          var salesChannel = e.getIn().getHeader("salesChannel", String.class);
          int page = e.getIn().getHeader("page", Integer.class);

          if("ONLINE".equals(salesChannel))
          {
            e.getIn().setBody(generateListOrdersResponse(page,salesChannel));
          }else
          {
            e.getIn().setBody(List.of());
          }

        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("GEO"))
    from("direct:getOrderMock").routeId("getOrderMockRoute")
        .process(e -> {

          var id = e.getIn().getHeader("id", String.class);
          var salesChannel = e.getIn().getHeader("salesChannel", String.class);

          if("1".equals(id) && "ONLINE".equals(salesChannel))
          {
            e.getIn().setBody(generateOrder(id, StatusEnum.PENDING, salesChannel, 5, true, "10",
                "Product10", 1, LocalDate.now(), OffsetDateTime.now()));
          }
          else{

            throw new DataNotFoundException();
          }

        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("DEO"))
    from("direct:deleteOrderMock").routeId("deleteOrderMockRoute")
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end
  }

#if($backendOperations.contains("GEO") || $backendOperations.contains("LSO"))
  /**
   * Creates an order with specified parameters.
   */
  @SneakyThrows
  protected static Order generateOrder(String id, StatusEnum status, String salesChannel,
      int numberOfItems, boolean withOrderItemId,
      String productId, String productName, int productNameRepeat,
      LocalDate orderDate, OffsetDateTime lastUpdateTimestamp) {

    // Generate the list of order items
    List<OrderItem> items = generateOrderItems(
        (id == null || id.isEmpty()) ? 0 : Integer.parseInt(id),
        withOrderItemId, numberOfItems, productId, productName, productNameRepeat);

    return Order.builder()
        .id(id)
        .salesChannel(salesChannel)
        .status(status)
        .orderDate(orderDate)
        .lastUpdateTimestamp(lastUpdateTimestamp)
        .items(items)
        .build();
  }

  protected static List<OrderItem> generateOrderItems(int orderId, boolean withId, int numberOfItems,
      String productId, String productName, int productNameRepeat) {
    if (numberOfItems == 0) {
      return null;
    }
    List<OrderItem> items = new ArrayList<>();
    for (int i = 0; i < numberOfItems; i++) {
      // Calculate idSuffix and pad with leading "0" if less than 2 characters
      String idSuffix = String.format("%02d", (orderId - 1) * 5 + i + 1);

      items.add(OrderItem.builder()
          .id(withId ? idSuffix : "")
          .productId(productId + idSuffix)
          .productName((productName + idSuffix).repeat(productNameRepeat))
          .quantity(1 + i)
          .price(new BigDecimal(String.valueOf(10.2 + (i * 5.1))).setScale(1, RoundingMode.HALF_UP))
          .build());
    }
    return items;
  }
#end

#if($backendOperations.contains("LSO"))
  /**
   * Generates test data for list orders responses.
   *
   * @param page The page number for the response
   * @return A list of request-response scenarios
   */
  public static List<Order> generateListOrdersResponse(int page, String salesChannel) {

    // Number of orders to generate based on page
    int numberOfOrders = switch (page) {
      case 1, 2 -> 5;
      case 3 -> 2;
      default -> 0;
    };

    List<Order> ordersList = new ArrayList<>();

    // Only create OrdersFile if we have orders to generate
    if (numberOfOrders > 0) {
      // Generate the specified number of orders
      for (int i = 0; i < numberOfOrders; i++) {
        ordersList.add(
            generateOrder("" + ((page - 1) * 5 + i + 1), StatusEnum.PENDING, salesChannel, 5, true, "10",
                "Product10", 1, LocalDate.now(), OffsetDateTime.now()));
      }
    }

    return ordersList;
  }
#end
}
