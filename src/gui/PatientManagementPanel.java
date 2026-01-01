package gui;

import model.Patient;
import service.PatientService;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PatientManagementPanel extends JPanel {
    private PatientService patientService;
    private JTable patientTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public PatientManagementPanel(PatientService patientService) {
        this.patientService = patientService;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title
        JLabel titleLabel = new JLabel("Patient Management", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        // Center panel with table
        String[] columns = {"Patient ID", "Name", "DOB", "Gender", "Contact", "Email"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        patientTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(patientTable);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom panel with buttons and search
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        searchPanel.add(searchField);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> searchPatients());
        searchPanel.add(searchBtn);
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshTable());
        searchPanel.add(refreshBtn);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton addBtn = new JButton("Add Patient");
        addBtn.addActionListener(e -> showAddDialog());
        JButton updateBtn = new JButton("Update Patient");
        updateBtn.addActionListener(e -> showUpdateDialog());
        JButton deleteBtn = new JButton("Remove Patient");
        deleteBtn.addActionListener(e -> removePatient());
        
        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        
        bottomPanel.add(searchPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        refreshTable();
    }

    public void refreshData() {
        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Patient> patients = patientService.getAllPatients();
        for (Patient patient : patients) {
            tableModel.addRow(new Object[]{
                patient.getPatientId(),
                patient.getFullName(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getContactNumber(),
                patient.getEmail()
            });
        }
    }

    private void searchPatients() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            refreshTable();
            return;
        }
        
        tableModel.setRowCount(0);
        List<Patient> patients = patientService.searchPatients(searchTerm);
        for (Patient patient : patients) {
            tableModel.addRow(new Object[]{
                patient.getPatientId(),
                patient.getFullName(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getContactNumber(),
                patient.getEmail()
            });
        }
    }

    private void showAddDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                     "Add Patient", true);
        dialog.setLayout(new GridLayout(9, 2, 5, 5));
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);

        JTextField firstNameField = new JTextField();
        JTextField lastNameField = new JTextField();
        JTextField dobField = new JTextField("YYYY-MM-DD");
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        JTextField contactField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField addressField = new JTextField();
        JTextField bloodGroupField = new JTextField();

        dialog.add(new JLabel("First Name:"));
        dialog.add(firstNameField);
        dialog.add(new JLabel("Last Name:"));
        dialog.add(lastNameField);
        dialog.add(new JLabel("Date of Birth:"));
        dialog.add(dobField);
        dialog.add(new JLabel("Gender:"));
        dialog.add(genderBox);
        dialog.add(new JLabel("Contact:"));
        dialog.add(contactField);
        dialog.add(new JLabel("Email:"));
        dialog.add(emailField);
        dialog.add(new JLabel("Address:"));
        dialog.add(addressField);
        dialog.add(new JLabel("Blood Group:"));
        dialog.add(bloodGroupField);

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> {
            try {
                String patientId = patientService.generatePatientId();
                LocalDate dob = LocalDate.parse(dobField.getText());
                
                Patient patient = new Patient(patientId, firstNameField.getText(),
                    lastNameField.getText(), dob, (String) genderBox.getSelectedItem(),
                    contactField.getText(), emailField.getText(), addressField.getText());
                patient.setBloodGroup(bloodGroupField.getText());
                
                if (patientService.addPatient(patient)) {
                    JOptionPane.showMessageDialog(dialog, "Patient added successfully!");
                    refreshTable();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add patient!");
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
        int selectedRow = patientTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a patient to update!");
            return;
        }

        String patientId = (String) tableModel.getValueAt(selectedRow, 0);
        Patient patient = patientService.getPatient(patientId);
        if (patient == null) return;

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                     "Update Patient", true);
        dialog.setLayout(new GridLayout(8, 2, 5, 5));
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);

        JTextField firstNameField = new JTextField(patient.getFirstName());
        JTextField lastNameField = new JTextField(patient.getLastName());
        JTextField contactField = new JTextField(patient.getContactNumber());
        JTextField emailField = new JTextField(patient.getEmail());
        JTextField addressField = new JTextField(patient.getAddress());
        JTextField bloodGroupField = new JTextField(patient.getBloodGroup());
        JTextArea medicalHistoryArea = new JTextArea(patient.getMedicalHistory(), 3, 20);

        dialog.add(new JLabel("First Name:"));
        dialog.add(firstNameField);
        dialog.add(new JLabel("Last Name:"));
        dialog.add(lastNameField);
        dialog.add(new JLabel("Contact:"));
        dialog.add(contactField);
        dialog.add(new JLabel("Email:"));
        dialog.add(emailField);
        dialog.add(new JLabel("Address:"));
        dialog.add(addressField);
        dialog.add(new JLabel("Blood Group:"));
        dialog.add(bloodGroupField);
        dialog.add(new JLabel("Medical History:"));
        dialog.add(new JScrollPane(medicalHistoryArea));

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> {
            patient.setFirstName(firstNameField.getText());
            patient.setLastName(lastNameField.getText());
            patient.setContactNumber(contactField.getText());
            patient.setEmail(emailField.getText());
            patient.setAddress(addressField.getText());
            patient.setBloodGroup(bloodGroupField.getText());
            patient.setMedicalHistory(medicalHistoryArea.getText());
            
            if (patientService.updatePatient(patientId, patient)) {
                JOptionPane.showMessageDialog(dialog, "Patient updated successfully!");
                refreshTable();
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to update patient!");
            }
        });

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.add(saveBtn);
        dialog.add(cancelBtn);
        dialog.setVisible(true);
    }

    private void removePatient() {
        int selectedRow = patientTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a patient to remove!");
            return;
        }

        String patientId = (String) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to remove this patient?", 
            "Confirm Removal", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (patientService.removePatient(patientId)) {
                JOptionPane.showMessageDialog(this, "Patient removed successfully!");
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to remove patient!");
            }
        }
    }
}

