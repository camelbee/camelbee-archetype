-- V0__Create_DB2_User.sql
-- Initial migration - checks if schema exists and creates it if needed

-- Create the schema if it doesn't exist
BEGIN
  DECLARE CONTINUE HANDLER FOR SQLSTATE '42710' BEGIN END;
  EXECUTE IMMEDIATE 'CREATE SCHEMA CAMELBEE_USER';
END;

-- Select statement to signal success
SELECT 'Migration V0 completed successfully' FROM SYSIBM.SYSDUMMY1;