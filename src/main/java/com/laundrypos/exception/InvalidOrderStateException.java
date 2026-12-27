package com.laundrypos.exception;

/**
 * Eksepsi yang dilempar apabila terjadi transisi status pesanan atau kondisi bisnis yang tidak valid.
 */
public class InvalidOrderStateException extends RuntimeException {

    /**
     * Membuat eksepsi dengan pesan kesalahan status pesanan.
     *
     * @param message penjelasan mengapa status atau tindakan tidak diizinkan
     */
    public InvalidOrderStateException(String message) {
        super(message);
    }
}
