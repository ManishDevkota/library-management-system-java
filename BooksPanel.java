import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BooksPanel extends JPanel {

    private final LibraryService service;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField = new JTextField(15);

    public BooksPanel(LibraryService service) {
        this.service = service;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Title", "Author", "ISBN", "Category", "Available", "Total"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add Book");
        JButton removeBtn = new JButton("Remove Selected");
        JButton refreshBtn = new JButton("Refresh");
        JButton searchBtn = new JButton("Search");

        topPanel.add(addBtn);
        topPanel.add(removeBtn);
        topPanel.add(refreshBtn);
        topPanel.add(new JLabel("   Search:"));
        topPanel.add(searchField);
        topPanel.add(searchBtn);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        addBtn.addActionListener(e -> onAddBook());
        removeBtn.addActionListener(e -> onRemoveBook());
        refreshBtn.addActionListener(e -> refreshTable(service.getAllBooks()));
        searchBtn.addActionListener(e -> refreshTable(service.searchBooks(searchField.getText().trim())));

        refreshTable(service.getAllBooks());
    }

    private void onAddBook() {
        JTextField titleF = new JTextField();
        JTextField authorF = new JTextField();
        JTextField isbnF = new JTextField();
        JTextField categoryF = new JTextField();
        JTextField copiesF = new JTextField();

        Object[] fields = {
                "Title:", titleF, "Author:", authorF, "ISBN:", isbnF,
                "Category:", categoryF, "Number of copies:", copiesF
        };

        int result = JOptionPane.showConfirmDialog(this, fields, "Add New Book", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            int copies = Integer.parseInt(copiesF.getText().trim());
            service.addBook(titleF.getText().trim(), authorF.getText().trim(),
                    isbnF.getText().trim(), categoryF.getText().trim(), copies);
            refreshTable(service.getAllBooks());
            JOptionPane.showMessageDialog(this, "Book added successfully.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Number of copies must be a whole number.",
                    "Invalid input", JOptionPane.ERROR_MESSAGE);
        } catch (DuplicateEntryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Duplicate book", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void onRemoveBook() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a book first.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        try {
            service.removeBook(id);
            refreshTable(service.getAllBooks());
        } catch (BookNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshTable(List<Book> books) {
        tableModel.setRowCount(0);
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                    b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(),
                    b.getCategory(), b.getAvailableCopies(), b.getTotalCopies()
            });
        }
    }
}
