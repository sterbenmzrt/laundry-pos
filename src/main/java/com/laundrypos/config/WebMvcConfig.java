package com.laundrypos.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Konfigurasi Spring MVC untuk mendaftarkan {@link AuthInterceptor}.
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    /**
     * Membuat konfigurasi MVC dengan interceptor autentikasi.
     *
     * @param authInterceptor interceptor sesi dan RBAC
     */
    public WebMvcConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    /**
     * Mendaftarkan interceptor ke seluruh rute aplikasi kecuali halaman login, logout,
     * aset statis CSS, dan halaman error.
     *
     * @param registry registri interceptor Spring MVC
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/logout", "/css/**", "/js/**", "/error");
    }
}
