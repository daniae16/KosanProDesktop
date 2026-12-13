package com.kosanpro.view;

import com.kosanpro.dao.PembayaranDao;
import com.kosanpro.model.Pembayaran;
import com.kosanpro.util.FormatUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.print.PrinterException;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Form Laporan Pembayaran Sewa Bulanan (khusus peran Pemilik).
 */
public class FrmLaporanPembayaran extends JDialog {
    private static final String[] BULAN_OPTS = {
        "Semua Bulan", "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    private final PembayaranDao pembayaranDao = new PembayaranDao();
    private final JComboBox<String> cmbBulan = new JComboBox<>(BULAN_OPTS);
    private final JComboBox<String> cmbTahun = new JComboBox<>();
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"semua", "belum", "sebagian", "lunas"});
    private final JLabel lblTotal = new JLabel();
    private List<Pembayaran> dataLaporan;

    private final DefaultTableModel tblModel = new DefaultTableModel(
            new Object[]{"No", "No. Kamar", "Nama Penyewa", "Periode", "Tagihan", "Dibayar", "Sisa", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblData = new JTable(tblModel);

    public FrmLaporanPembayaran(Frame owner) {
        super(owner, "KosanPro Desktop - Laporan Pembayaran Sewa Bulanan", true);
        setSize(920, 520);
        initComponents();
        muatData();
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(FormatUtil.BG_LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        cmbTahun.addItem("Semua Tahun");
        int yr = LocalDate.now().getYear();
        for (int y = yr - 2; y <= yr + 1; y++) {
            cmbTahun.addItem(String.valueOf(y));
        }

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createLineBorder(FormatUtil.BORDER_GRAY));
        top.add(new JLabel("Bulan:"));
        top.add(cmbBulan);
        top.add(new JLabel("Tahun:"));
        top.add(cmbTahun);
        top.add(new JLabel("Status:"));
        top.add(cmbStatus);
        JButton btnTampilkan = FormatUtil.primaryButton("Tampilkan");
        top.add(btnTampilkan);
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
        bottom.add(lblTotal, BorderLayout.WEST);
        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightBtns.setOpaque(false);
        JButton btnCetak = FormatUtil.primaryButton("Cetak");
        JButton btnCsv = FormatUtil.accentButton("Ekspor CSV", FormatUtil.TEAL);
        rightBtns.add(btnCetak);
        rightBtns.add(btnCsv);
        bottom.add(rightBtns, BorderLayout.EAST);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
        btnTampilkan.addActionListener(e -> muatData());
        btnCetak.addActionListener(e -> {
            try {
                tblData.print(JTable.PrintMode.FIT_WIDTH,
                        new java.text.MessageFormat("Laporan Pembayaran Sewa - Kontrakan Abah"), null);
            } catch (PrinterException ex) {
                FormatUtil.showError(this, "Gagal mencetak: " + ex.getMessage());
            }
        });
        btnCsv.addActionListener(e -> eksporCsv());
    }

    private void muatData() {
        try {
            int bulan = cmbBulan.getSelectedIndex();
            int tahun = cmbTahun.getSelectedIndex() == 0 ? 0 : Integer.parseInt((String) cmbTahun.getSelectedItem());
            String status = (String) cmbStatus.getSelectedItem();

            dataLaporan = pembayaranDao.findLaporan(bulan, tahun, status);
            tblModel.setRowCount(0);
            BigDecimal sumTagihan = BigDecimal.ZERO;
            BigDecimal sumBayar = BigDecimal.ZERO;
            BigDecimal sumTunggakan = BigDecimal.ZERO;
            int no = 1;
            for (Pembayaran p : dataLaporan) {
                tblModel.addRow(new Object[]{
                    no++,
                    p.getNomorKamar(),
                    p.getNamaPenyewa(),
                    FormatUtil.periodeDisplay(p.getPeriode()),
                    FormatUtil.rupiah(p.getJumlahTagihan()),
                    FormatUtil.rupiah(p.getJumlahBayar()),
                    FormatUtil.rupiah(p.getSisaTagihan()),
                    p.getStatusBayar().toUpperCase()
                });
                sumTagihan = sumTagihan.add(p.getJumlahTagihan());
                sumBayar = sumBayar.add(p.getJumlahBayar());
                sumTunggakan = sumTunggakan.add(p.getSisaTagihan());
            }
            lblTotal.setText("Total Tagihan: " + FormatUtil.rupiah(sumTagihan)
                    + "  |  Total Terbayar: " + FormatUtil.rupiah(sumBayar)
                    + "  |  Total Tunggakan: " + FormatUtil.rupiah(sumTunggakan));
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memuat laporan pembayaran: " + ex.getMessage());
        }
    }

    private void eksporCsv() {
        if (dataLaporan == null || dataLaporan.isEmpty()) {
            FormatUtil.showError(this, "Tidak ada data untuk diekspor.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("Laporan_Pembayaran_KosanPro.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fc.getSelectedFile()), StandardCharsets.UTF_8))) {
            bw.write("No,Nomor Kamar,Nama Penyewa,Periode,Tagihan,Dibayar,Sisa,Status\n");
            int no = 1;
            for (Pembayaran p : dataLaporan) {
                bw.write(String.format("%d,\"%s\",\"%s\",\"%s\",%s,%s,%s,%s\n",
                        no++, p.getNomorKamar(), p.getNamaPenyewa(),
                        FormatUtil.periodeDisplay(p.getPeriode()),
                        p.getJumlahTagihan(), p.getJumlahBayar(),
                        p.getSisaTagihan(), p.getStatusBayar()));
            }
            FormatUtil.showInfo(this, "Laporan berhasil diekspor ke CSV.");
        } catch (IOException ex) {
            FormatUtil.showError(this, "Gagal mengekspor CSV: " + ex.getMessage());
        }
    }
}
