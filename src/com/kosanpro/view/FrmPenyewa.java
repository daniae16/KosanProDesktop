package com.kosanpro.view;

import com.kosanpro.dao.PenyewaDao;
import com.kosanpro.model.Penyewa;
import com.kosanpro.util.FormatUtil;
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
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Form Data Master Penyewa (CRUD + Pencarian).
 */
public class FrmPenyewa extends JDialog {
    private final PenyewaDao penyewaDao = new PenyewaDao();
    private final Runnable onDataChanged;
    private List<Penyewa> daftarPenyewa;
    private Integer selectedId = null;

    private final JTextField txtNama = new JTextField(18);
    private final JTextField txtNoKtp = new JTextField(18);
    private final JTextField txtNoHp = new JTextField(18);
    private final JTextField txtAlamat = new JTextField(18);
    private final JTextField txtPekerjaan = new JTextField(18);
    private final JTextField txtDarurat = new JTextField(18);
    private final JTextField txtTglDaftar = new JTextField(FormatUtil.dateIso(LocalDate.now()), 18);
    private final JTextField txtCari = new JTextField(20);

    private final DefaultTableModel tblModel = new DefaultTableModel(
            new Object[]{"ID", "Nama Penyewa", "No. KTP", "No. HP", "Pekerjaan", "Tgl Daftar"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblPenyewa = new JTable(tblModel);

    public FrmPenyewa(Frame owner, Runnable onDataChanged) {
        super(owner, "KosanPro Desktop - Data Penyewa (Master)", true);
        this.onDataChanged = onDataChanged;
        setSize(960, 560);
        initComponents();
        muatData("");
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

        JLabel lblJudul = new JLabel("Form Data Penyewa");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblJudul.setForeground(FormatUtil.NAVY);
        g.gridy = 0;
        formPanel.add(lblJudul, g);

        addField(formPanel, g, 1, "Nama Lengkap *", txtNama);
        addField(formPanel, g, 3, "No. KTP (16 digit) *", txtNoKtp);
        addField(formPanel, g, 5, "No. HP *", txtNoHp);
        addField(formPanel, g, 7, "Alamat Asal", txtAlamat);
        addField(formPanel, g, 9, "Pekerjaan", txtPekerjaan);
        addField(formPanel, g, 11, "Kontak Darurat", txtDarurat);
        addField(formPanel, g, 13, "Tanggal Daftar (YYYY-MM-DD) *", txtTglDaftar);

        JPanel btnForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        btnForm.setOpaque(false);
        JButton btnTambah = FormatUtil.primaryButton("Tambah");
        JButton btnSimpan = FormatUtil.accentButton("Simpan", FormatUtil.TEAL);
        JButton btnBersihkan = FormatUtil.accentButton("Bersihkan", new Color(100, 116, 139));
        btnForm.add(btnTambah);
        btnForm.add(btnSimpan);
        btnForm.add(btnBersihkan);
        g.gridy = 15;
        g.weighty = 1.0;
        g.anchor = GridBagConstraints.NORTH;
        formPanel.add(btnForm, g);

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FormatUtil.BORDER_GRAY),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Cari:"));
        searchPanel.add(txtCari);
        JButton btnCari = FormatUtil.primaryButton("Cari");
        JButton btnReset = FormatUtil.accentButton("Semua", new Color(100, 116, 139));
        searchPanel.add(btnCari);
        searchPanel.add(btnReset);
        rightPanel.add(searchPanel, BorderLayout.NORTH);

        FormatUtil.styleTable(tblPenyewa);
        tblPenyewa.getColumnModel().getColumn(0).setMaxWidth(45);
        rightPanel.add(new JScrollPane(tblPenyewa), BorderLayout.CENTER);

        JPanel actionBottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actionBottom.setOpaque(false);
        JButton btnUbah = FormatUtil.accentButton("Ubah Terpilih", FormatUtil.ORANGE);
        JButton btnHapus = FormatUtil.accentButton("Hapus", FormatUtil.DANGER);
        actionBottom.add(btnUbah);
        actionBottom.add(btnHapus);
        rightPanel.add(actionBottom, BorderLayout.SOUTH);

        root.add(formPanel, BorderLayout.WEST);
        root.add(rightPanel, BorderLayout.CENTER);
        setContentPane(root);

        btnTambah.addActionListener(e -> tambahBaru());
        btnSimpan.addActionListener(e -> simpan());
        btnBersihkan.addActionListener(e -> bersihkanForm());
        btnCari.addActionListener(e -> muatData(txtCari.getText()));
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            muatData("");
        });
        txtCari.addActionListener(e -> muatData(txtCari.getText()));
        btnUbah.addActionListener(e -> pilihUntukUbah());
        btnHapus.addActionListener(e -> hapus());
        tblPenyewa.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPenyewa.getSelectedRow() >= 0) {
                pilihUntukUbah();
            }
        });
    }

    private void addField(JPanel panel, GridBagConstraints g, int row, String label, Component comp) {
        g.gridy = row;
        g.insets = new Insets(4, 4, 1, 4);
        panel.add(new JLabel(label), g);
        g.gridy = row + 1;
        g.insets = new Insets(0, 4, 3, 4);
        panel.add(comp, g);
    }

    private void muatData(String keyword) {
        try {
            daftarPenyewa = penyewaDao.findAll(keyword);
            tblModel.setRowCount(0);
            for (Penyewa p : daftarPenyewa) {
                tblModel.addRow(new Object[]{
                    p.getIdPenyewa(),
                    p.getNamaPenyewa(),
                    p.getNoKtp(),
                    p.getNoHp(),
                    p.getPekerjaan() == null ? "" : p.getPekerjaan(),
                    FormatUtil.dateDisplay(p.getTanggalDaftar())
                });
            }
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memuat data penyewa: " + ex.getMessage());
        }
    }

    private Penyewa buildFromForm() {
        String nama = txtNama.getText().trim();
        String ktp = txtNoKtp.getText().trim();
        String hp = txtNoHp.getText().trim();
        ValidationUtil.requireNotBlank(nama, "Nama Penyewa");
        ValidationUtil.requireDigitsLength(ktp, "No. KTP", 16, 16);
        ValidationUtil.requireDigitsLength(hp, "No. HP", 10, 15);
        LocalDate tglDaftar = ValidationUtil.parseIsoDate(txtTglDaftar.getText(), "Tanggal Daftar");

        Penyewa p = new Penyewa();
        if (selectedId != null) {
            p.setIdPenyewa(selectedId);
        }
        p.setNamaPenyewa(nama);
        p.setNoKtp(ktp);
        p.setNoHp(hp);
        p.setAlamatAsal(txtAlamat.getText().trim());
        p.setPekerjaan(txtPekerjaan.getText().trim());
        p.setKontakDarurat(txtDarurat.getText().trim());
        p.setTanggalDaftar(tglDaftar);
        return p;
    }

    private void tambahBaru() {
        try {
            selectedId = null;
            penyewaDao.insert(buildFromForm());
            FormatUtil.showInfo(this, "Data penyewa berhasil ditambahkan.");
            bersihkanForm();
            muatData(txtCari.getText());
            notifyParent();
        } catch (IllegalArgumentException ex) {
            FormatUtil.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal menyimpan penyewa: " + ex.getMessage());
        }
    }

    private void simpan() {
        if (selectedId == null) {
            tambahBaru();
            return;
        }
        try {
            penyewaDao.update(buildFromForm());
            FormatUtil.showInfo(this, "Data penyewa berhasil diperbarui.");
            bersihkanForm();
            muatData(txtCari.getText());
            notifyParent();
        } catch (IllegalArgumentException ex) {
            FormatUtil.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memperbarui penyewa: " + ex.getMessage());
        }
    }

    private void pilihUntukUbah() {
        int row = tblPenyewa.getSelectedRow();
        if (row < 0 || daftarPenyewa == null || row >= daftarPenyewa.size()) {
            return;
        }
        Penyewa p = daftarPenyewa.get(row);
        selectedId = p.getIdPenyewa();
        txtNama.setText(p.getNamaPenyewa());
        txtNoKtp.setText(p.getNoKtp());
        txtNoHp.setText(p.getNoHp());
        txtAlamat.setText(p.getAlamatAsal() == null ? "" : p.getAlamatAsal());
        txtPekerjaan.setText(p.getPekerjaan() == null ? "" : p.getPekerjaan());
        txtDarurat.setText(p.getKontakDarurat() == null ? "" : p.getKontakDarurat());
        txtTglDaftar.setText(FormatUtil.dateIso(p.getTanggalDaftar()));
    }

    private void hapus() {
        int row = tblPenyewa.getSelectedRow();
        if (row < 0 || daftarPenyewa == null || row >= daftarPenyewa.size()) {
            FormatUtil.showError(this, "Pilih data penyewa yang ingin dihapus.");
            return;
        }
        Penyewa p = daftarPenyewa.get(row);
        if (!FormatUtil.confirm(this, "Hapus data penyewa " + p.getNamaPenyewa() + "?")) {
            return;
        }
        try {
            penyewaDao.delete(p.getIdPenyewa());
            FormatUtil.showInfo(this, "Data penyewa berhasil dihapus.");
            bersihkanForm();
            muatData(txtCari.getText());
            notifyParent();
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Penyewa tidak dapat dihapus karena masih memiliki riwayat sewa: " + ex.getMessage());
        }
    }

    private void bersihkanForm() {
        selectedId = null;
        txtNama.setText("");
        txtNoKtp.setText("");
        txtNoHp.setText("");
        txtAlamat.setText("");
        txtPekerjaan.setText("");
        txtDarurat.setText("");
        txtTglDaftar.setText(FormatUtil.dateIso(LocalDate.now()));
        tblPenyewa.clearSelection();
    }

    private void notifyParent() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }
}
