package com.kosanpro.view;

import com.kosanpro.dao.KamarDao;
import com.kosanpro.model.Kamar;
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
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Form Laporan Ketersediaan Kamar.
 */
public class FrmLaporanKetersediaan extends JDialog {
    private final KamarDao kamarDao = new KamarDao();
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"semua", "kosong", "terisi", "perbaikan"});
    private final JLabel lblRingkasan = new JLabel();
    private final DefaultTableModel tblModel = new DefaultTableModel(
            new Object[]{"No", "No. Kamar", "Tipe Kamar", "Harga Sewa", "Status", "Keterangan"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblData = new JTable(tblModel);

    public FrmLaporanKetersediaan(Frame owner) {
        super(owner, "KosanPro Desktop - Laporan Ketersediaan Kamar", true);
        setSize(820, 480);
        initComponents();
        muatData();
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(FormatUtil.BG_LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createLineBorder(FormatUtil.BORDER_GRAY));
        top.add(new JLabel("Filter Status Kamar:"));
        top.add(cmbStatus);
        JButton btnTampil = FormatUtil.primaryButton("Tampilkan");
        top.add(btnTampil);
        root.add(top, BorderLayout.NORTH);

        FormatUtil.styleTable(tblData);
        tblData.getColumnModel().getColumn(0).setMaxWidth(45);
        root.add(new JScrollPane(tblData), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Color.WHITE);
        bottom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FormatUtil.BORDER_GRAY),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        bottom.add(lblRingkasan, BorderLayout.WEST);
        JButton btnCetak = FormatUtil.primaryButton("Cetak Tabel");
        bottom.add(btnCetak, BorderLayout.EAST);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
        btnTampil.addActionListener(e -> muatData());
        cmbStatus.addActionListener(e -> muatData());
        btnCetak.addActionListener(e -> {
            try {
                tblData.print(JTable.PrintMode.FIT_WIDTH,
                        new java.text.MessageFormat("Laporan Ketersediaan Kamar - Kontrakan Abah"), null);
            } catch (PrinterException ex) {
                FormatUtil.showError(this, "Gagal mencetak laporan: " + ex.getMessage());
            }
        });
    }

    private void muatData() {
        try {
            String status = (String) cmbStatus.getSelectedItem();
            List<Kamar> list = "semua".equals(status) ? kamarDao.findAll("") : kamarDao.findByStatus(status);
            tblModel.setRowCount(0);
            int no = 1;
            for (Kamar k : list) {
                tblModel.addRow(new Object[]{
                    no++, k.getNomorKamar(), k.getTipeKamar(),
                    FormatUtil.rupiah(k.getHargaSewa()), k.getStatusKamar().toUpperCase(),
                    k.getKeterangan() == null ? "" : k.getKeterangan()
                });
            }
            int[] sum = kamarDao.countSummary();
            lblRingkasan.setText("Total: " + sum[0] + " kamar | Terisi: " + sum[1]
                    + " | Kosong: " + sum[2] + " | Perbaikan: " + sum[3]);
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memuat laporan ketersediaan: " + ex.getMessage());
        }
    }
}
