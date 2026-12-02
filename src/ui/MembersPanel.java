package ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.User;
import service.GymService;

/**
 * Purpose: Screen 2 - Member directory table and new member registration with input validation.
 */
public class MembersPanel extends JPanel {
    private GymService service;
    private MainWindow mainWindow;
    private DefaultTableModel tableModel;

    private JTextField idField;
    private JTextField nameField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField loyaltyField;

    public MembersPanel(GymService service, MainWindow mainWindow) {
        this.service = service;
        this.mainWindow = mainWindow;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = { "ID", "Name", "Phone", "Email", "Tier", "Status", "Days Left", "Trainer" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(3, 4, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Register New Member (Use Case 1)"));

        idField = new JTextField();
        nameField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        loyaltyField = new JTextField("0");

        formPanel.add(new JLabel("Member ID (e.g. M005):"));
        formPanel.add(idField);
        formPanel.add(new JLabel("Full Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Loyalty Years:"));
        formPanel.add(loyaltyField);

        JButton registerBtn = new JButton("Register Member");
        registerBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleRegister();
            }
        });
        formPanel.add(new JLabel(""));
        formPanel.add(registerBtn);

        add(formPanel, BorderLayout.SOUTH);
    }

    private void handleRegister() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String loyaltyRaw = loyaltyField.getText().trim();

        if (id.isEmpty() || name.isEmpty() || phone.isEmpty() || email.isEmpty() || loyaltyRaw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All registration fields are required.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int loyalty;
        try {
            loyalty = Integer.parseInt(loyaltyRaw);
            if (loyalty < 0) {
                JOptionPane.showMessageDialog(this, "Loyalty years cannot be negative.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Loyalty years must be a valid integer.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User newUser = new User(id, name, phone, email, loyalty);
        boolean ok = service.memberRegistration(newUser);
        if (ok) {
            JOptionPane.showMessageDialog(this, service.getLastMessage(),
                    "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
            idField.setText("");
            nameField.setText("");
            phoneField.setText("");
            emailField.setText("");
            loyaltyField.setText("0");
            mainWindow.refreshAllScreens();
        } else {
            JOptionPane.showMessageDialog(this, service.getLastMessage(),
                    "Registration Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        int today = service.getCurrentDay();
        for (int i = 0; i < service.getUserCount(); i++) {
            User u = service.getUsers()[i];
            boolean active = u.hasActiveSubscription(today);
            tableModel.addRow(new Object[] {
                u.getId(),
                u.getName(),
                u.getPhone(),
                u.getEmail(),
                u.getSubscription().getTier(),
                active ? "ACTIVE" : "EXPIRED",
                u.getSubscription().calculateDaysRemaining(today),
                u.getTrainerId()
            });
        }
    }
}