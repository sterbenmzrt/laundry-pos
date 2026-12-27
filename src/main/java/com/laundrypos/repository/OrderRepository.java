package com.laundrypos.repository;

import com.laundrypos.model.LaundryOrder;
import com.laundrypos.model.RevenueReport;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repositori akses data tabel {@code orders} menggunakan explicit {@link JdbcTemplate}
 * dan kueri terparameterisasi ({@code ?}).
 */
@Repository
public class OrderRepository {

    private static final String BASE_ORDER_SELECT =
            "SELECT o.id, o.order_code, o.customer_name, o.service_id, s.name AS service_name, "
                    + "s.category AS service_category, o.user_id, u.full_name AS cashier_name, "
                    + "o.quantity, o.is_express, o.total_price, o.status, o.created_at, o.estimated_done_at "
                    + "FROM orders o "
                    + "INNER JOIN services s ON o.service_id = s.id "
                    + "INNER JOIN users u ON o.user_id = u.id ";

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<LaundryOrder> orderRowMapper = (rs, rowNum) -> {
        LaundryOrder order = new LaundryOrder();
        order.setId(rs.getLong("id"));
        order.setOrderCode(rs.getString("order_code"));
        order.setCustomerName(rs.getString("customer_name"));
        order.setServiceId(rs.getLong("service_id"));
        order.setServiceName(rs.getString("service_name"));
        order.setServiceCategory(rs.getString("service_category"));
        order.setUserId(rs.getLong("user_id"));
        order.setCashierName(rs.getString("cashier_name"));
        order.setQuantity(rs.getBigDecimal("quantity"));
        order.setExpress(rs.getBoolean("is_express"));
        order.setTotalPrice(rs.getBigDecimal("total_price"));
        order.setStatus(rs.getString("status"));

        Timestamp createdTs = rs.getTimestamp("created_at");
        Timestamp estimateTs = rs.getTimestamp("estimated_done_at");
        order.setCreatedAt(createdTs != null ? createdTs.toLocalDateTime() : null);
        order.setEstimatedDoneAt(estimateTs != null ? estimateTs.toLocalDateTime() : null);
        return order;
    };

    private final RowMapper<RevenueReport> revenueRowMapper = (rs, rowNum) -> new RevenueReport(
            rs.getString("category"),
            rs.getLong("total_orders"),
            rs.getBigDecimal("total_quantity"),
            rs.getBigDecimal("total_revenue")
    );

    /**
     * Membuat instance repositori pesanan laundry.
     *
     * @param jdbcTemplate instance {@link JdbcTemplate} terkonfigurasi
     */
    public OrderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Menyimpan pesanan laundry baru ke basis data.
     *
     * @param order objek pesanan yang akan disimpan
     * @return objek pesanan dengan ID yang dihasilkan basis data
     */
    public LaundryOrder save(LaundryOrder order) {
        String sql = "INSERT INTO orders (order_code, customer_name, service_id, user_id, quantity, "
                + "is_express, total_price, status, created_at, estimated_done_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, order.getOrderCode());
            ps.setString(2, order.getCustomerName());
            ps.setLong(3, order.getServiceId());
            ps.setLong(4, order.getUserId());
            ps.setBigDecimal(5, order.getQuantity());
            ps.setBoolean(6, order.isExpress());
            ps.setBigDecimal(7, order.getTotalPrice());
            ps.setString(8, order.getStatus());
            ps.setTimestamp(9, Timestamp.valueOf(order.getCreatedAt()));
            ps.setTimestamp(10, Timestamp.valueOf(order.getEstimatedDoneAt()));
            return ps;
        }, keyHolder);

        Number generatedKey = keyHolder.getKey();
        if (generatedKey != null) {
            order.setId(generatedKey.longValue());
        }
        return order;
    }

    /**
     * Mengambil seluruh pesanan beserta detail layanan dan kasir, diurutkan dari yang terbaru.
     *
     * @return daftar seluruh pesanan
     */
    public List<LaundryOrder> findAllWithDetails() {
        String sql = BASE_ORDER_SELECT + "ORDER BY o.created_at DESC";
        return jdbcTemplate.query(sql, orderRowMapper);
    }

    /**
     * Mengambil pesanan berdasarkan status tertentu (memanfaatkan indeks {@code idx_orders_status_created}).
     *
     * @param status status pesanan ({@code DITERIMA}, {@code DICUCI}, atau {@code SELESAI})
     * @return daftar pesanan sesuai status
     */
    public List<LaundryOrder> findByStatusWithDetails(String status) {
        String sql = BASE_ORDER_SELECT + "WHERE o.status = ? ORDER BY o.created_at DESC";
        return jdbcTemplate.query(sql, orderRowMapper, status);
    }

    /**
     * Mencari satu pesanan beserta detail layanan dan kasir berdasarkan ID.
     *
     * @param id pengenal unik pesanan
     * @return {@link Optional} berisi pesanan jika ditemukan
     */
    public Optional<LaundryOrder> findByIdWithDetails(Long id) {
        String sql = BASE_ORDER_SELECT + "WHERE o.id = ?";
        List<LaundryOrder> results = jdbcTemplate.query(sql, orderRowMapper, id);
        return results.stream().findFirst();
    }

    /**
     * Mencari satu pesanan berdasarkan kode pesanan unik.
     *
     * @param orderCode kode pesanan (misalnya {@code LDR-20261227-0001})
     * @return {@link Optional} berisi pesanan jika ditemukan
     */
    public Optional<LaundryOrder> findByOrderCodeWithDetails(String orderCode) {
        String sql = BASE_ORDER_SELECT + "WHERE o.order_code = ?";
        List<LaundryOrder> results = jdbcTemplate.query(sql, orderRowMapper, orderCode);
        return results.stream().findFirst();
    }

    /**
     * Memperbarui status pesanan di basis data.
     *
     * @param id        ID pesanan
     * @param newStatus status baru yang telah divalidasi
     * @return jumlah baris yang diperbarui
     */
    public int updateStatus(Long id, String newStatus) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        return jdbcTemplate.update(sql, newStatus, id);
    }

    /**
     * Menghitung jumlah pesanan untuk masing-masing status.
     *
     * @return peta jumlah pesanan dengan kunci {@code DITERIMA}, {@code DICUCI}, dan {@code SELESAI}
     */
    public Map<String, Long> countByStatus() {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put(LaundryOrder.STATUS_DITERIMA, 0L);
        counts.put(LaundryOrder.STATUS_DICUCI, 0L);
        counts.put(LaundryOrder.STATUS_SELESAI, 0L);

        String sql = "SELECT status, COUNT(*) AS total FROM orders GROUP BY status";
        jdbcTemplate.query(sql, rs -> {
            counts.put(rs.getString("status"), rs.getLong("total"));
        });
        return counts;
    }

    /**
     * Menghitung jumlah pesanan yang dibuat pada tanggal tertentu untuk penomoran kode pesanan.
     *
     * @param date tanggal pesanan
     * @return jumlah pesanan pada tanggal tersebut
     */
    public long countOrdersCreatedOn(LocalDate date) {
        String sql = "SELECT COUNT(*) FROM orders WHERE DATE(created_at) = ?";
        Long count = jdbcTemplate.queryForObject(sql, Long.class, date);
        return count != null ? count : 0L;
    }

    /**
     * Mengambil ringkasan pendapatan per kategori layanan khusus pesanan berstatus {@code SELESAI}.
     *
     * @return daftar {@link RevenueReport} yang dikelompokkan berdasarkan {@code s.category}
     */
    public List<RevenueReport> findRevenueSummaryByCategory() {
        String sql = "SELECT s.category, COUNT(o.id) AS total_orders, "
                + "COALESCE(SUM(o.quantity), 0) AS total_quantity, "
                + "COALESCE(SUM(o.total_price), 0) AS total_revenue "
                + "FROM orders o "
                + "INNER JOIN services s ON o.service_id = s.id "
                + "WHERE o.status = 'SELESAI' "
                + "GROUP BY s.category "
                + "ORDER BY total_revenue DESC";
        return jdbcTemplate.query(sql, revenueRowMapper);
    }
}
