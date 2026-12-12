package com.tilematch.ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;

/**
 * Dialog penjelasan aturan permainan Tile Match.
 */
public class HowToPlayDialog extends JDialog {
    public HowToPlayDialog(JFrame owner) {
        super(owner, "Cara Bermain Tile Match", true);
        setSize(500, 390);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(ThemePalette.CREAM);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(18, 22, 8, 22));

        JLabel title = new JLabel("Aturan Dasar Tile Match (Floral Puzzle)");
        title.setFont(ThemePalette.FONT_HEADING);
        title.setForeground(ThemePalette.INK_DARK);

        String bodyHtml = """
            <html><body style='width: 410px; font-family: Segoe UI; font-size: 13px; color: #3D354B;'>
            <p><b>1. Pilih Tile yang Bebas:</b><br>
            Sebuah tile dapat dipilih hanya jika <b>tidak tertutup tile di atasnya</b> dan
            minimal salah satu sisi <b>kiri atau kanan terbuka</b>. Tile yang terkunci tampil sedikit redup.</p>
            <p><b>2. Cocokkan Pasangan Bunga:</b><br>
            Klik dua tile bebas dengan ilustrasi bunga yang sama untuk menghapus keduanya dari papan.</p>
            <p><b>3. Combo &amp; Bonus Waktu:</b><br>
            Mencocokkan pasangan secara beruntun tanpa salah menaikkan <b>Combo</b> (+25 poin per beruntun).
            Menyelesaikan papan lebih cepat memberi bonus skor dari sisa waktu.</p>
            <p><b>4. Bantuan (Hint &amp; Shuffle):</b><br>
            Gunakan <b>Hint</b> untuk menyorot pasangan yang tersedia, atau <b>Shuffle</b> untuk mengacak ulang tile tersisa.</p>
            </body></html>
            """;
        JLabel body = new JLabel(bodyHtml);

        content.add(title);
        content.add(Box.createVerticalStrut(10));
        content.add(body);
        add(content, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 16, 12, 16));
        RoundedButton okBtn = new RoundedButton(
            "Mengerti",
            ThemePalette.SAGE_GREEN,
            ThemePalette.ACCENT_SAGE_DARK,
            ThemePalette.INK_DARK
        );
        okBtn.addActionListener(e -> dispose());
        footer.add(okBtn);
        add(footer, BorderLayout.SOUTH);
    }
}
