package tilematch.ui.dialog;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import tilematch.ui.RoundedButton;
import tilematch.ui.Theme;

public abstract class BaseDialog extends JDialog {
    private final JPanel card;

    protected BaseDialog(Frame owner, String title, int width, int height) {
        super(owner, title, true);
        setSize(width, height);
        setLocationRelativeTo(owner);
        setResizable(false);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        card = new JPanel(new BorderLayout(0, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                double pad = 2.0;
                RoundRectangle2D shape = new RoundRectangle2D.Double(
                        pad, pad, getWidth() - pad * 2, getHeight() - pad * 2, 26, 26);

                g2.setColor(Theme.BG_CARD);
                g2.fill(shape);
                g2.setStroke(new BasicStroke(1.5f));
                g2.setColor(Theme.BORDER_SOFT);
                g2.draw(shape);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(20, 24, 18, 24));
    }

    // ===== Wajib diisi subclass =====
    protected abstract JComponent createHeader();
    protected abstract JComponent createContent();

    // ===== Boleh di-override =====
    protected String getCloseText() {
        return "Tutup";
    }

    // Subclass memanggil ini di BARIS TERAKHIR konstruktornya.
    // Tidak dipanggil di konstruktor BaseDialog karena field subclass belum terisi saat itu.
    protected final void build() {
        JButton btnClose = new RoundedButton(getCloseText(), Theme.BTN_GREEN, new Dimension(130, 36), 13);
        btnClose.addActionListener(e -> dispose());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        footer.setOpaque(false);
        footer.add(btnClose);

        card.add(createHeader(), BorderLayout.NORTH);
        card.add(createContent(), BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        setContentPane(card);
    }

    // Helper judul + subjudul (subtitle boleh null)
    protected final JPanel buildTitleBlock(String title, String subtitle) {
        JPanel block = new JPanel();
        block.setOpaque(false);
        block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(Theme.bold(18));
        lblTitle.setForeground(Theme.TEXT_DARK);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        block.add(lblTitle);

        if (subtitle != null) {
            block.add(Box.createVerticalStrut(3));
            JLabel lblSub = new JLabel(subtitle);
            lblSub.setFont(Theme.plain(12));
            lblSub.setForeground(Theme.TEXT_MUTED);
            lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
            block.add(lblSub);
        }
        return block;
    }
}