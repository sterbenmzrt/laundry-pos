-- ============================================================================
-- Mini Laundry POS - Database Schema (DDL), Indexes & Seed Data
-- Database Engine: MySQL 8.0
-- ============================================================================

CREATE DATABASE IF NOT EXISTS laundry_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE laundry_db;

-- ----------------------------------------------------------------------------
-- Tabel users: menyimpan akun ADMIN dan KASIR dengan hash BCrypt
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'KASIR') NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Tabel services: katalog layanan laundry (KILOAN / SATUAN)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS services (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    category ENUM('KILOAN', 'SATUAN') NOT NULL,
    base_price DECIMAL(12, 2) NOT NULL,
    estimated_hours INT NOT NULL DEFAULT 24,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Tabel orders: transaksi pesanan laundry
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_code VARCHAR(30) NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    service_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    quantity DECIMAL(8, 2) NOT NULL,
    is_express BOOLEAN NOT NULL DEFAULT FALSE,
    total_price DECIMAL(12, 2) NOT NULL,
    status ENUM('DITERIMA', 'DICUCI', 'SELESAI') NOT NULL DEFAULT 'DITERIMA',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estimated_done_at TIMESTAMP NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_orders_order_code (order_code),
    CONSTRAINT fk_orders_service FOREIGN KEY (service_id) REFERENCES services(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Indeks Eksplisit untuk Optimasi Kueri Antrean dan Laporan
-- ----------------------------------------------------------------------------
CREATE INDEX idx_orders_status_created ON orders(status, created_at);
CREATE INDEX idx_orders_service ON orders(service_id);

-- ----------------------------------------------------------------------------
-- Seed Data: 2 Pengguna (BCrypt cost 10)
--   admin / admin123 (ADMIN)
--   kasir / kasir123 (KASIR)
-- ----------------------------------------------------------------------------
INSERT INTO users (username, password_hash, full_name, role)
VALUES
    ('admin', '$2a$10$XfHr4R3DmUy2MsZR8bJfO.R8POyFI0h5sOv7gVS3QXyhN33nP1eIm', 'Administrator Laundry', 'ADMIN'),
    ('kasir', '$2a$10$5mY6FNGI3Wac4f8MSJU5reOPUozKo5s7p6xCXU0jjIJY1vZhIUAuG', 'Kasir Utama', 'KASIR')
ON DUPLICATE KEY UPDATE
    full_name = VALUES(full_name),
    role = VALUES(role);

-- ----------------------------------------------------------------------------
-- Seed Data: 4 Layanan Awal
-- ----------------------------------------------------------------------------
INSERT INTO services (id, name, category, base_price, estimated_hours, is_active)
VALUES
    (1, 'Cuci Komplit Reguler', 'KILOAN', 7000.00, 48, TRUE),
    (2, 'Cuci Kering Lipat', 'KILOAN', 5000.00, 24, TRUE),
    (3, 'Cuci Bed Cover', 'SATUAN', 25000.00, 48, TRUE),
    (4, 'Cuci Jas / Blazer', 'SATUAN', 30000.00, 72, TRUE)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    category = VALUES(category),
    base_price = VALUES(base_price),
    estimated_hours = VALUES(estimated_hours),
    is_active = VALUES(is_active);

-- ----------------------------------------------------------------------------
-- Seed Data: 3 Pesanan Awal untuk Demonstrasi Dashboard & EXPLAIN
-- Perhitungan sesuai aturan OOP:
--   - Kiloan 3.5 kg x 7000 = 24500.00 (reguler)
--   - Satuan 1 pcs x (25000 + 2000 handling) x 1.5 express = 40500.00
--   - Kiloan 2.0 kg x 5000 = 10000.00 (reguler)
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO orders (order_code, customer_name, service_id, user_id, quantity, is_express, total_price, status, created_at, estimated_done_at)
VALUES
    ('LDR-20261227-0001', 'Budi Santoso', 1, 2, 3.50, FALSE, 24500.00, 'SELESAI', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
    ('LDR-20261227-0002', 'Siti Aminah', 3, 2, 1.00, TRUE, 40500.00, 'DICUCI', DATE_SUB(NOW(), INTERVAL 6 HOUR), DATE_ADD(NOW(), INTERVAL 18 HOUR)),
    ('LDR-20261227-0003', 'Andi Wijaya', 2, 2, 2.00, FALSE, 10000.00, 'DITERIMA', NOW(), DATE_ADD(NOW(), INTERVAL 24 HOUR));
