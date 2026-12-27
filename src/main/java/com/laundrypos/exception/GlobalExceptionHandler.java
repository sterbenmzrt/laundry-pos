package com.laundrypos.exception;

import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Penangan eksepsi global ({@code @ControllerAdvice}) untuk seluruh controller MVC.
 *
 * <p>Mengembalikan tampilan {@code error.html} berbahasa Indonesia yang ramah pengguna
 * tanpa menampilkan stack trace sensitif.</p>
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Konstruktor default.
     */
    public GlobalExceptionHandler() {
    }

    /**
     * Menangani kasus data tidak ditemukan (HTTP 404).
     *
     * @param ex       eksepsi sumber daya tidak ditemukan
     * @param response objek respons HTTP
     * @param model    model tampilan Thymeleaf
     * @return nama template halaman error
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleNotFound(ResourceNotFoundException ex, HttpServletResponse response, Model model) {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        log.warn("Sumber daya tidak ditemukan: {}", ex.getMessage());
        return populateErrorModel(model, 404, "Data Tidak Ditemukan", ex.getMessage());
    }

    /**
     * Menangani pelanggaran transisi status pesanan atau aturan bisnis (HTTP 400).
     *
     * @param ex       eksepsi status pesanan tidak valid
     * @param response objek respons HTTP
     * @param model    model tampilan Thymeleaf
     * @return nama template halaman error
     */
    @ExceptionHandler(InvalidOrderStateException.class)
    public String handleInvalidOrderState(InvalidOrderStateException ex, HttpServletResponse response, Model model) {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        log.warn("Transisi status pesanan tidak valid: {}", ex.getMessage());
        return populateErrorModel(model, 400, "Perubahan Status Tidak Valid", ex.getMessage());
    }

    /**
     * Menangani argumen input tidak valid (HTTP 400).
     *
     * @param ex       eksepsi argumen ilegal
     * @param response objek respons HTTP
     * @param model    model tampilan Thymeleaf
     * @return nama template halaman error
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException ex, HttpServletResponse response, Model model) {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        log.warn("Input tidak valid: {}", ex.getMessage());
        return populateErrorModel(model, 400, "Input Tidak Valid", ex.getMessage());
    }

    /**
     * Menangani kegagalan pembacaan atau penulisan berkas nota/CSV (HTTP 500).
     *
     * @param ex       eksepsi penyimpanan berkas
     * @param response objek respons HTTP
     * @param model    model tampilan Thymeleaf
     * @return nama template halaman error
     */
    @ExceptionHandler(FileStorageException.class)
    public String handleFileStorage(FileStorageException ex, HttpServletResponse response, Model model) {
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        log.error("Kesalahan penyimpanan berkas: {}", ex.getMessage(), ex);
        return populateErrorModel(model, 500, "Kesalahan Penyimpanan Berkas", ex.getMessage());
    }

    /**
     * Menangani eksepsi umum yang tidak tertangani secara spesifik (HTTP 500).
     *
     * @param ex       eksepsi tidak terduga
     * @param response objek respons HTTP
     * @param model    model tampilan Thymeleaf
     * @return nama template halaman error
     */
    @ExceptionHandler(Exception.class)
    public String handleUnexpected(Exception ex, HttpServletResponse response, Model model) {
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        log.error("Kesalahan sistem tidak terduga", ex);
        return populateErrorModel(model, 500, "Terjadi Kesalahan Sistem",
                "Maaf, sistem mengalami kendala saat memproses permintaan Anda. Silakan coba beberapa saat lagi.");
    }

    private String populateErrorModel(Model model, int statusCode, String title, String message) {
        model.addAttribute("statusCode", statusCode);
        model.addAttribute("errorTitle", title);
        model.addAttribute("errorMessage", message);
        return "error";
    }
}
