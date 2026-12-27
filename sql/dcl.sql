-- ============================================================================
-- Mini Laundry POS - Data Control Language (DCL)
-- Pembatasan hak akses pengguna basis data (prinsip least privilege)
-- ============================================================================

-- 1. Akun Administrator DBA (hak akses penuh untuk DDL/administrasi)
CREATE USER IF NOT EXISTS 'laundry_admin'@'%' IDENTIFIED BY 'AdminLaundry#2026';
CREATE USER IF NOT EXISTS 'laundry_admin'@'localhost' IDENTIFIED BY 'AdminLaundry#2026';

GRANT ALL PRIVILEGES ON laundry_db.* TO 'laundry_admin'@'%' WITH GRANT OPTION;
GRANT ALL PRIVILEGES ON laundry_db.* TO 'laundry_admin'@'localhost' WITH GRANT OPTION;

-- 2. Akun Aplikasi Spring Boot (tanpa DROP, ALTER, atau DELETE)
CREATE USER IF NOT EXISTS 'laundry_app'@'%' IDENTIFIED BY 'AppLaundry#2026';
CREATE USER IF NOT EXISTS 'laundry_app'@'localhost' IDENTIFIED BY 'AppLaundry#2026';

GRANT SELECT, INSERT, UPDATE ON laundry_db.* TO 'laundry_app'@'%';
GRANT SELECT, INSERT, UPDATE ON laundry_db.* TO 'laundry_app'@'localhost';

FLUSH PRIVILEGES;

-- ============================================================================
-- Contoh Pencabutan Hak Akses (REVOKE) untuk Demonstrasi Asesor BNSP
-- Hapus tanda komentar "-- " jika ingin mendemonstrasikan pencabutan hak UPDATE.
-- ============================================================================
-- REVOKE UPDATE ON laundry_db.* FROM 'laundry_app'@'%';
-- REVOKE UPDATE ON laundry_db.* FROM 'laundry_app'@'localhost';
-- FLUSH PRIVILEGES;

-- Untuk memverifikasi hak akses aktif:
-- SHOW GRANTS FOR 'laundry_admin'@'%';
-- SHOW GRANTS FOR 'laundry_app'@'%';
