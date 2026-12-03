#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.api;

import static org.junit.jupiter.api.Assertions.*;

import com.google.protobuf.Timestamp;
import com.google.type.Date;

import ${package}.model.domain.Order;
import ${package}.model.domain.Order.StatusEnum;
import ${package}.model.domain.OrderItem;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

/**
 * Unit tests for {@link GrpcOrderMapper} to verify all mapping scenarios work as expected.
 */
class GrpcOrderMapperTest {

  private GrpcOrderMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = Mappers.getMapper(GrpcOrderMapper.class);
  }

  @Nested
  @DisplayName("Single Object Mapping Tests")
  class SingleObjectMappingTests {

    @Test
    @DisplayName("Should convert Grpc Order to Domain Order")
    void testProtoToDomainOrder() {
      // Given
      ${package}.order.grpc.OrderItem grpcItem = ${package}.order.grpc.OrderItem.newBuilder()
          .setId("item1")
          .setProductId("prod1")
          .setProductName("Product 1")
          .setQuantity(10)
          .setPrice(99.99)
          .build();

      Date orderDate = Date.newBuilder()
          .setYear(2025)
          .setMonth(2)
          .setDay(26)
          .build();

      Timestamp lastUpdateTimestamp = Timestamp.newBuilder()
          .setSeconds(1616161616L)
          .setNanos(161000000)
          .build();

      ${package}.order.grpc.Order grpcOrder = ${package}.order.grpc.Order.newBuilder()
          .setId("order1")
          .setSalesChannel("Online")
          .setStatus("COMPLETED")
          .setOrderDate(orderDate)
          .setLastUpdateTimestamp(lastUpdateTimestamp)
          .addItems(grpcItem)
          .build();

      // When
      Order domainOrder = mapper.protoToDomainOrder(grpcOrder);

      // Then
      assertNotNull(domainOrder);
      assertEquals("order1", domainOrder.getId());
      assertEquals("Online", domainOrder.getSalesChannel());
      assertEquals(Order.StatusEnum.COMPLETED, domainOrder.getStatus());
      assertEquals(LocalDate.of(2025, 2, 26), domainOrder.getOrderDate());

      // Compare timestamps by epoch seconds to avoid timezone issues
      Instant expectedInstant = Instant.ofEpochSecond(1616161616L, 161000000);
      assertEquals(expectedInstant.getEpochSecond(),
          domainOrder.getLastUpdateTimestamp().toInstant().getEpochSecond());

      // And item is correctly mapped
      assertNotNull(domainOrder.getItems());
      assertEquals(1, domainOrder.getItems().size());
      OrderItem mappedItem = domainOrder.getItems().get(0);
      assertEquals("item1", mappedItem.getId());
      assertEquals("prod1", mappedItem.getProductId());
      assertEquals("Product 1", mappedItem.getProductName());
      assertEquals(10, mappedItem.getQuantity());
      assertEquals(99.99, mappedItem.getPrice().doubleValue(), 0.001);
    }

    @Test
    @DisplayName("Should convert Domain Order to Grpc Order")
    void testDomainToProtoOrder() {
      // Given
      OrderItem domainItem = new OrderItem();
      domainItem.setId("item1");
      domainItem.setProductId("prod1");
      domainItem.setProductName("Product 1");
      domainItem.setQuantity(10);
      domainItem.setPrice(new BigDecimal(99.99));

      Order domainOrder = new Order();
      domainOrder.setId("order1");
      domainOrder.setSalesChannel("Online");
      domainOrder.setStatus(Order.StatusEnum.COMPLETED);
      domainOrder.setOrderDate(LocalDate.of(2025, 2, 26));

      OffsetDateTime updateTime = OffsetDateTime.ofInstant(
          Instant.ofEpochSecond(1616161616L, 161000000),
          ZoneOffset.UTC
      );
      domainOrder.setLastUpdateTimestamp(updateTime);

      domainOrder.setItems(Collections.singletonList(domainItem));

      // When
      ${package}.order.grpc.Order grpcOrder = mapper.domainToProtoOrder(domainOrder);

      // Then
      assertNotNull(grpcOrder);
      assertEquals("order1", grpcOrder.getId());
      assertEquals("Online", grpcOrder.getSalesChannel());
      assertEquals("COMPLETED", grpcOrder.getStatus());

      // Verify date mapping
      assertEquals(2025, grpcOrder.getOrderDate().getYear());
      assertEquals(2, grpcOrder.getOrderDate().getMonth());
      assertEquals(26, grpcOrder.getOrderDate().getDay());

      // Verify timestamp mapping - compare seconds and nanos
      assertEquals(1616161616L, grpcOrder.getLastUpdateTimestamp().getSeconds());
      assertEquals(161000000, grpcOrder.getLastUpdateTimestamp().getNanos());

      // And item is correctly mapped
      assertNotNull(grpcOrder.getItemsList());
      assertEquals(1, grpcOrder.getItemsList().size());
      ${package}.order.grpc.OrderItem mappedItem = grpcOrder.getItemsList().get(0);
      assertEquals("item1", mappedItem.getId());
      assertEquals("prod1", mappedItem.getProductId());
      assertEquals("Product 1", mappedItem.getProductName());
      assertEquals(10, mappedItem.getQuantity());
      assertEquals(99.99, mappedItem.getPrice(), 0.001);
    }

    @Test
    @DisplayName("Should convert Grpc OrderItem to Domain OrderItem")
    void testProtoToDomainOrderItem() {
      // Given
      ${package}.order.grpc.OrderItem grpcItem = ${package}.order.grpc.OrderItem.newBuilder()
          .setId("item1")
          .setProductId("prod1")
          .setProductName("Product 1")
          .setQuantity(10)
          .setPrice(99.99)
          .build();

      // When
      OrderItem domainItem = mapper.protoToDomainOrderItem(grpcItem);

      // Then
      assertNotNull(domainItem);
      assertEquals("item1", domainItem.getId());
      assertEquals("prod1", domainItem.getProductId());
      assertEquals("Product 1", domainItem.getProductName());
      assertEquals(10, domainItem.getQuantity());
      assertEquals(99.99, domainItem.getPrice().doubleValue(), 0.001);
    }

    @Test
    @DisplayName("Should convert Domain OrderItem to Grpc OrderItem")
    void testDomainToProtoOrderItem() {
      // Given
      OrderItem domainItem = new OrderItem();
      domainItem.setId("item1");
      domainItem.setProductId("prod1");
      domainItem.setProductName("Product 1");
      domainItem.setQuantity(10);
      domainItem.setPrice(new BigDecimal("99.99"));

      // When
      ${package}.order.grpc.OrderItem grpcItem = mapper.domainToProtoOrderItem(domainItem);

      // Then
      assertNotNull(grpcItem);
      assertEquals("item1", grpcItem.getId());
      assertEquals("prod1", grpcItem.getProductId());
      assertEquals("Product 1", grpcItem.getProductName());
      assertEquals(10, grpcItem.getQuantity());
      assertEquals(99.99, grpcItem.getPrice(), 0.001);
    }
  }

  @Nested
  @DisplayName("List Mapping Tests")
  class ListMappingTests {

    @Test
    @DisplayName("Should convert list of Grpc Orders to Domain Orders")
    void testProtoToDomainOrders() {
      // Given
      ${package}.order.grpc.OrderItem grpcItem = ${package}.order.grpc.OrderItem.newBuilder()
          .setId("item1")
          .setProductId("prod1")
          .setProductName("Product 1")
          .setQuantity(10)
          .setPrice(99.99)
          .build();

      Date orderDate = Date.newBuilder()
          .setYear(2025)
          .setMonth(2)
          .setDay(26)
          .build();

      Timestamp lastUpdateTimestamp = Timestamp.newBuilder()
          .setSeconds(1616161616L)
          .setNanos(161000000)
          .build();

      ${package}.order.grpc.Order grpcOrder = ${package}.order.grpc.Order.newBuilder()
          .setId("order1")
          .setSalesChannel("Online")
          .setStatus("COMPLETED")
          .setOrderDate(orderDate)
          .setLastUpdateTimestamp(lastUpdateTimestamp)
          .addItems(grpcItem)
          .build();

      List<${package}.order.grpc.Order> grpcOrders = Arrays.asList(grpcOrder, grpcOrder);

      // When
      List<Order> domainOrders = mapper.protoToDomainOrders(grpcOrders);

      // Then
      assertNotNull(domainOrders);
      assertEquals(2, domainOrders.size());

      Order firstOrder = domainOrders.get(0);
      assertEquals("order1", firstOrder.getId());
      assertEquals(Order.StatusEnum.COMPLETED, firstOrder.getStatus());
    }

    @Test
    @DisplayName("Should convert list of Domain Orders to Grpc Orders")
    void testDomainToProtoOrders() {
      // Given
      OrderItem domainItem = new OrderItem();
      domainItem.setId("item1");
      domainItem.setProductId("prod1");
      domainItem.setProductName("Product 1");
      domainItem.setQuantity(10);
      domainItem.setPrice(new BigDecimal("99.99"));

      Order domainOrder = new Order();
      domainOrder.setId("order1");
      domainOrder.setSalesChannel("Online");
      domainOrder.setStatus(StatusEnum.COMPLETED);
      domainOrder.setOrderDate(LocalDate.of(2025, 2, 26));

      OffsetDateTime updateTime = OffsetDateTime.ofInstant(
          Instant.ofEpochSecond(1616161616L, 161000000),
          ZoneOffset.UTC
      );
      domainOrder.setLastUpdateTimestamp(updateTime);

      domainOrder.setItems(Collections.singletonList(domainItem));

      List<Order> domainOrders = Arrays.asList(domainOrder, domainOrder);

      // When
      List<${package}.order.grpc.Order> grpcOrders = mapper.domainToProtoOrders(domainOrders);

      // Then
      assertNotNull(grpcOrders);
      assertEquals(2, grpcOrders.size());

      ${package}.order.grpc.Order firstOrder = grpcOrders.get(0);
      assertEquals("order1", firstOrder.getId());
      assertEquals("COMPLETED", firstOrder.getStatus());
    }

    @Test
    @DisplayName("Should convert list of Grpc OrderItems to Domain OrderItems")
    void testProtoToDomainOrderItems() {
      // Given
      ${package}.order.grpc.OrderItem grpcItem1 = ${package}.order.grpc.OrderItem.newBuilder()
          .setId("item1")
          .setProductId("prod1")
          .setProductName("Product 1")
          .setQuantity(10)
          .setPrice(99.99)
          .build();

      ${package}.order.grpc.OrderItem grpcItem2 = ${package}.order.grpc.OrderItem.newBuilder()
          .setId("item2")
          .setProductId("prod2")
          .setProductName("Product 2")
          .setQuantity(5)
          .setPrice(49.99)
          .build();

      List<${package}.order.grpc.OrderItem> grpcItems = Arrays.asList(grpcItem1, grpcItem2);

      // When
      List<OrderItem> domainItems = mapper.protoToDomainOrderItems(grpcItems);

      // Then
      assertNotNull(domainItems);
      assertEquals(2, domainItems.size());
      assertEquals("item1", domainItems.get(0).getId());
      assertEquals("item2", domainItems.get(1).getId());
    }

    @Test
    @DisplayName("Should convert list of Domain OrderItems to Grpc OrderItems")
    void testDomainToProtoOrderItems() {
      // Given
      OrderItem domainItem1 = new OrderItem();
      domainItem1.setId("item1");
      domainItem1.setProductId("prod1");
      domainItem1.setProductName("Product 1");
      domainItem1.setQuantity(10);
      domainItem1.setPrice(new BigDecimal("99.99"));

      OrderItem domainItem2 = new OrderItem();
      domainItem2.setId("item2");
      domainItem2.setProductId("prod2");
      domainItem2.setProductName("Product 2");
      domainItem2.setQuantity(5);
      domainItem2.setPrice(new BigDecimal("49.99"));

      List<OrderItem> domainItems = Arrays.asList(domainItem1, domainItem2);

      // When
      List<${package}.order.grpc.OrderItem> grpcItems = mapper.domainToProtoOrderItems(domainItems);

      // Then
      assertNotNull(grpcItems);
      assertEquals(2, grpcItems.size());
      assertEquals("item1", grpcItems.get(0).getId());
      assertEquals("item2", grpcItems.get(1).getId());
    }
  }

  @Nested
  @DisplayName("Custom Mapping Tests")
  class CustomMappingTests {

    @Test
    @DisplayName("Should map status values correctly")
    void testStatusMapping() {
      // Given & When & Then
      assertEquals(Order.StatusEnum.COMPLETED, mapper.mapStatus("COMPLETED"));
      assertEquals("COMPLETED", mapper.mapStatus(Order.StatusEnum.COMPLETED));

      // Handle null case
      assertNull(mapper.mapStatus((Order.StatusEnum) null));
    }

    @Test
    @DisplayName("Should map date values correctly")
    void testDateMapping() {
      // Given
      LocalDate localDate = LocalDate.of(2025, 2, 26);
      Date grpcDate = Date.newBuilder()
          .setYear(2025)
          .setMonth(2)
          .setDay(26)
          .build();

      // When & Then
      assertEquals(localDate, mapper.dateToLocalDate(grpcDate));

      Date mappedDate = mapper.localDateToDate(localDate);
      assertEquals(2025, mappedDate.getYear());
      assertEquals(2, mappedDate.getMonth());
      assertEquals(26, mappedDate.getDay());
    }

    @Test
    @DisplayName("Should map timestamp values correctly")
    void testTimestampMapping() {
      // Given
      Timestamp grpcTimestamp = Timestamp.newBuilder()
          .setSeconds(1616161616L)
          .setNanos(161000000)
          .build();

      OffsetDateTime expectedDateTime = OffsetDateTime.ofInstant(
          Instant.ofEpochSecond(1616161616L, 161000000),
          ZoneOffset.UTC);

      // When & Then
      OffsetDateTime resultDateTime = mapper.timestampToOffsetDateTime(grpcTimestamp);
      assertEquals(expectedDateTime.toInstant().getEpochSecond(), resultDateTime.toInstant().getEpochSecond());
      assertEquals(expectedDateTime.toInstant().getNano(), resultDateTime.toInstant().getNano());

      // Test reverse mapping
      Timestamp resultTimestamp = mapper.offsetDateTimeToTimestamp(expectedDateTime);
      assertEquals(1616161616L, resultTimestamp.getSeconds());
      assertEquals(161000000, resultTimestamp.getNanos());
    }

    @Test
    @DisplayName("Should handle null values correctly for all mappers")
    void testNullMappings() {
      // Test null LocalDate mappings
      assertNull(mapper.dateToLocalDate(null));
      assertNull(mapper.localDateToDate(null));

      // Test null timestamp mappings
      assertNull(mapper.timestampToOffsetDateTime(null));
      assertNull(mapper.offsetDateTimeToTimestamp(null));

      // Test null status mapping
      assertNull(mapper.mapStatus((String) null));
    }
  }
}
