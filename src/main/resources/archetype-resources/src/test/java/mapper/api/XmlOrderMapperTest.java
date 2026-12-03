#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.api;

import static org.junit.jupiter.api.Assertions.*;

import ${package}.model.api.xml.Order.Items;
import ${package}.model.api.xml.OrderStatus;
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
 * Unit tests for {@link XmlOrderMapper} to verify all mapping scenarios work as expected.
 */
class XmlOrderMapperTest {

  private XmlOrderMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = Mappers.getMapper(XmlOrderMapper.class);
  }

  @Nested
  @DisplayName("Single Object Mapping Tests")
  class SingleObjectMappingTests {

    @Test
    @DisplayName("Should convert Xml Order to Domain Order")
    void testXmlToDomainOrder() {
      // Given
      ${package}.model.api.xml.OrderItem xmlItem = new ${package}.model.api.xml.OrderItem();
      xmlItem.setId("item1");
      xmlItem.setProductId("prod1");
      xmlItem.setProductName("Product 1");
      xmlItem.setQuantity(10);
      xmlItem.setPrice(new BigDecimal("99.99"));

      Items items = new Items();
      items.getItem().add(xmlItem);

      ${package}.model.api.xml.Order xmlOrder = new ${package}.model.api.xml.Order();
      xmlOrder.setId("order1");
      xmlOrder.setSalesChannel("Online");
      xmlOrder.setStatus(OrderStatus.COMPLETED);
      xmlOrder.setOrderDate(LocalDate.of(2025, 2, 26));
      xmlOrder.setLastUpdateTimestamp(LocalDateTime.of(2025, 2, 26, 14, 30, 0));
      xmlOrder.setItems(items);

      // When
      Order domainOrder = mapper.xmlToDomainOrder(xmlOrder);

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
    @DisplayName("Should convert Domain Order to Xml Order")
    void testDomainToXmlOrder() {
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
      ${package}.model.api.xml.Order xmlOrder = mapper.domainToXmlOrder(domainOrder);

      // Then
      assertNotNull(xmlOrder);
      assertEquals("order1", xmlOrder.getId());
      assertEquals("Online", xmlOrder.getSalesChannel());
      assertEquals(StatusEnum.COMPLETED.getValue(), xmlOrder.getStatus().value());
      assertEquals(LocalDate.of(2025, 2, 26), xmlOrder.getOrderDate());

      // Verify timestamp mapping
      LocalDateTime expectedDateTime = LocalDateTime.of(2025, 2, 26, 14, 30, 0);
      assertEquals(expectedDateTime, xmlOrder.getLastUpdateTimestamp());

      // And item is correctly mapped
      assertNotNull(xmlOrder.getItems());
      assertEquals(1, xmlOrder.getItems().getItem().size());
      ${package}.model.api.xml.OrderItem mappedItem = xmlOrder.getItems().getItem().get(0);
      assertEquals("item1", mappedItem.getId());
      assertEquals("prod1", mappedItem.getProductId());
      assertEquals("Product 1", mappedItem.getProductName());
      assertEquals(10, mappedItem.getQuantity());
      assertEquals(new BigDecimal("99.99"), mappedItem.getPrice());
    }

    @Test
    @DisplayName("Should convert Xml OrderItem to Domain OrderItem")
    void testXmlToDomainOrderItem() {
      // Given
      ${package}.model.api.xml.OrderItem xmlItem = new ${package}.model.api.xml.OrderItem();
      xmlItem.setId("item1");
      xmlItem.setProductId("prod1");
      xmlItem.setProductName("Product 1");
      xmlItem.setQuantity(10);
      xmlItem.setPrice(new BigDecimal("99.99"));

      // When
      OrderItem domainItem = mapper.xmlToDomainOrderItem(xmlItem);

      // Then
      assertNotNull(domainItem);
      assertEquals("item1", domainItem.getId());
      assertEquals("prod1", domainItem.getProductId());
      assertEquals("Product 1", domainItem.getProductName());
      assertEquals(10, domainItem.getQuantity());
      assertEquals(99.99, domainItem.getPrice().doubleValue(), 0.001);
    }

    @Test
    @DisplayName("Should convert Domain OrderItem to Xml OrderItem")
    void testDomainToXmlOrderItem() {
      // Given
      OrderItem domainItem = new OrderItem();
      domainItem.setId("item1");
      domainItem.setProductId("prod1");
      domainItem.setProductName("Product 1");
      domainItem.setQuantity(10);
      domainItem.setPrice(new BigDecimal("99.99"));

      // When
      ${package}.model.api.xml.OrderItem xmlItem = mapper.domainToXmlOrderItem(domainItem);

      // Then
      assertNotNull(xmlItem);
      assertEquals("item1", xmlItem.getId());
      assertEquals("prod1", xmlItem.getProductId());
      assertEquals("Product 1", xmlItem.getProductName());
      assertEquals(10, xmlItem.getQuantity());
      assertEquals(new BigDecimal("99.99"), xmlItem.getPrice());
    }
  }

  @Nested
  @DisplayName("List Mapping Tests")
  class ListMappingTests {

    @Test
    @DisplayName("Should convert list of Xml Orders to Domain Orders")
    void testXmlToDomainOrders() {
      // Given
      ${package}.model.api.xml.OrderItem xmlItem = new ${package}.model.api.xml.OrderItem();
      xmlItem.setId("item1");
      xmlItem.setProductId("prod1");
      xmlItem.setProductName("Product 1");
      xmlItem.setQuantity(10);
      xmlItem.setPrice(new BigDecimal("99.99"));

      Items items = new Items();
      items.getItem().add(xmlItem);

      ${package}.model.api.xml.Order xmlOrder = new ${package}.model.api.xml.Order();
      xmlOrder.setId("order1");
      xmlOrder.setSalesChannel("Online");
      xmlOrder.setStatus(OrderStatus.COMPLETED);
      xmlOrder.setOrderDate(LocalDate.of(2025, 2, 26));
      xmlOrder.setLastUpdateTimestamp(LocalDateTime.of(2025, 2, 26, 14, 30, 0));
      xmlOrder.setItems(items);

      List<${package}.model.api.xml.Order> xmlOrders = Arrays.asList(xmlOrder, xmlOrder);

      // When
      List<Order> domainOrders = mapper.xmlToDomainOrders(xmlOrders);

      // Then
      assertNotNull(domainOrders);
      assertEquals(2, domainOrders.size());

      // Verify first item
      Order firstOrder = domainOrders.get(0);
      assertEquals("order1", firstOrder.getId());
      assertEquals(Order.StatusEnum.COMPLETED, firstOrder.getStatus());
    }

    @Test
    @DisplayName("Should convert list of Domain Orders to Xml Orders")
    void testDomainToXmlOrders() {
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
      List<${package}.model.api.xml.Order> xmlOrders = mapper.domainToXmlOrders(domainOrders);

      // Then
      assertNotNull(xmlOrders);
      assertEquals(2, xmlOrders.size());

      // Verify first item
      ${package}.model.api.xml.Order firstOrder = xmlOrders.get(0);
      assertEquals("order1", firstOrder.getId());
      assertEquals(OrderStatus.COMPLETED, firstOrder.getStatus());
    }

    @Test
    @DisplayName("Should convert list of Xml OrderItems to Domain OrderItems")
    void testXmlToDomainOrderItems() {
      // Given
      ${package}.model.api.xml.OrderItem xmlItem1 = new ${package}.model.api.xml.OrderItem();
      xmlItem1.setId("item1");
      xmlItem1.setProductId("prod1");
      xmlItem1.setProductName("Product 1");
      xmlItem1.setQuantity(10);
      xmlItem1.setPrice(new BigDecimal("99.99"));

      ${package}.model.api.xml.OrderItem xmlItem2 = new ${package}.model.api.xml.OrderItem();
      xmlItem2.setId("item2");
      xmlItem2.setProductId("prod2");
      xmlItem2.setProductName("Product 2");
      xmlItem2.setQuantity(5);
      xmlItem2.setPrice(new BigDecimal("49.99"));

      List<${package}.model.api.xml.OrderItem> xmlItems = Arrays.asList(xmlItem1, xmlItem2);

      // When
      List<OrderItem> domainItems = mapper.xmlToDomainOrderItems(xmlItems);

      // Then
      assertNotNull(domainItems);
      assertEquals(2, domainItems.size());
      assertEquals("item1", domainItems.get(0).getId());
      assertEquals("item2", domainItems.get(1).getId());
    }

    @Test
    @DisplayName("Should convert list of Domain OrderItems to Xml OrderItems")
    void testDomainToXmlOrderItems() {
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
      List<${package}.model.api.xml.OrderItem> xmlItems = mapper.domainToXmlOrderItems(domainItems);

      // Then
      assertNotNull(xmlItems);
      assertEquals(2, xmlItems.size());
      assertEquals("item1", xmlItems.get(0).getId());
      assertEquals("item2", xmlItems.get(1).getId());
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
    @DisplayName("Should map XML Items wrapper and List correctly")
    void testItemsMapping() {
      // Given
      ${package}.model.api.xml.OrderItem xmlItem1 = new ${package}.model.api.xml.OrderItem();
      xmlItem1.setId("item1");
      xmlItem1.setProductId("prod1");

      ${package}.model.api.xml.OrderItem xmlItem2 = new ${package}.model.api.xml.OrderItem();
      xmlItem2.setId("item2");
      xmlItem2.setProductId("prod2");

      List<${package}.model.api.xml.OrderItem> itemsList = Arrays.asList(xmlItem1, xmlItem2);

      Items itemsWrapper = new Items();
      itemsWrapper.getItem().addAll(itemsList);

      // When & Then - Test Items wrapper to List mapping
      List<${package}.model.api.xml.OrderItem> resultList = mapper.map(itemsWrapper);
      assertNotNull(resultList);
      assertEquals(2, resultList.size());
      assertEquals("item1", resultList.get(0).getId());

      // When & Then - Test List to Items wrapper mapping
      Items resultWrapper = mapper.map(itemsList);
      assertNotNull(resultWrapper);
      assertEquals(2, resultWrapper.getItem().size());
      assertEquals("item1", resultWrapper.getItem().get(0).getId());

      // Handle null case
      assertNull(mapper.map((Items) null));
      assertNull(mapper.map((List<${package}.model.api.xml.OrderItem>) null));
    }
  }
}