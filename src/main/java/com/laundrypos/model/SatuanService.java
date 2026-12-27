package com.laundrypos.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Representasi layanan laundry kategori <strong>SATUAN</strong>.
 *
 * <p>Mewajibkan kuantitas bilangan bulat (pcs), menambahkan biaya penanganan tetap
 * per item sebesar Rp2.000,00, serta menambahkan biaya express 50% apabila dipilih.</p>
 */
public class SatuanService extends LaundryService {

    /** Biaya penanganan tetap untuk setiap item layanan satuan. */
    public static final BigDecimal HANDLING_FEE_PER_ITEM = new BigDecimal("2000.00");

    /** Persentase biaya tambahan untuk opsi express (50%). */
    public static final BigDecimal EXPRESS_SURCHARGE_RATE = new BigDecimal("0.50");

    /** Konstanta kategori layanan satuan. */
    public static final String CATEGORY_NAME = "SATUAN";

    /**
     * Membuat instance layanan laundry satuan baru.
     *
     * @param id             pengenal unik layanan
     * @param name           nama paket layanan satuan
     * @param basePrice      harga dasar per item
     * @param estimatedHours estimasi durasi pengerjaan reguler dalam jam
     * @param active         status aktif layanan
     */
    public SatuanService(Long id,
                         String name,
                         BigDecimal basePrice,
                         int estimatedHours,
                         boolean active) {
        super(id, name, basePrice, CATEGORY_NAME, estimatedHours, active);
    }

    /**
     * Menghitung total biaya layanan satuan reguler termasuk biaya penanganan tetap per item.
     *
     * @param qty jumlah item (harus bilangan bulat positif)
     * @return total biaya reguler dibulatkan ke 2 angka desimal
     * @throws IllegalArgumentException jika jumlah item {@code <= 0} atau bukan bilangan bulat
     */
    @Override
    public BigDecimal calculateTotal(double qty) {
        validateQuantity(qty);
        if (Math.floor(qty) != qty) {
            throw new IllegalArgumentException("Kuantitas layanan SATUAN harus berupa bilangan bulat.");
        }
        BigDecimal pricePerItem = basePrice.add(HANDLING_FEE_PER_ITEM);
        return pricePerItem
                .multiply(BigDecimal.valueOf(qty))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Menghitung total biaya layanan satuan dengan opsi tambahan express (+50%).
     *
     * @param qty       jumlah item (harus bilangan bulat positif)
     * @param isExpress {@code true} untuk menambahkan biaya express sebesar 50%
     * @return total biaya akhir dibulatkan ke 2 angka desimal
     * @throws IllegalArgumentException jika jumlah item {@code <= 0} atau bukan bilangan bulat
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
