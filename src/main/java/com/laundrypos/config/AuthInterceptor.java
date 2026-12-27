package com.laundrypos.config;

import com.laundrypos.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor autentikasi dan otorisasi berbasis {@link HttpSession} dan peran (RBAC).
 *
 * <p>Mengarahkan pengguna yang belum login ke halaman {@code /login} serta membatasi
 * rute {@code /services/**} dan {@code /reports/**} khusus untuk peran {@code ADMIN}.</p>
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    /** Nama atribut sesi yang menyimpan objek pengguna yang sedang login. */
    public static final String SESSION_USER_KEY = "loggedInUser";

    private static final Logger log = LoggerFactory.getLogger(AuthInterceptor.class);

    /**
     * Konstruktor default.
     */
    public AuthInterceptor() {
    }

    /**
     * Memeriksa sesi login dan izin akses sebelum permintaan diteruskan ke controller.
     *
     * @param request  permintaan HTTP masuk
     * @param response respons HTTP keluar
     * @param handler  handler tujuan
     * @return {@code true} jika akses diizinkan, atau {@code false} jika dialihkan/ditolak
     * @throws Exception jika terjadi kegagalan saat mengalihkan respons
     */
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        String uri = request.getRequestURI();
        HttpSession session = request.getSession(false);
        User user = session != null ? (User) session.getAttribute(SESSION_USER_KEY) : null;

        if (user == null) {
            log.debug("Akses tanpa sesi ke {}, mengalihkan ke /login", uri);
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        boolean adminOnlyPath = uri.startsWith("/services") || uri.startsWith("/reports");
        if (adminOnlyPath && !user.isAdmin()) {
            log.warn("Pengguna {} (role={}) ditolak mengakses rute khusus ADMIN: {}",
                    user.getUsername(), user.getRole(), uri);
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Akses ditolak. Halaman ini hanya dapat diakses oleh Administrator.");
            return false;
        }

        return true;
    }
}
