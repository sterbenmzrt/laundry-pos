package com.laundrypos.model;

import java.math.BigDecimal;

/**
 * Kontrak perhitungan total biaya untuk layanan laundry.
 *
 * <p>Mendemonstrasikan konsep <em>method overloading</em> pada antarmuka OOP
 * antara perhitungan tarif reguler dan tarif dengan opsi express.</p>
 */
public interface Billable {

    /**
     * Menghitung total biaya layanan reguler berdasarkan kuantitas.
     *
     * @param qty berat (kg) untuk layanan kiloan atau jumlah potong (pcs) untuk layanan satuan
     * @return total biaya yang sudah dibulatkan hingga dua angka di belakang koma
     * @throws IllegalArgumentException jika kuantitas tidak valid (nol, negatif, atau bukan bilangan bulat pada layanan satuan)
     */
    BigDecimal calculateTotal(double qty);

    /**
     * Menghitung total biaya layanan dengan opsi express (overloaded method).
     *
     * @param qty       berat (kg) untuk layanan kiloan atau jumlah potong (pcs) untuk layanan satuan
     * @param isExpress {@code true} apabila pelanggan memilih layanan express dengan biaya tambahan
     * @return total biaya akhir yang sudah dibulatkan hingga dua angka di belakang koma
     * @throws IllegalArgumentException jika kuantitas tidak valid
     */
    BigDecimal calculateTotal(double qty, boolean isExpress);
}
