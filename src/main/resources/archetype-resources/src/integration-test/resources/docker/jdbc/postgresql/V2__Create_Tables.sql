#parse("/__dbvendor_variables.vm")

CREATE SCHEMA IF NOT EXISTS camelbee_user;

-- Set search path to use camelbee_user schema
SET search_path TO camelbee_user;

#if($hasInterfaceJpaVendor)
#if($interfaceJpaVendor == "POSTGRESQL")
CREATE SEQUENCE camelbee_order_events_seq_jpa START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE camelbee_order_results_seq_jpa START WITH 1 INCREMENT BY 1;
#end
#end

#if($hasInterfaceSqlVendor)
#if($interfaceSqlVendor == "POSTGRESQL")
CREATE SEQUENCE camelbee_order_events_seq_sql START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE camelbee_order_results_seq_sql START WITH 1 INCREMENT BY 1;
#end
#end

#if($hasBackendJpaVendor)
#if($backendJpaVendor == "POSTGRESQL")
CREATE SEQUENCE camelbee_purchases_seq_jpa START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE camelbee_items_seq_jpa START WITH 1 INCREMENT BY 1;
#end
#end

#if($hasBackendSqlVendor)
#if($backendSqlVendor == "POSTGRESQL")
CREATE SEQUENCE camelbee_purchases_seq_sql START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE camelbee_items_seq_sql START WITH 1 INCREMENT BY 1;
#end
#end

#if($hasInterfaceJpaVendor)
#if($interfaceJpaVendor == "POSTGRESQL")
CREATE TABLE camelbee_order_events_outbound_jpa (
  id BIGINT DEFAULT nextval('camelbee_order_events_seq_jpa') PRIMARY KEY,
  transactionId VARCHAR(36) NOT NULL,
  eventType VARCHAR(255) NOT NULL,
  status VARCHAR(255) NOT NULL,
  contentType VARCHAR(255) NOT NULL,
  payload BYTEA,
  createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE camelbee_order_events_outbound_jpa_result (
  id BIGINT DEFAULT nextval('camelbee_order_results_seq_jpa') PRIMARY KEY,
  transactionId VARCHAR(36) NOT NULL,
  eventId BIGINT NOT NULL,
  eventType VARCHAR(255) NOT NULL,
  status VARCHAR(255) NOT NULL,
  error VARCHAR(1000),
  contentType VARCHAR(255) NOT NULL,
  payload BYTEA,
  createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  processedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
#end
#end

#if($hasInterfaceSqlVendor)
#if($interfaceSqlVendor == "POSTGRESQL")
CREATE TABLE camelbee_order_events_outbound_sql (
  id BIGINT DEFAULT nextval('camelbee_order_events_seq_sql') PRIMARY KEY,
  transactionId VARCHAR(36) NOT NULL,
  eventType VARCHAR(255) NOT NULL,
  status VARCHAR(255) NOT NULL,
  contentType VARCHAR(255) NOT NULL,
  payload BYTEA,
  createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE camelbee_order_events_outbound_sql_result (
  id BIGINT DEFAULT nextval('camelbee_order_results_seq_sql') PRIMARY KEY,
  transactionId VARCHAR(36) NOT NULL,
  eventId BIGINT NOT NULL,
  eventType VARCHAR(255) NOT NULL,
  status VARCHAR(255) NOT NULL,
  error VARCHAR(1000),
  contentType VARCHAR(255) NOT NULL,
  payload BYTEA,
  createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  processedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
#end
#end

#if($hasBackendJpaVendor)
#if($backendJpaVendor == "POSTGRESQL")
CREATE TABLE camelbee_purchases_table_jpa (
  id BIGINT DEFAULT nextval('camelbee_purchases_seq_jpa') PRIMARY KEY,
  saleschannel VARCHAR(255) NOT NULL,
  status VARCHAR(20),
  purchasedate DATE,
  lastupdatetimestamp TIMESTAMP,
  CONSTRAINT chk_status_jpa CHECK (UPPER(status) IN ('PENDING', 'CONFIRMED', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'COMPLETED', 'CANCELED', 'RETURNED', 'FAILED', 'ON HOLD'))
);

CREATE TABLE camelbee_purchaseitems_table_jpa (
  id BIGINT DEFAULT nextval('camelbee_items_seq_jpa') PRIMARY KEY,
  productid VARCHAR(50),
  productname VARCHAR(50),
  quantity INTEGER,
  price NUMERIC(10,2),
  purchase_id BIGINT,
  CONSTRAINT fk_purchase_jpa FOREIGN KEY (purchase_id) REFERENCES camelbee_purchases_table_jpa(id)
);
#end
#end

#if($hasBackendSqlVendor)
#if($backendSqlVendor == "POSTGRESQL")
CREATE TABLE camelbee_purchases_table_sql (
  id BIGINT DEFAULT nextval('camelbee_purchases_seq_sql') PRIMARY KEY,
  saleschannel VARCHAR(255) NOT NULL,
  status VARCHAR(20),
  purchasedate DATE,
  lastupdatetimestamp TIMESTAMP,
  CONSTRAINT chk_status_sql CHECK (UPPER(status) IN ('PENDING', 'CONFIRMED', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'COMPLETED', 'CANCELED', 'RETURNED', 'FAILED', 'ON HOLD'))
);

CREATE TABLE camelbee_purchaseitems_table_sql (
  id BIGINT DEFAULT nextval('camelbee_items_seq_sql') PRIMARY KEY,
  productid VARCHAR(100),
  productname VARCHAR(100),
  quantity INTEGER,
  price NUMERIC(10,2),
  purchase_id BIGINT,
  CONSTRAINT fk_purchase_sql FOREIGN KEY (purchase_id) REFERENCES camelbee_purchases_table_sql(id)
);
#end
#end