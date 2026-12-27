package com.laundrypos.model;

import java.math.BigDecimal;

/**
 * DTO ringkasan pendapatan per kategori layanan dari hasil kueri DQL agregasi.
 */
public class RevenueReport {

    private String category;
    private long totalOrders;
    private BigDecimal totalQuantity;
    private BigDecimal totalRevenue;

    /**
     * Konstruktor default tanpa argumen.
     */
    public RevenueReport() {
    }

    /**
     * Membuat DTO ringkasan pendapatan untuk satu kategori layanan.
     *
     * @param category      kategori layanan ({@code KILOAN} atau {@code SATUAN})
     * @param totalOrders   jumlah pesanan berstatus {@code SELESAI}
     * @param totalQuantity total berat (kg) atau jumlah item (pcs)
     * @param totalRevenue  total pendapatan kategori dalam rupiah
     */
    public RevenueReport(String category, long totalOrders, BigDecimal totalQuantity, BigDecimal totalRevenue) {
        this.category = category;
        this.totalOrders = totalOrders;
        this.totalQuantity = totalQuantity;
        this.totalRevenue = totalRevenue;
    }

    /**
     * Mengembalikan kategori layanan.
     *
     * @return kategori layanan
     */
    public String getCategory() {
        return category;
    }

    /**
     * Menetapkan kategori layanan.
     *
     * @param category kategori layanan
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Mengembalikan jumlah pesanan selesai.
     *
     * @return jumlah pesanan
     */
    public long getTotalOrders() {
        return totalOrders;
    }

    /**
     * Menetapkan jumlah pesanan selesai.
     *
     * @param totalOrders jumlah pesanan
     */
    public void setTotalOrders(long totalOrders) {
        this.totalOrders = totalOrders;
    }

    /**
     * Mengembalikan total kuantitas pada kategori ini.
     *
     * @return total kuantitas
     */
    public BigDecimal getTotalQuantity() {
        return totalQuantity;
    }

    /**
     * Menetapkan total kuantitas.
     *
     * @param totalQuantity total kuantitas
     */
    public void setTotalQuantity(BigDecimal totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    /**
     * Mengembalikan total pendapatan pada kategori ini.
     *
     * @return total pendapatan
     */
    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    /**
     * Menetapkan total pendapatan.
     *
     * @param totalRevenue total pendapatan
     */
    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
}
