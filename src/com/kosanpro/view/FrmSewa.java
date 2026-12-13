package com.kosanpro.view;

import com.kosanpro.dao.KamarDao;
import com.kosanpro.dao.PenyewaDao;
import com.kosanpro.dao.SewaDao;
import com.kosanpro.model.Kamar;
import com.kosanpro.model.Penyewa;
import com.kosanpro.model.Sewa;
import com.kosanpro.util.FormatUtil;
import com.kosanpro.util.SessionManager;
import com.kosanpro.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Form Transaksi Sewa Masuk dan Sewa Keluar.
 */
public class FrmSewa extends JDialog {
    private final SewaDao sewaDao = new SewaDao();
    private final KamarDao kamarDao = new KamarDao();
    private final PenyewaDao penyewaDao = new PenyewaDao();
    private final Runnable onDataChanged;
    private List<Sewa> daftarSewa;

    private final JComboBox<Kamar> cmbKamarKosong = new JComboBox<>();
    private final JComboBox<Penyewa> cmbPenyewa = new JComboBox<>();
    private final JTextField txtTglMasuk = new JTextField(FormatUtil.dateIso(LocalDate.now()), 18);
    private final JTextField txtTglJatuhTempo = new JTextField(String.valueOf(LocalDate.now().getDayOfMonth()), 18);
    private final JTextField txtHarga = new JTextField(18);
    private final JTextField txtDeposit = new JTextField("0", 18);

    private final JTextField txtCari = new JTextField(18);
    private final JComboBox<String> cmbFilterStatus = new JComboBox<>(new String[]{"semua", "aktif", "selesai"});
    private final JTextField txtTglKeluar = new JTextField(FormatUtil.dateIso(LocalDate.now()), 10);

    private final DefaultTableModel tblModel = new DefaultTableModel(
            new Object[]{"ID", "No. Kamar", "Nama Penyewa", "Tgl Masuk", "Tgl Keluar", "Jatuh Tempo", "Harga", "Deposit", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblSewa = new JTable(tblModel);

    public FrmSewa(Frame owner, Runnable onDataChanged) {
        super(owner, "KosanPro Desktop - Transaksi Sewa Masuk & Keluar", true);
        this.onDataChanged = onDataChanged;
        setSize(1020, 560);
        initComponents();
        muatCombo();
        muatData();
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(FormatUtil.BG_LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setPreferredSize(new Dimension(330, 0));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FormatUtil.BORDER_GRAY),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.gridx = 0;

        JLabel lblJudul = new JLabel("Catat Sewa Masuk");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblJudul.setForeground(FormatUtil.NAVY);
        g.gridy = 0;
        formPanel.add(lblJudul, g);

        addField(formPanel, g, 1, "Pilih Kamar Kosong *", cmbKamarKosong);
        addField(formPanel, g, 3, "Pilih Penyewa *", cmbPenyewa);
        addField(formPanel, g, 5, "Tanggal Masuk (YYYY-MM-DD) *", txtTglMasuk);
        addField(formPanel, g, 7, "Tanggal Jatuh Tempo (1-31) *", txtTglJatuhTempo);
        addField(formPanel, g, 9, "Harga Disepakati (Rp) *", txtHarga);
        addField(formPanel, g, 11, "Deposit (Rp)", txtDeposit);

        JButton btnSimpanMasuk = FormatUtil.accentButton("Simpan Sewa Masuk", FormatUtil.TEAL);
        g.gridy = 13;
        g.insets = new Insets(14, 4, 4, 4);
        g.weighty = 1.0;
        g.anchor = GridBagConstraints.NORTH;
        formPanel.add(btnSimpanMasuk, g);

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FormatUtil.BORDER_GRAY),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filterPanel.setOpaque(false);
        filterPanel.add(new JLabel("Cari:"));
        filterPanel.add(txtCari);
        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(cmbFilterStatus);
        JButton btnCari = FormatUtil.primaryButton("Tampilkan");
        filterPanel.add(btnCari);
        rightPanel.add(filterPanel, BorderLayout.NORTH);

        FormatUtil.styleTable(tblSewa);
        tblSewa.getColumnModel().getColumn(0).setMaxWidth(45);
        rightPanel.add(new JScrollPane(tblSewa), BorderLayout.CENTER);

        JPanel keluarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        keluarPanel.setOpaque(false);
        keluarPanel.add(new JLabel("Tanggal Keluar (YYYY-MM-DD):"));
        keluarPanel.add(txtTglKeluar);
        JButton btnSewaKeluar = FormatUtil.accentButton("Proses Sewa Keluar", FormatUtil.ORANGE);
        keluarPanel.add(btnSewaKeluar);
        rightPanel.add(keluarPanel, BorderLayout.SOUTH);

        root.add(formPanel, BorderLayout.WEST);
        root.add(rightPanel, BorderLayout.CENTER);
        setContentPane(root);

        cmbKamarKosong.addActionListener(e -> {
            Kamar k = (Kamar) cmbKamarKosong.getSelectedItem();
            if (k != null) {
                txtHarga.setText(FormatUtil.plainNumber(k.getHargaSewa()));
            }
        });
        btnSimpanMasuk.addActionListener(e -> simpanSewaMasuk());
        btnCari.addActionListener(e -> muatData());
        cmbFilterStatus.addActionListener(e -> muatData());
        btnSewaKeluar.addActionListener(e -> prosesSewaKeluar());
    }

    private void addField(JPanel panel, GridBagConstraints g, int row, String label, Component comp) {
        g.gridy = row;
        g.insets = new Insets(5, 4, 2, 4);
        panel.add(new JLabel(label), g);
        g.gridy = row + 1;
        g.insets = new Insets(0, 4, 4, 4);
        panel.add(comp, g);
    }

    private void muatCombo() {
        try {
            cmbKamarKosong.removeAllItems();
            for (Kamar k : kamarDao.findByStatus("kosong")) {
                cmbKamarKosong.addItem(k);
            }
            cmbPenyewa.removeAllItems();
            for (Penyewa p : penyewaDao.findAll("")) {
                cmbPenyewa.addItem(p);
            }
            Kamar first = (Kamar) cmbKamarKosong.getSelectedItem();
            if (first != null) {
                txtHarga.setText(FormatUtil.plainNumber(first.getHargaSewa()));
            } else {
                txtHarga.setText("");
            }
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memuat kamar/penyewa: " + ex.getMessage());
        }
    }

    private void muatData() {
        try {
            daftarSewa = sewaDao.findAll(txtCari.getText(), (String) cmbFilterStatus.getSelectedItem());
            tblModel.setRowCount(0);
            for (Sewa s : daftarSewa) {
                tblModel.addRow(new Object[]{
                    s.getIdSewa(),
                    s.getNomorKamar(),
                    s.getNamaPenyewa(),
                    FormatUtil.dateDisplay(s.getTanggalMasuk()),
                    FormatUtil.dateDisplay(s.getTanggalKeluar()),
                    "Tgl " + s.getTglJatuhTempo(),
                    FormatUtil.rupiah(s.getHargaDisepakati()),
                    FormatUtil.rupiah(s.getDeposit()),
                    s.getStatusSewa().toUpperCase()
                });
            }
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memuat data sewa: " + ex.getMessage());
        }
    }

    private void simpanSewaMasuk() {
        try {
            Kamar kamar = (Kamar) cmbKamarKosong.getSelectedItem();
            Penyewa penyewa = (Penyewa) cmbPenyewa.getSelectedItem();
            if (kamar == null) {
                throw new IllegalArgumentException("Tidak ada kamar kosong yang tersedia.");
            }
            if (penyewa == null) {
                throw new IllegalArgumentException("Pilih penyewa terlebih dahulu.");
            }
            LocalDate tglMasuk = ValidationUtil.parseIsoDate(txtTglMasuk.getText(), "Tanggal Masuk");
            int jatuhTempo = ValidationUtil.parseIntInRange(txtTglJatuhTempo.getText(), "Tanggal Jatuh Tempo", 1, 31);
            BigDecimal harga = ValidationUtil.parsePositiveDecimal(txtHarga.getText(), "Harga Disepakati");
            BigDecimal deposit = ValidationUtil.parseNonNegativeDecimal(txtDeposit.getText(), "Deposit");

            Sewa s = new Sewa();
            s.setIdKamar(kamar.getIdKamar());
            s.setIdPenyewa(penyewa.getIdPenyewa());
            s.setTanggalMasuk(tglMasuk);
            s.setTglJatuhTempo(jatuhTempo);
            s.setHargaDisepakati(harga);
            s.setDeposit(deposit);

            int idPengguna = SessionManager.getCurrentUser() != null
                    ? SessionManager.getCurrentUser().getIdPengguna() : 1;
            sewaDao.simpanSewaMasuk(s, idPengguna);
            FormatUtil.showInfo(this, "Transaksi sewa masuk berhasil disimpan. Status kamar otomatis menjadi TERISI.");
            muatCombo();
            muatData();
            if (onDataChanged != null) onDataChanged.run();
        } catch (IllegalArgumentException ex) {
            FormatUtil.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Transaksi dibatalkan (rollback): " + ex.getMessage());
        }
    }

    private void prosesSewaKeluar() {
        int row = tblSewa.getSelectedRow();
        if (row < 0 || daftarSewa == null || row >= daftarSewa.size()) {
            FormatUtil.showError(this, "Pilih baris sewa berstatus AKTIF pada tabel.");
            return;
        }
        Sewa s = daftarSewa.get(row);
        if (!"aktif".equalsIgnoreCase(s.getStatusSewa())) {
            FormatUtil.showError(this, "Transaksi sewa ini sudah berstatus SELESAI.");
            return;
        }
        try {
            LocalDate tglKeluar = ValidationUtil.parseIsoDate(txtTglKeluar.getText(), "Tanggal Keluar");
            if (!FormatUtil.confirm(this, "Proses sewa keluar untuk kamar " + s.getNomorKamar()
                    + " (" + s.getNamaPenyewa() + ")?")) {
                return;
            }
            sewaDao.prosesSewaKeluar(s.getIdSewa(), tglKeluar);
            FormatUtil.showInfo(this, "Sewa keluar berhasil diproses. Kamar kembali berstatus KOSONG.");
            muatCombo();
            muatData();
            if (onDataChanged != null) onDataChanged.run();
        } catch (IllegalArgumentException ex) {
            FormatUtil.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memproses sewa keluar (rollback): " + ex.getMessage());
        }
    }
}
