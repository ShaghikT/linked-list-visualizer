package linkedlistviz;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import linkedlistviz.ui.MainWindow;

/** Entry point. Run with: java -cp out linkedlistviz.App */
public final class App {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // fall back to the default look and feel
            }
            new MainWindow().setVisible(true);
        });
    }
}
