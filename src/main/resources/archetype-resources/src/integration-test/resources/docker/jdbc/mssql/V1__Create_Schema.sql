-- flyway:transactional=false
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'CAMELBEE_DATABASE')
BEGIN
    CREATE DATABASE CAMELBEE_DATABASE;

    -- Use separate GO batch for each non-transactional statement
    PRINT 'Database created';
END
GO