import javax.swing.SwingUtilities;

/** Starts the game. Run this file. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameGUI().setVisible(true));
    }
}
