package com.laundrypos.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SatuanServiceTest {

    private SatuanService service;

    @BeforeEach
    void setUp() {
        service = new SatuanService(3L, "Cuci Bed Cover", new BigDecimal("25000.00"), 48, true);
    }

    @Test
    @DisplayName("Perhitungan reguler menambahkan biaya penanganan tetap Rp2.000 per item")
    void calculateTotal_regularIncludesHandlingFee() {
        BigDecimal total = service.calculateTotal(2.0);
        // (25000 + 2000) * 2 = 54000
        assertEquals(new BigDecimal("54000.00"), total);
    }

    @Test
    @DisplayName("Overloaded method dengan express=true menambahkan biaya 50% dari total reguler")
    void calculateTotal_expressAddsFiftyPercent() {
        BigDecimal total = service.calculateTotal(1.0, true);
        // (25000 + 2000) * 1.5 = 40500
        assertEquals(new BigDecimal("40500.00"), total);
    }

    @Test
    @DisplayName("Overloaded method dengan express=false identik dengan tarif reguler")
    void calculateTotal_expressFalseMatchesRegular() {
        assertEquals(service.calculateTotal(3.0), service.calculateTotal(3.0, false));
    }

    @Test
    @DisplayName("Kuantitas pecahan pada layanan SATUAN melempar IllegalArgumentException")
    void calculateTotal_nonIntegerQuantityThrows() {
        assertThrows(IllegalArgumentException.class, () -> service.calculateTotal(1.5));
        assertThrows(IllegalArgumentException.class, () -> service.calculateTotal(2.25, true));
    }

    @Test
    @DisplayName("Kuantitas nol atau negatif melempar IllegalArgumentException")
    void calculateTotal_zeroOrNegativeThrows() {
        assertThrows(IllegalArgumentException.class, () -> service.calculateTotal(0));
        assertThrows(IllegalArgumentException.class, () -> service.calculateTotal(-1));
    }
}
