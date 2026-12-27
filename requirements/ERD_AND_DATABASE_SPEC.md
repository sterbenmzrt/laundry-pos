# Spesifikasi ERD dan Basis Data — Mini Laundry POS

## 1. Informasi Umum Basis Data
* **DBMS:** MySQL 8.0
* **Nama Database:** `laundry_db`
* **Character Set / Collation:** `utf8mb4` / `utf8mb4_unicode_ci`
* **Timezone:** `Asia/Jakarta`
* **Akses Aplikasi:** Explicit `JdbcTemplate` (tanpa Hibernate/JPA) dengan HikariCP Connection Pooling.

## 2. Entity-Relationship Diagram (ERD)

```mermaid
erDiagram
    USERS ||--o{ ORDERS : "memproses"
    SERVICES ||--o{ ORDERS : "digunakan_oleh"

    USERS {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR(50) username UK "NOT NULL"
        VARCHAR(255) password_hash "NOT NULL (BCrypt)"
        VARCHAR(100) full_name "NOT NULL"
        ENUM role "ADMIN | KASIR"
        TIMESTAMP created_at "DEFAULT CURRENT_TIMESTAMP"
    }

    SERVICES {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR(100) name "NOT NULL"
        ENUM category "KILOAN | SATUAN"
        DECIMAL(12_2) base_price "NOT NULL"
        INT estimated_hours "NOT NULL DEFAULT 24"
        BOOLEAN is_active "NOT NULL DEFAULT TRUE"
    }

    ORDERS {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR(30) order_code UK "NOT NULL"
        VARCHAR(100) customer_name "NOT NULL"
        BIGINT service_id FK "NOT NULL -> services.id"
        BIGINT user_id FK "NOT NULL -> users.id"
        DECIMAL(8_2) quantity "NOT NULL"
        BOOLEAN is_express "NOT NULL DEFAULT FALSE"
        DECIMAL(12_2) total_price "NOT NULL"
        ENUM status "DITERIMA | DICUCI | SELESAI"
        TIMESTAMP created_at "DEFAULT CURRENT_TIMESTAMP"
        TIMESTAMP estimated_done_at "NOT NULL"
    }
```

## 3. Kamus Data

### 3.1 Tabel `users`
| Kolom | Tipe Data | Constraint | Keterangan |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | PK, AUTO_INCREMENT | Pengenal unik pengguna. |
| `username` | `VARCHAR(50)` | UNIQUE, NOT NULL | Nama pengguna untuk login. |
| `password_hash` | `VARCHAR(255)` | NOT NULL | Hash kata sandi menggunakan BCrypt (cost 10). |
| `full_name` | `VARCHAR(100)` | NOT NULL | Nama lengkap pegawai. |
| `role` | `ENUM('ADMIN','KASIR')` | NOT NULL | Peran untuk kontrol akses (RBAC). |
| `created_at` | `TIMESTAMP` | DEFAULT CURRENT_TIMESTAMP | Waktu pembuatan akun. |

### 3.2 Tabel `services`
| Kolom | Tipe Data | Constraint | Keterangan |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | PK, AUTO_INCREMENT | Pengenal unik layanan. |
| `name` | `VARCHAR(100)` | NOT NULL | Nama paket/layanan laundry. |
| `category` | `ENUM('KILOAN','SATUAN')` | NOT NULL | Menentukan subclass OOP (`KiloanService` / `SatuanService`). |
| `base_price` | `DECIMAL(12,2)` | NOT NULL | Harga dasar per kg (kiloan) atau per potong (satuan). |
| `estimated_hours` | `INT` | NOT NULL, DEFAULT 24 | Estimasi durasi pengerjaan reguler (jam). |
| `is_active` | `BOOLEAN` | NOT NULL, DEFAULT TRUE | Status aktif layanan untuk pesanan baru. |

### 3.3 Tabel `orders`
| Kolom | Tipe Data | Constraint | Keterangan |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | PK, AUTO_INCREMENT | Pengenal unik pesanan. |
| `order_code` | `VARCHAR(30)` | UNIQUE, NOT NULL | Kode transaksi (`LDR-YYYYMMDD-XXXX`). |
| `customer_name` | `VARCHAR(100)` | NOT NULL | Nama pelanggan. |
| `service_id` | `BIGINT` | FK -> `services(id)`, NOT NULL | Layanan yang dipilih. |
| `user_id` | `BIGINT` | FK -> `users(id)`, NOT NULL | Petugas yang mencatat pesanan. |
| `quantity` | `DECIMAL(8,2)` | NOT NULL | Berat (kg) atau jumlah item (pcs). |
| `is_express` | `BOOLEAN` | NOT NULL, DEFAULT FALSE | Penanda layanan kilat (+50% biaya, durasi setengah). |
| `total_price` | `DECIMAL(12,2)` | NOT NULL | Total akhir hasil kalkulasi polimorfik. |
| `status` | `ENUM('DITERIMA','DICUCI','SELESAI')` | NOT NULL, DEFAULT `'DITERIMA'` | Status pengerjaan pesanan. |
| `created_at` | `TIMESTAMP` | DEFAULT CURRENT_TIMESTAMP | Waktu pesanan dibuat. |
| `estimated_done_at` | `TIMESTAMP` | NOT NULL | Estimasi waktu selesai. |

## 4. Desain Indeks & Optimasi Kueri
| Nama Indeks | Tabel & Kolom | Tujuan Optimasi |
| :--- | :--- | :--- |
| `idx_orders_status_created` | `orders(status, created_at)` | Mempercepat kueri filter antrean `WHERE status = ? ORDER BY created_at DESC` dan menghindari *filesort* berlebih. |
| `idx_orders_service` | `orders(service_id)` | Mempercepat operasi `JOIN orders` dengan `services` pada halaman antrean dan laporan pendapatan per kategori. |

## 5. Matriks Keamanan DCL (Data Control Language)
| Akun Database | Host | Hak Akses | Keterangan |
| :--- | :--- | :--- | :--- |
| `laundry_admin` | `%`, `localhost` | `ALL PRIVILEGES ON laundry_db.* WITH GRANT OPTION` | Khusus administrasi skema, migrasi DDL, dan audit DBA. |
| `laundry_app` | `%`, `localhost` | `SELECT, INSERT, UPDATE ON laundry_db.*` | Digunakan oleh aplikasi Spring Boot (prinsip *least privilege*; tanpa `DROP`, `ALTER`, atau `DELETE`). |

Contoh `REVOKE` tersedia di `sql/dcl.sql` (dalam bentuk komentar) untuk demonstrasi kepada asesor BNSP.

## 6. Rencana Kueri DQL & Pengujian Performa (`sql/dql_performance.sql`)
1. **Ringkasan Pendapatan per Kategori:** `JOIN` antara `orders` dan `services`, filter `o.status = 'SELESAI'`, pengelompokan `GROUP BY s.category`.
2. **Analisis `EXPLAIN` Filter Antrean:** Memverifikasi pemakaian indeks `idx_orders_status_created`.
3. **Analisis `EXPLAIN` Join Laporan:** Memverifikasi pemakaian indeks `idx_orders_service`.
