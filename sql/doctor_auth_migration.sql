-- =====================================================================
-- GeneSafeRx: Doctor Authentication Database Migration
-- Target Database: genesafe_rx (MySQL 8)
--
-- This script creates the dedicated 'users' table for practitioner
-- authentication. It is strictly non-destructive:
--  - It does NOT drop, truncate, or alter 'patients'.
--  - It does NOT drop, truncate, or alter 'prediction_history'.
--  - Existing records in all tables are completely preserved.
--
-- HOW TO REVIEW AND EXECUTE SAFELY:
-- 1. Review the SQL statements below.
-- 2. Open MySQL client or terminal:
--      mysql -u root -p genesafe_rx < sql/doctor_auth_migration.sql
--    or execute inside MySQL Workbench / phpMyAdmin.
-- 3. Verify table creation:
--      DESCRIBE users;
-- =====================================================================

USE genesafe_rx;

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'DOCTOR',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL DEFAULT NULL,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- NOTE ON PROVISIONING DOCTOR ACCOUNTS:
-- Do not insert plaintext passwords. Accounts should be provisioned using
-- the secure local utility CreateDoctorAccount:
--   java -cp ".;lib/mysql-connector-j-8.3.0.jar;lib/jbcrypt-0.4.jar;src" CreateDoctorAccount <username> <email> "<Full Name>" <password>
--
-- Alternatively, if inserting directly via SQL, generate a BCrypt hash (e.g. cost 12):
-- Example (DO NOT run with placeholder hash in production):
-- INSERT INTO users (username, email, password_hash, full_name, role, is_active)
-- VALUES ('dr_smith', 'smith@hospital.org', '$2a$12$e86gXh8J7V...<bcrypt_hash>...', 'Dr. John Smith, MD', 'DOCTOR', TRUE)
-- ON DUPLICATE KEY UPDATE full_name = VALUES(full_name);
