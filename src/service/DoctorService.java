package service;

import model.Doctor;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

public class DoctorService {
    private com.mongodb.client.MongoCollection<org.bson.Document> doctorsCollection;

    public DoctorService() {
        this.doctorsCollection = util.DatabaseConnection.getInstance().getDatabase().getCollection("doctors");
    }

    private Doctor fromDocument(org.bson.Document doc) {
        if (doc == null) return null;
        Doctor doctor = new Doctor(
            doc.getString("doctorId"),
            doc.getString("firstName"),
            doc.getString("lastName"),
            doc.getString("specialty"),
            doc.getString("contactNumber"),
            doc.getString("email")
        );
        doctor.setQualification(doc.getString("qualification"));
        doctor.setExperienceYears(doc.getInteger("experienceYears", 0));
        
        org.bson.Document scheduleDoc = (org.bson.Document) doc.get("weeklySchedule");
        if (scheduleDoc != null) {
            for (String day : scheduleDoc.keySet()) {
                org.bson.Document slotDoc = (org.bson.Document) scheduleDoc.get(day);
                LocalTime start = LocalTime.parse(slotDoc.getString("startTime"));
                LocalTime end = LocalTime.parse(slotDoc.getString("endTime"));
                doctor.addSchedule(day, start, end);
            }
        }
        return doctor;
    }

    private org.bson.Document toDocument(Doctor doctor) {
        org.bson.Document scheduleDoc = new org.bson.Document();
        for (Map.Entry<String, Doctor.TimeSlot> entry : doctor.getWeeklySchedule().entrySet()) {
            scheduleDoc.append(entry.getKey(), new org.bson.Document()
                .append("startTime", entry.getValue().getStartTime().toString())
                .append("endTime", entry.getValue().getEndTime().toString()));
        }

        return new org.bson.Document("doctorId", doctor.getDoctorId())
            .append("firstName", doctor.getFirstName())
            .append("lastName", doctor.getLastName())
            .append("specialty", doctor.getSpecialty())
            .append("contactNumber", doctor.getContactNumber())
            .append("email", doctor.getEmail())
            .append("qualification", doctor.getQualification())
            .append("experienceYears", doctor.getExperienceYears())
            .append("weeklySchedule", scheduleDoc);
    }

    public String generateDoctorId() {
        long count = doctorsCollection.countDocuments();
        return String.format("D%05d", count + 1);
    }

    public boolean addDoctor(Doctor doctor) {
        if (getDoctor(doctor.getDoctorId()) != null) {
            return false;
        }
        doctorsCollection.insertOne(toDocument(doctor));
        return true;
    }

    public Doctor getDoctor(String doctorId) {
        org.bson.Document doc = doctorsCollection.find(new org.bson.Document("doctorId", doctorId)).first();
        return fromDocument(doc);
    }

    public List<Doctor> getAllDoctors() {
        List<Doctor> list = new ArrayList<>();
        for (org.bson.Document doc : doctorsCollection.find()) {
            list.add(fromDocument(doc));
        }
        return list;
    }

    public boolean updateDoctor(String doctorId, Doctor updatedDoctor) {
        if (getDoctor(doctorId) == null) {
            return false;
        }
        doctorsCollection.replaceOne(new org.bson.Document("doctorId", doctorId), toDocument(updatedDoctor));
        return true;
    }

    public boolean removeDoctor(String doctorId) {
        return doctorsCollection.deleteOne(new org.bson.Document("doctorId", doctorId)).getDeletedCount() > 0;
    }

    public List<Doctor> searchDoctors(String searchTerm) {
        List<Doctor> results = new ArrayList<>();
        String lowerSearch = searchTerm.toLowerCase();
        
        for (Doctor doctor : getAllDoctors()) {
            if (doctor.getDoctorId().toLowerCase().contains(lowerSearch) ||
                doctor.getFullName().toLowerCase().contains(lowerSearch) ||
                doctor.getSpecialty().toLowerCase().contains(lowerSearch)) {
                results.add(doctor);
            }
        }
        return results;
    }

    public List<Doctor> getDoctorsBySpecialty(String specialty) {
        List<Doctor> results = new ArrayList<>();
        // Could be optimized with a MongoDB query: { "specialty": specialty }
        // Keeping it consistent with previous logic structure for now
        for (Doctor doctor : getAllDoctors()) {
            if (doctor.getSpecialty().equalsIgnoreCase(specialty)) {
                results.add(doctor);
            }
        }
        return results;
    }

    public boolean isDoctorAvailable(String doctorId, LocalDate date, LocalTime time) {
        Doctor doctor = getDoctor(doctorId);
        if (doctor == null) {
            return false;
        }

        String dayOfWeek = date.getDayOfWeek().toString();
        Doctor.TimeSlot schedule = doctor.getScheduleForDay(dayOfWeek);
        
        if (schedule == null) {
            return false;
        }

        return !time.isBefore(schedule.getStartTime()) && 
               !time.isAfter(schedule.getEndTime());
    }

    public List<String> getAvailableSpecialties() {
        Set<String> specialties = new HashSet<>();
        for (Doctor doctor : getAllDoctors()) {
            specialties.add(doctor.getSpecialty());
        }
        return new ArrayList<>(specialties);
    }

    public int getTotalDoctors() {
        return (int) doctorsCollection.countDocuments();
    }
}

