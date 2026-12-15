package model;

import java.util.ArrayList;

public class Prescription {
    private String prescriptionID;
    private String consultationID;
    private String doctorID;
    private String patientID;
    private String issueDate;      // yyyy-MM-dd
    private String instructions;

    private ArrayList<PrescriptionItem> items = new ArrayList<>();

    public Prescription(String prescriptionID, String consultationID, String doctorID,
                        String patientID, String issueDate, String instructions) {
        this.prescriptionID = prescriptionID;
        this.consultationID = consultationID;
        this.doctorID = doctorID;
        this.patientID = patientID;
        this.issueDate = issueDate;
        this.instructions = instructions;
    }

    public String getPrescriptionID() { return prescriptionID; }
    public String getConsultationID() { return consultationID; }
    public String getDoctorID()       { return doctorID; }
    public String getPatientID()      { return patientID; }
    public String getIssueDate()      { return issueDate; }
    public String getInstructions()   { return instructions; }

    public void addItem(PrescriptionItem item) {
        if (item != null) {
            items.add(item);
        }
    }

    public ArrayList<PrescriptionItem> getItems() {
        return items;
    }

    // A saved prescription needs at least one medicine.
    public boolean hasItems() {
        return items.size() > 0;
    }
}
