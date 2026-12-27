package com.laundrypos.service;

import com.laundrypos.exception.FileStorageException;
import com.laundrypos.model.LaundryOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Layanan baca/tulis berkas lokal berbasis {@code java.nio.file} untuk nota pesanan ({@code .txt})
 * dan ekspor rekapitulasi pesanan ({@code .csv}).
 */
@Service
public class ReceiptFileService {

    private static final String CSV_FILENAME = "rekap-orders.csv";
    private static final Pattern SAFE_ORDER_CODE = Pattern.compile("^[A-Za-z0-9_-]{3,40}$");
    private static final Logger log = LoggerFactory.getLogger(ReceiptFileService.class);

    private final Path receiptsDir;
    private final Path reportsDir;

    /**
     * Konstruktor Spring Boot yang membaca lokasi direktori dari {@code application.properties}.
     *
     * @param receiptsDirPath jalur direktori penyimpanan nota {@code .txt}
     * @param reportsDirPath  jalur direktori penyimpanan laporan {@code .csv}
     */
    @Autowired
    public ReceiptFileService(
            @Value("${laundry.storage.receipts-dir:./storage/receipts}") String receiptsDirPath,
            @Value("${laundry.storage.reports-dir:./storage/reports}") String reportsDirPath) {
        this(Paths.get(receiptsDirPath), Paths.get(reportsDirPath));
    }

    /**
     * Konstruktor berbasis {@link Path} untuk memudahkan pengujian unit dengan {@code @TempDir}.
     *
     * @param receiptsDir direktori penyimpanan nota {@code .txt}
     * @param reportsDir  direktori penyimpanan laporan {@code .csv}
     */
    public ReceiptFileService(Path receiptsDir, Path reportsDir) {
        this.receiptsDir = receiptsDir.toAbsolutePath().normalize();
        this.reportsDir = reportsDir.toAbsolutePath().normalize();
    }

    /**
     * Menulis nota pesanan dalam format teks ke berkas {@code <orderCode>.txt}.
     *
     * @param order objek pesanan yang akan dicetak ke berkas
     * @return lokasi {@link Path} berkas nota yang ditulis
     * @throws FileStorageException jika kode pesanan tidak aman atau penulisan berkas gagal
     */
    public Path writeReceiptTxt(LaundryOrder order) {
        if (order == null) {
            throw new FileStorageException("Objek pesanan tidak boleh null saat membuat nota.");
        }
        Path targetFile = resolveSafeReceiptPath(order.getOrderCode());
        try {
            Files.createDirectories(receiptsDir);
            Files.writeString(targetFile, order.toFileFormat(), StandardCharsets.UTF_8);
            log.info("Nota pesanan ditulis ke berkas: {}", targetFile);
            return targetFile;
        } catch (IOException ex) {
            throw new FileStorageException("Gagal menulis nota untuk pesanan " + order.getOrderCode(), ex);
        }
    }

    /**
     * Membaca isi berkas nota {@code <orderCode>.txt} dari direktori penyimpanan lokal.
     *
     * @param orderCode kode unik pesanan
     * @return isi teks nota pesanan
     * @throws FileStorageException jika kode pesanan tidak valid, berkas tidak ditemukan, atau gagal dibaca
     */
    public String readReceiptTxt(String orderCode) {
        Path targetFile = resolveSafeReceiptPath(orderCode);
        if (!Files.exists(targetFile)) {
            throw new FileStorageException("Berkas nota tidak ditemukan untuk kode pesanan: " + orderCode);
        }
        try {
            return Files.readString(targetFile, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new FileStorageException("Gagal membaca nota untuk pesanan " + orderCode, ex);
        }
    }

    /**
     * Menulis berkas nota apabila belum tersedia, lalu membaca kembali isinya untuk ditampilkan di UI.
     *
     * @param order objek pesanan yang akan ditampilkan notanya
     * @return isi teks nota pesanan hasil pembacaan dari berkas {@code .txt}
     * @throws FileStorageException jika operasi baca/tulis berkas gagal
     */
    public String getOrCreateReceiptTxt(LaundryOrder order) {
        if (order == null) {
            throw new FileStorageException("Objek pesanan tidak boleh null.");
        }
        Path targetFile = resolveSafeReceiptPath(order.getOrderCode());
        if (!Files.exists(targetFile)) {
            writeReceiptTxt(order);
        }
        return readReceiptTxt(order.getOrderCode());
    }

    /**
     * Mengekspor daftar pesanan ke berkas {@code rekap-orders.csv} menggunakan encoding UTF-8.
     *
     * @param orders daftar pesanan yang akan diekspor
     * @return lokasi {@link Path} berkas CSV yang dihasilkan
     * @throws FileStorageException jika penulisan berkas CSV gagal
     */
    public Path exportOrdersCsv(List<LaundryOrder> orders) {
        try {
            Files.createDirectories(reportsDir);
            Path csvFile = reportsDir.resolve(CSV_FILENAME).normalize();
            if (!csvFile.startsWith(reportsDir)) {
                throw new FileStorageException("Jalur berkas laporan CSV tidak valid.");
            }

            StringBuilder sb = new StringBuilder();
            sb.append(LaundryOrder.CSV_HEADER).append(System.lineSeparator());
            if (orders != null) {
                for (LaundryOrder order : orders) {
                    sb.append(order.toCsvRow()).append(System.lineSeparator());
                }
            }

            Files.writeString(csvFile, sb.toString(), StandardCharsets.UTF_8);
            log.info("Rekap {} pesanan berhasil diekspor ke: {}", orders != null ? orders.size() : 0, csvFile);
            return csvFile;
        } catch (IOException ex) {
            throw new FileStorageException("Gagal mengekspor rekap pesanan ke CSV.", ex);
        }
    }

    private Path resolveSafeReceiptPath(String orderCode) {
        if (orderCode == null || !SAFE_ORDER_CODE.matcher(orderCode).matches()) {
            throw new FileStorageException("Kode pesanan tidak valid untuk nama berkas: " + orderCode);
        }
        Path resolved = receiptsDir.resolve(orderCode + ".txt").normalize();
        if (!resolved.startsWith(receiptsDir)) {
            throw new FileStorageException("Terdeteksi jalur berkas tidak aman untuk kode pesanan: " + orderCode);
        }
        return resolved;
    }
}
