package gui;

import model.Notification;
import service.NotificationService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class NotificationPanel extends JPanel {
    private NotificationService notificationService;
    private JTable notificationTable;
    private DefaultTableModel tableModel;
    private JTextField recipientField;

    public NotificationPanel(NotificationService notificationService) {
        this.notificationService = notificationService;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Notifications", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "Recipient", "Type", "Title", "Timestamp", "Read"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        notificationTable = new JTable(tableModel);
        add(new JScrollPane(notificationTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Recipient ID:"));
        recipientField = new JTextField(10);
        filterPanel.add(recipientField);
        
        JButton filterBtn = new JButton("Filter");
        filterBtn.addActionListener(e -> filterNotifications());
        filterPanel.add(filterBtn);
        
        JButton showAllBtn = new JButton("Show All");
        showAllBtn.addActionListener(e -> refreshTable());
        filterPanel.add(showAllBtn);
        
        JButton showUnreadBtn = new JButton("Show Unread");
        showUnreadBtn.addActionListener(e -> showUnread());
        filterPanel.add(showUnreadBtn);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton viewBtn = new JButton("View Message");
        viewBtn.addActionListener(e -> viewMessage());
        JButton markReadBtn = new JButton("Mark as Read");
        markReadBtn.addActionListener(e -> markAsRead());
        JButton markAllReadBtn = new JButton("Mark All as Read");
        markAllReadBtn.addActionListener(e -> markAllAsRead());
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshTable());

        buttonPanel.add(viewBtn);
        buttonPanel.add(markReadBtn);
        buttonPanel.add(markAllReadBtn);
        buttonPanel.add(refreshBtn);

        bottomPanel.add(filterPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Notification notif : notificationService.getAllNotifications()) {
            tableModel.addRow(new Object[]{
                notif.getNotificationId(),
                notif.getRecipientId() + " (" + notif.getRecipientType() + ")",
                notif.getType(),
                notif.getTitle(),
                notif.getTimestamp(),
                notif.isRead() ? "Yes" : "No"
            });
        }
    }

    private void filterNotifications() {
        String recipientId = recipientField.getText().trim();
        if (recipientId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a recipient ID!");
            return;
        }

        tableModel.setRowCount(0);
        for (Notification notif : notificationService.getNotificationsForRecipient(recipientId)) {
            tableModel.addRow(new Object[]{
                notif.getNotificationId(),
                notif.getRecipientId() + " (" + notif.getRecipientType() + ")",
                notif.getType(),
                notif.getTitle(),
                notif.getTimestamp(),
                notif.isRead() ? "Yes" : "No"
            });
        }
    }

    private void showUnread() {
        String recipientId = recipientField.getText().trim();
        if (recipientId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a recipient ID!");
            return;
        }

        tableModel.setRowCount(0);
        for (Notification notif : notificationService.getUnreadNotifications(recipientId)) {
            tableModel.addRow(new Object[]{
                notif.getNotificationId(),
                notif.getRecipientId() + " (" + notif.getRecipientType() + ")",
                notif.getType(),
                notif.getTitle(),
                notif.getTimestamp(),
                notif.isRead() ? "Yes" : "No"
            });
        }
    }

    private void viewMessage() {
        int selectedRow = notificationTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a notification!");
            return;
        }

        String notifId = (String) tableModel.getValueAt(selectedRow, 0);
        Notification notif = notificationService.getAllNotifications().stream()
            .filter(n -> n.getNotificationId().equals(notifId))
            .findFirst()
            .orElse(null);

        if (notif != null) {
            String message = String.format(
                "From: System\n" +
                "To: %s (%s)\n" +
                "Type: %s\n" +
                "Time: %s\n\n" +
                "%s\n\n%s",
                notif.getRecipientId(),
                notif.getRecipientType(),
                notif.getType(),
                notif.getTimestamp(),
                notif.getTitle(),
                notif.getMessage()
            );

            JOptionPane.showMessageDialog(this, message, "Notification Details",
                                         JOptionPane.INFORMATION_MESSAGE);
            
            if (!notif.isRead()) {
                notificationService.markAsRead(notifId);
                refreshTable();
            }
        }
    }

    private void markAsRead() {
        int selectedRow = notificationTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a notification!");
            return;
        }

        String notifId = (String) tableModel.getValueAt(selectedRow, 0);
        notificationService.markAsRead(notifId);
        JOptionPane.showMessageDialog(this, "Marked as read!");
        refreshTable();
    }

    private void markAllAsRead() {
        String recipientId = recipientField.getText().trim();
        if (recipientId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a recipient ID!");
            return;
        }

        notificationService.markAllAsRead(recipientId);
        JOptionPane.showMessageDialog(this, "All notifications marked as read!");
        refreshTable();
    }
}

