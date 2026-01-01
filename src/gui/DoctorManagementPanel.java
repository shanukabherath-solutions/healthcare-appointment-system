package gui;

import model.Doctor;
import service.DoctorService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalTime;
import java.util.List;

public class DoctorManagementPanel extends JPanel {
    private DoctorService doctorService;
    private JTable doctorTable;
    private DefaultTableModel tableModel;

    public DoctorManagementPanel(DoctorService doctorService) {
        this.doctorService = doctorService;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Doctor Management", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"Doctor ID", "Name", "Specialty", "Experience (Years)", "Contact"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        doctorTable = new JTable(tableModel);
        add(new JScrollPane(doctorTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addBtn = new JButton("Add Doctor");
        addBtn.addActionListener(e -> showAddDialog());
        JButton updateBtn = new JButton("Update Doctor");
        updateBtn.addActionListener(e -> showUpdateDialog());
        JButton scheduleBtn = new JButton("Manage Schedule");
        scheduleBtn.addActionListener(e -> showScheduleDialog());
        JButton deleteBtn = new JButton("Remove Doctor");
        deleteBtn.addActionListener(e -> removeDoctor());
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshTable());

        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(scheduleBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(refreshBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        refreshTable();
    }

    public void refreshData() {
        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Doctor doctor : doctorService.getAllDoctors()) {
            tableModel.addRow(new Object[]{
                doctor.getDoctorId(),
                doctor.getFullName(),
                doctor.getSpecialty(),
                doctor.getExperienceYears(),
                doctor.getContactNumber()
            });
        }
    }

    private void showAddDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                     "Add Doctor", true);
        dialog.setLayout(new GridLayout(7, 2, 5, 5));
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JTextField firstNameField = new JTextField();
        JTextField lastNameField = new JTextField();
        JTextField specialtyField = new JTextField();
        JTextField experienceField = new JTextField("0");
        JTextField contactField = new JTextField();
        JTextField emailField = new JTextField();

        dialog.add(new JLabel("First Name:"));
        dialog.add(firstNameField);
        dialog.add(new JLabel("Last Name:"));
        dialog.add(lastNameField);
        dialog.add(new JLabel("Specialty:"));
        dialog.add(specialtyField);
        dialog.add(new JLabel("Experience (Years):"));
        dialog.add(experienceField);
        dialog.add(new JLabel("Contact:"));
        dialog.add(contactField);
        dialog.add(new JLabel("Email:"));
        dialog.add(emailField);

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> {
            try {
                String doctorId = doctorService.generateDoctorId();
                Doctor doctor = new Doctor(doctorId, firstNameField.getText(),
                    lastNameField.getText(), specialtyField.getText(),
                    contactField.getText(), emailField.getText());
                doctor.setExperienceYears(Integer.parseInt(experienceField.getText()));

                if (doctorService.addDoctor(doctor)) {
                    JOptionPane.showMessageDialog(dialog, "Doctor added successfully!");
                    refreshTable();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add doctor!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.add(saveBtn);
        dialog.add(cancelBtn);
        dialog.setVisible(true);
    }

    private void showUpdateDialog() {
        int selectedRow = doctorTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a doctor to update!");
            return;
        }

        String doctorId = (String) tableModel.getValueAt(selectedRow, 0);
        Doctor doctor = doctorService.getDoctor(doctorId);
        if (doctor == null) return;

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                     "Update Doctor", true);
        dialog.setLayout(new GridLayout(7, 2, 5, 5));
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JTextField firstNameField = new JTextField(doctor.getFirstName());
        JTextField lastNameField = new JTextField(doctor.getLastName());
        JTextField specialtyField = new JTextField(doctor.getSpecialty());
        JTextField experienceField = new JTextField(String.valueOf(doctor.getExperienceYears()));
        JTextField contactField = new JTextField(doctor.getContactNumber());
        JTextField emailField = new JTextField(doctor.getEmail());

        dialog.add(new JLabel("First Name:"));
        dialog.add(firstNameField);
        dialog.add(new JLabel("Last Name:"));
        dialog.add(lastNameField);
        dialog.add(new JLabel("Specialty:"));
        dialog.add(specialtyField);
        dialog.add(new JLabel("Experience (Years):"));
        dialog.add(experienceField);
        dialog.add(new JLabel("Contact:"));
        dialog.add(contactField);
        dialog.add(new JLabel("Email:"));
        dialog.add(emailField);

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> {
            doctor.setFirstName(firstNameField.getText());
            doctor.setLastName(lastNameField.getText());
            doctor.setSpecialty(specialtyField.getText());
            doctor.setExperienceYears(Integer.parseInt(experienceField.getText()));
            doctor.setContactNumber(contactField.getText());
            doctor.setEmail(emailField.getText());

            if (doctorService.updateDoctor(doctorId, doctor)) {
                JOptionPane.showMessageDialog(dialog, "Doctor updated successfully!");
                refreshTable();
                dialog.dispose();
            }
        });

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.add(saveBtn);
        dialog.add(cancelBtn);
        dialog.setVisible(true);
    }

    private void showScheduleDialog() {
        int selectedRow = doctorTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a doctor!");
            return;
        }

        String doctorId = (String) tableModel.getValueAt(selectedRow, 0);
        Doctor doctor = doctorService.getDoctor(doctorId);

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                     "Manage Schedule - " + doctor.getFullName(), true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        String[] days = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"};
        JPanel schedulePanel = new JPanel(new GridLayout(days.length + 1, 4, 5, 5));
        schedulePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        schedulePanel.add(new JLabel("Day", SwingConstants.CENTER));
        schedulePanel.add(new JLabel("Start Time (HH:MM)", SwingConstants.CENTER));
        schedulePanel.add(new JLabel("End Time (HH:MM)", SwingConstants.CENTER));
        schedulePanel.add(new JLabel("Action", SwingConstants.CENTER));

        JTextField[] startFields = new JTextField[days.length];
        JTextField[] endFields = new JTextField[days.length];

        for (int i = 0; i < days.length; i++) {
            String day = days[i];
            schedulePanel.add(new JLabel(day));
            
            Doctor.TimeSlot existing = doctor.getScheduleForDay(day);
            startFields[i] = new JTextField(existing != null ? existing.getStartTime().toString() : "09:00");
            endFields[i] = new JTextField(existing != null ? existing.getEndTime().toString() : "17:00");
            
            schedulePanel.add(startFields[i]);
            schedulePanel.add(endFields[i]);
            
            int index = i;
            JButton setBtn = new JButton("Set");
            setBtn.addActionListener(e -> {
                try {
                    LocalTime start = LocalTime.parse(startFields[index].getText());
                    LocalTime end = LocalTime.parse(endFields[index].getText());
                    doctor.addSchedule(day, start, end);
                    JOptionPane.showMessageDialog(dialog, "Schedule updated for " + day);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Invalid time format! Use HH:MM");
                }
            });
            schedulePanel.add(setBtn);
        }

        dialog.add(new JScrollPane(schedulePanel), BorderLayout.CENTER);

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> {
            doctorService.updateDoctor(doctorId, doctor);
            dialog.dispose();
        });
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(closeBtn);
        dialog.add(bottomPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void removeDoctor() {
        int selectedRow = doctorTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a doctor to remove!");
            return;
        }

        String doctorId = (String) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to remove this doctor?", 
            "Confirm Removal", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (doctorService.removeDoctor(doctorId)) {
                JOptionPane.showMessageDialog(this, "Doctor removed successfully!");
                refreshTable();
            }
        }
    }
}

