package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import model.Staff;
import service.GymService;

/**
 * Purpose: Main Swing JFrame window housing 5 tabbed screens, JMenuBar, and system day controls.
 */
public class MainWindow extends JFrame {
    private GymService service;
    private Staff deskStaff;
    private JLabel headerLabel;
    private JTextField advanceDaysField;

    private DashboardPanel dashboardPanel;
    private MembersPanel membersPanel;
    private SubscriptionBillingPanel subscriptionPanel;
    private CheckInTrainerPanel checkInTrainerPanel;
    private NotificationsLogsPanel notificationsLogsPanel;

    public MainWindow(GymService service, Staff deskStaff) {
        this.service = service;
        this.deskStaff = deskStaff;

        setTitle("Gym Management System - Junaid Nawab (24P-3120)");
        setSize(980, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        setupMenuBar();

        JPanel topPanel = new JPanel(new BorderLayout());
        headerLabel = new JLabel("  GYM MANAGEMENT SYSTEM | System Date: Day " + service.getCurrentDay()
                + " | Staff: " + deskStaff.getName());
        topPanel.add(headerLabel, BorderLayout.WEST);

        JPanel dateControl = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        dateControl.add(new JLabel("Advance Days:"));
        advanceDaysField = new JTextField("1", 4);
        JButton advanceBtn = new JButton("Advance Day");
        advanceBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAdvanceDay();
            }
        });
        dateControl.add(advanceDaysField);
        dateControl.add(advanceBtn);
        topPanel.add(dateControl, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        dashboardPanel = new DashboardPanel(service, deskStaff);
        membersPanel = new MembersPanel(service, this);
        subscriptionPanel = new SubscriptionBillingPanel(service, this);
        checkInTrainerPanel = new CheckInTrainerPanel(service, deskStaff, this);
        notificationsLogsPanel = new NotificationsLogsPanel(service, this);

        tabs.addTab("Dashboard & Polymorphism", dashboardPanel);
        tabs.addTab("Members & Registration", membersPanel);
        tabs.addTab("Subscriptions & Billing", subscriptionPanel);
        tabs.addTab("Check-In & Trainers", checkInTrainerPanel);
        tabs.addTab("Notifications & Logs", notificationsLogsPanel);

        add(tabs, BorderLayout.CENTER);
        refreshAllScreens();
    }

    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("System");
        JMenuItem refreshItem = new JMenuItem("Refresh All Data");
        refreshItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshAllScreens();
            }
        });
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        fileMenu.add(refreshItem);
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    private void handleAdvanceDay() {
        String raw = advanceDaysField.getText().trim();
        if (raw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Advance Days field cannot be empty.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            int days = Integer.parseInt(raw);
            if (days <= 0) {
                JOptionPane.showMessageDialog(this, "Enter a positive number of days (> 0).",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            service.advanceDays(days);
            refreshAllScreens();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Days must be a valid integer.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshAllScreens() {
        headerLabel.setText("  GYM MANAGEMENT SYSTEM | System Date: Day " + service.getCurrentDay()
                + " | Staff: " + deskStaff.getName());
        dashboardPanel.refresh();
        membersPanel.refreshTable();
        subscriptionPanel.refreshInvoices();
        checkInTrainerPanel.refreshData();
        notificationsLogsPanel.refreshLogs();
    }
}