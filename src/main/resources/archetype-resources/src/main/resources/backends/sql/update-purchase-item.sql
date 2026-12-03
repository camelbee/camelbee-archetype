#parse("/__dbvendor_variables.vm")
#if( $hasBackendSqlVendor)
#if( $backendSqlVendor == "MARIADB" || $backendSqlVendor == "MYSQL" || $backendSqlVendor == "POSTGRESQL" || $backendSqlVendor == "DB2")
UPDATE CAMELBEE_PURCHASEITEMS_TABLE_SQL
SET
   PRODUCTID = COALESCE(:#${body.getProductId()}, PRODUCTID),
   PRODUCTNAME = COALESCE(:#${body.getProductName()}, PRODUCTNAME),
   QUANTITY = COALESCE(:#${body.getQuantity()}, QUANTITY),
   PRICE = COALESCE(:#${body.getPrice()}, PRICE)
WHERE ID = :#${body.getId()}
#elseif( $backendSqlVendor == "MSSQL")
UPDATE CAMELBEE_PURCHASEITEMS_TABLE_SQL
SET
   PRODUCTID = :#${body.getProductId()},
   PRODUCTNAME = :#${body.getProductName()},
   QUANTITY = COALESCE(CAST(:#${body.getQuantity()} AS INT), QUANTITY),
   PRICE = COALESCE(CAST(:#${body.getPrice()} AS DECIMAL(10, 2)), PRICE)
WHERE ID = CAST(:#${body.getId()} AS INT)
#elseif( $backendSqlVendor == "ORACLE")
UPDATE CAMELBEE_PURCHASEITEMS_TABLE_SQL
SET
   PRODUCTID = NVL(:#${body.getProductId()}, PRODUCTID),
   PRODUCTNAME = NVL(:#${body.getProductName()}, PRODUCTNAME),
   QUANTITY = NVL(:#${body.getQuantity()}, QUANTITY),
   PRICE = NVL(:#${body.getPrice()}, PRICE)
WHERE id = :#${body.getId()}
#end
#end