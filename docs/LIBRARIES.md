# Daftar Pustaka & Lisensi Open-Source — Mini Laundry POS

Aplikasi ini dikelola menggunakan **Apache Maven** dengan *parent* `org.springframework.boot:spring-boot-starter-parent:3.4.3` dan target kompilasi **Java 21**. Berikut adalah inventaris dependensi dan plugin beserta lisensinya.

## 1. Dependensi Utama (Runtime & Compile)

| Group ID | Artifact ID | Versi | Tujuan Penggunaan | Lisensi |
| :--- | :--- | :--- | :--- | :--- |
| `org.springframework.boot` | `spring-boot-starter-web` | `3.4.3` (managed) | Menyediakan Spring MVC, embedded Tomcat, dan penanganan HTTP request/response. | Apache License 2.0 |
| `org.springframework.boot` | `spring-boot-starter-thymeleaf` | `3.4.3` (managed) | *Template engine* sisi server untuk menampilkan halaman HTML berbahasa Indonesia. | Apache License 2.0 |
| `org.springframework.boot` | `spring-boot-starter-jdbc` | `3.4.3` (managed) | Menyediakan `JdbcTemplate`, dukungan *transaction*, dan *connection pooling* **HikariCP**. | Apache License 2.0 |
| `com.zaxxer` | `HikariCP` | Transitif (managed by Boot `3.4.3`) | *Connection pool* JDBC berkinerja tinggi untuk koneksi MySQL. | Apache License 2.0 |
| `org.springframework.boot` | `spring-boot-starter-validation` | `3.4.3` (managed) | Validasi input *server-side* berbasis Jakarta Bean Validation (Hibernate Validator). | Apache License 2.0 |
| `org.springframework.security` | `spring-security-crypto` | Transitif/Managed (`6.4.x` via Boot `3.4.3`) | Menyediakan `BCryptPasswordEncoder` untuk *hashing* dan verifikasi kata sandi. | Apache License 2.0 |
| `com.mysql` | `mysql-connector-j` | Transitif/Managed (`9.x` via Boot `3.4.3`) | Driver JDBC resmi untuk terhubung ke MySQL 8. | GPLv2 with Universal FOSS Exception |
| `ch.qos.logback` | `logback-classic` | Transitif (managed by Boot `3.4.3`) | Implementasi logging yang digunakan bersama SLF4J. | EPL 1.0 / LGPL 2.1 (dual) |
| `org.slf4j` | `slf4j-api` | Transitif (managed by Boot `3.4.3`) | Fasad logging terstandar pada kelas service, controller, dan exception handler. | MIT License |

## 2. Dependensi Pengujian (Scope: `test`)

| Group ID | Artifact ID | Versi | Tujuan Penggunaan | Lisensi |
| :--- | :--- | :--- | :--- | :--- |
| `org.springframework.boot` | `spring-boot-starter-test` | `3.4.3` (managed) | Bundel pengujian standar Spring Boot yang mencakup JUnit 5, Mockito, dan AssertJ. | Apache License 2.0 |
| `org.junit.jupiter` | `junit-jupiter` | Transitif (managed by Boot `3.4.3`) | Framework *unit testing* JUnit 5 (`@Test`, `@TempDir`, assertions). | Eclipse Public License 2.0 (EPL 2.0) |
| `org.mockito` | `mockito-core` / `mockito-junit-jupiter` | Transitif (managed by Boot `3.4.3`) | Pembuatan objek *mock* untuk mengisolasi pengujian `OrderService` dan `AuthService`. | MIT License |

## 3. Plugin Build & Dokumentasi

| Group ID | Artifact ID | Versi | Tujuan Penggunaan | Lisensi |
| :--- | :--- | :--- | :--- | :--- |
| `org.springframework.boot` | `spring-boot-maven-plugin` | `3.4.3` (managed) | Menjalankan aplikasi (`mvn spring-boot:run`) dan mengemas executable JAR. | Apache License 2.0 |
| `org.apache.maven.plugins` | `maven-javadoc-plugin` | `3.11.2` | Menghasilkan dokumentasi API HTML dari komentar Javadoc (`mvn javadoc:javadoc`). | Apache License 2.0 |

> **Catatan:** Versi exact dependensi transitif mengikuti Bill of Materials (BOM) `spring-boot-dependencies:3.4.3` dan dapat diperiksa kapan saja melalui perintah `mvn dependency:tree`.
