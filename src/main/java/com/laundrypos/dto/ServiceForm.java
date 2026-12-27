package com.laundrypos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO formulir penambahan dan pembaruan master layanan laundry.
 */
public class ServiceForm {

    @NotBlank(message = "Nama layanan wajib diisi.")
    @Size(max = 100, message = "Nama layanan maksimal 100 karakter.")
    private String name;

    @NotBlank(message = "Kategori layanan wajib dipilih.")
    @Pattern(regexp = "KILOAN|SATUAN", message = "Kategori harus KILOAN atau SATUAN.")
    private String category;

    @NotNull(message = "Harga dasar wajib diisi.")
    @DecimalMin(value = "500", message = "Harga dasar minimal Rp500.")
    private BigDecimal basePrice;

    @Min(value = 1, message = "Estimasi pengerjaan minimal 1 jam.")
    private int estimatedHours = 24;

    private boolean active = true;

    /**
     * Konstruktor default.
     */
    public ServiceForm() {
    }

    /**
     * Mengembalikan nama layanan.
     *
     * @return nama layanan
     */
    public String getName() {
        return name;
    }

    /**
     * Menetapkan nama layanan.
     *
     * @param name nama layanan
     */
    public void setName(String name) {
        this.name = name;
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
     * @param category kategori layanan
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Mengembalikan harga dasar layanan.
     *
     * @return harga dasar
     */
    public BigDecimal getBasePrice() {
        return basePrice;
    }

    /**
     * Menetapkan harga dasar layanan.
     *
     * @param basePrice harga dasar
     */
    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    /**
     * Mengembalikan estimasi jam pengerjaan reguler.
     *
     * @return estimasi jam
     */
    public int getEstimatedHours() {
        return estimatedHours;
    }

    /**
     * Menetapkan estimasi jam pengerjaan reguler.
     *
     * @param estimatedHours estimasi jam
     */
    public void setEstimatedHours(int estimatedHours) {
        this.estimatedHours = estimatedHours;
    }

    /**
     * Memeriksa status aktif layanan.
     *
     * @return {@code true} apabila aktif
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Menetapkan status aktif layanan.
     *
     * @param active status aktif
     */
    public void setActive(boolean active) {
        this.active = active;
    }
}
