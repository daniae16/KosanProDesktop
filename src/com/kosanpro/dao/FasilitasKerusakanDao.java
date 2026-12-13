package com.kosanpro.dao;

import com.kosanpro.model.FasilitasKerusakan;
import com.kosanpro.util.KoneksiDB;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk pengelolaan data fasilitas dan laporan kerusakan kamar.
 */
public class FasilitasKerusakanDao {

    public List<FasilitasKerusakan> findAll(String keyword) throws SQLException {
        String kw = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = "SELECT fk.id_laporan, fk.id_kamar, k.nomor_kamar, fk.nama_fasilitas, "
                + "fk.jenis_catatan, fk.kondisi, fk.tanggal_lapor, fk.deskripsi, "
                + "fk.status_perbaikan, fk.biaya_perbaikan "
                + "FROM fasilitas_kerusakan fk "
                + "JOIN kamar k ON fk.id_kamar = k.id_kamar "
                + "WHERE k.nomor_kamar LIKE ? OR fk.nama_fasilitas LIKE ? OR fk.status_perbaikan LIKE ? "
                + "ORDER BY fk.tanggal_lapor DESC, fk.id_laporan DESC";
        List<FasilitasKerusakan> list = new ArrayList<>();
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

    public void insert(FasilitasKerusakan fk) throws SQLException {
        String sql = "INSERT INTO fasilitas_kerusakan "
                + "(id_kamar, nama_fasilitas, jenis_catatan, kondisi, tanggal_lapor, "
                + "deskripsi, status_perbaikan, biaya_perbaikan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fk.getIdKamar());
            ps.setString(2, fk.getNamaFasilitas());
            ps.setString(3, fk.getJenisCatatan());
            ps.setString(4, fk.getKondisi());
            ps.setDate(5, Date.valueOf(fk.getTanggalLapor()));
            ps.setString(6, fk.getDeskripsi());
            ps.setString(7, fk.getStatusPerbaikan());
            ps.setBigDecimal(8, fk.getBiayaPerbaikan());
            ps.executeUpdate();
        }
    }

    public void update(FasilitasKerusakan fk) throws SQLException {
        String sql = "UPDATE fasilitas_kerusakan SET id_kamar = ?, nama_fasilitas = ?, "
                + "jenis_catatan = ?, kondisi = ?, tanggal_lapor = ?, deskripsi = ?, "
                + "status_perbaikan = ?, biaya_perbaikan = ? WHERE id_laporan = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fk.getIdKamar());
            ps.setString(2, fk.getNamaFasilitas());
            ps.setString(3, fk.getJenisCatatan());
            ps.setString(4, fk.getKondisi());
            ps.setDate(5, Date.valueOf(fk.getTanggalLapor()));
            ps.setString(6, fk.getDeskripsi());
            ps.setString(7, fk.getStatusPerbaikan());
            ps.setBigDecimal(8, fk.getBiayaPerbaikan());
            ps.setInt(9, fk.getIdLaporan());
            ps.executeUpdate();
        }
    }

    public void delete(int idLaporan) throws SQLException {
        String sql = "DELETE FROM fasilitas_kerusakan WHERE id_laporan = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idLaporan);
            ps.executeUpdate();
        }
    }

    private FasilitasKerusakan mapRow(ResultSet rs) throws SQLException {
        FasilitasKerusakan fk = new FasilitasKerusakan();
        fk.setIdLaporan(rs.getInt("id_laporan"));
        fk.setIdKamar(rs.getInt("id_kamar"));
        fk.setNomorKamar(rs.getString("nomor_kamar"));
        fk.setNamaFasilitas(rs.getString("nama_fasilitas"));
        fk.setJenisCatatan(rs.getString("jenis_catatan"));
        fk.setKondisi(rs.getString("kondisi"));
        Date d = rs.getDate("tanggal_lapor");
        fk.setTanggalLapor(d != null ? d.toLocalDate() : null);
        fk.setDeskripsi(rs.getString("deskripsi"));
        fk.setStatusPerbaikan(rs.getString("status_perbaikan"));
        fk.setBiayaPerbaikan(rs.getBigDecimal("biaya_perbaikan"));
        return fk;
    }
}
