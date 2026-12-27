package com.laundrypos.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO formulir login pengguna.
 */
public class LoginForm {

    @NotBlank(message = "Username wajib diisi.")
    private String username;

    @NotBlank(message = "Kata sandi wajib diisi.")
    private String password;

    /**
     * Konstruktor default.
     */
    public LoginForm() {
    }

    /**
     * Mengembalikan username yang diinputkan.
     *
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Menetapkan username.
     *
     * @param username username login
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Mengembalikan kata sandi yang diinputkan.
     *
     * @return kata sandi
     */
    public String getPassword() {
        return password;
    }

    /**
     * Menetapkan kata sandi.
     *
     * @param password kata sandi login
     */
    public void setPassword(String password) {
        this.password = password;
    }
}
