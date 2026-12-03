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
import java.time.ZoneOffset;
import java.util.List;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for converting Domain Order/OrderItem to Infra Proto Purchase/PurchaseItem and vice versa.
 *
 * @author camelbee
 */
@Mapper(config = SharedMapperConfig.class, collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface ProtoPurchaseMapper {

  // CPD-OFF
  // Proto Purchase to Domain Order
  @Mapping(source = "id", target = "id")
  @Mapping(source = "salesChannel", target = "salesChannel")
  @Mapping(source = "status", target = "status", qualifiedByName = "mapStatus")
  @Mapping(source = "purchaseDate", target = "orderDate",  qualifiedByName = "dateToLocalDate")
  @Mapping(source = "lastUpdateTimestamp", target = "lastUpdateTimestamp", qualifiedByName = "timestampToOffsetDateTime")
  @Mapping(source = "itemsList", target = "items")
  Order protoPurchaseToDomainOrder(${package}.model.infra.proto.Purchase order);

  // Domain Order to Proto Purchase
  @Mapping(source = "id", target = "id")
  @Mapping(source = "salesChannel", target = "salesChannel")
  @Mapping(source = "status", target = "status", qualifiedByName = "mapStatus")
  @Mapping(source = "orderDate", target = "purchaseDate", qualifiedByName = "localDateToDate")
  @Mapping(source = "lastUpdateTimestamp", target = "lastUpdateTimestamp", qualifiedByName = "offsetDateTimeToTimestamp")
  @Mapping(source = "items", target = "itemsList")
  ${package}.model.infra.proto.Purchase domainOrderToProtoPurchase(Order order);

  // Proto PurchaseItem to Domain OrderItem
  @Mapping(source = "id", target = "id")
  @Mapping(source = "productId", target = "productId")
  @Mapping(source = "productName", target = "productName")
  @Mapping(source = "quantity", target = "quantity")
  @Mapping(source = "price", target = "price")
  OrderItem protoPurchaseItemToDomainOrderItem(${package}.model.infra.proto.PurchaseItem orderItem);

  // Domain OrderItem to Proto PurchaseItem
  @Mapping(source = "id", target = "id")
  @Mapping(source = "productId", target = "productId")
  @Mapping(source = "productName", target = "productName")
  @Mapping(source = "quantity", target = "quantity")
  @Mapping(source = "price", target = "price")
  ${package}.model.infra.proto.PurchaseItem domainOrderItemToProtoPurchaseItem(OrderItem orderItem);

  // Order List mappings
  List<Order> protoPurchasesToDomainOrders(List<${package}.model.infra.proto.Purchase> purchases);

  List<${package}.model.infra.proto.Purchase> domainOrdersToProtoPurchases(List<Order> orders);

  // OrderItem List mappings
  List<OrderItem> protoPurchaseItemsToDomainOrderItems(List<${package}.model.infra.proto.PurchaseItem> orderItems);

  List<${package}.model.infra.proto.PurchaseItem> domainOrderItemsToProtoPurchaseItems(List<OrderItem> orderItems);

  @Named("mapStatus")
  default Order.StatusEnum mapStatus(String protoStatus) {
    return Order.StatusEnum.fromValue(protoStatus);
  }

  @Named("mapStatus")
  default String mapStatus(Order.StatusEnum value) {
    return value != null ? value.name() : null;
  }

  /**
   * dateToLocalDate.
   */
  @Named("dateToLocalDate")
  default LocalDate dateToLocalDate(com.google.type.Date date) {
    return LocalDate.of(date.getYear(), date.getMonth(), date.getDay());
  }

  /**
   * localDateToDate.
   */
  @Named("localDateToDate")
  default com.google.type.Date localDateToDate(LocalDate localDate) {
    return com.google.type.Date.newBuilder()
        .setYear(localDate.getYear())
        .setMonth(localDate.getMonthValue())
        .setDay(localDate.getDayOfMonth())
        .build();
  }

  /**
   * timestampToOffsetDateTime.
   */
  @Named("timestampToOffsetDateTime")
  default OffsetDateTime timestampToOffsetDateTime(com.google.protobuf.Timestamp timestamp) {
    return OffsetDateTime.ofInstant(
        Instant.ofEpochSecond(timestamp.getSeconds(), timestamp.getNanos()),
        ZoneOffset.UTC
    );
  }

  /**
   * offsetDateTimeToTimestamp.
   */
  @Named("offsetDateTimeToTimestamp")
  default com.google.protobuf.Timestamp offsetDateTimeToTimestamp(OffsetDateTime offsetDateTime) {
    Instant instant = offsetDateTime.toInstant();
    return com.google.protobuf.Timestamp.newBuilder()
        .setSeconds(instant.getEpochSecond())
        .setNanos(instant.getNano())
        .build();
  }

}
