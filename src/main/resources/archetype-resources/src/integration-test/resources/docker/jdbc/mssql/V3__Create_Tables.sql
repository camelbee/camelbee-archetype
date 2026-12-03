#parse("/__dbvendor_variables.vm")
USE CAMELBEE_DATABASE;
GO

#if($hasInterfaceJpaVendor)
#if($interfaceJpaVendor == "MSSQL")
CREATE TABLE camelbee_user.camelbee_order_events_outbound_jpa (
    id INT IDENTITY(1,1) PRIMARY KEY,
    transactionId NVARCHAR(36) NOT NULL,
    eventType NVARCHAR(255) NOT NULL,
    status NVARCHAR(255) NOT NULL,
    contentType NVARCHAR(255) NOT NULL,
    payload VARBINARY(MAX),
    createdAt DATETIME2 DEFAULT SYSDATETIME()
);

CREATE TABLE camelbee_user.camelbee_order_events_outbound_jpa_result (
    id INT IDENTITY(1,1) PRIMARY KEY,
    transactionId NVARCHAR(36) NOT NULL,
    eventId INT NOT NULL,
    eventType NVARCHAR(255) NOT NULL,
    status NVARCHAR(255) NOT NULL,
    error NVARCHAR(1000),
    contentType NVARCHAR(255) NOT NULL,
    payload VARBINARY(MAX),
    createdAt DATETIME2 DEFAULT SYSDATETIME(),
    processedAt DATETIME2 DEFAULT SYSDATETIME()
);
#end
#end

#if($hasInterfaceSqlVendor)
#if($interfaceSqlVendor == "MSSQL")
CREATE TABLE camelbee_user.camelbee_order_events_outbound_sql (
    id INT IDENTITY(1,1) PRIMARY KEY,
    transactionId NVARCHAR(36) NOT NULL,
    eventType NVARCHAR(255) NOT NULL,
    status NVARCHAR(255) NOT NULL,
    contentType NVARCHAR(255) NOT NULL,
    payload VARBINARY(MAX),
    createdAt DATETIME2 DEFAULT SYSDATETIME()
);

CREATE TABLE camelbee_user.camelbee_order_events_outbound_sql_result (
    id INT IDENTITY(1,1) PRIMARY KEY,
    transactionId NVARCHAR(36) NOT NULL,
    eventId INT NOT NULL,
    eventType NVARCHAR(255) NOT NULL,
    status NVARCHAR(255) NOT NULL,
    error NVARCHAR(1000),
    contentType NVARCHAR(255) NOT NULL,
    payload VARBINARY(MAX),
    createdAt DATETIME2 DEFAULT SYSDATETIME(),
    processedAt DATETIME2 DEFAULT SYSDATETIME()
);
#end
#end

#if($hasBackendJpaVendor)
#if($backendJpaVendor == "MSSQL")
CREATE TABLE camelbee_user.camelbee_purchases_table_jpa (
    id INT IDENTITY(1,1) PRIMARY KEY,
    salesChannel NVARCHAR(255),
    status NVARCHAR(20) CHECK (status IN ('Pending', 'Confirmed', 'Processing', 'Shipped', 'Delivered', 'Completed', 'Canceled', 'Returned', 'Failed', 'On Hold')),
    purchaseDate DATE DEFAULT CAST(GETDATE() AS DATE),
    lastUpdateTimestamp DATETIME2 DEFAULT SYSDATETIME()
);

CREATE TABLE camelbee_user.camelbee_purchaseitems_table_jpa (
    id INT IDENTITY(1,1) PRIMARY KEY,
    productId NVARCHAR(50),
    productName NVARCHAR(50),
    quantity INT,
    price DECIMAL(10, 2),
    purchase_id INT FOREIGN KEY REFERENCES camelbee_user.camelbee_purchases_table_jpa(id)
);
#end
#end

#if($hasBackendSqlVendor)
#if($backendSqlVendor == "MSSQL")
CREATE TABLE camelbee_user.camelbee_purchases_table_sql (
    id INT IDENTITY(1,1) PRIMARY KEY,
    salesChannel NVARCHAR(255),
    status NVARCHAR(20) CHECK (status IN ('Pending', 'Confirmed', 'Processing', 'Shipped', 'Delivered', 'Completed', 'Canceled', 'Returned', 'Failed', 'On Hold')),
    purchaseDate DATE DEFAULT CAST(GETDATE() AS DATE),
    lastUpdateTimestamp DATETIME2 DEFAULT SYSDATETIME()
);

CREATE TABLE camelbee_user.camelbee_purchaseitems_table_sql (
    id INT IDENTITY(1,1) PRIMARY KEY,
    productId NVARCHAR(100),
    productName NVARCHAR(100),
    quantity INT,
    price DECIMAL(10, 2),
    purchase_id INT FOREIGN KEY REFERENCES camelbee_user.camelbee_purchases_table_sql(id)
);

ALTER TABLE camelbee_user.camelbee_purchaseitems_table_sql
ADD CONSTRAINT CHK_ProductName_Length CHECK (LEN(productName) <= 100);
#end
#end

-- Grant permissions to the user
EXEC sp_addrolemember 'db_owner', 'camelbee_user';
GO
