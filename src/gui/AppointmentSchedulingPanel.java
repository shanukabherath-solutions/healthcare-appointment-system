package gui;

import model.*;
import service.*;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AppointmentSchedulingPanel extends JPanel {
    private PatientService patientService;
    private DoctorService doctorService;
    private AppointmentService appointmentService;
    private NotificationService notificationService;
    
    private JComboBox<String> patientCombo;
    private JComboBox<String> doctorCombo;

    public AppointmentSchedulingPanel(PatientService ps, DoctorService ds, 
                                     AppointmentService as, NotificationService ns) {
        this.patientService = ps;
        this.doctorService = ds;
        this.appointmentService = as;
        this.notificationService = ns;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Schedule Appointment", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(9, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        patientCombo = new JComboBox<>();
        doctorCombo = new JComboBox<>();
        
        refreshData(); // Initial load

        JTextField specialtyField = new JTextField();
        JTextField dateField = new JTextField(LocalDate.now().plusDays(1).toString());
        JTextField timeField = new JTextField("10:00");
        JTextField reasonField = new JTextField();
        JCheckBox urgentCheck = new JCheckBox("Urgent");
        JCheckBox autoAssignCheck = new JCheckBox("Auto-assign Doctor");

        autoAssignCheck.addActionListener(e -> {
            if (autoAssignCheck.isSelected()) {
                doctorCombo.setEnabled(false);
                specialtyField.setEnabled(true);
            } else {
                doctorCombo.setEnabled(true);
                specialtyField.setEnabled(false);
            }
        });

        JButton refreshDoctorsBtn = new JButton("Load Doctors");
        refreshDoctorsBtn.addActionListener(e -> {
            refreshData();
        });

        formPanel.add(new JLabel("Patient:"));
        formPanel.add(patientCombo);
        formPanel.add(new JLabel("Specialty (for auto-assign):"));
        formPanel.add(specialtyField);
        formPanel.add(new JLabel("Doctor:"));
        JPanel doctorPanel = new JPanel(new BorderLayout());
        doctorPanel.add(doctorCombo, BorderLayout.CENTER);
        doctorPanel.add(refreshDoctorsBtn, BorderLayout.EAST);
        formPanel.add(doctorPanel);
        formPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        formPanel.add(dateField);
        formPanel.add(new JLabel("Time (HH:MM):"));
        formPanel.add(timeField);
        formPanel.add(new JLabel("Reason for Visit:"));
        formPanel.add(reasonField);
        formPanel.add(new JLabel("Options:"));
        JPanel optionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        optionsPanel.add(urgentCheck);
        optionsPanel.add(autoAssignCheck);
        formPanel.add(optionsPanel);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton scheduleBtn = new JButton("Schedule Appointment");
        scheduleBtn.setFont(new Font("Arial", Font.BOLD, 14));
        scheduleBtn.addActionListener(e -> {
            try {
                if (patientCombo.getSelectedItem() == null) {
                    JOptionPane.showMessageDialog(this, "Please select a patient!");
                    return;
                }

                String patientStr = patientCombo.getSelectedItem().toString();
                String patientId = patientStr.split(" - ")[0];
                
                LocalDate date = LocalDate.parse(dateField.getText());
                LocalTime time = LocalTime.parse(timeField.getText());
                String reason = reasonField.getText();
                boolean urgent = urgentCheck.isSelected();

                String doctorId;
                if (autoAssignCheck.isSelected()) {
                    String specialty = specialtyField.getText().trim();
                    if (specialty.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Please enter a specialty!");
                        return;
                    }
                    doctorId = appointmentService.autoAssignDoctor(specialty, date, time, urgent);
                    if (doctorId == null) {
                        JOptionPane.showMessageDialog(this, 
                            "No available doctor found for the selected time!");
                        return;
                    }
                } else {
                    if (doctorCombo.getSelectedItem() == null) {
                        JOptionPane.showMessageDialog(this, "Please select a doctor!");
                        return;
                    }
                    String doctorStr = doctorCombo.getSelectedItem().toString();
                    doctorId = doctorStr.split(" - ")[0];
                }

                String appointmentId = appointmentService.generateAppointmentId();
                Appointment appointment = new Appointment(appointmentId, patientId, 
                    doctorId, date, time, reason);
                appointment.setUrgent(urgent);

                if (appointmentService.addAppointment(appointment)) {
                    notificationService.sendAppointmentConfirmation(appointment);
                    JOptionPane.showMessageDialog(this, 
                        "Appointment scheduled successfully!\nAppointment ID: " + appointmentId);
                    
                    // Clear form
                    dateField.setText(LocalDate.now().plusDays(1).toString());
                    timeField.setText("10:00");
                    reasonField.setText("");
                    urgentCheck.setSelected(false);
                    autoAssignCheck.setSelected(false);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Failed to schedule appointment. Time slot may not be available.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> {
            dateField.setText(LocalDate.now().plusDays(1).toString());
            timeField.setText("10:00");
            reasonField.setText("");
            specialtyField.setText("");
            urgentCheck.setSelected(false);
            autoAssignCheck.setSelected(false);
        });

        buttonPanel.add(scheduleBtn);
        buttonPanel.add(clearBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    public void refreshData() {
        if (patientCombo != null) {
            patientCombo.removeAllItems();
            for (Patient p : patientService.getAllPatients()) {
                patientCombo.addItem(p.toString());
            }
        }
        if (doctorCombo != null) {
            doctorCombo.removeAllItems();
            for (Doctor d : doctorService.getAllDoctors()) {
                doctorCombo.addItem(d.toString());
            }
        }
    }
}

