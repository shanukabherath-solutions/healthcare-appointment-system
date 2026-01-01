package model;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Doctor {
    private String doctorId;
    private String firstName;
    private String lastName;
    private String specialty;
    private String contactNumber;
    private String email;
    private String qualification;
    private int experienceYears;
    private Map<String, TimeSlot> weeklySchedule; // Day -> TimeSlot
    private List<String> workingDays;

    public Doctor(String doctorId, String firstName, String lastName, 
                  String specialty, String contactNumber, String email) {
        this.doctorId = doctorId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.specialty = specialty;
        this.contactNumber = contactNumber;
        this.email = email;
        this.weeklySchedule = new HashMap<>();
        this.workingDays = new ArrayList<>();
        this.experienceYears = 0;
        this.qualification = "";
    }

    // Getters and Setters
    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFullName() { return "Dr. " + firstName + " " + lastName; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }

    public int getExperienceYears() { return experienceYears; }
    public void setExperienceYears(int experienceYears) { this.experienceYears = experienceYears; }

    public Map<String, TimeSlot> getWeeklySchedule() { return weeklySchedule; }
    public void setWeeklySchedule(Map<String, TimeSlot> weeklySchedule) { 
        this.weeklySchedule = weeklySchedule; 
    }

    public void addSchedule(String day, LocalTime startTime, LocalTime endTime) {
        weeklySchedule.put(day, new TimeSlot(startTime, endTime));
        if (!workingDays.contains(day)) {
            workingDays.add(day);
        }
    }

    public List<String> getWorkingDays() { return workingDays; }

    public TimeSlot getScheduleForDay(String day) {
        return weeklySchedule.get(day);
    }

    @Override
    public String toString() {
        return doctorId + " - " + getFullName() + " (" + specialty + ")";
    }

    // Inner class for time slots
    public static class TimeSlot {
        private LocalTime startTime;
        private LocalTime endTime;

        public TimeSlot(LocalTime startTime, LocalTime endTime) {
            this.startTime = startTime;
            this.endTime = endTime;
        }

        public LocalTime getStartTime() { return startTime; }
        public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

        public LocalTime getEndTime() { return endTime; }
        public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

        @Override
        public String toString() {
            return startTime + " - " + endTime;
        }
    }
}

