-- Create the keyspace
CREATE KEYSPACE IF NOT EXISTS camelbee_database
WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};

USE camelbee_database;

-- Create camelbee_purchases_table
CREATE TABLE IF NOT EXISTS camelbee_purchases_table (
    id UUID PRIMARY KEY,
    saleschannel TEXT,
    status TEXT,
    purchasedate DATE,
    lastupdatetimestamp TIMESTAMP
);

-- Create camelbee_purchaseitems_table
CREATE TABLE IF NOT EXISTS camelbee_purchaseitems_table (
    id UUID,
    purchaseid UUID,
    productid TEXT,
    productname TEXT,
    quantity INT,
    price DECIMAL,
    PRIMARY KEY (purchaseid, id)
);

-- Create camelbee_order_events table (consumer polling)
CREATE TABLE IF NOT EXISTS camelbee_order_events (
    id UUID PRIMARY KEY,
    eventtype TEXT,
    status TEXT,
    contenttype TEXT,
    payload BLOB,
    transactionid TEXT,
    createdat TIMESTAMP
);

-- Create camelbee_order_event_results table (processed events)
CREATE TABLE IF NOT EXISTS camelbee_order_event_results (
    id UUID PRIMARY KEY,
    eventtype TEXT,
    status TEXT,
    contenttype TEXT,
    error TEXT,
    transactionid TEXT,
    processedat TIMESTAMP
);
