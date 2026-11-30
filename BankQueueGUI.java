// This class builds the window and connects buttons to the queue manager.
import javax.swing.*;
import java.awt.*;

public class BankQueueGUI extends JFrame {
    private final BankQueueManager manager = new BankQueueManager();
    private final JTextField nameField = new JTextField(15);
    private final JComboBox<String> serviceBox = new JComboBox<>(
            new String[]{"Deposit", "Withdrawal", "Account Opening", "Loan Enquiry", "Other"});
    private final JComboBox<String> priorityBox = new JComboBox<>(new String[]{"Normal", "VIP"});
    private final JTextArea queueArea = new JTextArea(13, 70);
    private final JTextArea tellerArea = new JTextArea(5, 70);
    private final JTextArea historyArea = new JTextArea(8, 70);
    // One shared field accepts either a ticket number or a customer name.
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> tellerBox = new JComboBox<>(
            new String[]{"Teller 1", "Teller 2", "Teller 3"});
    private final JLabel statusLabel = new JLabel("Waiting customers: 0");

    public BankQueueGUI() {
        setTitle("Bank Customer Queue Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 760);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(buildRegistrationPanel(), BorderLayout.NORTH);

        queueArea.setEditable(false);
        tellerArea.setEditable(false);
        historyArea.setEditable(false);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Waiting Queue", new JScrollPane(queueArea));
        tabs.addTab("Tellers", new JScrollPane(tellerArea));
        tabs.addTab("Service History", new JScrollPane(historyArea));
        root.add(tabs, BorderLayout.CENTER);
        root.add(buildActionsPanel(), BorderLayout.SOUTH);

        add(root);
        refresh();
    }

    private JPanel buildRegistrationPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Register Customer"));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Service:"));
        panel.add(serviceBox);
        panel.add(new JLabel("Priority:"));
        panel.add(priorityBox);

        JButton addButton = new JButton("Generate Ticket");
        addButton.addActionListener(e -> registerCustomer());
        panel.add(addButton);
        return panel;
    }

    private JPanel buildActionsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 5, 5));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton callButton = new JButton("Call Next Customer");
        callButton.addActionListener(e -> callNext());
        row1.add(callButton);
        row1.add(new JLabel("Complete service at:"));
        row1.add(tellerBox);
        JButton completeButton = new JButton("Complete Service");
        completeButton.addActionListener(e -> completeService());
        row1.add(completeButton);

        // One search field and one Search button handle both names and ticket numbers.
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Search:"));
        row2.add(searchField);

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchCustomer());
        row2.add(searchButton);

        // The same input accepts either a ticket number or a customer name for cancellation.
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> cancelCustomer());
        row2.add(cancelButton);
        row2.add(statusLabel);

        panel.add(row1);
        panel.add(row2);
        return panel;
    }

    private void registerCustomer() {
        try {
            Customer.Priority priority = "VIP".equals(priorityBox.getSelectedItem())
                    ? Customer.Priority.VIP : Customer.Priority.NORMAL;
            Customer c = manager.registerCustomer(nameField.getText(),
                    (String) serviceBox.getSelectedItem(), priority);
            JOptionPane.showMessageDialog(this, "Ticket generated: " + c.getTicketNumber());
            nameField.setText("");
            refresh();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void callNext() {
        Customer c = manager.callNextCustomer();
        if (c == null) {
            JOptionPane.showMessageDialog(this,
                    manager.getWaitingCount() == 0 ? "No customers are waiting." : "All tellers are busy.");
        } else {
            JOptionPane.showMessageDialog(this, c.getTicketNumber() + " called to " + c.getTellerName());
        }
        refresh();
    }

    private void completeService() {
        Customer c = manager.completeService((String) tellerBox.getSelectedItem());
        if (c == null) JOptionPane.showMessageDialog(this, "That teller has no active customer.");
        else JOptionPane.showMessageDialog(this, c.getTicketNumber() + " service completed.");
        refresh();
    }

    // The single Search button accepts either a ticket number or a customer name.
    private void searchCustomer() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a customer name or ticket number.");
            return;
        }

        // Try ticket search first; if there is no ticket match, search by name.
        Customer c = manager.searchActiveCustomer(query);
        if (c == null) c = manager.searchHistory(query);
        if (c == null) c = manager.searchCustomerByName(query);

        JOptionPane.showMessageDialog(this,
                c == null ? "Customer not found." : c.toString());
    }

    private void cancelCustomer() {
        String identifier = searchField.getText().trim();
        if (identifier.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a customer name or ticket number to cancel.");
            return;
        }
        boolean cancelled = manager.cancelWaitingCustomer(identifier);
        JOptionPane.showMessageDialog(this, cancelled ? "Waiting customer cancelled." :
                "No matching waiting customer found. In-service customers cannot be cancelled here.");
        refresh();
    }

    private void refresh() {
        queueArea.setText(manager.getWaitingQueueText());
        tellerArea.setText(manager.getTellerStatusText());
        historyArea.setText(manager.getHistoryText());
        statusLabel.setText("Waiting customers: " + manager.getWaitingCount());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankQueueGUI().setVisible(true));
    }
}
