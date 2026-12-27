# Pemetaan 9 Unit Kompetensi Sertifikasi BNSP — Mini Laundry POS

Dokumen ini memetakan seluruh 9 unit kompetensi pada skema sertifikasi **Junior/Programmer BNSP** ke bukti artefak nyata di dalam repositori **Mini Laundry POS**.

| No | Unit Kompetensi BNSP | Implementasi & Artefak pada Repositori |
| :-: | :--- | :--- |
| **1** | **Menggunakan Struktur Data** | Array native Java `LaundryOrder[]` pada `OrderService.sortOrdersByEstimate` dan `OrderService.sortOrdersByTotalPrice`; koleksi `List<LaundryOrder>`, `Map<String, Long>`, DTO `RevenueReport`; serta algoritma *Merge Sort* manual tanpa `Arrays.sort`/`Collections.sort`. |
| **2** | **Menggunakan Spesifikasi Program** | `requirements/PRD.md`, `requirements/ERD_AND_DATABASE_SPEC.md`, `docs/DESIGN.md` (PRD, batasan sistem, metodologi Iterative/Agile, diagram Use Case, Class, Component, dan ERD), serta validasi aturan bisnis pada lapisan service dan DTO (`@Valid`). |
| **3** | **Menerapkan Perintah Eksekusi Bahasa Pemrograman Berbasis Teks, Grafik, dan Multimedia** | Aplikasi web Spring Boot + Thymeleaf berbasis teks/HTML/CSS solid-color (`src/main/resources/templates/*.html`, `static/css/style.css`), navigasi interaktif antrean & pengurutan, serta konsole logging SLF4J/Logback (`logback-spring.xml`). |
| **4** | **Menulis Kode dengan Prinsip sesuai Guidelines dan Best Practices** | Arsitektur berlapis (`controller`, `service`, `repository`, `model`, `dto`, `config`, `exception`), penanganan eksepsi terpusat `@ControllerAdvice` (`GlobalExceptionHandler`), validasi *server-side*, *BCryptPasswordEncoder*, *prepared statement* (`JdbcTemplate`), dan pemisahan DCL MySQL. |
| **5** | **Mengimplementasikan Pemrograman Terstruktur** | Kontrol alur terstruktur (validasi input, transisi status berurutan `DITERIMA` -> `DICUCI` -> `SELESAI`, *divide-and-conquer* pada *Merge Sort* rekursif di `OrderService`, sanitasi *path traversal* pada `ReceiptFileService`). |
| **6** | **Mengimplementasikan Pemrograman Berorientasi Objek (OOP)** | Interface `Billable` (*method overloading*) & `FileExportable`, *abstract class* `LaundryService` (enkapsulasi `private id`, `protected` field lainnya), pewarisan `KiloanService` dan `SatuanService`, polimorfisme saat kalkulasi tarif di `OrderService`, serta *factory method* di `LaundryCatalogService`. |
| **7** | **Membuat Dokumen Kode Program** | Komentar Javadoc lengkap (`/** ... */`, `@param`, `@return`, `@throws`) pada setiap kelas dan metode `public`/`protected`, dikonfigurasi dengan `maven-javadoc-plugin` di `pom.xml` (`mvn javadoc:javadoc` -> `target/site/apidocs`), serta `docs/LIBRARIES.md`. |
| **8** | **Mengakses Basis Data / File** | **Basis Data:** `sql/schema.sql`, `sql/dcl.sql`, `sql/dql_performance.sql`, serta `UserRepository`, `ServiceRepository`, `OrderRepository` menggunakan `JdbcTemplate` + HikariCP + indeks eksplisit.<br>**File I/O:** `ReceiptFileService` menggunakan `java.nio.file` untuk menulis/membaca nota `.txt` di `./storage/receipts/` dan ekspor rekap `.csv` di `./storage/reports/`. |
| **9** | **Melaksanakan Pengujian Unit Program** | Suite *unit test* JUnit 5 + Mockito di `src/test/java/com/laundrypos/`: `KiloanServiceTest`, `SatuanServiceTest`, `OrderServiceTest`, `ReceiptFileServiceTest` (dengan `@TempDir`), dan `AuthServiceTest` (termasuk verifikasi hash BCrypt pada `sql/schema.sql`). |

## Cara Verifikasi Cepat oleh Asesor
1. **Struktur & Kompilasi:** `mvn clean compile`
2. **Pengujian Unit (Unit 9):** `mvn test`
3. **Dokumentasi Javadoc (Unit 7):** `mvn javadoc:javadoc` (buka `target/site/apidocs/index.html`)
4. **Basis Data & Performa (Unit 8):** jalankan `docker compose up -d` lalu eksekusi `sql/dql_performance.sql` untuk melihat `EXPLAIN` indeks dan ringkasan pendapatan.
