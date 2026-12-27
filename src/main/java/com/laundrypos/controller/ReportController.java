package com.laundrypos.controller;

import com.laundrypos.config.AuthInterceptor;
import com.laundrypos.model.RevenueReport;
import com.laundrypos.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.util.List;

/**
 * Controller laporan rekapitulasi pendapatan per kategori layanan (khusus peran {@code ADMIN}).
 */
@Controller
@RequestMapping("/reports")
public class ReportController {

    private final OrderService orderService;

    /**
     * Membuat instance controller laporan pendapatan.
     *
     * @param orderService layanan agregasi laporan pendapatan
     */
    public ReportController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Menampilkan ringkasan pendapatan dari pesanan berstatus {@code SELESAI}
     * yang dikelompokkan berdasarkan kategori layanan.
     *
     * @param session sesi HTTP pengguna aktif
     * @param model   model tampilan Thymeleaf
     * @return nama template {@code reports}
     */
    @GetMapping
    public String showRevenueReport(HttpSession session, Model model) {
        List<RevenueReport> reports = orderService.getRevenueReport();

        long grandTotalOrders = reports.stream()
                .mapToLong(RevenueReport::getTotalOrders)
                .sum();
        BigDecimal grandTotalRevenue = reports.stream()
                .map(RevenueReport::getTotalRevenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("reports", reports);
        model.addAttribute("grandTotalOrders", grandTotalOrders);
        model.addAttribute("grandTotalRevenue", grandTotalRevenue);
        model.addAttribute("currentUser", session.getAttribute(AuthInterceptor.SESSION_USER_KEY));
        model.addAttribute("activePage", "reports");
        return "reports";
    }
}
