# Mini Laundry POS

Aplikasi web **Mini Laundry POS** berbasis **Java 21, Spring Boot 3.4, Thymeleaf, explicit `JdbcTemplate`, dan MySQL 8** yang dirancang khusus untuk memenuhi seluruh **9 Unit Kompetensi Sertifikasi BNSP Junior/Programmer**.

> Seluruh teks antarmuka pengguna (UI), pesan validasi, dan dokumentasi disusun dalam **Bahasa Indonesia**.

---

## Prasyarat
* **Java JDK 21** (atau minimal JDK 17)
* **Apache Maven 3.9+**
* **Docker Desktop / Docker Compose** (untuk menjalankan MySQL 8 lokal secara otomatis)

---

## Panduan Menjalankan Aplikasi

### 1. Jalankan Basis Data MySQL 8 (Docker)
Docker Compose akan otomatis membuat database `laundry_db` dan mengeksekusi `sql/schema.sql` serta `sql/dcl.sql` saat pertama kali berjalan:

```bash
docker compose up -d
```

Periksa status container hingga sehat (*healthy*):
```bash
docker compose ps
```

### 2. Jalankan Aplikasi Spring Boot
Aplikasi terhubung ke MySQL menggunakan akun terbatas **`laundry_app`** (`SELECT`, `INSERT`, `UPDATE`) sesuai prinsip *least privilege* pada `sql/dcl.sql`.

```bash
mvn spring-boot:run
```

Buka peramban di: `http://localhost:8080`

---

## Kredensial Login Default

| Peran | Username | Password | Hak Akses |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin` | `admin123` | Antrean Pesanan, Tambah Pesanan, Cetak/Baca Nota `.txt`, Export `.csv`, Master Layanan (CRUD), dan Laporan Rekap Pendapatan |
| **Kasir** | `kasir` | `kasir123` | Antrean Pesanan, Tambah Pesanan, Ubah Status, Cetak/Baca Nota `.txt`, dan Export `.csv` |

---

## Pemetaan 9 Unit Kompetensi BNSP

| No | Unit Kompetensi BNSP | Lokasi File / Kelas / Fitur Utama |
| :-: | :--- | :--- |
| **1** | Menggunakan Struktur Data | `OrderService.sortOrdersByEstimate(LaundryOrder[])` & `OrderService.sortOrdersByTotalPrice(LaundryOrder[])` menggunakan array native Java `LaundryOrder[]` dan *Merge Sort* manual; `List`, `Map`, dan DTO `RevenueReport`. |
| **2** | Menggunakan Spesifikasi Program | [requirements/PRD.md](requirements/PRD.md), [requirements/ERD_AND_DATABASE_SPEC.md](requirements/ERD_AND_DATABASE_SPEC.md), [docs/DESIGN.md](docs/DESIGN.md) (diagram Use Case, Class, Component, ERD), serta validasi aturan bisnis DTO (`@Valid`). |
| **3** | Menerapkan Perintah Eksekusi Bahasa Pemrograman Berbasis Teks, Grafik, dan Multimedia | Antarmuka web Thymeleaf + CSS solid-color minimalis (`src/main/resources/templates/*.html`, `src/main/resources/static/css/style.css`) dan logging SLF4J/Logback (`src/main/resources/logback-spring.xml`). |
| **4** | Menulis Kode dengan Prinsip sesuai Guidelines dan Best Practices | Pemisahan arsitektur (`controller`, `service`, `repository`, `model`, `dto`, `config`, `exception`), `GlobalExceptionHandler` (`@ControllerAdvice`), *BCryptPasswordEncoder*, *prepared statement* (`JdbcTemplate`), dan sanitasi *path traversal*. |
| **5** | Mengimplementasikan Pemrograman Terstruktur | Kontrol alur terstruktur, validasi transisi status ketat (`DITERIMA` -> `DICUCI` -> `SELESAI`) di `OrderService.updateOrderStatus`, serta *divide-and-conquer* pada *Merge Sort* rekursif. |
| **6** | Mengimplementasikan Pemrograman Berorientasi Objek | Interface `Billable` (*method overloading*) & `FileExportable`, *abstract class* `LaundryService` (`private id`, `protected` field lainnya), subclass `KiloanService` & `SatuanService`, polimorfisme di `OrderService`, serta *factory method* di `LaundryCatalogService`. |
| **7** | Membuat Dokumen Kode Program | Javadoc lengkap (`@param`, `@return`, `@throws`) pada setiap kelas dan metode `public`/`protected`, dikonfigurasi via `maven-javadoc-plugin` di `pom.xml`, serta inventaris lisensi di [docs/LIBRARIES.md](docs/LIBRARIES.md). |
| **8** | Mengakses Basis Data / File | **DB:** `sql/schema.sql`, `sql/dcl.sql`, `sql/dql_performance.sql`, `UserRepository`, `ServiceRepository`, `OrderRepository` (`JdbcTemplate` + HikariCP).<br>**File:** `ReceiptFileService` (`java.nio.file`) untuk nota `.txt` (`./storage/receipts/`) dan ekspor `.csv` (`./storage/reports/rekap-orders.csv`). |
| **9** | Melaksanakan Pengujian Unit Program | 31 *unit test* JUnit 5 + Mockito di `src/test/java/com/laundrypos/`: `KiloanServiceTest`, `SatuanServiceTest`, `OrderServiceTest`, `ReceiptFileServiceTest` (`@TempDir`), dan `AuthServiceTest`. |

---

## Perintah Verifikasi (Build, Test, Javadoc & SQL)

```bash
# 1. Kompilasi proyek
mvn clean compile

# 2. Jalankan seluruh unit test JUnit 5 + Mockito
mvn test

# 3. Buat dokumentasi HTML Javadoc (output: target/site/apidocs/index.html)
mvn javadoc:javadoc
```

Untuk menguji kueri agregasi pendapatan dan melihat rencana indeks (`EXPLAIN`) di MySQL:
```bash
docker exec -i laundry-pos-mysql mysql -u laundry_app -pAppLaundry#2026 laundry_db < sql/dql_performance.sql
```

---

## Dokumen Pendukung
* [requirements/PRD.md](requirements/PRD.md) — Product Requirements Document & batasan sistem
* [requirements/ERD_AND_DATABASE_SPEC.md](requirements/ERD_AND_DATABASE_SPEC.md) — Kamus data, indeks, DCL, dan rencana DQL
* [requirements/BNSP_COMPETENCY_MAPPING.md](requirements/BNSP_COMPETENCY_MAPPING.md) — Matriks detail 9 unit kompetensi BNSP
* [docs/DESIGN.md](docs/DESIGN.md) — Metodologi, diagram Use Case, Class, Component, dan ERD (Mermaid)
* [docs/LIBRARIES.md](docs/LIBRARIES.md) — Daftar dependensi Maven dan lisensi open-source
