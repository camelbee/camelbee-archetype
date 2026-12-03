#parse("/__dbvendor_variables.vm")
#if( $hasBackendSqlVendor)
#if( $backendSqlVendor != "POSTGRESQL")
SELECT * FROM CAMELBEE_PURCHASES_TABLE_SQL
WHERE SALESCHANNEL = :#${header.salesChannel} AND ID = :#${header.id}
#else
SELECT * FROM CAMELBEE_PURCHASES_TABLE_SQL
WHERE SALESCHANNEL = :#${header.salesChannel} AND ID = CAST(:#${header.id} AS bigint)
#end
#end