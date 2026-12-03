#parse("/__dbvendor_variables.vm")
#if( $hasBackendSqlVendor)
#if( $backendSqlVendor == "MARIADB" || $backendSqlVendor == "MYSQL" || $backendSqlVendor == "POSTGRESQL" || $backendSqlVendor == "DB2")
UPDATE CAMELBEE_PURCHASES_TABLE_SQL
SET
   SALESCHANNEL = COALESCE(:#${body.getSalesChannel()},STATUS),
   STATUS = COALESCE(:#${body.getStatus()},STATUS),
   PURCHASEDATE = COALESCE(:#${body.getPurchaseDate()}, CURRENT_DATE),
   LASTUPDATETIMESTAMP = COALESCE(:#${body.getLastUpdateTimestamp()}, CURRENT_TIMESTAMP)
WHERE id = :#${body.getId()}
#elseif( $backendSqlVendor == "MSSQL")
UPDATE CAMELBEE_PURCHASES_TABLE_SQL
SET
   SALESCHANNEL = COALESCE(CAST(:#${body.getSalesChannel()} AS NVARCHAR(255)), SALESCHANNEL),
   STATUS = COALESCE(CAST(:#${body.getStatus()} AS NVARCHAR(20)), STATUS),
   PURCHASEDATE = COALESCE(CAST(:#${body.getPurchaseDate()} AS DATE), CAST(GETDATE() AS DATE)),
   LASTUPDATETIMESTAMP = COALESCE(CAST(:#${body.getLastUpdateTimestamp()} AS DATETIME2), GETDATE())
WHERE id = CAST(:#${body.getId()} AS INT)
#elseif( $backendSqlVendor == "ORACLE")
UPDATE CAMELBEE_PURCHASES_TABLE_SQL
SET
   SALESCHANNEL = NVL(:#${body.getSalesChannel()}, SALESCHANNEL),
   STATUS = NVL(:#${body.getStatus()}, STATUS),
   PURCHASEDATE = NVL(:#${body.getPurchaseDate()}, PURCHASEDATE),
   LASTUPDATETIMESTAMP = NVL(:#${body.getLastUpdateTimestamp()}, SYSTIMESTAMP)
WHERE id = :#${body.getId()}
#end
#end