package com.kosanpro.dao;

import com.kosanpro.model.Sewa;
import com.kosanpro.util.KoneksiDB;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk transaksi sewa masuk dan sewa keluar menggunakan transaksi basis data.
 */
public class SewaDao {

    public List<Sewa> findAll(String keyword, String statusFilter) throws SQLException {
        String kw = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        boolean filterStatus = statusFilter != null && !"semua".equalsIgnoreCase(statusFilter);
        String sql = "SELECT s.id_sewa, s.id_kamar, s.id_penyewa, k.nomor_kamar, "
                + "p.nama_penyewa, p.no_hp, s.tanggal_masuk, s.tanggal_keluar, "
                + "s.tgl_jatuh_tempo, s.harga_disepakati, s.deposit, s.status_sewa "
                + "FROM sewa s "
                + "JOIN kamar k ON s.id_kamar = k.id_kamar "
                + "JOIN penyewa p ON s.id_penyewa = p.id_penyewa "
                + "WHERE (k.nomor_kamar LIKE ? OR p.nama_penyewa LIKE ? OR p.no_hp LIKE ?) "
                + (filterStatus ? "AND s.status_sewa = ? " : "")
                + "ORDER BY FIELD(s.status_sewa, 'aktif', 'selesai'), s.tanggal_masuk DESC, s.id_sewa DESC";
        List<Sewa> list = new ArrayList<>();
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            if (filterStatus) {
                ps.setString(4, statusFilter.toLowerCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Sewa> findSewaAktif() throws SQLException {
        return findAll("", "aktif");
    }

    public List<Sewa> findRiwayat(String keyword) throws SQLException {
        return findAll(keyword, "semua");
    }

    /**
     * Menyimpan transaksi sewa masuk secara atomik:
     * 1) validasi kamar masih kosong, 2) insert tabel sewa,
     * 3) update status kamar menjadi terisi, 4) buat tagihan bulan pertama.
     */
    public int simpanSewaMasuk(Sewa s, int idPengguna) throws SQLException {
        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String cekSql = "SELECT status_kamar FROM kamar WHERE id_kamar = ? FOR UPDATE";
                try (PreparedStatement psCek = conn.prepareStatement(cekSql)) {
                    psCek.setInt(1, s.getIdKamar());
                    try (ResultSet rs = psCek.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Data kamar tidak ditemukan.");
                        }
                        if (!"kosong".equalsIgnoreCase(rs.getString("status_kamar"))) {
                            throw new SQLException("Kamar yang dipilih tidak berstatus kosong.");
                        }
                    }
                }

                String insSewa = "INSERT INTO sewa (id_kamar, id_penyewa, tanggal_masuk, "
                        + "tgl_jatuh_tempo, harga_disepakati, deposit, status_sewa) "
                        + "VALUES (?, ?, ?, ?, ?, ?, 'aktif')";
                int idSewaBaru;
                try (PreparedStatement psIns = conn.prepareStatement(insSewa, Statement.RETURN_GENERATED_KEYS)) {
                    psIns.setInt(1, s.getIdKamar());
                    psIns.setInt(2, s.getIdPenyewa());
                    psIns.setDate(3, Date.valueOf(s.getTanggalMasuk()));
                    psIns.setInt(4, s.getTglJatuhTempo());
                    psIns.setBigDecimal(5, s.getHargaDisepakati());
                    psIns.setBigDecimal(6, s.getDeposit());
                    psIns.executeUpdate();
                    try (ResultSet keys = psIns.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal memperoleh ID sewa yang baru dibuat.");
                        }
                        idSewaBaru = keys.getInt(1);
                    }
                }

                String updKamar = "UPDATE kamar SET status_kamar = 'terisi' WHERE id_kamar = ?";
                try (PreparedStatement psKamar = conn.prepareStatement(updKamar)) {
                    psKamar.setInt(1, s.getIdKamar());
                    psKamar.executeUpdate();
                }

                LocalDate periodeAwal = s.getTanggalMasuk().withDayOfMonth(1);
                String insTagihan = "INSERT INTO pembayaran (id_sewa, id_pengguna, periode, "
                        + "jumlah_tagihan, jumlah_bayar, status_bayar) "
                        + "VALUES (?, ?, ?, ?, ?, 'belum')";
                try (PreparedStatement psTagih = conn.prepareStatement(insTagihan)) {
                    psTagih.setInt(1, idSewaBaru);
                    psTagih.setInt(2, idPengguna);
                    psTagih.setDate(3, Date.valueOf(periodeAwal));
                    psTagih.setBigDecimal(4, s.getHargaDisepakati());
                    psTagih.setBigDecimal(5, BigDecimal.ZERO);
                    psTagih.executeUpdate();
                }

                conn.commit();
                return idSewaBaru;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Memproses sewa keluar secara atomik: mengubah status sewa menjadi selesai
     * dan mengembalikan status kamar menjadi kosong.
     */
    public void prosesSewaKeluar(int idSewa, LocalDate tanggalKeluar) throws SQLException {
        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String cekSql = "SELECT id_kamar, tanggal_masuk, status_sewa FROM sewa WHERE id_sewa = ? FOR UPDATE";
                int idKamar;
                try (PreparedStatement psCek = conn.prepareStatement(cekSql)) {
                    psCek.setInt(1, idSewa);
                    try (ResultSet rs = psCek.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Data sewa tidak ditemukan.");
                        }
                        if (!"aktif".equalsIgnoreCase(rs.getString("status_sewa"))) {
                            throw new SQLException("Transaksi sewa ini sudah berstatus selesai.");
                        }
                        LocalDate tglMasuk = rs.getDate("tanggal_masuk").toLocalDate();
                        if (tanggalKeluar.isBefore(tglMasuk)) {
                            throw new SQLException("Tanggal keluar tidak boleh mendahului tanggal masuk.");
                        }
                        idKamar = rs.getInt("id_kamar");
                    }
                }

                String updSewa = "UPDATE sewa SET tanggal_keluar = ?, status_sewa = 'selesai' WHERE id_sewa = ?";
                try (PreparedStatement psSewa = conn.prepareStatement(updSewa)) {
                    psSewa.setDate(1, Date.valueOf(tanggalKeluar));
                    psSewa.setInt(2, idSewa);
                    psSewa.executeUpdate();
                }

                String updKamar = "UPDATE kamar SET status_kamar = 'kosong' WHERE id_kamar = ?";
                try (PreparedStatement psKamar = conn.prepareStatement(updKamar)) {
                    psKamar.setInt(1, idKamar);
                    psKamar.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private Sewa mapRow(ResultSet rs) throws SQLException {
        Sewa s = new Sewa();
        s.setIdSewa(rs.getInt("id_sewa"));
        s.setIdKamar(rs.getInt("id_kamar"));
        s.setIdPenyewa(rs.getInt("id_penyewa"));
        s.setNomorKamar(rs.getString("nomor_kamar"));
        s.setNamaPenyewa(rs.getString("nama_penyewa"));
        s.setNoHpPenyewa(rs.getString("no_hp"));
        Date tMasuk = rs.getDate("tanggal_masuk");
        s.setTanggalMasuk(tMasuk != null ? tMasuk.toLocalDate() : null);
        Date tKeluar = rs.getDate("tanggal_keluar");
        s.setTanggalKeluar(tKeluar != null ? tKeluar.toLocalDate() : null);
        s.setTglJatuhTempo(rs.getInt("tgl_jatuh_tempo"));
        s.setHargaDisepakati(rs.getBigDecimal("harga_disepakati"));
        s.setDeposit(rs.getBigDecimal("deposit"));
        s.setStatusSewa(rs.getString("status_sewa"));
        return s;
    }
}
