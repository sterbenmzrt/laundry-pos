package com.laundrypos.exception;

/**
 * Eksepsi yang dilempar apabila terjadi kegagalan saat membaca atau menulis berkas lokal
 * (nota {@code .txt} atau rekap {@code .csv}).
 */
public class FileStorageException extends RuntimeException {

    /**
     * Membuat eksepsi penyimpanan berkas dengan pesan kesalahan.
     *
     * @param message penjelasan kegagalan operasi berkas
     */
    public FileStorageException(String message) {
        super(message);
    }

    /**
     * Membuat eksepsi penyimpanan berkas dengan pesan dan penyebab asli.
     *
     * @param message penjelasan kegagalan operasi berkas
     * @param cause   eksepsi penyebab asli (misalnya {@code IOException})
     */
    public FileStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
