#parse("/__dbvendor_variables.vm")
#if( $hasInterfaceSqlVendor)
#if( $interfaceSqlVendor != "POSTGRESQL")
DELETE FROM CAMELBEE_ORDER_EVENTS_OUTBOUND_SQL WHERE id = :#${body.id}
#else
DELETE FROM CAMELBEE_ORDER_EVENTS_OUTBOUND_SQL WHERE id = CAST(:#${body.id} AS bigint)
#end
#end