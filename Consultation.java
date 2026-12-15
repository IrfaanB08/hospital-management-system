package model;

public class Consultation {
    private String consultationID;
    private String appointmentID;
    private String doctorID;
    private String patientID;
    private String consultationDate;   // yyyy-MM-dd
    private String notes;
    private String diagnosis;

    public Consultation(String consultationID, String appointmentID, String doctorID,
                        String patientID, String consultationDate,
                        String notes, String diagnosis) {
        this.consultationID = consultationID;
        this.appointmentID = appointmentID;
        this.doctorID = doctorID;
        this.patientID = patientID;
        this.consultationDate = consultationDate;
        this.notes = notes;
        this.diagnosis = diagnosis;
    }

    public String getConsultationID()   { return consultationID; }
    public String getAppointmentID()    { return appointmentID; }
    public String getDoctorID()         { return doctorID; }
    public String getPatientID()        { return patientID; }
    public String getConsultationDate() { return consultationDate; }
    public String getNotes()            { return notes; }
    public String getDiagnosis()        { return diagnosis; }

    public String getSummary() {
        return consultationDate + "  Dr " + doctorID + "  diagnosis: " + diagnosis;
    }
}
