import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MembersPanel extends JPanel {

    private final LibraryService service;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public MembersPanel(LibraryService service) {
        this.service = service;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Name", "Email", "Phone", "Member Since"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add Member");
        JButton removeBtn = new JButton("Remove Selected");
        JButton refreshBtn = new JButton("Refresh");
        topPanel.add(addBtn);
        topPanel.add(removeBtn);
        topPanel.add(refreshBtn);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        addBtn.addActionListener(e -> onAddMember());
        removeBtn.addActionListener(e -> onRemoveMember());
        refreshBtn.addActionListener(e -> refreshTable(service.getAllMembers()));

        refreshTable(service.getAllMembers());
    }

    private void onAddMember() {
        JTextField nameF = new JTextField();
        JTextField emailF = new JTextField();
        JTextField phoneF = new JTextField();
        Object[] fields = {"Name:", nameF, "Email:", emailF, "Phone:", phoneF};

        int result = JOptionPane.showConfirmDialog(this, fields, "Add New Member", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        if (nameF.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name cannot be empty.", "Invalid input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        service.addMember(nameF.getText().trim(), emailF.getText().trim(), phoneF.getText().trim());
        refreshTable(service.getAllMembers());
        JOptionPane.showMessageDialog(this, "Member added successfully.");
    }

    private void onRemoveMember() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a member first.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        try {
            service.removeMember(id);
            refreshTable(service.getAllMembers());
        } catch (MemberNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshTable(List<Member> members) {
        tableModel.setRowCount(0);
        for (Member m : members) {
            tableModel.addRow(new Object[]{
                    m.getId(), m.getName(), m.getEmail(), m.getPhone(), m.getMembershipDate()
            });
        }
    }
}
