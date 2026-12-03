#parse("/__dbvendor_variables.vm")
#if( $hasBackendSqlVendor)
#if( $backendSqlVendor == "MARIADB" || $backendSqlVendor == "MYSQL" || $backendSqlVendor == "DB2"  || $backendSqlVendor == "MSSQL")
INSERT INTO CAMELBEE_PURCHASEITEMS_TABLE_SQL (
    PRODUCTID,
    PRODUCTNAME,
    QUANTITY,
    PRICE,
    PURCHASE_ID
    )
values (
   :#${body.getProductId()},
   :#${body.getProductName()},
   :#${body.getQuantity()},
   :#${body.getPrice()},
   :#${exchangeProperty.purchase_id}
   )
#elseif( $backendSqlVendor == "POSTGRESQL")
INSERT INTO CAMELBEE_PURCHASEITEMS_TABLE_SQL (
    PRODUCTID,
    PRODUCTNAME,
    QUANTITY,
    PRICE,
    PURCHASE_ID
    )
VALUES (
   :#${body.getProductId()},
   :#${body.getProductName()},
   :#${body.getQuantity()},
   :#${body.getPrice()},
   CAST(:#${exchangeProperty.purchase_id} AS bigint)
   )
#elseif( $backendSqlVendor == "ORACLE")
INSERT INTO CAMELBEE_PURCHASEITEMS_TABLE_SQL (
    ID,
    PRODUCTID,
    PRODUCTNAME,
    QUANTITY,
    PRICE,
    PURCHASE_ID
    )
values (
   :#${body.getId()},
   :#${body.getProductId()},
   :#${body.getProductName()},
   :#${body.getQuantity()},
   :#${body.getPrice()},
   :#${exchangeProperty.purchase_id}
   )
#end
#end