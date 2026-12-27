package com.laundrypos.model;

import java.math.BigDecimal;

/**
 * Kelas abstrak induk untuk seluruh jenis layanan laundry.
 *
 * <p>Menerapkan enkapsulasi atribut layanan serta mengimplementasikan kontrak {@link Billable}.
 * Perhitungan harga spesifik diimplementasikan oleh kelas turunan seperti
 * {@link KiloanService} dan {@link SatuanService}.</p>
 */
public abstract class LaundryService implements Billable {

    private Long id;

    /** Nama layanan laundry. */
    protected String name;

    /** Harga dasar per satuan layanan (kg atau item). */
    protected BigDecimal basePrice;

    /** Kategori layanan ({@code KILOAN} atau {@code SATUAN}). */
    protected String category;

    /** Estimasi waktu pengerjaan reguler dalam satuan jam. */
    protected int estimatedHours;

    /** Status aktif layanan untuk dapat dipilih pada pesanan baru. */
    protected boolean active;

    /**
     * Konstruktor default tanpa argumen.
     */
    protected LaundryService() {
    }

    /**
     * Konstruktor lengkap untuk menginisialisasi atribut dasar layanan laundry.
     *
     * @param id             pengenal unik layanan di basis data
     * @param name           nama paket layanan
     * @param basePrice      harga dasar layanan
     * @param category       kategori layanan ({@code KILOAN} atau {@code SATUAN})
     * @param estimatedHours estimasi durasi pengerjaan reguler dalam jam
     * @param active         status aktif layanan
     */
    protected LaundryService(Long id,
                             String name,
                             BigDecimal basePrice,
                             String category,
                             int estimatedHours,
                             boolean active) {
        this.id = id;
        this.name = name;
        this.basePrice = basePrice;
        this.category = category;
        this.estimatedHours = estimatedHours;
        this.active = active;
    }

    /**
     * Memvalidasi bahwa kuantitas bernilai positif dan merupakan bilangan berhingga.
     *
     * @param qty kuantitas yang akan divalidasi
     * @throws IllegalArgumentException jika kuantitas {@code <= 0}, {@code NaN}, atau tak hingga
     */
    protected void validateQuantity(double qty) {
        if (Double.isNaN(qty) || Double.isInfinite(qty) || qty <= 0.0) {
            throw new IllegalArgumentException("Kuantitas harus lebih dari 0.");
        }
    }

    /**
     * Menghitung estimasi jam pengerjaan berdasarkan opsi layanan express.
     *
     * @param isExpress {@code true} apabila menggunakan layanan express (durasi dipangkas setengah)
     * @return estimasi jam pengerjaan minimal 1 jam
     */
    public int calculateEstimatedHours(boolean isExpress) {
        if (!isExpress) {
            return estimatedHours;
        }
        return Math.max(1, estimatedHours / 2);
    }

    /**
     * Mengembalikan pengenal unik layanan.
     *
     * @return ID layanan
     */
    public Long getId() {
        return id;
    }

    /**
     * Menetapkan pengenal unik layanan.
     *
     * @param id ID layanan
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Mengembalikan nama layanan laundry.
     *
     * @return nama layanan
     */
    public String getName() {
        return name;
    }

    /**
     * Menetapkan nama layanan laundry.
     *
     * @param name nama layanan baru
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Mengembalikan harga dasar layanan.
     *
     * @return harga dasar per kg atau per item
     */
    public BigDecimal getBasePrice() {
        return basePrice;
    }

    /**
     * Menetapkan harga dasar layanan.
     *
     * @param basePrice harga dasar baru
     */
    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    /**
     * Mengembalikan kategori layanan.
     *
     * @return {@code KILOAN} atau {@code SATUAN}
     */
    public String getCategory() {
        return category;
    }

    /**
     * Menetapkan kategori layanan.
     *
     * @param category kategori layanan baru
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Mengembalikan estimasi jam pengerjaan reguler.
     *
     * @return estimasi jam pengerjaan
     */
    public int getEstimatedHours() {
        return estimatedHours;
    }

    /**
     * Menetapkan estimasi jam pengerjaan reguler.
     *
     * @param estimatedHours estimasi jam baru
     */
    public void setEstimatedHours(int estimatedHours) {
        this.estimatedHours = estimatedHours;
    }

    /**
     * Memeriksa apakah layanan sedang aktif.
     *
     * @return {@code true} jika layanan aktif
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Menetapkan status aktif layanan.
     *
     * @param active status aktif baru
     */
    public void setActive(boolean active) {
        this.active = active;
    }
}
