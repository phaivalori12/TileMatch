package tilematch;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class CustomDialog extends JDialog {
    private static final Color BG_CARD = new Color(252, 249, 242);
    private static final Color BORDER_SOFT = new Color(216, 206, 190);
    private static final Color BTN_PINK = new Color(246, 214, 224);
    private static final Color TEXT_DARK = new Color(68, 58, 52);

    private CustomDialog(Frame parent, String title, String message, boolean isSuccess) {
        super(parent, title, true);
        setUndecorated(true);
        setSize(340, 170); // Lebih ringkas & pas karena tanpa ikon
        setLocationRelativeTo(parent);
        setBackground(new Color(0, 0, 0, 0));

        // Panel utama dialog dengan sudut membulat pastel
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(BG_CARD);
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 26, 26);
                g2.setColor(BORDER_SOFT);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 26, 26);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(18, 24, 18, 24));

        // 1. Judul (Tengah)
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        titleLabel.setForeground(isSuccess ? new Color(105, 160, 105) : new Color(190, 95, 110));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 2. Teks Pesan (Lebih kecil, rata tengah, dan otomatis turun baris agar tidak terpotong)
        JLabel msgLabel = new JLabel(
            "<html><div style='text-align: center; width: 230px; color: #443A34; font-family: SansSerif; font-size: 10px;'>" 
            + message + 
            "</div></html>",
            SwingConstants.CENTER
        );
        msgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 3. Tombol OK Rounded 2.5D (Tengah)
        JButton btnOk = new JButton("OK") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int radius = 16;
                int shadow = 3;

                Color fill = getModel().isRollover() ? BTN_PINK.brighter() : BTN_PINK;
                int yOffset = getModel().isPressed() ? 2 : 0;

                g2.setColor(BTN_PINK.darker());
                g2.fillRoundRect(0, shadow, w, h - shadow, radius, radius);

                g2.setColor(fill);
                g2.fillRoundRect(0, yOffset, w, h - shadow, radius, radius);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnOk.setPreferredSize(new Dimension(110, 34));
        btnOk.setMaximumSize(new Dimension(110, 34));
        btnOk.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnOk.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnOk.setForeground(TEXT_DARK);
        btnOk.setFocusPainted(false);
        btnOk.setBorderPainted(false);
        btnOk.setContentAreaFilled(false);
        btnOk.setOpaque(false);
        btnOk.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnOk.addActionListener(e -> {
            SoundManager.playSFX("sfx_click.wav");
            dispose();
        });

        // Susun vertikal tepat di tengah
        panel.add(Box.createVerticalGlue());
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(msgLabel);
        panel.add(Box.createVerticalStrut(18));
        panel.add(btnOk);
        panel.add(Box.createVerticalGlue());

        add(panel);
    }

    public static void showMessage(Component parentComponent, String title, String message, boolean isSuccess) {
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(parentComponent);
        CustomDialog dialog = new CustomDialog(parentFrame, title, message, isSuccess);
        dialog.setVisible(true);
    }
}