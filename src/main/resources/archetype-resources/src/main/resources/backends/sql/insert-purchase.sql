#parse("/__dbvendor_variables.vm")
#if( $hasBackendSqlVendor)
#if( $backendSqlVendor == "MARIADB" || $backendSqlVendor == "MYSQL" || $backendSqlVendor == "POSTGRESQL" || $backendSqlVendor == "DB2")
INSERT INTO CAMELBEE_PURCHASES_TABLE_SQL  (
    SALESCHANNEL,
    STATUS,
    PURCHASEDATE,
    LASTUPDATETIMESTAMP
    )
VALUES (
   :#${body.getSalesChannel()},
   :#${body.getStatus()},
   COALESCE(:#${body.getPurchaseDate()}, CURRENT_DATE),
   COALESCE(:#${body.getLastUpdateTimestamp()}, CURRENT_TIMESTAMP)
   )
#elseif( $backendSqlVendor == "MSSQL")
INSERT INTO CAMELBEE_PURCHASES_TABLE_SQL  (
    SALESCHANNEL,
    STATUS,
    PURCHASEDATE,
    LASTUPDATETIMESTAMP
    )
VALUES (
   :#${body.getSalesChannel()},
   :#${body.getStatus()},
    COALESCE(CAST(:#${body.getPurchaseDate()} AS DATE), CAST(GETDATE() AS DATE)),
    COALESCE(CAST(:#${body.getLastUpdateTimestamp()} AS DATETIME2), GETDATE())
   )
#elseif( $backendSqlVendor == "ORACLE")
INSERT INTO CAMELBEE_PURCHASES_TABLE_SQL  (
    ID,
    SALESCHANNEL,
    STATUS,
    PURCHASEDATE,
    LASTUPDATETIMESTAMP
    )
values (
   :#${body.getId()},
   :#${body.getSalesChannel()},
   :#${body.getStatus()},
   NVL(:#${body.getPurchaseDate()}, CURRENT_DATE),
   NVL(:#${body.getLastUpdateTimestamp()}, SYSTIMESTAMP)
   )
#end
#end