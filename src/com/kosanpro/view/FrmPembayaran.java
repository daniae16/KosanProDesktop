package com.kosanpro.view;

import com.kosanpro.dao.PembayaranDao;
import com.kosanpro.dao.SewaDao;
import com.kosanpro.model.Pembayaran;
import com.kosanpro.model.Sewa;
import com.kosanpro.util.FormatUtil;
import com.kosanpro.util.SessionManager;
import com.kosanpro.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.print.PrinterException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Form Transaksi Pembayaran Sewa Bulanan (UC-06).
 */
public class FrmPembayaran extends JDialog {
    private static final String[] NAMA_BULAN = {
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    private final SewaDao sewaDao = new SewaDao();
    private final PembayaranDao pembayaranDao = new PembayaranDao();
    private final Runnable onDataChanged;
    private Pembayaran pembayaranTerakhir;

    private final JComboBox<Sewa> cmbSewaAktif = new JComboBox<>();
    private final JComboBox<String> cmbBulan = new JComboBox<>(NAMA_BULAN);
    private final JComboBox<Integer> cmbTahun = new JComboBox<>();
    private final JTextField txtJumlahTagihan = new JTextField();
    private final JTextField txtSisaTagihan = new JTextField();

    private final JTextField txtTanggalBayar = new JTextField(FormatUtil.dateIso(LocalDate.now()));
    private final JTextField txtJumlahBayar = new JTextField();
    private final JComboBox<String> cmbMetode = new JComboBox<>(new String[]{"tunai", "transfer"});

    private final DefaultTableModel tblModel = new DefaultTableModel(
            new Object[]{"Periode", "Tgl Bayar", "Tagihan", "Dibayar", "Metode", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblRiwayat = new JTable(tblModel);
    private List<Pembayaran> riwayatSewa;

    public FrmPembayaran(Frame owner, Runnable onDataChanged) {
        super(owner, "KosanPro Desktop - Pembayaran Sewa (Transaksi)", true);
        this.onDataChanged = onDataChanged;
        setSize(920, 590);
        initComponents();
        if (!Boolean.getBoolean("kosanpro.skipInitLoad")) {
            muatSewaAktif();
        }
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(FormatUtil.BG_LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        LocalDate now = LocalDate.now();
        cmbBulan.setSelectedIndex(now.getMonthValue() - 1);
        for (int y = now.getYear() - 1; y <= now.getYear() + 2; y++) {
            cmbTahun.addItem(y);
        }
        cmbTahun.setSelectedItem(now.getYear());
        txtJumlahTagihan.setEditable(false);
        txtJumlahTagihan.setBackground(new Color(241, 245, 249));
        txtSisaTagihan.setEditable(false);
        txtSisaTagihan.setBackground(new Color(241, 245, 249));

        JPanel topCards = new JPanel(new GridLayout(1, 2, 12, 0));
        topCards.setOpaque(false);

        // Panel Kiri: Data Tagihan
        JPanel leftCard = new JPanel(new GridBagLayout());
        leftCard.setBackground(Color.WHITE);
        leftCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FormatUtil.BORDER_GRAY),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));
        GridBagConstraints gl = new GridBagConstraints();
        gl.fill = GridBagConstraints.HORIZONTAL;
        gl.weightx = 1.0;
        gl.gridx = 0;

        JLabel lblKiri = new JLabel("Data Tagihan");
        lblKiri.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblKiri.setForeground(FormatUtil.NAVY);
        gl.gridy = 0;
        gl.insets = new Insets(0, 4, 8, 4);
        leftCard.add(lblKiri, gl);

        addField(leftCard, gl, 1, "Sewa Aktif (Kamar - Penyewa) *", cmbSewaAktif);

        JPanel periodePanel = new JPanel(new GridLayout(1, 2, 8, 0));
        periodePanel.setOpaque(false);
        periodePanel.add(cmbBulan);
        periodePanel.add(cmbTahun);
        addField(leftCard, gl, 3, "Periode Tagihan *", periodePanel);
        addField(leftCard, gl, 5, "Jumlah Tagihan (Rp)", txtJumlahTagihan);
        addField(leftCard, gl, 7, "Sisa Tagihan Periode Ini (Rp)", txtSisaTagihan);

        // Panel Kanan: Data Pembayaran
        JPanel rightCard = new JPanel(new GridBagLayout());
        rightCard.setBackground(Color.WHITE);
        rightCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FormatUtil.BORDER_GRAY),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));
        GridBagConstraints gr = new GridBagConstraints();
        gr.fill = GridBagConstraints.HORIZONTAL;
        gr.weightx = 1.0;
        gr.gridx = 0;

        JLabel lblKanan = new JLabel("Data Pembayaran");
        lblKanan.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblKanan.setForeground(FormatUtil.NAVY);
        gr.gridy = 0;
        gr.insets = new Insets(0, 4, 8, 4);
        rightCard.add(lblKanan, gr);

        addField(rightCard, gr, 1, "Tanggal Bayar (YYYY-MM-DD) *", txtTanggalBayar);
        addField(rightCard, gr, 3, "Jumlah Bayar (Rp) *", txtJumlahBayar);
        addField(rightCard, gr, 5, "Metode Bayar", cmbMetode);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 12));
        btnPanel.setOpaque(false);
        JButton btnSimpan = FormatUtil.accentButton("Simpan", FormatUtil.TEAL);
        JButton btnCetak = FormatUtil.primaryButton("Cetak Bukti");
        JButton btnBatal = FormatUtil.accentButton("Batal", new Color(100, 116, 139));
        btnPanel.add(btnSimpan);
        btnPanel.add(btnCetak);
        btnPanel.add(btnBatal);
        gr.gridy = 7;
        gr.weighty = 1.0;
        gr.anchor = GridBagConstraints.NORTH;
        rightCard.add(btnPanel, gr);

        topCards.add(leftCard);
        topCards.add(rightCard);
        root.add(topCards, BorderLayout.NORTH);

        JPanel bottomCard = new JPanel(new BorderLayout(0, 8));
        bottomCard.setBackground(Color.WHITE);
        bottomCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FormatUtil.BORDER_GRAY),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        JLabel lblRiwayat = new JLabel("Riwayat Pembayaran Penyewa Terpilih");
        lblRiwayat.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblRiwayat.setForeground(FormatUtil.NAVY);
        bottomCard.add(lblRiwayat, BorderLayout.NORTH);

        FormatUtil.styleTable(tblRiwayat);
        bottomCard.add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);
        root.add(bottomCard, BorderLayout.CENTER);

        setContentPane(root);

        cmbSewaAktif.addActionListener(e -> perbaruiInfoTagihan());
        cmbBulan.addActionListener(e -> perbaruiInfoTagihan());
        cmbTahun.addActionListener(e -> perbaruiInfoTagihan());
        btnSimpan.addActionListener(e -> simpanPembayaran());
        btnCetak.addActionListener(e -> tampilkanBukti());
        btnBatal.addActionListener(e -> dispose());
        tblRiwayat.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblRiwayat.getSelectedRow() >= 0 && riwayatSewa != null) {
                int idx = tblRiwayat.getSelectedRow();
                if (idx < riwayatSewa.size()) {
                    pembayaranTerakhir = riwayatSewa.get(idx);
                }
            }
        });
    }

    private void addField(JPanel panel, GridBagConstraints g, int row, String label, Component comp) {
        g.gridy = row;
        g.insets = new Insets(4, 4, 2, 4);
        panel.add(new JLabel(label), g);
        g.gridy = row + 1;
        g.insets = new Insets(0, 4, 6, 4);
        panel.add(comp, g);
    }

    private void muatSewaAktif() {
        try {
            cmbSewaAktif.removeAllItems();
            for (Sewa s : sewaDao.findSewaAktif()) {
                cmbSewaAktif.addItem(s);
            }
            perbaruiInfoTagihan();
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memuat daftar sewa aktif: " + ex.getMessage());
        }
    }

    private LocalDate getSelectedPeriode() {
        int bulan = cmbBulan.getSelectedIndex() + 1;
        Integer tahun = (Integer) cmbTahun.getSelectedItem();
        if (tahun == null) {
            tahun = LocalDate.now().getYear();
        }
        return LocalDate.of(tahun, bulan, 1);
    }

    private void perbaruiInfoTagihan() {
        Sewa s = (Sewa) cmbSewaAktif.getSelectedItem();
        if (s == null) {
            txtJumlahTagihan.setText("");
            txtSisaTagihan.setText("");
            tblModel.setRowCount(0);
            return;
        }
        try {
            LocalDate periode = getSelectedPeriode();
            Pembayaran existing = pembayaranDao.findBySewaAndPeriode(s.getIdSewa(), periode);
            BigDecimal tagihan = existing != null ? existing.getJumlahTagihan() : s.getHargaDisepakati();
            BigDecimal sisa = existing != null ? existing.getSisaTagihan() : s.getHargaDisepakati();
            txtJumlahTagihan.setText(FormatUtil.rupiah(tagihan));
            txtSisaTagihan.setText(FormatUtil.rupiah(sisa));
            txtJumlahBayar.setText(FormatUtil.plainNumber(sisa));

            riwayatSewa = pembayaranDao.findBySewa(s.getIdSewa());
            tblModel.setRowCount(0);
            for (Pembayaran pb : riwayatSewa) {
                tblModel.addRow(new Object[]{
                    FormatUtil.periodeDisplay(pb.getPeriode()),
                    FormatUtil.dateDisplay(pb.getTanggalBayar()),
                    FormatUtil.rupiah(pb.getJumlahTagihan()),
                    FormatUtil.rupiah(pb.getJumlahBayar()),
                    pb.getMetodeBayar() == null ? "-" : pb.getMetodeBayar().toUpperCase(),
                    pb.getStatusBayar().toUpperCase()
                });
            }
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memuat riwayat pembayaran: " + ex.getMessage());
        }
    }

    private void simpanPembayaran() {
        try {
            Sewa s = (Sewa) cmbSewaAktif.getSelectedItem();
            if (s == null) {
                throw new IllegalArgumentException("Pilih sewa aktif terlebih dahulu.");
            }
            LocalDate tglBayar = ValidationUtil.parseIsoDate(txtTanggalBayar.getText(), "Tanggal Bayar");
            BigDecimal jumlahBayar = ValidationUtil.parsePositiveDecimal(txtJumlahBayar.getText(), "Jumlah Bayar");
            String metode = (String) cmbMetode.getSelectedItem();
            int idPengguna = SessionManager.getCurrentUser() != null
                    ? SessionManager.getCurrentUser().getIdPengguna() : 1;

            pembayaranTerakhir = pembayaranDao.simpanPembayaran(
                    s.getIdSewa(), idPengguna, getSelectedPeriode(), jumlahBayar, tglBayar, metode);

            perbaruiInfoTagihan();
            if (onDataChanged != null) onDataChanged.run();

            if (FormatUtil.confirm(this, "Pembayaran berhasil disimpan dengan status "
                    + pembayaranTerakhir.getStatusBayar().toUpperCase()
                    + ". Apakah Anda ingin mencetak bukti pembayaran?")) {
                tampilkanBukti();
            }
        } catch (IllegalArgumentException ex) {
            FormatUtil.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Penyimpanan dibatalkan (rollback): " + ex.getMessage());
        }
    }

    private void tampilkanBukti() {
        if (pembayaranTerakhir == null) {
            FormatUtil.showError(this, "Simpan atau pilih salah satu baris riwayat pembayaran untuk dicetak.");
            return;
        }
        String struk = ""
                + "================================================\n"
                + "            KONTRAKAN ABAH - KUNINGAN           \n"
                + "        BUKTI PEMBAYARAN SEWA KAMAR KOS         \n"
                + "================================================\n"
                + "No. Pembayaran : #" + pembayaranTerakhir.getIdPembayaran() + "\n"
                + "Nomor Kamar    : " + pembayaranTerakhir.getNomorKamar() + "\n"
                + "Nama Penyewa   : " + pembayaranTerakhir.getNamaPenyewa() + "\n"
                + "Periode Sewa   : " + FormatUtil.periodeDisplay(pembayaranTerakhir.getPeriode()) + "\n"
                + "Tanggal Bayar  : " + FormatUtil.dateDisplay(pembayaranTerakhir.getTanggalBayar()) + "\n"
                + "Metode Bayar   : " + (pembayaranTerakhir.getMetodeBayar() == null ? "-" : pembayaranTerakhir.getMetodeBayar().toUpperCase()) + "\n"
                + "------------------------------------------------\n"
                + "Jumlah Tagihan : " + FormatUtil.rupiah(pembayaranTerakhir.getJumlahTagihan()) + "\n"
                + "Jumlah Dibayar : " + FormatUtil.rupiah(pembayaranTerakhir.getJumlahBayar()) + "\n"
                + "Sisa Tagihan   : " + FormatUtil.rupiah(pembayaranTerakhir.getSisaTagihan()) + "\n"
                + "Status         : " + pembayaranTerakhir.getStatusBayar().toUpperCase() + "\n"
                + "------------------------------------------------\n"
                + "Dicatat oleh   : " + pembayaranTerakhir.getNamaPengguna() + "\n"
                + "================================================\n";

        JTextArea area = new JTextArea(struk, 17, 48);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        area.setEditable(false);

        JDialog dlg = new JDialog(this, "Pratinjau Bukti Pembayaran", true);
        dlg.setLayout(new BorderLayout(8, 8));
        dlg.add(new JScrollPane(area), BorderLayout.CENTER);
        JPanel pBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnPrint = FormatUtil.primaryButton("Cetak");
        JButton btnTutup = FormatUtil.accentButton("Tutup", new Color(100, 116, 139));
        btnPrint.addActionListener(ev -> {
            try {
                area.print();
            } catch (PrinterException ex) {
                FormatUtil.showError(dlg, "Gagal mencetak: " + ex.getMessage());
            }
        });
        btnTutup.addActionListener(ev -> dlg.dispose());
        pBtn.add(btnPrint);
        pBtn.add(btnTutup);
        dlg.add(pBtn, BorderLayout.SOUTH);
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }
}
