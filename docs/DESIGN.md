# Desain Sistem & Arsitektur — Mini Laundry POS

## 1. Ringkasan PRD (Product Requirements Document)
**Mini Laundry POS** adalah aplikasi web Point of Sale untuk usaha laundry skala kecil/menengah berbasis **Java 21, Spring Boot 3.4, Thymeleaf, explicit `JdbcTemplate`, dan MySQL 8**. Sistem mendukung dua peran pengguna:
* **`ADMIN`:** mengelola pesanan, nota `.txt`, ekspor `.csv`, master layanan laundry, serta melihat laporan rekap pendapatan per kategori.
* **`KASIR`:** mengelola pesanan, pembaruan status antrean, nota `.txt`, dan ekspor `.csv`.

Rincian lengkap kebutuhan fungsional dan kriteria penerimaan tersedia pada [PRD.md](../requirements/PRD.md).

## 2. Batasan Sistem (Limitations)
* Tidak menggunakan *payment gateway* (pembayaran dicatat sebagai transaksi tunai/manual).
* Tidak mendukung *multi-outlet* (satu lokasi operasional).
* Tidak menyediakan manajemen stok/inventaris deterjen atau pewangi.
* Tidak menggunakan *cloud storage*; nota `.txt` dan laporan `.csv` disimpan pada sistem berkas lokal (`./storage/`).
* Tidak menggunakan Hibernate/JPA agar penggunaan SQL terparameterisasi melalui `JdbcTemplate` terlihat eksplisit untuk evaluasi BNSP.

## 3. Metodologi Pengembangan
Aplikasi dikembangkan menggunakan metodologi **Iterative & Incremental (Agile-lite)** dengan riwayat *commit* Git berurutan sesuai tahapan:
1. Analisis kebutuhan, PRD, ERD, dan dokumentasi arsitektur.
2. Inisialisasi proyek Maven, konfigurasi HikariCP, Logback, dan Docker MySQL 8.
3. Perancangan skema basis data, indeks, *seed data*, DCL, dan skrip DQL performa.
4. Implementasi model OOP (interface, abstract class, inheritance, overloading, polymorphism) dan eksepsi kustom.
5. Implementasi lapisan repositori berbasis `JdbcTemplate` terparameterisasi.
6. Implementasi logika bisnis, *factory method*, *Merge Sort* array manual, BCrypt auth, dan File I/O `java.nio.file`.
7. Implementasi controller MVC, validasi *server-side*, `@ControllerAdvice`, dan antarmuka Thymeleaf.
8. Pengujian unit JUnit 5 + Mockito (kasus positif, negatif, dan batas).
9. Penyusunan panduan akhir `README.md`, verifikasi kompilasi, pengujian, dan Javadoc.

## 4. Diagram Use Case

```mermaid
flowchart LR
    Admin(["Aktor: ADMIN"])
    Kasir(["Aktor: KASIR"])

    subgraph System["Mini Laundry POS"]
        UC1["Login & Logout (BCrypt + Session)"]
        UC2["Lihat Dashboard & Filter Antrean"]
        UC3["Urutkan Antrean (Merge Sort Manual)"]
        UC4["Buat Pesanan Baru (Kiloan / Satuan / Express)"]
        UC5["Perbarui Status (DITERIMA -> DICUCI -> SELESAI)"]
        UC6["Cetak & Baca Nota (.txt)"]
        UC7["Export Rekap Pesanan (.csv)"]
        UC8["Kelola Master Layanan (CRUD & Aktif/Nonaktif)"]
        UC9["Lihat Laporan Rekap Pendapatan"]
    end

    Admin --> UC1
    Admin --> UC2
    Admin --> UC3
    Admin --> UC4
    Admin --> UC5
    Admin --> UC6
    Admin --> UC7
    Admin --> UC8
    Admin --> UC9

    Kasir --> UC1
    Kasir --> UC2
    Kasir --> UC3
    Kasir --> UC4
    Kasir --> UC5
    Kasir --> UC6
    Kasir --> UC7
```

## 5. Diagram Kelas (Class Diagram)

```mermaid
classDiagram
    class Billable {
        <<interface>>
        +calculateTotal(double qty) BigDecimal
        +calculateTotal(double qty, boolean isExpress) BigDecimal
    }

    class FileExportable {
        <<interface>>
        +toFileFormat() String
    }

    class LaundryService {
        <<abstract>>
        -Long id
        #String name
        #BigDecimal basePrice
        #String category
        #int estimatedHours
        #boolean active
        #validateQuantity(double qty) void
        +calculateEstimatedHours(boolean isExpress) int
    }

    class KiloanService {
        +double MINIMUM_WEIGHT_KG
        +BigDecimal EXPRESS_SURCHARGE_RATE
        +calculateTotal(double qty) BigDecimal
        +calculateTotal(double qty, boolean isExpress) BigDecimal
    }

    class SatuanService {
        +BigDecimal HANDLING_FEE_PER_ITEM
        +BigDecimal EXPRESS_SURCHARGE_RATE
        +calculateTotal(double qty) BigDecimal
        +calculateTotal(double qty, boolean isExpress) BigDecimal
    }

    class LaundryOrder {
        -Long id
        -String orderCode
        -String customerName
        -Long serviceId
        -Long userId
        -BigDecimal quantity
        -boolean express
        -BigDecimal totalPrice
        -String status
        -LocalDateTime createdAt
        -LocalDateTime estimatedDoneAt
        +toFileFormat() String
        +toCsvRow() String
        +getNextStatus() String
    }

    class User {
        -Long id
        -String username
        -String passwordHash
        -String fullName
        -String role
        +isAdmin() boolean
        +isKasir() boolean
    }

    class RevenueReport {
        -String category
        -long totalOrders
        -BigDecimal totalQuantity
        -BigDecimal totalRevenue
    }

    class OrderService {
        +createOrder(...) LaundryOrder
        +updateOrderStatus(Long orderId, String targetStatus) LaundryOrder
        +getOrders(String statusFilter, String sortBy) List~LaundryOrder~
        +sortOrdersByEstimate(LaundryOrder[] orders) LaundryOrder[]
        +sortOrdersByTotalPrice(LaundryOrder[] orders) LaundryOrder[]
    }

    class LaundryCatalogService {
        +createServiceInstance(...) LaundryService
        +getAllServices() List~LaundryService~
        +getActiveServices() List~LaundryService~
    }

    class ReceiptFileService {
        +writeReceiptTxt(LaundryOrder order) Path
        +readReceiptTxt(String orderCode) String
        +getOrCreateReceiptTxt(LaundryOrder order) String
        +exportOrdersCsv(List~LaundryOrder~ orders) Path
    }

    Billable <|.. LaundryService
    LaundryService <|-- KiloanService
    LaundryService <|-- SatuanService
    FileExportable <|.. LaundryOrder
    OrderService --> LaundryCatalogService
    OrderService --> LaundryOrder
    LaundryCatalogService ..> KiloanService : "creates"
    LaundryCatalogService ..> SatuanService : "creates"
    ReceiptFileService ..> LaundryOrder : "exports"
```

## 6. Diagram Komponen (Component Diagram)

```mermaid
flowchart TD
    Browser["Browser Pengguna (HTML + CSS Minimalis)"]

    subgraph SpringBoot["Aplikasi Spring Boot (com.laundrypos)"]
        Interceptor["AuthInterceptor (Session & RBAC)"]
        Controllers["Controllers (Auth, Dashboard, Service, Report)"]
        ExHandler["GlobalExceptionHandler (@ControllerAdvice)"]
        Services["Services (Auth, Catalog, Order, ReceiptFile)"]
        Repos["Repositories (JdbcTemplate + Parameterized SQL)"]
        Models["Domain Models (OOP Hierarchy & Interfaces)"]
    end

    MySQL[("MySQL 8 (laundry_db via HikariCP / laundry_app)")]
    LocalFS[("Penyimpanan Lokal (./storage/receipts & ./storage/reports)")]

    Browser -->|"HTTP / Thymeleaf"| Interceptor
    Interceptor --> Controllers
    Controllers --> ExHandler
    Controllers --> Services
    Services --> Models
    Services --> Repos
    Services -->|"java.nio.file"| LocalFS
    Repos -->|"PreparedStatement (?)"| MySQL
```

## 7. Entity-Relationship Diagram (ERD)

```mermaid
erDiagram
    USERS ||--o{ ORDERS : "mencatat"
    SERVICES ||--o{ ORDERS : "dipilih_pada"

    USERS {
        BIGINT id PK
        VARCHAR(50) username UK
        VARCHAR(255) password_hash
        VARCHAR(100) full_name
        ENUM role
        TIMESTAMP created_at
    }

    SERVICES {
        BIGINT id PK
        VARCHAR(100) name
        ENUM category
        DECIMAL(12_2) base_price
        INT estimated_hours
        BOOLEAN is_active
    }

    ORDERS {
        BIGINT id PK
        VARCHAR(30) order_code UK
        VARCHAR(100) customer_name
        BIGINT service_id FK
        BIGINT user_id FK
        DECIMAL(8_2) quantity
        BOOLEAN is_express
        DECIMAL(12_2) total_price
        ENUM status
        TIMESTAMP created_at
        TIMESTAMP estimated_done_at
    }
```
