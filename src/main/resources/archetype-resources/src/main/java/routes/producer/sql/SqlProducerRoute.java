#parse("/__dbvendor_variables.vm")
#parse("/__backend_details_operations.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backend = "SQL")
#set($backendDetails = "#getBackendDetails($backend)")
#set($backendOperations = "#getBackendOperations($backend)")
package ${package}.routes.producer.sql;

import static ${package}.constants.Constants.ORIGINAL_SPLIT_ITEM_BODY;

import ${package}.constants.Constants;
import ${package}.exception.GenericExceptionHandler;
import ${package}.mapper.infra.SqlPurchaseMapper;
#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") ||$backendOperations.contains("UPO")  ||$backendOperations.contains("GEO"))
import ${package}.model.domain.Order;
#end
#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") ||$backendOperations.contains("UPO")  ||$backendOperations.contains("GEO") || $backendOperations.contains("LSO"))
import ${package}.model.infra.sql.Purchase;
import ${package}.model.infra.sql.PurchaseItem;
#end
#if($backendOperations.contains("GEO"))
import ${package}.exception.DataNotFoundException;
#end
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.sql.SqlConstants;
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
public class SqlProducerRoute extends RouteBuilder {

  final CamelBeeRouteConfigurer camelBeeRouteConfigurer;
  final SqlPurchaseMapper sqlPurchaseMapper;

#if($backendOperations.contains("UPO"))
  /**
   * Helper method to check if purchase item has an ID.
   */
  private boolean hasItemId(Exchange exchange) {
    PurchaseItem item = exchange.getIn().getBody(PurchaseItem.class);
    return item != null && item.getId() != null;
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
    from("direct:createOrderSql").routeId("createOrderSqlRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
#if( $backendSqlVendor == "MARIADB" || $backendSqlVendor == "MYSQL" || $backendSqlVendor == "POSTGRESQL" || $backendSqlVendor == "DB2"  || $backendSqlVendor == "MSSQL")
        .setHeader(SqlConstants.SQL_RETRIEVE_GENERATED_KEYS,constant(true))
#end
#if( $backendSqlVendor == "ORACLE")
       .setProperty(Constants.ORIGINAL_ROUTE_BODY, body())
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/select-purchase-seq-nextvalue.sql")
#else
        .to("sql:classpath:backends/sql/select-purchase-seq-nextvalue.sql?dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
        .process(e -> {
          Purchase purchase = e.getProperty(Constants.ORIGINAL_ROUTE_BODY, Purchase.class);
          purchase.setId(getGeneratedId(e));
          e.getIn().setBody(purchase);
          e.setProperty("purchase_id", purchase.getId());
        })
#end
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/insert-purchase.sql")
#else
        .to("sql:classpath:backends/sql/insert-purchase.sql?dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
#if( $backendSqlVendor == "MARIADB" ||  $backendSqlVendor == "MYSQL" ||  $backendSqlVendor == "POSTGRESQL" || $backendSqlVendor == "DB2"  || $backendSqlVendor == "MSSQL")
        .process(e -> {
          Long generatedOrderId = getGeneratedId(e);
          e.getIn().getBody(Purchase.class).setId(generatedOrderId);
          e.setProperty("purchase_id",generatedOrderId);
        })
#end
        .split(method(this, "extractItems")).stopOnException().synchronous()
        .setProperty(ORIGINAL_SPLIT_ITEM_BODY, body())
#if( $backendSqlVendor == "ORACLE")
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/select-purchase-item-seq-nextvalue.sql")
#else
        .to("sql:classpath:backends/sql/select-purchase-item-seq-nextvalue.sql?dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
        .process(e -> {
          PurchaseItem purchaseItem = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, PurchaseItem.class);
          purchaseItem.setId(getGeneratedId(e));
          e.getIn().setBody(purchaseItem);
        })
 #end
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/insert-purchase-item.sql")
#else
        .to("sql:classpath:backends/sql/insert-purchase-item.sql?dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
#if( $backendSqlVendor == "MARIADB" ||  $backendSqlVendor == "MYSQL" ||  $backendSqlVendor == "POSTGRESQL" || $backendSqlVendor == "DB2"  || $backendSqlVendor == "MSSQL")
        .process(e -> {
          e.getIn().getBody(PurchaseItem.class).setId(getGeneratedId(e));
        })
#end
        .end()
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("UPO"))
    from("direct:updateOrderSql").routeId("updateOrderSqlRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/update-purchase.sql")
#else
        .to("sql:classpath:backends/sql/update-purchase.sql?dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
        .process(e -> {
          e.setProperty("purchase_id",e.getIn().getBody(Purchase.class).getId());
        })
#if( $backendSqlVendor == "MARIADB" ||  $backendSqlVendor == "MYSQL" ||  $backendSqlVendor == "POSTGRESQL" || $backendSqlVendor == "DB2"  || $backendSqlVendor == "MSSQL")
        .setHeader(SqlConstants.SQL_RETRIEVE_GENERATED_KEYS,constant(true))
#end
        .split(method(this, "extractItems")).stopOnException().synchronous()
        .setProperty(ORIGINAL_SPLIT_ITEM_BODY, body())
        .choice()
        .when(this::hasItemId)
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/update-purchase-item.sql")
#else
        .to("sql:classpath:backends/sql/update-purchase-item.sql?dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
        .otherwise()
#if( $backendSqlVendor == "ORACLE")
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/select-purchase-item-seq-nextvalue.sql")
#else
        .to("sql:classpath:backends/sql/select-purchase-item-seq-nextvalue.sql?dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
        .process(e -> {
          PurchaseItem purchaseItem = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, PurchaseItem.class);
          purchaseItem.setId(getGeneratedId(e));
          e.getIn().setBody(purchaseItem);
        })
#end
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/insert-purchase-item.sql")
#else
        .to("sql:classpath:backends/sql/insert-purchase-item.sql?dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
#if( $backendSqlVendor == "MARIADB" || $backendSqlVendor == "MYSQL" || $backendSqlVendor == "POSTGRESQL" || $backendSqlVendor == "DB2"  || $backendSqlVendor == "MSSQL")
       .process(e -> {
        e.getIn().getBody(PurchaseItem.class).setId(getGeneratedId(e));
        })
#end
        .end()
        .end()
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end


#if($backendOperations.contains("REO"))
    from("direct:replaceOrderSql").routeId("replaceOrderSqlRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
        .convertBodyTo(Purchase.class)
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/delete-purchase-items-with-body.sql")
        .to("sql:classpath:backends/sql/replace-purchase.sql")
#else
        .to("sql:classpath:backends/sql/delete-purchase-items-with-body.sql?dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
        .to("sql:classpath:backends/sql/replace-purchase.sql?dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
        .process(e -> {
          e.setProperty("purchase_id", e.getIn().getBody(Order.class).getId());
        })
#if( $backendSqlVendor == "MARIADB" ||  $backendSqlVendor == "MYSQL" ||  $backendSqlVendor == "POSTGRESQL" || $backendSqlVendor == "DB2"  || $backendSqlVendor == "MSSQL")
        .setHeader(SqlConstants.SQL_RETRIEVE_GENERATED_KEYS,constant(true))
#end
        .split(method(this, "extractItems")).stopOnException().synchronous()
        .setProperty(ORIGINAL_SPLIT_ITEM_BODY, body())
#if( $backendSqlVendor == "ORACLE")
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/select-purchase-item-seq-nextvalue.sql")
#else
        .to("sql:classpath:backends/sql/select-purchase-item-seq-nextvalue.sql?dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
        .process(e -> {
          PurchaseItem purchaseItem = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, PurchaseItem.class);
          purchaseItem.setId(getGeneratedId(e));
          e.getIn().setBody(purchaseItem);
        })
#end
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/insert-purchase-item.sql")
#else
        .to("sql:classpath:backends/sql/insert-purchase-item.sql?dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
#if( $backendSqlVendor == "MARIADB" ||  $backendSqlVendor == "MYSQL" ||  $backendSqlVendor == "POSTGRESQL" || $backendSqlVendor == "DB2"  || $backendSqlVendor == "MSSQL")
        .process(e -> {
            e.getIn().getBody(PurchaseItem.class).setId(getGeneratedId(e));
          })
#end
        .end()
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("LSO"))
    // CPD-OFF
    from("direct:listOrdersSql").routeId("listOrdersSqlRoute")
        .setBody(exchangeProperty(Constants.ORIGINAL_BODY))
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/list-purchases-count.sql?outputType=SelectOne")
#else
        .to("sql:classpath:backends/sql/list-purchases-count.sql?outputType=SelectOne&dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
        .setProperty("totalPurchases", body())
        .process(exchange -> {
          int page = exchange.getIn().getHeader("page", Integer.class);
          int pageSize = exchange.getIn().getHeader("pageSize", Integer.class);
          int offset = (page - 1)  * pageSize;
          // Set the integer values back to the headers
          exchange.getIn().setHeader("page", page);
          exchange.getIn().setHeader("pageSize", pageSize);
          exchange.setProperty("offset", offset);
        })
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/list-purchases.sql?outputType=SelectList"
        + " &outputClass=${package}.model.infra.sql.Purchase")
#else
        .to("sql:classpath:backends/sql/list-purchases.sql?outputType=SelectList"
            + " &outputClass=${package}.model.infra.sql.Purchase&dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
        .split(body())
        .setProperty(ORIGINAL_SPLIT_ITEM_BODY, body())
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/list-purchase-items.sql?outputType=SelectList"
        + "&outputClass=${package}.model.infra.sql.PurchaseItem")
#else
        .to("sql:classpath:backends/sql/list-purchase-items.sql?outputType=SelectList"
        + "&outputClass=${package}.model.infra.sql.PurchaseItem&dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
        .process(e -> {
          Purchase purchase =
              e.getProperty(ORIGINAL_SPLIT_ITEM_BODY, Purchase.class);
          purchase.setItems((List<PurchaseItem>)e.getIn().getBody());
        })
        .end()
        .process(e -> {
          e.getIn().setBody(sqlPurchaseMapper.sqlPurchasesToDomainOrders((List<Purchase>)e.getIn().getBody()));

          e.getIn().setHeader("currentPage",e.getIn().getHeader("page"));
          e.getIn().setHeader("totalOrders",e.getProperty("totalPurchases"));

          int pageSize = e.getIn().getHeader("pageSize", Integer.class);
          long totalPurchases = e.getProperty("totalPurchases",Long.class);
          long totalPages = (totalPurchases + pageSize - 1) / pageSize;

          e.getIn().setHeader("totalPages", totalPages);

        })
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("GEO"))
    from("direct:getOrderSql").routeId("getOrderSqlRoute")
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/get-purchase.sql?outputType=SelectOne"
        + "&outputClass=${package}.model.infra.sql.Purchase")
#else
          .to("sql:classpath:backends/sql/get-purchase.sql?outputType=SelectOne"
        + "&outputClass=${package}.model.infra.sql.Purchase&dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
        .process(e -> {
          if(e.getIn().getBody() == null)
          {
            throw new DataNotFoundException();
          }
        })
        .setProperty(ORIGINAL_SPLIT_ITEM_BODY, body())
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/list-purchase-items.sql?outputType=SelectList"
        + "&outputClass=${package}.model.infra.sql.PurchaseItem")
#else
          .to("sql:classpath:backends/sql/list-purchase-items.sql?outputType=SelectList"
        + "&outputClass=${package}.model.infra.sql.PurchaseItem&dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
        .process(e -> {
          Purchase purchase = e.getProperty(ORIGINAL_SPLIT_ITEM_BODY,
              Purchase.class);
          purchase.setItems((List<PurchaseItem>) e.getIn().getBody());
          //set Purchase back to body
          e.getIn().setBody(purchase);
        })
        .convertBodyTo(Order.class)
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end

#if($backendOperations.contains("DEO"))
    from("direct:deleteOrderSql").routeId("deleteOrderSqlRoute")
#if($uniqueVendorsCount == 1 || ( $framework.equals("QUARKUS") && $backendSqlUsesDefault))
        .to("sql:classpath:backends/sql/delete-purchase-items-with-header.sql")
        .to("sql:classpath:backends/sql/delete-purchase.sql")
#else
        .to("sql:classpath:backends/sql/delete-purchase-items-with-header.sql?dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
        .to("sql:classpath:backends/sql/delete-purchase.sql?dataSource=${symbol_pound}${backendSqlVendor.toLowerCase()}DataSource")
#end
        .setProperty(Constants.ACTUAL_RESPONSE_BODY, body());
#end
  }

#if($backendOperations.contains("CRO") || $backendOperations.contains("REO") || $backendOperations.contains("UPO"))
  private Long getGeneratedId(Exchange exchange)
  {
#if( $backendSqlVendor == "MARIADB" ||  $backendSqlVendor == "MYSQL" ||  $backendSqlVendor == "POSTGRESQL" || $backendSqlVendor == "DB2"  || $backendSqlVendor == "MSSQL")
    List<Map<String, Object>> generatedKeys = exchange.getIn().getHeader(SqlConstants.SQL_GENERATED_KEYS_DATA, List.class);
    if (generatedKeys != null && !generatedKeys.isEmpty()) {
#if( $backendSqlVendor == "MARIADB")
      return ((BigInteger) generatedKeys.get(0).get("insert_id")).longValue();
#elseif( $backendSqlVendor == "MYSQL")
      return ((BigInteger) generatedKeys.get(0).get("GENERATED_KEY")).longValue();
#elseif( $backendSqlVendor == "MSSQL")
      return ((BigDecimal) generatedKeys.get(0).get("GENERATED_KEYS")).longValue();
#elseif($backendSqlVendor == "POSTGRESQL")
      return  (Long) generatedKeys.get(0).get("id");
#elseif($backendSqlVendor == "DB2")
      return ((Integer) generatedKeys.get(0).get("ID")).longValue();
#end
    }
#elseif( $backendSqlVendor == "ORACLE" )
    List<?> resultList = exchange.getIn().getBody(List.class);

    if (resultList != null && !resultList.isEmpty()) {
      Map<?, ?> resultMap = (Map<?, ?>) resultList.get(0);
      BigDecimal nextVal = (BigDecimal) resultMap.get("NEXTVAL");
      return nextVal.longValue();
    }
#end
    // Handle the case where no result was returned
    return null;

  }
#end

}
