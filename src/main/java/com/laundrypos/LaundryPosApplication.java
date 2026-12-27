package com.laundrypos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Titik masuk utama (entry point) untuk aplikasi web Mini Laundry POS.
 *
 * <p>Aplikasi ini menggunakan Spring Boot, Thymeleaf, explicit {@code JdbcTemplate},
 * dan MySQL 8 untuk memenuhi 9 unit kompetensi sertifikasi BNSP Junior/Programmer.</p>
 */
@SpringBootApplication
public class LaundryPosApplication {

    /**
     * Konstruktor default untuk aplikasi Spring Boot.
     */
    public LaundryPosApplication() {
    }

    /**
     * Menjalankan konteks aplikasi Spring Boot Mini Laundry POS.
     *
     * @param args argumen baris perintah saat aplikasi dijalankan
     */
    public static void main(String[] args) {
        SpringApplication.run(LaundryPosApplication.class, args);
    }
}
