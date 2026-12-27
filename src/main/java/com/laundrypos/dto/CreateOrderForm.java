package com.laundrypos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO formulir pembuatan pesanan laundry baru dengan validasi sisi server.
 */
public class CreateOrderForm {

    @NotBlank(message = "Nama pelanggan wajib diisi.")
    @Size(max = 100, message = "Nama pelanggan maksimal 100 karakter.")
    private String customerName;

    @NotNull(message = "Pilih salah satu layanan laundry.")
    private Long serviceId;

    @NotNull(message = "Kuantitas wajib diisi.")
    @DecimalMin(value = "0.1", message = "Kuantitas minimal 0,1.")
    private BigDecimal quantity;

    private boolean express;

    /**
     * Konstruktor default.
     */
    public CreateOrderForm() {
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
     * Mengembalikan ID layanan terpilih.
     *
     * @return ID layanan
     */
    public Long getServiceId() {
        return serviceId;
    }

    /**
     * Menetapkan ID layanan terpilih.
     *
     * @param serviceId ID layanan
     */
    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }

    /**
     * Mengembalikan kuantitas cucian (kg atau pcs).
     *
     * @return kuantitas
     */
    public BigDecimal getQuantity() {
        return quantity;
    }

    /**
     * Menetapkan kuantitas cucian.
     *
     * @param quantity kuantitas
     */
    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    /**
     * Memeriksa apakah opsi express dipilih.
     *
     * @return {@code true} apabila express
     */
    public boolean isExpress() {
        return express;
    }

    /**
     * Menetapkan opsi express.
     *
     * @param express {@code true} apabila express
     */
    public void setExpress(boolean express) {
        this.express = express;
    }
}
