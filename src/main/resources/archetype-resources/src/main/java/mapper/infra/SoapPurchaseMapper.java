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
import ${package}.model.infra.soap.PurchaseItemList;

/**
 * Mapper for converting Domain Order/OrderItem to Infra Soap Purchase/PurchaseItem and vice versa.
 *
 * @author camelbee
 */
@Mapper(config = SharedMapperConfig.class, collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface SoapPurchaseMapper {

  // Soap Purchase to Domain Order
  @Mapping(source = "id", target = "id")
  @Mapping(source = "salesChannel", target = "salesChannel")
  @Mapping(source = "status", target = "status")
  @Mapping(source = "purchaseDate", target = "orderDate")
  @Mapping(source = "lastUpdateTimestamp", target = "lastUpdateTimestamp")
  @Mapping(source = "items", target = "items")
  Order soapPurchaseToDomainOrder(${package}.model.infra.soap.Purchase purchase);

  // Domain Order to Soap Purchase
  @Mapping(source = "id", target = "id")
  @Mapping(source = "salesChannel", target = "salesChannel")
  @Mapping(source = "status", target = "status")
  @Mapping(source = "orderDate", target = "purchaseDate")
  @Mapping(source = "lastUpdateTimestamp", target = "lastUpdateTimestamp")
  @Mapping(source = "items", target = "items")
  ${package}.model.infra.soap.Purchase domainOrderToSoapPurchase(Order order);

  // Soap PurchaseItem to Domain OrderItem
  @Mapping(source = "id", target = "id")
  @Mapping(source = "productId", target = "productId")
  @Mapping(source = "productName", target = "productName")
  @Mapping(source = "quantity", target = "quantity")
  @Mapping(source = "price", target = "price")
  OrderItem soapPurchaseItemToDomainOrderItem(${package}.model.infra.soap.PurchaseItem purchaseItem);

  // Domain OrderItem to Soap PurchaseItem
  @Mapping(source = "id", target = "id")
  @Mapping(source = "productId", target = "productId")
  @Mapping(source = "productName", target = "productName")
  @Mapping(source = "quantity", target = "quantity")
  @Mapping(source = "price", target = "price")
  ${package}.model.infra.soap.PurchaseItem domainOrderItemToSoapPurchaseItem(OrderItem orderItem);

  // Order List mappings
  List<Order> soapPurchasesToDomainOrders(List<${package}.model.infra.soap.Purchase> orders);

  List<${package}.model.infra.soap.Purchase> domainOrdersToSoapPurchases(List<Order> orders);

  // OrderItem List mappings
  List<OrderItem> soapPurchaseItemsToDomainOrderItems(List<${package}.model.infra.soap.PurchaseItem> orderItems);

  List<${package}.model.infra.soap.PurchaseItem> domainOrderItemsToSoapPurchaseItems(List<OrderItem> orderItems);

  // Custom mapping method
  default OffsetDateTime map(LocalDateTime value) {
    return value != null ? value.atOffset(ZoneOffset.UTC) : null;
  }

  default LocalDateTime map(OffsetDateTime value) {
    return value != null ? value.toLocalDateTime() : null;
  }

  default List<OrderItem> map(PurchaseItemList value) {
    return value != null ? soapPurchaseItemsToDomainOrderItems(value.getItem()) : null;
  }

  /**
   * PurchaseItemList.
   *
   * @param value List OrderItems.
   * @return PurchaseItemList.
   */
  default PurchaseItemList map(List<OrderItem> value) {
    if (value == null) {
      return null;
    }
    PurchaseItemList items = new PurchaseItemList();
    items.getItem().addAll(domainOrderItemsToSoapPurchaseItems(value));
    return items;
  }

}
