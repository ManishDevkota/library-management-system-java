import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TransactionsPanel extends JPanel {

    private final LibraryService service;
    private final DefaultTableModel tableModel;

    public TransactionsPanel(LibraryService service) {
        this.service = service;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableModel = new DefaultTableModel(
                new Object[]{"TxnID", "BookID", "MemberID", "Issued", "Due", "Returned", "Fine", "Overdue?"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(tableModel);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton allBtn = new JButton("All Transactions");
        JButton activeBtn = new JButton("Active (Not Returned)");
        JButton overdueBtn = new JButton("Overdue Only");
        topPanel.add(allBtn);
        topPanel.add(activeBtn);
        topPanel.add(overdueBtn);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        allBtn.addActionListener(e -> refreshTable(service.getAllTransactions()));
        activeBtn.addActionListener(e -> refreshTable(service.getActiveTransactions()));
        overdueBtn.addActionListener(e -> refreshTable(service.getOverdueTransactions()));

        refreshTable(service.getAllTransactions());
    }

    public void refreshTable(List<Transaction> transactions) {
        tableModel.setRowCount(0);
        for (Transaction t : transactions) {
            tableModel.addRow(new Object[]{
                    t.getId(), t.getBookId(), t.getMemberId(), t.getIssueDate(), t.getDueDate(),
                    t.isReturned() ? t.getReturnDate().toString() : "-",
                    String.format("%.2f", t.getFineAmount()),
                    t.isOverdue() ? "Yes" : "No"
            });
        }
    }
}
