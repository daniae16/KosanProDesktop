package com.kosanpro;

import com.kosanpro.dao.BackupRestoreDao;
import com.kosanpro.dao.FasilitasKerusakanDao;
import com.kosanpro.dao.KamarDao;
import com.kosanpro.dao.PembayaranDao;
import com.kosanpro.dao.PenggunaDao;
import com.kosanpro.dao.PenyewaDao;
import com.kosanpro.dao.SewaDao;
import com.kosanpro.model.Kamar;
import com.kosanpro.model.Pembayaran;
import com.kosanpro.model.Pengguna;
import com.kosanpro.model.Penyewa;
import com.kosanpro.model.Sewa;
import com.kosanpro.util.KoneksiDB;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Pengujian integrasi seluruh modul terhadap basis data MySQL db_kosanpro.
 */
public class IntegrationTest {
    public static void main(String[] args) throws Exception {
        try (Connection c = KoneksiDB.getConnection()) {
            assertTrue(c != null && !c.isClosed(), "Koneksi db.properties harus terbuka");
        }
        System.out.println("[PASS] KoneksiDB membaca db.properties");

        PenggunaDao penggunaDao = new PenggunaDao();
        Pengguna pemilik = penggunaDao.login("abah", "pemilik123");
        assertTrue(pemilik != null && pemilik.isPemilik(), "Login pemilik berhasil");
        Pengguna pengelola = penggunaDao.login("pengelola", "pengelola123");
        assertTrue(pengelola != null && !pengelola.isPemilik(), "Login pengelola berhasil");
        assertTrue(penggunaDao.login("abah", "salah123") == null, "Password salah ditolak");
        try {
            penggunaDao.login("dede_lama", "pengelola123");
            throw new AssertionError("Akun nonaktif seharusnya ditolak");
        } catch (SQLException expected) {
            // diharapkan
        }
        System.out.println("[PASS] Login 2 peran + verifikasi hash PBKDF2 + tolak akun nonaktif");

        // Uji Master 1: Kamar CRUD + Cari
        KamarDao kamarDao = new KamarDao();
        Kamar kTest = new Kamar(0, "Z-99", "VIP Uji", new BigDecimal("900000"), "kosong", "Uji CRUD");
        kamarDao.insert(kTest);
        List<Kamar> foundK = kamarDao.findAll("Z-99");
        assertTrue(foundK.size() == 1, "Cari kamar Z-99 ditemukan");
        Kamar kDb = foundK.get(0);
        kDb.setHargaSewa(new BigDecimal("950000"));
        kamarDao.update(kDb);
        assertTrue(kamarDao.findAll("Z-99").get(0).getHargaSewa().compareTo(new BigDecimal("950000")) == 0, "Update kamar berhasil");
        System.out.println("[PASS] Master Kamar CRUD + Cari");

        // Uji Master 2: Penyewa CRUD + Cari
        PenyewaDao penyewaDao = new PenyewaDao();
        Penyewa pyTest = new Penyewa();
        pyTest.setNamaPenyewa("Penyewa Uji");
        pyTest.setNoKtp("3208999999999999");
        pyTest.setNoHp("081999999999");
        pyTest.setAlamatAsal("Kuningan");
        pyTest.setPekerjaan("Mahasiswa");
        pyTest.setKontakDarurat("081999999998");
        pyTest.setTanggalDaftar(LocalDate.now());
        penyewaDao.insert(pyTest);
        List<Penyewa> foundPy = penyewaDao.findAll("Penyewa Uji");
        assertTrue(foundPy.size() == 1, "Cari penyewa ditemukan");
        Penyewa pyDb = foundPy.get(0);
        pyDb.setPekerjaan("Karyawan");
        penyewaDao.update(pyDb);
        assertTrue("Karyawan".equals(penyewaDao.findAll("3208999999999999").get(0).getPekerjaan()), "Update penyewa berhasil");
        System.out.println("[PASS] Master Penyewa CRUD + Cari");

        // Uji Master 3: Pengguna CRUD + Cari
        Pengguna pgTest = new Pengguna(0, "Petugas Uji", "uji_petugas", null, "pengelola", true);
        penggunaDao.insert(pgTest, "rahasia123");
        List<Pengguna> foundPg = penggunaDao.findAll("uji_petugas");
        assertTrue(foundPg.size() == 1, "Cari pengguna ditemukan");
        assertTrue(penggunaDao.login("uji_petugas", "rahasia123") != null, "Login akun baru berhasil");
        penggunaDao.delete(foundPg.get(0).getIdPengguna());
        System.out.println("[PASS] Master Pengguna CRUD + Cari");

        // Uji Transaksi Sewa Masuk + Pembayaran (Sebagian -> Lunas -> Tolak Duplikat) + Sewa Keluar
        SewaDao sewaDao = new SewaDao();
        Sewa s = new Sewa();
        s.setIdKamar(kDb.getIdKamar());
        s.setIdPenyewa(pyDb.getIdPenyewa());
        s.setTanggalMasuk(LocalDate.of(2026, 12, 1));
        s.setTglJatuhTempo(5);
        s.setHargaDisepakati(new BigDecimal("950000"));
        s.setDeposit(new BigDecimal("200000"));
        int idSewa = sewaDao.simpanSewaMasuk(s, pemilik.getIdPengguna());
        assertTrue("terisi".equals(kamarDao.findAll("Z-99").get(0).getStatusKamar()), "Status kamar otomatis terisi");

        // Uji Rollback Sewa Masuk pada kamar yang sudah terisi
        try {
            sewaDao.simpanSewaMasuk(s, pemilik.getIdPengguna());
            throw new AssertionError("Sewa pada kamar terisi seharusnya gagal & rollback");
        } catch (SQLException expected) {
            // diharapkan
        }
        System.out.println("[PASS] Transaksi Sewa Masuk commit & rollback");

        PembayaranDao pbDao = new PembayaranDao();
        LocalDate prd = LocalDate.of(2026, 12, 1);
        Pembayaran p1 = pbDao.simpanPembayaran(idSewa, pengelola.getIdPengguna(), prd,
                new BigDecimal("400000"), LocalDate.of(2026, 12, 5), "tunai");
        assertTrue("sebagian".equals(p1.getStatusBayar()), "Status bayar sebagian");

        Pembayaran p2 = pbDao.simpanPembayaran(idSewa, pemilik.getIdPengguna(), prd,
                new BigDecimal("550000"), LocalDate.of(2026, 12, 10), "transfer");
        assertTrue("lunas".equals(p2.getStatusBayar()), "Status bayar lunas");

        // Uji Rollback pembayaran ganda pada periode yang sudah lunas
        try {
            pbDao.simpanPembayaran(idSewa, pemilik.getIdPengguna(), prd,
                    new BigDecimal("100000"), LocalDate.of(2026, 12, 11), "tunai");
            throw new AssertionError("Pembayaran ganda periode lunas seharusnya rollback");
        } catch (SQLException expected) {
            // diharapkan
        }
        System.out.println("[PASS] Transaksi Pembayaran commit & rollback");

        sewaDao.prosesSewaKeluar(idSewa, LocalDate.of(2026, 12, 12));
        assertTrue("kosong".equals(kamarDao.findAll("Z-99").get(0).getStatusKamar()), "Status kamar kembali kosong");
        System.out.println("[PASS] Transaksi Sewa Keluar commit");

        // Bersihkan data uji agar DB kembali bersih sesuai seed awal
        try (Connection c = KoneksiDB.getConnection()) {
            try (var ps = c.prepareStatement("DELETE FROM pembayaran WHERE id_sewa = ?")) {
                ps.setInt(1, idSewa);
                ps.executeUpdate();
            }
            try (var ps = c.prepareStatement("DELETE FROM sewa WHERE id_sewa = ?")) {
                ps.setInt(1, idSewa);
                ps.executeUpdate();
            }
        }
        penyewaDao.delete(pyDb.getIdPenyewa());
        kamarDao.delete(kDb.getIdKamar());

        BackupRestoreDao brDao = new BackupRestoreDao();
        Map<String, Integer> counts = brDao.getTableRowCounts();
        System.out.println("TABLE_COUNTS=" + counts);
        System.out.println("ALL_INTEGRATION_TESTS_PASSED");
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError("ASSERTION FAILED: " + msg);
        }
    }
}
