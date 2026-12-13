package com.kosanpro.view;

import com.kosanpro.dao.PenggunaDao;
import com.kosanpro.model.Pengguna;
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
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Form Master Kelola Akun Pengguna (khusus peran Pemilik).
 */
public class FrmPengguna extends JDialog {
    private final PenggunaDao penggunaDao = new PenggunaDao();
    private List<Pengguna> daftarPengguna;
    private Integer selectedId = null;

    private final JTextField txtNama = new JTextField(18);
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JComboBox<String> cmbPeran = new JComboBox<>(new String[]{"pengelola", "pemilik"});
    private final JCheckBox chkAktif = new JCheckBox("Akun Aktif", true);
    private final JTextField txtCari = new JTextField(20);

    private final DefaultTableModel tblModel = new DefaultTableModel(
            new Object[]{"ID", "Nama Lengkap", "Username", "Peran", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblPengguna = new JTable(tblModel);

    public FrmPengguna(Frame owner) {
        super(owner, "KosanPro Desktop - Kelola Akun Pengguna (Master)", true);
        setSize(900, 490);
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

        JLabel lblJudul = new JLabel("Form Akun Pengguna");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblJudul.setForeground(FormatUtil.NAVY);
        g.gridy = 0;
        formPanel.add(lblJudul, g);

        addField(formPanel, g, 1, "Nama Lengkap *", txtNama);
        addField(formPanel, g, 3, "Username *", txtUsername);
        addField(formPanel, g, 5, "Kata Sandi (kosongkan jika tidak ubah)", txtPassword);
        addField(formPanel, g, 7, "Peran", cmbPeran);

        g.gridy = 9;
        chkAktif.setOpaque(false);
        formPanel.add(chkAktif, g);

        JPanel btnForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        btnForm.setOpaque(false);
        JButton btnTambah = FormatUtil.primaryButton("Tambah");
        JButton btnSimpan = FormatUtil.accentButton("Simpan", FormatUtil.TEAL);
        JButton btnBersihkan = FormatUtil.accentButton("Bersihkan", new Color(100, 116, 139));
        btnForm.add(btnTambah);
        btnForm.add(btnSimpan);
        btnForm.add(btnBersihkan);
        g.gridy = 10;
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

        FormatUtil.styleTable(tblPengguna);
        tblPengguna.getColumnModel().getColumn(0).setMaxWidth(45);
        rightPanel.add(new JScrollPane(tblPengguna), BorderLayout.CENTER);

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
        btnUbah.addActionListener(e -> pilihUntukUbah());
        btnHapus.addActionListener(e -> hapus());
        tblPengguna.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPengguna.getSelectedRow() >= 0) {
                pilihUntukUbah();
            }
        });
    }

    private void addField(JPanel panel, GridBagConstraints g, int row, String label, Component comp) {
        g.gridy = row;
        g.insets = new Insets(5, 4, 2, 4);
        panel.add(new JLabel(label), g);
        g.gridy = row + 1;
        g.insets = new Insets(0, 4, 4, 4);
        panel.add(comp, g);
    }

    private void muatData(String keyword) {
        try {
            daftarPengguna = penggunaDao.findAll(keyword);
            tblModel.setRowCount(0);
            for (Pengguna p : daftarPengguna) {
                tblModel.addRow(new Object[]{
                    p.getIdPengguna(),
                    p.getNamaLengkap(),
                    p.getUsername(),
                    p.getPeran(),
                    p.isAktif() ? "Aktif" : "Nonaktif"
                });
            }
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memuat akun pengguna: " + ex.getMessage());
        }
    }

    private Pengguna buildFromForm() {
        String nama = txtNama.getText().trim();
        String user = txtUsername.getText().trim();
        ValidationUtil.requireNotBlank(nama, "Nama Lengkap");
        ValidationUtil.requireNotBlank(user, "Username");
        Pengguna p = new Pengguna();
        if (selectedId != null) {
            p.setIdPengguna(selectedId);
        }
        p.setNamaLengkap(nama);
        p.setUsername(user);
        p.setPeran((String) cmbPeran.getSelectedItem());
        p.setAktif(chkAktif.isSelected());
        return p;
    }

    private void tambahBaru() {
        try {
            selectedId = null;
            String pwd = new String(txtPassword.getPassword());
            ValidationUtil.requireNotBlank(pwd, "Kata Sandi");
            if (pwd.length() < 6) {
                throw new IllegalArgumentException("Kata Sandi minimal terdiri dari 6 karakter.");
            }
            penggunaDao.insert(buildFromForm(), pwd);
            FormatUtil.showInfo(this, "Akun pengguna berhasil ditambahkan (kata sandi telah di-hash).");
            bersihkanForm();
            muatData(txtCari.getText());
        } catch (IllegalArgumentException ex) {
            FormatUtil.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal menambahkan akun: " + ex.getMessage());
        }
    }

    private void simpan() {
        if (selectedId == null) {
            tambahBaru();
            return;
        }
        try {
            String pwd = new String(txtPassword.getPassword());
            if (!pwd.trim().isEmpty() && pwd.length() < 6) {
                throw new IllegalArgumentException("Kata Sandi baru minimal terdiri dari 6 karakter.");
            }
            penggunaDao.update(buildFromForm(), pwd);
            FormatUtil.showInfo(this, "Akun pengguna berhasil diperbarui.");
            bersihkanForm();
            muatData(txtCari.getText());
        } catch (IllegalArgumentException ex) {
            FormatUtil.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memperbarui akun: " + ex.getMessage());
        }
    }

    private void pilihUntukUbah() {
        int row = tblPengguna.getSelectedRow();
        if (row < 0 || daftarPengguna == null || row >= daftarPengguna.size()) {
            return;
        }
        Pengguna p = daftarPengguna.get(row);
        selectedId = p.getIdPengguna();
        txtNama.setText(p.getNamaLengkap());
        txtUsername.setText(p.getUsername());
        txtPassword.setText("");
        cmbPeran.setSelectedItem(p.getPeran());
        chkAktif.setSelected(p.isAktif());
    }

    private void hapus() {
        int row = tblPengguna.getSelectedRow();
        if (row < 0 || daftarPengguna == null || row >= daftarPengguna.size()) {
            FormatUtil.showError(this, "Pilih akun yang ingin dihapus.");
            return;
        }
        Pengguna p = daftarPengguna.get(row);
        if (SessionManager.getCurrentUser() != null
                && SessionManager.getCurrentUser().getIdPengguna() == p.getIdPengguna()) {
            FormatUtil.showError(this, "Tidak dapat menghapus akun yang sedang digunakan untuk login.");
            return;
        }
        if (!FormatUtil.confirm(this, "Hapus akun pengguna " + p.getUsername() + "?")) {
            return;
        }
        try {
            penggunaDao.delete(p.getIdPengguna());
            FormatUtil.showInfo(this, "Akun pengguna berhasil dihapus.");
            bersihkanForm();
            muatData(txtCari.getText());
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Akun tidak dapat dihapus karena sudah mencatat pembayaran (nonaktifkan saja): " + ex.getMessage());
        }
    }

    private void bersihkanForm() {
        selectedId = null;
        txtNama.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        cmbPeran.setSelectedIndex(0);
        chkAktif.setSelected(true);
        tblPengguna.clearSelection();
    }
}
