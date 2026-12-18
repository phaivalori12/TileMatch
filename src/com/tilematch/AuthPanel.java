package tilematch;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

import tilematch.model.Player;

public class AuthPanel extends JPanel {
    private static final Color BG_CARD = new Color(252, 249, 242, 242);
    private static final Color BORDER_SOFT = new Color(216, 206, 190);
    private static final Color BTN_PINK = new Color(246, 214, 224);
    private static final Color BTN_BLUE = new Color(212, 228, 246);
    private static final Color TEXT_DARK = new Color(68, 58, 52);
    private static final Color TEXT_MUTED = new Color(120, 110, 102);
    
    public AuthPanel(MainFrame frame) {
        setOpaque(false);
        setPreferredSize(new Dimension(430, 440));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(32, 44, 32, 44));
        
        // 4 Preview Tile Bunga di atas judul (sudah rounded 2.5D)
        JPanel previewRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        previewRow.setOpaque(false);
        String[] tilePaths = {
            "assets/tiles/tile_cherry_blossom.png",
            "assets/tiles/tile_sunflower.png",
            "assets/tiles/tile_lavender.png",
            "assets/tiles/tile_hydrangea.png"
        };
        for (String path : tilePaths) {
            previewRow.add(createRoundedTileBox(path));
        }

        // Judul & Subjudul
        JLabel titleLabel = new JLabel("Tile Match");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subTitleLabel = new JLabel("Masuk atau Daftar Akun Pemain");
        subTitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subTitleLabel.setForeground(TEXT_MUTED);
        subTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Input Nama & Password
        JTextField txtUsername = new JTextField();
        setupPlaceholder(txtUsername, "Masukkan Nama");

        JPasswordField txtPassword = new JPasswordField();
        setupPasswordPlaceholder(txtPassword, "Masukkan Password");

        // Tombol Login
        JButton btnLogin = createButton("Login", BTN_PINK, new Dimension(240, 42), 14);
        btnLogin.addActionListener(e -> {
            String name = txtUsername.getText().trim();
            String pass = new String(txtPassword.getPassword());

            if (name.isEmpty() || name.equals("Masukkan Nama")
                    || pass.isEmpty() || pass.equals("Masukkan Password")) {
                CustomDialog.showMessage(this, "Peringatan", "Nama dan password wajib diisi!", false);
                return;
            }

            Player validPlayer = frame.loginPlayer(name, pass);

            if (validPlayer != null) {
                txtPassword.setText("");
                setupPasswordPlaceholder(txtPassword, "Masukkan Password");
                frame.showMenuScreen(validPlayer.getPlayerName());
            } else {
                CustomDialog.showMessage(this, "Login Gagal",
                        "Nama belum terdaftar atau password salah!", false);
            }
        });

        // Tombol Register
        JButton btnRegister = createButton("Register", BTN_BLUE, new Dimension(240, 42), 14);
        btnRegister.addActionListener(e -> {
            String name = txtUsername.getText().trim();
            String pass = new String(txtPassword.getPassword());

            if (name.isEmpty() || name.equals("Masukkan Nama") || pass.isEmpty() || pass.equals("Masukkan Password")) {
                CustomDialog.showMessage(this, "Peringatan", "Isi nama dan password baru untuk mendaftar!", false);
                return;
            }

            if (frame.registerUser(name, pass)) {
                setupPlaceholder(txtUsername, "Masukkan Nama");
                setupPasswordPlaceholder(txtPassword, "Masukkan Password");
                CustomDialog.showMessage(this, "Sukses", "Registrasi berhasil! Silakan Login dengan akun Anda.", true);
            } else {
                CustomDialog.showMessage(this, "Nama Sudah Dipakai", "Nama '" + name + "' sudah ada! Gunakan nama yang berbeda.", false);
            }
        });

        previewRow.setMaximumSize(new Dimension(320, 62));

        add(previewRow);
        add(Box.createVerticalStrut(30));
        add(titleLabel);
        add(Box.createVerticalStrut(4));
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
        g2.setColor(BG_CARD);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 32, 32);
        g2.setColor(BORDER_SOFT);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 32, 32);
        g2.dispose();
        super.paintComponent(g);
    }

    private JLabel createRoundedTileBox(String path) {
        JLabel box = new JLabel("", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                int radius = 14;

                g2.setColor(BORDER_SOFT);
                g2.fillRoundRect(0, 3, w, h - 3, radius, radius);

                g2.setColor(new Color(253, 250, 245));
                g2.fillRoundRect(0, 0, w, h - 3, radius, radius);

                g2.setColor(new Color(230, 222, 210));
                g2.drawRoundRect(0, 0, w - 1, h - 4, radius, radius);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        box.setPreferredSize(new Dimension(50, 54));
        box.setOpaque(false);

        ImageIcon icon = new ImageIcon(path);
        if (icon.getIconWidth() > 0) {
            box.setIcon(new ImageIcon(icon.getImage().getScaledInstance(34, 34, Image.SCALE_SMOOTH)));
        }
        return box;
    }

    private void setupPlaceholder(JTextField field, String placeholder) {
        field.setMaximumSize(new Dimension(320, 40));
        field.setPreferredSize(new Dimension(320, 40));
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBackground(new Color(253, 250, 245));
        field.setForeground(TEXT_MUTED);
        field.setText(placeholder);
        field.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT, 1, true), new EmptyBorder(6, 12, 6, 12)));

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT_DARK);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setForeground(TEXT_MUTED);
                    field.setText(placeholder);
                }
            }
        });
    }

    private void setupPasswordPlaceholder(JPasswordField field, String placeholder) {
        field.setMaximumSize(new Dimension(320, 40));
        field.setPreferredSize(new Dimension(320, 40));
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBackground(new Color(253, 250, 245));
        field.setForeground(TEXT_MUTED);
        field.setEchoChar((char) 0);
        field.setText(placeholder);
        field.setBorder(new CompoundBorder(new LineBorder(BORDER_SOFT, 1, true), new EmptyBorder(6, 12, 6, 12)));

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (new String(field.getPassword()).equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT_DARK);
                    field.setEchoChar('•');
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (field.getPassword().length == 0) {
                    field.setEchoChar((char) 0);
                    field.setForeground(TEXT_MUTED);
                    field.setText(placeholder);
                }
            }
        });
    }

    private JButton createButton(String text, Color bg, Dimension size, int fontSize) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int radius = 18;
                int shadow = 3;

                Color fill = getModel().isRollover() ? bg.brighter() : bg;
                int yOffset = getModel().isPressed() ? 2 : 0;

                g2.setColor(bg.darker());
                g2.fillRoundRect(0, shadow, w, h - shadow, radius, radius);

                g2.setColor(fill);
                g2.fillRoundRect(0, yOffset, w, h - shadow, radius, radius);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setPreferredSize(size);
        btn.setMaximumSize(size);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setForeground(TEXT_DARK);
        btn.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}