#parse("/__dbvendor_variables.vm")
SET FOREIGN_KEY_CHECKS=0;

#if($hasBackendJpaVendor)
#if($backendJpaVendor == "MARIADB")
ALTER TABLE CAMELBEE_PURCHASEITEMS_TABLE_JPA DROP FOREIGN KEY CAMELBEE_PURCHASEITEMS_TABLE_JPA_ibfk_1;
TRUNCATE TABLE CAMELBEE_PURCHASEITEMS_TABLE_JPA;
TRUNCATE TABLE CAMELBEE_PURCHASES_TABLE_JPA;
ALTER TABLE CAMELBEE_PURCHASEITEMS_TABLE_JPA ADD CONSTRAINT CAMELBEE_PURCHASEITEMS_TABLE_JPA_ibfk_1
    FOREIGN KEY (PURCHASE_ID) REFERENCES CAMELBEE_PURCHASES_TABLE_JPA(ID);
ALTER TABLE CAMELBEE_PURCHASES_TABLE_JPA AUTO_INCREMENT=1;
ALTER TABLE CAMELBEE_PURCHASEITEMS_TABLE_JPA AUTO_INCREMENT=1;
#end
#end

#if($hasBackendSqlVendor)
#if($backendSqlVendor == "MARIADB")
ALTER TABLE CAMELBEE_PURCHASEITEMS_TABLE_SQL DROP FOREIGN KEY IF EXISTS CAMELBEE_PURCHASEITEMS_TABLE_SQL_ibfk_1;
TRUNCATE TABLE CAMELBEE_PURCHASEITEMS_TABLE_SQL;
TRUNCATE TABLE CAMELBEE_PURCHASES_TABLE_SQL;
ALTER TABLE CAMELBEE_PURCHASEITEMS_TABLE_SQL ADD CONSTRAINT CAMELBEE_PURCHASEITEMS_TABLE_SQL_ibfk_1
    FOREIGN KEY (PURCHASE_ID) REFERENCES CAMELBEE_PURCHASES_TABLE_SQL(ID);
ALTER TABLE CAMELBEE_PURCHASES_TABLE_SQL AUTO_INCREMENT=1;
ALTER TABLE CAMELBEE_PURCHASEITEMS_TABLE_SQL AUTO_INCREMENT=1;
#end
#end

SET FOREIGN_KEY_CHECKS=1;

#if($hasBackendJpaVendor)
#if($backendJpaVendor == "MARIADB")
INSERT INTO CAMELBEE_PURCHASES_TABLE_JPA
(ID, SALESCHANNEL, STATUS, PURCHASEDATE, LASTUPDATETIMESTAMP) VALUES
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

-- Purchase Items
INSERT INTO CAMELBEE_PURCHASEITEMS_TABLE_JPA
(PRODUCTID, PRODUCTNAME, QUANTITY, PRICE, PURCHASE_ID) VALUES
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
#end
#end


#if($hasBackendSqlVendor)
#if($backendSqlVendor == "MARIADB")
INSERT INTO CAMELBEE_PURCHASES_TABLE_SQL
(ID, SALESCHANNEL, STATUS, PURCHASEDATE, LASTUPDATETIMESTAMP) VALUES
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

-- Purchase Items
INSERT INTO CAMELBEE_PURCHASEITEMS_TABLE_SQL
(PRODUCTID, PRODUCTNAME, QUANTITY, PRICE, PURCHASE_ID) VALUES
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
#end
#end