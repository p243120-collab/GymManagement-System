package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Attendance;
import model.Notification;
import service.GymService;

/**
 * Purpose: Screen 5 - Notification queue (DIP dispatcher) and attendance logs viewer.
 */
public class NotificationsLogsPanel extends JPanel {
    private GymService service;
    private MainWindow mainWindow;
    private DefaultTableModel notifModel;
    private DefaultTableModel attendanceModel;

    public NotificationsLogsPanel(GymService service, MainWindow mainWindow) {
        this.service = service;
        this.mainWindow = mainWindow;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton queueRemindersBtn = new JButton("Queue Expiry Reminders (<=5 Days)");
        queueRemindersBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int count = service.sendExpiryReminders();
                JOptionPane.showMessageDialog(NotificationsLogsPanel.this,
                        count + " expiry reminder(s) queued.");
                mainWindow.refreshAllScreens();
            }
        });

        JButton dispatchBtn = new JButton("Dispatch Pending Notifications");
        dispatchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int sent = service.dispatchPending();
                JOptionPane.showMessageDialog(NotificationsLogsPanel.this,
                        sent + " notification(s) dispatched via "
                        + service.getDispatcher().getClass().getSimpleName());
                mainWindow.refreshAllScreens();
            }
        });

        topActions.add(queueRemindersBtn);
        topActions.add(dispatchBtn);
        add(topActions, BorderLayout.NORTH);

        JPanel tablesPanel = new JPanel(new GridLayout(2, 1, 10, 10));

        notifModel = new DefaultTableModel(new String[] { "ID", "Day", "Recipient", "Message", "Sent" }, 0);
        JScrollPane notifScroll = new JScrollPane(new JTable(notifModel));
        notifScroll.setBorder(BorderFactory.createTitledBorder("Notifications Log"));

        attendanceModel = new DefaultTableModel(new String[] { "Log ID", "Member ID", "Date", "Method", "Verified" }, 0);
        JScrollPane attScroll = new JScrollPane(new JTable(attendanceModel));
        attScroll.setBorder(BorderFactory.createTitledBorder("Attendance Check-In Logs"));

        tablesPanel.add(notifScroll);
        tablesPanel.add(attScroll);
        add(tablesPanel, BorderLayout.CENTER);
    }

    public void refreshLogs() {
        notifModel.setRowCount(0);
        for (int i = 0; i < service.getNotificationCount(); i++) {
            Notification n = service.getNotifications()[i];
            notifModel.addRow(new Object[] {
                n.getNotificationId(),
                "Day " + n.getDayCreated(),
                n.getRecipient(),
                n.getBody(),
                n.isSent() ? "SENT" : "PENDING"
            });
        }

        attendanceModel.setRowCount(0);
        for (int i = 0; i < service.getLogCount(); i++) {
            Attendance a = service.getLogs()[i];
            attendanceModel.addRow(new Object[] {
                a.getLogId(),
                a.getUserId(),
                a.getDateLabel(),
                a.getMethod(),
                a.isVerified() ? "YES" : "NO"
            });
        }
    }
}