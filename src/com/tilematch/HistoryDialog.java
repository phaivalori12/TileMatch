package tilematch;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class HistoryDialog extends JDialog {
    private static final Color BG_CARD = new Color(252, 249, 242);
    private static final Color BORDER_SOFT = new Color(216, 206, 190);
    private static final Color BTN_GREEN = new Color(214, 235, 214);
    private static final Color HEADER_BG = new Color(245, 238, 226);
    private static final Color ROW_ALT = new Color(250, 246, 238);
    private static final Color TEXT_DARK = new Color(68, 58, 52);
    private static final Color TEXT_MUTED = new Color(120, 110, 102);

    public HistoryDialog(JFrame owner, String playerName, List<String[]> historyRows) {
        super(owner, "Riwayat Bermain", true);
        setSize(540, 390);
        setLocationRelativeTo(owner);
        setResizable(false);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        // Panel utama rounded dengan margin 2px agar border tidak terpotong
        JPanel card = new JPanel(new BorderLayout(0, 14)) {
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

        // Header judul + nama pemain
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Riwayat Permainan");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(TEXT_DARK);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Pemain: " + playerName);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_MUTED);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(3));
        header.add(subtitle);

        // Tabel Riwayat (Mode, Skor, Waktu, Tanggal)
        String[] columns = { "Mode", "Skor", "Waktu", "Tanggal" };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tabel hanya untuk dibaca
            }
        };

        if (historyRows != null) {
            for (String[] row : historyRows) {
                model.addRow(row);
            }
        }

        JPanel centerContent = new JPanel(new BorderLayout());
        centerContent.setOpaque(false);

        if (model.getRowCount() == 0) {
            JLabel emptyLabel = new JLabel("Belum ada riwayat permainan untuk akun ini.");
            emptyLabel.setFont(new Font("SansSerif", Font.ITALIC, 13));
            emptyLabel.setForeground(TEXT_MUTED);
            emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            emptyLabel.setBorder(new EmptyBorder(40, 0, 40, 0));
            centerContent.add(emptyLabel, BorderLayout.CENTER);
        } else {
            JTable table = createStyledTable(model);
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SOFT, 1, true));
            scrollPane.getViewport().setBackground(Color.WHITE);
            centerContent.add(scrollPane, BorderLayout.CENTER);
        }

        // Tombol Tutup
        JButton btnClose = createButton("Tutup", BTN_GREEN, new Dimension(130, 36));
        btnClose.addActionListener(e -> dispose());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        footer.setOpaque(false);
        footer.add(btnClose);

        card.add(header, BorderLayout.NORTH);
        card.add(centerContent, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        setContentPane(card);
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(TEXT_DARK);
        table.setGridColor(new Color(235, 228, 218));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(232, 240, 232));
        table.setSelectionForeground(TEXT_DARK);
        table.getTableHeader().setReorderingAllowed(false);

        // Styling Header Tabel
        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("SansSerif", Font.BOLD, 12));
        th.setForeground(TEXT_DARK);
        th.setBackground(HEADER_BG);
        th.setPreferredSize(new Dimension(th.getWidth(), 32));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SOFT));

        // Zebra stripe & perataan tengah untuk Skor & Waktu
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                }
                setHorizontalAlignment((col == 1 || col == 2) ? SwingConstants.CENTER : SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        // Atur lebar kolom proporsional
        table.getColumnModel().getColumn(0).setPreferredWidth(145);
        table.getColumnModel().getColumn(1).setPreferredWidth(70);
        table.getColumnModel().getColumn(2).setPreferredWidth(85);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);

        return table;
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