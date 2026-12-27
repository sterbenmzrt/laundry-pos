package com.laundrypos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Konfigurasi bean keamanan untuk hashing dan verifikasi kata sandi berbasis BCrypt.
 */
@Configuration
public class SecurityBeanConfig {

    /**
     * Konstruktor default.
     */
    public SecurityBeanConfig() {
    }

    /**
     * Menyediakan bean {@link BCryptPasswordEncoder} dengan faktor kekuatan 10.
     *
     * @return encoder BCrypt siap pakai
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }
}
