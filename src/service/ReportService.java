package service;

import model.Appointment;
import model.Appointment.AppointmentStatus;
import model.Doctor;
import model.Patient;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class ReportService {
    private PatientService patientService;
    private DoctorService doctorService;
    private AppointmentService appointmentService;

    public ReportService(PatientService patientService, DoctorService doctorService, 
                        AppointmentService appointmentService) {
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
    }

    public MonthlyReport generateMonthlyReport(YearMonth month) {
        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.atEndOfMonth();

        List<Appointment> monthlyAppointments = appointmentService.getAllAppointments().stream()
            .filter(a -> !a.getAppointmentDate().isBefore(startDate) && 
                        !a.getAppointmentDate().isAfter(endDate))
            .collect(Collectors.toList());

        return new MonthlyReport(month, monthlyAppointments, 
                               patientService, doctorService);
    }

    public DoctorPerformanceReport generateDoctorPerformanceReport(String doctorId, 
                                                                   YearMonth month) {
        Doctor doctor = doctorService.getDoctor(doctorId);
        if (doctor == null) {
            return null;
        }

        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.atEndOfMonth();

        List<Appointment> doctorAppointments = appointmentService.getAppointmentsByDoctor(doctorId)
            .stream()
            .filter(a -> !a.getAppointmentDate().isBefore(startDate) && 
                        !a.getAppointmentDate().isAfter(endDate))
            .collect(Collectors.toList());

        return new DoctorPerformanceReport(doctor, doctorAppointments, month);
    }

    public String generateSummaryReport(YearMonth month) {
        MonthlyReport report = generateMonthlyReport(month);
        StringBuilder sb = new StringBuilder();
        
        sb.append("===========================================\n");
        sb.append("      MEDICARE PLUS MONTHLY REPORT\n");
        sb.append("            ").append(month).append("\n");
        sb.append("===========================================\n\n");
        
        sb.append("APPOINTMENT STATISTICS:\n");
        sb.append("  Total Appointments: ").append(report.getTotalAppointments()).append("\n");
        sb.append("  Scheduled: ").append(report.getScheduledCount()).append("\n");
        sb.append("  Completed: ").append(report.getCompletedCount()).append("\n");
        sb.append("  Canceled: ").append(report.getCanceledCount()).append("\n");
        sb.append("  No Show: ").append(report.getNoShowCount()).append("\n\n");
        
        sb.append("DOCTOR PERFORMANCE:\n");
        Map<String, Integer> doctorStats = report.getAppointmentsByDoctor();
        for (Map.Entry<String, Integer> entry : doctorStats.entrySet()) {
            Doctor doctor = doctorService.getDoctor(entry.getKey());
            sb.append("  ").append(doctor.getFullName()).append(": ")
              .append(entry.getValue()).append(" appointments\n");
        }
        sb.append("\n");
        
        sb.append("PATIENT VISITS:\n");
        sb.append("  Total Patients Served: ").append(report.getTotalPatientsServed()).append("\n");
        sb.append("  New Patient Registrations: ").append(report.getNewPatientCount()).append("\n\n");
        
        sb.append("===========================================\n");
        
        return sb.toString();
    }

    // Inner class for Monthly Report
    public static class MonthlyReport {
        private YearMonth month;
        private List<Appointment> appointments;
        private int totalAppointments;
        private int scheduledCount;
        private int completedCount;
        private int canceledCount;
        private int delayedCount;
        private int noShowCount;
        private Map<String, Integer> appointmentsByDoctor;
        private Set<String> uniquePatients;
        private int newPatientCount;

        public MonthlyReport(YearMonth month, List<Appointment> appointments,
                           PatientService patientService, DoctorService doctorService) {
            this.month = month;
            this.appointments = appointments;
            this.totalAppointments = appointments.size();
            this.appointmentsByDoctor = new HashMap<>();
            this.uniquePatients = new HashSet<>();
            
            calculateStatistics(patientService);
        }

        private void calculateStatistics(PatientService patientService) {
            for (Appointment appointment : appointments) {
                // Count by status
                switch (appointment.getStatus()) {
                    case SCHEDULED:
                        scheduledCount++;
                        break;
                    case COMPLETED:
                        completedCount++;
                        break;
                    case CANCELED:
                        canceledCount++;
                        break;
                    case DELAYED:
                        delayedCount++;
                        break;
                    case NO_SHOW:
                        noShowCount++;
                        break;
                }

                // Count by doctor
                String doctorId = appointment.getDoctorId();
                appointmentsByDoctor.put(doctorId, 
                    appointmentsByDoctor.getOrDefault(doctorId, 0) + 1);

                // Track unique patients
                uniquePatients.add(appointment.getPatientId());

                // Count new patients
                Patient patient = patientService.getPatient(appointment.getPatientId());
                if (patient != null && 
                    YearMonth.from(patient.getRegistrationDate()).equals(month)) {
                    newPatientCount++;
                }
            }
        }

        public YearMonth getMonth() { return month; }
        public int getTotalAppointments() { return totalAppointments; }
        public int getScheduledCount() { return scheduledCount; }
        public int getCompletedCount() { return completedCount; }
        public int getCanceledCount() { return canceledCount; }
        public int getDelayedCount() { return delayedCount; }
        public int getNoShowCount() { return noShowCount; }
        public Map<String, Integer> getAppointmentsByDoctor() { return appointmentsByDoctor; }
        public int getTotalPatientsServed() { return uniquePatients.size(); }
        public int getNewPatientCount() { return newPatientCount; }
    }

    // Inner class for Doctor Performance Report
    public static class DoctorPerformanceReport {
        private Doctor doctor;
        private YearMonth month;
        private int totalAppointments;
        private int completedAppointments;
        private int canceledAppointments;
        private double completionRate;

        public DoctorPerformanceReport(Doctor doctor, List<Appointment> appointments, 
                                      YearMonth month) {
            this.doctor = doctor;
            this.month = month;
            this.totalAppointments = appointments.size();
            
            this.completedAppointments = (int) appointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED)
                .count();
            
            this.canceledAppointments = (int) appointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.CANCELED)
                .count();
            
            this.completionRate = totalAppointments > 0 ? 
                (double) completedAppointments / totalAppointments * 100 : 0;
        }

        public Doctor getDoctor() { return doctor; }
        public YearMonth getMonth() { return month; }
        public int getTotalAppointments() { return totalAppointments; }
        public int getCompletedAppointments() { return completedAppointments; }
        public int getCanceledAppointments() { return canceledAppointments; }
        public double getCompletionRate() { return completionRate; }
    }
}

