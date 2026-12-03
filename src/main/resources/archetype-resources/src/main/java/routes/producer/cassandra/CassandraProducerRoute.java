#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "CASSANDRA")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.cassandra;

import static ${package}.constants.Constants.ORIGINAL_SPLIT_ITEM_BODY;

import ${package}.constants.Constants;
import ${package}.exception.GenericExceptionHandler;
#if($backendOperations.contains("LSO") || $backendOperations.contains("GEO"))
import ${package}.mapper.infra.CassandraPurchaseMapper;
#end
#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") ||$backendOperations.contains("UPO")  ||$backendOperations.contains("GEO"))
import ${package}.model.domain.Order;
#end
#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") ||$backendOperations.contains("UPO")  ||$backendOperations.contains("GEO") || $backendOperations.contains("LSO"))
import ${package}.model.infra.cassandra.Purchase;
import ${package}.model.infra.cassandra.PurchaseItem;
#end
#if($backendOperations.contains("GEO"))
import ${package}.exception.DataNotFoundException;
#end
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.camelbee.config.CamelBeeRouteConfigurer;
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
import jakarta.enterprise.context.ApplicationScoped;
#end



/**
 * Cassandra Producer Route.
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
public class CassandraProducerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
#if($backendOperations.contains("LSO") || $backendOperations.contains("GEO"))
  final CassandraPurchaseMapper cassandraPurchaseMapper;
#end

#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") || $backendOperations.contains("UPO") || $backendOperations.contains("DEO") || $backendOperations.contains("GEO"))
  /**
   * Ensures a string ID is in valid UUID format by padding short numeric IDs.
   */
  private String ensureUuidFormat(String id) {
    if (id == null || id.contains("-")) {
      return id;
    }
    try {
      return String.format("00000000-0000-0000-0000-%012d", Long.parseLong(id));
    } catch (NumberFormatException ex) {
      return id;
    }
  }
#end

#if($backendOperations.contains("UPO"))
  /**
   * Helper method to check if purchase item has a valid UUID ID.
   */
  private boolean hasItemId(Exchange exchange) {
    PurchaseItem item = exchange.getIn().getBody(PurchaseItem.class);
    if (item == null || item.getId() == null || item.getId().isBlank()) {
      return false;
    }
    try {
      java.util.UUID.fromString(ensureUuidFormat(item.getId()));
      return true;
    } catch (IllegalArgumentException e) {
      return false;
    }
  }
#end

#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") || $backendOperations.contains("UPO"))
  /**
   * Extracts the list of items from a Purchase object.
   * This method is used with Camel's method() expression for splitting purchase items.
   *
   * <p>Note: This replaces the Simple language expression ${symbol_dollar}{body.getItems()} to avoid:
   * - Reflection overhead and potential issues with Quarkus native compilation
   * - Lack of compile-time type safety
   * - Reduced IDE support (autocomplete, refactoring)
   *
   * <p>Must be public for Quarkus CDI bean method invocation to work properly.
   *
   * @param exchange The Camel exchange containing the Purchase in the message body
   * @return List of PurchaseItem objects from the Purchase
   */
  public List<PurchaseItem> extractItems(Exchange exchange) {
    Purchase purchase = exchange.getProperty("purchase_original", Purchase.class);
    return purchase.getItems();
  }
#end

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

#if($backendOperations.contains("CRO"))
    // CPD-OFF
    from("direct:createOrderCassandra").routeId("createOrderCassandraRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
        .process(e -> {
            Purchase p = e.getIn().getBody(Purchase.class);
            p.setId(ensureUuidFormat(p.getId()));
            if (p.getId() == null || p.getId().isEmpty()) {
                p.setId(java.util.UUID.randomUUID().toString());
            }
            e.setProperty("purchase_id", p.getId());
            e.setProperty("purchase_original", p);
            e.getIn().setBody(java.util.Arrays.asList(
                java.util.UUID.fromString(p.getId()),
                p.getSalesChannel(),
                p.getStatus(),
                p.getPurchaseDate(),
                p.getLastUpdateTimestamp() != null
                    ? p.getLastUpdateTimestamp().atZone(
                        java.time.ZoneId.systemDefault()).toInstant()
                    : null
            ));
        })
        .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
            + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
            + "?cql=INSERT INTO camelbee_purchases_table"
            + " (id,saleschannel,status,purchasedate,lastupdatetimestamp)"
            + " VALUES (?,?,?,?,?)")
        .split(method(this, "extractItems")).stopOnException().synchronous()
        .setProperty(ORIGINAL_SPLIT_ITEM_BODY, body())
        .process(e -> {
            PurchaseItem item = e.getIn().getBody(PurchaseItem.class);
            item.setId(ensureUuidFormat(item.getId()));
            if (item.getId() == null || item.getId().isEmpty()) {
                item.setId(java.util.UUID.randomUUID().toString());
            }
            String purchaseId = e.getProperty("purchase_id", String.class);
            e.getIn().setBody(java.util.Arrays.asList(
                java.util.UUID.fromString(item.getId()),
                java.util.UUID.fromString(purchaseId),
                item.getProductId(),
                item.getProductName(),
                item.getQuantity(),
                item.getPrice()
            ));
        })
        .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
            + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
            + "?cql=INSERT INTO camelbee_purchaseitems_table"
            + " (id,purchaseid,productid,productname,quantity,price)"
            + " VALUES (?,?,?,?,?,?)")
        .end()
        .process(e -> {
            Purchase p = e.getProperty("purchase_original", Purchase.class);
            e.getIn().setBody(p);
        })
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("UPO"))
    from("direct:updateOrderCassandra").routeId("updateOrderCassandraRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
        .process(e -> {
            Purchase p = e.getIn().getBody(Purchase.class);
            p.setId(ensureUuidFormat(p.getId()));
            if (p.getItems() != null) {
                for (PurchaseItem pi : p.getItems()) {
                    pi.setId(ensureUuidFormat(pi.getId()));
                }
            }
            e.setProperty("purchase_id", p.getId());
            e.setProperty("purchase_original", p);
            e.getIn().setBody(java.util.Arrays.asList(
                p.getSalesChannel(),
                p.getStatus(),
                p.getPurchaseDate(),
                p.getLastUpdateTimestamp() != null
                    ? p.getLastUpdateTimestamp().atZone(
                        java.time.ZoneId.systemDefault()).toInstant()
                    : null,
                java.util.UUID.fromString(p.getId())
            ));
        })
        .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
            + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
            + "?cql=UPDATE camelbee_purchases_table"
            + " SET saleschannel=?,status=?,purchasedate=?,lastupdatetimestamp=?"
            + " WHERE id=?")
        .split(method(this, "extractItems")).stopOnException().synchronous()
        .setProperty(ORIGINAL_SPLIT_ITEM_BODY, body())
        .choice()
        .when(this::hasItemId)
        .process(e -> {
            PurchaseItem item = e.getIn().getBody(PurchaseItem.class);
            String purchaseId = e.getProperty("purchase_id", String.class);
            e.getIn().setBody(java.util.Arrays.asList(
                item.getProductId(),
                item.getProductName(),
                item.getQuantity(),
                item.getPrice(),
                java.util.UUID.fromString(purchaseId),
                java.util.UUID.fromString(item.getId())
            ));
        })
        .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
            + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
            + "?cql=UPDATE camelbee_purchaseitems_table"
            + " SET productid=?,productname=?,quantity=?,price=?"
            + " WHERE purchaseid=? AND id=?")
        .otherwise()
        .process(e -> {
            PurchaseItem item = e.getIn().getBody(PurchaseItem.class);
            item.setId(java.util.UUID.randomUUID().toString());
            String purchaseId = e.getProperty("purchase_id", String.class);
            e.getIn().setBody(java.util.Arrays.asList(
                java.util.UUID.fromString(item.getId()),
                java.util.UUID.fromString(purchaseId),
                item.getProductId(),
                item.getProductName(),
                item.getQuantity(),
                item.getPrice()
            ));
        })
        .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
            + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
            + "?cql=INSERT INTO camelbee_purchaseitems_table"
            + " (id,purchaseid,productid,productname,quantity,price)"
            + " VALUES (?,?,?,?,?,?)")
        .end()
        .end()
        .process(e -> {
            Purchase p = e.getProperty("purchase_original", Purchase.class);
            e.getIn().setBody(p);
        })
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end


#if($backendOperations.contains("REO"))
    from("direct:replaceOrderCassandra").routeId("replaceOrderCassandraRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
        .process(e -> {
            Purchase p = e.getIn().getBody(Purchase.class);
            p.setId(ensureUuidFormat(p.getId()));
            e.setProperty("purchase_id", p.getId());
            e.setProperty("purchase_original", p);
            e.getIn().setBody(java.util.Arrays.asList(
                java.util.UUID.fromString(p.getId())
            ));
        })
        .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
            + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
            + "?cql=DELETE FROM camelbee_purchaseitems_table"
            + " WHERE purchaseid=?")
        .process(e -> {
            Purchase p = e.getProperty("purchase_original", Purchase.class);
            e.getIn().setBody(java.util.Arrays.asList(
                p.getSalesChannel(),
                p.getStatus(),
                p.getPurchaseDate(),
                p.getLastUpdateTimestamp() != null
                    ? p.getLastUpdateTimestamp().atZone(
                        java.time.ZoneId.systemDefault()).toInstant()
                    : null,
                java.util.UUID.fromString(p.getId())
            ));
        })
        .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
            + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
            + "?cql=UPDATE camelbee_purchases_table"
            + " SET saleschannel=?,status=?,purchasedate=?,lastupdatetimestamp=?"
            + " WHERE id=?")
        .split(method(this, "extractItems")).stopOnException().synchronous()
        .setProperty(ORIGINAL_SPLIT_ITEM_BODY, body())
        .process(e -> {
            PurchaseItem item = e.getIn().getBody(PurchaseItem.class);
            item.setId(ensureUuidFormat(item.getId()));
            if (item.getId() == null || item.getId().isEmpty()) {
                item.setId(java.util.UUID.randomUUID().toString());
            }
            String purchaseId = e.getProperty("purchase_id", String.class);
            e.getIn().setBody(java.util.Arrays.asList(
                java.util.UUID.fromString(item.getId()),
                java.util.UUID.fromString(purchaseId),
                item.getProductId(),
                item.getProductName(),
                item.getQuantity(),
                item.getPrice()
            ));
        })
        .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
            + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
            + "?cql=INSERT INTO camelbee_purchaseitems_table"
            + " (id,purchaseid,productid,productname,quantity,price)"
            + " VALUES (?,?,?,?,?,?)")
        .end()
        .process(e -> {
            Purchase p = e.getProperty("purchase_original", Purchase.class);
            e.getIn().setBody(p);
        })
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("LSO"))
    // CPD-OFF
    from("direct:listOrdersCassandra").routeId("listOrdersCassandraRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .process(e -> {
            String salesChannel = e.getIn().getHeader("salesChannel", String.class);
            String cursor = e.getIn().getHeader("cursor", String.class);
            Integer pageSize = e.getIn().getHeader("pageSize", Integer.class);
            if (pageSize == null || pageSize <= 0) {
                pageSize = 20;
            }
            // Request one extra to detect if there are more pages
            int fetchSize = pageSize + 1;
            boolean validCursor = false;
            if (cursor != null && !cursor.isEmpty()) {
                try {
                    java.util.UUID cursorUuid = java.util.UUID.fromString(cursor);
                    e.getIn().setBody(java.util.Arrays.asList(salesChannel, cursorUuid, fetchSize));
                    validCursor = true;
                } catch (IllegalArgumentException ex) {
                    log.debug("Invalid cursor format for Cassandra: {}", cursor);
                }
            }
            if (!validCursor) {
                e.setProperty("cassandra_no_cursor", true);
                e.getIn().setBody(java.util.Arrays.asList(salesChannel, fetchSize));
            }
        })
        .choice()
            .when(exchangeProperty("cassandra_no_cursor").isEqualTo(true))
                .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
                    + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
                    + "?cql=SELECT id,saleschannel,status,purchasedate,"
                    + "lastupdatetimestamp FROM camelbee_purchases_table"
                    + " WHERE saleschannel=? LIMIT ? ALLOW FILTERING")
            .otherwise()
                .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
                    + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
                    + "?cql=SELECT id,saleschannel,status,purchasedate,"
                    + "lastupdatetimestamp FROM camelbee_purchases_table"
                    + " WHERE saleschannel=? AND token(id) > token(?)"
                    + " LIMIT ? ALLOW FILTERING")
        .end()
        .process(e -> {
            Integer pageSize = e.getIn().getHeader("pageSize", Integer.class);
            if (pageSize == null || pageSize <= 0) {
                pageSize = 20;
            }
            List<?> rows = e.getIn().getBody(List.class);
            List<Purchase> purchases = new java.util.ArrayList<>();
            if (rows != null) {
                for (Object rowObj : rows) {
                    com.datastax.oss.driver.api.core.cql.Row row = (com.datastax.oss.driver.api.core.cql.Row) rowObj;
                    Purchase p = new Purchase();
                    p.setId(row.getUuid("id") != null ? row.getUuid("id").toString() : null);
                    p.setSalesChannel(row.getString("saleschannel"));
                    p.setStatus(row.getString("status"));
                    p.setPurchaseDate(row.getLocalDate("purchasedate"));
                    p.setLastUpdateTimestamp(row.getInstant("lastupdatetimestamp") != null
                        ? java.time.LocalDateTime.ofInstant(row.getInstant("lastupdatetimestamp"), java.time.ZoneId.systemDefault()) : null);
                    p.setItems(new java.util.ArrayList<>());
                    purchases.add(p);
                }
            }
            boolean hasMore = purchases.size() > pageSize;
            if (hasMore) {
                purchases = purchases.subList(0, pageSize);
            }
            String nextCursor = "";
            if (hasMore && !purchases.isEmpty()) {
                nextCursor = purchases.get(purchases.size() - 1).getId();
            }
            e.getIn().setBody(cassandraPurchaseMapper.cassandraPurchasesToDomainOrders(purchases));
            e.getIn().setHeader("currentPage", e.getIn().getHeader("page"));
            e.getIn().setHeader("totalOrders", purchases.size());
            e.getIn().setHeader("totalPages", 1);
            e.getIn().setHeader("nextCursor", nextCursor);
        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("GEO"))
    from("direct:getOrderCassandra").routeId("getOrderCassandraRoute")
        .process(e -> {
            String id = ensureUuidFormat(e.getIn().getHeader("id", String.class));
            e.setProperty("expected_sales_channel", e.getIn().getHeader("salesChannel", String.class));
            e.getIn().setBody(java.util.Arrays.asList(
                java.util.UUID.fromString(id)
            ));
        })
        .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
            + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
            + "?cql=SELECT id,saleschannel,status,purchasedate,"
            + "lastupdatetimestamp FROM camelbee_purchases_table"
            + " WHERE id=?")
        .process(e -> {
            List<?> rows = e.getIn().getBody(List.class);
            if (rows == null || rows.isEmpty()) {
                throw new DataNotFoundException();
            }
            com.datastax.oss.driver.api.core.cql.Row row = (com.datastax.oss.driver.api.core.cql.Row) rows.get(0);
            // Verify salesChannel matches (Cassandra can only query by partition key, so we filter post-fetch)
            String expectedSalesChannel = e.getProperty("expected_sales_channel", String.class);
            if (expectedSalesChannel != null && !expectedSalesChannel.isEmpty()
                && !expectedSalesChannel.equalsIgnoreCase(row.getString("saleschannel"))) {
                throw new DataNotFoundException();
            }
            Purchase p = new Purchase();
            p.setId(row.getUuid("id") != null ? row.getUuid("id").toString() : null);
            p.setSalesChannel(row.getString("saleschannel"));
            p.setStatus(row.getString("status"));
            p.setPurchaseDate(row.getLocalDate("purchasedate"));
            p.setLastUpdateTimestamp(row.getInstant("lastupdatetimestamp") != null
                ? java.time.LocalDateTime.ofInstant(row.getInstant("lastupdatetimestamp"), java.time.ZoneId.systemDefault()) : null);
            e.setProperty(ORIGINAL_SPLIT_ITEM_BODY, p);
            e.getIn().setBody(java.util.Arrays.asList(
                java.util.UUID.fromString(p.getId())
            ));
        })
        .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
            + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
            + "?cql=SELECT id,purchaseid,productid,productname,"
            + "quantity,price FROM camelbee_purchaseitems_table"
            + " WHERE purchaseid=?")
        .process(e -> {
            Purchase purchase = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, Purchase.class);
            List<?> rows = e.getIn().getBody(List.class);
            List<PurchaseItem> items = new java.util.ArrayList<>();
            if (rows != null) {
                for (Object rowObj : rows) {
                    com.datastax.oss.driver.api.core.cql.Row row = (com.datastax.oss.driver.api.core.cql.Row) rowObj;
                    PurchaseItem item = new PurchaseItem();
                    item.setId(row.getUuid("id") != null ? row.getUuid("id").toString() : null);
                    item.setProductId(row.getString("productid"));
                    item.setProductName(row.getString("productname"));
                    item.setQuantity(row.getInt("quantity"));
                    item.setPrice(row.getBigDecimal("price"));
                    items.add(item);
                }
            }
            purchase.setItems(items);
            e.getIn().setBody(cassandraPurchaseMapper.cassandraPurchaseToDomainOrder(purchase));
        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("DEO"))
    from("direct:deleteOrderCassandra").routeId("deleteOrderCassandraRoute")
        .process(e -> {
            String id = ensureUuidFormat(e.getIn().getHeader("id", String.class));
            e.getIn().setBody(java.util.Arrays.asList(
                java.util.UUID.fromString(id)
            ));
        })
        .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
            + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
            + "?cql=DELETE FROM camelbee_purchaseitems_table"
            + " WHERE purchaseid=?")
        .process(e -> {
            String id = ensureUuidFormat(e.getIn().getHeader("id", String.class));
            e.getIn().setBody(java.util.Arrays.asList(
                java.util.UUID.fromString(id)
            ));
        })
        .to("cql://{{${serviceName.toLowerCase()}.cassandra.contact-points}}"
            + "/{{${serviceName.toLowerCase()}.cassandra.keyspace}}"
            + "?cql=DELETE FROM camelbee_purchases_table WHERE id=?")
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end
  }

}