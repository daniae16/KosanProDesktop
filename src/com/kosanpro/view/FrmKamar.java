package com.kosanpro.view;

import com.kosanpro.dao.KamarDao;
import com.kosanpro.model.Kamar;
import com.kosanpro.util.FormatUtil;
import com.kosanpro.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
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
 * Form Data Master Kamar (CRUD + Pencarian).
 */
public class FrmKamar extends JDialog {
    private final KamarDao kamarDao = new KamarDao();
    private final Runnable onDataChanged;
    private List<Kamar> daftarKamar;
    private Integer selectedId = null;

    private final JTextField txtNomor = new JTextField(18);
    private final JTextField txtTipe = new JTextField(18);
    private final JTextField txtHarga = new JTextField(18);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"kosong", "terisi", "perbaikan"});
    private final JTextField txtKeterangan = new JTextField(18);
    private final JTextField txtCari = new JTextField(20);

    private final DefaultTableModel tblModel = new DefaultTableModel(
            new Object[]{"ID", "No. Kamar", "Tipe", "Harga Sewa", "Status", "Keterangan"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblKamar = new JTable(tblModel);

    public FrmKamar(Frame owner, Runnable onDataChanged) {
        super(owner, "KosanPro Desktop - Data Kamar (Master)", true);
        this.onDataChanged = onDataChanged;
        setSize(900, 500);
        initComponents();
        if (!Boolean.getBoolean("kosanpro.skipInitLoad")) {
            muatData("");
        }
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(FormatUtil.BG_LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setPreferredSize(new Dimension(320, 0));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FormatUtil.BORDER_GRAY),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.gridx = 0;

        JLabel lblJudul = new JLabel("Form Data Kamar");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblJudul.setForeground(FormatUtil.NAVY);
        g.gridy = 0;
        formPanel.add(lblJudul, g);

        addField(formPanel, g, 1, "Nomor Kamar *", txtNomor);
        addField(formPanel, g, 3, "Tipe Kamar *", txtTipe);
        addField(formPanel, g, 5, "Harga Sewa (Rp) *", txtHarga);
        addField(formPanel, g, 7, "Status Kamar", cmbStatus);
        addField(formPanel, g, 9, "Keterangan", txtKeterangan);

        JPanel btnForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        btnForm.setOpaque(false);
        JButton btnTambah = FormatUtil.primaryButton("Tambah");
        JButton btnSimpan = FormatUtil.accentButton("Simpan", FormatUtil.TEAL);
        JButton btnBersihkan = FormatUtil.accentButton("Bersihkan", new Color(100, 116, 139));
        btnForm.add(btnTambah);
        btnForm.add(btnSimpan);
        btnForm.add(btnBersihkan);
        g.gridy = 11;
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

        FormatUtil.styleTable(tblKamar);
        tblKamar.getColumnModel().getColumn(0).setMaxWidth(45);
        rightPanel.add(new JScrollPane(tblKamar), BorderLayout.CENTER);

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
        tblKamar.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblKamar.getSelectedRow() >= 0) {
                pilihUntukUbah();
            }
        });
    }

    private void addField(JPanel panel, GridBagConstraints g, int row, String label, java.awt.Component comp) {
        g.gridy = row;
        g.insets = new Insets(6, 4, 2, 4);
        panel.add(new JLabel(label), g);
        g.gridy = row + 1;
        g.insets = new Insets(0, 4, 4, 4);
        panel.add(comp, g);
    }

    private void muatData(String keyword) {
        try {
            daftarKamar = kamarDao.findAll(keyword);
            tblModel.setRowCount(0);
            for (Kamar k : daftarKamar) {
                tblModel.addRow(new Object[]{
                    k.getIdKamar(),
                    k.getNomorKamar(),
                    k.getTipeKamar(),
                    FormatUtil.rupiah(k.getHargaSewa()),
                    k.getStatusKamar(),
                    k.getKeterangan() == null ? "" : k.getKeterangan()
                });
            }
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memuat data kamar: " + ex.getMessage());
        }
    }

    private Kamar buildFromForm() {
        String nomor = txtNomor.getText().trim();
        String tipe = txtTipe.getText().trim();
        ValidationUtil.requireNotBlank(nomor, "Nomor Kamar");
        ValidationUtil.requireNotBlank(tipe, "Tipe Kamar");
        BigDecimal harga = ValidationUtil.parsePositiveDecimal(txtHarga.getText(), "Harga Sewa");

        Kamar k = new Kamar();
        if (selectedId != null) {
            k.setIdKamar(selectedId);
        }
        k.setNomorKamar(nomor);
        k.setTipeKamar(tipe);
        k.setHargaSewa(harga);
        k.setStatusKamar((String) cmbStatus.getSelectedItem());
        k.setKeterangan(txtKeterangan.getText().trim());
        return k;
    }

    private void tambahBaru() {
        try {
            selectedId = null;
            Kamar k = buildFromForm();
            kamarDao.insert(k);
            FormatUtil.showInfo(this, "Data kamar berhasil ditambahkan.");
            bersihkanForm();
            muatData(txtCari.getText());
            notifyParent();
        } catch (IllegalArgumentException ex) {
            FormatUtil.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal menyimpan kamar: " + ex.getMessage());
        }
    }

    private void simpan() {
        if (selectedId == null) {
            tambahBaru();
            return;
        }
        try {
            Kamar k = buildFromForm();
            kamarDao.update(k);
            FormatUtil.showInfo(this, "Data kamar berhasil diperbarui.");
            bersihkanForm();
            muatData(txtCari.getText());
            notifyParent();
        } catch (IllegalArgumentException ex) {
            FormatUtil.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memperbarui kamar: " + ex.getMessage());
        }
    }

    private void pilihUntukUbah() {
        int row = tblKamar.getSelectedRow();
        if (row < 0 || daftarKamar == null || row >= daftarKamar.size()) {
            return;
        }
        Kamar k = daftarKamar.get(row);
        selectedId = k.getIdKamar();
        txtNomor.setText(k.getNomorKamar());
        txtTipe.setText(k.getTipeKamar());
        txtHarga.setText(FormatUtil.plainNumber(k.getHargaSewa()));
        cmbStatus.setSelectedItem(k.getStatusKamar());
        txtKeterangan.setText(k.getKeterangan() == null ? "" : k.getKeterangan());
    }

    private void hapus() {
        int row = tblKamar.getSelectedRow();
        if (row < 0 || daftarKamar == null || row >= daftarKamar.size()) {
            FormatUtil.showError(this, "Pilih data kamar yang ingin dihapus terlebih dahulu.");
            return;
        }
        Kamar k = daftarKamar.get(row);
        if (!FormatUtil.confirm(this, "Hapus data kamar " + k.getNomorKamar() + "?")) {
            return;
        }
        try {
            kamarDao.delete(k.getIdKamar());
            FormatUtil.showInfo(this, "Data kamar berhasil dihapus.");
            bersihkanForm();
            muatData(txtCari.getText());
            notifyParent();
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Kamar tidak dapat dihapus karena masih memiliki riwayat sewa/fasilitas: " + ex.getMessage());
        }
    }

    private void bersihkanForm() {
        selectedId = null;
        txtNomor.setText("");
        txtTipe.setText("");
        txtHarga.setText("");
        cmbStatus.setSelectedIndex(0);
        txtKeterangan.setText("");
        tblKamar.clearSelection();
    }

    private void notifyParent() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }
}
