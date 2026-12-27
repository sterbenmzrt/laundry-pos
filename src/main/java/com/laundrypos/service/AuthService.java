package com.laundrypos.service;

import com.laundrypos.model.User;
import com.laundrypos.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Layanan autentikasi pengguna menggunakan verifikasi hash BCrypt.
 */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * Membuat instance layanan autentikasi.
     *
     * @param userRepository  repositori data pengguna
     * @param passwordEncoder encoder kata sandi BCrypt
     */
    public AuthService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Memverifikasi kredensial login terhadap hash BCrypt yang tersimpan di basis data.
     * Kata sandi mentah tidak pernah dicatat ke dalam log.
     *
     * @param username    nama pengguna login
     * @param rawPassword kata sandi teks biasa yang dimasukkan pengguna
     * @return {@link Optional} berisi objek {@link User} jika kredensial valid
     */
    public Optional<User> authenticate(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            log.warn("Percobaan login dengan kredensial kosong ditolak.");
            return Optional.empty();
        }

        String normalizedUsername = username.trim();
        Optional<User> userOpt = userRepository.findByUsername(normalizedUsername);
        if (userOpt.isEmpty()) {
            log.warn("Login gagal: username '{}' tidak ditemukan.", normalizedUsername);
            return Optional.empty();
        }

        User user = userOpt.get();
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            log.warn("Login gagal: kata sandi tidak cocok untuk username '{}'.", normalizedUsername);
            return Optional.empty();
        }

        log.info("Login berhasil untuk pengguna '{}' dengan peran {}.", user.getUsername(), user.getRole());
        return Optional.of(user);
    }

    /**
     * Mengenkode kata sandi mentah menggunakan algoritma BCrypt.
     *
     * @param rawPassword kata sandi teks biasa
     * @return hash BCrypt
     * @throws IllegalArgumentException jika kata sandi kosong atau {@code null}
     */
    public String encodePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Kata sandi tidak boleh kosong.");
        }
        return passwordEncoder.encode(rawPassword);
    }
}
