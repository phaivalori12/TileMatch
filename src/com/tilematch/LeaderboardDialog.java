package tilematch;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import tilematch.dao.GameHistoryDAO;
import tilematch.model.GameHistory;

public class LeaderboardDialog extends JDialog {
    private static final Color BG_CARD = new Color(252, 249, 242);
    private static final Color BORDER_SOFT = new Color(216, 206, 190);
    private static final Color BTN_GREEN = new Color(214, 235, 214);
    private static final Color BTN_PURPLE = new Color(226, 214, 242);
    private static final Color HEADER_BG = new Color(245, 238, 226);
    private static final Color ROW_ALT = new Color(250, 246, 238);
    private static final Color TEXT_DARK = new Color(68, 58, 52);
    private static final Color TEXT_MUTED = new Color(120, 110, 102);

    private static final String[] MODES = { "Quick Meadow", "Garden Pavilion", "Bloom Terrace" };
    private static final int TOP_LIMIT = 10;

    private final GameHistoryDAO historyDao = new GameHistoryDAO();
    private final DefaultTableModel model;
    private final CardLayout centerLayout = new CardLayout();
    private final JPanel centerContent = new JPanel(centerLayout);
    private final JLabel lblMessage = new JLabel("", SwingConstants.CENTER);
    private final ModeTab[] tabs = new ModeTab[MODES.length];

    public LeaderboardDialog(JFrame owner, String initialMode) {
        super(owner, "Leaderboard", true);
        setSize(600, 470);
        setLocationRelativeTo(owner);
        setResizable(false);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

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

        // Header: judul + pilihan mode
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Leaderboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(TEXT_DARK);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Skor tertinggi tiap pemain per mode");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_MUTED);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        JPanel tabRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        tabRow.setOpaque(false);
        for (int i = 0; i < MODES.length; i++) {
            final String mode = MODES[i];
            tabs[i] = new ModeTab(mode);
            tabs[i].addActionListener(e -> loadMode(mode));
            tabRow.add(tabs[i]);
        }

        header.add(title);
        header.add(Box.createVerticalStrut(3));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(10));
        header.add(tabRow);

        // Tabel (Peringkat, Pemain, Skor, Waktu, Tanggal)
        String[] columns = { "#", "Pemain", "Skor", "Waktu", "Tanggal" };
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = createStyledTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SOFT, 1, true));
        scrollPane.getViewport().setBackground(Color.WHITE);

        lblMessage.setFont(new Font("SansSerif", Font.ITALIC, 13));
        lblMessage.setForeground(TEXT_MUTED);

        centerContent.setOpaque(false);
        centerContent.add(scrollPane, "TABLE");
        centerContent.add(lblMessage, "MESSAGE");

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

        // Mode awal = mode yang sedang dipilih di menu
        String start = MODES[1];
        for (String m : MODES) {
            if (m.equals(initialMode)) {
                start = m;
            }
        }
        loadMode(start);
    }

    private void loadMode(String mode) {
        for (ModeTab t : tabs) {
            t.setActive(t.getMode().equals(mode));
        }
        model.setRowCount(0);
        lblMessage.setText("Memuat leaderboard " + mode + "...");
        centerLayout.show(centerContent, "MESSAGE");

        // Penerapan abstract class SwingWorker
        SwingWorker<List<GameHistory>, Void> worker = new SwingWorker<List<GameHistory>, Void>() {
            @Override
            protected List<GameHistory> doInBackground() throws Exception {
                // Dijalankan di background thread (tidak membuat UI lag)
                return historyDao.getLeaderboardByMode(mode, TOP_LIMIT);
            }

            @Override
            protected void done() {
                // Dijalankan kembali di UI thread (aman untuk update JTable)
                try {
                    List<GameHistory> list = get();
                    if (list.isEmpty()) {
                        lblMessage.setText("Belum ada skor untuk mode " + mode + ".");
                        centerLayout.show(centerContent, "MESSAGE");
                        return;
                    }
                    int rank = 1;
                    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                    for (GameHistory h : list) {
                        model.addRow(new String[] {
                            String.valueOf(rank++),
                            h.getPlayerName(),
                            String.valueOf(h.getScore()),
                            String.format("%02d:%02d", h.getTimeUsed() / 60, h.getTimeUsed() % 60),
                            h.getPlayedAt() != null ? h.getPlayedAt().format(fmt) : "-"
                        });
                    }
                    centerLayout.show(centerContent, "TABLE");
                } catch (Exception e) {
                    System.err.println("Gagal memuat leaderboard: " + e.getMessage());
                    lblMessage.setText("Gagal memuat leaderboard. Periksa koneksi database.");
                    centerLayout.show(centerContent, "MESSAGE");
                }
            }
        };
        worker.execute();
    }

    private JTable createStyledTable(DefaultTableModel tableModel) {
        JTable table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(TEXT_DARK);
        table.setGridColor(new Color(235, 228, 218));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(232, 240, 232));
        table.setSelectionForeground(TEXT_DARK);
        table.getTableHeader().setReorderingAllowed(false);

        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("SansSerif", Font.BOLD, 12));
        th.setForeground(TEXT_DARK);
        th.setBackground(HEADER_BG);
        th.setPreferredSize(new Dimension(th.getWidth(), 32));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SOFT));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                }
                setHorizontalAlignment(col == 1 || col == 4 ? SwingConstants.LEFT : SwingConstants.CENTER);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(70);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(140);
        return table;
    }

    // Tombol pilihan mode (menyala jika sedang aktif)
    private static class ModeTab extends JButton {
        private final String mode;
        private boolean active = false;

        ModeTab(String mode) {
            super(mode);
            this.mode = mode;
            setPreferredSize(new Dimension(130, 30));
            setForeground(TEXT_DARK);
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        String getMode() {
            return mode;
        }

        void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            Color base = active ? BTN_PURPLE : new Color(240, 234, 224);
            Color fill = getModel().isRollover() ? base.brighter() : base;
            int shadow = 3;

            g2.setColor(active ? base.darker() : BORDER_SOFT);
            g2.fillRoundRect(0, shadow, w, h - shadow, 16, 16);
            g2.setColor(fill);
            g2.fillRoundRect(0, active ? 0 : 1, w, h - shadow, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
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