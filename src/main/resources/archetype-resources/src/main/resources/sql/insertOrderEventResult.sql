#parse("/__dbvendor_variables.vm")
#if( $hasInterfaceSqlVendor)
#if( $interfaceSqlVendor != "POSTGRESQL")
INSERT INTO CAMELBEE_ORDER_EVENTS_OUTBOUND_SQL_RESULT (eventId, eventType, status, error, contentType, payload, createdAt, transactionId)
VALUES  (:#${body.id}, :#${body.eventType}, :#${body.status} , :#${body.error}, :#${body.contentType}, :#${body.payload}, :#${body.createdAt}, :#${body.transactionId})
#else
INSERT INTO CAMELBEE_ORDER_EVENTS_OUTBOUND_SQL_RESULT (eventId, eventType, status, error, contentType, payload, createdAt, transactionId)
VALUES  (CAST(:#${body.id} AS bigint), :#${body.eventType}, :#${body.status} , :#${body.error}, :#${body.contentType}, :#${body.payload}, :#${body.createdAt}, :#${body.transactionId})
#end
#end