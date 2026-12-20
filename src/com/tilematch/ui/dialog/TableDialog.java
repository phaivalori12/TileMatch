package tilematch.ui.dialog;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import tilematch.ui.Theme;

public abstract class TableDialog extends BaseDialog {
    protected final DefaultTableModel model;

    protected TableDialog(Frame owner, String title, int width, int height, String... columns) {
        super(owner, title, width, height);
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // tabel hanya untuk dibaca
            }
        };
    }

    // Wajib diisi subclass
    protected abstract int getAlignment(int column);   // SwingConstants.LEFT / CENTER
    protected abstract int[] getColumnWidths();

    // Isi default: tabel dalam scroll pane (boleh di-override)
    @Override
    protected JComponent createContent() {
        return createTableScroll();
    }

    protected final JScrollPane createTableScroll() {
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(Theme.plain(12));
        table.setForeground(Theme.TEXT_DARK);
        table.setGridColor(Theme.TABLE_GRID);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(Theme.TABLE_SELECTION);
        table.setSelectionForeground(Theme.TEXT_DARK);
        table.getTableHeader().setReorderingAllowed(false);

        JTableHeader th = table.getTableHeader();
        th.setFont(Theme.bold(12));
        th.setForeground(Theme.TEXT_DARK);
        th.setBackground(Theme.TABLE_HEADER_BG);
        th.setPreferredSize(new Dimension(th.getWidth(), 32));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_SOFT));

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : Theme.TABLE_ROW_ALT);
                }
                setHorizontalAlignment(getAlignment(col));
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        };

        int[] widths = getColumnWidths();
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_SOFT, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }
}