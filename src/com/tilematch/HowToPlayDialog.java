package tilematch;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class HowToPlayDialog extends JDialog {
    private static final Color BG_CARD = new Color(252, 249, 242);
    private static final Color BORDER_SOFT = new Color(216, 206, 190);
    private static final Color BTN_GREEN = new Color(214, 235, 214);
    private static final Color TEXT_DARK = new Color(68, 58, 52);

    public HowToPlayDialog(JFrame owner) {
        super(owner, "Cara Bermain Tile Match", true);
        // 1. Perbesar ukuran dialog dari (450, 340) menjadi (480, 410)
        setSize(480, 410);
        setLocationRelativeTo(owner);
        setResizable(false);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        // Panel utama rounded dengan padding 2px agar border tidak terpotong
        JPanel card = new JPanel(new BorderLayout(0, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                double pad = 2.0;
                double w = getWidth() - (pad * 2);
                double h = getHeight() - (pad * 2);

                g2.setColor(BG_CARD);
                g2.fill(new RoundRectangle2D.Double(pad, pad, w, h, 26, 26));

                g2.setStroke(new BasicStroke(1.5f));
                g2.setColor(BORDER_SOFT);
                g2.draw(new RoundRectangle2D.Double(pad, pad, w, h, 26, 26));

                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(20, 24, 18, 24));

        // Judul
        JLabel title = new JLabel("Aturan Dasar Tile Match");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(TEXT_DARK);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        // Isi aturan (font-size 10px di HTML Swing sudah pas & tidak kebesaran)
        String bodyHtml = """
            <html><body style='width: 375px; font-family: SansSerif; font-size: 10px; color: #443A34; line-height: 1.4;'>
            <p style='margin-bottom: 8px;'><b>1. Pilih Tile yang Bebas:</b><br>
            Sebuah tile bisa dipilih hanya jika <b>tidak tertutup tile di atasnya</b> dan
            minimal salah satu sisi <b>kiri atau kanan terbuka</b>. Tile yang terkunci tampil sedikit redup.</p>
            <p style='margin-bottom: 8px;'><b>2. Cocokkan Pasangan Bunga:</b><br>
            Klik dua tile bebas dengan gambar bunga yang sama untuk menghapus keduanya dari papan.</p>
            <p style='margin-bottom: 8px;'><b>3. Combo &amp; Bonus Waktu:</b><br>
            Mencocokkan pasangan beruntun menaikkan <b>Combo</b> (+25 poin). Menyelesaikan papan lebih cepat memberi bonus skor dari sisa waktu.</p>
            <p style='margin-bottom: 0px;'><b>4. Bantuan (Hint &amp; Shuffle):</b><br>
            Gunakan <b>Hint</b> untuk menyorot pasangan yang tersedia, atau <b>Shuffle</b> untuk mengacak ulang tile tersisa.</p>
            </body></html>
            """;
        JLabel body = new JLabel(bodyHtml);

        // Tombol Mengerti (gaya 2.5D rounded yang sama dengan panel lain)
        JButton btnOk = createButton("Mengerti", BTN_GREEN, new Dimension(130, 36));
        btnOk.addActionListener(e -> dispose());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        footer.setOpaque(false);
        footer.add(btnOk);

        card.add(title, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        setContentPane(card);
    }

    private JButton createButton(String text, Color bg, Dimension size) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                double pad = 1.5;
                double w = getWidth() - (pad * 2);
                double h = getHeight() - (pad * 2);
                int radius = 16;
                int shadow = 3;

                Color fill = getModel().isRollover() ? bg.brighter() : bg;
                double yOffset = getModel().isPressed() ? pad + 2 : pad;

                g2.setColor(bg.darker());
                g2.fill(new RoundRectangle2D.Double(pad, pad + shadow, w, h - shadow, radius, radius));

                g2.setColor(fill);
                g2.fill(new RoundRectangle2D.Double(pad, yOffset, w, h - shadow, radius, radius));

                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setPreferredSize(size);
        btn.setForeground(TEXT_DARK);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}