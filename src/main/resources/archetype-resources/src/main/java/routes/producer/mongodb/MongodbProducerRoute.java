#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "MONGODB")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.mongodb;

import static ${package}.constants.Constants.ORIGINAL_SPLIT_ITEM_BODY;

import ${package}.constants.Constants;
import ${package}.exception.GenericExceptionHandler;
#if($backendOperations.contains("LSO") || $backendOperations.contains("GEO"))
import ${package}.mapper.infra.MongodbPurchaseMapper;
#end
#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") ||$backendOperations.contains("UPO")  ||$backendOperations.contains("GEO"))
import ${package}.model.domain.Order;
#end
#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") ||$backendOperations.contains("UPO")  ||$backendOperations.contains("GEO") || $backendOperations.contains("LSO"))
import ${package}.model.infra.mongodb.Purchase;
import ${package}.model.infra.mongodb.PurchaseItem;
#end
#if($backendOperations.contains("GEO"))
import ${package}.exception.DataNotFoundException;
#end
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
 * MongoDB Producer Route.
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
public class MongodbProducerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
#if($backendOperations.contains("LSO") || $backendOperations.contains("GEO"))
  final MongodbPurchaseMapper mongodbPurchaseMapper;
#end

#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") || $backendOperations.contains("UPO") || $backendOperations.contains("DEO") || $backendOperations.contains("GEO"))
  /**
   * Ensures a string ID is in valid ObjectId format (24 hex chars) by padding short numeric IDs.
   */
  private String ensureObjectIdFormat(String id) {
    if (id == null || id.length() >= 24) {
      return id;
    }
    try {
      return String.format("%024d", Long.parseLong(id));
    } catch (NumberFormatException ex) {
      return id;
    }
  }
#end

#if($backendOperations.contains("UPO"))
  /**
   * Helper method to check if purchase item has an ID.
   */
  private boolean hasItemId(Exchange exchange) {
    PurchaseItem item = exchange.getIn().getBody(PurchaseItem.class);
    return item != null && item.getId() != null && !item.getId().isEmpty();
  }
#end

#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") || $backendOperations.contains("UPO"))
  /**
   * Extracts the list of items from a Purchase object.
   * This method is used with Camel's method() expression for splitting purchase items.
   *
   * <p>Note: This replaces the Simple language expression ${body.getItems()} to avoid:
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
    Purchase purchase = exchange.getIn().getBody(Purchase.class);
    return purchase.getItems();
  }
#end

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

#if($backendOperations.contains("CRO"))
    // CPD-OFF
    from("direct:createOrderMongoDb").routeId("createOrderMongoDbRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
        .process(e -> {
            Purchase p = e.getIn().getBody(Purchase.class);
            p.setId(ensureObjectIdFormat(p.getId()));
            if (p.getId() == null || p.getId().isEmpty()) {
                p.setId(new org.bson.types.ObjectId().toString());
            }
            e.setProperty("purchase_id", p.getId());
            // Build MongoDB document for purchase (without items, stored separately)
            org.bson.Document doc = new org.bson.Document()
                .append("_id", new org.bson.types.ObjectId(p.getId()))
                .append("salesChannel", p.getSalesChannel())
                .append("status", p.getStatus() != null ? p.getStatus() : "ACTIVE")
                .append("purchaseDate", p.getPurchaseDate() != null ? p.getPurchaseDate().toString() : null)
                .append("lastUpdateTimestamp", p.getLastUpdateTimestamp() != null ? p.getLastUpdateTimestamp().toString() : null)
                .append("items", java.util.Collections.emptyList());
            e.getIn().setBody(doc);
        })
        .to("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}&collection={{${serviceName.toLowerCase()}.mongodb.purchases-collection}}&operation=insert")
        .process(e -> {
            // restore purchase to body for split
            Purchase p = e.getProperty(Constants.ORIGINAL_BODY, Purchase.class);
            if (p == null) {
                p = new Purchase();
            }
            e.getIn().setBody(p);
        })
        .split(method(this, "extractItems")).stopOnException().synchronous()
        .setProperty(ORIGINAL_SPLIT_ITEM_BODY, body())
        .process(e -> {
            PurchaseItem item = e.getIn().getBody(PurchaseItem.class);
            item.setId(ensureObjectIdFormat(item.getId()));
            if (item.getId() == null || item.getId().isEmpty()) {
                item.setId(new org.bson.types.ObjectId().toString());
            }
            String purchaseId = e.getProperty("purchase_id", String.class);
            org.bson.Document itemDoc = new org.bson.Document()
                .append("_id", new org.bson.types.ObjectId(item.getId()))
                .append("purchaseId", purchaseId)
                .append("productId", item.getProductId())
                .append("productName", item.getProductName())
                .append("quantity", item.getQuantity())
                .append("price", item.getPrice());
            // Add item to purchase's items array via update
            org.bson.Document filter = new org.bson.Document("_id", new org.bson.types.ObjectId(purchaseId));
            org.bson.Document update = new org.bson.Document("$push", new org.bson.Document("items", itemDoc));
            e.getIn().setBody(java.util.Arrays.asList(filter, update));
        })
        .to("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}&collection={{${serviceName.toLowerCase()}.mongodb.purchases-collection}}&operation=update")
        .end()
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("UPO"))
    from("direct:updateOrderMongoDb").routeId("updateOrderMongoDbRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
        .process(e -> {
            Purchase p = e.getIn().getBody(Purchase.class);
            String purchaseId = ensureObjectIdFormat(e.getIn().getHeader("id", String.class));
            String salesChannel = e.getIn().getHeader("salesChannel", String.class);
            if (purchaseId == null && p.getId() != null) {
                purchaseId = ensureObjectIdFormat(p.getId());
            }
            e.setProperty("purchase_id", purchaseId);
            // Build update document for purchase fields
            org.bson.Document filter = new org.bson.Document("_id", new org.bson.types.ObjectId(purchaseId))
                .append("salesChannel", salesChannel);
            org.bson.Document setFields = new org.bson.Document()
                .append("status", p.getStatus())
                .append("purchaseDate", p.getPurchaseDate() != null ? p.getPurchaseDate().toString() : null)
                .append("lastUpdateTimestamp", p.getLastUpdateTimestamp() != null ? p.getLastUpdateTimestamp().toString() : null);
            org.bson.Document update = new org.bson.Document("$set", setFields);
            e.getIn().setBody(java.util.Arrays.asList(filter, update));
        })
        .to("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}&collection={{${serviceName.toLowerCase()}.mongodb.purchases-collection}}&operation=update")
        .process(e -> {
            Purchase p = e.getProperty(Constants.ORIGINAL_BODY, Purchase.class);
            e.getIn().setBody(p);
        })
        .split(method(this, "extractItems")).stopOnException().synchronous()
        .setProperty(ORIGINAL_SPLIT_ITEM_BODY, body())
        .choice()
        .when(this::hasItemId)
        .process(e -> {
            PurchaseItem item = e.getIn().getBody(PurchaseItem.class);
            item.setId(ensureObjectIdFormat(item.getId()));
            String purchaseId = e.getProperty("purchase_id", String.class);
            org.bson.Document filter = new org.bson.Document("_id", new org.bson.types.ObjectId(purchaseId))
                .append("items._id", new org.bson.types.ObjectId(item.getId()));
            org.bson.Document setFields = new org.bson.Document()
                .append("items.$.productId", item.getProductId())
                .append("items.$.productName", item.getProductName())
                .append("items.$.quantity", item.getQuantity())
                .append("items.$.price", item.getPrice());
            org.bson.Document update = new org.bson.Document("$set", setFields);
            e.getIn().setBody(java.util.Arrays.asList(filter, update));
        })
        .to("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}&collection={{${serviceName.toLowerCase()}.mongodb.purchases-collection}}&operation=update")
        .otherwise()
        .process(e -> {
            PurchaseItem item = e.getIn().getBody(PurchaseItem.class);
            item.setId(ensureObjectIdFormat(item.getId()));
            if (item.getId() == null || item.getId().isEmpty()) {
                item.setId(new org.bson.types.ObjectId().toString());
            }
            String purchaseId = e.getProperty("purchase_id", String.class);
            org.bson.Document itemDoc = new org.bson.Document()
                .append("_id", new org.bson.types.ObjectId(item.getId()))
                .append("purchaseId", purchaseId)
                .append("productId", item.getProductId())
                .append("productName", item.getProductName())
                .append("quantity", item.getQuantity())
                .append("price", item.getPrice());
            org.bson.Document filter = new org.bson.Document("_id", new org.bson.types.ObjectId(purchaseId));
            org.bson.Document update = new org.bson.Document("$push", new org.bson.Document("items", itemDoc));
            e.getIn().setBody(java.util.Arrays.asList(filter, update));
        })
        .to("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}&collection={{${serviceName.toLowerCase()}.mongodb.purchases-collection}}&operation=update")
        .end()
        .end()
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end


#if($backendOperations.contains("REO"))
    from("direct:replaceOrderMongoDb").routeId("replaceOrderMongoDbRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
        .process(e -> {
            Purchase p = e.getIn().getBody(Purchase.class);
            String purchaseId = ensureObjectIdFormat(e.getIn().getHeader("id", String.class));
            if (purchaseId == null && p.getId() != null) {
                purchaseId = ensureObjectIdFormat(p.getId());
            }
            e.setProperty("purchase_id", purchaseId);
            // Replace the entire purchase document (clear items then re-add via save/upsert by _id)
            org.bson.Document replacement = new org.bson.Document()
                .append("_id", new org.bson.types.ObjectId(purchaseId))
                .append("salesChannel", p.getSalesChannel())
                .append("status", p.getStatus() != null ? p.getStatus() : "ACTIVE")
                .append("purchaseDate", p.getPurchaseDate() != null ? p.getPurchaseDate().toString() : null)
                .append("lastUpdateTimestamp", p.getLastUpdateTimestamp() != null ? p.getLastUpdateTimestamp().toString() : null)
                .append("items", java.util.Collections.emptyList());
            e.getIn().setBody(replacement);
        })
        .to("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}&collection={{${serviceName.toLowerCase()}.mongodb.purchases-collection}}&operation=save")
        .process(e -> {
            Purchase p = e.getProperty(Constants.ORIGINAL_BODY, Purchase.class);
            e.getIn().setBody(p);
        })
        .split(method(this, "extractItems")).stopOnException().synchronous()
        .setProperty(ORIGINAL_SPLIT_ITEM_BODY, body())
        .process(e -> {
            PurchaseItem item = e.getIn().getBody(PurchaseItem.class);
            item.setId(ensureObjectIdFormat(item.getId()));
            if (item.getId() == null || item.getId().isEmpty()) {
                item.setId(new org.bson.types.ObjectId().toString());
            }
            String purchaseId = e.getProperty("purchase_id", String.class);
            org.bson.Document itemDoc = new org.bson.Document()
                .append("_id", new org.bson.types.ObjectId(item.getId()))
                .append("purchaseId", purchaseId)
                .append("productId", item.getProductId())
                .append("productName", item.getProductName())
                .append("quantity", item.getQuantity())
                .append("price", item.getPrice());
            org.bson.Document filter = new org.bson.Document("_id", new org.bson.types.ObjectId(purchaseId));
            org.bson.Document update = new org.bson.Document("$push", new org.bson.Document("items", itemDoc));
            e.getIn().setBody(java.util.Arrays.asList(filter, update));
        })
        .to("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}&collection={{${serviceName.toLowerCase()}.mongodb.purchases-collection}}&operation=update")
        .end()
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("LSO"))
    // CPD-OFF
    from("direct:listOrdersMongoDb").routeId("listOrdersMongoDbRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .process(e -> {
            String salesChannel = e.getIn().getHeader("salesChannel", String.class);
            String cursor = e.getIn().getHeader("cursor", String.class);
            Integer pageSize = e.getIn().getHeader("pageSize", Integer.class);
            if (pageSize == null || pageSize <= 0) {
                pageSize = 20;
            }
            org.bson.Document query = new org.bson.Document("salesChannel", salesChannel);
            if (cursor != null && !cursor.isEmpty()) {
                try {
                    query.append("_id", new org.bson.Document("$gt", new org.bson.types.ObjectId(cursor)));
                } catch (IllegalArgumentException ex) {
                    // Invalid cursor format, ignore and return first page
                    log.debug("Invalid cursor format for MongoDB: {}", cursor);
                }
            }
            e.getIn().setBody(query);
            e.getIn().setHeader("CamelMongoDbSortBy", new org.bson.Document("_id", 1));
            // Request one extra to detect if there are more pages
            e.getIn().setHeader("CamelMongoDbLimit", pageSize + 1);
        })
        .to("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}&collection={{${serviceName.toLowerCase()}.mongodb.purchases-collection}}&operation=findAll")
        .process(e -> {
            Integer pageSize = e.getIn().getHeader("pageSize", Integer.class);
            if (pageSize == null || pageSize <= 0) {
                pageSize = 20;
            }
            List<?> docs = e.getIn().getBody(List.class);
            List<Purchase> purchases = new java.util.ArrayList<>();
            if (docs != null) {
                for (Object obj : docs) {
                    purchases.add(documentToPurchase((org.bson.Document) obj));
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
            e.getIn().setBody(mongodbPurchaseMapper.mongodbPurchasesToDomainOrders(purchases));
            e.getIn().setHeader("currentPage", e.getIn().getHeader("page"));
            e.getIn().setHeader("totalOrders", (long) purchases.size());
            e.getIn().setHeader("totalPages", 1L);
            e.getIn().setHeader("nextCursor", nextCursor);
        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("GEO"))
    from("direct:getOrderMongoDb").routeId("getOrderMongoDbRoute")
        .process(e -> {
            String id = ensureObjectIdFormat(e.getIn().getHeader("id", String.class));
            String salesChannel = e.getIn().getHeader("salesChannel", String.class);
            org.bson.Document query = new org.bson.Document("_id", new org.bson.types.ObjectId(id))
                .append("salesChannel", salesChannel);
            e.getIn().setBody(query);
        })
        .to("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}&collection={{${serviceName.toLowerCase()}.mongodb.purchases-collection}}&operation=findOneByQuery")
        .process(e -> {
            org.bson.Document doc = e.getIn().getBody(org.bson.Document.class);
            if (doc == null) {
                throw new DataNotFoundException();
            }
            Purchase p = documentToPurchase(doc);
            e.getIn().setBody(mongodbPurchaseMapper.mongodbPurchaseToDomainOrder(p));
        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("DEO"))
    from("direct:deleteOrderMongoDb").routeId("deleteOrderMongoDbRoute")
        .process(e -> {
            String id = ensureObjectIdFormat(e.getIn().getHeader("id", String.class));
            String salesChannel = e.getIn().getHeader("salesChannel", String.class);
            org.bson.Document filter = new org.bson.Document("_id", new org.bson.types.ObjectId(id))
                .append("salesChannel", salesChannel);
            e.getIn().setBody(filter);
        })
        .to("mongodb:mongoBean?database={{${serviceName.toLowerCase()}.mongodb.database}}&collection={{${serviceName.toLowerCase()}.mongodb.purchases-collection}}&operation=remove")
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end
  }

#if($backendOperations.contains("GEO") || $backendOperations.contains("LSO"))
  private Purchase documentToPurchase(org.bson.Document doc) {
    Purchase p = new Purchase();
    Object idObj = doc.get("_id");
    p.setId(idObj != null ? idObj.toString() : null);
    p.setSalesChannel(doc.getString("salesChannel"));
    p.setStatus(doc.getString("status"));
    String purchaseDate = doc.getString("purchaseDate");
    p.setPurchaseDate(purchaseDate != null ? java.time.LocalDate.parse(purchaseDate) : null);
    String lastUpdate = doc.getString("lastUpdateTimestamp");
    p.setLastUpdateTimestamp(lastUpdate != null ? java.time.LocalDateTime.parse(lastUpdate) : null);
    List<?> itemDocs = doc.getList("items", org.bson.Document.class);
    if (itemDocs != null) {
      List<PurchaseItem> items = new java.util.ArrayList<>();
      for (Object itemObj : itemDocs) {
        org.bson.Document itemDoc = (org.bson.Document) itemObj;
        PurchaseItem item = new PurchaseItem();
        Object itemIdObj = itemDoc.get("_id");
        item.setId(itemIdObj != null ? itemIdObj.toString() : null);
        item.setProductId(itemDoc.getString("productId"));
        item.setProductName(itemDoc.getString("productName"));
        item.setQuantity(itemDoc.getInteger("quantity"));
        Object priceObj = itemDoc.get("price");
        item.setPrice(priceObj instanceof java.math.BigDecimal ? (java.math.BigDecimal) priceObj :
                      priceObj != null ? new java.math.BigDecimal(priceObj.toString()) : null);
        items.add(item);
      }
      p.setItems(items);
    }
    return p;
  }
#end

}
