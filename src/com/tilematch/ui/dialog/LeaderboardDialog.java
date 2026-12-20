package tilematch.ui.dialog;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import tilematch.dao.GameHistoryDAO;
import tilematch.model.GameHistory;
import tilematch.ui.Theme;

public class LeaderboardDialog extends TableDialog {
    private static final String[] MODES = { "Quick Meadow", "Garden Pavilion", "Bloom Terrace" };
    private static final int TOP_LIMIT = 10;

    private final GameHistoryDAO historyDao = new GameHistoryDAO();
    private final CardLayout centerLayout = new CardLayout();
    private final JPanel centerContent = new JPanel(centerLayout);
    private final JLabel lblMessage = new JLabel("", SwingConstants.CENTER);
    private final ModeTab[] tabs = new ModeTab[MODES.length];

    public LeaderboardDialog(JFrame owner, String initialMode) {
        super(owner, "Leaderboard", 600, 470, "#", "Pemain", "Skor", "Waktu", "Tanggal");
        build();

        // Mode awal = mode yang sedang dipilih di menu
        String start = MODES[1];
        for (String m : MODES) {
            if (m.equals(initialMode)) {
                start = m;
            }
        }
        loadMode(start);
    }

    @Override
    protected JComponent createHeader() {
        JPanel block = buildTitleBlock("Leaderboard", "Skor tertinggi tiap pemain per mode");

        JPanel tabRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        tabRow.setOpaque(false);
        for (int i = 0; i < MODES.length; i++) {
            final String mode = MODES[i];
            tabs[i] = new ModeTab(mode);
            tabs[i].addActionListener(e -> loadMode(mode));
            tabRow.add(tabs[i]);
        }

        block.add(Box.createVerticalStrut(10));
        block.add(tabRow);
        return block;
    }

    @Override
    protected JComponent createContent() {
        lblMessage.setFont(Theme.italic(13));
        lblMessage.setForeground(Theme.TEXT_MUTED);

        centerContent.setOpaque(false);
        centerContent.add(createTableScroll(), "TABLE");
        centerContent.add(lblMessage, "MESSAGE");
        return centerContent;
    }

    @Override
    protected int getAlignment(int column) {
        return (column == 1 || column == 4) ? SwingConstants.LEFT : SwingConstants.CENTER;
    }

    @Override
    protected int[] getColumnWidths() {
        return new int[] { 40, 150, 70, 70, 140 };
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
                return historyDao.getLeaderboardByMode(mode, TOP_LIMIT);
            }

            @Override
            protected void done() {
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

    // Tombol pilihan mode (menyala jika sedang aktif)
    private static class ModeTab extends JButton {
        private final String mode;
        private boolean active = false;

        ModeTab(String mode) {
            super(mode);
            this.mode = mode;
            setPreferredSize(new Dimension(130, 30));
            setForeground(Theme.TEXT_DARK);
            setFont(Theme.bold(12));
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
            Color base = active ? Theme.BTN_PURPLE : Theme.TAB_INACTIVE;
            Color fill = getModel().isRollover() ? base.brighter() : base;
            int shadow = 3;

            g2.setColor(active ? base.darker() : Theme.BORDER_SOFT);
            g2.fillRoundRect(0, shadow, w, h - shadow, 16, 16);
            g2.setColor(fill);
            g2.fillRoundRect(0, active ? 0 : 1, w, h - shadow, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}