#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import ${package}.model.domain.Order;
import ${package}.model.domain.OrderItem;
import ${package}.model.infra.cassandra.Purchase;
import ${package}.model.infra.cassandra.PurchaseItem;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class CassandraPurchaseMapperTest {

  private final CassandraPurchaseMapper mapper = Mappers.getMapper(CassandraPurchaseMapper.class);

  @Test
  void cassandraPurchaseToDomainOrder_shouldMapAllFields() {
    // Given
    String id = "123";
    String salesChannel = "ONLINE";
    String status = "CONFIRMED";
    LocalDate purchaseDate = LocalDate.of(2023, 1, 15);
    LocalDateTime updateTimestamp = LocalDateTime.now();

    Purchase purchase = new Purchase();
    purchase.setId(id);
    purchase.setSalesChannel(salesChannel);
    purchase.setStatus(status);
    purchase.setPurchaseDate(purchaseDate);
    purchase.setLastUpdateTimestamp(updateTimestamp);

    PurchaseItem item = new PurchaseItem();
    item.setId("item1");
    item.setProductId("prod1");
    item.setProductName("Test Product");
    item.setQuantity(2);
    item.setPrice(new BigDecimal("10.5"));

    purchase.setItems(List.of(item));

    // When
    Order domainOrder = mapper.cassandraPurchaseToDomainOrder(purchase);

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
  void domainOrderToCassandraPurchase_shouldMapAllFields() {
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
    Purchase purchase = mapper.domainOrderToCassandraPurchase(domainOrder);

    // Then
    assertEquals(id, purchase.getId());
    assertEquals(salesChannel, purchase.getSalesChannel());
    assertEquals(status.name(), purchase.getStatus());
    assertEquals(orderDate, purchase.getPurchaseDate());
    assertEquals(updateTimestamp.toLocalDateTime(), purchase.getLastUpdateTimestamp());
    assertNotNull(purchase.getItems());
    assertEquals(1, purchase.getItems().size());

    PurchaseItem purchaseItem = purchase.getItems().get(0);
    assertEquals("item1", purchaseItem.getId());
    assertEquals("prod1", purchaseItem.getProductId());
    assertEquals("Test Product", purchaseItem.getProductName());
    assertEquals(2, purchaseItem.getQuantity());
    assertEquals(new BigDecimal("10.5"), purchaseItem.getPrice());
  }

  @Test
  void domainOrderToCassandraPurchase_shouldUseDefaultValues() {
    // Given
    Order domainOrder = new Order();
    domainOrder.setId("123");

    // OrderDate and LastUpdateTimestamp are null

    // When
    Purchase purchase = mapper.domainOrderToCassandraPurchase(domainOrder);

    // Then
    assertNotNull(purchase.getPurchaseDate());  // Default to current date
    assertNotNull(purchase.getLastUpdateTimestamp());  // Default to current timestamp
  }

  @Test
  void cassandraPurchaseItemToDomainOrderItem_shouldMapAllFields() {
    // Given
    PurchaseItem item = new PurchaseItem();
    item.setId("item1");
    item.setProductId("prod1");
    item.setProductName("Test Product");
    item.setQuantity(2);
    item.setPrice(new BigDecimal("10.5"));

    // When
    OrderItem domainItem = mapper.cassandraPurchaseItemToDomainOrderItem(item);

    // Then
    assertEquals("item1", domainItem.getId());
    assertEquals("prod1", domainItem.getProductId());
    assertEquals("Test Product", domainItem.getProductName());
    assertEquals(2, domainItem.getQuantity());
    assertEquals(new BigDecimal("10.5"), domainItem.getPrice());
  }

  @Test
  void domainOrderItemToCassandraPurchaseItem_shouldMapAllFields() {
    // Given
    OrderItem domainItem = new OrderItem();
    domainItem.setId("item1");
    domainItem.setProductId("prod1");
    domainItem.setProductName("Test Product");
    domainItem.setQuantity(2);
    domainItem.setPrice(new BigDecimal("10.5"));

    // When
    PurchaseItem item = mapper.domainOrderItemToCassandraPurchaseItem(domainItem);

    // Then
    assertEquals("item1", item.getId());
    assertEquals("prod1", item.getProductId());
    assertEquals("Test Product", item.getProductName());
    assertEquals(2, item.getQuantity());
    assertEquals(new BigDecimal("10.5"), item.getPrice());
  }

  @Test
  void cassandraPurchasesToDomainOrders_shouldMapAllOrders() {
    // Given
    Purchase purchase1 = new Purchase();
    purchase1.setId("1");

    Purchase purchase2 = new Purchase();
    purchase2.setId("2");

    List<Purchase> purchases = Arrays.asList(purchase1, purchase2);

    // When
    List<Order> orders = mapper.cassandraPurchasesToDomainOrders(purchases);

    // Then
    assertEquals(2, orders.size());
    assertEquals("1", orders.get(0).getId());
    assertEquals("2", orders.get(1).getId());
  }

  @Test
  void domainOrdersToCassandraPurchases_shouldMapAllOrders() {
    // Given
    Order order1 = new Order();
    order1.setId("1");

    Order order2 = new Order();
    order2.setId("2");

    List<Order> orders = Arrays.asList(order1, order2);

    // When
    List<Purchase> purchases = mapper.domainOrdersToCassandraPurchases(orders);

    // Then
    assertEquals(2, purchases.size());
    assertEquals("1", purchases.get(0).getId());
    assertEquals("2", purchases.get(1).getId());
  }

  @Test
  void mapStatus_shouldConvertCorrectly() {
    // Given
    String status = "CONFIRMED";
    Order.StatusEnum domainStatus = Order.StatusEnum.CONFIRMED;

    // When & Then
    assertEquals(domainStatus, mapper.mapStatus(status));
    assertEquals(status, mapper.mapStatus(domainStatus));
  }

  @Test
  void mapStatus_shouldHandleNull() {
    // When & Then
    assertNull(mapper.mapStatus((Order.StatusEnum) null));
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
  void safeStringToInteger_shouldConvertValidString() {
    // Given
    String validNumber = "123";

    // When
    Long result = mapper.safeStringToInteger(validNumber);

    // Then
    assertEquals(123L, result);
  }

  @Test
  void safeStringToInteger_shouldHandleInvalidString() {
    // Given
    String invalidNumber = "abc";

    // When
    Long result = mapper.safeStringToInteger(invalidNumber);

    // Then
    assertNull(result);
  }

  @Test
  void safeStringToInteger_shouldHandleNullString() {
    // When
    Long result = mapper.safeStringToInteger(null);

    // Then
    assertNull(result);
  }
}
