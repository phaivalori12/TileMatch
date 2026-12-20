package tilematch.ui.dialog;

import javax.swing.*;

public class HowToPlayDialog extends BaseDialog {
    private static final String BODY_HTML = """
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

    public HowToPlayDialog(JFrame owner) {
        super(owner, "Cara Bermain Tile Match", 480, 410);
        build();
    }

    @Override
    protected JComponent createHeader() {
        return buildTitleBlock("Aturan Dasar Tile Match", null);
    }

    @Override
    protected JComponent createContent() {
        return new JLabel(BODY_HTML);
    }

    @Override
    protected String getCloseText() {
        return "Mengerti";
    }
}