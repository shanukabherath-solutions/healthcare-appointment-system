package service;

import model.Notification;
import model.Notification.*;
import model.Appointment;
import model.Patient;
import model.Doctor;
import java.util.*;
import java.util.stream.Collectors;
import service.EmailService;

public class NotificationService {
    private Map<String, Notification> notifications;
    private int notificationCounter;
    private PatientService patientService;
    private DoctorService doctorService;
    private EmailService emailService;

    public NotificationService(PatientService patientService, DoctorService doctorService) {
        this.notifications = new HashMap<>();
        this.notificationCounter = 1;
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.emailService = new EmailService();
    }

    public String generateNotificationId() {
        return String.format("N%05d", notificationCounter++);
    }

    public void sendAppointmentConfirmation(Appointment appointment) {
        Patient patient = patientService.getPatient(appointment.getPatientId());
        Doctor doctor = doctorService.getDoctor(appointment.getDoctorId());
        
        if (patient != null) {
            String message = String.format(
                "Your appointment with %s has been confirmed for %s at %s.",
                doctor.getFullName(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime()
            );
            createNotification(patient.getPatientId(), RecipientType.PATIENT,
                "Appointment Confirmed", message, NotificationType.APPOINTMENT_CONFIRMATION);
            
            // Send Email to Patient
            emailService.sendEmail(patient.getEmail(), "Appointment Confirmation", message);
        }

        if (doctor != null) {
            String message = String.format(
                "New appointment scheduled with %s on %s at %s.",
                patient.getFullName(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime()
            );
            createNotification(doctor.getDoctorId(), RecipientType.DOCTOR,
                "New Appointment", message, NotificationType.NEW_APPOINTMENT);

            // Send Email to Doctor
            emailService.sendEmail(doctor.getEmail(), "New Appointment Scheduled", message);
        }
    }

    public void sendAppointmentReminder(Appointment appointment) {
        Patient patient = patientService.getPatient(appointment.getPatientId());
        Doctor doctor = doctorService.getDoctor(appointment.getDoctorId());
        
        if (patient != null) {
            String message = String.format(
                "Reminder: You have an appointment with %s tomorrow at %s.",
                doctor.getFullName(),
                appointment.getAppointmentTime()
            );
            createNotification(patient.getPatientId(), RecipientType.PATIENT,
                "Appointment Reminder", message, NotificationType.APPOINTMENT_REMINDER);
        }
    }

    public void sendAppointmentCancellation(Appointment appointment, String reason) {
        Patient patient = patientService.getPatient(appointment.getPatientId());
        Doctor doctor = doctorService.getDoctor(appointment.getDoctorId());
        
        if (patient != null) {
            String message = String.format(
                "Your appointment with %s on %s at %s has been canceled. %s",
                doctor.getFullName(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                reason.isEmpty() ? "" : "Reason: " + reason
            );
            createNotification(patient.getPatientId(), RecipientType.PATIENT,
                "Appointment Canceled", message, NotificationType.APPOINTMENT_CANCELLATION);
                
            // Send Email to Patient
            emailService.sendEmail(patient.getEmail(), "Appointment Canceled", message);
        }

        if (doctor != null) {
            String message = String.format(
                "Appointment with %s on %s at %s has been canceled.",
                patient.getFullName(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime()
            );
            createNotification(doctor.getDoctorId(), RecipientType.DOCTOR,
                "Appointment Canceled", message, NotificationType.APPOINTMENT_CANCELLATION);
                
            // Send Email to Doctor
            emailService.sendEmail(doctor.getEmail(), "Appointment Cancellation", message);
        }
    }

    public void sendAppointmentDelay(Appointment appointment, int delayMinutes) {
        Patient patient = patientService.getPatient(appointment.getPatientId());
        
        if (patient != null) {
            String message = String.format(
                "Your appointment on %s at %s has been delayed by %d minutes.",
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                delayMinutes
            );
            createNotification(patient.getPatientId(), RecipientType.PATIENT,
                "Appointment Delayed", message, NotificationType.APPOINTMENT_DELAY);
        }
    }

    public void sendAppointmentReschedule(Appointment oldAppointment, Appointment newAppointment) {
        Patient patient = patientService.getPatient(oldAppointment.getPatientId());
        Doctor doctor = doctorService.getDoctor(oldAppointment.getDoctorId());
        
        if (patient != null) {
            String message = String.format(
                "Your appointment has been rescheduled from %s at %s to %s at %s.",
                oldAppointment.getAppointmentDate(),
                oldAppointment.getAppointmentTime(),
                newAppointment.getAppointmentDate(),
                newAppointment.getAppointmentTime()
            );
            createNotification(patient.getPatientId(), RecipientType.PATIENT,
                "Appointment Rescheduled", message, NotificationType.APPOINTMENT_RESCHEDULE);
        }

        if (doctor != null) {
            String message = String.format(
                "Appointment with %s has been rescheduled to %s at %s.",
                patient.getFullName(),
                newAppointment.getAppointmentDate(),
                newAppointment.getAppointmentTime()
            );
            createNotification(doctor.getDoctorId(), RecipientType.DOCTOR,
                "Schedule Change", message, NotificationType.SCHEDULE_CHANGE);
        }
    }

    private void createNotification(String recipientId, RecipientType recipientType,
                                   String title, String message, NotificationType type) {
        String notificationId = generateNotificationId();
        Notification notification = new Notification(notificationId, recipientId,
            recipientType, title, message, type);
        notifications.put(notificationId, notification);
    }

    public List<Notification> getNotificationsForRecipient(String recipientId) {
        return notifications.values().stream()
            .filter(n -> n.getRecipientId().equals(recipientId))
            .sorted(Comparator.comparing(Notification::getTimestamp).reversed())
            .collect(Collectors.toList());
    }

    public List<Notification> getUnreadNotifications(String recipientId) {
        return notifications.values().stream()
            .filter(n -> n.getRecipientId().equals(recipientId))
            .filter(n -> !n.isRead())
            .sorted(Comparator.comparing(Notification::getTimestamp).reversed())
            .collect(Collectors.toList());
    }

    public void markAsRead(String notificationId) {
        Notification notification = notifications.get(notificationId);
        if (notification != null) {
            notification.setRead(true);
        }
    }

    public void markAllAsRead(String recipientId) {
        notifications.values().stream()
            .filter(n -> n.getRecipientId().equals(recipientId))
            .forEach(n -> n.setRead(true));
    }

    public int getUnreadCount(String recipientId) {
        return (int) notifications.values().stream()
            .filter(n -> n.getRecipientId().equals(recipientId))
            .filter(n -> !n.isRead())
            .count();
    }

    public List<Notification> getAllNotifications() {
        return new ArrayList<>(notifications.values());
    }
}

