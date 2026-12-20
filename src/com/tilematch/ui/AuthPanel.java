package tilematch.ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import tilematch.model.Player;
import tilematch.ui.dialog.CustomDialog;

public class AuthPanel extends JPanel {

    public AuthPanel(MainFrame frame) {
        setOpaque(false);
        setPreferredSize(new Dimension(430, 440));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(32, 44, 32, 44));

        // Logo Header
        JLabel titleLabel = new JLabel("", SwingConstants.CENTER);
        ImageIcon rawHeader = new ImageIcon("assets/header_mainMenu.png");
        if (rawHeader.getIconWidth() > 0) {
            titleLabel.setIcon(new ImageIcon(rawHeader.getImage().getScaledInstance(130, 130, Image.SCALE_SMOOTH)));
        } else {
            titleLabel.setText("Tile Match");
            titleLabel.setFont(Theme.bold(32));
            titleLabel.setForeground(Theme.TEXT_DARK);
        }
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subTitleLabel = new JLabel("Masuk atau Daftar Akun Pemain");
        subTitleLabel.setFont(Theme.plain(13));
        subTitleLabel.setForeground(Theme.TEXT_MUTED);
        subTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Input Nama & Password
        JTextField txtUsername = new JTextField();
        setupPlaceholder(txtUsername, "Masukkan Nama");

        JPasswordField txtPassword = new JPasswordField();
        setupPasswordPlaceholder(txtPassword, "Masukkan Password");

        // Tombol Login (data dari database)
        JButton btnLogin = new RoundedButton("Login", Theme.BTN_PINK, new Dimension(240, 42), 14);
        btnLogin.addActionListener(e -> {
            String name = txtUsername.getText().trim();
            String pass = new String(txtPassword.getPassword());

            if (name.isEmpty() || name.equals("Masukkan Nama")
                    || pass.isEmpty() || pass.equals("Masukkan Password")) {
                CustomDialog.showMessage(this, "Peringatan", "Nama dan password wajib diisi!", false);
                return;
            }

            JButton src = (JButton) e.getSource();
            src.setEnabled(false); // cegah klik ganda selama proses

            Runnable task = () -> {
                Player validPlayer = frame.loginPlayer(name, pass);   // background thread
                SwingUtilities.invokeLater(() -> {                    // kembali ke EDT
                    src.setEnabled(true);
                    if (validPlayer != null) {
                        resetPasswordPlaceholder(txtPassword, "Masukkan Password");
                        frame.showMenuScreen(validPlayer.getPlayerName());
                    } else {
                        CustomDialog.showMessage(this, "Login Gagal",
                                "Nama belum terdaftar atau password salah!", false);
                    }
                });
            };
            new Thread(task, "login-thread").start();
        });

        // Tombol Register
        JButton btnRegister = new RoundedButton("Register", Theme.BTN_BLUE, new Dimension(240, 42), 14);
        btnRegister.addActionListener(e -> {
            String name = txtUsername.getText().trim();
            String pass = new String(txtPassword.getPassword());

            if (name.isEmpty() || name.equals("Masukkan Nama") || pass.isEmpty() || pass.equals("Masukkan Password")) {
                CustomDialog.showMessage(this, "Peringatan", "Isi nama dan password baru untuk mendaftar!", false);
                return;
            }

            JButton src = (JButton) e.getSource();
            src.setEnabled(false);

            Runnable task = () -> {
                boolean ok = frame.registerUser(name, pass);          // background thread
                SwingUtilities.invokeLater(() -> {                    // kembali ke EDT
                    src.setEnabled(true);
                    if (ok) {
                        resetPlaceholder(txtUsername, "Masukkan Nama");
                        resetPasswordPlaceholder(txtPassword, "Masukkan Password");
                        CustomDialog.showMessage(this, "Sukses", "Registrasi berhasil! Silakan Login dengan akun Anda.", true);
                    } else {
                        CustomDialog.showMessage(this, "Nama Sudah Dipakai", "Nama '" + name + "' sudah ada! Gunakan nama yang berbeda.", false);
                    }
                });
            };
            new Thread(task, "register-thread").start();
        });

        add(titleLabel);
        add(Box.createVerticalStrut(6));
        add(subTitleLabel);
        add(Box.createVerticalStrut(18));
        add(txtUsername);
        add(Box.createVerticalStrut(10));
        add(txtPassword);
        add(Box.createVerticalStrut(18));
        add(btnLogin);
        add(Box.createVerticalStrut(10));
        add(btnRegister);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.BG_CARD_ALPHA);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 32, 32);
        g2.setColor(Theme.BORDER_SOFT);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 32, 32);
        g2.dispose();
        super.paintComponent(g);
    }

    private void resetPlaceholder(JTextField field, String placeholder) {
        field.setForeground(Theme.TEXT_MUTED);
        field.setText(placeholder);
    }

    private void resetPasswordPlaceholder(JPasswordField field, String placeholder) {
        field.setEchoChar((char) 0);
        field.setForeground(Theme.TEXT_MUTED);
        field.setText(placeholder);
    }

    private void setupPlaceholder(JTextField field, String placeholder) {
        field.setMaximumSize(new Dimension(320, 40));
        field.setPreferredSize(new Dimension(320, 40));
        field.setFont(Theme.plain(14));
        field.setBackground(Theme.BG_INPUT);
        field.setBorder(new CompoundBorder(new LineBorder(Theme.BORDER_SOFT, 1, true), new EmptyBorder(6, 12, 6, 12)));
        resetPlaceholder(field, placeholder);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Theme.TEXT_DARK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    resetPlaceholder(field, placeholder);
                }
            }
        });
    }

    private void setupPasswordPlaceholder(JPasswordField field, String placeholder) {
        field.setMaximumSize(new Dimension(320, 40));
        field.setPreferredSize(new Dimension(320, 40));
        field.setFont(Theme.plain(14));
        field.setBackground(Theme.BG_INPUT);
        field.setBorder(new CompoundBorder(new LineBorder(Theme.BORDER_SOFT, 1, true), new EmptyBorder(6, 12, 6, 12)));
        resetPasswordPlaceholder(field, placeholder);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (new String(field.getPassword()).equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Theme.TEXT_DARK);
                    field.setEchoChar('•');
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getPassword().length == 0) {
                    resetPasswordPlaceholder(field, placeholder);
                }
            }
        });
    }
}