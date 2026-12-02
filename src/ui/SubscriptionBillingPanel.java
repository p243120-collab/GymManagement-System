package ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.CardPaymentStrategy;
import model.CashPaymentStrategy;
import model.Invoice;
import model.PaymentStrategy;
import model.Plan;
import model.User;
import model.WalletPaymentStrategy;
import service.GymService;

/**
 * Purpose: Screen 3 - Subscription renewal & billing using SRP BillingCalculator and OCP PaymentStrategy.
 */
public class SubscriptionBillingPanel extends JPanel {
    private GymService service;
    private MainWindow mainWindow;
    private DefaultTableModel invoiceModel;

    private JTextField memberIdField;
    private JComboBox<String> planCombo;
    private JComboBox<String> methodCombo;
    private JTextField credentialField;
    private JTextField securityCodeField;
    private JCheckBox loyalCheckBox;

    public SubscriptionBillingPanel(GymService service, MainWindow mainWindow) {
        this.service = service;
        this.mainWindow = mainWindow;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridLayout(4, 4, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Process Subscription Payment (Use Case 2 — SRP + OCP)"));

        memberIdField = new JTextField("M002");
        planCombo = new JComboBox<String>();
        for (int i = 0; i < service.getPlanCount(); i++) {
            Plan p = service.getPlans()[i];
            planCombo.addItem(p.getPlanId() + " - " + p.getTier() + " (Rs." + p.getFees() + " x " + p.getDuration() + "m)");
        }
        methodCombo = new JComboBox<String>(new String[] { "CARD", "CASH", "WALLET" });
        credentialField = new JTextField("1234567812345678");
        securityCodeField = new JTextField("123");
        loyalCheckBox = new JCheckBox("Apply Loyalty Discount");

        formPanel.add(new JLabel("Member ID:"));
        formPanel.add(memberIdField);
        formPanel.add(new JLabel("Select Plan:"));
        formPanel.add(planCombo);
        formPanel.add(new JLabel("Payment Mode:"));
        formPanel.add(methodCombo);
        formPanel.add(new JLabel("Card# (16) / Wallet# (11+):"));
        formPanel.add(credentialField);
        formPanel.add(new JLabel("CVV (3) / PIN (4):"));
        formPanel.add(securityCodeField);
        formPanel.add(loyalCheckBox);

        JButton payBtn = new JButton("Process Payment");
        payBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handlePayment();
            }
        });
        formPanel.add(new JLabel(""));
        formPanel.add(payBtn);

        add(formPanel, BorderLayout.NORTH);

        String[] cols = { "Invoice ID", "Issue Day", "Tax (10%)", "Total (Rs.)", "Status", "Payment ID" };
        invoiceModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        add(new JScrollPane(new JTable(invoiceModel)), BorderLayout.CENTER);
    }

    private void handlePayment() {
        String userId = memberIdField.getText().trim();
        if (userId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Member ID cannot be empty.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int selectedIdx = planCombo.getSelectedIndex();
        if (selectedIdx < 0) return;
        int planId = service.getPlans()[selectedIdx].getPlanId();
        String mode = (String) methodCombo.getSelectedItem();

        PaymentStrategy strategy;
        if ("CARD".equals(mode)) {
            strategy = new CardPaymentStrategy();
        } else if ("WALLET".equals(mode)) {
            strategy = new WalletPaymentStrategy();
        } else {
            strategy = new CashPaymentStrategy();
        }

        User user = service.findUser(userId);
        boolean loyal = loyalCheckBox.isSelected() || (user != null && user.isLoyalMember());

        boolean ok = service.subscriptionPayment(
                userId, planId, strategy,
                credentialField.getText().trim(),
                securityCodeField.getText().trim(),
                loyal
        );

        JOptionPane.showMessageDialog(
                this,
                service.getLastMessage(),
                ok ? "Payment Approved" : "Payment Declined",
                ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE
        );
        mainWindow.refreshAllScreens();
    }

    public void refreshInvoices() {
        invoiceModel.setRowCount(0);
        for (int i = 0; i < service.getInvoiceCount(); i++) {
            Invoice inv = service.getInvoices()[i];
            invoiceModel.addRow(new Object[] {
                inv.getInvoiceId(),
                "Day " + inv.getIssueDate(),
                inv.getTaxAmount(),
                inv.getTotalAmount(),
                inv.isPaid() ? "PAID" : "UNPAID",
                inv.getPaymentId()
            });
        }
    }
}