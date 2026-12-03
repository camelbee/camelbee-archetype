#parse("/__dbvendor_variables.vm")
-- First drop the foreign key constraints
DECLARE @constraintName NVARCHAR(128);

#if($hasBackendJpaVendor)
#if($backendJpaVendor == "MSSQL")
-- Find and drop foreign key for CAMELBEE_PURCHASEITEMS_TABLE_JPA
SELECT @constraintName = name
FROM sys.foreign_keys
WHERE parent_object_id = OBJECT_ID('camelbee_user.CAMELBEE_PURCHASEITEMS_TABLE_JPA')
  AND referenced_object_id = OBJECT_ID('camelbee_user.CAMELBEE_PURCHASES_TABLE_JPA');

IF @constraintName IS NOT NULL
    EXEC('ALTER TABLE camelbee_user.CAMELBEE_PURCHASEITEMS_TABLE_JPA DROP CONSTRAINT ' + @constraintName);

-- Now truncate tables
TRUNCATE TABLE camelbee_user.CAMELBEE_PURCHASEITEMS_TABLE_JPA;
TRUNCATE TABLE camelbee_user.CAMELBEE_PURCHASES_TABLE_JPA;

DBCC CHECKIDENT ('camelbee_user.CAMELBEE_PURCHASES_TABLE_JPA', RESEED, 0);
DBCC CHECKIDENT ('camelbee_user.CAMELBEE_PURCHASEITEMS_TABLE_JPA', RESEED, 0);
#end
#end


#if($hasBackendSqlVendor)
#if($backendSqlVendor == "MSSQL")
-- Find and drop foreign key for CAMELBEE_PURCHASEITEMS_TABLE_SQL
SELECT @constraintName = name
FROM sys.foreign_keys
WHERE parent_object_id = OBJECT_ID('camelbee_user.CAMELBEE_PURCHASEITEMS_TABLE_SQL')
  AND referenced_object_id = OBJECT_ID('camelbee_user.CAMELBEE_PURCHASES_TABLE_SQL');

IF @constraintName IS NOT NULL
    EXEC('ALTER TABLE camelbee_user.CAMELBEE_PURCHASEITEMS_TABLE_SQL DROP CONSTRAINT ' + @constraintName);

TRUNCATE TABLE camelbee_user.CAMELBEE_PURCHASEITEMS_TABLE_SQL;
TRUNCATE TABLE camelbee_user.CAMELBEE_PURCHASES_TABLE_SQL;

DBCC CHECKIDENT ('camelbee_user.CAMELBEE_PURCHASES_TABLE_SQL', RESEED, 0);
DBCC CHECKIDENT ('camelbee_user.CAMELBEE_PURCHASEITEMS_TABLE_SQL', RESEED, 0);
#end
#end


#if($hasBackendJpaVendor)
#if($backendJpaVendor == "MSSQL")
-- Enable identity insert to use explicit IDs
SET IDENTITY_INSERT camelbee_user.CAMELBEE_PURCHASES_TABLE_JPA ON;

-- JPA Tables Insert Statements with explicit IDs
-- Purchases
INSERT INTO camelbee_user.CAMELBEE_PURCHASES_TABLE_JPA
(ID, salesChannel, STATUS, purchaseDate, lastUpdateTimestamp) VALUES
(1, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(2, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(3, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(4, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(5, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(6, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(7, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(8, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(9, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(10, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(11, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(12, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02');

-- Turn off identity insert
SET IDENTITY_INSERT camelbee_user.CAMELBEE_PURCHASES_TABLE_JPA OFF;

-- Insert purchase items with hardcoded IDs
INSERT INTO camelbee_user.CAMELBEE_PURCHASEITEMS_TABLE_JPA
(productId, productName, quantity, price, purchase_id) VALUES
('1001', 'Product1001', 1, 10.20, 1),
('1002', 'Product1002', 2, 15.30, 1),
('1003', 'Product1003', 3, 20.40, 1),
('1004', 'Product1004', 4, 25.50, 1),
('1005', 'Product1005', 5, 30.60, 1),

('1001', 'Product1001', 1, 10.20, 2),
('1002', 'Product1002', 2, 15.30, 2),
('1003', 'Product1003', 3, 20.40, 2),
('1004', 'Product1004', 4, 25.50, 2),
('1005', 'Product1005', 5, 30.60, 2),

('1001', 'Product1001', 1, 10.20, 3),
('1002', 'Product1002', 2, 15.30, 3),
('1003', 'Product1003', 3, 20.40, 3),
('1004', 'Product1004', 4, 25.50, 3),
('1005', 'Product1005', 5, 30.60, 3),

('1001', 'Product1001', 1, 10.20, 4),
('1002', 'Product1002', 2, 15.30, 4),
('1003', 'Product1003', 3, 20.40, 4),
('1004', 'Product1004', 4, 25.50, 4),
('1005', 'Product1005', 5, 30.60, 4),

('1001', 'Product1001', 1, 10.20, 5),
('1002', 'Product1002', 2, 15.30, 5),
('1003', 'Product1003', 3, 20.40, 5),
('1004', 'Product1004', 4, 25.50, 5),
('1005', 'Product1005', 5, 30.60, 5),

('1001', 'Product1001', 1, 10.20, 6),
('1002', 'Product1002', 2, 15.30, 6),
('1003', 'Product1003', 3, 20.40, 6),
('1004', 'Product1004', 4, 25.50, 6),
('1005', 'Product1005', 5, 30.60, 6),

('1001', 'Product1001', 1, 10.20, 7),
('1002', 'Product1002', 2, 15.30, 7),
('1003', 'Product1003', 3, 20.40, 7),
('1004', 'Product1004', 4, 25.50, 7),
('1005', 'Product1005', 5, 30.60, 7),

('1001', 'Product1001', 1, 10.20, 8),
('1002', 'Product1002', 2, 15.30, 8),
('1003', 'Product1003', 3, 20.40, 8),
('1004', 'Product1004', 4, 25.50, 8),
('1005', 'Product1005', 5, 30.60, 8),

('1001', 'Product1001', 1, 10.20, 9),
('1002', 'Product1002', 2, 15.30, 9),
('1003', 'Product1003', 3, 20.40, 9),
('1004', 'Product1004', 4, 25.50, 9),
('1005', 'Product1005', 5, 30.60, 9),

('1001', 'Product1001', 1, 10.20, 10),
('1002', 'Product1002', 2, 15.30, 10),
('1003', 'Product1003', 3, 20.40, 10),
('1004', 'Product1004', 4, 25.50, 10),
('1005', 'Product1005', 5, 30.60, 10),

('1001', 'Product1001', 1, 10.20, 11),
('1002', 'Product1002', 2, 15.30, 11),
('1003', 'Product1003', 3, 20.40, 11),
('1004', 'Product1004', 4, 25.50, 11),
('1005', 'Product1005', 5, 30.60, 11),

('1001', 'Product1001', 1, 10.20, 12),
('1002', 'Product1002', 2, 15.30, 12),
('1003', 'Product1003', 3, 20.40, 12),
('1004', 'Product1004', 4, 25.50, 12),
('1005', 'Product1005', 5, 30.60, 12);

-- Recreate the foreign key constraints
ALTER TABLE camelbee_user.CAMELBEE_PURCHASEITEMS_TABLE_JPA
ADD CONSTRAINT FK_PURCHASEITEMS_JPA_PURCHASE_ID
FOREIGN KEY (PURCHASE_ID) REFERENCES camelbee_user.CAMELBEE_PURCHASES_TABLE_JPA(ID);
#end
#end

#if($hasBackendSqlVendor)
#if($backendSqlVendor == "MSSQL")
-- SQL Tables Insert Statements
-- Enable identity insert for SQL table
SET IDENTITY_INSERT camelbee_user.CAMELBEE_PURCHASES_TABLE_SQL ON;

-- Purchases
INSERT INTO camelbee_user.CAMELBEE_PURCHASES_TABLE_SQL
(ID, salesChannel, STATUS, purchaseDate, lastUpdateTimestamp) VALUES
(1, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(2, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(3, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(4, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(5, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(6, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(7, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(8, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(9, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(10, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(11, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02'),
(12, 'ONLINE', 'Pending', '2025-01-22', '2025-01-22 11:41:02');

-- Turn off identity insert
SET IDENTITY_INSERT camelbee_user.CAMELBEE_PURCHASES_TABLE_SQL OFF;

-- Insert purchase items for SQL tables with hardcoded IDs
INSERT INTO camelbee_user.CAMELBEE_PURCHASEITEMS_TABLE_SQL
(productId, productName, quantity, price, purchase_id) VALUES
('1001', 'Product1001', 1, 10.20, 1),
('1002', 'Product1002', 2, 15.30, 1),
('1003', 'Product1003', 3, 20.40, 1),
('1004', 'Product1004', 4, 25.50, 1),
('1005', 'Product1005', 5, 30.60, 1),

('1001', 'Product1001', 1, 10.20, 2),
('1002', 'Product1002', 2, 15.30, 2),
('1003', 'Product1003', 3, 20.40, 2),
('1004', 'Product1004', 4, 25.50, 2),
('1005', 'Product1005', 5, 30.60, 2),

('1001', 'Product1001', 1, 10.20, 3),
('1002', 'Product1002', 2, 15.30, 3),
('1003', 'Product1003', 3, 20.40, 3),
('1004', 'Product1004', 4, 25.50, 3),
('1005', 'Product1005', 5, 30.60, 3),

('1001', 'Product1001', 1, 10.20, 4),
('1002', 'Product1002', 2, 15.30, 4),
('1003', 'Product1003', 3, 20.40, 4),
('1004', 'Product1004', 4, 25.50, 4),
('1005', 'Product1005', 5, 30.60, 4),

('1001', 'Product1001', 1, 10.20, 5),
('1002', 'Product1002', 2, 15.30, 5),
('1003', 'Product1003', 3, 20.40, 5),
('1004', 'Product1004', 4, 25.50, 5),
('1005', 'Product1005', 5, 30.60, 5),

('1001', 'Product1001', 1, 10.20, 6),
('1002', 'Product1002', 2, 15.30, 6),
('1003', 'Product1003', 3, 20.40, 6),
('1004', 'Product1004', 4, 25.50, 6),
('1005', 'Product1005', 5, 30.60, 6),

('1001', 'Product1001', 1, 10.20, 7),
('1002', 'Product1002', 2, 15.30, 7),
('1003', 'Product1003', 3, 20.40, 7),
('1004', 'Product1004', 4, 25.50, 7),
('1005', 'Product1005', 5, 30.60, 7),

('1001', 'Product1001', 1, 10.20, 8),
('1002', 'Product1002', 2, 15.30, 8),
('1003', 'Product1003', 3, 20.40, 8),
('1004', 'Product1004', 4, 25.50, 8),
('1005', 'Product1005', 5, 30.60, 8),

('1001', 'Product1001', 1, 10.20, 9),
('1002', 'Product1002', 2, 15.30, 9),
('1003', 'Product1003', 3, 20.40, 9),
('1004', 'Product1004', 4, 25.50, 9),
('1005', 'Product1005', 5, 30.60, 9),

('1001', 'Product1001', 1, 10.20, 10),
('1002', 'Product1002', 2, 15.30, 10),
('1003', 'Product1003', 3, 20.40, 10),
('1004', 'Product1004', 4, 25.50, 10),
('1005', 'Product1005', 5, 30.60, 10),

('1001', 'Product1001', 1, 10.20, 11),
('1002', 'Product1002', 2, 15.30, 11),
('1003', 'Product1003', 3, 20.40, 11),
('1004', 'Product1004', 4, 25.50, 11),
('1005', 'Product1005', 5, 30.60, 11),

('1001', 'Product1001', 1, 10.20, 12),
('1002', 'Product1002', 2, 15.30, 12),
('1003', 'Product1003', 3, 20.40, 12),
('1004', 'Product1004', 4, 25.50, 12),
('1005', 'Product1005', 5, 30.60, 12);

ALTER TABLE camelbee_user.CAMELBEE_PURCHASEITEMS_TABLE_SQL
ADD CONSTRAINT FK_PURCHASEITEMS_SQL_PURCHASE_ID
FOREIGN KEY (PURCHASE_ID) REFERENCES camelbee_user.CAMELBEE_PURCHASES_TABLE_SQL(ID);
#end
#end
