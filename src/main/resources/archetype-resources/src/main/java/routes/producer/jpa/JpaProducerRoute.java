#parse("/__dbvendor_variables.vm")
#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "JPA")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.jpa;

import ${package}.constants.Constants;
import ${package}.mapper.infra.JpaPurchaseMapper;
#if($backendOperations.contains("CRO") || $backendOperations.contains("GEO") || $backendOperations.contains("UPO") || $backendOperations.contains("REO"))
import ${package}.model.domain.Order;
#end
#if($backendOperations.contains("UPO"))
import ${package}.model.domain.OrderItem;
#end
#if($backendOperations.contains("CRO") || $backendOperations.contains("UPO") || $backendOperations.contains("REO") || $backendOperations.contains("LSO") )
import ${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase;
#end
#if($backendOperations.contains("UPO") || $backendOperations.contains("REO"))
import ${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase.StatusEnum;
#end
#if($backendOperations.contains("UPO"))
import ${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.PurchaseItem;
#end

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.Exchange;
import org.camelbee.config.CamelBeeRouteConfigurer;
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end


/**
 * Jpa Producer Route.
 *
 * @author camelbee
 */
#if( $framework.equals("SPRINGBOOT"))
@Component
#elseif( $framework.equals("QUARKUS"))
@ApplicationScoped
#end
@RequiredArgsConstructor
@Slf4j
public class JpaProducerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final JpaPurchaseMapper jpaPurchaseMapper;

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

#if($backendOperations.contains("CRO"))
    from("direct:createOrderJpa").routeId("createOrderJpaRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendJpaUsesDefault))
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase")
#else
#if($framework.equals("QUARKUS"))
        .to("jpa-${backendJpaVendor.toLowerCase()}:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase")
#else
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "entityManagerFactory=${symbol_pound}${backendJpaVendor.toLowerCase()}EntityManagerFactory")
#end
#end
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("UPO"))
    from("direct:updateOrderJpa").routeId("updateOrderJpaRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .process(this::setJpaParametersFromOrder)
        // First fetch the existing purchase using named query
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendJpaUsesDefault))
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "namedQuery=Purchase.findPurchaseBySalesChannelAndId&singleResult=true")
#else
#if($framework.equals("QUARKUS"))
        .to("jpa-${backendJpaVendor.toLowerCase()}:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "namedQuery=Purchase.findPurchaseBySalesChannelAndId&singleResult=true")
#else
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "namedQuery=Purchase.findPurchaseBySalesChannelAndId&singleResult=true&"
        + "entityManagerFactory=${symbol_pound}${backendJpaVendor.toLowerCase()}EntityManagerFactory")
#end
#end
        .process(this::updatePurchase)
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendJpaUsesDefault))
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase")
#else
#if($framework.equals("QUARKUS"))
        .to("jpa-${backendJpaVendor.toLowerCase()}:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase")
#else
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "entityManagerFactory=${symbol_pound}${backendJpaVendor.toLowerCase()}EntityManagerFactory")
#end
#end
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("REO"))
    from("direct:replaceOrderJpa").routeId("replaceOrderJpaRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .process(this::setJpaParametersFromOrder)
        // first fetch existing purchase using named query
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendJpaUsesDefault))
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "namedQuery=Purchase.findPurchaseBySalesChannelAndId&singleResult=true")
#else
#if($framework.equals("QUARKUS"))
        .to("jpa-${backendJpaVendor.toLowerCase()}:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "namedQuery=Purchase.findPurchaseBySalesChannelAndId&singleResult=true")
#else
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "namedQuery=Purchase.findPurchaseBySalesChannelAndId&singleResult=true&"
        + "entityManagerFactory=${symbol_pound}${backendJpaVendor.toLowerCase()}EntityManagerFactory")
#end
#end
        .process(this::replacePurchase)
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendJpaUsesDefault))
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase")
#else
#if($framework.equals("QUARKUS"))
        .to("jpa-${backendJpaVendor.toLowerCase()}:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase")
#else
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "entityManagerFactory=${symbol_pound}${backendJpaVendor.toLowerCase()}EntityManagerFactory")
#end
#end
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("LSO"))
    // CPD-OFF
    from("direct:listOrdersJpa").routeId("listOrdersJpaRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .process(e -> {
          // Set query parameters
          Map<String, Object> params = new HashMap<>();
          params.put("salesChannel", e.getIn().getHeader("salesChannel"));
          e.getIn().setHeader("CamelJpaParameters", params);
        })
        // Get total count using named query
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendJpaUsesDefault))
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "namedQuery=Purchase.countPurchasesBySalesChannel&singleResult=true")
#else
#if($framework.equals("QUARKUS"))
        .to("jpa-${backendJpaVendor.toLowerCase()}:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "namedQuery=Purchase.countPurchasesBySalesChannel&singleResult=true")
#else
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "namedQuery=Purchase.countPurchasesBySalesChannel&singleResult=true&"
        + "entityManagerFactory=${symbol_pound}${backendJpaVendor.toLowerCase()}EntityManagerFactory")
#end
#end
        .setProperty("totalPurchases", body())
        .process(exchange -> {
          int page = exchange.getIn().getHeader("page", Integer.class);
          int pageSize = exchange.getIn().getHeader("pageSize", Integer.class);
          int offset = (page - 1) * pageSize;

          // Set JPA pagination headers
          exchange.getIn().setHeader("CamelJpaFirstResult", offset);
          exchange.getIn().setHeader("CamelJpaMaximumResults", pageSize);
        })
        // Fetch paginated purchases using named query
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendJpaUsesDefault))
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "namedQuery=Purchase.findPurchasesBySalesChannel")
#else
#if($framework.equals("QUARKUS"))
        .to("jpa-${backendJpaVendor.toLowerCase()}:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "namedQuery=Purchase.findPurchasesBySalesChannel")
#else
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "namedQuery=Purchase.findPurchasesBySalesChannel&"
        + "entityManagerFactory=${symbol_pound}${backendJpaVendor.toLowerCase()}EntityManagerFactory")
#end
#end
        .process(e -> {
          e.getIn().setBody(jpaPurchaseMapper.jpaPurchasesToDomainOrders((List<Purchase>) e.getIn().getBody()));

          e.getIn().setHeader("currentPage", e.getIn().getHeader("page"));
          e.getIn().setHeader("totalOrders", e.getProperty("totalPurchases"));

          int pageSize = e.getIn().getHeader("pageSize", Integer.class);
          long totalPurchases = e.getProperty("totalPurchases", Long.class);
          long totalPages = (totalPurchases + pageSize - 1) / pageSize;

          e.getIn().setHeader("totalPages", totalPages);
        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("GEO"))
    // CPD-OFF
    from("direct:getOrderJpa").routeId("getOrderJpaRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .process(this::setJpaParametersFromHeaders)
        // Fetch purchase using named query
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendJpaUsesDefault))
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?persistenceUnit=mariadb&"
        + "namedQuery=Purchase.findPurchaseBySalesChannelAndId&singleResult=true")
#else
#if($framework.equals("QUARKUS"))
        .to("jpa-${backendJpaVendor.toLowerCase()}:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?persistenceUnit=mariadb&"
        + "namedQuery=Purchase.findPurchaseBySalesChannelAndId&singleResult=true")
#else
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?persistenceUnit=mariadb&"
        + "namedQuery=Purchase.findPurchaseBySalesChannelAndId&singleResult=true&"
        + "entityManagerFactory=${symbol_pound}${backendJpaVendor.toLowerCase()}EntityManagerFactory")
#end
#end
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("DEO"))
    // CPD-OFF
    from("direct:deleteOrderJpa").routeId("deleteOrderJpaRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .process(this::setJpaParametersFromHeaders)
        // Fetch purchase using named query
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendJpaUsesDefault))
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "namedQuery=Purchase.findPurchaseBySalesChannelAndId&singleResult=true")
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "remove=true")
#else
#if($framework.equals("QUARKUS"))
        .to("jpa-${backendJpaVendor.toLowerCase()}:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "namedQuery=Purchase.findPurchaseBySalesChannelAndId&singleResult=true")
        .to("jpa-${backendJpaVendor.toLowerCase()}:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "remove=true")
#else
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "namedQuery=Purchase.findPurchaseBySalesChannelAndId&singleResult=true&"
        + "entityManagerFactory=${symbol_pound}${backendJpaVendor.toLowerCase()}EntityManagerFactory")
        .to("jpa:${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase?"
        + "remove=true&entityManagerFactory=${symbol_pound}${backendJpaVendor.toLowerCase()}EntityManagerFactory")
#end
#end
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

  }

#if($backendOperations.contains("UPO") || $backendOperations.contains("REO"))
  private void setJpaParametersFromOrder(Exchange exchange) {

    // Set query parameters
    Map<String, Object> params = new HashMap<>();
    params.put("salesChannel", exchange.getIn().getBody(Order.class).getSalesChannel());
    params.put("id", exchange.getIn().getBody(Order.class).getId());
    exchange.getIn().setHeader("CamelJpaParameters", params);
  }
#end

#if($backendOperations.contains("GEO") || $backendOperations.contains("DEO"))
  private void setJpaParametersFromHeaders(Exchange exchange) {

    // Set query parameters
    Map<String, Object> params = new HashMap<>();
    params.put("salesChannel", exchange.getIn().getHeader("salesChannel"));
    params.put("id", exchange.getIn().getHeader("id"));
    exchange.getIn().setHeader("CamelJpaParameters", params);
  }
#end

#if($backendOperations.contains("UPO"))
  private void updatePurchase(Exchange exchange) {
    Purchase existingPurchase = exchange.getIn().getBody(Purchase.class);
    Order updatedOrder = exchange.getProperty(Constants.ORIGINAL_BODY, Order.class);

    // Update only the changed fields (PATCH behavior)
    if (updatedOrder.getStatus() != null) {
      existingPurchase.setStatus(StatusEnum.fromValue(updatedOrder.getStatus().getValue()));
    }

    if (updatedOrder.getOrderDate() != null) {
      existingPurchase.setPurchaseDate(updatedOrder.getOrderDate());
    }
    if (updatedOrder.getLastUpdateTimestamp() != null) {
      existingPurchase.setLastUpdateTimestamp(updatedOrder.getLastUpdateTimestamp().toLocalDateTime());
    }

    // Update items if provided
    if (updatedOrder.getItems() != null && !updatedOrder.getItems().isEmpty()) {
      // Update existing items and add new ones
      for (OrderItem updatedItem : updatedOrder.getItems()) {

        // check if the supplied id is numeric
        Long purchaseId = Optional.ofNullable(updatedItem.getId())
            .filter(id -> id.matches("\\d+"))
            .map(Long::parseLong)
            .orElse(-1L);

        PurchaseItem existingItem = existingPurchase.getItems().stream()
            .filter(item -> purchaseId.equals(item.getId()))
            .findFirst()
            .orElse(null);

        if (existingItem != null) {
          // Update existing item only if new values are provided
          if (updatedItem.getProductName() != null) {
            existingItem.setProductName(updatedItem.getProductName());
          }
          if (updatedItem.getProductId() != null) {
            existingItem.setProductId(updatedItem.getProductId());
          }
          if (updatedItem.getPrice() != null) {
            existingItem.setPrice(updatedItem.getPrice());
          }
          if (updatedItem.getQuantity() != null) {
            existingItem.setQuantity(updatedItem.getQuantity());
          }
        } else {
          PurchaseItem purchaseItem = jpaPurchaseMapper.domainOrderItemToJsonPurchaseItem(updatedItem);
          purchaseItem.setPurchase(existingPurchase);
          // Add new item
          existingPurchase.getItems().add(purchaseItem);
        }
      }
    }

    exchange.getIn().setBody(existingPurchase);
  }
#end

#if($backendOperations.contains("REO"))
  private void replacePurchase(Exchange exchange) {

    Purchase existingPurchase = exchange.getIn().getBody(Purchase.class);
    Order updatedOrder = exchange.getProperty(Constants.ORIGINAL_BODY, Order.class);

    // Update all the fields (PUT behavior)
    if (updatedOrder.getStatus() != null) {
      existingPurchase.setStatus(StatusEnum.fromValue(updatedOrder.getStatus().getValue()));
    } else {
      existingPurchase.setStatus(null);
    }

    existingPurchase.setPurchaseDate(updatedOrder.getOrderDate());

    if (updatedOrder.getLastUpdateTimestamp() != null) {
      existingPurchase.setLastUpdateTimestamp(updatedOrder.getLastUpdateTimestamp().toLocalDateTime());
    } else {
      existingPurchase.setLastUpdateTimestamp(null);
    }

    // remove/delete old items
    existingPurchase.getItems().stream().forEach(p -> p.setPurchase(null));
    existingPurchase.getItems().clear();

    // add new items
    existingPurchase.getItems().addAll(jpaPurchaseMapper.domainToJsonOrderItems(updatedOrder.getItems()));
    existingPurchase.getItems().stream().forEach(p -> {
      // even ids are supplied, they need to be null to create new purchaseItems
      p.setId(null);

      p.setPurchase(existingPurchase);
    });

    exchange.getIn().setBody(existingPurchase);
  }
#end
}
