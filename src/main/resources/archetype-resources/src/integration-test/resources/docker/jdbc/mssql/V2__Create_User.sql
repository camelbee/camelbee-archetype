-- V1__Create_User.sql
-- First migration - Creates the database user if it doesn't exist

USE CAMELBEE_DATABASE;
GO

-- Create login if not exists
IF NOT EXISTS (SELECT name FROM sys.sql_logins WHERE name = 'camelbee_user')
BEGIN
    CREATE LOGIN camelbee_user WITH PASSWORD = 'Str0ngP@ssw0rd2024!';
END
GO

-- Create database user if not exists
IF NOT EXISTS (SELECT name FROM sys.database_principals WHERE name = 'camelbee_user')
BEGIN
    CREATE USER camelbee_user FOR LOGIN camelbee_user;
END
GO

-- Ensure schema exists and assign ownership
IF NOT EXISTS (SELECT * FROM sys.schemas WHERE name = 'camelbee_user')
BEGIN
    EXEC('CREATE SCHEMA camelbee_user AUTHORIZATION camelbee_user')
END
GO


-- Set the default schema for the user
ALTER USER camelbee_user WITH DEFAULT_SCHEMA = camelbee_user;
GO

-- Grant necessary permissions
ALTER ROLE db_owner ADD MEMBER camelbee_user;
GO

-- Verification
SELECT 'User camelbee_user configured successfully' AS result;
GO
