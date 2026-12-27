package com.laundrypos.service;

import com.laundrypos.exception.ResourceNotFoundException;
import com.laundrypos.model.KiloanService;
import com.laundrypos.model.LaundryService;
import com.laundrypos.model.SatuanService;
import com.laundrypos.repository.ServiceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Layanan pengelolaan katalog master layanan laundry (CRUD dan factory method OOP).
 */
@Service
public class LaundryCatalogService {

    private static final Logger log = LoggerFactory.getLogger(LaundryCatalogService.class);

    private final ServiceRepository serviceRepository;

    /**
     * Membuat instance layanan katalog laundry.
     *
     * @param serviceRepository repositori tabel {@code services}
     */
    public LaundryCatalogService(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    /**
     * Metode pabrik (<em>factory method</em>) untuk membentuk instance konkret
     * {@link KiloanService} atau {@link SatuanService} berdasarkan kategori.
     *
     * @param id             pengenal layanan (boleh {@code null} untuk layanan baru)
     * @param name           nama paket layanan
     * @param category       kategori layanan ({@code KILOAN} atau {@code SATUAN})
     * @param basePrice      harga dasar layanan
     * @param estimatedHours estimasi durasi pengerjaan reguler dalam jam
     * @param active         status aktif layanan
     * @return instance konkret {@link LaundryService}
     * @throws IllegalArgumentException jika kategori tidak valid atau data dasar kosong
     */
    public LaundryService createServiceInstance(Long id,
                                                String name,
                                                String category,
                                                BigDecimal basePrice,
                                                int estimatedHours,
                                                boolean active) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nama layanan wajib diisi.");
        }
        if (basePrice == null || basePrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Harga dasar harus lebih dari 0.");
        }
        if (estimatedHours < 1) {
            throw new IllegalArgumentException("Estimasi jam pengerjaan minimal 1 jam.");
        }
        if (KiloanService.CATEGORY_NAME.equalsIgnoreCase(category)) {
            return new KiloanService(id, name.trim(), basePrice, estimatedHours, active);
        }
        if (SatuanService.CATEGORY_NAME.equalsIgnoreCase(category)) {
            return new SatuanService(id, name.trim(), basePrice, estimatedHours, active);
        }
        throw new IllegalArgumentException("Kategori layanan harus KILOAN atau SATUAN.");
    }

    /**
     * Mengambil seluruh layanan laundry yang terdaftar.
     *
     * @return daftar seluruh layanan
     */
    public List<LaundryService> getAllServices() {
        return serviceRepository.findAll();
    }

    /**
     * Mengambil seluruh layanan laundry yang aktif untuk dipilih saat pembuatan pesanan.
     *
     * @return daftar layanan aktif
     */
    public List<LaundryService> getActiveServices() {
        return serviceRepository.findAllActive();
    }

    /**
     * Mencari layanan laundry berdasarkan ID.
     *
     * @param id pengenal unik layanan
     * @return layanan yang ditemukan
     * @throws ResourceNotFoundException jika layanan tidak ditemukan
     */
    public LaundryService getServiceById(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Layanan dengan ID " + id + " tidak ditemukan."));
    }

    /**
     * Menambahkan layanan laundry baru ke basis data.
     *
     * @param name           nama paket layanan
     * @param category       kategori layanan ({@code KILOAN} atau {@code SATUAN})
     * @param basePrice      harga dasar layanan
     * @param estimatedHours estimasi durasi pengerjaan reguler dalam jam
     * @param active         status aktif layanan
     * @return objek layanan yang berhasil disimpan
     */
    public LaundryService createService(String name,
                                        String category,
                                        BigDecimal basePrice,
                                        int estimatedHours,
                                        boolean active) {
        LaundryService service = createServiceInstance(null, name, category, basePrice, estimatedHours, active);
        LaundryService saved = serviceRepository.save(service);
        log.info("Layanan baru ditambahkan: id={}, nama='{}', kategori={}", saved.getId(), saved.getName(), saved.getCategory());
        return saved;
    }

    /**
     * Memperbarui data layanan laundry yang sudah ada.
     *
     * @param id             pengenal unik layanan yang akan diubah
     * @param name           nama layanan baru
     * @param category       kategori layanan baru
     * @param basePrice      harga dasar baru
     * @param estimatedHours estimasi jam baru
     * @param active         status aktif baru
     * @return objek layanan setelah diperbarui
     * @throws ResourceNotFoundException jika layanan dengan ID tersebut tidak ada
     */
    public LaundryService updateService(Long id,
                                        String name,
                                        String category,
                                        BigDecimal basePrice,
                                        int estimatedHours,
                                        boolean active) {
        getServiceById(id);
        LaundryService updated = createServiceInstance(id, name, category, basePrice, estimatedHours, active);
        serviceRepository.update(updated);
        log.info("Layanan diperbarui: id={}, nama='{}', aktif={}", updated.getId(), updated.getName(), updated.isActive());
        return updated;
    }

    /**
     * Mengubah status aktif/nonaktif suatu layanan.
     *
     * @param id     ID layanan
     * @param active {@code true} untuk mengaktifkan, {@code false} untuk menonaktifkan
     * @throws ResourceNotFoundException jika layanan tidak ditemukan
     */
    public void toggleServiceActive(Long id, boolean active) {
        getServiceById(id);
        serviceRepository.updateActiveStatus(id, active);
        log.info("Status aktif layanan id={} diubah menjadi {}", id, active);
    }
}
