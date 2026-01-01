package gui;

import service.*;
import javax.swing.*;
import java.awt.*;
import java.time.YearMonth;

public class ReportsPanel extends JPanel {
    private ReportService reportService;
    private DoctorService doctorService;

    public ReportsPanel(ReportService reportService, DoctorService doctorService) {
        this.reportService = reportService;
        this.doctorService = doctorService;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Generate Reports", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        
        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.setBorder(BorderFactory.createTitledBorder("Report Options"));
        
        JLabel yearLabel = new JLabel("Year:");
        JTextField yearField = new JTextField(String.valueOf(YearMonth.now().getYear()), 5);
        JLabel monthLabel = new JLabel("Month (1-12):");
        JTextField monthField = new JTextField(String.valueOf(YearMonth.now().getMonthValue()), 3);
        
        JButton generateBtn = new JButton("Generate Monthly Report");
        JTextArea reportArea = new JTextArea(20, 60);
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        generateBtn.addActionListener(e -> {
            try {
                int year = Integer.parseInt(yearField.getText());
                int month = Integer.parseInt(monthField.getText());
                YearMonth yearMonth = YearMonth.of(year, month);
                
                String report = reportService.generateSummaryReport(yearMonth);
                reportArea.setText(report);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid date: " + ex.getMessage());
            }
        });

        controlPanel.add(yearLabel);
        controlPanel.add(yearField);
        controlPanel.add(monthLabel);
        controlPanel.add(monthField);
        controlPanel.add(generateBtn);
        
        centerPanel.add(controlPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton exportBtn = new JButton("Export Report");
        exportBtn.addActionListener(e -> {
            if (reportArea.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please generate a report first!");
                return;
            }
            JOptionPane.showMessageDialog(this, "Export feature would save report to file");
        });
        
        JButton printBtn = new JButton("Print Report");
        printBtn.addActionListener(e -> {
            if (reportArea.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please generate a report first!");
                return;
            }
            JOptionPane.showMessageDialog(this, "Print feature would send report to printer");
        });

        buttonPanel.add(exportBtn);
        buttonPanel.add(printBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}

