import javax.swing.*;
import java.awt.*;

public class IssueReturnPanel extends JPanel {

    private final LibraryService service;
    private final JTextField bookIdField = new JTextField(6);
    private final JTextField memberIdField = new JTextField(6);
    private final JTextField transactionIdField = new JTextField(6);
    private final JTextArea logArea = new JTextArea(12, 50);

    public IssueReturnPanel(LibraryService service) {
        this.service = service;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel issuePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        issuePanel.setBorder(BorderFactory.createTitledBorder("Issue a Book"));
        issuePanel.add(new JLabel("Book ID:"));
        issuePanel.add(bookIdField);
        issuePanel.add(new JLabel("Member ID:"));
        issuePanel.add(memberIdField);
        JButton issueBtn = new JButton("Issue");
        issuePanel.add(issueBtn);

        JPanel returnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        returnPanel.setBorder(BorderFactory.createTitledBorder("Return a Book"));
        returnPanel.add(new JLabel("Transaction ID:"));
        returnPanel.add(transactionIdField);
        JButton returnBtn = new JButton("Return");
        returnPanel.add(returnBtn);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(issuePanel);
        topPanel.add(returnPanel);

        logArea.setEditable(false);
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(logArea), BorderLayout.CENTER);

        issueBtn.addActionListener(e -> onIssue());
        returnBtn.addActionListener(e -> onReturn());
    }

    private void onIssue() {
        try {
            int bookId = Integer.parseInt(bookIdField.getText().trim());
            int memberId = Integer.parseInt(memberIdField.getText().trim());
            Transaction txn = service.issueBook(bookId, memberId);
            log("Issued -> Transaction #" + txn.getId() + " | Book " + bookId + " to Member " + memberId
                    + " | due " + txn.getDueDate());
        } catch (NumberFormatException ex) {
            log("Error: Book ID and Member ID must be numbers.");
        } catch (BookNotFoundException | MemberNotFoundException | BookNotAvailableException ex) {
            log("Error: " + ex.getMessage());
        }
    }

    private void onReturn() {
        try {
            int txnId = Integer.parseInt(transactionIdField.getText().trim());
            double fine = service.returnBook(txnId);
            if (fine > 0) {
                log("Returned -> Transaction #" + txnId + " | Late fine charged: " + fine);
            } else {
                log("Returned -> Transaction #" + txnId + " | Returned on time, no fine.");
            }
        } catch (NumberFormatException ex) {
            log("Error: Transaction ID must be a number.");
        } catch (TransactionNotFoundException | BookNotFoundException ex) {
            log("Error: " + ex.getMessage());
        }
    }

    private void log(String message) {
        logArea.append(message + System.lineSeparator());
    }
}
