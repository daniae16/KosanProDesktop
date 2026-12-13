package com.kosanpro;

import com.kosanpro.dao.PenggunaDao;
import com.kosanpro.model.Pengguna;
import com.kosanpro.util.SessionManager;
import com.kosanpro.view.FrmFasilitas;
import com.kosanpro.view.FrmKamar;
import com.kosanpro.view.FrmLaporanPembayaran;
import com.kosanpro.view.FrmLogin;
import com.kosanpro.view.FrmMenuUtama;
import com.kosanpro.view.FrmPembayaran;
import com.kosanpro.view.FrmPenyewa;
import com.kosanpro.view.FrmSewa;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Utilitas untuk menangkap tangkapan layar form aplikasi yang sedang berjalan
 * dengan data nyata dari basis data MySQL.
 */
public class ScreenshotCapture {
    public static void main(String[] args) throws Exception {
        File outDir = new File(args.length > 0 ? args[0] : "screenshots");
        outDir.mkdirs();

        UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");

        try {
            PenggunaDao pDao = new PenggunaDao();
            Pengguna pemilik = pDao.login("abah", "pemilik123");
            Pengguna pengelola = pDao.login("pengelola", "pengelola123");
            if (pemilik == null || pengelola == null) {
                throw new IllegalStateException("Akun uji tidak ditemukan di db_kosanpro.");
            }

            SwingUtilities.invokeAndWait(() -> {
            try {
                // 1. Form Login
                FrmLogin login = new FrmLogin();
                login.pack();
                captureWindow(login, new File(outDir, "01_login.png"));
                login.dispose();

                // 2. Menu Utama (Pemilik)
                SessionManager.setCurrentUser(pemilik);
                FrmMenuUtama menuPemilik = new FrmMenuUtama();
                menuPemilik.setSize(980, 600);
                captureWindow(menuPemilik, new File(outDir, "02_menu_pemilik.png"));

                // 3. Menu Utama (Pengelola) + menu terbatas terlihat
                SessionManager.setCurrentUser(pengelola);
                FrmMenuUtama menuPengelola = new FrmMenuUtama();
                menuPengelola.setSize(980, 600);
                captureWindow(menuPengelola, new File(outDir, "03_menu_pengelola.png"));
                menuPengelola.dispose();

                // Kembali ke Pemilik untuk membuka semua form
                SessionManager.setCurrentUser(pemilik);

                // 4. Form Master Kamar
                FrmKamar frmKamar = new FrmKamar(menuPemilik, null);
                frmKamar.setModal(false);
                captureWindow(frmKamar, new File(outDir, "04_master_kamar.png"));
                frmKamar.dispose();

                // 5. Form Master Penyewa
                FrmPenyewa frmPenyewa = new FrmPenyewa(menuPemilik, null);
                frmPenyewa.setModal(false);
                captureWindow(frmPenyewa, new File(outDir, "05_master_penyewa.png"));
                frmPenyewa.dispose();

                // 6. Form Transaksi Sewa
                FrmSewa frmSewa = new FrmSewa(menuPemilik, null);
                frmSewa.setModal(false);
                captureWindow(frmSewa, new File(outDir, "06_transaksi_sewa.png"));
                frmSewa.dispose();

                // 7. Form Transaksi Pembayaran
                FrmPembayaran frmPembayaran = new FrmPembayaran(menuPemilik, null);
                frmPembayaran.setModal(false);
                captureWindow(frmPembayaran, new File(outDir, "07_transaksi_pembayaran.png"));
                frmPembayaran.dispose();

                // 8. Form Fasilitas & Kerusakan
                FrmFasilitas frmFasilitas = new FrmFasilitas(menuPemilik, null);
                frmFasilitas.setModal(false);
                captureWindow(frmFasilitas, new File(outDir, "08_fasilitas_kerusakan.png"));
                frmFasilitas.dispose();

                // 9. Form Laporan Pembayaran
                FrmLaporanPembayaran frmLap = new FrmLaporanPembayaran(menuPemilik);
                frmLap.setModal(false);
                captureWindow(frmLap, new File(outDir, "09_laporan_pembayaran.png"));
                frmLap.dispose();

                // 10. Dialog Pesan Validasi Masukan
                JOptionPane pane = new JOptionPane(
                        "Nomor Kamar wajib diisi dan tidak boleh kosong.",
                        JOptionPane.ERROR_MESSAGE);
                JDialog errDlg = pane.createDialog(menuPemilik, "Kesalahan");
                errDlg.setModal(false);
                errDlg.pack();
                captureWindow(errDlg, new File(outDir, "10_validasi_error.png"));
                errDlg.dispose();

                menuPemilik.dispose();
                System.out.println("SCREENSHOTS_SAVED_OK");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        } finally {
            System.exit(0);
        }
    }

    private static void captureWindow(java.awt.Window win, File outFile) throws Exception {
        win.addNotify();
        win.validate();
        if (win instanceof JFrame jf) {
            jf.getRootPane().doLayout();
        } else if (win instanceof JDialog jd) {
            jd.getRootPane().doLayout();
        }
        int w = Math.max(win.getWidth(), 420);
        int h = Math.max(win.getHeight(), 160);
        win.setSize(w, h);
        win.doLayout();
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        win.printAll(g2);
        g2.dispose();
        ImageIO.write(img, "png", outFile);
    }
}
