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

/**
 * Mapper for converting Api Xml Order/OrderItem To Domain Order/OrderItem to and vice versa.
 *
 * @author camelbee
 */
@Mapper(config = SharedMapperConfig.class, collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface XmlOrderMapper {

  // CPD-OFF
  // Xml Order to Domain Order
  @Mapping(source = "id", target = "id")
  @Mapping(source = "salesChannel", target = "salesChannel")
  @Mapping(source = "status", target = "status")
  @Mapping(source = "orderDate", target = "orderDate")
  @Mapping(source = "lastUpdateTimestamp", target = "lastUpdateTimestamp")
  @Mapping(source = "items", target = "items")
  Order xmlToDomainOrder(${package}.model.api.xml.Order order);

  // Domain Order to Xml Order
  @Mapping(source = "id", target = "id")
  @Mapping(source = "salesChannel", target = "salesChannel")
  @Mapping(source = "status", target = "status")
  @Mapping(source = "orderDate", target = "orderDate")
  @Mapping(source = "lastUpdateTimestamp", target = "lastUpdateTimestamp")
  @Mapping(source = "items", target = "items")
  ${package}.model.api.xml.Order domainToXmlOrder(Order order);

  // Xml OrderItem to Domain OrderItem
  @Mapping(source = "id", target = "id")
  @Mapping(source = "productId", target = "productId")
  @Mapping(source = "productName", target = "productName")
  @Mapping(source = "quantity", target = "quantity")
  @Mapping(source = "price", target = "price")
  OrderItem xmlToDomainOrderItem(${package}.model.api.xml.OrderItem orderItem);

  // Domain OrderItem to Xml OrderItem
  @Mapping(source = "id", target = "id")
  @Mapping(source = "productId", target = "productId")
  @Mapping(source = "productName", target = "productName")
  @Mapping(source = "quantity", target = "quantity")
  @Mapping(source = "price", target = "price")
  ${package}.model.api.xml.OrderItem domainToXmlOrderItem(OrderItem orderItem);

  // Order List mappings
  List<Order> xmlToDomainOrders(List<${package}.model.api.xml.Order> orders);

  List<${package}.model.api.xml.Order> domainToXmlOrders(List<Order> orders);

  // OrderItem List mappings
  List<OrderItem> xmlToDomainOrderItems(List<${package}.model.api.xml.OrderItem> orderItems);

  List<${package}.model.api.xml.OrderItem> domainToXmlOrderItems(List<OrderItem> orderItems);

  // Custom mapping method
  default OffsetDateTime map(LocalDateTime value) {
    return value != null ? value.atOffset(ZoneOffset.UTC) : null;
  }

  default LocalDateTime map(OffsetDateTime value) {
    return value != null ? value.toLocalDateTime() : null;
  }

  default List<${package}.model.api.xml.OrderItem> map(${package}.model.api.xml.Order.Items value) {
    return value != null ? value.getItem() : null;
  }

  /**
   * map.
   *
   * @param value The value.
   * @return Order Items.
   */
  default ${package}.model.api.xml.Order.Items map(List<${package}.model.api.xml.OrderItem> value) {
    if (value == null) {
      return null;
    }
    ${package}.model.api.xml.Order.Items items = new ${package}.model.api.xml.Order.Items();
    items.getItem().addAll(value);
    return items;
  }

}
