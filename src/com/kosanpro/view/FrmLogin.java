package com.kosanpro.view;

import com.kosanpro.dao.PenggunaDao;
import com.kosanpro.model.Pengguna;
import com.kosanpro.util.FormatUtil;
import com.kosanpro.util.SessionManager;
import com.kosanpro.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Form Login aplikasi KosanPro Desktop.
 */
public class FrmLogin extends JFrame {
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JButton btnMasuk = FormatUtil.primaryButton("Masuk");
    private final JButton btnKeluar = FormatUtil.accentButton("Keluar", new Color(100, 116, 139));
    private final PenggunaDao penggunaDao = new PenggunaDao();

    public FrmLogin() {
        setTitle("KosanPro Desktop - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        initComponents();
        pack();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(FormatUtil.BG_LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FormatUtil.BORDER_GRAY, 1),
                BorderFactory.createEmptyBorder(24, 28, 24, 28)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridwidth = 2;
        gbc.gridx = 0;

        JLabel lblTitle = new JLabel("MASUK KE KOSANPRO", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(FormatUtil.NAVY);
        gbc.gridy = 0;
        card.add(lblTitle, gbc);

        JLabel lblSub = new JLabel("Sistem Pengelolaan Kamar & Penyewaan Kos - Kontrakan Abah", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(90, 102, 120));
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 6, 16, 6);
        card.add(lblSub, gbc);

        gbc.insets = new Insets(6, 6, 4, 6);
        gbc.gridy = 2;
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        card.add(lblUser, gbc);

        gbc.gridy = 3;
        txtUsername.setPreferredSize(new Dimension(260, 32));
        card.add(txtUsername, gbc);

        gbc.gridy = 4;
        JLabel lblPass = new JLabel("Kata Sandi");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        card.add(lblPass, gbc);

        gbc.gridy = 5;
        txtPassword.setPreferredSize(new Dimension(260, 32));
        card.add(txtPassword, gbc);

        JPanel btnPanel = new JPanel(new GridBagLayout());
        btnPanel.setOpaque(false);
        GridBagConstraints b = new GridBagConstraints();
        b.insets = new Insets(10, 6, 0, 6);
        b.fill = GridBagConstraints.HORIZONTAL;
        b.weightx = 1.0;
        b.gridx = 0;
        btnPanel.add(btnMasuk, b);
        b.gridx = 1;
        btnPanel.add(btnKeluar, b);

        gbc.gridy = 6;
        card.add(btnPanel, gbc);

        root.add(card, BorderLayout.CENTER);
        setContentPane(root);

        getRootPane().setDefaultButton(btnMasuk);
        btnMasuk.addActionListener(e -> prosesLogin());
        btnKeluar.addActionListener(e -> System.exit(0));
    }

    private void prosesLogin() {
        try {
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());
            ValidationUtil.requireNotBlank(username, "Username");
            ValidationUtil.requireNotBlank(password, "Kata Sandi");

            Pengguna user = penggunaDao.login(username, password);
            if (user == null) {
                FormatUtil.showError(this, "Username atau kata sandi tidak sesuai.");
                txtPassword.setText("");
                txtPassword.requestFocus();
                return;
            }

            SessionManager.setCurrentUser(user);
            FrmMenuUtama menu = new FrmMenuUtama();
            menu.setVisible(true);
            dispose();
        } catch (IllegalArgumentException ex) {
            FormatUtil.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            FormatUtil.showError(this, "Gagal terhubung ke basis data: " + ex.getMessage());
        }
    }
}
