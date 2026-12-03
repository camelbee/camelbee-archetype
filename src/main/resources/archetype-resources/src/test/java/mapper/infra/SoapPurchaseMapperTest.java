#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import ${package}.model.domain.Order;
import ${package}.model.domain.OrderItem;
import ${package}.model.infra.soap.Purchase;
import ${package}.model.infra.soap.PurchaseItem;
import ${package}.model.infra.soap.PurchaseItemList;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class SoapPurchaseMapperTest {

  private final SoapPurchaseMapper mapper = Mappers.getMapper(SoapPurchaseMapper.class);

  @Test
  void soapPurchaseToDomainOrder_shouldMapAllFields() {
    // Given
    String id = "123";
    String salesChannel = "ONLINE";
    String status = "CONFIRMED";
    LocalDate purchaseDate = LocalDate.of(2023, 1, 15);
    LocalDateTime updateTimestamp = LocalDateTime.now();

    Purchase soapPurchase = new Purchase();
    soapPurchase.setId(id);
    soapPurchase.setSalesChannel(salesChannel);
    soapPurchase.setStatus(status);
    soapPurchase.setPurchaseDate(purchaseDate);
    soapPurchase.setLastUpdateTimestamp(updateTimestamp);

    PurchaseItem soapItem = new PurchaseItem();
    soapItem.setId("item1");
    soapItem.setProductId("prod1");
    soapItem.setProductName("Test Product");
    soapItem.setQuantity(2);
    soapItem.setPrice(new BigDecimal("10.5"));

    PurchaseItemList itemList = new PurchaseItemList();
    itemList.getItem().add(soapItem);
    soapPurchase.setItems(itemList);

    // When
    Order domainOrder = mapper.soapPurchaseToDomainOrder(soapPurchase);

    // Then
    assertEquals(id, domainOrder.getId());
    assertEquals(salesChannel, domainOrder.getSalesChannel());
    assertEquals(Order.StatusEnum.valueOf(status), domainOrder.getStatus());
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
  void domainOrderToSoapPurchase_shouldMapAllFields() {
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
    Purchase soapPurchase = mapper.domainOrderToSoapPurchase(domainOrder);

    // Then
    assertEquals(id, soapPurchase.getId());
    assertEquals(salesChannel, soapPurchase.getSalesChannel());
    assertEquals(status.name(), soapPurchase.getStatus());
    assertEquals(orderDate, soapPurchase.getPurchaseDate());
    assertEquals(updateTimestamp.toLocalDateTime(), soapPurchase.getLastUpdateTimestamp());
    assertNotNull(soapPurchase.getItems());
    assertNotNull(soapPurchase.getItems().getItem());
    assertEquals(1, soapPurchase.getItems().getItem().size());

    PurchaseItem soapItem = soapPurchase.getItems().getItem().get(0);
    assertEquals("item1", soapItem.getId());
    assertEquals("prod1", soapItem.getProductId());
    assertEquals("Test Product", soapItem.getProductName());
    assertEquals(2, soapItem.getQuantity());
    assertEquals(new BigDecimal("10.5"), soapItem.getPrice());
  }

  @Test
  void soapPurchaseItemToDomainOrderItem_shouldMapAllFields() {
    // Given
    PurchaseItem soapItem = new PurchaseItem();
    soapItem.setId("item1");
    soapItem.setProductId("prod1");
    soapItem.setProductName("Test Product");
    soapItem.setQuantity(2);
    soapItem.setPrice(new BigDecimal("10.5"));

    // When
    OrderItem domainItem = mapper.soapPurchaseItemToDomainOrderItem(soapItem);

    // Then
    assertEquals("item1", domainItem.getId());
    assertEquals("prod1", domainItem.getProductId());
    assertEquals("Test Product", domainItem.getProductName());
    assertEquals(2, domainItem.getQuantity());
    assertEquals(new BigDecimal("10.5"), domainItem.getPrice());
  }

  @Test
  void domainOrderItemToSoapPurchaseItem_shouldMapAllFields() {
    // Given
    OrderItem domainItem = new OrderItem();
    domainItem.setId("item1");
    domainItem.setProductId("prod1");
    domainItem.setProductName("Test Product");
    domainItem.setQuantity(2);
    domainItem.setPrice(new BigDecimal("10.5"));

    // When
    PurchaseItem soapItem = mapper.domainOrderItemToSoapPurchaseItem(domainItem);

    // Then
    assertEquals("item1", soapItem.getId());
    assertEquals("prod1", soapItem.getProductId());
    assertEquals("Test Product", soapItem.getProductName());
    assertEquals(2, soapItem.getQuantity());
    assertEquals(new BigDecimal("10.5"), soapItem.getPrice());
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

  @Test
  void mapPurchaseItemList_shouldHandleCorrectly() {
    // Given
    PurchaseItemList itemList = new PurchaseItemList();
    PurchaseItem soapItem = new PurchaseItem();
    soapItem.setId("item1");
    itemList.getItem().add(soapItem);

    // When
    List<OrderItem> domainItems = mapper.map(itemList);

    // Then
    assertNotNull(domainItems);
    assertEquals(1, domainItems.size());
    assertEquals("item1", domainItems.get(0).getId());
  }

  @Test
  void mapOrderItemsToList_shouldHandleCorrectly() {
    // Given
    OrderItem domainItem = new OrderItem();
    domainItem.setId("item1");
    List<OrderItem> domainItems = new ArrayList<>();
    domainItems.add(domainItem);

    // When
    PurchaseItemList itemList = mapper.map(domainItems);

    // Then
    assertNotNull(itemList);
    assertNotNull(itemList.getItem());
    assertEquals(1, itemList.getItem().size());
    assertEquals("item1", itemList.getItem().get(0).getId());
  }

  @Test
  void mapNullPurchaseItemList_shouldReturnNull() {
    // When
    List<OrderItem> result = mapper.map((PurchaseItemList) null);

    // Then
    assertNull(result);
  }

  @Test
  void mapNullOrderItems_shouldReturnNull() {
    // When
    PurchaseItemList result = mapper.map((List<OrderItem>) null);

    // Then
    assertNull(result);
  }
}
