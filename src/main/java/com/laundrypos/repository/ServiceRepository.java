package com.laundrypos.repository;

import com.laundrypos.model.KiloanService;
import com.laundrypos.model.LaundryService;
import com.laundrypos.model.SatuanService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * Repositori akses data tabel {@code services} menggunakan explicit {@link JdbcTemplate}
 * dan kueri terparameterisasi ({@code ?}).
 */
@Repository
public class ServiceRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<LaundryService> serviceRowMapper = (rs, rowNum) -> {
        Long id = rs.getLong("id");
        String name = rs.getString("name");
        String category = rs.getString("category");
        BigDecimal basePrice = rs.getBigDecimal("base_price");
        int estimatedHours = rs.getInt("estimated_hours");
        boolean active = rs.getBoolean("is_active");
        return mapToServiceSubtype(id, name, category, basePrice, estimatedHours, active);
    };

    /**
     * Membuat instance repositori layanan laundry.
     *
     * @param jdbcTemplate instance {@link JdbcTemplate} terkonfigurasi
     */
    public ServiceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Mengambil seluruh layanan laundry (aktif maupun nonaktif).
     *
     * @return daftar layanan terurut berdasarkan kategori dan nama
     */
    public List<LaundryService> findAll() {
        String sql = "SELECT id, name, category, base_price, estimated_hours, is_active "
                + "FROM services ORDER BY category ASC, name ASC";
        return jdbcTemplate.query(sql, serviceRowMapper);
    }

    /**
     * Mengambil seluruh layanan laundry yang berstatus aktif.
     *
     * @return daftar layanan aktif
     */
    public List<LaundryService> findAllActive() {
        String sql = "SELECT id, name, category, base_price, estimated_hours, is_active "
                + "FROM services WHERE is_active = TRUE ORDER BY category ASC, name ASC";
        return jdbcTemplate.query(sql, serviceRowMapper);
    }

    /**
     * Mencari layanan laundry berdasarkan ID.
     *
     * @param id pengenal unik layanan
     * @return {@link Optional} berisi layanan jika ditemukan
     */
    public Optional<LaundryService> findById(Long id) {
        String sql = "SELECT id, name, category, base_price, estimated_hours, is_active "
                + "FROM services WHERE id = ?";
        List<LaundryService> results = jdbcTemplate.query(sql, serviceRowMapper, id);
        return results.stream().findFirst();
    }

    /**
     * Menyimpan layanan laundry baru ke basis data.
     *
     * @param service objek layanan yang akan disimpan
     * @return objek layanan dengan ID yang dihasilkan basis data
     */
    public LaundryService save(LaundryService service) {
        String sql = "INSERT INTO services (name, category, base_price, estimated_hours, is_active) "
                + "VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, service.getName());
            ps.setString(2, service.getCategory());
            ps.setBigDecimal(3, service.getBasePrice());
            ps.setInt(4, service.getEstimatedHours());
            ps.setBoolean(5, service.isActive());
            return ps;
        }, keyHolder);

        Number generatedKey = keyHolder.getKey();
        if (generatedKey != null) {
            service.setId(generatedKey.longValue());
        }
        return service;
    }

    /**
     * Memperbarui data layanan laundry yang sudah ada.
     *
     * @param service objek layanan dengan nilai terbaru
     * @return jumlah baris yang diperbarui
     */
    public int update(LaundryService service) {
        String sql = "UPDATE services SET name = ?, category = ?, base_price = ?, "
                + "estimated_hours = ?, is_active = ? WHERE id = ?";
        return jdbcTemplate.update(sql,
                service.getName(),
                service.getCategory(),
                service.getBasePrice(),
                service.getEstimatedHours(),
                service.isActive(),
                service.getId());
    }

    /**
     * Memperbarui status aktif/nonaktif suatu layanan.
     *
     * @param id     ID layanan
     * @param active status aktif baru
     * @return jumlah baris yang diperbarui
     */
    public int updateActiveStatus(Long id, boolean active) {
        String sql = "UPDATE services SET is_active = ? WHERE id = ?";
        return jdbcTemplate.update(sql, active, id);
    }

    private LaundryService mapToServiceSubtype(Long id,
                                               String name,
                                               String category,
                                               BigDecimal basePrice,
                                               int estimatedHours,
                                               boolean active) {
        if (KiloanService.CATEGORY_NAME.equalsIgnoreCase(category)) {
            return new KiloanService(id, name, basePrice, estimatedHours, active);
        }
        if (SatuanService.CATEGORY_NAME.equalsIgnoreCase(category)) {
            return new SatuanService(id, name, basePrice, estimatedHours, active);
        }
        throw new IllegalArgumentException("Kategori layanan tidak dikenali: " + category);
    }
}
