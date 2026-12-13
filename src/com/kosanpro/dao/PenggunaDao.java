package com.kosanpro.dao;

import com.kosanpro.model.Pengguna;
import com.kosanpro.util.KoneksiDB;
import com.kosanpro.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk pengelolaan tabel pengguna dan autentikasi login.
 */
public class PenggunaDao {

    public Pengguna login(String username, String plainPassword) throws SQLException {
        String sql = "SELECT id_pengguna, nama_lengkap, username, password_hash, peran, aktif "
                + "FROM pengguna WHERE username = ? LIMIT 1";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                boolean aktif = rs.getInt("aktif") == 1;
                if (!aktif) {
                    throw new SQLException("Akun pengguna ini sedang dinonaktifkan. Hubungi Pemilik.");
                }
                String storedHash = rs.getString("password_hash");
                if (!PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                    return null;
                }
                return mapRow(rs);
            }
        }
    }

    public List<Pengguna> findAll(String keyword) throws SQLException {
        String kw = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = "SELECT id_pengguna, nama_lengkap, username, password_hash, peran, aktif "
                + "FROM pengguna "
                + "WHERE nama_lengkap LIKE ? OR username LIKE ? OR peran LIKE ? "
                + "ORDER BY id_pengguna ASC";
        List<Pengguna> list = new ArrayList<>();
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void insert(Pengguna p, String plainPassword) throws SQLException {
        String sql = "INSERT INTO pengguna (nama_lengkap, username, password_hash, peran, aktif) "
                + "VALUES (?, ?, ?, ?, ?)";
        String hash = PasswordUtil.hashPassword(plainPassword);
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNamaLengkap());
            ps.setString(2, p.getUsername());
            ps.setString(3, hash);
            ps.setString(4, p.getPeran());
            ps.setInt(5, p.isAktif() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    public void update(Pengguna p, String newPlainPassword) throws SQLException {
        boolean updatePass = newPlainPassword != null && !newPlainPassword.trim().isEmpty();
        String sql = updatePass
                ? "UPDATE pengguna SET nama_lengkap = ?, username = ?, password_hash = ?, peran = ?, aktif = ? WHERE id_pengguna = ?"
                : "UPDATE pengguna SET nama_lengkap = ?, username = ?, peran = ?, aktif = ? WHERE id_pengguna = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNamaLengkap());
            ps.setString(2, p.getUsername());
            if (updatePass) {
                ps.setString(3, PasswordUtil.hashPassword(newPlainPassword));
                ps.setString(4, p.getPeran());
                ps.setInt(5, p.isAktif() ? 1 : 0);
                ps.setInt(6, p.getIdPengguna());
            } else {
                ps.setString(3, p.getPeran());
                ps.setInt(4, p.isAktif() ? 1 : 0);
                ps.setInt(5, p.getIdPengguna());
            }
            ps.executeUpdate();
        }
    }

    public void delete(int idPengguna) throws SQLException {
        String sql = "DELETE FROM pengguna WHERE id_pengguna = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            ps.executeUpdate();
        }
    }

    private Pengguna mapRow(ResultSet rs) throws SQLException {
        Pengguna p = new Pengguna();
        p.setIdPengguna(rs.getInt("id_pengguna"));
        p.setNamaLengkap(rs.getString("nama_lengkap"));
        p.setUsername(rs.getString("username"));
        p.setPasswordHash(rs.getString("password_hash"));
        p.setPeran(rs.getString("peran"));
        p.setAktif(rs.getInt("aktif") == 1);
        return p;
    }
}
