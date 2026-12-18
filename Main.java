import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        LibraryService service = new LibraryService();

        // Start the background auto-save thread (saves every 30 seconds).
        AutoSaveThread autoSaveThread = new AutoSaveThread(service, 30);
        autoSaveThread.start();

        // Build and show the GUI on the Swing Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(service, autoSaveThread);
            frame.setVisible(true);
        });
    }
}
