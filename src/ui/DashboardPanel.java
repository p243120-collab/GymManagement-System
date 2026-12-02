package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import model.Emailable;
import model.Invoice;
import model.Person;
import model.Printable;
import model.Receipt;
import model.Staff;
import service.GymService;

/**
 * Purpose: Screen 1 - Summary dashboard and interactive runtime polymorphism & ISP demonstration.
 */
public class DashboardPanel extends JPanel {
    private GymService service;
    private Staff deskStaff;
    private JLabel totalMembersLabel;
    private JLabel activeMembersLabel;
    private JLabel expiredMembersLabel;
    private JLabel revenueLabel;
    private JTextArea outputArea;

    public DashboardPanel(GymService service, Staff deskStaff) {
        this.service = service;
        this.deskStaff = deskStaff;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 10, 10));
        totalMembersLabel = new JLabel("Total Members: 0");
        activeMembersLabel = new JLabel("Active: 0");
        expiredMembersLabel = new JLabel("Expired: 0");
        revenueLabel = new JLabel("Revenue: Rs.0.0");

        totalMembersLabel.setBorder(BorderFactory.createTitledBorder("Members"));
        activeMembersLabel.setBorder(BorderFactory.createTitledBorder("Active Status"));
        expiredMembersLabel.setBorder(BorderFactory.createTitledBorder("Expired Status"));
        revenueLabel.setBorder(BorderFactory.createTitledBorder("Total Revenue"));

        statsGrid.add(totalMembersLabel);
        statsGrid.add(activeMembersLabel);
        statsGrid.add(expiredMembersLabel);
        statsGrid.add(revenueLabel);
        add(statsGrid, BorderLayout.NORTH);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton polyPersonBtn = new JButton("Demo Person Polymorphism");
        polyPersonBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                runPersonPolymorphismDemo();
            }
        });

        JButton ispDemoBtn = new JButton("Demo ISP (Printable vs Emailable)");
        ispDemoBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                runIspDemo();
            }
        });

        btnPanel.add(polyPersonBtn);
        btnPanel.add(ispDemoBtn);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void runPersonPolymorphismDemo() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RUNTIME POLYMORPHISM (Person[] Hierarchy) ===\n");
        Person[] people = new Person[service.getUserCount() + service.getTrainerCount() + 1];
        int idx = 0;
        people[idx++] = deskStaff;
        for (int i = 0; i < service.getUserCount(); i++) people[idx++] = service.getUsers()[i];
        for (int i = 0; i < service.getTrainerCount(); i++) people[idx++] = service.getTrainers()[i];
        for (int i = 0; i < idx; i++) {
            sb.append(" -> ").append(people[i].getSummary()).append("\n");
        }
        outputArea.setText(sb.toString());
    }

    private void runIspDemo() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== INTERFACE SEGREGATION PRINCIPLE (ISP) DEMO ===\n");
        Invoice sampleInvoice = new Invoice(999, 5000.0, service.getCurrentDay());
        sampleInvoice.markPaid();
        Receipt sampleReceipt = new Receipt(sampleInvoice, "TXN100999", service.getCurrentDay());

        Printable[] printables = new Printable[] { sampleInvoice, sampleReceipt };
        for (Printable p : printables) {
            sb.append("[Printable] ").append(p.getPrintableText()).append("\n");
        }
        sb.append("\nNote: Invoice implements Printable ONLY (not forced into Emailable).\n");
        Emailable emailDoc = sampleReceipt;
        boolean sent = emailDoc.sendDigitalReceipt("member@gym.com");
        sb.append("[Emailable] Receipt digital email sent = ").append(sent).append("\n");
        outputArea.setText(sb.toString());
    }

    public void refresh() {
        int total = service.getUserCount();
        int active = GymService.countActiveMembers(service.getUsers(), total, service.getCurrentDay());
        int expired = total - active;
        totalMembersLabel.setText("Total Members: " + total);
        activeMembersLabel.setText("Active: " + active);
        expiredMembersLabel.setText("Expired: " + expired);
        revenueLabel.setText("Revenue: Rs." + service.totalRevenue());
        if (outputArea.getText().isEmpty()) {
            runPersonPolymorphismDemo();
        }
    }
}