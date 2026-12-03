#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.api;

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
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for converting Api Json Order/OrderItem To Domain Order/OrderItem to and vice versa.
 *
 * @author camelbee
 */
@Mapper(config = SharedMapperConfig.class, collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface GraphqlOrderMapper {

  // CPD-OFF
  // OrderInput to Domain Order
  @Mapping(source = "id", target = "id")
  @Mapping(source = "salesChannel", target = "salesChannel")
  @Mapping(source = "status", target = "status")
  @Mapping(source = "orderDate", target = "orderDate")
  @Mapping(source = "items", target = "items")
  Order orderInputToDomainOrder(${package}.model.api.graphql.OrderInput order);

  // Domain Order to Json Order
  @Mapping(source = "id", target = "id")
  @Mapping(source = "salesChannel", target = "salesChannel")
  @Mapping(source = "status", target = "status")
  @Mapping(source = "orderDate", target = "orderDate")
  @Mapping(source = "lastUpdateTimestamp", target = "lastUpdateTimestamp")
  @Mapping(source = "items", target = "items")
  ${package}.model.api.graphql.Order domainToGraphqlOrder(Order order);

  // Json OrderItem to Domain OrderItem
  @Mapping(source = "id", target = "id")
  @Mapping(source = "productId", target = "productId")
  @Mapping(source = "productName", target = "productName")
  @Mapping(source = "quantity", target = "quantity")
  @Mapping(source = "price", target = "price")
  OrderItem orderItemInputToDomainOrderItem(${package}.model.api.graphql.OrderItemInput orderItem);

  // Domain OrderItem to Json OrderItem
  @Mapping(source = "id", target = "id")
  @Mapping(source = "productId", target = "productId")
  @Mapping(source = "productName", target = "productName")
  @Mapping(source = "quantity", target = "quantity")
  @Mapping(source = "price", target = "price")
  ${package}.model.api.graphql.OrderItem domainToGraphqlOrderItem(OrderItem orderItem);

  // Order List mappings
  List<Order> orderInputToDomainOrders(List<${package}.model.api.graphql.OrderInput> orders);

  List<${package}.model.api.graphql.Order> domainToGraphqlOrders(List<Order> orders);

  // OrderItem List mappings
  List<OrderItem> orderItemInputsToDomainOrderItems(List<${package}.model.api.graphql.OrderItemInput> orderItems);

  List<${package}.model.api.graphql.OrderItem> domainToGraphqlOrderItems(List<OrderItem> orderItems);

  // Custom mapping method
  default OffsetDateTime map(LocalDateTime value) {
    return value != null ? value.atOffset(ZoneOffset.UTC) : null;
  }

  default LocalDateTime map(OffsetDateTime value) {
    return value != null ? value.toLocalDateTime() : null;
  }

}
