package com.laundrypos.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KiloanServiceTest {

    private KiloanService service;

    @BeforeEach
    void setUp() {
        service = new KiloanService(1L, "Cuci Komplit Reguler", new BigDecimal("7000.00"), 48, true);
    }

    @Test
    @DisplayName("Perhitungan reguler di atas berat minimum sesuai harga dasar x berat")
    void calculateTotal_regularAboveMinimum() {
        BigDecimal total = service.calculateTotal(3.5);
        assertEquals(new BigDecimal("24500.00"), total);
    }

    @Test
    @DisplayName("Berat di bawah 1.0 kg tetap ditagihkan minimum 1.0 kg")
    void calculateTotal_enforcesMinimumWeight() {
        BigDecimal total = service.calculateTotal(0.4);
        assertEquals(new BigDecimal("7000.00"), total);
    }

    @Test
    @DisplayName("Overloaded method dengan express=true menambahkan biaya 50%")
    void calculateTotal_expressAddsFiftyPercent() {
        BigDecimal total = service.calculateTotal(2.0, true);
        // 2.0 * 7000 = 14000, +50% = 21000
        assertEquals(new BigDecimal("21000.00"), total);
    }

    @Test
    @DisplayName("Overloaded method dengan express=false sama dengan perhitungan reguler")
    void calculateTotal_expressFalseMatchesRegular() {
        assertEquals(service.calculateTotal(3.0), service.calculateTotal(3.0, false));
    }

    @Test
    @DisplayName("Kuantitas nol atau negatif melempar IllegalArgumentException")
    void calculateTotal_invalidQuantityThrows() {
        assertThrows(IllegalArgumentException.class, () -> service.calculateTotal(0.0));
        assertThrows(IllegalArgumentException.class, () -> service.calculateTotal(-2.5));
        assertThrows(IllegalArgumentException.class, () -> service.calculateTotal(Double.NaN, true));
    }
}
