-- V1__Create_User.sql
-- First migration - Creates/resets the database user and grants privileges

-- Check if user exists and create if needed, otherwise reset password
DECLARE
  v_count NUMBER;
BEGIN
  SELECT COUNT(*) INTO v_count FROM dba_users WHERE username = 'CAMELBEE_USER';

  IF v_count = 0 THEN
    EXECUTE IMMEDIATE 'CREATE USER camelbee_user IDENTIFIED BY "secret"';
  ELSE
    -- Reset password if user already exists
    EXECUTE IMMEDIATE 'ALTER USER camelbee_user IDENTIFIED BY "secret"';
    EXECUTE IMMEDIATE 'ALTER USER camelbee_user ACCOUNT UNLOCK';
  END IF;
END;
/

-- Grant privileges (these will work even if the user already exists)
GRANT UNLIMITED TABLESPACE TO camelbee_user;
GRANT CREATE SESSION TO camelbee_user;
GRANT CREATE TABLE TO camelbee_user;
GRANT CREATE SEQUENCE TO camelbee_user;
GRANT CREATE PROCEDURE TO camelbee_user;
GRANT CREATE TRIGGER TO camelbee_user;
GRANT CREATE VIEW TO camelbee_user;
GRANT CREATE SYNONYM TO camelbee_user;
GRANT CONNECT TO camelbee_user;
GRANT RESOURCE TO camelbee_user;
ALTER USER camelbee_user QUOTA UNLIMITED ON USERS;

-- Verification
SELECT 'User camelbee_user configured successfully' AS result FROM DUAL;