#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.api;

import static org.junit.jupiter.api.Assertions.*;

import ${package}.model.api.soap.OrderItemList;
import ${package}.model.domain.Order;
import ${package}.model.domain.Order.StatusEnum;
import ${package}.model.domain.OrderItem;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
 * Unit tests for {@link SoapOrderMapper} to verify all mapping scenarios work as expected.
 */
class SoapOrderMapperTest {

  private SoapOrderMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = Mappers.getMapper(SoapOrderMapper.class);
  }

  @Nested
  @DisplayName("Single Object Mapping Tests")
  class SingleObjectMappingTests {

    @Test
    @DisplayName("Should convert Soap Order to Domain Order")
    void testSoapToDomainOrder() {
      // Given
      ${package}.model.api.soap.OrderItem soapItem = new ${package}.model.api.soap.OrderItem();
      soapItem.setId("item1");
      soapItem.setProductId("prod1");
      soapItem.setProductName("Product 1");
      soapItem.setQuantity(10);
      soapItem.setPrice(new BigDecimal("99.99"));

      OrderItemList items = new OrderItemList();
      items.getItem().add(soapItem);

      ${package}.model.api.soap.Order soapOrder = new ${package}.model.api.soap.Order();
      soapOrder.setId("order1");
      soapOrder.setSalesChannel("Online");
      soapOrder.setStatus("COMPLETED");
      soapOrder.setOrderDate(LocalDate.of(2025, 2, 26));
      soapOrder.setLastUpdateTimestamp(LocalDateTime.of(2025, 2, 26, 14, 30, 0));
      soapOrder.setItems(items);

      // When
      Order domainOrder = mapper.soapToDomainOrder(soapOrder);

      // Then
      assertNotNull(domainOrder);
      assertEquals("order1", domainOrder.getId());
      assertEquals("Online", domainOrder.getSalesChannel());
      assertEquals(Order.StatusEnum.COMPLETED, domainOrder.getStatus());
      assertEquals(LocalDate.of(2025, 2, 26), domainOrder.getOrderDate());

      // Verify timestamp conversion
      OffsetDateTime expectedDateTime = LocalDateTime.of(2025, 2, 26, 14, 30, 0)
          .atOffset(ZoneOffset.UTC);
      assertEquals(expectedDateTime.getHour(), domainOrder.getLastUpdateTimestamp().getHour());
      assertEquals(expectedDateTime.getMinute(), domainOrder.getLastUpdateTimestamp().getMinute());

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
    @DisplayName("Should convert Domain Order to Soap Order")
    void testDomainToSoapOrder() {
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
      domainOrder.setStatus(Order.StatusEnum.COMPLETED);
      domainOrder.setOrderDate(LocalDate.of(2025, 2, 26));

      // Use OffsetDateTime for lastUpdateTimestamp
      OffsetDateTime updateTime = OffsetDateTime.of(
          2025, 2, 26, 14, 30, 0, 0,
          ZoneOffset.UTC
      );
      domainOrder.setLastUpdateTimestamp(updateTime);

      domainOrder.setItems(Collections.singletonList(domainItem));

      // When
      ${package}.model.api.soap.Order soapOrder = mapper.domainToSoapOrder(domainOrder);

      // Then
      assertNotNull(soapOrder);
      assertEquals("order1", soapOrder.getId());
      assertEquals("Online", soapOrder.getSalesChannel());
      assertEquals("COMPLETED", soapOrder.getStatus());
      assertEquals(LocalDate.of(2025, 2, 26), soapOrder.getOrderDate());

      // Verify timestamp mapping
      LocalDateTime expectedDateTime = LocalDateTime.of(2025, 2, 26, 14, 30, 0);
      assertEquals(expectedDateTime, soapOrder.getLastUpdateTimestamp());

      // And item is correctly mapped
      assertNotNull(soapOrder.getItems());
      assertEquals(1, soapOrder.getItems().getItem().size());
      ${package}.model.api.soap.OrderItem mappedItem = soapOrder.getItems().getItem().get(0);
      assertEquals("item1", mappedItem.getId());
      assertEquals("prod1", mappedItem.getProductId());
      assertEquals("Product 1", mappedItem.getProductName());
      assertEquals(10, mappedItem.getQuantity());
      assertEquals(new BigDecimal("99.99"), mappedItem.getPrice());
    }

    @Test
    @DisplayName("Should convert Soap OrderItem to Domain OrderItem")
    void testSoapToDomainOrderItem() {
      // Given
      ${package}.model.api.soap.OrderItem soapItem = new ${package}.model.api.soap.OrderItem();
      soapItem.setId("item1");
      soapItem.setProductId("prod1");
      soapItem.setProductName("Product 1");
      soapItem.setQuantity(10);
      soapItem.setPrice(new BigDecimal("99.99"));

      // When
      OrderItem domainItem = mapper.soapToDomainOrderItem(soapItem);

      // Then
      assertNotNull(domainItem);
      assertEquals("item1", domainItem.getId());
      assertEquals("prod1", domainItem.getProductId());
      assertEquals("Product 1", domainItem.getProductName());
      assertEquals(10, domainItem.getQuantity());
      assertEquals(99.99, domainItem.getPrice().doubleValue(), 0.001);
    }

    @Test
    @DisplayName("Should convert Domain OrderItem to Soap OrderItem")
    void testDomainToSoapOrderItem() {
      // Given
      OrderItem domainItem = new OrderItem();
      domainItem.setId("item1");
      domainItem.setProductId("prod1");
      domainItem.setProductName("Product 1");
      domainItem.setQuantity(10);
      domainItem.setPrice(new BigDecimal("99.99"));

      // When
      ${package}.model.api.soap.OrderItem soapItem = mapper.domainToSoapOrderItem(domainItem);

      // Then
      assertNotNull(soapItem);
      assertEquals("item1", soapItem.getId());
      assertEquals("prod1", soapItem.getProductId());
      assertEquals("Product 1", soapItem.getProductName());
      assertEquals(10, soapItem.getQuantity());
      assertEquals(new BigDecimal("99.99"), soapItem.getPrice());
    }
  }

  @Nested
  @DisplayName("List Mapping Tests")
  class ListMappingTests {

    @Test
    @DisplayName("Should convert list of Soap Orders to Domain Orders")
    void testSoapToDomainOrders() {
      // Given
      ${package}.model.api.soap.OrderItem soapItem = new ${package}.model.api.soap.OrderItem();
      soapItem.setId("item1");
      soapItem.setProductId("prod1");
      soapItem.setProductName("Product 1");
      soapItem.setQuantity(10);
      soapItem.setPrice(new BigDecimal("99.99"));

      OrderItemList items = new OrderItemList();
      items.getItem().add(soapItem);

      ${package}.model.api.soap.Order soapOrder = new ${package}.model.api.soap.Order();
      soapOrder.setId("order1");
      soapOrder.setSalesChannel("Online");
      soapOrder.setStatus("COMPLETED");
      soapOrder.setOrderDate(LocalDate.of(2025, 2, 26));
      soapOrder.setLastUpdateTimestamp(LocalDateTime.of(2025, 2, 26, 14, 30, 0));
      soapOrder.setItems(items);

      List<${package}.model.api.soap.Order> soapOrders = Arrays.asList(soapOrder, soapOrder);

      // When
      List<Order> domainOrders = mapper.soapToDomainOrders(soapOrders);

      // Then
      assertNotNull(domainOrders);
      assertEquals(2, domainOrders.size());

      // Verify first item
      Order firstOrder = domainOrders.get(0);
      assertEquals("order1", firstOrder.getId());
      assertEquals(Order.StatusEnum.COMPLETED, firstOrder.getStatus());
    }

    @Test
    @DisplayName("Should convert list of Domain Orders to Soap Orders")
    void testDomainToSoapOrders() {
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

      // Use OffsetDateTime for lastUpdateTimestamp
      OffsetDateTime updateTime = OffsetDateTime.of(
          2025, 2, 26, 14, 30, 0, 0,
          ZoneOffset.UTC
      );
      domainOrder.setLastUpdateTimestamp(updateTime);

      domainOrder.setItems(Collections.singletonList(domainItem));

      List<Order> domainOrders = Arrays.asList(domainOrder, domainOrder);

      // When
      List<${package}.model.api.soap.Order> soapOrders = mapper.domainToSoapOrders(domainOrders);

      // Then
      assertNotNull(soapOrders);
      assertEquals(2, soapOrders.size());

      // Verify first item
      ${package}.model.api.soap.Order firstOrder = soapOrders.get(0);
      assertEquals("order1", firstOrder.getId());
      assertEquals("COMPLETED", firstOrder.getStatus());
    }

    @Test
    @DisplayName("Should convert list of Soap OrderItems to Domain OrderItems")
    void testSoapToDomainOrderItems() {
      // Given
      ${package}.model.api.soap.OrderItem soapItem1 = new ${package}.model.api.soap.OrderItem();
      soapItem1.setId("item1");
      soapItem1.setProductId("prod1");
      soapItem1.setProductName("Product 1");
      soapItem1.setQuantity(10);
      soapItem1.setPrice(new BigDecimal("99.99"));

      ${package}.model.api.soap.OrderItem soapItem2 = new ${package}.model.api.soap.OrderItem();
      soapItem2.setId("item2");
      soapItem2.setProductId("prod2");
      soapItem2.setProductName("Product 2");
      soapItem2.setQuantity(5);
      soapItem2.setPrice(new BigDecimal("49.99"));

      List<${package}.model.api.soap.OrderItem> soapItems = Arrays.asList(soapItem1, soapItem2);

      // When
      List<OrderItem> domainItems = mapper.soapToDomainOrderItems(soapItems);

      // Then
      assertNotNull(domainItems);
      assertEquals(2, domainItems.size());
      assertEquals("item1", domainItems.get(0).getId());
      assertEquals("item2", domainItems.get(1).getId());
    }

    @Test
    @DisplayName("Should convert list of Domain OrderItems to Soap OrderItems")
    void testDomainToSoapOrderItems() {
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
      List<${package}.model.api.soap.OrderItem> soapItems = mapper.domainToSoapOrderItems(domainItems);

      // Then
      assertNotNull(soapItems);
      assertEquals(2, soapItems.size());
      assertEquals("item1", soapItems.get(0).getId());
      assertEquals("item2", soapItems.get(1).getId());
    }
  }

  @Nested
  @DisplayName("Custom Mapping Tests")
  class CustomMappingTests {

    @Test
    @DisplayName("Should map LocalDateTime and OffsetDateTime correctly")
    void testDateTimeMapping() {
      // Given
      LocalDateTime localDateTime = LocalDateTime.of(2025, 2, 26, 14, 30, 0);
      OffsetDateTime offsetDateTime = OffsetDateTime.of(
          2025, 2, 26, 14, 30, 0, 0,
          ZoneOffset.UTC
      );

      // When & Then
      assertEquals(offsetDateTime, mapper.map(localDateTime));
      assertEquals(localDateTime, mapper.map(offsetDateTime));

      // Handle null case
      assertNull(mapper.map((LocalDateTime) null));
      assertNull(mapper.map((OffsetDateTime) null));
    }

    @Test
    @DisplayName("Should map OrderItemList and List correctly")
    void testOrderItemListMapping() {
      // Given
      OrderItem domainItem1 = new OrderItem();
      domainItem1.setId("item1");
      domainItem1.setProductId("prod1");

      OrderItem domainItem2 = new OrderItem();
      domainItem2.setId("item2");
      domainItem2.setProductId("prod2");

      List<OrderItem> domainItems = Arrays.asList(domainItem1, domainItem2);

      ${package}.model.api.soap.OrderItem soapItem1 = new ${package}.model.api.soap.OrderItem();
      soapItem1.setId("item1");
      soapItem1.setProductId("prod1");

      ${package}.model.api.soap.OrderItem soapItem2 = new ${package}.model.api.soap.OrderItem();
      soapItem2.setId("item2");
      soapItem2.setProductId("prod2");

      List<${package}.model.api.soap.OrderItem> soapItems = Arrays.asList(soapItem1, soapItem2);

      OrderItemList itemList = new OrderItemList();
      itemList.getItem().addAll(soapItems);

      // When & Then - Test OrderItemList to List<OrderItem> mapping
      List<OrderItem> resultDomainItems = mapper.map(itemList);
      assertNotNull(resultDomainItems);
      assertEquals(2, resultDomainItems.size());
      assertEquals("item1", resultDomainItems.get(0).getId());

      // When & Then - Test List<OrderItem> to OrderItemList mapping
      OrderItemList resultItemList = mapper.map(domainItems);
      assertNotNull(resultItemList);
      assertEquals(2, resultItemList.getItem().size());
      assertEquals("item1", resultItemList.getItem().get(0).getId());

      // Handle null case
      assertNull(mapper.map((OrderItemList) null));
      assertNull(mapper.map((List<OrderItem>) null));
    }
  }
}