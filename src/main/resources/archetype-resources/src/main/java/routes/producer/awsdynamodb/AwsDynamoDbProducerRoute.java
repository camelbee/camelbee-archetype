#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "AWSDYNAMODB")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.awsdynamodb;

import static ${package}.constants.Constants.ORIGINAL_SPLIT_ITEM_BODY;

import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
#if($backendOperations.contains("LSO"))
import software.amazon.awssdk.services.dynamodb.model.Condition;
import software.amazon.awssdk.services.dynamodb.model.ComparisonOperator;
import software.amazon.awssdk.services.dynamodb.model.QueryResponse;
#end
import ${package}.constants.Constants;
import ${package}.exception.GenericExceptionHandler;
#if($backendOperations.contains("LSO") || $backendOperations.contains("GEO"))
import ${package}.mapper.infra.AwsDynamoDbPurchaseMapper;
#end
#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") ||$backendOperations.contains("UPO")  ||$backendOperations.contains("GEO"))
import ${package}.model.domain.Order;
#end
#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") ||$backendOperations.contains("UPO")  ||$backendOperations.contains("GEO") || $backendOperations.contains("LSO"))
import ${package}.model.infra.awsdynamodb.Purchase;
import ${package}.model.infra.awsdynamodb.PurchaseItem;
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
 * DynamoDB Producer Route.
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
public class AwsDynamoDbProducerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
#if($backendOperations.contains("LSO") || $backendOperations.contains("GEO"))
  final AwsDynamoDbPurchaseMapper awsDynamoDbPurchaseMapper;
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

#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") || $backendOperations.contains("UPO"))
  /**
   * Converts a Purchase with its items to a DynamoDB attribute map with embedded items.
   */
  private java.util.Map<String, AttributeValue> purchaseToAttributeMap(Purchase p) {
    java.util.Map<String, AttributeValue> item = new java.util.HashMap<>();
    item.put("id", AttributeValue.builder().s(p.getId()).build());
    item.put("salesChannel", AttributeValue.builder().s(p.getSalesChannel() != null ? p.getSalesChannel() : "").build());
    item.put("status", AttributeValue.builder().s(p.getStatus() != null ? p.getStatus() : "ACTIVE").build());
    if (p.getPurchaseDate() != null) {
      item.put("purchaseDate", AttributeValue.builder().s(p.getPurchaseDate().toString()).build());
    }
    if (p.getLastUpdateTimestamp() != null) {
      item.put("lastUpdateTimestamp", AttributeValue.builder().s(p.getLastUpdateTimestamp().toString()).build());
    }
    // Embed items as a List of Maps
    List<AttributeValue> itemsList = new java.util.ArrayList<>();
    if (p.getItems() != null) {
      for (PurchaseItem pi : p.getItems()) {
        java.util.Map<String, AttributeValue> itemMap = new java.util.HashMap<>();
        itemMap.put("id", AttributeValue.builder().s(pi.getId() != null ? pi.getId() : "").build());
        itemMap.put("productId", AttributeValue.builder().s(pi.getProductId() != null ? pi.getProductId() : "").build());
        itemMap.put("productName", AttributeValue.builder().s(pi.getProductName() != null ? pi.getProductName() : "").build());
        if (pi.getQuantity() != null) {
          itemMap.put("quantity", AttributeValue.builder().n(pi.getQuantity().toString()).build());
        }
        if (pi.getPrice() != null) {
          itemMap.put("price", AttributeValue.builder().n(pi.getPrice().toString()).build());
        }
        itemsList.add(AttributeValue.builder().m(itemMap).build());
      }
    }
    item.put("items", AttributeValue.builder().l(itemsList).build());
    return item;
  }
#end

  @Override
  public void configure() throws Exception {

    camelBeeRouteConfigurer.configureRoute(this);
    errorHandler(noErrorHandler());

#if($backendOperations.contains("CRO"))
    // CPD-OFF
    from("direct:createOrderAwsDynamoDb").routeId("createOrderAwsDynamoDbRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
        .process(e -> {
            Purchase p = e.getIn().getBody(Purchase.class);
            p.setId(ensureUuidFormat(p.getId()));
            if (p.getId() == null || p.getId().isEmpty()) {
                p.setId(java.util.UUID.randomUUID().toString());
            }
            if (p.getItems() != null) {
                for (PurchaseItem pi : p.getItems()) {
                    pi.setId(ensureUuidFormat(pi.getId()));
                    if (pi.getId() == null || pi.getId().isEmpty()) {
                        pi.setId(java.util.UUID.randomUUID().toString());
                    }
                }
            }
            e.getIn().setHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.ITEM, purchaseToAttributeMap(p));
            e.getIn().setBody(null);
        })
        .to("aws2-ddb:{{${serviceName.toLowerCase()}.awsdynamodb.purchases-table}}?operation=PutItem")
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("UPO"))
    from("direct:updateOrderAwsDynamoDb").routeId("updateOrderAwsDynamoDbRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
        .process(e -> {
            Purchase p = e.getIn().getBody(Purchase.class);
            p.setId(ensureUuidFormat(p.getId()));
            if (p.getItems() != null) {
                for (PurchaseItem pi : p.getItems()) {
                    pi.setId(ensureUuidFormat(pi.getId()));
                    if (pi.getId() == null || pi.getId().isEmpty()) {
                        pi.setId(java.util.UUID.randomUUID().toString());
                    }
                }
            }
            e.getIn().setHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.ITEM, purchaseToAttributeMap(p));
            e.getIn().setBody(null);
        })
        .to("aws2-ddb:{{${serviceName.toLowerCase()}.awsdynamodb.purchases-table}}?operation=PutItem")
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end


#if($backendOperations.contains("REO"))
    from("direct:replaceOrderAwsDynamoDb").routeId("replaceOrderAwsDynamoDbRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
        .process(e -> {
            Purchase p = e.getIn().getBody(Purchase.class);
            p.setId(ensureUuidFormat(p.getId()));
            if (p.getItems() != null) {
                for (PurchaseItem pi : p.getItems()) {
                    pi.setId(ensureUuidFormat(pi.getId()));
                    if (pi.getId() == null || pi.getId().isEmpty()) {
                        pi.setId(java.util.UUID.randomUUID().toString());
                    }
                }
            }
            e.getIn().setHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.ITEM, purchaseToAttributeMap(p));
            e.getIn().setBody(null);
        })
        .to("aws2-ddb:{{${serviceName.toLowerCase()}.awsdynamodb.purchases-table}}?operation=PutItem")
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("LSO"))
    // CPD-OFF
    // Uses GSI (salesChannel-id-index) with Query for efficient server-side filtering and pagination.
    // salesChannel is the GSI partition key, id is the sort key — Limit and ExclusiveStartKey work natively.
    from("direct:listOrdersAwsDynamoDb").routeId("listOrdersAwsDynamoDbRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .process(e -> {
            String salesChannel = e.getIn().getHeader("salesChannel", String.class);
            Integer pageSize = e.getIn().getHeader("pageSize", Integer.class);
            if (pageSize == null || pageSize <= 0) {
                pageSize = 20;
            }
            // Specify the GSI to query
            e.getIn().setHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.INDEX_NAME, "salesChannel-id-index");
            // Query GSI by salesChannel (partition key)
            e.getIn().setHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.KEY_CONDITIONS,
                java.util.Map.of("salesChannel",
                    Condition.builder()
                        .comparisonOperator(ComparisonOperator.EQ)
                        .attributeValueList(AttributeValue.builder().s(salesChannel).build())
                        .build()));
            // Request one extra to detect hasMore
            e.getIn().setHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.LIMIT, pageSize + 1);
            // Resume from cursor using ExclusiveStartKey (GSI requires both partition and sort key)
            String cursor = e.getIn().getHeader("cursor", String.class);
            if (cursor != null && !cursor.isEmpty()) {
                e.getIn().setHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.START_KEY,
                    java.util.Map.of(
                        "salesChannel", AttributeValue.builder().s(salesChannel).build(),
                        "id", AttributeValue.builder().s(cursor).build()
                    ));
            }
            e.getIn().setBody(null);
        })
        .to("aws2-ddb:{{${serviceName.toLowerCase()}.awsdynamodb.purchases-table}}?operation=Query")
        .process(e -> {
            Integer pageSize = e.getIn().getHeader("pageSize", Integer.class);
            if (pageSize == null || pageSize <= 0) {
                pageSize = 20;
            }
            Object bodyObj = e.getIn().getBody();
            List<java.util.Map<String, AttributeValue>> items = null;
            if (bodyObj instanceof QueryResponse) {
                items = ((QueryResponse) bodyObj).items();
            } else {
                items = e.getIn().getHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.ITEMS, List.class);
            }
            List<Purchase> purchases = new java.util.ArrayList<>();
            if (items != null) {
                for (java.util.Map<String, AttributeValue> item : items) {
                    purchases.add(attributeMapToPurchase(item));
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
            e.getIn().setBody(awsDynamoDbPurchaseMapper.dynamodbPurchasesToDomainOrders(purchases));
            e.getIn().setHeader("currentPage", e.getIn().getHeader("page"));
            e.getIn().setHeader("totalOrders", (long) purchases.size());
            e.getIn().setHeader("totalPages", 1L);
            e.getIn().setHeader("nextCursor", nextCursor);
        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("GEO"))
    from("direct:getOrderAwsDynamoDb").routeId("getOrderAwsDynamoDbRoute")
        .process(e -> {
            String id = ensureUuidFormat(e.getIn().getHeader("id", String.class));
            e.setProperty("expected_sales_channel", e.getIn().getHeader("salesChannel", String.class));
            java.util.Map<String, AttributeValue> key = new java.util.HashMap<>();
            key.put("id", AttributeValue.builder().s(id).build());
            e.getIn().setHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.KEY, key);
            e.getIn().setBody(null);
        })
        .to("aws2-ddb:{{${serviceName.toLowerCase()}.awsdynamodb.purchases-table}}?operation=GetItem")
        .process(e -> {
            java.util.Map<?, ?> resultItem = e.getIn().getHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.ATTRIBUTES, java.util.Map.class);
            if (resultItem == null || resultItem.isEmpty()) {
                throw new DataNotFoundException();
            }
            Purchase p = attributeMapToPurchase((java.util.Map<String, AttributeValue>) resultItem);
            // Verify salesChannel matches (DynamoDB GetItem uses only partition key, so we filter post-fetch)
            String expectedSalesChannel = e.getProperty("expected_sales_channel", String.class);
            if (expectedSalesChannel != null && !expectedSalesChannel.isEmpty()
                && !expectedSalesChannel.equalsIgnoreCase(p.getSalesChannel())) {
                throw new DataNotFoundException();
            }
            e.getIn().setBody(awsDynamoDbPurchaseMapper.dynamodbPurchaseToDomainOrder(p));
        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("DEO"))
    from("direct:deleteOrderAwsDynamoDb").routeId("deleteOrderAwsDynamoDbRoute")
        .process(e -> {
            String id = ensureUuidFormat(e.getIn().getHeader("id", String.class));
            java.util.Map<String, AttributeValue> key = new java.util.HashMap<>();
            key.put("id", AttributeValue.builder().s(id).build());
            e.getIn().setHeader(org.apache.camel.component.aws2.ddb.Ddb2Constants.KEY, key);
            e.getIn().setBody(null);
        })
        .to("aws2-ddb:{{${serviceName.toLowerCase()}.awsdynamodb.purchases-table}}?operation=DeleteItem")
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end
  }

#if($backendOperations.contains("LSO") || $backendOperations.contains("GEO"))
  private Purchase attributeMapToPurchase(java.util.Map<String, AttributeValue> item) {
    Purchase p = new Purchase();
    if (item.containsKey("id")) {
      p.setId(item.get("id").s());
    }
    if (item.containsKey("salesChannel")) {
      p.setSalesChannel(item.get("salesChannel").s());
    }
    if (item.containsKey("status")) {
      p.setStatus(item.get("status").s());
    }
    if (item.containsKey("purchaseDate")) {
      try {
        p.setPurchaseDate(java.time.LocalDate.parse(item.get("purchaseDate").s()));
      } catch (Exception ex) {
        log.debug("Invalid date format for purchaseDate, skipping", ex);
      }
    }
    if (item.containsKey("lastUpdateTimestamp")) {
      try {
        p.setLastUpdateTimestamp(java.time.LocalDateTime.parse(item.get("lastUpdateTimestamp").s()));
      } catch (Exception ex) {
        log.debug("Invalid datetime format for lastUpdateTimestamp, skipping", ex);
      }
    }
    // Extract embedded items
    if (item.containsKey("items") && item.get("items").l() != null) {
      List<PurchaseItem> purchaseItems = new java.util.ArrayList<>();
      for (AttributeValue itemAttr : item.get("items").l()) {
        java.util.Map<String, AttributeValue> itemMap = itemAttr.m();
        PurchaseItem pi = new PurchaseItem();
        if (itemMap.containsKey("id")) {
          pi.setId(itemMap.get("id").s());
        }
        if (itemMap.containsKey("productId")) {
          pi.setProductId(itemMap.get("productId").s());
        }
        if (itemMap.containsKey("productName")) {
          pi.setProductName(itemMap.get("productName").s());
        }
        if (itemMap.containsKey("quantity")) {
          try {
            pi.setQuantity(Integer.parseInt(itemMap.get("quantity").n()));
          } catch (NumberFormatException ex) {
            log.debug("Invalid number format, skipping", ex);
          }
        }
        if (itemMap.containsKey("price")) {
          try {
            pi.setPrice(new java.math.BigDecimal(itemMap.get("price").n()));
          } catch (NumberFormatException ex) {
            log.debug("Invalid number format, skipping", ex);
          }
        }
        purchaseItems.add(pi);
      }
      p.setItems(purchaseItems);
    }
    return p;
  }
#end

}