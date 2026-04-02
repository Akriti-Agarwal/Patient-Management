-- 1. Ensure the 'users' table exists
CREATE TABLE IF NOT EXISTS "users" (
                                       id UUID PRIMARY KEY,
                                       email VARCHAR(255) UNIQUE NOT NULL,
                                       password VARCHAR(255) NOT NULL,
                                       role VARCHAR(50) NOT NULL
);

-- 2. Delete the test user if they already exist
-- (This prevents the database from keeping the old, broken password)
DELETE FROM "users" WHERE email = 'testuser@test.com';

-- 3. Insert the fresh test user with the known BCrypt hash for 'admin123'
INSERT INTO "users" (id, email, password, role)
VALUES (
           '223e4567-e89b-12d3-a456-426614174006',
           'testuser@test.com',
           '$2a$10$eNi3iLEisTpsSaBfqK4XTeXf1KwT8UV6UFrrOUHZiQvPTxiqY3ily',
           'ADMIN'
       );