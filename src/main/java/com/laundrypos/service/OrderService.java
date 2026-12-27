package com.laundrypos.service;

import com.laundrypos.exception.InvalidOrderStateException;
import com.laundrypos.exception.ResourceNotFoundException;
import com.laundrypos.model.LaundryOrder;
import com.laundrypos.model.LaundryService;
import com.laundrypos.model.RevenueReport;
import com.laundrypos.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Layanan logika bisnis utama untuk pemesanan laundry, validasi transisi status,
 * pelaporan pendapatan, dan pengurutan antrean berbasis array native Java.
 *
 * <p>Pengurutan antrean pada {@link #sortOrdersByEstimate(LaundryOrder[])} dan
 * {@link #sortOrdersByTotalPrice(LaundryOrder[])} diimplementasikan menggunakan algoritma
 * <strong>Merge Sort manual</strong> tanpa memanfaatkan {@code Arrays.sort} maupun
 * {@code Collections.sort} guna memenuhi kompetensi struktur data BNSP.</p>
 */
@Service
public class OrderService {

    /** Opsi pengurutan berdasarkan estimasi selesai terdekat (menaik). */
    public static final String SORT_ESTIMATE = "estimate";

    /** Opsi pengurutan berdasarkan total biaya tertinggi (menurun). */
    public static final String SORT_PRICE = "price";

    private static final DateTimeFormatter ORDER_CODE_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final Set<String> VALID_STATUSES = Set.of(
            LaundryOrder.STATUS_DITERIMA,
            LaundryOrder.STATUS_DICUCI,
            LaundryOrder.STATUS_SELESAI
    );
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final LaundryCatalogService catalogService;

    /**
     * Membuat instance layanan pesanan laundry.
     *
     * @param orderRepository repositori tabel {@code orders}
     * @param catalogService  layanan katalog master layanan
     */
    public OrderService(OrderRepository orderRepository, LaundryCatalogService catalogService) {
        this.orderRepository = orderRepository;
        this.catalogService = catalogService;
    }

    /**
     * Membuat pesanan laundry baru menggunakan perhitungan harga polimorfik
     * dari subclass {@link LaundryService}.
     *
     * @param customerName nama pelanggan
     * @param serviceId    ID layanan yang dipilih
     * @param quantity     berat (kg) atau jumlah item (pcs)
     * @param isExpress    {@code true} apabila menggunakan opsi express (+50% biaya, durasi setengah)
     * @param userId       ID pengguna (kasir/admin) yang mencatat pesanan
     * @return objek pesanan yang berhasil disimpan
     * @throws ResourceNotFoundException  jika layanan tidak ditemukan
     * @throws InvalidOrderStateException jika layanan sedang nonaktif
     * @throws IllegalArgumentException   jika nama pelanggan kosong atau kuantitas tidak valid
     */
    public LaundryOrder createOrder(String customerName,
                                    Long serviceId,
                                    double quantity,
                                    boolean isExpress,
                                    Long userId) {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        if (userId == null) {
            throw new IllegalArgumentException("Pengguna pencatat pesanan tidak valid.");
        }

        LaundryService selectedService = catalogService.getServiceById(serviceId);
        if (!selectedService.isActive()) {
            throw new InvalidOrderStateException("Layanan '" + selectedService.getName() + "' sedang nonaktif.");
        }

        // Polimorfisme + method overloading pada interface Billable
        BigDecimal totalPrice = selectedService.calculateTotal(quantity, isExpress);

        LocalDateTime now = LocalDateTime.now();
        int effectiveHours = selectedService.calculateEstimatedHours(isExpress);
        LocalDateTime estimatedDoneAt = now.plusHours(effectiveHours);

        long sequenceNumber = orderRepository.countOrdersCreatedOn(now.toLocalDate()) + 1;
        String orderCode = generateUniqueOrderCode(now.toLocalDate(), sequenceNumber);

        LaundryOrder order = new LaundryOrder();
        order.setOrderCode(orderCode);
        order.setCustomerName(customerName.trim());
        order.setServiceId(selectedService.getId());
        order.setServiceName(selectedService.getName());
        order.setServiceCategory(selectedService.getCategory());
        order.setUserId(userId);
        order.setQuantity(BigDecimal.valueOf(quantity).setScale(2, RoundingMode.HALF_UP));
        order.setExpress(isExpress);
        order.setTotalPrice(totalPrice);
        order.setStatus(LaundryOrder.STATUS_DITERIMA);
        order.setCreatedAt(now);
        order.setEstimatedDoneAt(estimatedDoneAt);

        LaundryOrder saved = orderRepository.save(order);
        log.info("Pesanan baru dibuat: kode={}, layanan='{}', total={}, express={}",
                saved.getOrderCode(), saved.getServiceName(), saved.getTotalPrice(), saved.isExpress());
        return saved;
    }

    /**
     * Memperbarui status pesanan dengan validasi alur ketat:
     * {@code DITERIMA -> DICUCI -> SELESAI}.
     *
     * @param orderId      ID pesanan yang akan diperbarui
     * @param targetStatus status tujuan
     * @return objek pesanan setelah status diperbarui
     * @throws ResourceNotFoundException  jika pesanan tidak ditemukan
     * @throws InvalidOrderStateException jika transisi status melompati atau mundur dari alur valid
     */
    public LaundryOrder updateOrderStatus(Long orderId, String targetStatus) {
        LaundryOrder existing = getOrderById(orderId);
        String currentStatus = existing.getStatus();
        String expectedNext = existing.getNextStatus();

        if (targetStatus == null || !VALID_STATUSES.contains(targetStatus)) {
            throw new InvalidOrderStateException("Status tujuan tidak valid: " + targetStatus);
        }
        if (expectedNext == null) {
            throw new InvalidOrderStateException(
                    "Pesanan " + existing.getOrderCode() + " sudah berstatus SELESAI dan tidak dapat diubah lagi.");
        }
        if (!expectedNext.equals(targetStatus)) {
            throw new InvalidOrderStateException(
                    "Transisi status tidak valid dari " + currentStatus + " ke " + targetStatus
                            + ". Status berikutnya yang valid adalah " + expectedNext + ".");
        }

        orderRepository.updateStatus(orderId, targetStatus);
        existing.setStatus(targetStatus);
        log.info("Status pesanan {} diperbarui dari {} ke {}", existing.getOrderCode(), currentStatus, targetStatus);
        return existing;
    }

    /**
     * Mengambil daftar pesanan dengan filter status opsional dan pengurutan array manual.
     *
     * @param statusFilter filter status ({@code DITERIMA}, {@code DICUCI}, {@code SELESAI}, atau kosong untuk semua)
     * @param sortBy       kunci pengurutan ({@code estimate}, {@code price}, atau kosong untuk default terbaru)
     * @return daftar pesanan sesuai filter dan urutan yang diminta
     */
    public List<LaundryOrder> getOrders(String statusFilter, String sortBy) {
        List<LaundryOrder> fetched;
        if (statusFilter != null && VALID_STATUSES.contains(statusFilter.toUpperCase())) {
            fetched = orderRepository.findByStatusWithDetails(statusFilter.toUpperCase());
        } else {
            fetched = orderRepository.findAllWithDetails();
        }

        if (SORT_ESTIMATE.equalsIgnoreCase(sortBy)) {
            LaundryOrder[] array = fetched.toArray(new LaundryOrder[0]);
            return Arrays.asList(sortOrdersByEstimate(array));
        }
        if (SORT_PRICE.equalsIgnoreCase(sortBy)) {
            LaundryOrder[] array = fetched.toArray(new LaundryOrder[0]);
            return Arrays.asList(sortOrdersByTotalPrice(array));
        }
        return fetched;
    }

    /**
     * Mengambil satu pesanan berdasarkan ID.
     *
     * @param id ID pesanan
     * @return objek pesanan
     * @throws ResourceNotFoundException jika pesanan tidak ditemukan
     */
    public LaundryOrder getOrderById(Long id) {
        return orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pesanan dengan ID " + id + " tidak ditemukan."));
    }

    /**
     * Mengambil ringkasan jumlah pesanan untuk tiap status.
     *
     * @return peta jumlah pesanan per status
     */
    public Map<String, Long> getOrderStatusCounts() {
        return orderRepository.countByStatus();
    }

    /**
     * Mengambil ringkasan pendapatan per kategori layanan khusus pesanan {@code SELESAI}.
     *
     * @return daftar laporan pendapatan per kategori
     */
    public List<RevenueReport> getRevenueReport() {
        return orderRepository.findRevenueSummaryByCategory();
    }

    /**
     * Mengurutkan array pesanan secara manual menggunakan <strong>Merge Sort</strong>
     * berdasarkan {@code estimatedDoneAt} menaik (paling mendesak berada di urutan pertama).
     * Array asli tidak dimodifikasi.
     *
     * @param orders array native pesanan yang akan diurutkan
     * @return array baru {@link LaundryOrder} yang telah terurut berdasarkan estimasi selesai
     */
    public LaundryOrder[] sortOrdersByEstimate(LaundryOrder[] orders) {
        if (orders == null) {
            return new LaundryOrder[0];
        }
        LaundryOrder[] copy = copyArray(orders);
        if (copy.length <= 1) {
            return copy;
        }
        LaundryOrder[] buffer = new LaundryOrder[copy.length];
        mergeSort(copy, buffer, 0, copy.length - 1, true);
        return copy;
    }

    /**
     * Mengurutkan array pesanan secara manual menggunakan <strong>Merge Sort</strong>
     * berdasarkan {@code totalPrice} menurun (nilai transaksi tertinggi berada di urutan pertama).
     * Array asli tidak dimodifikasi.
     *
     * @param orders array native pesanan yang akan diurutkan
     * @return array baru {@link LaundryOrder} yang telah terurut berdasarkan total biaya
     */
    public LaundryOrder[] sortOrdersByTotalPrice(LaundryOrder[] orders) {
        if (orders == null) {
            return new LaundryOrder[0];
        }
        LaundryOrder[] copy = copyArray(orders);
        if (copy.length <= 1) {
            return copy;
        }
        LaundryOrder[] buffer = new LaundryOrder[copy.length];
        mergeSort(copy, buffer, 0, copy.length - 1, false);
        return copy;
    }

    private LaundryOrder[] copyArray(LaundryOrder[] source) {
        LaundryOrder[] target = new LaundryOrder[source.length];
        for (int i = 0; i < source.length; i++) {
            target[i] = source[i];
        }
        return target;
    }

    private void mergeSort(LaundryOrder[] arr, LaundryOrder[] buffer, int left, int right, boolean byEstimate) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(arr, buffer, left, mid, byEstimate);
        mergeSort(arr, buffer, mid + 1, right, byEstimate);
        merge(arr, buffer, left, mid, right, byEstimate);
    }

    private void merge(LaundryOrder[] arr, LaundryOrder[] buffer, int left, int mid, int right, boolean byEstimate) {
        for (int i = left; i <= right; i++) {
            buffer[i] = arr[i];
        }

        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            int comparison = byEstimate
                    ? compareByEstimateAsc(buffer[i], buffer[j])
                    : compareByTotalPriceDesc(buffer[i], buffer[j]);

            if (comparison <= 0) {
                arr[k++] = buffer[i++];
            } else {
                arr[k++] = buffer[j++];
            }
        }

        while (i <= mid) {
            arr[k++] = buffer[i++];
        }
        while (j <= right) {
            arr[k++] = buffer[j++];
        }
    }

    private int compareByEstimateAsc(LaundryOrder a, LaundryOrder b) {
        LocalDateTime timeA = a != null ? a.getEstimatedDoneAt() : null;
        LocalDateTime timeB = b != null ? b.getEstimatedDoneAt() : null;
        if (timeA == null && timeB == null) {
            return 0;
        }
        if (timeA == null) {
            return 1;
        }
        if (timeB == null) {
            return -1;
        }
        return timeA.compareTo(timeB);
    }

    private int compareByTotalPriceDesc(LaundryOrder a, LaundryOrder b) {
        BigDecimal priceA = a != null ? a.getTotalPrice() : null;
        BigDecimal priceB = b != null ? b.getTotalPrice() : null;
        if (priceA == null && priceB == null) {
            return 0;
        }
        if (priceA == null) {
            return 1;
        }
        if (priceB == null) {
            return -1;
        }
        return priceB.compareTo(priceA);
    }

    private String generateUniqueOrderCode(LocalDate date, long initialSequence) {
        String datePart = date.format(ORDER_CODE_DATE);
        long seq = initialSequence;
        while (true) {
            String candidate = String.format("LDR-%s-%04d", datePart, seq);
            if (orderRepository.findByOrderCodeWithDetails(candidate).isEmpty()) {
                return candidate;
            }
            seq++;
        }
    }
}
