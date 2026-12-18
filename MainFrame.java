import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainFrame extends JFrame {

    public MainFrame(LibraryService service, AutoSaveThread autoSaveThread) {
        super("Library Management System");

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Books", new BooksPanel(service));
        tabs.addTab("Members", new MembersPanel(service));
        tabs.addTab("Issue / Return", new IssueReturnPanel(service));
        tabs.addTab("Transactions", new TransactionsPanel(service));

        setContentPane(tabs);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(900, 550);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                service.saveAll();
                autoSaveThread.stopRunning();
                dispose();
                System.exit(0);
            }
        });
    }
}
