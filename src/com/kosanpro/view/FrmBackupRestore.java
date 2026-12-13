package com.kosanpro.view;

import com.kosanpro.dao.BackupRestoreDao;
import com.kosanpro.util.FormatUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Form Backup dan Restore Basis Data (khusus peran Pemilik).
 */
public class FrmBackupRestore extends JDialog {
    private final BackupRestoreDao dao = new BackupRestoreDao();
    private final Runnable onDataChanged;
    private final DefaultTableModel tblModel = new DefaultTableModel(
            new Object[]{"Nama Tabel", "Jumlah Baris Data"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblSummary = new JTable(tblModel);

    public FrmBackupRestore(Frame owner, Runnable onDataChanged) {
        super(owner, "KosanPro Desktop - Backup & Restore Basis Data", true);
        this.onDataChanged = onDataChanged;
        setSize(560, 380);
        initComponents();
        muatRingkasan();
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(FormatUtil.BG_LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel lblJudul = new JLabel("Status Tabel Basis Data db_kosanpro");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblJudul.setForeground(FormatUtil.NAVY);
        root.add(lblJudul, BorderLayout.NORTH);

        FormatUtil.styleTable(tblSummary);
        root.add(new JScrollPane(tblSummary), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createLineBorder(FormatUtil.BORDER_GRAY));
        JButton btnBackup = FormatUtil.accentButton("Cadangkan (.sql)", FormatUtil.TEAL);
        JButton btnRestore = FormatUtil.accentButton("Pulihkan dari .sql", FormatUtil.ORANGE);
        btnPanel.add(btnBackup);
        btnPanel.add(btnRestore);
        root.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(root);
        btnBackup.addActionListener(e -> backup());
        btnRestore.addActionListener(e -> restore());
    }

    private void muatRingkasan() {
        try {
            tblModel.setRowCount(0);
            Map<String, Integer> counts = dao.getTableRowCounts();
            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                tblModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
            }
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal membaca ringkasan tabel: " + ex.getMessage());
        }
    }

    private void backup() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("backup_db_kosanpro_" + LocalDate.now() + ".sql"));
        fc.setFileFilter(new FileNameExtensionFilter("Berkas SQL (*.sql)", "sql"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            int rows = dao.exportToSql(fc.getSelectedFile());
            FormatUtil.showInfo(this, "Cadangan basis data berhasil disimpan (" + rows + " baris data).");
        } catch (SQLException | IOException ex) {
            FormatUtil.showError(this, "Gagal membuat cadangan SQL: " + ex.getMessage());
        }
    }

    private void restore() {
        if (!FormatUtil.confirm(this, "Pemulihan akan menimpa data saat ini dari berkas .sql. Lanjutkan?")) {
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Berkas SQL (*.sql)", "sql"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            int stmts = dao.restoreFromSql(fc.getSelectedFile());
            FormatUtil.showInfo(this, "Basis data berhasil dipulihkan (" + stmts + " perintah SQL dijalankan).");
            muatRingkasan();
            if (onDataChanged != null) onDataChanged.run();
        } catch (SQLException | IOException ex) {
            FormatUtil.showError(this, "Pemulihan dibatalkan (rollback): " + ex.getMessage());
        }
    }
}
