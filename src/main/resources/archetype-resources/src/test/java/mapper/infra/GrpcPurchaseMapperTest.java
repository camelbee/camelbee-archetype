#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.google.protobuf.Timestamp;
import com.google.type.Date;
import ${package}.model.domain.Order;
import ${package}.model.domain.OrderItem;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class GrpcPurchaseMapperTest {

  private final GrpcPurchaseMapper mapper = Mappers.getMapper(GrpcPurchaseMapper.class);

  @Test
  void protoPurchaseToDomainOrder_shouldMapAllFields() {
    // Given
    String id = "123";
    String salesChannel = "ONLINE";
    String status = "CONFIRMED";

    // Create Date for purchase date
    Date purchaseDate = Date.newBuilder()
        .setYear(2023)
        .setMonth(1)
        .setDay(15)
        .build();

    // Create Timestamp for last update timestamp
    long seconds = Instant.now().getEpochSecond();
    int nanos = Instant.now().getNano();
    Timestamp updateTimestamp = Timestamp.newBuilder()
        .setSeconds(seconds)
        .setNanos(nanos)
        .build();

    // Create a PurchaseItem
    ${package}.purchase.grpc.PurchaseItem grpcItem = ${package}.purchase.grpc.PurchaseItem.newBuilder()
        .setId("item1")
        .setProductId("prod1")
        .setProductName("Test Product")
        .setQuantity(2)
        .setPrice(10.5)
        .build();

    // Create a Purchase
    ${package}.purchase.grpc.Purchase grpcPurchase = ${package}.purchase.grpc.Purchase.newBuilder()
        .setId(id)
        .setSalesChannel(salesChannel)
        .setStatus(status)
        .setPurchaseDate(purchaseDate)
        .setLastUpdateTimestamp(updateTimestamp)
        .addItems(grpcItem)
        .build();

    // When
    Order domainOrder = mapper.protoPurchaseToDomainOrder(grpcPurchase);

    // Then
    assertEquals(id, domainOrder.getId());
    assertEquals(salesChannel, domainOrder.getSalesChannel());
    assertEquals(Order.StatusEnum.fromValue(status), domainOrder.getStatus());
    assertEquals(LocalDate.of(2023, 1, 15), domainOrder.getOrderDate());
    assertEquals(Instant.ofEpochSecond(seconds, nanos), domainOrder.getLastUpdateTimestamp().toInstant());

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
  void domainOrderToProtoPurchase_shouldMapAllFields() {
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
    ${package}.purchase.grpc.Purchase grpcPurchase = mapper.domainOrderToProtoPurchase(domainOrder);

    // Then
    assertEquals(id, grpcPurchase.getId());
    assertEquals(salesChannel, grpcPurchase.getSalesChannel());
    assertEquals(status.name(), grpcPurchase.getStatus());

    // Check date
    Date date = grpcPurchase.getPurchaseDate();
    assertEquals(2023, date.getYear());
    assertEquals(1, date.getMonth());
    assertEquals(15, date.getDay());

    // Check timestamp
    Instant expectedInstant = updateTimestamp.toInstant();
    Timestamp timestamp = grpcPurchase.getLastUpdateTimestamp();
    assertEquals(expectedInstant.getEpochSecond(), timestamp.getSeconds());
    assertEquals(expectedInstant.getNano(), timestamp.getNanos());

    // Check items
    assertNotNull(grpcPurchase.getItemsList());
    assertEquals(1, grpcPurchase.getItemsList().size());

    ${package}.purchase.grpc.PurchaseItem grpcItem = grpcPurchase.getItemsList().get(0);
    assertEquals("item1", grpcItem.getId());
    assertEquals("prod1", grpcItem.getProductId());
    assertEquals("Test Product", grpcItem.getProductName());
    assertEquals(2, grpcItem.getQuantity());
    assertEquals(10.5, grpcItem.getPrice(), 0.001);
  }

  @Test
  void protoPurchaseItemToDomainOrderItem_shouldMapAllFields() {
    // Given
    ${package}.purchase.grpc.PurchaseItem grpcItem = ${package}.purchase.grpc.PurchaseItem.newBuilder()
        .setId("item1")
        .setProductId("prod1")
        .setProductName("Test Product")
        .setQuantity(2)
        .setPrice(10.5)
        .build();

    // When
    OrderItem domainItem = mapper.protoPurchaseItemToDomainOrderItem(grpcItem);

    // Then
    assertEquals("item1", domainItem.getId());
    assertEquals("prod1", domainItem.getProductId());
    assertEquals("Test Product", domainItem.getProductName());
    assertEquals(2, domainItem.getQuantity());
    assertEquals(new BigDecimal("10.5"), domainItem.getPrice());
  }

  @Test
  void domainOrderItemToProtoPurchaseItem_shouldMapAllFields() {
    // Given
    OrderItem domainItem = new OrderItem();
    domainItem.setId("item1");
    domainItem.setProductId("prod1");
    domainItem.setProductName("Test Product");
    domainItem.setQuantity(2);
    domainItem.setPrice(new BigDecimal("10.5"));

    // When
    ${package}.purchase.grpc.PurchaseItem grpcItem = mapper.domainOrderItemToProtoPurchaseItem(domainItem);

    // Then
    assertEquals("item1", grpcItem.getId());
    assertEquals("prod1", grpcItem.getProductId());
    assertEquals("Test Product", grpcItem.getProductName());
    assertEquals(2, grpcItem.getQuantity());
    assertEquals(10.5, grpcItem.getPrice(), 0.001);
  }

  @Test
  void mapStatus_shouldConvertCorrectly() {
    // Given
    String grpcStatus = "CONFIRMED";
    Order.StatusEnum domainStatus = Order.StatusEnum.CONFIRMED;

    // When & Then
    assertEquals(domainStatus, mapper.mapStatus(grpcStatus));
    assertEquals(grpcStatus, mapper.mapStatus(domainStatus));
  }

  @Test
  void dateToLocalDate_shouldConvertCorrectly() {
    // Given
    Date date = Date.newBuilder()
        .setYear(2023)
        .setMonth(1)
        .setDay(15)
        .build();
    LocalDate localDate = LocalDate.of(2023, 1, 15);

    // When & Then
    assertEquals(localDate, mapper.dateToLocalDate(date));

    Date convertedDate = mapper.localDateToDate(localDate);
    assertEquals(2023, convertedDate.getYear());
    assertEquals(1, convertedDate.getMonth());
    assertEquals(15, convertedDate.getDay());
  }

  @Test
  void timestampToOffsetDateTime_shouldConvertCorrectly() {
    // Given
    long seconds = 1642425600; // 2022-01-17 12:00:00 UTC
    int nanos = 123456789;

    Timestamp timestamp = Timestamp.newBuilder()
        .setSeconds(seconds)
        .setNanos(nanos)
        .build();

    OffsetDateTime expectedDateTime = OffsetDateTime.ofInstant(
        Instant.ofEpochSecond(seconds, nanos),
        ZoneOffset.UTC
    );

    // When
    OffsetDateTime result = mapper.timestampToOffsetDateTime(timestamp);

    // Then
    assertEquals(expectedDateTime, result);

    // Test the reverse mapping
    Timestamp convertedTimestamp = mapper.offsetDateTimeToTimestamp(expectedDateTime);
    assertEquals(seconds, convertedTimestamp.getSeconds());
    assertEquals(nanos, convertedTimestamp.getNanos());
  }
}
