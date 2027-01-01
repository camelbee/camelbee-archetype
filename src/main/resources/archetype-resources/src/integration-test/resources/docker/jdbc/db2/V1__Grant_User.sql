-- V0.1__Create_User_Authentication.sql
-- Grants privileges to the OS-level DB2 user

BEGIN
  DECLARE CONTINUE HANDLER FOR SQLSTATE '42710' BEGIN END;
  DECLARE CONTINUE HANDLER FOR SQLSTATE '42704' BEGIN END;
  DECLARE CONTINUE HANDLER FOR SQLSTATE '28000' BEGIN END;

  -- Grant database-level privileges. Since DB2 12.1, DBADM alone cannot read or change data.
  EXECUTE IMMEDIATE 'GRANT DBADM WITH DATAACCESS WITH ACCESSCTRL, CREATETAB, BINDADD, CONNECT, CREATE_NOT_FENCED, IMPLICIT_SCHEMA, LOAD ON DATABASE TO USER camelbee_user';

  -- Grant schema-level privileges
  EXECUTE IMMEDIATE 'GRANT CREATEIN, ALTERIN, DROPIN ON SCHEMA CAMELBEE_USER TO USER camelbee_user';
END;

-- Grant table-level privileges (must be done dynamically later)
-- (You can do this in a separate migration using a cursor and EXECUTE IMMEDIATE)

-- Signal success
SELECT 'User camelbee_user granted database and schema privileges successfully' FROM SYSIBM.SYSDUMMY1;
