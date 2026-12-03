#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.api;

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
import ${package}.model.api.soap.OrderItemList;

/**
 * Mapper for converting Api Soap Order/OrderItem To Domain Order/OrderItem to and vice versa.
 *
 * @author camelbee
 */
@Mapper(config = SharedMapperConfig.class, collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface SoapOrderMapper {

  // CPD-OFF
  // Soap Order to Domain Order
  @Mapping(source = "id", target = "id")
  @Mapping(source = "salesChannel", target = "salesChannel")
  @Mapping(source = "status", target = "status")
  @Mapping(source = "orderDate", target = "orderDate")
  @Mapping(source = "lastUpdateTimestamp", target = "lastUpdateTimestamp")
  @Mapping(source = "items", target = "items")
  Order soapToDomainOrder(${package}.model.api.soap.Order order);

  // Domain Order to Soap Order
  @Mapping(source = "id", target = "id")
  @Mapping(source = "salesChannel", target = "salesChannel")
  @Mapping(source = "status", target = "status")
  @Mapping(source = "orderDate", target = "orderDate")
  @Mapping(source = "lastUpdateTimestamp", target = "lastUpdateTimestamp")
  @Mapping(source = "items", target = "items")
  ${package}.model.api.soap.Order domainToSoapOrder(Order order);

  // Soap OrderItem to Domain OrderItem
  @Mapping(source = "id", target = "id")
  @Mapping(source = "productId", target = "productId")
  @Mapping(source = "productName", target = "productName")
  @Mapping(source = "quantity", target = "quantity")
  @Mapping(source = "price", target = "price")
  OrderItem soapToDomainOrderItem(${package}.model.api.soap.OrderItem orderItem);

  // Domain OrderItem to Soap OrderItem
  @Mapping(source = "id", target = "id")
  @Mapping(source = "productId", target = "productId")
  @Mapping(source = "productName", target = "productName")
  @Mapping(source = "quantity", target = "quantity")
  @Mapping(source = "price", target = "price")
  ${package}.model.api.soap.OrderItem domainToSoapOrderItem(OrderItem orderItem);

  // Order List mappings
  List<Order> soapToDomainOrders(List<${package}.model.api.soap.Order> orders);

  List<${package}.model.api.soap.Order> domainToSoapOrders(List<Order> orders);

  // OrderItem List mappings
  List<OrderItem> soapToDomainOrderItems(List<${package}.model.api.soap.OrderItem> orderItems);

  List<${package}.model.api.soap.OrderItem> domainToSoapOrderItems(List<OrderItem> orderItems);

  // Custom mapping method
  default OffsetDateTime map(LocalDateTime value) {
    return value != null ? value.atOffset(ZoneOffset.UTC) : null;
  }

  default LocalDateTime map(OffsetDateTime value) {
    return value != null ? value.toLocalDateTime() : null;
  }

  default List<OrderItem> map(OrderItemList value) {
    return value != null ? soapToDomainOrderItems(value.getItem()) : null;
  }

  /**
   * OrderItemList.
   *
   * @param value List OrderItems.
   * @return OrderItemList.
   */
  default OrderItemList map(List<OrderItem> value) {
    if (value == null) {
      return null;
    }
    OrderItemList items = new OrderItemList();
    items.getItem().addAll(domainToSoapOrderItems(value));
    return items;
  }

}
