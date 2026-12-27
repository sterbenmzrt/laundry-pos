package com.laundrypos.model;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Representasi entitas pesanan laundry yang dapat diekspor ke berkas nota ({@code .txt})
 * maupun rekapitulasi ({@code .csv}).
 */
public class LaundryOrder implements FileExportable {

    /** Status awal saat pesanan baru diterima kasir. */
    public static final String STATUS_DITERIMA = "DITERIMA";

    /** Status saat pesanan sedang diproses pencucian. */
    public static final String STATUS_DICUCI = "DICUCI";

    /** Status akhir saat pesanan selesai dan siap diambil pelanggan. */
    public static final String STATUS_SELESAI = "SELESAI";

    /** Header kolom standar untuk berkas CSV rekap pesanan. */
    public static final String CSV_HEADER =
            "Kode Pesanan,Nama Pelanggan,Layanan,Kategori,Kuantitas,Express,Total Biaya,Status,Kasir,Tanggal Masuk,Estimasi Selesai";

    private static final DateTimeFormatter DISPLAY_DATE_TIME = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private static final DateTimeFormatter CSV_DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");

    private Long id;
    private String orderCode;
    private String customerName;
    private Long serviceId;
    private String serviceName;
    private String serviceCategory;
    private Long userId;
    private String cashierName;
    private BigDecimal quantity;
    private boolean express;
    private BigDecimal totalPrice;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime estimatedDoneAt;

    /**
     * Konstruktor default tanpa argumen.
     */
    public LaundryOrder() {
    }

    /**
     * Memformat detail pesanan menjadi teks nota berbahasa Indonesia yang siap disimpan
     * sebagai berkas {@code .txt}.
     *
     * @return teks nota laundry terformat
     */
    @Override
    public String toFileFormat() {
        NumberFormat currency = NumberFormat.getCurrencyInstance(INDONESIA);
        String createdText = createdAt != null ? createdAt.format(DISPLAY_DATE_TIME) : "-";
        String estimateText = estimatedDoneAt != null ? estimatedDoneAt.format(DISPLAY_DATE_TIME) : "-";
        String unit = "KILOAN".equalsIgnoreCase(serviceCategory) ? "kg" : "pcs";
        String expressLabel = express ? "Ya (+50%)" : "Tidak (Reguler)";
        String priceText = totalPrice != null ? currency.format(totalPrice) : "Rp0,00";

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("           MINI LAUNDRY POS             \n");
        sb.append("          NOTA PESANAN LAUNDRY          \n");
        sb.append("========================================\n");
        sb.append("Kode Pesanan     : ").append(safe(orderCode)).append('\n');
        sb.append("Tanggal Masuk    : ").append(createdText).append('\n');
        sb.append("Estimasi Selesai : ").append(estimateText).append('\n');
        sb.append("Kasir            : ").append(safe(cashierName)).append('\n');
        sb.append("----------------------------------------\n");
        sb.append("Pelanggan        : ").append(safe(customerName)).append('\n');
        sb.append("Layanan          : ").append(safe(serviceName)).append('\n');
        sb.append("Kategori         : ").append(safe(serviceCategory)).append('\n');
        sb.append("Kuantitas        : ").append(quantity != null ? quantity.stripTrailingZeros().toPlainString() : "0")
                .append(' ').append(unit).append('\n');
        sb.append("Layanan Express  : ").append(expressLabel).append('\n');
        sb.append("Status Saat Ini  : ").append(safe(status)).append('\n');
        sb.append("----------------------------------------\n");
        sb.append("TOTAL BIAYA      : ").append(priceText).append('\n');
        sb.append("========================================\n");
        sb.append("Terima kasih telah menggunakan layanan  \n");
        sb.append("Mini Laundry POS. Simpan nota ini untuk \n");
        sb.append("bukti pengambilan cucian Anda.          \n");
        sb.append("========================================\n");
        return sb.toString();
    }

    /**
     * Memformat pesanan menjadi satu baris CSV sesuai urutan kolom {@link #CSV_HEADER}.
     *
     * @return baris CSV yang telah di-escape dengan aman
     */
    public String toCsvRow() {
        String createdText = createdAt != null ? createdAt.format(CSV_DATE_TIME) : "";
        String estimateText = estimatedDoneAt != null ? estimatedDoneAt.format(CSV_DATE_TIME) : "";
        String qtyText = quantity != null ? quantity.stripTrailingZeros().toPlainString() : "0";
        String priceText = totalPrice != null ? totalPrice.toPlainString() : "0.00";

        return String.join(",",
                escapeCsv(orderCode),
                escapeCsv(customerName),
                escapeCsv(serviceName),
                escapeCsv(serviceCategory),
                escapeCsv(qtyText),
                escapeCsv(express ? "Ya" : "Tidak"),
                escapeCsv(priceText),
                escapeCsv(status),
                escapeCsv(cashierName),
                escapeCsv(createdText),
                escapeCsv(estimateText)
        );
    }

    /**
     * Menentukan status berikutnya yang valid pada alur pengerjaan pesanan.
     *
     * @return {@code DICUCI} jika saat ini {@code DITERIMA}, {@code SELESAI} jika saat ini {@code DICUCI},
     *         atau {@code null} apabila pesanan sudah selesai
     */
    public String getNextStatus() {
        if (STATUS_DITERIMA.equals(status)) {
            return STATUS_DICUCI;
        }
        if (STATUS_DICUCI.equals(status)) {
            return STATUS_SELESAI;
        }
        return null;
    }

    private String safe(String value) {
        return value != null ? value : "-";
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuote = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        if (!needsQuote) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    /**
     * Mengembalikan ID pesanan.
     *
     * @return ID pesanan
     */
    public Long getId() {
        return id;
    }

    /**
     * Menetapkan ID pesanan.
     *
     * @param id ID pesanan
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Mengembalikan kode unik pesanan.
     *
     * @return kode pesanan (misalnya {@code LDR-20261227-0001})
     */
    public String getOrderCode() {
        return orderCode;
    }

    /**
     * Menetapkan kode unik pesanan.
     *
     * @param orderCode kode pesanan baru
     */
    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    /**
     * Mengembalikan nama pelanggan.
     *
     * @return nama pelanggan
     */
    public String getCustomerName() {
        return customerName;
    }

    /**
     * Menetapkan nama pelanggan.
     *
     * @param customerName nama pelanggan
     */
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    /**
     * Mengembalikan ID layanan yang dipilih.
     *
     * @return ID layanan
     */
    public Long getServiceId() {
        return serviceId;
    }

    /**
     * Menetapkan ID layanan yang dipilih.
     *
     * @param serviceId ID layanan
     */
    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }

    /**
     * Mengembalikan nama layanan hasil JOIN tabel {@code services}.
     *
     * @return nama layanan
     */
    public String getServiceName() {
        return serviceName;
    }

    /**
     * Menetapkan nama layanan.
     *
     * @param serviceName nama layanan
     */
    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    /**
     * Mengembalikan kategori layanan ({@code KILOAN} atau {@code SATUAN}).
     *
     * @return kategori layanan
     */
    public String getServiceCategory() {
        return serviceCategory;
    }

    /**
     * Menetapkan kategori layanan.
     *
     * @param serviceCategory kategori layanan
     */
    public void setServiceCategory(String serviceCategory) {
        this.serviceCategory = serviceCategory;
    }

    /**
     * Mengembalikan ID kasir/admin yang membuat pesanan.
     *
     * @return ID pengguna
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Menetapkan ID pengguna pembuat pesanan.
     *
     * @param userId ID pengguna
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Mengembalikan nama lengkap petugas hasil JOIN tabel {@code users}.
     *
     * @return nama kasir atau admin
     */
    public String getCashierName() {
        return cashierName;
    }

    /**
     * Menetapkan nama lengkap petugas.
     *
     * @param cashierName nama petugas
     */
    public void setCashierName(String cashierName) {
        this.cashierName = cashierName;
    }

    /**
     * Mengembalikan kuantitas pesanan (kg atau pcs).
     *
     * @return kuantitas pesanan
     */
    public BigDecimal getQuantity() {
        return quantity;
    }

    /**
     * Menetapkan kuantitas pesanan.
     *
     * @param quantity kuantitas pesanan
     */
    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    /**
     * Memeriksa apakah pesanan menggunakan layanan express.
     *
     * @return {@code true} apabila express
     */
    public boolean isExpress() {
        return express;
    }

    /**
     * Menetapkan penanda layanan express.
     *
     * @param express {@code true} apabila express
     */
    public void setExpress(boolean express) {
        this.express = express;
    }

    /**
     * Mengembalikan total biaya pesanan.
     *
     * @return total biaya akhir
     */
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    /**
     * Menetapkan total biaya pesanan.
     *
     * @param totalPrice total biaya akhir
     */
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    /**
     * Mengembalikan status pesanan saat ini.
     *
     * @return status pesanan ({@code DITERIMA}, {@code DICUCI}, atau {@code SELESAI})
     */
    public String getStatus() {
        return status;
    }

    /**
     * Menetapkan status pesanan.
     *
     * @param status status pesanan
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Mengembalikan waktu pesanan dibuat.
     *
     * @return waktu pembuatan pesanan
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Menetapkan waktu pesanan dibuat.
     *
     * @param createdAt waktu pembuatan pesanan
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Mengembalikan estimasi waktu selesai pesanan.
     *
     * @return estimasi waktu selesai
     */
    public LocalDateTime getEstimatedDoneAt() {
        return estimatedDoneAt;
    }

    /**
     * Menetapkan estimasi waktu selesai pesanan.
     *
     * @param estimatedDoneAt estimasi waktu selesai
     */
    public void setEstimatedDoneAt(LocalDateTime estimatedDoneAt) {
        this.estimatedDoneAt = estimatedDoneAt;
    }
}
