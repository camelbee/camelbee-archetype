#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.infra;

import ${package}.config.SharedMapperConfig;
import ${package}.model.domain.Order;
import ${package}.model.domain.OrderItem;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for converting Domain Order/OrderItem to Infra MongoDB Purchase/PurchaseItem and vice versa.
 *
 * @author camelbee
 */
@Mapper(config = SharedMapperConfig.class, collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface MongodbPurchaseMapper {

  // CPD-OFF
  // MongoDB Purchase to Domain Order
  @Mapping(source = "id", target = "id")
  @Mapping(source = "salesChannel", target = "salesChannel")
  @Mapping(source = "status", target = "status", qualifiedByName = "mapStatus")
  @Mapping(source = "purchaseDate", target = "orderDate")
  @Mapping(source = "lastUpdateTimestamp", target = "lastUpdateTimestamp")
  @Mapping(source = "items", target = "items")
  Order mongodbPurchaseToDomainOrder(${package}.model.infra.mongodb.Purchase purchase);

  // Domain Order to MongoDB Purchase
  @Mapping(source = "id", target = "id")
  @Mapping(source = "salesChannel", target = "salesChannel")
  @Mapping(source = "status", target = "status", qualifiedByName = "mapStatus")
  @Mapping(source = "orderDate", target = "purchaseDate", defaultExpression = "java(java.time.LocalDate.now())")
  @Mapping(source = "lastUpdateTimestamp", target = "lastUpdateTimestamp", defaultExpression = "java(java.time.LocalDateTime.now())")
  @Mapping(source = "items", target = "items")
  ${package}.model.infra.mongodb.Purchase domainOrderToMongodbPurchase(Order order);

  // MongoDB PurchaseItem to Domain OrderItem
  @Mapping(source = "id", target = "id")
  @Mapping(source = "productId", target = "productId")
  @Mapping(source = "productName", target = "productName")
  @Mapping(source = "quantity", target = "quantity")
  @Mapping(source = "price", target = "price")
  OrderItem mongodbPurchaseItemToDomainOrderItem(${package}.model.infra.mongodb.PurchaseItem purchaseItem);

  // Domain OrderItem to MongoDB PurchaseItem
  @Mapping(source = "id", target = "id")
  @Mapping(source = "productId", target = "productId")
  @Mapping(source = "productName", target = "productName")
  @Mapping(source = "quantity", target = "quantity")
  @Mapping(source = "price", target = "price")
  ${package}.model.infra.mongodb.PurchaseItem domainOrderItemToMongodbPurchaseItem(OrderItem orderItem);

  // Order List mappings
  List<Order> mongodbPurchasesToDomainOrders(List<${package}.model.infra.mongodb.Purchase> purchases);

  List<${package}.model.infra.mongodb.Purchase> domainOrdersToMongodbPurchases(List<Order> orders);

  // OrderItem List mappings
  List<OrderItem> mongodbToDomainOrderItems(List<${package}.model.infra.mongodb.PurchaseItem> purchaseItems);

  List<${package}.model.infra.mongodb.PurchaseItem> domainToMongodbOrderItems(List<OrderItem> orderItems);

  @Named("mapStatus")
  default Order.StatusEnum mapStatus(String status) {
    return Order.StatusEnum.fromValue(status);
  }

  @Named("mapStatus")
  default String mapStatus(Order.StatusEnum value) {
    return value != null ? value.name() : null;
  }

  // Custom mapping method
  default OffsetDateTime map(LocalDateTime value) {
    return value != null ? value.atOffset(ZoneOffset.UTC) : null;
  }

  default LocalDateTime map(OffsetDateTime value) {
    return value != null ? value.toLocalDateTime() : null;
  }

}
