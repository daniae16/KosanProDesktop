package com.kosanpro.view;

import com.kosanpro.dao.KamarDao;
import com.kosanpro.dao.PembayaranDao;
import com.kosanpro.model.Pembayaran;
import com.kosanpro.model.Pengguna;
import com.kosanpro.util.FormatUtil;
import com.kosanpro.util.SessionManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Form Menu Utama (Dashboard) dengan pembatasan menu sesuai peran pengguna.
 */
public class FrmMenuUtama extends JFrame {
    private final KamarDao kamarDao = new KamarDao();
    private final PembayaranDao pembayaranDao = new PembayaranDao();

    private final JLabel lblSambutan = new JLabel();
    private final JLabel lblTotalKamar = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblKamarTerisi = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblKamarKosong = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblTagihanMenunggak = new JLabel("0", SwingConstants.CENTER);

    private final DefaultTableModel tblModel = new DefaultTableModel(
            new Object[]{"No", "No. Kamar", "Nama Penyewa", "Periode", "Jatuh Tempo", "Tagihan", "Terbayar", "Sisa Tagihan", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblTagihan = new JTable(tblModel);

    private JMenuItem miDataKamar;
    private JMenuItem miDataPenyewa;
    private JMenuItem miSewa;
    private JMenuItem miPembayaran;
    private JMenuItem miFasilitas;
    private JMenuItem miLapKetersediaan;
    private JMenuItem miLapPembayaran;
    private JMenuItem miLapRiwayat;
    private JMenuItem miKelolaAkun;
    private JMenuItem miBackupRestore;

    public FrmMenuUtama() {
        setTitle("KosanPro Desktop - Menu Utama");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 620);
        setMinimumSize(new java.awt.Dimension(860, 540));
        initMenuBar();
        initComponents();
        terapkanHakAkses();
        if (!Boolean.getBoolean("kosanpro.skipInitLoad")) {
            muatDashboard();
        }
        setLocationRelativeTo(null);
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu mMaster = new JMenu("Master Data");
        miDataKamar = new JMenuItem("Data Kamar");
        miDataPenyewa = new JMenuItem("Data Penyewa");
        mMaster.add(miDataKamar);
        mMaster.add(miDataPenyewa);

        JMenu mTransaksi = new JMenu("Transaksi");
        miSewa = new JMenuItem("Sewa Masuk / Keluar");
        miPembayaran = new JMenuItem("Pembayaran Sewa");
        miFasilitas = new JMenuItem("Fasilitas & Kerusakan");
        mTransaksi.add(miSewa);
        mTransaksi.add(miPembayaran);
        mTransaksi.add(miFasilitas);

        JMenu mLaporan = new JMenu("Laporan");
        miLapKetersediaan = new JMenuItem("Laporan Ketersediaan Kamar");
        miLapPembayaran = new JMenuItem("Laporan Pembayaran Bulanan");
        miLapRiwayat = new JMenuItem("Laporan Riwayat Penghuni");
        mLaporan.add(miLapKetersediaan);
        mLaporan.add(miLapPembayaran);
        mLaporan.add(miLapRiwayat);

        JMenu mPengaturan = new JMenu("Pengaturan");
        miKelolaAkun = new JMenuItem("Kelola Akun Pengguna");
        miBackupRestore = new JMenuItem("Backup & Restore Data");
        mPengaturan.add(miKelolaAkun);
        mPengaturan.add(miBackupRestore);

        JMenu mKeluar = new JMenu("Keluar");
        JMenuItem miLogout = new JMenuItem("Ganti Akun (Logout)");
        JMenuItem miTutup = new JMenuItem("Tutup Aplikasi");
        mKeluar.add(miLogout);
        mKeluar.add(miTutup);

        menuBar.add(mMaster);
        menuBar.add(mTransaksi);
        menuBar.add(mLaporan);
        menuBar.add(mPengaturan);
        menuBar.add(mKeluar);
        setJMenuBar(menuBar);

        miDataKamar.addActionListener(e -> new FrmKamar(this, this::muatDashboard).setVisible(true));
        miDataPenyewa.addActionListener(e -> new FrmPenyewa(this, this::muatDashboard).setVisible(true));
        miSewa.addActionListener(e -> new FrmSewa(this, this::muatDashboard).setVisible(true));
        miPembayaran.addActionListener(e -> new FrmPembayaran(this, this::muatDashboard).setVisible(true));
        miFasilitas.addActionListener(e -> new FrmFasilitas(this, this::muatDashboard).setVisible(true));
        miLapKetersediaan.addActionListener(e -> new FrmLaporanKetersediaan(this).setVisible(true));
        miLapPembayaran.addActionListener(e -> new FrmLaporanPembayaran(this).setVisible(true));
        miLapRiwayat.addActionListener(e -> new FrmLaporanRiwayat(this).setVisible(true));
        miKelolaAkun.addActionListener(e -> new FrmPengguna(this).setVisible(true));
        miBackupRestore.addActionListener(e -> new FrmBackupRestore(this, this::muatDashboard).setVisible(true));

        miLogout.addActionListener(e -> {
            if (FormatUtil.confirm(this, "Apakah Anda yakin ingin keluar dari sesi saat ini?")) {
                SessionManager.clear();
                new FrmLogin().setVisible(true);
                dispose();
            }
        });
        miTutup.addActionListener(e -> {
            if (FormatUtil.confirm(this, "Tutup aplikasi KosanPro Desktop?")) {
                System.exit(0);
            }
        });
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(FormatUtil.BG_LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setOpaque(false);

        Pengguna user = SessionManager.getCurrentUser();
        String nama = user != null ? user.getNamaLengkap() : "-";
        String peran = user != null ? user.getPeran().toUpperCase() : "-";
        lblSambutan.setText("Selamat datang, " + nama + " (" + peran + ")");
        lblSambutan.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSambutan.setForeground(FormatUtil.NAVY);

        JPanel actionTop = new JPanel();
        actionTop.setOpaque(false);
        JButton btnRefresh = FormatUtil.primaryButton("Muat Ulang");
        JButton btnBayar = FormatUtil.accentButton("Catat Pembayaran", FormatUtil.TEAL);
        JButton btnSewa = FormatUtil.accentButton("Catat Sewa Masuk", FormatUtil.ORANGE);
        actionTop.add(btnSewa);
        actionTop.add(btnBayar);
        actionTop.add(btnRefresh);

        btnRefresh.addActionListener(e -> muatDashboard());
        btnBayar.addActionListener(e -> new FrmPembayaran(this, this::muatDashboard).setVisible(true));
        btnSewa.addActionListener(e -> new FrmSewa(this, this::muatDashboard).setVisible(true));

        topPanel.add(lblSambutan, BorderLayout.WEST);
        topPanel.add(actionTop, BorderLayout.EAST);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 12, 12));
        cardsPanel.setOpaque(false);
        cardsPanel.add(createCard("Total Kamar", lblTotalKamar, FormatUtil.NAVY));
        cardsPanel.add(createCard("Kamar Terisi", lblKamarTerisi, new Color(37, 99, 235)));
        cardsPanel.add(createCard("Kamar Kosong", lblKamarKosong, FormatUtil.TEAL));
        cardsPanel.add(createCard("Tagihan Menunggak", lblTagihanMenunggak, FormatUtil.DANGER));

        JPanel headerSection = new JPanel(new BorderLayout(0, 12));
        headerSection.setOpaque(false);
        headerSection.add(topPanel, BorderLayout.NORTH);
        headerSection.add(cardsPanel, BorderLayout.CENTER);
        root.add(headerSection, BorderLayout.NORTH);

        JPanel tablePanel = new JPanel(new BorderLayout(0, 8));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FormatUtil.BORDER_GRAY, 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        JLabel lblTabel = new JLabel("Daftar Tagihan Jatuh Tempo / Belum Lunas");
        lblTabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTabel.setForeground(FormatUtil.NAVY);
        tablePanel.add(lblTabel, BorderLayout.NORTH);

        FormatUtil.styleTable(tblTagihan);
        tablePanel.add(new JScrollPane(tblTagihan), BorderLayout.CENTER);
        root.add(tablePanel, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel createCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(4, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(FormatUtil.BORDER_GRAY, 1),
                        BorderFactory.createEmptyBorder(12, 12, 12, 12)
                )
        ));
        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(new Color(80, 92, 110));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(accent);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    /**
     * Menonaktifkan menu khusus Pemilik apabila pengguna yang login adalah Pengelola.
     */
    private void terapkanHakAkses() {
        boolean pemilik = SessionManager.isPemilik();
        miLapPembayaran.setEnabled(pemilik);
        miLapRiwayat.setEnabled(pemilik);
        miKelolaAkun.setEnabled(pemilik);
        miBackupRestore.setEnabled(pemilik);
        if (!pemilik) {
            String tip = "Hanya dapat diakses oleh peran Pemilik";
            miLapPembayaran.setToolTipText(tip);
            miLapRiwayat.setToolTipText(tip);
            miKelolaAkun.setToolTipText(tip);
            miBackupRestore.setToolTipText(tip);
        }
    }

    public final void muatDashboard() {
        try {
            int[] summary = kamarDao.countSummary();
            lblTotalKamar.setText(String.valueOf(summary[0]));
            lblKamarTerisi.setText(String.valueOf(summary[1]));
            lblKamarKosong.setText(String.valueOf(summary[2]));

            List<Pembayaran> tagihan = pembayaranDao.findTagihanMenunggak();
            lblTagihanMenunggak.setText(String.valueOf(tagihan.size()));
            tblModel.setRowCount(0);
            int no = 1;
            for (Pembayaran p : tagihan) {
                tblModel.addRow(new Object[]{
                    no++,
                    p.getNomorKamar(),
                    p.getNamaPenyewa(),
                    FormatUtil.periodeDisplay(p.getPeriode()),
                    "Tanggal " + p.getTglJatuhTempo(),
                    FormatUtil.rupiah(p.getJumlahTagihan()),
                    FormatUtil.rupiah(p.getJumlahBayar()),
                    FormatUtil.rupiah(p.getSisaTagihan()),
                    p.getStatusBayar().toUpperCase()
                });
            }
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal memuat data dashboard: " + ex.getMessage());
        }
    }
}
