package model;

import service.Validator;

public class ConsultationRate {
    private String rateID;
    private String specialtyID;
    private double baseRate;
    private String effectiveDate;   // yyyy-MM-dd

    public ConsultationRate(String rateID, String specialtyID,
                            double baseRate, String effectiveDate) {
        this.rateID = rateID;
        this.specialtyID = specialtyID;
        this.baseRate = baseRate;
        this.effectiveDate = effectiveDate;
    }

    public String getRateID()        { return rateID; }
    public String getSpecialtyID()   { return specialtyID; }
    public double getBaseRate()      { return baseRate; }
    public String getEffectiveDate() { return effectiveDate; }

    public boolean setBaseRate(double newRate) {
        if (newRate > 0) {
            this.baseRate = newRate;
            return true;
        }
        return false;
    }

    public boolean setEffectiveDate(String newDate) {
        if (Validator.isValidDate(newDate)) {
            this.effectiveDate = newDate.trim();
            return true;
        }
        return false;
    }
}
