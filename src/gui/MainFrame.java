package gui;

import service.*;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private PatientService patientService;
    private DoctorService doctorService;
    private AppointmentService appointmentService;
    private NotificationService notificationService;
    private ReportService reportService;
    
    private JPanel contentPanel;
    private CardLayout cardLayout;

    private JLabel totalPatientsLabel;
    private JLabel totalDoctorsLabel;
    private JLabel totalAppointmentsLabel;
    private JLabel activeTodayLabel;
    private JLabel completedLabel;
    private JLabel pendingLabel;

    public MainFrame() {
        // Initialize services
        patientService = new PatientService();
        doctorService = new DoctorService();
        appointmentService = new AppointmentService(doctorService);
        notificationService = new NotificationService(patientService, doctorService);
        reportService = new ReportService(patientService, doctorService, appointmentService);

        // Setup main frame
        setTitle("MediCare Plus - Patient Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800); // Increased size for better layout
        setLocationRelativeTo(null);
        
        // Set Font globally
        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));

        // Create menu bar
        createMenuBar();

        // Create content panel with CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        
        // Add panels
        contentPanel.add(createDashboardPanel(), "Dashboard");
        contentPanel.add(new PatientManagementPanel(patientService), "Patients");
        contentPanel.add(new DoctorManagementPanel(doctorService), "Doctors");
        contentPanel.add(new AppointmentSchedulingPanel(patientService, doctorService, 
                         appointmentService, notificationService), "Appointments");
        contentPanel.add(new AppointmentTrackingPanel(appointmentService, patientService, 
                         doctorService, notificationService), "Tracking");
        contentPanel.add(new ReportsPanel(reportService, doctorService), "Reports");
        contentPanel.add(new NotificationPanel(notificationService), "Notifications");

        add(contentPanel);

        // Add ComponentListener to refresh data when switching tabs (limited for now as CardLayout doesn't have direct events like TabbedPane)
        // Instead, we will update navigation actions to trigger refreshes.
        
        setVisible(true);
        refreshDashboard(); // Initial load
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(245, 248, 250));
        menuBar.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // File Menu
        JMenu fileMenu = new JMenu("File");
        fileMenu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        // Navigation Menu
        JMenu navMenu = new JMenu("Navigation");
        navMenu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        addNavMenuItem(navMenu, "Dashboard", "Dashboard", true);
        addNavMenuItem(navMenu, "Manage Patients", "Patients", false);
        addNavMenuItem(navMenu, "Manage Doctors", "Doctors", false);
        addNavMenuItem(navMenu, "Schedule Appointments", "Appointments", false);
        addNavMenuItem(navMenu, "Track Appointments", "Tracking", false);
        addNavMenuItem(navMenu, "Reports", "Reports", false);
        addNavMenuItem(navMenu, "Notifications", "Notifications", false);
        
        menuBar.add(navMenu);

        setJMenuBar(menuBar);
    }

    private void addNavMenuItem(JMenu menu, String title, String cardName, boolean isDashboard) {
        JMenuItem item = new JMenuItem(title);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        item.addActionListener(e -> {
            cardLayout.show(contentPanel, cardName);
                if (isDashboard) {
            refreshDashboard();
        } else {
            // Refresh specific panels if they have a refreshData method
            Component[] comps = contentPanel.getComponents();
            for (Component comp : comps) {
                if (comp.isVisible()) {
                    if (comp instanceof PatientManagementPanel) {
                        ((PatientManagementPanel) comp).refreshData();
                    } else if (comp instanceof DoctorManagementPanel) {
                        ((DoctorManagementPanel) comp).refreshData();
                    } else if (comp instanceof AppointmentTrackingPanel) {
                        ((AppointmentTrackingPanel) comp).refreshData();
                    } else if (comp instanceof AppointmentSchedulingPanel) {
                        ((AppointmentSchedulingPanel) comp).refreshData();
                    }
                }
            }
        }
    });
    menu.add(item);
}
    


    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 244, 248)); // Light blue-grey background
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel titleLabel = new JLabel("Dashboard Overview", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(new Color(44, 62, 80));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));

        // Create labels for dynamic updates
        totalPatientsLabel = new JLabel("0", SwingConstants.CENTER);
        totalDoctorsLabel = new JLabel("0", SwingConstants.CENTER);
        totalAppointmentsLabel = new JLabel("0", SwingConstants.CENTER);
        activeTodayLabel = new JLabel("0", SwingConstants.CENTER);
        completedLabel = new JLabel("0", SwingConstants.CENTER);
        pendingLabel = new JLabel("0", SwingConstants.CENTER);

        // Customize labels
        setupStatLabel(totalPatientsLabel);
        setupStatLabel(totalDoctorsLabel);
        setupStatLabel(totalAppointmentsLabel);
        setupStatLabel(activeTodayLabel);
        setupStatLabel(completedLabel);
        setupStatLabel(pendingLabel);

        // Create stat cards
        statsPanel.add(createStatCard("Total Patients", totalPatientsLabel, new Color(52, 152, 219)));
        statsPanel.add(createStatCard("Total Doctors", totalDoctorsLabel, new Color(46, 204, 113)));
        statsPanel.add(createStatCard("Total Appointments", totalAppointmentsLabel, new Color(155, 89, 182)));
        statsPanel.add(createStatCard("Active Today", activeTodayLabel, new Color(241, 196, 15)));
        statsPanel.add(createStatCard("Completed", completedLabel, new Color(26, 188, 156)));
        statsPanel.add(createStatCard("Pending", pendingLabel, new Color(230, 126, 34)));

        panel.add(statsPanel, BorderLayout.CENTER);

        // Refresh Button
        JButton refreshBtn = new JButton("Refresh Dashboard");
        refreshBtn.addActionListener(e -> refreshDashboard());
        refreshBtn.setBackground(new Color(52, 152, 219));
        refreshBtn.setForeground(Color.BLACK);
        refreshBtn.setFocusPainted(false);
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setOpaque(false);
        footerPanel.add(refreshBtn);
        panel.add(footerPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void setupStatLabel(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 36));
        label.setForeground(Color.WHITE);
        label.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.WHITE, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Round corners workaround or simple shadow usually requires graphics paint overrides
        // Keeping it simple but clean

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private void refreshDashboard() {
        // Run in background to avoid freezing UI if DB is slow
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                // Pre-fetch counts
                final String pCount = String.valueOf(patientService.getTotalPatients());
                final String dCount = String.valueOf(doctorService.getTotalDoctors());
                final String aCount = String.valueOf(appointmentService.getTotalAppointments());
                
                // You can add more logic here for "Active Today" etc provided Service supports it
                
                SwingUtilities.invokeLater(() -> {
                    totalPatientsLabel.setText(pCount);
                    totalDoctorsLabel.setText(dCount);
                    totalAppointmentsLabel.setText(aCount);
                    // Update others if logic exists
                });
                return null;
            }
        };
        worker.execute();
    }
}

