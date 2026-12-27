package com.laundrypos.service;

import com.laundrypos.model.User;
import com.laundrypos.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String ADMIN_SEED_HASH = "$2a$10$XfHr4R3DmUy2MsZR8bJfO.R8POyFI0h5sOv7gVS3QXyhN33nP1eIm";
    private static final String KASIR_SEED_HASH = "$2a$10$5mY6FNGI3Wac4f8MSJU5reOPUozKo5s7p6xCXU0jjIJY1vZhIUAuG";

    @Mock
    private UserRepository userRepository;

    private BCryptPasswordEncoder passwordEncoder;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(10);
        authService = new AuthService(userRepository, passwordEncoder);
    }

    @Test
    @DisplayName("Login berhasil dengan kredensial BCrypt yang sesuai")
    void authenticate_validCredentialsSuccess() {
        User admin = new User(1L, "admin", ADMIN_SEED_HASH, "Administrator Laundry", "ADMIN", LocalDateTime.now());
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        Optional<User> result = authService.authenticate("admin", "admin123");

        assertTrue(result.isPresent());
        assertEquals("ADMIN", result.get().getRole());
    }

    @Test
    @DisplayName("Login gagal jika kata sandi salah")
    void authenticate_wrongPasswordEmpty() {
        User kasir = new User(2L, "kasir", KASIR_SEED_HASH, "Kasir Utama", "KASIR", LocalDateTime.now());
        when(userRepository.findByUsername("kasir")).thenReturn(Optional.of(kasir));

        Optional<User> result = authService.authenticate("kasir", "salah123");

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Login gagal jika username tidak ditemukan atau kosong")
    void authenticate_unknownOrBlankUsernameEmpty() {
        when(userRepository.findByUsername("tidakada")).thenReturn(Optional.empty());

        assertTrue(authService.authenticate("tidakada", "rahasia").isEmpty());
        assertTrue(authService.authenticate(" ", "admin123").isEmpty());
        assertTrue(authService.authenticate("admin", "").isEmpty());
    }

    @Test
    @DisplayName("Hash BCrypt pada sql/schema.sql cocok dengan admin123 dan kasir123")
    void seededHashes_matchDefaultCredentials() {
        assertTrue(passwordEncoder.matches("admin123", ADMIN_SEED_HASH));
        assertTrue(passwordEncoder.matches("kasir123", KASIR_SEED_HASH));
    }

    @Test
    @DisplayName("encodePassword menolak kata sandi kosong")
    void encodePassword_blankThrows() {
        assertThrows(IllegalArgumentException.class, () -> authService.encodePassword("   "));
    }
}
