package service;

import model.Patient;
import java.util.*;

public class PatientService {
    private com.mongodb.client.MongoCollection<org.bson.Document> patientsCollection;

    public PatientService() {
        this.patientsCollection = util.DatabaseConnection.getInstance().getDatabase().getCollection("patients");
    }

    private Patient fromDocument(org.bson.Document doc) {
        if (doc == null) return null;
        Patient p = new Patient(
            doc.getString("patientId"),
            doc.getString("firstName"),
            doc.getString("lastName"),
            java.time.LocalDate.parse(doc.getString("dateOfBirth")),
            doc.getString("gender"),
            doc.getString("contactNumber"),
            doc.getString("email"),
            doc.getString("address")
        );
        p.setBloodGroup(doc.getString("bloodGroup"));
        p.setMedicalHistory(doc.getString("medicalHistory"));
        p.setAllergies(doc.getString("allergies"));
        if (doc.getString("registrationDate") != null) {
            p.setRegistrationDate(java.time.LocalDate.parse(doc.getString("registrationDate")));
        }
        return p;
    }

    private org.bson.Document toDocument(Patient patient) {
        return new org.bson.Document("patientId", patient.getPatientId())
            .append("firstName", patient.getFirstName())
            .append("lastName", patient.getLastName())
            .append("dateOfBirth", patient.getDateOfBirth().toString())
            .append("gender", patient.getGender())
            .append("contactNumber", patient.getContactNumber())
            .append("email", patient.getEmail())
            .append("address", patient.getAddress())
            .append("bloodGroup", patient.getBloodGroup())
            .append("medicalHistory", patient.getMedicalHistory())
            .append("allergies", patient.getAllergies())
            .append("registrationDate", patient.getRegistrationDate().toString());
    }

    public String generatePatientId() {
        // Simple auto-increment strategy based on count
        // For production, use a dedicated counter collection
        long count = patientsCollection.countDocuments();
        return String.format("P%05d", count + 1);
    }

    public boolean addPatient(Patient patient) {
        if (getPatient(patient.getPatientId()) != null) {
            return false;
        }
        patientsCollection.insertOne(toDocument(patient));
        return true;
    }

    public Patient getPatient(String patientId) {
        org.bson.Document doc = patientsCollection.find(new org.bson.Document("patientId", patientId)).first();
        return fromDocument(doc);
    }

    public List<Patient> getAllPatients() {
        List<Patient> list = new ArrayList<>();
        for (org.bson.Document doc : patientsCollection.find()) {
            list.add(fromDocument(doc));
        }
        return list;
    }

    public boolean updatePatient(String patientId, Patient updatedPatient) {
        if (getPatient(patientId) == null) {
            return false;
        }
        patientsCollection.replaceOne(new org.bson.Document("patientId", patientId), toDocument(updatedPatient));
        return true;
    }

    public boolean removePatient(String patientId) {
        return patientsCollection.deleteOne(new org.bson.Document("patientId", patientId)).getDeletedCount() > 0;
    }

    public List<Patient> searchPatients(String searchTerm) {
        List<Patient> results = new ArrayList<>();
        String lowerSearch = searchTerm.toLowerCase();
        // Client-side filtering for simplicity and flexibility with the existing logic
        // Ideally handled by logical OR query in MongoDB
        for (Patient patient : getAllPatients()) {
            if (patient.getPatientId().toLowerCase().contains(lowerSearch) ||
                patient.getFullName().toLowerCase().contains(lowerSearch) ||
                patient.getContactNumber().contains(searchTerm)) {
                results.add(patient);
            }
        }
        return results;
    }

    public int getTotalPatients() {
        return (int) patientsCollection.countDocuments();
    }
}

