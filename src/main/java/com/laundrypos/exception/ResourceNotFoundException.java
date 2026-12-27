package com.laundrypos.exception;

/**
 * Eksepsi yang dilempar apabila data yang diminta tidak ditemukan di basis data.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Membuat eksepsi dengan pesan kesalahan yang jelas.
     *
     * @param message penjelasan sumber daya yang tidak ditemukan
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
