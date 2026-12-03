#parse("/__dbvendor_variables.vm")
#if( $hasBackendSqlVendor)
#if( $backendSqlVendor != "POSTGRESQL")
DELETE FROM CAMELBEE_PURCHASEITEMS_TABLE_SQL
WHERE PURCHASE_ID IN (
    SELECT ID
    FROM CAMELBEE_PURCHASES_TABLE_SQL
    WHERE SALESCHANNEL = :#${header.salesChannel}
    AND ID = :#${header.id}
)
#else
DELETE FROM CAMELBEE_PURCHASEITEMS_TABLE_SQL
WHERE PURCHASE_ID IN (
    SELECT ID
    FROM CAMELBEE_PURCHASES_TABLE_SQL
    WHERE SALESCHANNEL = :#${header.salesChannel}
    AND ID = CAST(:#${header.id} AS bigint)
)
#end
#end