INSERT INTO roles(uuid, name, description, created_at, created_by, updated_at, updated_by)
VALUES
( gen_random_uuid(),'ROLE_USER', 'Default customer role',CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM'),
( gen_random_uuid(),'ROLE_ADMIN', 'System administrator',CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM');