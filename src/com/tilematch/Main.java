package tilematch;

import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import tilematch.database.DatabaseConnection;
import tilematch.ui.MainFrame;

public class Main {
    public static void main(String[] args) {
        try {
            DatabaseConnection.initializeDatabase();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    null,
                    "Gagal menyiapkan database TileMatch. Pastikan MySQL aktif dan akun "
                            + "database memiliki izin membuat database.\n\nDetail: " + e.getMessage(),
                    "Database error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}