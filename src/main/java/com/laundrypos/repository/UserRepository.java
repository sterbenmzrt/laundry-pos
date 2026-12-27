package com.laundrypos.repository;

import com.laundrypos.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/**
 * Repositori akses data tabel {@code users} menggunakan explicit {@link JdbcTemplate}
 * dan kueri terparameterisasi ({@code ?}).
 */
@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
        Timestamp createdTs = rs.getTimestamp("created_at");
        return new User(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("full_name"),
                rs.getString("role"),
                createdTs != null ? createdTs.toLocalDateTime() : null
        );
    };

    /**
     * Membuat instance repositori pengguna.
     *
     * @param jdbcTemplate instance {@link JdbcTemplate} terkonfigurasi
     */
    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Mencari pengguna berdasarkan {@code username}.
     *
     * @param username nama pengguna yang dicari
     * @return {@link Optional} berisi pengguna jika ditemukan
     */
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT id, username, password_hash, full_name, role, created_at "
                + "FROM users WHERE username = ?";
        List<User> results = jdbcTemplate.query(sql, userRowMapper, username);
        return results.stream().findFirst();
    }

    /**
     * Mencari pengguna berdasarkan ID unik.
     *
     * @param id pengenal unik pengguna
     * @return {@link Optional} berisi pengguna jika ditemukan
     */
    public Optional<User> findById(Long id) {
        String sql = "SELECT id, username, password_hash, full_name, role, created_at "
                + "FROM users WHERE id = ?";
        List<User> results = jdbcTemplate.query(sql, userRowMapper, id);
        return results.stream().findFirst();
    }
}
