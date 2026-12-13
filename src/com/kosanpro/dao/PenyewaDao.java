package com.kosanpro.dao;

import com.kosanpro.model.Penyewa;
import com.kosanpro.util.KoneksiDB;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk pengelolaan data master penyewa.
 */
public class PenyewaDao {

    public List<Penyewa> findAll(String keyword) throws SQLException {
        String kw = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = "SELECT id_penyewa, nama_penyewa, no_ktp, no_hp, alamat_asal, "
                + "pekerjaan, kontak_darurat, tanggal_daftar "
                + "FROM penyewa "
                + "WHERE nama_penyewa LIKE ? OR no_ktp LIKE ? OR no_hp LIKE ? OR pekerjaan LIKE ? "
                + "ORDER BY nama_penyewa ASC";
        List<Penyewa> list = new ArrayList<>();
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            ps.setString(4, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void insert(Penyewa p) throws SQLException {
        String sql = "INSERT INTO penyewa (nama_penyewa, no_ktp, no_hp, alamat_asal, "
                + "pekerjaan, kontak_darurat, tanggal_daftar) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNamaPenyewa());
            ps.setString(2, p.getNoKtp());
            ps.setString(3, p.getNoHp());
            ps.setString(4, p.getAlamatAsal());
            ps.setString(5, p.getPekerjaan());
            ps.setString(6, p.getKontakDarurat());
            ps.setDate(7, Date.valueOf(p.getTanggalDaftar()));
            ps.executeUpdate();
        }
    }

    public void update(Penyewa p) throws SQLException {
        String sql = "UPDATE penyewa SET nama_penyewa = ?, no_ktp = ?, no_hp = ?, "
                + "alamat_asal = ?, pekerjaan = ?, kontak_darurat = ?, tanggal_daftar = ? "
                + "WHERE id_penyewa = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNamaPenyewa());
            ps.setString(2, p.getNoKtp());
            ps.setString(3, p.getNoHp());
            ps.setString(4, p.getAlamatAsal());
            ps.setString(5, p.getPekerjaan());
            ps.setString(6, p.getKontakDarurat());
            ps.setDate(7, Date.valueOf(p.getTanggalDaftar()));
            ps.setInt(8, p.getIdPenyewa());
            ps.executeUpdate();
        }
    }

    public void delete(int idPenyewa) throws SQLException {
        String sql = "DELETE FROM penyewa WHERE id_penyewa = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPenyewa);
            ps.executeUpdate();
        }
    }

    private Penyewa mapRow(ResultSet rs) throws SQLException {
        Penyewa p = new Penyewa();
        p.setIdPenyewa(rs.getInt("id_penyewa"));
        p.setNamaPenyewa(rs.getString("nama_penyewa"));
        p.setNoKtp(rs.getString("no_ktp"));
        p.setNoHp(rs.getString("no_hp"));
        p.setAlamatAsal(rs.getString("alamat_asal"));
        p.setPekerjaan(rs.getString("pekerjaan"));
        p.setKontakDarurat(rs.getString("kontak_darurat"));
        Date d = rs.getDate("tanggal_daftar");
        p.setTanggalDaftar(d != null ? d.toLocalDate() : null);
        return p;
    }
}
