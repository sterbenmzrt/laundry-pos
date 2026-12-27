-- ============================================================================
-- Mini Laundry POS - DQL & Query Performance Analysis
-- ============================================================================

USE laundry_db;

-- ----------------------------------------------------------------------------
-- 1. Ringkasan Pendapatan per Kategori Layanan (khusus pesanan SELESAI)
--    Menggunakan INNER JOIN dan agregasi GROUP BY.
-- ----------------------------------------------------------------------------
SELECT
    s.category,
    COUNT(o.id) AS total_orders,
    COALESCE(SUM(o.quantity), 0) AS total_quantity,
    COALESCE(SUM(o.total_price), 0) AS total_revenue
FROM orders o
INNER JOIN services s ON o.service_id = s.id
WHERE o.status = 'SELESAI'
GROUP BY s.category
ORDER BY total_revenue DESC;

-- ----------------------------------------------------------------------------
-- 2. Pengujian Indeks idx_orders_status_created pada Filter Antrean
--    Perhatikan kolom "key" pada hasil EXPLAIN harus mengarah ke
--    idx_orders_status_created.
-- ----------------------------------------------------------------------------
EXPLAIN
SELECT
    o.id,
    o.order_code,
    o.customer_name,
    o.status,
    o.total_price,
    o.created_at,
    o.estimated_done_at
FROM orders o
WHERE o.status = 'DITERIMA'
ORDER BY o.created_at DESC;

-- ----------------------------------------------------------------------------
-- 3. Pengujian Indeks idx_orders_service pada JOIN Orders & Services
-- ----------------------------------------------------------------------------
EXPLAIN
SELECT
    s.category,
    COUNT(o.id) AS total_orders,
    COALESCE(SUM(o.total_price), 0) AS total_revenue
FROM orders o
INNER JOIN services s ON o.service_id = s.id
WHERE o.status = 'SELESAI'
GROUP BY s.category;
