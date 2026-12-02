package ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Staff;
import model.Trainer;
import service.GymService;

/**
 * Purpose: Screen 4 - Member daily check-in and trainer slot assignment.
 */
public class CheckInTrainerPanel extends JPanel {
    private GymService service;
    private Staff deskStaff;
    private MainWindow mainWindow;

    private JTextField checkInMemberField;
    private JComboBox<String> checkInMethodCombo;
    private JTextField assignMemberField;
    private JComboBox<String> trainerCombo;
    private JComboBox<String> slotCombo;
    private DefaultTableModel trainerTableModel;

    public CheckInTrainerPanel(GymService service, Staff deskStaff, MainWindow mainWindow) {
        this.service = service;
        this.deskStaff = deskStaff;
        this.mainWindow = mainWindow;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topForms = new JPanel(new GridLayout(1, 2, 10, 10));

        JPanel checkInPanel = new JPanel(new GridLayout(3, 2, 6, 6));
        checkInPanel.setBorder(BorderFactory.createTitledBorder("Member Check-In"));
        checkInMemberField = new JTextField("M001");
        checkInMethodCombo = new JComboBox<String>(new String[] { "QR", "RFID", "Manual Desk (" + deskStaff.getId() + ")" });
        JButton checkInBtn = new JButton("Check In Member");
        checkInBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String id = checkInMemberField.getText().trim();
                if (id.isEmpty()) {
                    JOptionPane.showMessageDialog(CheckInTrainerPanel.this, "Member ID is required.",
                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                boolean ok = service.checkIn(id, (String) checkInMethodCombo.getSelectedItem());
                JOptionPane.showMessageDialog(CheckInTrainerPanel.this, service.getLastMessage(),
                        ok ? "Check-In Allowed" : "Check-In Denied",
                        ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
                mainWindow.refreshAllScreens();
            }
        });
        checkInPanel.add(new JLabel("Member ID:"));
        checkInPanel.add(checkInMemberField);
        checkInPanel.add(new JLabel("Scan Method:"));
        checkInPanel.add(checkInMethodCombo);
        checkInPanel.add(new JLabel(""));
        checkInPanel.add(checkInBtn);

        JPanel trainerPanel = new JPanel(new GridLayout(4, 2, 6, 6));
        trainerPanel.setBorder(BorderFactory.createTitledBorder("Assign Personal Trainer"));
        assignMemberField = new JTextField("M003");
        trainerCombo = new JComboBox<String>();
        for (int i = 0; i < service.getTrainerCount(); i++) {
            Trainer t = service.getTrainers()[i];
            trainerCombo.addItem(t.getId() + " - " + t.getName() + " (" + t.getSpecialization() + ")");
        }
        slotCombo = new JComboBox<String>(new String[] { "Morning", "Afternoon", "Evening" });
        JButton assignBtn = new JButton("Assign Trainer");
        assignBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String id = assignMemberField.getText().trim();
                if (id.isEmpty()) {
                    JOptionPane.showMessageDialog(CheckInTrainerPanel.this, "Member ID is required.",
                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                int idx = trainerCombo.getSelectedIndex();
                if (idx < 0) return;
                String trainerId = service.getTrainers()[idx].getId();
                boolean ok = service.assignTrainer(id, trainerId, (String) slotCombo.getSelectedItem());
                JOptionPane.showMessageDialog(CheckInTrainerPanel.this, service.getLastMessage(),
                        ok ? "Trainer Assigned" : "Assignment Failed",
                        ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
                mainWindow.refreshAllScreens();
            }
        });

        trainerPanel.add(new JLabel("Member ID:"));
        trainerPanel.add(assignMemberField);
        trainerPanel.add(new JLabel("Trainer:"));
        trainerPanel.add(trainerCombo);
        trainerPanel.add(new JLabel("Time Slot:"));
        trainerPanel.add(slotCombo);
        trainerPanel.add(new JLabel(""));
        trainerPanel.add(assignBtn);

        topForms.add(checkInPanel);
        topForms.add(trainerPanel);
        add(topForms, BorderLayout.NORTH);

        String[] cols = { "Trainer ID", "Name", "Specialization", "Assigned / Max Capacity" };
        trainerTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        add(new JScrollPane(new JTable(trainerTableModel)), BorderLayout.CENTER);
    }

    public void refreshData() {
        trainerTableModel.setRowCount(0);
        for (int i = 0; i < service.getTrainerCount(); i++) {
            Trainer t = service.getTrainers()[i];
            trainerTableModel.addRow(new Object[] {
                t.getId(),
                t.getName(),
                t.getSpecialization(),
                t.getAssignedCount() + " / " + t.getMaxCapacity()
            });
        }
    }
}