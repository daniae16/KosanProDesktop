package com.kosanpro.view;

import com.kosanpro.dao.SewaDao;
import com.kosanpro.model.Sewa;
import com.kosanpro.util.FormatUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.print.PrinterException;
import java.sql.SQLException;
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
 * Form Laporan Riwayat Penghuni per Kamar atau Penyewa (khusus peran Pemilik).
 */
public class FrmLaporanRiwayat extends JDialog {
    private final SewaDao sewaDao = new SewaDao();
    private final JTextField txtCari = new JTextField(22);
    private final DefaultTableModel tblModel = new DefaultTableModel(
            new Object[]{"No", "No. Kamar", "Nama Penyewa", "No. HP", "Tgl Masuk", "Tgl Keluar", "Harga Sewa", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblData = new JTable(tblModel);

    public FrmLaporanRiwayat(Frame owner) {
        super(owner, "KosanPro Desktop - Laporan Riwayat Penghuni", true);
        setSize(900, 480);
        initComponents();
        muatData("");
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(FormatUtil.BG_LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createLineBorder(FormatUtil.BORDER_GRAY));
        top.add(new JLabel("Cari Kamar / Penyewa:"));
        top.add(txtCari);
        JButton btnCari = FormatUtil.primaryButton("Tampilkan");
        JButton btnCetak = FormatUtil.accentButton("Cetak", FormatUtil.TEAL);
        top.add(btnCari);
        top.add(btnCetak);
        root.add(top, BorderLayout.NORTH);

        FormatUtil.styleTable(tblData);
        tblData.getColumnModel().getColumn(0).setMaxWidth(45);
        root.add(new JScrollPane(tblData), BorderLayout.CENTER);

        setContentPane(root);
        btnCari.addActionListener(e -> muatData(txtCari.getText()));
        txtCari.addActionListener(e -> muatData(txtCari.getText()));
        btnCetak.addActionListener(e -> {
            try {
                tblData.print(JTable.PrintMode.FIT_WIDTH,
                        new java.text.MessageFormat("Laporan Riwayat Penghuni - Kontrakan Abah"), null);
            } catch (PrinterException ex) {
                FormatUtil.showError(this, "Gagal mencetak: " + ex.getMessage());
            }
        });
    }

    private void muatData(String keyword) {
        try {
            List<Sewa> list = sewaDao.findRiwayat(keyword);
            tblModel.setRowCount(0);
            int no = 1;
            for (Sewa s : list) {
                tblModel.addRow(new Object[]{
                    no++, s.getNomorKamar(), s.getNamaPenyewa(), s.getNoHpPenyewa(),
                    FormatUtil.dateDisplay(s.getTanggalMasuk()),
                    FormatUtil.dateDisplay(s.getTanggalKeluar()),
                    FormatUtil.rupiah(s.getHargaDisepakati()),
                    s.getStatusSewa().toUpperCase()
                });
            }
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memuat riwayat penghuni: " + ex.getMessage());
        }
    }
}
