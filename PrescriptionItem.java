package model;

public class PrescriptionItem {
    private String itemID;
    private String prescriptionID;
    private String medicationID;
    private String dosage;      // for example "1 tablet twice a day"
    private String duration;    // for example "5 days"

    public PrescriptionItem(String itemID, String prescriptionID, String medicationID,
                            String dosage, String duration) {
        this.itemID = itemID;
        this.prescriptionID = prescriptionID;
        this.medicationID = medicationID;
        this.dosage = dosage;
        this.duration = duration;
    }

    public String getItemID()         { return itemID; }
    public String getPrescriptionID() { return prescriptionID; }
    public String getMedicationID()   { return medicationID; }
    public String getDosage()         { return dosage; }
    public String getDuration()       { return duration; }
}
