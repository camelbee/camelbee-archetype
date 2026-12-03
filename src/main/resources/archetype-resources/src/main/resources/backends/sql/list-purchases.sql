#parse("/__dbvendor_variables.vm")
#if( $hasBackendSqlVendor)
#if( $backendSqlVendor == "MARIADB" || $backendSqlVendor == "MYSQL" || $backendSqlVendor == "POSTGRESQL" || $backendSqlVendor == "DB2")
SELECT * FROM CAMELBEE_PURCHASES_TABLE_SQL
WHERE SALESCHANNEL = :#${header.salesChannel}
LIMIT :#${header.pageSize}
OFFSET :#${exchangeProperty.offset}
#elseif( $backendSqlVendor == "MSSQL")
SELECT * FROM CAMELBEE_PURCHASES_TABLE_SQL
WHERE SALESCHANNEL = :#${header.salesChannel}
ORDER BY ID
OFFSET :#${exchangeProperty.offset} ROWS
FETCH NEXT :#${header.pageSize} ROWS ONLY
#elseif( $backendSqlVendor == "ORACLE")
SELECT * FROM (
    SELECT a.*, ROWNUM rnum
    FROM (
        SELECT *
        FROM CAMELBEE_PURCHASES_TABLE_SQL
        WHERE SALESCHANNEL = :#${header.salesChannel}
        ORDER BY ID -- you must specify an order for consistent pagination
    ) a
    WHERE ROWNUM <= :#${exchangeProperty.offset} + :#${header.pageSize}
)
WHERE rnum > :#${exchangeProperty.offset}
#end
#end