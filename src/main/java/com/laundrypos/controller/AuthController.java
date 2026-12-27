package com.laundrypos.controller;

import com.laundrypos.config.AuthInterceptor;
import com.laundrypos.dto.LoginForm;
import com.laundrypos.model.User;
import com.laundrypos.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Controller autentikasi untuk menangani proses login dan logout berbasis {@link HttpSession}.
 */
@Controller
public class AuthController {

    private final AuthService authService;

    /**
     * Membuat instance controller autentikasi.
     *
     * @param authService layanan verifikasi kredensial BCrypt
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Menampilkan halaman login. Jika pengguna sudah masuk, dialihkan ke halaman pesanan.
     *
     * @param session sesi HTTP aktif
     * @param model   model tampilan Thymeleaf
     * @return nama template {@code login} atau pengalihan ke {@code /orders}
     */
    @GetMapping("/login")
    public String showLoginPage(HttpSession session, Model model) {
        if (session.getAttribute(AuthInterceptor.SESSION_USER_KEY) != null) {
            return "redirect:/orders";
        }
        model.addAttribute("loginForm", new LoginForm());
        return "login";
    }

    /**
     * Memproses pengiriman formulir login.
     *
     * @param loginForm          data username dan kata sandi
     * @param bindingResult      hasil validasi bean validation
     * @param request            objek permintaan HTTP untuk regenerasi sesi
     * @param model              model tampilan jika gagal
     * @param redirectAttributes pesan kilat setelah login berhasil
     * @return pengalihan ke {@code /orders} atau kembali ke {@code login}
     */
    @PostMapping("/login")
    public String processLogin(@Valid @ModelAttribute("loginForm") LoginForm loginForm,
                               BindingResult bindingResult,
                               HttpServletRequest request,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "login";
        }

        Optional<User> authenticated = authService.authenticate(loginForm.getUsername(), loginForm.getPassword());
        if (authenticated.isEmpty()) {
            model.addAttribute("loginError", "Username atau kata sandi tidak sesuai.");
            return "login";
        }

        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession newSession = request.getSession(true);
        User user = authenticated.get();
        newSession.setAttribute(AuthInterceptor.SESSION_USER_KEY, user);
        redirectAttributes.addFlashAttribute("successMessage", "Selamat datang, " + user.getFullName() + ".");
        return "redirect:/orders";
    }

    /**
     * Mengakhiri sesi login pengguna melalui metode POST.
     *
     * @param request            permintaan HTTP
     * @param redirectAttributes pesan kilat konfirmasi logout
     * @return pengalihan ke {@code /login}
     */
    @PostMapping("/logout")
    public String logoutPost(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        invalidateSession(request);
        redirectAttributes.addFlashAttribute("infoMessage", "Anda telah berhasil keluar dari sistem.");
        return "redirect:/login";
    }

    /**
     * Mengakhiri sesi login pengguna melalui tautan GET.
     *
     * @param request            permintaan HTTP
     * @param redirectAttributes pesan kilat konfirmasi logout
     * @return pengalihan ke {@code /login}
     */
    @GetMapping("/logout")
    public String logoutGet(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        invalidateSession(request);
        redirectAttributes.addFlashAttribute("infoMessage", "Anda telah berhasil keluar dari sistem.");
        return "redirect:/login";
    }

    private void invalidateSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
