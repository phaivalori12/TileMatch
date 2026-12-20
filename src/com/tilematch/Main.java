package tilematch;

import javax.swing.SwingUtilities;
import tilematch.ui.MainFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}