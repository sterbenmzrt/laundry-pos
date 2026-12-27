package com.laundrypos.controller;

import com.laundrypos.config.AuthInterceptor;
import com.laundrypos.dto.CreateOrderForm;
import com.laundrypos.exception.InvalidOrderStateException;
import com.laundrypos.model.LaundryOrder;
import com.laundrypos.model.User;
import com.laundrypos.service.LaundryCatalogService;
import com.laundrypos.service.OrderService;
import com.laundrypos.service.ReceiptFileService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Controller utama untuk dashboard antrean pesanan, pembuatan pesanan baru,
 * pembaruan status, cetak/baca nota ({@code .txt}), dan ekspor CSV.
 */
@Controller
public class DashboardController {

    private final OrderService orderService;
    private final LaundryCatalogService catalogService;
    private final ReceiptFileService receiptFileService;

    /**
     * Membuat instance controller dashboard pesanan.
     *
     * @param orderService       layanan logika pesanan dan pengurutan manual
     * @param catalogService     layanan katalog layanan laundry
     * @param receiptFileService layanan baca/tulis nota {@code .txt} dan ekspor {@code .csv}
     */
    public DashboardController(OrderService orderService,
                               LaundryCatalogService catalogService,
                               ReceiptFileService receiptFileService) {
        this.orderService = orderService;
        this.catalogService = catalogService;
        this.receiptFileService = receiptFileService;
    }

    /**
     * Mengarahkan halaman akar ke daftar antrean pesanan.
     *
     * @return pengalihan ke {@code /orders}
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/orders";
    }

    /**
     * Menampilkan halaman antrean pesanan dengan ringkasan KPI, filter status,
     * dan pengurutan array manual ({@code estimate} atau {@code price}).
     *
     * @param status  filter status opsional
     * @param sort    kunci pengurutan opsional ({@code estimate} atau {@code price})
     * @param session sesi HTTP pengguna aktif
     * @param model   model tampilan Thymeleaf
     * @return nama template {@code orders}
     */
    @GetMapping("/orders")
    public String listOrders(@RequestParam(value = "status", required = false) String status,
                             @RequestParam(value = "sort", required = false) String sort,
                             HttpSession session,
                             Model model) {
        List<LaundryOrder> orders = orderService.getOrders(status, sort);
        Map<String, Long> statusCounts = orderService.getOrderStatusCounts();
        long totalOrders = statusCounts.values().stream().mapToLong(Long::longValue).sum();

        model.addAttribute("orders", orders);
        model.addAttribute("statusCounts", statusCounts);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("selectedStatus", status != null ? status.toUpperCase() : "");
        model.addAttribute("selectedSort", sort != null ? sort.toLowerCase() : "");
        model.addAttribute("currentUser", session.getAttribute(AuthInterceptor.SESSION_USER_KEY));
        model.addAttribute("activePage", "orders");
        return "orders";
    }

    /**
     * Menampilkan formulir pencatatan pesanan baru.
     *
     * @param session sesi HTTP pengguna aktif
     * @param model   model tampilan Thymeleaf
     * @return nama template {@code order-form}
     */
    @GetMapping("/orders/new")
    public String showCreateOrderForm(HttpSession session, Model model) {
        model.addAttribute("orderForm", new CreateOrderForm());
        model.addAttribute("services", catalogService.getActiveServices());
        model.addAttribute("currentUser", session.getAttribute(AuthInterceptor.SESSION_USER_KEY));
        model.addAttribute("activePage", "new-order");
        return "order-form";
    }

    /**
     * Memproses pembuatan pesanan baru dengan validasi sisi server.
     *
     * @param orderForm          data formulir pesanan
     * @param bindingResult      hasil validasi Jakarta Bean Validation
     * @param session            sesi HTTP pengguna aktif
     * @param model              model tampilan jika validasi gagal
     * @param redirectAttributes pesan kilat konfirmasi
     * @return pengalihan ke halaman nota {@code /orders/{id}/receipt} atau kembali ke {@code order-form}
     */
    @PostMapping("/orders/new")
    public String createOrder(@Valid @ModelAttribute("orderForm") CreateOrderForm orderForm,
                              BindingResult bindingResult,
                              HttpSession session,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        User currentUser = (User) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        if (bindingResult.hasErrors()) {
            model.addAttribute("services", catalogService.getActiveServices());
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("activePage", "new-order");
            return "order-form";
        }

        try {
            LaundryOrder created = orderService.createOrder(
                    orderForm.getCustomerName(),
                    orderForm.getServiceId(),
                    orderForm.getQuantity().doubleValue(),
                    orderForm.isExpress(),
                    currentUser.getId()
            );
            redirectAttributes.addFlashAttribute("successMessage",
                    "Pesanan " + created.getOrderCode() + " berhasil disimpan.");
            return "redirect:/orders/" + created.getId() + "/receipt";
        } catch (IllegalArgumentException | InvalidOrderStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("services", catalogService.getActiveServices());
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("activePage", "new-order");
            return "order-form";
        }
    }

    /**
     * Memperbarui status pesanan mengikuti alur valid {@code DITERIMA -> DICUCI -> SELESAI}.
     *
     * @param id                 ID pesanan
     * @param targetStatus       status tujuan
     * @param statusFilter       filter status aktif untuk mempertahankan tampilan
     * @param sort               kunci pengurutan aktif untuk mempertahankan tampilan
     * @param redirectAttributes pesan kilat hasil pembaruan
     * @return pengalihan kembali ke daftar pesanan
     */
    @PostMapping("/orders/{id}/status")
    public String updateStatus(@PathVariable("id") Long id,
                               @RequestParam("status") String targetStatus,
                               @RequestParam(value = "currentStatus", required = false) String statusFilter,
                               @RequestParam(value = "sort", required = false) String sort,
                               RedirectAttributes redirectAttributes) {
        try {
            LaundryOrder updated = orderService.updateOrderStatus(id, targetStatus);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Status pesanan " + updated.getOrderCode() + " diperbarui menjadi " + updated.getStatus() + ".");
        } catch (InvalidOrderStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return buildOrdersRedirect(statusFilter, sort);
    }

    /**
     * Menulis berkas nota {@code .txt} apabila belum ada, lalu membacanya kembali dan menampilkannya di UI.
     *
     * @param id      ID pesanan
     * @param session sesi HTTP pengguna aktif
     * @param model   model tampilan Thymeleaf
     * @return nama template {@code receipt}
     */
    @GetMapping("/orders/{id}/receipt")
    public String viewReceipt(@PathVariable("id") Long id, HttpSession session, Model model) {
        LaundryOrder order = orderService.getOrderById(id);
        String receiptContent = receiptFileService.getOrCreateReceiptTxt(order);

        model.addAttribute("order", order);
        model.addAttribute("receiptContent", receiptContent);
        model.addAttribute("receiptFileName", order.getOrderCode() + ".txt");
        model.addAttribute("currentUser", session.getAttribute(AuthInterceptor.SESSION_USER_KEY));
        model.addAttribute("activePage", "orders");
        return "receipt";
    }

    /**
     * Mengekspor daftar pesanan (keseluruhan atau sesuai filter status) ke berkas CSV
     * dan mengirimkannya sebagai unduhan UTF-8.
     *
     * @param status filter status opsional
     * @param sort   kunci pengurutan opsional
     * @return respons unduhan berkas {@code rekap-orders.csv}
     */
    @GetMapping("/orders/export-csv")
    public ResponseEntity<Resource> exportCsv(@RequestParam(value = "status", required = false) String status,
                                              @RequestParam(value = "sort", required = false) String sort) {
        List<LaundryOrder> orders = orderService.getOrders(status, sort);
        Path csvPath = receiptFileService.exportOrdersCsv(orders);
        Resource resource = new FileSystemResource(csvPath);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"rekap-orders.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(resource);
    }

    private String buildOrdersRedirect(String statusFilter, String sort) {
        StringBuilder url = new StringBuilder("redirect:/orders");
        boolean hasQuery = false;
        if (statusFilter != null && !statusFilter.isBlank()) {
            url.append("?status=").append(statusFilter);
            hasQuery = true;
        }
        if (sort != null && !sort.isBlank()) {
            url.append(hasQuery ? "&" : "?").append("sort=").append(sort);
        }
        return url.toString();
    }
}
