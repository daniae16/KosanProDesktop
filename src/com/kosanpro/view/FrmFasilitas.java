package com.kosanpro.view;

import com.kosanpro.dao.FasilitasKerusakanDao;
import com.kosanpro.dao.KamarDao;
import com.kosanpro.model.FasilitasKerusakan;
import com.kosanpro.model.Kamar;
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
 * Form Pencatatan Fasilitas dan Laporan Kerusakan Kamar.
 */
public class FrmFasilitas extends JDialog {
    private final FasilitasKerusakanDao dao = new FasilitasKerusakanDao();
    private final KamarDao kamarDao = new KamarDao();
    private final Runnable onDataChanged;
    private List<FasilitasKerusakan> daftar;
    private Integer selectedId = null;

    private final JComboBox<Kamar> cmbKamar = new JComboBox<>();
    private final JTextField txtNama = new JTextField(18);
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"fasilitas", "kerusakan"});
    private final JComboBox<String> cmbKondisi = new JComboBox<>(new String[]{"baik", "rusak ringan", "rusak berat"});
    private final JTextField txtTgl = new JTextField(FormatUtil.dateIso(LocalDate.now()), 18);
    private final JTextField txtDeskripsi = new JTextField(18);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"menunggu", "diproses", "selesai"});
    private final JTextField txtBiaya = new JTextField("0", 18);
    private final JTextField txtCari = new JTextField(20);

    private final DefaultTableModel tblModel = new DefaultTableModel(
            new Object[]{"ID", "Kamar", "Fasilitas", "Jenis", "Kondisi", "Tgl Lapor", "Status", "Biaya"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblData = new JTable(tblModel);

    public FrmFasilitas(Frame owner, Runnable onDataChanged) {
        super(owner, "KosanPro Desktop - Fasilitas & Kerusakan", true);
        this.onDataChanged = onDataChanged;
        setSize(980, 580);
        initComponents();
        muatComboKamar();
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
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 4, 3, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.gridx = 0;

        JLabel lblJudul = new JLabel("Catatan Fasilitas / Kerusakan");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblJudul.setForeground(FormatUtil.NAVY);
        g.gridy = 0;
        formPanel.add(lblJudul, g);

        addField(formPanel, g, 1, "Kamar *", cmbKamar);
        addField(formPanel, g, 3, "Nama Fasilitas *", txtNama);
        addField(formPanel, g, 5, "Jenis Catatan", cmbJenis);
        addField(formPanel, g, 7, "Kondisi", cmbKondisi);
        addField(formPanel, g, 9, "Tanggal Lapor (YYYY-MM-DD) *", txtTgl);
        addField(formPanel, g, 11, "Deskripsi", txtDeskripsi);
        addField(formPanel, g, 13, "Status Perbaikan", cmbStatus);
        addField(formPanel, g, 15, "Biaya Perbaikan (Rp)", txtBiaya);

        JPanel btnForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        btnForm.setOpaque(false);
        JButton btnTambah = FormatUtil.primaryButton("Tambah");
        JButton btnSimpan = FormatUtil.accentButton("Simpan", FormatUtil.TEAL);
        JButton btnBersihkan = FormatUtil.accentButton("Bersihkan", new Color(100, 116, 139));
        btnForm.add(btnTambah);
        btnForm.add(btnSimpan);
        btnForm.add(btnBersihkan);
        g.gridy = 17;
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

        FormatUtil.styleTable(tblData);
        tblData.getColumnModel().getColumn(0).setMaxWidth(45);
        rightPanel.add(new JScrollPane(tblData), BorderLayout.CENTER);

        JPanel actionBottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actionBottom.setOpaque(false);
        JButton btnHapus = FormatUtil.accentButton("Hapus Terpilih", FormatUtil.DANGER);
        actionBottom.add(btnHapus);
        rightPanel.add(actionBottom, BorderLayout.SOUTH);

        root.add(formPanel, BorderLayout.WEST);
        root.add(rightPanel, BorderLayout.CENTER);
        setContentPane(root);

        btnTambah.addActionListener(e -> tambah());
        btnSimpan.addActionListener(e -> simpan());
        btnBersihkan.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> muatData(txtCari.getText()));
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            muatData("");
        });
        btnHapus.addActionListener(e -> hapus());
        tblData.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblData.getSelectedRow() >= 0) {
                pilih();
            }
        });
    }

    private void addField(JPanel panel, GridBagConstraints g, int row, String label, Component comp) {
        g.gridy = row;
        g.insets = new Insets(3, 4, 1, 4);
        panel.add(new JLabel(label), g);
        g.gridy = row + 1;
        g.insets = new Insets(0, 4, 3, 4);
        panel.add(comp, g);
    }

    private void muatComboKamar() {
        try {
            cmbKamar.removeAllItems();
            for (Kamar k : kamarDao.findAll("")) {
                cmbKamar.addItem(k);
            }
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memuat daftar kamar: " + ex.getMessage());
        }
    }

    private void muatData(String keyword) {
        try {
            daftar = dao.findAll(keyword);
            tblModel.setRowCount(0);
            for (FasilitasKerusakan fk : daftar) {
                tblModel.addRow(new Object[]{
                    fk.getIdLaporan(),
                    fk.getNomorKamar(),
                    fk.getNamaFasilitas(),
                    fk.getJenisCatatan(),
                    fk.getKondisi(),
                    FormatUtil.dateDisplay(fk.getTanggalLapor()),
                    fk.getStatusPerbaikan(),
                    FormatUtil.rupiah(fk.getBiayaPerbaikan())
                });
            }
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memuat catatan fasilitas: " + ex.getMessage());
        }
    }

    private FasilitasKerusakan buildFromForm() {
        Kamar kamar = (Kamar) cmbKamar.getSelectedItem();
        if (kamar == null) {
            throw new IllegalArgumentException("Pilih kamar terlebih dahulu.");
        }
        String nama = txtNama.getText().trim();
        ValidationUtil.requireNotBlank(nama, "Nama Fasilitas");
        LocalDate tgl = ValidationUtil.parseIsoDate(txtTgl.getText(), "Tanggal Lapor");
        BigDecimal biaya = ValidationUtil.parseNonNegativeDecimal(txtBiaya.getText(), "Biaya Perbaikan");

        FasilitasKerusakan fk = new FasilitasKerusakan();
        if (selectedId != null) {
            fk.setIdLaporan(selectedId);
        }
        fk.setIdKamar(kamar.getIdKamar());
        fk.setNamaFasilitas(nama);
        fk.setJenisCatatan((String) cmbJenis.getSelectedItem());
        fk.setKondisi((String) cmbKondisi.getSelectedItem());
        fk.setTanggalLapor(tgl);
        fk.setDeskripsi(txtDeskripsi.getText().trim());
        fk.setStatusPerbaikan((String) cmbStatus.getSelectedItem());
        fk.setBiayaPerbaikan(biaya);
        return fk;
    }

    private void tambah() {
        try {
            selectedId = null;
            dao.insert(buildFromForm());
            FormatUtil.showInfo(this, "Catatan fasilitas/kerusakan berhasil disimpan.");
            bersihkan();
            muatData(txtCari.getText());
            if (onDataChanged != null) onDataChanged.run();
        } catch (IllegalArgumentException ex) {
            FormatUtil.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal menyimpan catatan: " + ex.getMessage());
        }
    }

    private void simpan() {
        if (selectedId == null) {
            tambah();
            return;
        }
        try {
            dao.update(buildFromForm());
            FormatUtil.showInfo(this, "Catatan berhasil diperbarui.");
            bersihkan();
            muatData(txtCari.getText());
            if (onDataChanged != null) onDataChanged.run();
        } catch (IllegalArgumentException ex) {
            FormatUtil.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memperbarui catatan: " + ex.getMessage());
        }
    }

    private void pilih() {
        int row = tblData.getSelectedRow();
        if (row < 0 || daftar == null || row >= daftar.size()) {
            return;
        }
        FasilitasKerusakan fk = daftar.get(row);
        selectedId = fk.getIdLaporan();
        for (int i = 0; i < cmbKamar.getItemCount(); i++) {
            if (cmbKamar.getItemAt(i).getIdKamar() == fk.getIdKamar()) {
                cmbKamar.setSelectedIndex(i);
                break;
            }
        }
        txtNama.setText(fk.getNamaFasilitas());
        cmbJenis.setSelectedItem(fk.getJenisCatatan());
        cmbKondisi.setSelectedItem(fk.getKondisi());
        txtTgl.setText(FormatUtil.dateIso(fk.getTanggalLapor()));
        txtDeskripsi.setText(fk.getDeskripsi() == null ? "" : fk.getDeskripsi());
        cmbStatus.setSelectedItem(fk.getStatusPerbaikan());
        txtBiaya.setText(FormatUtil.plainNumber(fk.getBiayaPerbaikan()));
    }

    private void hapus() {
        int row = tblData.getSelectedRow();
        if (row < 0 || daftar == null || row >= daftar.size()) {
            FormatUtil.showError(this, "Pilih baris catatan yang ingin dihapus.");
            return;
        }
        FasilitasKerusakan fk = daftar.get(row);
        if (!FormatUtil.confirm(this, "Hapus catatan fasilitas " + fk.getNamaFasilitas() + "?")) {
            return;
        }
        try {
            dao.delete(fk.getIdLaporan());
            FormatUtil.showInfo(this, "Catatan berhasil dihapus.");
            bersihkan();
            muatData(txtCari.getText());
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal menghapus catatan: " + ex.getMessage());
        }
    }

    private void bersihkan() {
        selectedId = null;
        txtNama.setText("");
        txtTgl.setText(FormatUtil.dateIso(LocalDate.now()));
        txtDeskripsi.setText("");
        txtBiaya.setText("0");
        tblData.clearSelection();
    }
}
