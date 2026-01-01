package gui;

import model.*;
import model.Appointment.AppointmentStatus;
import service.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AppointmentTrackingPanel extends JPanel {
    private AppointmentService appointmentService;
    private PatientService patientService;
    private DoctorService doctorService;
    private NotificationService notificationService;
    private JTable appointmentTable;
    private DefaultTableModel tableModel;

    public AppointmentTrackingPanel(AppointmentService as, PatientService ps, 
                                   DoctorService ds, NotificationService ns) {
        this.appointmentService = as;
        this.patientService = ps;
        this.doctorService = ds;
        this.notificationService = ns;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Track Appointments", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "Patient", "Doctor", "Date", "Time", "Status", "Urgent"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        appointmentTable = new JTable(tableModel);
        add(new JScrollPane(appointmentTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        JPanel filterPanel = new JPanel(new FlowLayout());
        filterPanel.add(new JLabel("Filter by Status:"));
        JComboBox<String> statusFilter = new JComboBox<>(new String[]{
            "All", "Scheduled", "Completed", "Canceled", "Delayed", "No Show"
        });
        statusFilter.addActionListener(e -> filterByStatus((String) statusFilter.getSelectedItem()));
        filterPanel.add(statusFilter);
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshTable());
        filterPanel.add(refreshBtn);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton updateStatusBtn = new JButton("Update Status");
        updateStatusBtn.addActionListener(e -> showUpdateStatusDialog());
        JButton cancelBtn = new JButton("Cancel Appointment");
        cancelBtn.addActionListener(e -> cancelAppointment());
        JButton delayBtn = new JButton("Mark as Delayed");
        delayBtn.addActionListener(e -> markAsDelayed());
        JButton viewDetailsBtn = new JButton("View Details");
        viewDetailsBtn.addActionListener(e -> showDetails());

        buttonPanel.add(updateStatusBtn);
        buttonPanel.add(cancelBtn);
        buttonPanel.add(delayBtn);
        buttonPanel.add(viewDetailsBtn);

        bottomPanel.add(filterPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        refreshTable();
    }

    public void refreshData() {
        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Appointment apt : appointmentService.getAllAppointments()) {
            Patient patient = patientService.getPatient(apt.getPatientId());
            Doctor doctor = doctorService.getDoctor(apt.getDoctorId());
            tableModel.addRow(new Object[]{
                apt.getAppointmentId(),
                patient != null ? patient.getFullName() : "N/A",
                doctor != null ? doctor.getFullName() : "N/A",
                apt.getAppointmentDate(),
                apt.getAppointmentTime(),
                apt.getStatus(),
                apt.isUrgent() ? "Yes" : "No"
            });
        }
    }

    private void filterByStatus(String status) {
        if (status.equals("All")) {
            refreshTable();
            return;
        }
        
        AppointmentStatus enumStatus = AppointmentStatus.valueOf(status.toUpperCase().replace(" ", "_"));
        tableModel.setRowCount(0);
        for (Appointment apt : appointmentService.getAppointmentsByStatus(enumStatus)) {
            Patient patient = patientService.getPatient(apt.getPatientId());
            Doctor doctor = doctorService.getDoctor(apt.getDoctorId());
            tableModel.addRow(new Object[]{
                apt.getAppointmentId(),
                patient != null ? patient.getFullName() : "N/A",
                doctor != null ? doctor.getFullName() : "N/A",
                apt.getAppointmentDate(),
                apt.getAppointmentTime(),
                apt.getStatus(),
                apt.isUrgent() ? "Yes" : "No"
            });
        }
    }

    private void showUpdateStatusDialog() {
        int selectedRow = appointmentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appointment!");
            return;
        }

        String aptId = (String) tableModel.getValueAt(selectedRow, 0);
        Appointment apt = appointmentService.getAppointment(aptId);

        String[] statuses = {"SCHEDULED", "COMPLETED", "CANCELED", "DELAYED", "NO_SHOW"};
        String selected = (String) JOptionPane.showInputDialog(this, 
            "Select new status:", "Update Status", JOptionPane.QUESTION_MESSAGE,
            null, statuses, apt.getStatus().toString());

        if (selected != null) {
            AppointmentStatus newStatus = AppointmentStatus.valueOf(selected);
            appointmentService.updateAppointmentStatus(aptId, newStatus);
            
            if (newStatus == AppointmentStatus.CANCELED) {
                notificationService.sendAppointmentCancellation(apt, "Status updated by staff");
            }
            
            JOptionPane.showMessageDialog(this, "Status updated successfully!");
            refreshTable();
        }
    }

    private void cancelAppointment() {
        int selectedRow = appointmentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appointment!");
            return;
        }

        String aptId = (String) tableModel.getValueAt(selectedRow, 0);
        Appointment apt = appointmentService.getAppointment(aptId);

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to cancel this appointment?", 
            "Confirm Cancellation", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String reason = JOptionPane.showInputDialog(this, "Reason for cancellation:");
            appointmentService.cancelAppointment(aptId);
            notificationService.sendAppointmentCancellation(apt, 
                reason != null ? reason : "Canceled by request");
            JOptionPane.showMessageDialog(this, "Appointment canceled successfully!");
            refreshTable();
        }
    }

    private void markAsDelayed() {
        int selectedRow = appointmentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appointment!");
            return;
        }

        String aptId = (String) tableModel.getValueAt(selectedRow, 0);
        Appointment apt = appointmentService.getAppointment(aptId);
        
        String delayStr = JOptionPane.showInputDialog(this, "Delay in minutes:", "30");
        if (delayStr != null) {
            try {
                int delayMinutes = Integer.parseInt(delayStr);
                appointmentService.updateAppointmentStatus(aptId, AppointmentStatus.DELAYED);
                notificationService.sendAppointmentDelay(apt, delayMinutes);
                JOptionPane.showMessageDialog(this, "Appointment marked as delayed!");
                refreshTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid number!");
            }
        }
    }

    private void showDetails() {
        int selectedRow = appointmentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appointment!");
            return;
        }

        String aptId = (String) tableModel.getValueAt(selectedRow, 0);
        Appointment apt = appointmentService.getAppointment(aptId);
        Patient patient = patientService.getPatient(apt.getPatientId());
        Doctor doctor = doctorService.getDoctor(apt.getDoctorId());

        String details = String.format(
            "Appointment ID: %s\n" +
            "Patient: %s\n" +
            "Doctor: %s\n" +
            "Date: %s\n" +
            "Time: %s\n" +
            "Status: %s\n" +
            "Reason: %s\n" +
            "Urgent: %s\n" +
            "Notes: %s",
            apt.getAppointmentId(),
            patient.getFullName(),
            doctor.getFullName(),
            apt.getAppointmentDate(),
            apt.getAppointmentTime(),
            apt.getStatus(),
            apt.getReasonForVisit(),
            apt.isUrgent() ? "Yes" : "No",
            apt.getNotes().isEmpty() ? "None" : apt.getNotes()
        );

        JOptionPane.showMessageDialog(this, details, "Appointment Details", 
                                     JOptionPane.INFORMATION_MESSAGE);
    }
}

