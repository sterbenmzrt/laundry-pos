package com.laundrypos.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Representasi layanan laundry kategori <strong>KILOAN</strong>.
 *
 * <p>Menerapkan aturan berat minimum {@value #MINIMUM_WEIGHT_KG} kg serta biaya tambahan
 * express sebesar 50% dari subtotal reguler.</p>
 */
public class KiloanService extends LaundryService {

    /** Batas berat minimum penagihan layanan kiloan (dalam kilogram). */
    public static final double MINIMUM_WEIGHT_KG = 1.0;

    /** Persentase biaya tambahan untuk opsi express (50%). */
    public static final BigDecimal EXPRESS_SURCHARGE_RATE = new BigDecimal("0.50");

    /** Konstanta kategori layanan kiloan. */
    public static final String CATEGORY_NAME = "KILOAN";

    /**
     * Membuat instance layanan laundry kiloan baru.
     *
     * @param id             pengenal unik layanan
     * @param name           nama paket layanan kiloan
     * @param basePrice      harga dasar per kilogram
     * @param estimatedHours estimasi durasi pengerjaan reguler dalam jam
     * @param active         status aktif layanan
     */
    public KiloanService(Long id,
                         String name,
                         BigDecimal basePrice,
                         int estimatedHours,
                         boolean active) {
        super(id, name, basePrice, CATEGORY_NAME, estimatedHours, active);
    }

    /**
     * Menghitung total biaya layanan kiloan reguler dengan aturan berat minimum 1,0 kg.
     *
     * @param qty berat cucian dalam kilogram
     * @return total biaya reguler dibulatkan ke 2 angka desimal
     * @throws IllegalArgumentException jika berat {@code <= 0} atau tidak valid
     */
    @Override
    public BigDecimal calculateTotal(double qty) {
        validateQuantity(qty);
        double billableWeight = Math.max(qty, MINIMUM_WEIGHT_KG);
        return basePrice
                .multiply(BigDecimal.valueOf(billableWeight))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Menghitung total biaya layanan kiloan dengan opsi tambahan express (+50%).
     *
     * @param qty       berat cucian dalam kilogram
     * @param isExpress {@code true} untuk menambahkan biaya express sebesar 50%
     * @return total biaya akhir dibulatkan ke 2 angka desimal
     * @throws IllegalArgumentException jika berat {@code <= 0} atau tidak valid
     */
    @Override
    public BigDecimal calculateTotal(double qty, boolean isExpress) {
        BigDecimal regularTotal = calculateTotal(qty);
        if (!isExpress) {
            return regularTotal;
        }
        BigDecimal surcharge = regularTotal.multiply(EXPRESS_SURCHARGE_RATE);
        return regularTotal.add(surcharge).setScale(2, RoundingMode.HALF_UP);
    }
}
