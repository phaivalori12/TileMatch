package tilematch.ui.dialog;

import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import tilematch.ui.Theme;

public class HistoryDialog extends TableDialog {
    private final String playerName;

    public HistoryDialog(JFrame owner, String playerName, List<String[]> historyRows) {
        super(owner, "Riwayat Bermain", 540, 390, "Mode", "Skor", "Waktu", "Tanggal");
        this.playerName = playerName;

        if (historyRows != null) {
            for (String[] row : historyRows) {
                model.addRow(row);
            }
        }
        build();
    }

    @Override
    protected JComponent createHeader() {
        return buildTitleBlock("Riwayat Permainan", "Pemain: " + playerName);
    }

    @Override
    protected JComponent createContent() {
        if (model.getRowCount() == 0) {
            JLabel empty = new JLabel("Belum ada riwayat permainan untuk akun ini.", SwingConstants.CENTER);
            empty.setFont(Theme.italic(13));
            empty.setForeground(Theme.TEXT_MUTED);
            empty.setBorder(new EmptyBorder(40, 0, 40, 0));
            return empty;
        }
        return createTableScroll();
    }

    @Override
    protected int getAlignment(int column) {
        return (column == 1 || column == 2) ? SwingConstants.CENTER : SwingConstants.LEFT;
    }

    @Override
    protected int[] getColumnWidths() {
        return new int[] { 145, 70, 85, 140 };
    }
}