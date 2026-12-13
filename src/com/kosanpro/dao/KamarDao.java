package com.kosanpro.dao;

import com.kosanpro.model.Kamar;
import com.kosanpro.util.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk pengelolaan data master kamar.
 */
public class KamarDao {

    public List<Kamar> findAll(String keyword) throws SQLException {
        String kw = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = "SELECT id_kamar, nomor_kamar, tipe_kamar, harga_sewa, status_kamar, keterangan "
                + "FROM kamar "
                + "WHERE nomor_kamar LIKE ? OR tipe_kamar LIKE ? OR status_kamar LIKE ? "
                + "ORDER BY nomor_kamar ASC";
        List<Kamar> list = new ArrayList<>();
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

    public List<Kamar> findByStatus(String status) throws SQLException {
        String sql = "SELECT id_kamar, nomor_kamar, tipe_kamar, harga_sewa, status_kamar, keterangan "
                + "FROM kamar WHERE status_kamar = ? ORDER BY nomor_kamar ASC";
        List<Kamar> list = new ArrayList<>();
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Mengembalikan ringkasan jumlah kamar: [total, terisi, kosong, perbaikan].
     */
    public int[] countSummary() throws SQLException {
        String sql = "SELECT COUNT(*) AS total, "
                + "SUM(CASE WHEN status_kamar = 'terisi' THEN 1 ELSE 0 END) AS terisi, "
                + "SUM(CASE WHEN status_kamar = 'kosong' THEN 1 ELSE 0 END) AS kosong, "
                + "SUM(CASE WHEN status_kamar = 'perbaikan' THEN 1 ELSE 0 END) AS perbaikan "
                + "FROM kamar";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new int[]{
                    rs.getInt("total"),
                    rs.getInt("terisi"),
                    rs.getInt("kosong"),
                    rs.getInt("perbaikan")
                };
            }
        }
        return new int[]{0, 0, 0, 0};
    }

    public void insert(Kamar k) throws SQLException {
        String sql = "INSERT INTO kamar (nomor_kamar, tipe_kamar, harga_sewa, status_kamar, keterangan) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getNomorKamar());
            ps.setString(2, k.getTipeKamar());
            ps.setBigDecimal(3, k.getHargaSewa());
            ps.setString(4, k.getStatusKamar());
            ps.setString(5, k.getKeterangan());
            ps.executeUpdate();
        }
    }

    public void update(Kamar k) throws SQLException {
        String sql = "UPDATE kamar SET nomor_kamar = ?, tipe_kamar = ?, harga_sewa = ?, "
                + "status_kamar = ?, keterangan = ? WHERE id_kamar = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getNomorKamar());
            ps.setString(2, k.getTipeKamar());
            ps.setBigDecimal(3, k.getHargaSewa());
            ps.setString(4, k.getStatusKamar());
            ps.setString(5, k.getKeterangan());
            ps.setInt(6, k.getIdKamar());
            ps.executeUpdate();
        }
    }

    public void delete(int idKamar) throws SQLException {
        String sql = "DELETE FROM kamar WHERE id_kamar = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKamar);
            ps.executeUpdate();
        }
    }

    private Kamar mapRow(ResultSet rs) throws SQLException {
        Kamar k = new Kamar();
        k.setIdKamar(rs.getInt("id_kamar"));
        k.setNomorKamar(rs.getString("nomor_kamar"));
        k.setTipeKamar(rs.getString("tipe_kamar"));
        k.setHargaSewa(rs.getBigDecimal("harga_sewa"));
        k.setStatusKamar(rs.getString("status_kamar"));
        k.setKeterangan(rs.getString("keterangan"));
        return k;
    }
}
