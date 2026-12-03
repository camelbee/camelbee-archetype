#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.infra;

import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.NullValueCheckStrategy;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ${package}.config.SharedMapperConfig;
import ${package}.model.domain.Order;
import ${package}.model.domain.OrderItem;

/**
 * Mapper for converting Domain Order/OrderItem to Infra Xml Purchase/PurchaseItem and vice versa.
 *
 * @author camelbee
 */
@Mapper(config = SharedMapperConfig.class, collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface XmlPurchaseMapper {

  // Xml Purchase to Domain Order
  @Mapping(source = "id", target = "id")
  @Mapping(source = "salesChannel", target = "salesChannel")
  @Mapping(source = "status", target = "status")
  @Mapping(source = "purchaseDate", target = "orderDate")
  @Mapping(source = "lastUpdateTimestamp", target = "lastUpdateTimestamp")
  @Mapping(source = "items", target = "items")
  Order xmlPurchaseToDomainOrder(${package}.model.infra.xml.Purchase purchase);

  // Domain Order to Xml Purchase
  @Mapping(source = "id", target = "id")
  @Mapping(source = "salesChannel", target = "salesChannel")
  @Mapping(source = "status", target = "status")
  @Mapping(source = "orderDate", target = "purchaseDate")
  @Mapping(source = "lastUpdateTimestamp", target = "lastUpdateTimestamp")
  @Mapping(source = "items", target = "items")
  ${package}.model.infra.xml.Purchase domainOrderToXmlPurchase(Order order);

  // Xml PurchaseItem to Domain OrderItem
  @Mapping(source = "id", target = "id")
  @Mapping(source = "productId", target = "productId")
  @Mapping(source = "productName", target = "productName")
  @Mapping(source = "quantity", target = "quantity")
  @Mapping(source = "price", target = "price")
  OrderItem xmlPurchaseItemToDomainOrderItem(${package}.model.infra.xml.PurchaseItem purchaseItem);

  // Domain OrderItem to Xml PurchaseItem
  @Mapping(source = "id", target = "id")
  @Mapping(source = "productId", target = "productId")
  @Mapping(source = "productName", target = "productName")
  @Mapping(source = "quantity", target = "quantity")
  @Mapping(source = "price", target = "price")
  ${package}.model.infra.xml.PurchaseItem domainOrderItemToXmlPurchaseItem(OrderItem orderItem);

  // Order List mappings
  List<Order> xmlPurchasesToDomainOrders(List<${package}.model.infra.xml.Purchase> purchases);

  List<${package}.model.infra.xml.Purchase> domainOrdersToXmlPurchases(List<Order> orders);

  // OrderItem List mappings
  List<OrderItem> xmlToDomainOrderItems(List<${package}.model.infra.xml.PurchaseItem> purchaseItems);

  List<${package}.model.infra.xml.PurchaseItem> domainToXmlOrderItems(List<OrderItem> orderItems);

  // Custom mapping method
  default OffsetDateTime map(LocalDateTime value) {
    return value != null ? value.atOffset(ZoneOffset.UTC) : null;
  }

  default LocalDateTime map(OffsetDateTime value) {
    return value != null ? value.toLocalDateTime() : null;
  }

  default List<${package}.model.infra.xml.PurchaseItem> map(${package}.model.infra.xml.Purchase.Items value) {
    return value != null ? value.getItem() : null;
  }

  /**
   * map.
   *
   * @param value The value.
   * @return Order Items.
   */
  default ${package}.model.infra.xml.Purchase.Items map(List<${package}.model.infra.xml.PurchaseItem> value) {
    if (value == null) {
      return null;
    }
    ${package}.model.infra.xml.Purchase.Items items = new ${package}.model.infra.xml.Purchase.Items();
    items.getItem().addAll(value);
    return items;
  }

}
