#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.infra;

import ${package}.config.SharedMapperConfig;
import ${package}.model.domain.Order;
import ${package}.model.domain.OrderItem;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for converting Domain Order/OrderItem to Infra Avro Purchase/PurchaseItem and vice versa.
 *
 * @author camelbee
 */
@Mapper(config = SharedMapperConfig.class, collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface AvroPurchaseMapper {

  // Avro Purchase to Domain Order
  @Mapping(source = "id", target = "id")
  @Mapping(source = "salesChannel", target = "salesChannel")
  @Mapping(source = "status", target = "status", qualifiedByName = "mapStatus")
  @Mapping(source = "purchaseDate", target = "orderDate")
  @Mapping(source = "lastUpdateTimestamp", target = "lastUpdateTimestamp")
  @Mapping(source = "items", target = "items")
  Order avroPurchaseToDomainOrder(${package}.model.infra.avro.Purchase purchase);

  // Domain Order to Avro Purchase
  @Mapping(source = "id", target = "id")
  @Mapping(source = "salesChannel", target = "salesChannel")
  @Mapping(source = "status", target = "status", qualifiedByName = "mapStatus")
  @Mapping(source = "orderDate", target = "purchaseDate")
  @Mapping(source = "lastUpdateTimestamp", target = "lastUpdateTimestamp")
  @Mapping(source = "items", target = "items")
  ${package}.model.infra.avro.Purchase domainOrderToAvroPurchase(Order order);

  // Avro PurchaseItem to Domain OrderItem
  @Mapping(source = "id", target = "id")
  @Mapping(source = "productId", target = "productId")
  @Mapping(source = "productName", target = "productName")
  @Mapping(source = "quantity", target = "quantity")
  @Mapping(source = "price", target = "price")
  OrderItem avroPurchaseItemToDomainOrderItem(${package}.model.infra.avro.PurchaseItem purchaseItem);

  // Domain OrderItem to Avro PurchaseItem
  @Mapping(source = "id", target = "id")
  @Mapping(source = "productId", target = "productId")
  @Mapping(source = "productName", target = "productName")
  @Mapping(source = "quantity", target = "quantity")
  @Mapping(source = "price", target = "price")
  ${package}.model.infra.avro.PurchaseItem domainOrderItemToAvroPurchaseItem(OrderItem orderItem);

  // Order List mappings
  List<Order> avroPurchasesToDomainOrders(List<${package}.model.infra.avro.Purchase> purchases);

  List<${package}.model.infra.avro.Purchase> domainOrdersToAvroPurchases(List<Order> orders);

  // OrderItem List mappings
  List<OrderItem> avroPurchaseItemsToDomainOrderItems(List<${package}.model.infra.avro.PurchaseItem> purchaseItems);

  List<${package}.model.infra.avro.PurchaseItem> domainOrdersToAvroPurchaseItems(List<OrderItem> orderItems);

  @Named("mapStatus")
  default Order.StatusEnum mapStatus(CharSequence avroStatus) {
    return Order.StatusEnum.fromValue(avroStatus.toString());
  }

  @Named("mapStatus")
  default CharSequence mapStatus(Order.StatusEnum value) {
    return value != null ? value.name() : null;
  }


  default OffsetDateTime map(Instant value) {
    return value != null ? OffsetDateTime.ofInstant(value, ZoneId.systemDefault()) : null;
  }

  default Instant map(OffsetDateTime value) {
    return value != null ? value.toInstant() : null;
  }

  default String map(CharSequence value) {
    return value != null ? value.toString() : null;
  }

  default CharSequence map(String value) {
    return value != null ? value : null;
  }

  /**
   * LocalDate.
   *
   * @param orderDate LocalDate.
   * @return LocalDate.
   */
  default LocalDate map(Integer orderDate) {
    if (orderDate == null) {
      return null;
    }
    return LocalDate.ofEpochDay(orderDate);
  }

  /**
   * LocalDate.
   *
   * @param orderDate LocalDate.
   * @return LocalDate.
   */
  default Integer map(LocalDate orderDate) {
    if (orderDate == null) {
      return null;
    }
    return (int) orderDate.toEpochDay();
  }

  /**
   * LocalDate.
   *
   * @param timestamp LocalDate.
   * @return LocalDate.
   */
  default Instant mapInstant(Long timestamp) {
    if (timestamp == null) {
      return null;
    }
    return Instant.ofEpochMilli(timestamp);
  }

  /**
   * LocalDate.
   *
   * @param timestamp LocalDate.
   * @return LocalDate.
   */
  default Long mapInstant(Instant timestamp) {
    if (timestamp == null) {
      return null;
    }
    return timestamp.toEpochMilli();
  }
}
