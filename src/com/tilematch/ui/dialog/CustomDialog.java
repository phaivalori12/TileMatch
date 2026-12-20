package tilematch.ui.dialog;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import tilematch.ui.RoundedButton;
import tilematch.ui.Theme;

public class CustomDialog extends JDialog {

    private CustomDialog(Frame parent, String title, String message, boolean isSuccess) {
        super(parent, title, true);
        setUndecorated(true);
        setSize(340, 170);
        setLocationRelativeTo(parent);
        setBackground(new Color(0, 0, 0, 0));

        // Panel utama dialog dengan sudut membulat pastel
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(Theme.BG_CARD);
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 26, 26);
                g2.setColor(Theme.BORDER_SOFT);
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
        titleLabel.setFont(Theme.bold(16));
        titleLabel.setForeground(isSuccess ? Theme.TEXT_SUCCESS : Theme.TEXT_ERROR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 2. Teks Pesan (rata tengah dan otomatis turun baris)
        JLabel msgLabel = new JLabel(
            "<html><div style='text-align: center; width: 230px; color: #443A34; font-family: SansSerif; font-size: 10px;'>"
            + message +
            "</div></html>",
            SwingConstants.CENTER
        );
        msgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 3. Tombol OK Rounded 2.5D (Tengah)
        JButton btnOk = new RoundedButton("OK", Theme.BTN_PINK, new Dimension(110, 34), 12);
        btnOk.addActionListener(e -> dispose());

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