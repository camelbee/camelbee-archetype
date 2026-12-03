#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import ${package}.model.domain.Order;
import ${package}.model.domain.Order.StatusEnum;
import ${package}.model.domain.OrderItem;
import ${package}.model.infra.xml.Purchase;
import ${package}.model.infra.xml.PurchaseItem;
import ${package}.model.infra.xml.PurchaseStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class XmlPurchaseMapperTest {

  private final XmlPurchaseMapper mapper = Mappers.getMapper(XmlPurchaseMapper.class);

  @Test
  void xmlPurchaseToDomainOrder_shouldMapAllFields() {
    // Given
    String id = "123";
    String salesChannel = "ONLINE";
    String status = "CONFIRMED";
    LocalDate purchaseDate = LocalDate.of(2023, 1, 15);
    LocalDateTime updateTimestamp = LocalDateTime.now();

    Purchase xmlPurchase = new Purchase();
    xmlPurchase.setId(id);
    xmlPurchase.setSalesChannel(salesChannel);
    xmlPurchase.setStatus(PurchaseStatus.CONFIRMED);
    xmlPurchase.setPurchaseDate(purchaseDate);
    xmlPurchase.setLastUpdateTimestamp(updateTimestamp);

    PurchaseItem xmlItem = new PurchaseItem();
    xmlItem.setId("item1");
    xmlItem.setProductId("prod1");
    xmlItem.setProductName("Test Product");
    xmlItem.setQuantity(2);
    xmlItem.setPrice(new BigDecimal("10.5"));

    Purchase.Items items = new Purchase.Items();
    items.getItem().add(xmlItem);
    xmlPurchase.setItems(items);

    // When
    Order domainOrder = mapper.xmlPurchaseToDomainOrder(xmlPurchase);

    // Then
    assertEquals(id, domainOrder.getId());
    assertEquals(salesChannel, domainOrder.getSalesChannel());
    assertEquals(StatusEnum.CONFIRMED, domainOrder.getStatus());
    assertEquals(purchaseDate, domainOrder.getOrderDate());
    assertEquals(updateTimestamp, domainOrder.getLastUpdateTimestamp().toLocalDateTime());
    assertNotNull(domainOrder.getItems());
    assertEquals(1, domainOrder.getItems().size());

    OrderItem domainItem = domainOrder.getItems().get(0);
    assertEquals("item1", domainItem.getId());
    assertEquals("prod1", domainItem.getProductId());
    assertEquals("Test Product", domainItem.getProductName());
    assertEquals(2, domainItem.getQuantity());
    assertEquals(new BigDecimal("10.5"), domainItem.getPrice());
  }

  @Test
  void domainOrderToXmlPurchase_shouldMapAllFields() {
    // Given
    String id = "123";
    String salesChannel = "ONLINE";
    Order.StatusEnum status = Order.StatusEnum.CONFIRMED;
    LocalDate orderDate = LocalDate.of(2023, 1, 15);
    OffsetDateTime updateTimestamp = OffsetDateTime.now();

    Order domainOrder = new Order();
    domainOrder.setId(id);
    domainOrder.setSalesChannel(salesChannel);
    domainOrder.setStatus(status);
    domainOrder.setOrderDate(orderDate);
    domainOrder.setLastUpdateTimestamp(updateTimestamp);

    OrderItem domainItem = new OrderItem();
    domainItem.setId("item1");
    domainItem.setProductId("prod1");
    domainItem.setProductName("Test Product");
    domainItem.setQuantity(2);
    domainItem.setPrice(new BigDecimal("10.5"));

    domainOrder.setItems(List.of(domainItem));

    // When
    Purchase xmlPurchase = mapper.domainOrderToXmlPurchase(domainOrder);

    // Then
    assertEquals(id, xmlPurchase.getId());
    assertEquals(salesChannel, xmlPurchase.getSalesChannel());
    assertEquals(PurchaseStatus.CONFIRMED, xmlPurchase.getStatus());
    assertEquals(orderDate, xmlPurchase.getPurchaseDate());
    assertEquals(updateTimestamp.toLocalDateTime(), xmlPurchase.getLastUpdateTimestamp());
    assertNotNull(xmlPurchase.getItems());
    assertNotNull(xmlPurchase.getItems().getItem());
    assertEquals(1, xmlPurchase.getItems().getItem().size());

    PurchaseItem xmlItem = xmlPurchase.getItems().getItem().get(0);
    assertEquals("item1", xmlItem.getId());
    assertEquals("prod1", xmlItem.getProductId());
    assertEquals("Test Product", xmlItem.getProductName());
    assertEquals(2, xmlItem.getQuantity());
    assertEquals(new BigDecimal("10.5"), xmlItem.getPrice());
  }

  @Test
  void xmlPurchaseItemToDomainOrderItem_shouldMapAllFields() {
    // Given
    PurchaseItem xmlItem = new PurchaseItem();
    xmlItem.setId("item1");
    xmlItem.setProductId("prod1");
    xmlItem.setProductName("Test Product");
    xmlItem.setQuantity(2);
    xmlItem.setPrice(new BigDecimal("10.5"));

    // When
    OrderItem domainItem = mapper.xmlPurchaseItemToDomainOrderItem(xmlItem);

    // Then
    assertEquals("item1", domainItem.getId());
    assertEquals("prod1", domainItem.getProductId());
    assertEquals("Test Product", domainItem.getProductName());
    assertEquals(2, domainItem.getQuantity());
    assertEquals(new BigDecimal("10.5"), domainItem.getPrice());
  }

  @Test
  void domainOrderItemToXmlPurchaseItem_shouldMapAllFields() {
    // Given
    OrderItem domainItem = new OrderItem();
    domainItem.setId("item1");
    domainItem.setProductId("prod1");
    domainItem.setProductName("Test Product");
    domainItem.setQuantity(2);
    domainItem.setPrice(new BigDecimal("10.5"));

    // When
    PurchaseItem xmlItem = mapper.domainOrderItemToXmlPurchaseItem(domainItem);

    // Then
    assertEquals("item1", xmlItem.getId());
    assertEquals("prod1", xmlItem.getProductId());
    assertEquals("Test Product", xmlItem.getProductName());
    assertEquals(2, xmlItem.getQuantity());
    assertEquals(new BigDecimal("10.5"), xmlItem.getPrice());
  }

  @Test
  void mapItemsListAndItems_shouldHandleCorrectly() {
    // Given
    List<PurchaseItem> itemsList = new ArrayList<>();
    PurchaseItem xmlItem = new PurchaseItem();
    xmlItem.setId("item1");
    itemsList.add(xmlItem);

    // When
    Purchase.Items items = mapper.map(itemsList);

    // Then
    assertNotNull(items);
    assertNotNull(items.getItem());
    assertEquals(1, items.getItem().size());
    assertEquals("item1", items.getItem().get(0).getId());
  }

  @Test
  void mapItemsToList_shouldHandleCorrectly() {
    // Given
    Purchase.Items items = new Purchase.Items();
    PurchaseItem xmlItem = new PurchaseItem();
    xmlItem.setId("item1");
    items.getItem().add(xmlItem);

    // When
    List<PurchaseItem> itemsList = mapper.map(items);

    // Then
    assertNotNull(itemsList);
    assertEquals(1, itemsList.size());
    assertEquals("item1", itemsList.get(0).getId());
  }

  @Test
  void mapNullItems_shouldReturnNull() {
    // When
    List<PurchaseItem> result = mapper.map((Purchase.Items) null);

    // Then
    assertNull(result);
  }

  @Test
  void mapNullList_shouldReturnNull() {
    // When
    Purchase.Items result = mapper.map((List<PurchaseItem>) null);

    // Then
    assertNull(result);
  }

  @Test
  void mapLocalDateTimeAndOffsetDateTime_shouldConvertCorrectly() {
    // Given
    LocalDateTime localDateTime = LocalDateTime.now();
    OffsetDateTime offsetDateTime = localDateTime.atOffset(ZoneOffset.UTC);

    // When & Then
    assertEquals(offsetDateTime, mapper.map(localDateTime));
    assertEquals(localDateTime, mapper.map(offsetDateTime));
  }

  @Test
  void mapNullLocalDateTimeAndOffsetDateTime_shouldReturnNull() {
    // When & Then
    assertNull(mapper.map((LocalDateTime) null));
    assertNull(mapper.map((OffsetDateTime) null));
  }
}
