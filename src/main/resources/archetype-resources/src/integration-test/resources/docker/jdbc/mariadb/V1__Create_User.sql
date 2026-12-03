-- V1__Create_User.sql
-- First migration - Creates the database user and grants privileges

-- Select database
USE CAMELBEE_DATABASE;

-- Create user if not exists
CREATE USER IF NOT EXISTS 'camelbee_user'@'localhost' IDENTIFIED BY 'secret';
CREATE USER IF NOT EXISTS 'camelbee_user'@'%' IDENTIFIED BY 'secret';

-- Grant privileges to the user (local access)
GRANT ALL PRIVILEGES ON CAMELBEE_DATABASE.* TO 'camelbee_user'@'localhost';

-- Grant privileges to the user (remote access)
GRANT ALL PRIVILEGES ON CAMELBEE_DATABASE.* TO 'camelbee_user'@'%';

-- Apply privileges
FLUSH PRIVILEGES;

-- Verification
SELECT 'User camelbee_user created successfully' AS result;