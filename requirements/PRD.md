# Product Requirements Document (PRD) — Mini Laundry POS

## 1. Latar Belakang
Usaha laundry skala kecil hingga menengah sering menghadapi kendala pencatatan pesanan manual, perhitungan tarif express yang tidak konsisten, kesulitan melacak status cucian, serta minimnya laporan pendapatan yang akurat. **Mini Laundry POS** dikembangkan sebagai aplikasi web ringan, terstruktur, dan mudah diaudit untuk memenuhi seluruh **9 Unit Kompetensi Sertifikasi BNSP Junior/Programmer**.

## 2. Tujuan Produk
1. Mempercepat pencatatan pesanan laundry (kiloan dan satuan) dengan perhitungan harga otomatis berbasis OOP (polimorfisme & overloading).
2. Mengelola alur status cucian secara ketat (`DITERIMA` -> `DICUCI` -> `SELESAI`) untuk mencegah kesalahan operasional.
3. Menyediakan pengurutan antrean berbasis algoritma *Merge Sort* manual pada array Java (`LaundryOrder[]`) berdasarkan estimasi selesai maupun total biaya.
4. Menyediakan bukti transaksi berbasis file (`.txt`) serta ekspor rekapitulasi pesanan (`.csv`) menggunakan `java.nio.file`.
5. Menyajikan laporan ringkasan pendapatan berbasis kueri SQL `JOIN` dan `GROUP BY` bagi Administrator.
6. Menerapkan praktik keamanan dasar yang memadai: *hashing* password BCrypt, `HttpSession`, validasi input *server-side*, kueri terparameterisasi (`JdbcTemplate`), dan pemisahan hak akses MySQL (DCL).

## 3. Persona Pengguna

| Persona | Peran (`role`) | Deskripsi | Hak Akses |
| :--- | :--- | :--- | :--- |
| **Pemilik / Manajer Laundry** | `ADMIN` | Mengawasi layanan, tarif, operasional harian, dan kinerja pendapatan. | Dashboard/Pesanan, Tambah Pesanan, Ubah Status, Cetak/Baca Nota `.txt`, Export `.csv`, Master Layanan (CRUD + aktif/nonaktif), dan Rekap Pendapatan. |
| **Staf Kasir** | `KASIR` | Menerima cucian pelanggan, memperbarui status cucian, dan menyerahkan nota. | Dashboard/Pesanan, Tambah Pesanan, Ubah Status, Cetak/Baca Nota `.txt`, Export `.csv`. Tidak memiliki akses ke Master Layanan maupun Rekap Pendapatan. |

## 4. Kebutuhan Fungsional (Functional Requirements)

| ID | Fitur | Deskripsi | Aktor |
| :--- | :--- | :--- | :--- |
| FR-01 | Autentikasi Pengguna | Login menggunakan username & password yang diverifikasi terhadap hash BCrypt di tabel `users`, serta logout yang menghapus sesi. | ADMIN, KASIR |
| FR-02 | Otorisasi Berbasis Peran | Pembatasan akses `/services/**` dan `/reports/**` hanya untuk `ADMIN` melalui interceptor sesi. | Sistem |
| FR-03 | Pencatatan Pesanan Baru | Kasir/Admin memilih layanan aktif, memasukkan nama pelanggan, kuantitas, dan opsi Express. Sistem menghitung total harga dan estimasi selesai secara otomatis. | ADMIN, KASIR |
| FR-04 | Kode Pesanan Unik | Sistem menghasilkan kode pesanan unik berformat `LDR-YYYYMMDD-XXXX`. | Sistem |
| FR-05 | Perhitungan Tarif Polimorfik | Layanan `KILOAN` menerapkan batas minimum 1,0 kg; layanan `SATUAN` menambahkan biaya penanganan Rp2.000/item dan mewajibkan bilangan bulat. Opsi Express menambahkan biaya 50% dan memangkas estimasi jam selesai menjadi setengahnya. | Sistem |
| FR-06 | Validasi Transisi Status | Transisi status pesanan hanya diperbolehkan secara berurutan: `DITERIMA` -> `DICUCI` -> `SELESAI`. Transisi tidak valid ditolak dengan pesan kesalahan yang ramah. | ADMIN, KASIR |
| FR-07 | Filter & Pengurutan Antrean | Filter status (`DITERIMA`, `DICUCI`, `SELESAI`) melalui kueri SQL berindeks serta tombol pengurutan manual *Merge Sort* pada array `LaundryOrder[]` (Estimasi Selesai & Total Biaya). | ADMIN, KASIR |
| FR-08 | Cetak & Baca Nota (`.txt`) | Menyimpan nota ke `./storage/receipts/<orderCode>.txt` jika belum ada, lalu membacanya kembali untuk ditampilkan di antarmuka web. | ADMIN, KASIR |
| FR-09 | Ekspor Rekap (`.csv`) | Mengekspor daftar pesanan (keseluruhan atau sesuai filter status) ke `./storage/reports/rekap-orders.csv` dan mengunduhnya sebagai file UTF-8. | ADMIN, KASIR |
| FR-10 | Manajemen Master Layanan | Tambah, ubah, dan aktif/nonaktifkan layanan laundry (`KILOAN`/`SATUAN`). | ADMIN |
| FR-11 | Laporan Rekap Pendapatan | Ringkasan jumlah pesanan, total kuantitas, dan total pendapatan per kategori layanan khusus pesanan berstatus `SELESAI`. | ADMIN |

## 5. Kebutuhan Non-Fungsional (Non-Functional Requirements)

* **Keamanan:** Password disimpan menggunakan BCrypt; seluruh kueri SQL menggunakan *prepared statement* (`?`) melalui `JdbcTemplate`; akun aplikasi hanya memakai user MySQL `laundry_app` (`SELECT`, `INSERT`, `UPDATE`); sanitasi `orderCode` mencegah *path traversal* saat akses file.
* **Kualitas Kode & Dokumentasi:** Javadoc lengkap (`@param`, `@return`, `@throws`) pada seluruh kelas dan metode `public`/`protected`, bebas error *doclint*.
* **Pengujian:** Minimal 15 *unit test* JUnit 5 + Mockito yang mencakup kasus positif, negatif, dan batas (*edge case*).
* **Antarmuka:** Thymeleaf + CSS solid-color minimalis tanpa gradien maupun framework JavaScript berat; seluruh teks dalam Bahasa Indonesia.
* **Kinerja Basis Data:** Indeks eksplisit pada `orders(status, created_at)` dan `orders(service_id)` untuk mempercepat filter antrean dan kueri `JOIN` laporan.

## 6. Batasan Ruang Lingkup (Limitations)
Sesuai ruang lingkup ujian sertifikasi BNSP, fitur berikut **tidak** disertakan:
* Tidak ada integrasi *payment gateway* (pembayaran diasumsikan tunai/manual).
* Tidak ada dukungan multi-cabang (*multi-outlet*).
* Tidak ada manajemen inventaris/stok deterjen atau bahan habis pakai.
* Tidak ada penyimpanan *cloud* (seluruh file `.txt` dan `.csv` disimpan secara lokal).

## 7. Kriteria Penerimaan (Acceptance Criteria)
1. Aplikasi berhasil dikompilasi (`mvn clean compile`) dengan 0 error.
2. Seluruh *unit test* JUnit 5 + Mockito (`mvn test`) lulus 100%.
3. Dokumentasi Javadoc (`mvn javadoc:javadoc`) berhasil dibuat di `target/site/apidocs` tanpa error.
4. Skrip `sql/schema.sql`, `sql/dcl.sql`, dan `sql/dql_performance.sql` berjalan dengan baik pada MySQL 8.
5. Seluruh fitur login, RBAC, tambah pesanan, validasi status, *sorting* array manual, nota `.txt`, ekspor `.csv`, master layanan, dan laporan pendapatan berjalan sesuai spesifikasi.
