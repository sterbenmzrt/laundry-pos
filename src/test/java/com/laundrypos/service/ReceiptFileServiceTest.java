package com.laundrypos.service;

import com.laundrypos.exception.FileStorageException;
import com.laundrypos.model.LaundryOrder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReceiptFileServiceTest {

    @TempDir
    Path tempDir;

    private ReceiptFileService receiptFileService;

    @BeforeEach
    void setUp() {
        receiptFileService = new ReceiptFileService(tempDir.resolve("receipts"), tempDir.resolve("reports"));
    }

    @Test
    @DisplayName("writeReceiptTxt membuat berkas .txt dan berisi detail pesanan")
    void writeReceiptTxt_createsFileWithOrderDetails() throws IOException {
        LaundryOrder order = sampleOrder("LDR-20261227-0001", "Budi Santoso", "24500.00");

        Path savedPath = receiptFileService.writeReceiptTxt(order);

        assertTrue(Files.exists(savedPath));
        String content = Files.readString(savedPath, StandardCharsets.UTF_8);
        assertTrue(content.contains("MINI LAUNDRY POS"));
        assertTrue(content.contains("LDR-20261227-0001"));
        assertTrue(content.contains("Budi Santoso"));
    }

    @Test
    @DisplayName("readReceiptTxt membaca kembali isi nota yang sebelumnya ditulis")
    void readReceiptTxt_returnsExactWrittenContent() {
        LaundryOrder order = sampleOrder("LDR-20261227-0002", "Siti Aminah", "40500.00");
        receiptFileService.writeReceiptTxt(order);

        String content = receiptFileService.readReceiptTxt("LDR-20261227-0002");

        assertTrue(content.contains("Siti Aminah"));
        assertTrue(content.contains("LDR-20261227-0002"));
    }

    @Test
    @DisplayName("getOrCreateReceiptTxt membuat berkas jika belum ada lalu membaca ulang isinya")
    void getOrCreateReceiptTxt_createsAndReads() throws IOException {
        LaundryOrder order = sampleOrder("LDR-20261227-0003", "Andi Wijaya", "10000.00");

        String firstRead = receiptFileService.getOrCreateReceiptTxt(order);
        Path expectedFile = tempDir.resolve("receipts").resolve("LDR-20261227-0003.txt");
        assertTrue(Files.exists(expectedFile));

        // Memastikan pemanggilan kedua membaca berkas yang sudah ada
        Files.writeString(expectedFile, "CUSTOM_RECEIPT_CONTENT", StandardCharsets.UTF_8);
        String secondRead = receiptFileService.getOrCreateReceiptTxt(order);

        assertTrue(firstRead.contains("Andi Wijaya"));
        assertEquals("CUSTOM_RECEIPT_CONTENT", secondRead);
    }

    @Test
    @DisplayName("readReceiptTxt melempar FileStorageException jika berkas tidak ditemukan")
    void readReceiptTxt_missingFileThrows() {
        assertThrows(FileStorageException.class,
                () -> receiptFileService.readReceiptTxt("LDR-99999999-9999"));
    }

    @Test
    @DisplayName("Path traversal pada kode pesanan ditolak dengan FileStorageException")
    void receiptPathTraversal_rejected() {
        assertThrows(FileStorageException.class,
                () -> receiptFileService.readReceiptTxt("../../etc/passwd"));
        assertThrows(FileStorageException.class,
                () -> receiptFileService.writeReceiptTxt(sampleOrder("../evil", "Attacker", "0.00")));
    }

    @Test
    @DisplayName("exportOrdersCsv menulis header dan seluruh baris pesanan dalam format CSV")
    void exportOrdersCsv_writesHeaderAndRows() throws IOException {
        LaundryOrder order1 = sampleOrder("LDR-20261227-0010", "Budi, Santoso", "24500.00");
        LaundryOrder order2 = sampleOrder("LDR-20261227-0011", "Rina Putri", "40500.00");

        Path csvPath = receiptFileService.exportOrdersCsv(List.of(order1, order2));

        assertTrue(Files.exists(csvPath));
        List<String> lines = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
        assertEquals(3, lines.size());
        assertEquals(LaundryOrder.CSV_HEADER, lines.get(0));
        assertTrue(lines.get(1).contains("\"Budi, Santoso\""));
        assertTrue(lines.get(2).contains("LDR-20261227-0011"));
    }

    private LaundryOrder sampleOrder(String code, String customerName, String totalPrice) {
        LaundryOrder order = new LaundryOrder();
        order.setOrderCode(code);
        order.setCustomerName(customerName);
        order.setServiceName("Cuci Komplit Reguler");
        order.setServiceCategory("KILOAN");
        order.setCashierName("Kasir Utama");
        order.setQuantity(new BigDecimal("3.50"));
        order.setExpress(false);
        order.setTotalPrice(new BigDecimal(totalPrice));
        order.setStatus(LaundryOrder.STATUS_DITERIMA);
        order.setCreatedAt(LocalDateTime.of(2026, 12, 27, 9, 0));
        order.setEstimatedDoneAt(LocalDateTime.of(2026, 12, 29, 9, 0));
        return order;
    }
}
