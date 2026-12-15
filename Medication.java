package model;

public class Medication {
    private String medicationID;
    private String medicationName;
    private double unitPrice;
    private int stock;

    public Medication(String medicationID, String medicationName,
                      double unitPrice, int stock) {
        this.medicationID = medicationID;
        this.medicationName = medicationName;
        this.unitPrice = unitPrice;
        this.stock = stock;
    }

    public String getMedicationID()   { return medicationID; }
    public String getMedicationName() { return medicationName; }
    public double getUnitPrice()      { return unitPrice; }
    public int getStock()             { return stock; }
}
