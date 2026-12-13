package com.kosanpro;

import com.kosanpro.model.Pengguna;
import com.kosanpro.model.Sewa;
import com.kosanpro.util.SessionManager;
import com.kosanpro.view.FrmKamar;
import com.kosanpro.view.FrmLogin;
import com.kosanpro.view.FrmMenuUtama;
import com.kosanpro.view.FrmPembayaran;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import javax.imageio.ImageIO;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JRootPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

public class UiPreviewCapture {
    public static void main(String[] args) throws Exception {
        System.setProperty("kosanpro.skipInitLoad", "true");
        File outDir = new File(args[0]);
        outDir.mkdirs();
        UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");

        SwingUtilities.invokeAndWait(() -> {
            try {
                // 1. Form Login
                FrmLogin login = new FrmLogin();
                login.pack();
                captureRoot(login.getRootPane(), login.getWidth(), login.getHeight(), new File(outDir, "01_login.png"));

                // 2. Menu Utama sebagai Pengelola (menunjukkan hak akses terbatas)
                Pengguna pengelola = new Pengguna(2, "Rudi Petugas", "pengelola", "", "pengelola", true);
                SessionManager.setCurrentUser(pengelola);
                FrmMenuUtama menu = new FrmMenuUtama();
                ((JLabel) getField(menu, "lblTotalKamar")).setText("8");
                ((JLabel) getField(menu, "lblKamarTerisi")).setText("5");
                ((JLabel) getField(menu, "lblKamarKosong")).setText("2");
                ((JLabel) getField(menu, "lblTagihanMenunggak")).setText("4");
                DefaultTableModel mMenu = (DefaultTableModel) getField(menu, "tblModel");
                mMenu.addRow(new Object[]{1, "A-01", "Ahmad Fauzi", "Desember 2026", "Tanggal 5", "Rp 550.000", "Rp 0", "Rp 550.000", "BELUM"});
                mMenu.addRow(new Object[]{2, "A-03", "Budi Santoso", "Desember 2026", "Tanggal 5", "Rp 550.000", "Rp 0", "Rp 550.000", "BELUM"});
                mMenu.addRow(new Object[]{3, "B-02", "Rizky Pratama", "Desember 2026", "Tanggal 5", "Rp 700.000", "Rp 0", "Rp 700.000", "BELUM"});
                mMenu.addRow(new Object[]{4, "A-02", "Siti Rahmawati", "Desember 2026", "Tanggal 15", "Rp 550.000", "Rp 300.000", "Rp 250.000", "SEBAGIAN"});
                captureRoot(menu.getRootPane(), 960, 560, new File(outDir, "02_menu_pengelola.png"));

                // 3. Form Data Master Kamar
                FrmKamar frmKamar = new FrmKamar(menu, null);
                frmKamar.setModal(false);
                ((JTextField) getField(frmKamar, "txtNomor")).setText("A-01");
                ((JTextField) getField(frmKamar, "txtTipe")).setText("Standar");
                ((JTextField) getField(frmKamar, "txtHarga")).setText("550000");
                ((JTextField) getField(frmKamar, "txtKeterangan")).setText("Kasur busa, lemari kayu, kamar mandi dalam");
                DefaultTableModel mKamar = (DefaultTableModel) getField(frmKamar, "tblModel");
                mKamar.addRow(new Object[]{1, "A-01", "Standar", "Rp 550.000", "terisi", "Kasur busa, lemari kayu"});
                mKamar.addRow(new Object[]{2, "A-02", "Standar", "Rp 550.000", "terisi", "Kasur busa, lemari kayu"});
                mKamar.addRow(new Object[]{3, "A-03", "Standar", "Rp 550.000", "terisi", "Dekat gerbang depan"});
                mKamar.addRow(new Object[]{4, "A-04", "Standar", "Rp 550.000", "kosong", "Siap huni, baru dicat"});
                mKamar.addRow(new Object[]{5, "B-01", "Besar", "Rp 700.000", "terisi", "Ruang lebih luas, meja belajar"});
                mKamar.addRow(new Object[]{6, "B-02", "Besar", "Rp 700.000", "terisi", "Jendela menghadap taman"});
                mKamar.addRow(new Object[]{7, "B-03", "Besar", "Rp 700.000", "kosong", "Siap huni"});
                mKamar.addRow(new Object[]{8, "B-04", "Besar", "Rp 700.000", "perbaikan", "Perbaikan keran kamar mandi"});
                captureRoot(frmKamar.getRootPane(), 900, 490, new File(outDir, "04_master_kamar.png"));
                frmKamar.dispose();

                // 4. Form Transaksi Pembayaran Sewa
                FrmPembayaran frmBayar = new FrmPembayaran(menu, null);
                frmBayar.setModal(false);
                @SuppressWarnings("unchecked")
                JComboBox<Sewa> cmbSewa = (JComboBox<Sewa>) getField(frmBayar, "cmbSewaAktif");
                Sewa sDemo = new Sewa();
                sDemo.setIdSewa(2);
                sDemo.setNomorKamar("A-02");
                sDemo.setNamaPenyewa("Siti Rahmawati");
                sDemo.setHargaDisepakati(new BigDecimal("550000"));
                cmbSewa.addItem(sDemo);
                ((JTextField) getField(frmBayar, "txtJumlahTagihan")).setText("Rp 550.000");
                ((JTextField) getField(frmBayar, "txtSisaTagihan")).setText("Rp 250.000");
                ((JTextField) getField(frmBayar, "txtJumlahBayar")).setText("250000");
                DefaultTableModel mBayar = (DefaultTableModel) getField(frmBayar, "tblModel");
                mBayar.addRow(new Object[]{"Desember 2026", "10-12-2026", "Rp 550.000", "Rp 300.000", "TUNAI", "SEBAGIAN"});
                mBayar.addRow(new Object[]{"November 2026", "14-11-2026", "Rp 550.000", "Rp 550.000", "TUNAI", "LUNAS"});
                captureRoot(frmBayar.getRootPane(), 920, 560, new File(outDir, "07_transaksi_pembayaran.png"));
                frmBayar.dispose();

                // 5. Dialog Validasi Masukan
                JOptionPane pane = new JOptionPane(
                        "Nomor Kamar wajib diisi dan tidak boleh kosong.",
                        JOptionPane.ERROR_MESSAGE);
                JDialog errDlg = pane.createDialog(login, "Kesalahan");
                errDlg.setModal(false);
                errDlg.pack();
                captureRoot(errDlg.getRootPane(), errDlg.getWidth(), errDlg.getHeight(), new File(outDir, "10_validasi_error.png"));
                errDlg.dispose();

                menu.dispose();
                login.dispose();
                System.out.println("UI_PREVIEW_ALL_OK");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        System.exit(0);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static void captureRoot(JRootPane root, int w, int h, File out) throws Exception {
        w = Math.max(w, 380);
        h = Math.max(h, 140);
        root.setSize(w, h);
        root.addNotify();
        root.validate();
        root.doLayout();
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, w, h);
        root.printAll(g2);
        g2.dispose();
        ImageIO.write(img, "png", out);
    }
}
