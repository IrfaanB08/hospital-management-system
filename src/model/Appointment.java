package model;

import service.Validator;

public class Appointment {
    public static final String BOOKED = "BOOKED";
    public static final String COMPLETED = "COMPLETED";
    public static final String CANCELLED = "CANCELLED";

    private String appointmentID;
    private String patientID;
    private String doctorID;
    private String appointmentDate;   // yyyy-MM-dd
    private String startTime;         // HH:mm
    private String status;

    public Appointment(String appointmentID, String patientID, String doctorID,
                       String appointmentDate, String startTime) {
        this.appointmentID = appointmentID;
        this.patientID = patientID;
        this.doctorID = doctorID;
        this.appointmentDate = appointmentDate;
        this.startTime = startTime;
        this.status = BOOKED;
    }

    // Use the saved status when loading an appointment.
    public Appointment(String appointmentID, String patientID, String doctorID,
                       String appointmentDate, String startTime, String status) {
        this.appointmentID = appointmentID;
        this.patientID = patientID;
        this.doctorID = doctorID;
        this.appointmentDate = appointmentDate;
        this.startTime = startTime;
        this.status = status;
    }

    public String getAppointmentID()   { return appointmentID; }
    public String getPatientID()       { return patientID; }
    public String getDoctorID()        { return doctorID; }
    public String getAppointmentDate() { return appointmentDate; }
    public String getStartTime()       { return startTime; }
    public String getStatus()          { return status; }

    public boolean isBooked()    { return status.equals(BOOKED); }
    public boolean isCancelled() { return status.equals(CANCELLED); }
    public boolean isCompleted() { return status.equals(COMPLETED); }

    public boolean cancel() {
        if (status.equals(CANCELLED) || status.equals(COMPLETED)) {
            return false;
        }

        this.status = CANCELLED;
        return true;
    }

    public boolean reschedule(String newDate, String newTime) {
        if (!status.equals(BOOKED)) {
            return false;
        }
        if (!Validator.isValidDate(newDate) || !Validator.isValidTime(newTime)) {
            return false;
        }

        this.appointmentDate = newDate.trim();
        this.startTime = newTime.trim();
        return true;
    }

    public boolean markAsCompleted() {
        if (!status.equals(BOOKED)) {
            return false;
        }

        this.status = COMPLETED;
        return true;
    }

    public String toFileString() {
        return appointmentID + "|" + patientID + "|" + doctorID + "|"
             + appointmentDate + "|" + startTime + "|" + status;
    }
}
