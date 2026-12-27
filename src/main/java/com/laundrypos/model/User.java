package com.laundrypos.model;

import java.time.LocalDateTime;

/**
 * Representasi entitas pengguna aplikasi (ADMIN atau KASIR).
 */
public class User {

    /** Konstanta peran Administrator. */
    public static final String ROLE_ADMIN = "ADMIN";

    /** Konstanta peran Kasir. */
    public static final String ROLE_KASIR = "KASIR";

    private Long id;
    private String username;
    private String passwordHash;
    private String fullName;
    private String role;
    private LocalDateTime createdAt;

    /**
     * Konstruktor default tanpa argumen.
     */
    public User() {
    }

    /**
     * Konstruktor lengkap untuk membuat objek pengguna.
     *
     * @param id           pengenal unik pengguna
     * @param username     nama pengguna login
     * @param passwordHash hash kata sandi BCrypt
     * @param fullName     nama lengkap pengguna
     * @param role         peran pengguna ({@code ADMIN} atau {@code KASIR})
     * @param createdAt    waktu akun dibuat
     */
    public User(Long id, String username, String passwordHash, String fullName, String role, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
        this.createdAt = createdAt;
    }

    /**
     * Memeriksa apakah pengguna memiliki peran Administrator.
     *
     * @return {@code true} apabila peran adalah {@code ADMIN}
     */
    public boolean isAdmin() {
        return ROLE_ADMIN.equalsIgnoreCase(role);
    }

    /**
     * Memeriksa apakah pengguna memiliki peran Kasir.
     *
     * @return {@code true} apabila peran adalah {@code KASIR}
     */
    public boolean isKasir() {
        return ROLE_KASIR.equalsIgnoreCase(role);
    }

    /**
     * Mengembalikan ID pengguna.
     *
     * @return ID pengguna
     */
    public Long getId() {
        return id;
    }

    /**
     * Menetapkan ID pengguna.
     *
     * @param id ID pengguna
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Mengembalikan username login.
     *
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Menetapkan username login.
     *
     * @param username username baru
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Mengembalikan hash password BCrypt.
     *
     * @return hash password
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Menetapkan hash password BCrypt.
     *
     * @param passwordHash hash password baru
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Mengembalikan nama lengkap pengguna.
     *
     * @return nama lengkap
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Menetapkan nama lengkap pengguna.
     *
     * @param fullName nama lengkap baru
     */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /**
     * Mengembalikan peran pengguna.
     *
     * @return {@code ADMIN} atau {@code KASIR}
     */
    public String getRole() {
        return role;
    }

    /**
     * Menetapkan peran pengguna.
     *
     * @param role peran baru
     */
    public void setRole(String role) {
        this.role = role;
    }

    /**
     * Mengembalikan waktu pembuatan akun.
     *
     * @return waktu pembuatan
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Menetapkan waktu pembuatan akun.
     *
     * @param createdAt waktu pembuatan
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
