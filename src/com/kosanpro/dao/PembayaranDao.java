package com.kosanpro.dao;

import com.kosanpro.model.Pembayaran;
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
 * DAO untuk pengelolaan tagihan dan transaksi pembayaran sewa bulanan.
 */
public class PembayaranDao {

    public List<Pembayaran> findTagihanMenunggak() throws SQLException {
        String sql = "SELECT pb.id_pembayaran, pb.id_sewa, pb.id_pengguna, pb.periode, "
                + "pb.jumlah_tagihan, pb.jumlah_bayar, pb.tanggal_bayar, pb.metode_bayar, "
                + "pb.status_bayar, k.nomor_kamar, py.nama_penyewa, pg.nama_lengkap, s.tgl_jatuh_tempo "
                + "FROM pembayaran pb "
                + "JOIN sewa s ON pb.id_sewa = s.id_sewa "
                + "JOIN kamar k ON s.id_kamar = k.id_kamar "
                + "JOIN penyewa py ON s.id_penyewa = py.id_penyewa "
                + "JOIN pengguna pg ON pb.id_pengguna = pg.id_pengguna "
                + "WHERE s.status_sewa = 'aktif' AND pb.status_bayar IN ('belum', 'sebagian') "
                + "ORDER BY pb.periode ASC, s.tgl_jatuh_tempo ASC";
        List<Pembayaran> list = new ArrayList<>();
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Pembayaran> findBySewa(int idSewa) throws SQLException {
        String sql = "SELECT pb.id_pembayaran, pb.id_sewa, pb.id_pengguna, pb.periode, "
                + "pb.jumlah_tagihan, pb.jumlah_bayar, pb.tanggal_bayar, pb.metode_bayar, "
                + "pb.status_bayar, k.nomor_kamar, py.nama_penyewa, pg.nama_lengkap, s.tgl_jatuh_tempo "
                + "FROM pembayaran pb "
                + "JOIN sewa s ON pb.id_sewa = s.id_sewa "
                + "JOIN kamar k ON s.id_kamar = k.id_kamar "
                + "JOIN penyewa py ON s.id_penyewa = py.id_penyewa "
                + "JOIN pengguna pg ON pb.id_pengguna = pg.id_pengguna "
                + "WHERE pb.id_sewa = ? "
                + "ORDER BY pb.periode DESC";
        List<Pembayaran> list = new ArrayList<>();
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSewa);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Pembayaran findBySewaAndPeriode(int idSewa, LocalDate periode) throws SQLException {
        String sql = "SELECT pb.id_pembayaran, pb.id_sewa, pb.id_pengguna, pb.periode, "
                + "pb.jumlah_tagihan, pb.jumlah_bayar, pb.tanggal_bayar, pb.metode_bayar, "
                + "pb.status_bayar, k.nomor_kamar, py.nama_penyewa, pg.nama_lengkap, s.tgl_jatuh_tempo "
                + "FROM pembayaran pb "
                + "JOIN sewa s ON pb.id_sewa = s.id_sewa "
                + "JOIN kamar k ON s.id_kamar = k.id_kamar "
                + "JOIN penyewa py ON s.id_penyewa = py.id_penyewa "
                + "JOIN pengguna pg ON pb.id_pengguna = pg.id_pengguna "
                + "WHERE pb.id_sewa = ? AND pb.periode = ? LIMIT 1";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSewa);
            ps.setDate(2, Date.valueOf(periode.withDayOfMonth(1)));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Pembayaran> findLaporan(int bulan, int tahun, String statusFilter) throws SQLException {
        boolean filterBulan = bulan > 0;
        boolean filterTahun = tahun > 0;
        boolean filterStatus = statusFilter != null && !"semua".equalsIgnoreCase(statusFilter);
        StringBuilder sb = new StringBuilder(
                "SELECT pb.id_pembayaran, pb.id_sewa, pb.id_pengguna, pb.periode, "
                + "pb.jumlah_tagihan, pb.jumlah_bayar, pb.tanggal_bayar, pb.metode_bayar, "
                + "pb.status_bayar, k.nomor_kamar, py.nama_penyewa, pg.nama_lengkap, s.tgl_jatuh_tempo "
                + "FROM pembayaran pb "
                + "JOIN sewa s ON pb.id_sewa = s.id_sewa "
                + "JOIN kamar k ON s.id_kamar = k.id_kamar "
                + "JOIN penyewa py ON s.id_penyewa = py.id_penyewa "
                + "JOIN pengguna pg ON pb.id_pengguna = pg.id_pengguna WHERE 1=1 ");
        if (filterBulan) {
            sb.append("AND MONTH(pb.periode) = ? ");
        }
        if (filterTahun) {
            sb.append("AND YEAR(pb.periode) = ? ");
        }
        if (filterStatus) {
            sb.append("AND pb.status_bayar = ? ");
        }
        sb.append("ORDER BY pb.periode DESC, k.nomor_kamar ASC");

        List<Pembayaran> list = new ArrayList<>();
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            int idx = 1;
            if (filterBulan) {
                ps.setInt(idx++, bulan);
            }
            if (filterTahun) {
                ps.setInt(idx++, tahun);
            }
            if (filterStatus) {
                ps.setString(idx, statusFilter.toLowerCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Menyimpan pembayaran sewa bulanan dengan kontrol transaksi (commit/rollback).
     * Otomatis menghitung status belum/sebagian/lunas serta membuat tagihan bulan
     * berikutnya jika pembayaran periode ini telah lunas.
     */
    public Pembayaran simpanPembayaran(int idSewa, int idPengguna, LocalDate periodeInput,
            BigDecimal jumlahBayarBaru, LocalDate tanggalBayar, String metodeBayar) throws SQLException {
        LocalDate periode = periodeInput.withDayOfMonth(1);
        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sqlSewa = "SELECT harga_disepakati, status_sewa FROM sewa WHERE id_sewa = ? FOR UPDATE";
                BigDecimal hargaDisepakati;
                String statusSewa;
                try (PreparedStatement psSewa = conn.prepareStatement(sqlSewa)) {
                    psSewa.setInt(1, idSewa);
                    try (ResultSet rs = psSewa.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Data sewa tidak ditemukan.");
                        }
                        hargaDisepakati = rs.getBigDecimal("harga_disepakati");
                        statusSewa = rs.getString("status_sewa");
                    }
                }

                String cekSql = "SELECT id_pembayaran, jumlah_tagihan, jumlah_bayar, status_bayar "
                        + "FROM pembayaran WHERE id_sewa = ? AND periode = ? FOR UPDATE";
                Integer idPembayaranAda = null;
                BigDecimal tagihan = hargaDisepakati;
                BigDecimal bayarSebelumnya = BigDecimal.ZERO;
                try (PreparedStatement psCek = conn.prepareStatement(cekSql)) {
                    psCek.setInt(1, idSewa);
                    psCek.setDate(2, Date.valueOf(periode));
                    try (ResultSet rs = psCek.executeQuery()) {
                        if (rs.next()) {
                            idPembayaranAda = rs.getInt("id_pembayaran");
                            tagihan = rs.getBigDecimal("jumlah_tagihan");
                            bayarSebelumnya = rs.getBigDecimal("jumlah_bayar");
                            if ("lunas".equalsIgnoreCase(rs.getString("status_bayar"))) {
                                throw new SQLException("Pembayaran untuk periode ini sudah berstatus LUNAS.");
                            }
                        }
                    }
                }

                BigDecimal totalBayar = bayarSebelumnya.add(jumlahBayarBaru);
                if (totalBayar.compareTo(tagihan) > 0) {
                    throw new SQLException("Total bayar melebihi jumlah tagihan ("
                            + tagihan.subtract(bayarSebelumnya).toPlainString() + ").");
                }
                String statusBaru = totalBayar.compareTo(tagihan) >= 0 ? "lunas" : "sebagian";

                int idPembayaranHasil;
                if (idPembayaranAda == null) {
                    String insSql = "INSERT INTO pembayaran (id_sewa, id_pengguna, periode, "
                            + "jumlah_tagihan, jumlah_bayar, tanggal_bayar, metode_bayar, status_bayar) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement psIns = conn.prepareStatement(insSql, Statement.RETURN_GENERATED_KEYS)) {
                        psIns.setInt(1, idSewa);
                        psIns.setInt(2, idPengguna);
                        psIns.setDate(3, Date.valueOf(periode));
                        psIns.setBigDecimal(4, tagihan);
                        psIns.setBigDecimal(5, totalBayar);
                        psIns.setDate(6, Date.valueOf(tanggalBayar));
                        psIns.setString(7, metodeBayar);
                        psIns.setString(8, statusBaru);
                        psIns.executeUpdate();
                        try (ResultSet keys = psIns.getGeneratedKeys()) {
                            keys.next();
                            idPembayaranHasil = keys.getInt(1);
                        }
                    }
                } else {
                    String updSql = "UPDATE pembayaran SET id_pengguna = ?, jumlah_bayar = ?, "
                            + "tanggal_bayar = ?, metode_bayar = ?, status_bayar = ? "
                            + "WHERE id_pembayaran = ?";
                    try (PreparedStatement psUpd = conn.prepareStatement(updSql)) {
                        psUpd.setInt(1, idPengguna);
                        psUpd.setBigDecimal(2, totalBayar);
                        psUpd.setDate(3, Date.valueOf(tanggalBayar));
                        psUpd.setString(4, metodeBayar);
                        psUpd.setString(5, statusBaru);
                        psUpd.setInt(6, idPembayaranAda);
                        psUpd.executeUpdate();
                    }
                    idPembayaranHasil = idPembayaranAda;
                }

                if ("lunas".equals(statusBaru) && "aktif".equalsIgnoreCase(statusSewa)) {
                    LocalDate periodeBerikutnya = periode.plusMonths(1);
                    String cekNext = "SELECT 1 FROM pembayaran WHERE id_sewa = ? AND periode = ?";
                    boolean nextAda;
                    try (PreparedStatement psNextCek = conn.prepareStatement(cekNext)) {
                        psNextCek.setInt(1, idSewa);
                        psNextCek.setDate(2, Date.valueOf(periodeBerikutnya));
                        try (ResultSet rs = psNextCek.executeQuery()) {
                            nextAda = rs.next();
                        }
                    }
                    if (!nextAda) {
                        String insNext = "INSERT INTO pembayaran (id_sewa, id_pengguna, periode, "
                                + "jumlah_tagihan, jumlah_bayar, status_bayar) "
                                + "VALUES (?, ?, ?, ?, ?, 'belum')";
                        try (PreparedStatement psNextIns = conn.prepareStatement(insNext)) {
                            psNextIns.setInt(1, idSewa);
                            psNextIns.setInt(2, idPengguna);
                            psNextIns.setDate(3, Date.valueOf(periodeBerikutnya));
                            psNextIns.setBigDecimal(4, hargaDisepakati);
                            psNextIns.setBigDecimal(5, BigDecimal.ZERO);
                            psNextIns.executeUpdate();
                        }
                    }
                }

                conn.commit();

                Pembayaran hasil = findById(conn, idPembayaranHasil);
                return hasil;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private Pembayaran findById(Connection conn, int idPembayaran) throws SQLException {
        String sql = "SELECT pb.id_pembayaran, pb.id_sewa, pb.id_pengguna, pb.periode, "
                + "pb.jumlah_tagihan, pb.jumlah_bayar, pb.tanggal_bayar, pb.metode_bayar, "
                + "pb.status_bayar, k.nomor_kamar, py.nama_penyewa, pg.nama_lengkap, s.tgl_jatuh_tempo "
                + "FROM pembayaran pb "
                + "JOIN sewa s ON pb.id_sewa = s.id_sewa "
                + "JOIN kamar k ON s.id_kamar = k.id_kamar "
                + "JOIN penyewa py ON s.id_penyewa = py.id_penyewa "
                + "JOIN pengguna pg ON pb.id_pengguna = pg.id_pengguna "
                + "WHERE pb.id_pembayaran = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    private Pembayaran mapRow(ResultSet rs) throws SQLException {
        Pembayaran pb = new Pembayaran();
        pb.setIdPembayaran(rs.getInt("id_pembayaran"));
        pb.setIdSewa(rs.getInt("id_sewa"));
        pb.setIdPengguna(rs.getInt("id_pengguna"));
        Date prd = rs.getDate("periode");
        pb.setPeriode(prd != null ? prd.toLocalDate() : null);
        pb.setJumlahTagihan(rs.getBigDecimal("jumlah_tagihan"));
        pb.setJumlahBayar(rs.getBigDecimal("jumlah_bayar"));
        Date tBayar = rs.getDate("tanggal_bayar");
        pb.setTanggalBayar(tBayar != null ? tBayar.toLocalDate() : null);
        pb.setMetodeBayar(rs.getString("metode_bayar"));
        pb.setStatusBayar(rs.getString("status_bayar"));
        pb.setNomorKamar(rs.getString("nomor_kamar"));
        pb.setNamaPenyewa(rs.getString("nama_penyewa"));
        pb.setNamaPengguna(rs.getString("nama_lengkap"));
        pb.setTglJatuhTempo(rs.getInt("tgl_jatuh_tempo"));
        return pb;
    }
}
