package com.laundrypos.service;

import com.laundrypos.exception.InvalidOrderStateException;
import com.laundrypos.exception.ResourceNotFoundException;
import com.laundrypos.model.KiloanService;
import com.laundrypos.model.LaundryOrder;
import com.laundrypos.model.SatuanService;
import com.laundrypos.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private LaundryCatalogService catalogService;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, catalogService);
    }

    @Test
    @DisplayName("Membuat pesanan KILOAN reguler menghitung harga polimorfik dan kode unik")
    void createOrder_kiloanRegularSuccess() {
        KiloanService kiloan = new KiloanService(1L, "Cuci Komplit Reguler", new BigDecimal("7000.00"), 48, true);
        when(catalogService.getServiceById(1L)).thenReturn(kiloan);
        when(orderRepository.countOrdersCreatedOn(any(LocalDate.class))).thenReturn(2L);
        when(orderRepository.findByOrderCodeWithDetails(anyString())).thenReturn(Optional.empty());
        when(orderRepository.save(any(LaundryOrder.class))).thenAnswer(inv -> {
            LaundryOrder o = inv.getArgument(0);
            o.setId(10L);
            return o;
        });

        LaundryOrder result = orderService.createOrder("Budi Santoso", 1L, 3.0, false, 2L);

        assertEquals(10L, result.getId());
        assertEquals(new BigDecimal("21000.00"), result.getTotalPrice());
        assertEquals(LaundryOrder.STATUS_DITERIMA, result.getStatus());
        assertTrue(result.getOrderCode().startsWith("LDR-"));
        assertTrue(result.getOrderCode().endsWith("-0003"));
        assertEquals(48, Duration.between(result.getCreatedAt(), result.getEstimatedDoneAt()).toHours());
        verify(orderRepository).save(any(LaundryOrder.class));
    }

    @Test
    @DisplayName("Membuat pesanan SATUAN express memangkas estimasi jam menjadi setengah dan +50% biaya")
    void createOrder_satuanExpressHalvesEstimate() {
        SatuanService satuan = new SatuanService(3L, "Cuci Bed Cover", new BigDecimal("25000.00"), 48, true);
        when(catalogService.getServiceById(3L)).thenReturn(satuan);
        when(orderRepository.countOrdersCreatedOn(any(LocalDate.class))).thenReturn(0L);
        when(orderRepository.findByOrderCodeWithDetails(anyString())).thenReturn(Optional.empty());
        when(orderRepository.save(any(LaundryOrder.class))).thenAnswer(inv -> inv.getArgument(0));

        LaundryOrder result = orderService.createOrder("Siti Aminah", 3L, 1.0, true, 2L);

        assertEquals(new BigDecimal("40500.00"), result.getTotalPrice());
        assertEquals(24, Duration.between(result.getCreatedAt(), result.getEstimatedDoneAt()).toHours());
    }

    @Test
    @DisplayName("Membuat pesanan dengan layanan nonaktif melempar InvalidOrderStateException")
    void createOrder_inactiveServiceRejected() {
        KiloanService inactive = new KiloanService(9L, "Paket Lama", new BigDecimal("5000.00"), 24, false);
        when(catalogService.getServiceById(9L)).thenReturn(inactive);

        assertThrows(InvalidOrderStateException.class,
                () -> orderService.createOrder("Andi", 9L, 2.0, false, 2L));
    }

    @Test
    @DisplayName("Transisi status valid DITERIMA -> DICUCI berhasil diperbarui")
    void updateOrderStatus_diterimaToDicuci() {
        LaundryOrder order = buildOrder(1L, "LDR-1", LaundryOrder.STATUS_DITERIMA,
                new BigDecimal("10000.00"), LocalDateTime.now().plusHours(12));
        when(orderRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(order));

        LaundryOrder updated = orderService.updateOrderStatus(1L, LaundryOrder.STATUS_DICUCI);

        assertEquals(LaundryOrder.STATUS_DICUCI, updated.getStatus());
        verify(orderRepository).updateStatus(1L, LaundryOrder.STATUS_DICUCI);
    }

    @Test
    @DisplayName("Transisi status valid DICUCI -> SELESAI berhasil diperbarui")
    void updateOrderStatus_dicuciToSelesai() {
        LaundryOrder order = buildOrder(2L, "LDR-2", LaundryOrder.STATUS_DICUCI,
                new BigDecimal("15000.00"), LocalDateTime.now().plusHours(8));
        when(orderRepository.findByIdWithDetails(2L)).thenReturn(Optional.of(order));

        LaundryOrder updated = orderService.updateOrderStatus(2L, LaundryOrder.STATUS_SELESAI);

        assertEquals(LaundryOrder.STATUS_SELESAI, updated.getStatus());
        verify(orderRepository).updateStatus(2L, LaundryOrder.STATUS_SELESAI);
    }

    @Test
    @DisplayName("Transisi status melompat DITERIMA -> SELESAI ditolak")
    void updateOrderStatus_skipTransitionRejected() {
        LaundryOrder order = buildOrder(3L, "LDR-3", LaundryOrder.STATUS_DITERIMA,
                new BigDecimal("12000.00"), LocalDateTime.now().plusHours(24));
        when(orderRepository.findByIdWithDetails(3L)).thenReturn(Optional.of(order));

        assertThrows(InvalidOrderStateException.class,
                () -> orderService.updateOrderStatus(3L, LaundryOrder.STATUS_SELESAI));
    }

    @Test
    @DisplayName("Mengubah status pesanan yang sudah SELESAI atau status tidak dikenal ditolak")
    void updateOrderStatus_completedOrUnknownRejected() {
        LaundryOrder done = buildOrder(4L, "LDR-4", LaundryOrder.STATUS_SELESAI,
                new BigDecimal("20000.00"), LocalDateTime.now().minusHours(2));
        when(orderRepository.findByIdWithDetails(4L)).thenReturn(Optional.of(done));

        assertThrows(InvalidOrderStateException.class,
                () -> orderService.updateOrderStatus(4L, LaundryOrder.STATUS_DICUCI));
        assertThrows(InvalidOrderStateException.class,
                () -> orderService.updateOrderStatus(4L, "BATAL"));
    }

    @Test
    @DisplayName("getOrderById melempar ResourceNotFoundException jika ID tidak ada")
    void getOrderById_notFoundThrows() {
        when(orderRepository.findByIdWithDetails(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrderById(999L));
    }

    @Test
    @DisplayName("Manual Merge Sort mengurutkan estimasi selesai secara menaik tanpa memodifikasi array asli")
    void sortOrdersByEstimate_sortsAscendingWithoutMutatingInput() {
        LocalDateTime base = LocalDateTime.of(2026, 12, 27, 10, 0);
        LaundryOrder o1 = buildOrder(1L, "LDR-1", "DITERIMA", new BigDecimal("10000.00"), base.plusHours(48));
        LaundryOrder o2 = buildOrder(2L, "LDR-2", "DITERIMA", new BigDecimal("25000.00"), base.plusHours(6));
        LaundryOrder o3 = buildOrder(3L, "LDR-3", "DICUCI", new BigDecimal("15000.00"), base.plusHours(24));
        LaundryOrder[] original = {o1, o2, o3};

        LaundryOrder[] sorted = orderService.sortOrdersByEstimate(original);

        assertNotSame(original, sorted);
        assertEquals("LDR-2", sorted[0].getOrderCode());
        assertEquals("LDR-3", sorted[1].getOrderCode());
        assertEquals("LDR-1", sorted[2].getOrderCode());
        // Array asli tetap tidak berubah
        assertEquals("LDR-1", original[0].getOrderCode());
    }

    @Test
    @DisplayName("Manual Merge Sort mengurutkan total biaya secara menurun dan menangani array kosong/null")
    void sortOrdersByTotalPrice_sortsDescendingAndHandlesEdgeCases() {
        LocalDateTime base = LocalDateTime.of(2026, 12, 27, 10, 0);
        LaundryOrder o1 = buildOrder(1L, "LDR-LOW", "DITERIMA", new BigDecimal("7000.00"), base);
        LaundryOrder o2 = buildOrder(2L, "LDR-HIGH", "DITERIMA", new BigDecimal("40500.00"), base);
        LaundryOrder o3 = buildOrder(3L, "LDR-MID", "DITERIMA", new BigDecimal("21000.00"), base);
        LaundryOrder[] original = {o1, o2, o3};

        LaundryOrder[] sorted = orderService.sortOrdersByTotalPrice(original);

        assertEquals("LDR-HIGH", sorted[0].getOrderCode());
        assertEquals("LDR-MID", sorted[1].getOrderCode());
        assertEquals("LDR-LOW", sorted[2].getOrderCode());
        assertEquals(0, orderService.sortOrdersByTotalPrice(new LaundryOrder[0]).length);
        assertEquals(0, orderService.sortOrdersByEstimate(null).length);
    }

    private LaundryOrder buildOrder(Long id,
                                    String code,
                                    String status,
                                    BigDecimal totalPrice,
                                    LocalDateTime estimate) {
        LaundryOrder order = new LaundryOrder();
        order.setId(id);
        order.setOrderCode(code);
        order.setStatus(status);
        order.setTotalPrice(totalPrice);
        order.setEstimatedDoneAt(estimate);
        return order;
    }
}
