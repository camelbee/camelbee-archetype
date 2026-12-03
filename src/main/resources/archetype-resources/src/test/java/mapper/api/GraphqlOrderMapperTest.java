#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.mapper.api;

import static org.junit.jupiter.api.Assertions.*;

import ${package}.model.domain.Order;
import ${package}.model.domain.Order.StatusEnum;
import ${package}.model.domain.OrderItem;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

/**
 * Unit tests for {@link GraphqlOrderMapper} to verify all mapping scenarios work as expected.
 */
class GraphqlOrderMapperTest {

  private GraphqlOrderMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = Mappers.getMapper(GraphqlOrderMapper.class);
  }

  @Nested
  @DisplayName("Single Object Mapping Tests")
  class SingleObjectMappingTests {

    @Test
    @DisplayName("Should convert GraphQL OrderInput to Domain Order")
    void testOrderInputToDomainOrder() {
      // Given
      ${package}.model.api.graphql.OrderItemInput graphqlItem = new ${package}.model.api.graphql.OrderItemInput();
#if( $framework.equals("SPRINGBOOT"))
      graphqlItem.setId("item1");
      graphqlItem.setProductId("prod1");
      graphqlItem.setProductName("Product 1");
      graphqlItem.setQuantity(10);
      graphqlItem.setPrice(new BigDecimal("99.99"));
#elseif( $framework.equals("QUARKUS"))
      graphqlItem.id = "item1";
      graphqlItem.productId = "prod1";
      graphqlItem.productName = "Product 1";
      graphqlItem.quantity = 10;
      graphqlItem.price = new BigDecimal("99.99");
#end

      ${package}.model.api.graphql.OrderInput graphqlOrderInput = new ${package}.model.api.graphql.OrderInput();
#if( $framework.equals("SPRINGBOOT"))
      graphqlOrderInput.setId("order1");
      graphqlOrderInput.setSalesChannel("Online");
      graphqlOrderInput.setStatus(${package}.model.api.graphql.OrderStatus.COMPLETED);
      graphqlOrderInput.setOrderDate(LocalDate.of(2025, 2, 26));
      graphqlOrderInput.setItems(Collections.singletonList(graphqlItem));
#elseif( $framework.equals("QUARKUS"))
      graphqlOrderInput.id = "order1";
      graphqlOrderInput.salesChannel = "Online";
      graphqlOrderInput.status = ${package}.model.api.graphql.OrderStatus.COMPLETED;
      graphqlOrderInput.orderDate = LocalDate.of(2025, 2, 26);
      graphqlOrderInput.items = Collections.singletonList(graphqlItem);
#end

      // When
      Order domainOrder = mapper.orderInputToDomainOrder(graphqlOrderInput);

      // Then
      assertNotNull(domainOrder);
      assertEquals("order1", domainOrder.getId());
      assertEquals("Online", domainOrder.getSalesChannel());
      assertEquals(Order.StatusEnum.COMPLETED, domainOrder.getStatus());
      assertEquals(LocalDate.of(2025, 2, 26), domainOrder.getOrderDate());

      // And item is correctly mapped
      assertNotNull(domainOrder.getItems());
      assertEquals(1, domainOrder.getItems().size());
      OrderItem mappedItem = domainOrder.getItems().get(0);
      assertEquals("item1", mappedItem.getId());
      assertEquals("prod1", mappedItem.getProductId());
      assertEquals("Product 1", mappedItem.getProductName());
      assertEquals(10, mappedItem.getQuantity());
      assertEquals(99.99, mappedItem.getPrice().doubleValue(), 0.001);
    }

    @Test
    @DisplayName("Should convert Domain Order to GraphQL Order")
    void testDomainToGraphqlOrder() {
      // Given
      OrderItem domainItem = new OrderItem();
      domainItem.setId("item1");
      domainItem.setProductId("prod1");
      domainItem.setProductName("Product 1");
      domainItem.setQuantity(10);
      domainItem.setPrice(new BigDecimal("99.99"));

      Order domainOrder = new Order();
      domainOrder.setId("order1");
      domainOrder.setSalesChannel("Online");
      domainOrder.setStatus(Order.StatusEnum.COMPLETED);
      domainOrder.setOrderDate(LocalDate.of(2025, 2, 26));

      OffsetDateTime updateTime = OffsetDateTime.of(
          2025, 2, 26, 14, 30, 0, 0,
          ZoneOffset.UTC
      );
      domainOrder.setLastUpdateTimestamp(updateTime);

      domainOrder.setItems(Collections.singletonList(domainItem));

      // When
      ${package}.model.api.graphql.Order graphqlOrder = mapper.domainToGraphqlOrder(domainOrder);

      // Then
      assertNotNull(graphqlOrder);
      assertEquals("order1", graphqlOrder.getId());
      assertEquals("Online", graphqlOrder.getSalesChannel());
      assertEquals(${package}.model.api.graphql.OrderStatus.COMPLETED, graphqlOrder.getStatus());
      assertEquals(LocalDate.of(2025, 2, 26), graphqlOrder.getOrderDate());

      // Verify timestamp mapping
      assertNotNull(graphqlOrder.getLastUpdateTimestamp());

      // And item is correctly mapped
      assertNotNull(graphqlOrder.getItems());
      assertEquals(1, graphqlOrder.getItems().size());
      ${package}.model.api.graphql.OrderItem mappedItem = graphqlOrder.getItems().get(0);
      assertEquals("item1", mappedItem.getId());
      assertEquals("prod1", mappedItem.getProductId());
      assertEquals("Product 1", mappedItem.getProductName());
      assertEquals(10, mappedItem.getQuantity());
      assertEquals(new BigDecimal("99.99"), mappedItem.getPrice());
    }

    @Test
    @DisplayName("Should convert GraphQL OrderItemInput to Domain OrderItem")
    void testOrderItemInputToDomainOrderItem() {
      // Given
      ${package}.model.api.graphql.OrderItemInput graphqlItem = new ${package}.model.api.graphql.OrderItemInput();
#if( $framework.equals("SPRINGBOOT"))
      graphqlItem.setId("item1");
      graphqlItem.setProductId("prod1");
      graphqlItem.setProductName("Product 1");
      graphqlItem.setQuantity(10);
      graphqlItem.setPrice(new BigDecimal("99.99"));
#elseif( $framework.equals("QUARKUS"))
      graphqlItem.id = "item1";
      graphqlItem.productId = "prod1";
      graphqlItem.productName = "Product 1";
      graphqlItem.quantity = 10;
      graphqlItem.price = new BigDecimal("99.99");
#end

      // When
      OrderItem domainItem = mapper.orderItemInputToDomainOrderItem(graphqlItem);

      // Then
      assertNotNull(domainItem);
      assertEquals("item1", domainItem.getId());
      assertEquals("prod1", domainItem.getProductId());
      assertEquals("Product 1", domainItem.getProductName());
      assertEquals(10, domainItem.getQuantity());
      assertEquals(99.99, domainItem.getPrice().doubleValue(), 0.001);
    }

    @Test
    @DisplayName("Should convert Domain OrderItem to GraphQL OrderItem")
    void testDomainToGraphqlOrderItem() {
      // Given
      OrderItem domainItem = new OrderItem();
      domainItem.setId("item1");
      domainItem.setProductId("prod1");
      domainItem.setProductName("Product 1");
      domainItem.setQuantity(10);
      domainItem.setPrice(new BigDecimal("99.99"));

      // When
      ${package}.model.api.graphql.OrderItem graphqlItem = mapper.domainToGraphqlOrderItem(domainItem);

      // Then
      assertNotNull(graphqlItem);
      assertEquals("item1", graphqlItem.getId());
      assertEquals("prod1", graphqlItem.getProductId());
      assertEquals("Product 1", graphqlItem.getProductName());
      assertEquals(10, graphqlItem.getQuantity());
      assertEquals(new BigDecimal("99.99"), graphqlItem.getPrice());
    }
  }

  @Nested
  @DisplayName("List Mapping Tests")
  class ListMappingTests {

    @Test
    @DisplayName("Should convert list of GraphQL OrderInputs to Domain Orders")
    void testOrderInputToDomainOrders() {
      // Given
      ${package}.model.api.graphql.OrderInput graphqlOrderInput = new ${package}.model.api.graphql.OrderInput();
#if( $framework.equals("SPRINGBOOT"))
      graphqlOrderInput.setId("order1");
      graphqlOrderInput.setSalesChannel("Online");
      graphqlOrderInput.setStatus(${package}.model.api.graphql.OrderStatus.COMPLETED);
      graphqlOrderInput.setOrderDate(LocalDate.of(2025, 2, 26));
#elseif( $framework.equals("QUARKUS"))
      graphqlOrderInput.id = "order1";
      graphqlOrderInput.salesChannel = "Online";
      graphqlOrderInput.status = ${package}.model.api.graphql.OrderStatus.COMPLETED;
      graphqlOrderInput.orderDate = LocalDate.of(2025, 2, 26);
#end

      List<${package}.model.api.graphql.OrderInput> graphqlOrders = Arrays.asList(graphqlOrderInput, graphqlOrderInput);

      // When
      List<Order> domainOrders = mapper.orderInputToDomainOrders(graphqlOrders);

      // Then
      assertNotNull(domainOrders);
      assertEquals(2, domainOrders.size());

      Order firstOrder = domainOrders.get(0);
      assertEquals("order1", firstOrder.getId());
      assertEquals(Order.StatusEnum.COMPLETED, firstOrder.getStatus());
    }

    @Test
    @DisplayName("Should convert list of Domain Orders to GraphQL Orders")
    void testDomainToGraphqlOrders() {
      // Given
      OrderItem domainItem = new OrderItem();
      domainItem.setId("item1");
      domainItem.setProductId("prod1");
      domainItem.setProductName("Product 1");
      domainItem.setQuantity(10);
      domainItem.setPrice(new BigDecimal("99.99"));

      Order domainOrder = new Order();
      domainOrder.setId("order1");
      domainOrder.setSalesChannel("Online");
      domainOrder.setStatus(StatusEnum.COMPLETED);
      domainOrder.setOrderDate(LocalDate.of(2025, 2, 26));

      OffsetDateTime updateTime = OffsetDateTime.of(
          2025, 2, 26, 14, 30, 0, 0,
          ZoneOffset.UTC
      );
      domainOrder.setLastUpdateTimestamp(updateTime);

      domainOrder.setItems(Collections.singletonList(domainItem));

      List<Order> domainOrders = Arrays.asList(domainOrder, domainOrder);

      // When
      List<${package}.model.api.graphql.Order> graphqlOrders = mapper.domainToGraphqlOrders(domainOrders);

      // Then
      assertNotNull(graphqlOrders);
      assertEquals(2, graphqlOrders.size());

      ${package}.model.api.graphql.Order firstOrder = graphqlOrders.get(0);
      assertEquals("order1", firstOrder.getId());
      assertEquals(${package}.model.api.graphql.OrderStatus.COMPLETED, firstOrder.getStatus());
    }

    @Test
    @DisplayName("Should convert list of GraphQL OrderItemInputs to Domain OrderItems")
    void testOrderItemInputsToDomainOrderItems() {
      // Given
      ${package}.model.api.graphql.OrderItemInput graphqlItem1 = new ${package}.model.api.graphql.OrderItemInput();
#if( $framework.equals("SPRINGBOOT"))
      graphqlItem1.setId("item1");
      graphqlItem1.setProductId("prod1");
      graphqlItem1.setProductName("Product 1");
      graphqlItem1.setQuantity(10);
      graphqlItem1.setPrice(new BigDecimal("99.99"));
#elseif( $framework.equals("QUARKUS"))
      graphqlItem1.id = "item1";
      graphqlItem1.productId = "prod1";
      graphqlItem1.productName = "Product 1";
      graphqlItem1.quantity = 10;
      graphqlItem1.price = new BigDecimal("99.99");
#end

      ${package}.model.api.graphql.OrderItemInput graphqlItem2 = new ${package}.model.api.graphql.OrderItemInput();
#if( $framework.equals("SPRINGBOOT"))
      graphqlItem2.setId("item2");
      graphqlItem2.setProductId("prod2");
      graphqlItem2.setProductName("Product 2");
      graphqlItem2.setQuantity(5);
      graphqlItem2.setPrice(new BigDecimal("49.99"));
#elseif( $framework.equals("QUARKUS"))
      graphqlItem2.id = "item2";
      graphqlItem2.productId = "prod2";
      graphqlItem2.productName = "Product 2";
      graphqlItem2.quantity = 5;
      graphqlItem2.price = new BigDecimal("49.99");
#end

      List<${package}.model.api.graphql.OrderItemInput> graphqlItems = Arrays.asList(graphqlItem1, graphqlItem2);

      // When
      List<OrderItem> domainItems = mapper.orderItemInputsToDomainOrderItems(graphqlItems);

      // Then
      assertNotNull(domainItems);
      assertEquals(2, domainItems.size());
      assertEquals("item1", domainItems.get(0).getId());
      assertEquals("item2", domainItems.get(1).getId());
    }

    @Test
    @DisplayName("Should convert list of Domain OrderItems to GraphQL OrderItems")
    void testDomainToGraphqlOrderItems() {
      // Given
      OrderItem domainItem1 = new OrderItem();
      domainItem1.setId("item1");
      domainItem1.setProductId("prod1");
      domainItem1.setProductName("Product 1");
      domainItem1.setQuantity(10);
      domainItem1.setPrice(new BigDecimal("99.99"));

      OrderItem domainItem2 = new OrderItem();
      domainItem2.setId("item2");
      domainItem2.setProductId("prod2");
      domainItem2.setProductName("Product 2");
      domainItem2.setQuantity(5);
      domainItem2.setPrice(new BigDecimal("49.99"));

      List<OrderItem> domainItems = Arrays.asList(domainItem1, domainItem2);

      // When
      List<${package}.model.api.graphql.OrderItem> graphqlItems = mapper.domainToGraphqlOrderItems(domainItems);

      // Then
      assertNotNull(graphqlItems);
      assertEquals(2, graphqlItems.size());
      assertEquals("item1", graphqlItems.get(0).getId());
      assertEquals("item2", graphqlItems.get(1).getId());
    }
  }

  @Nested
  @DisplayName("Custom Mapping Tests")
  class CustomMappingTests {

    @Test
    @DisplayName("Should map LocalDateTime and OffsetDateTime correctly")
    void testDateTimeMapping() {
      // Given
      LocalDateTime localDateTime = LocalDateTime.of(2025, 2, 26, 14, 30, 0);
      OffsetDateTime offsetDateTime = OffsetDateTime.of(
          2025, 2, 26, 14, 30, 0, 0,
          ZoneOffset.UTC
      );

      // When & Then
      assertEquals(offsetDateTime, mapper.map(localDateTime));
      assertEquals(localDateTime, mapper.map(offsetDateTime));

      // Handle null case
      assertNull(mapper.map((LocalDateTime) null));
      assertNull(mapper.map((OffsetDateTime) null));
    }
  }
}
