package service;

import model.Appointment;
import model.Appointment.AppointmentStatus;
import model.Doctor;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

public class AppointmentService {
    private com.mongodb.client.MongoCollection<org.bson.Document> appointmentsCollection;
    private DoctorService doctorService;

    public AppointmentService(DoctorService doctorService) {
        this.appointmentsCollection = util.DatabaseConnection.getInstance().getDatabase().getCollection("appointments");
        this.doctorService = doctorService;
    }

    private Appointment fromDocument(org.bson.Document doc) {
        if (doc == null) return null;
        Appointment appointment = new Appointment(
            doc.getString("appointmentId"),
            doc.getString("patientId"),
            doc.getString("doctorId"),
            java.time.LocalDate.parse(doc.getString("appointmentDate")),
            java.time.LocalTime.parse(doc.getString("appointmentTime")),
            doc.getString("reasonForVisit")
        );
        
        if (doc.getString("status") != null) {
            appointment.setStatus(AppointmentStatus.valueOf(doc.getString("status")));
        }
        appointment.setNotes(doc.getString("notes"));
        appointment.setUrgent(doc.getBoolean("urgent", false));
        if (doc.getString("createdDate") != null) {
            appointment.setCreatedDate(java.time.LocalDate.parse(doc.getString("createdDate")));
        }
        
        return appointment;
    }

    private org.bson.Document toDocument(Appointment appointment) {
        return new org.bson.Document("appointmentId", appointment.getAppointmentId())
            .append("patientId", appointment.getPatientId())
            .append("doctorId", appointment.getDoctorId())
            .append("appointmentDate", appointment.getAppointmentDate().toString())
            .append("appointmentTime", appointment.getAppointmentTime().toString())
            .append("status", appointment.getStatus().name())
            .append("reasonForVisit", appointment.getReasonForVisit())
            .append("notes", appointment.getNotes())
            .append("urgent", appointment.isUrgent())
            .append("createdDate", appointment.getCreatedDate().toString());
    }

    public String generateAppointmentId() {
        long count = appointmentsCollection.countDocuments();
        return String.format("A%05d", count + 1);
    }

    public boolean addAppointment(Appointment appointment) {
        if (getAppointment(appointment.getAppointmentId()) != null) {
            return false;
        }
        
        // Check if doctor is available at the requested time
        if (!isSlotAvailable(appointment.getDoctorId(), 
                            appointment.getAppointmentDate(), 
                            appointment.getAppointmentTime())) {
            return false;
        }
        
        appointmentsCollection.insertOne(toDocument(appointment));
        return true;
    }

    public Appointment getAppointment(String appointmentId) {
        org.bson.Document doc = appointmentsCollection.find(new org.bson.Document("appointmentId", appointmentId)).first();
        return fromDocument(doc);
    }

    public List<Appointment> getAllAppointments() {
        List<Appointment> list = new ArrayList<>();
        for (org.bson.Document doc : appointmentsCollection.find()) {
            list.add(fromDocument(doc));
        }
        return list;
    }

    public boolean updateAppointment(String appointmentId, Appointment updatedAppointment) {
        if (getAppointment(appointmentId) == null) {
            return false;
        }
        appointmentsCollection.replaceOne(new org.bson.Document("appointmentId", appointmentId), toDocument(updatedAppointment));
        return true;
    }

    public boolean updateAppointmentStatus(String appointmentId, AppointmentStatus status) {
        Appointment appointment = getAppointment(appointmentId);
        if (appointment == null) {
            return false;
        }
        appointment.setStatus(status);
        return updateAppointment(appointmentId, appointment);
    }

    public boolean cancelAppointment(String appointmentId) {
        Appointment appointment = getAppointment(appointmentId);
        if (appointment == null) {
            return false;
        }
        appointment.setStatus(AppointmentStatus.CANCELED);
        return updateAppointment(appointmentId, appointment);
    }

    public List<Appointment> getAppointmentsByPatient(String patientId) {
        List<Appointment> results = new ArrayList<>();
        for (org.bson.Document doc : appointmentsCollection.find(new org.bson.Document("patientId", patientId))) {
            results.add(fromDocument(doc));
        }
        return results;
    }

    public List<Appointment> getAppointmentsByDoctor(String doctorId) {
        List<Appointment> results = new ArrayList<>();
        for (org.bson.Document doc : appointmentsCollection.find(new org.bson.Document("doctorId", doctorId))) {
            results.add(fromDocument(doc));
        }
        return results;
    }

    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        List<Appointment> results = new ArrayList<>();
        for (org.bson.Document doc : appointmentsCollection.find(new org.bson.Document("appointmentDate", date.toString()))) {
            results.add(fromDocument(doc));
        }
        return results;
    }

    public List<Appointment> getAppointmentsByStatus(AppointmentStatus status) {
        List<Appointment> results = new ArrayList<>();
        for (org.bson.Document doc : appointmentsCollection.find(new org.bson.Document("status", status.name()))) {
            results.add(fromDocument(doc));
        }
        return results;
    }

    public List<Appointment> getUpcomingAppointments(String patientId) {
        LocalDate today = LocalDate.now();
        List<Appointment> appointments = getAppointmentsByPatient(patientId);
        return appointments.stream()
            .filter(a -> !a.getAppointmentDate().isBefore(today))
            .filter(a -> a.getStatus() == AppointmentStatus.SCHEDULED)
            .sorted(Comparator.comparing(Appointment::getAppointmentDate)
                              .thenComparing(Appointment::getAppointmentTime))
            .collect(Collectors.toList());
    }

    public boolean isSlotAvailable(String doctorId, LocalDate date, LocalTime time) {
        // Strict doctor schedule check removed to allow flexibility
        // if (!doctorService.isDoctorAvailable(doctorId, date, time)) {
        //     return false;
        // }

        // Check if there's already an appointment at this time (Double booking check)
        org.bson.Document query = new org.bson.Document("doctorId", doctorId)
            .append("appointmentDate", date.toString())
            .append("appointmentTime", time.toString())
            .append("status", AppointmentStatus.SCHEDULED.name());
            
        return appointmentsCollection.countDocuments(query) == 0;
    }

    public String autoAssignDoctor(String specialty, LocalDate date, LocalTime time, boolean urgent) {
        List<Doctor> availableDoctors = doctorService.getDoctorsBySpecialty(specialty);
        
        // Filter doctors who are available at the requested time
        List<Doctor> doctorsOnDuty = availableDoctors.stream()
            .filter(d -> doctorService.isDoctorAvailable(d.getDoctorId(), date, time))
            .filter(d -> isSlotAvailable(d.getDoctorId(), date, time))
            .collect(Collectors.toList());

        if (doctorsOnDuty.isEmpty()) {
            return null;
        }

        // If urgent, prefer doctors with more experience
        if (urgent) {
            return doctorsOnDuty.stream()
                .max(Comparator.comparing(Doctor::getExperienceYears))
                .map(Doctor::getDoctorId)
                .orElse(null);
        }

        // Otherwise, assign to doctor with least appointments
        // Note: checking list size is slightly inefficient compared to DB count, but safe for logic preservation
        return doctorsOnDuty.stream()
            .min(Comparator.comparing(d -> getAppointmentsByDoctor(d.getDoctorId()).size()))
            .map(Doctor::getDoctorId)
            .orElse(null);
    }

    public int getTotalAppointments() {
        return (int) appointmentsCollection.countDocuments();
    }
}

