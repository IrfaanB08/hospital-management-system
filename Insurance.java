package model;

import service.Validator;

public class Insurance {
    private String insuranceID;
    private String providerName;
    private double coveragePercent;
    private String status;          // ACTIVE or INACTIVE

    public Insurance(String insuranceID, String providerName,
                     double coveragePercent, String status) {
        this.insuranceID = insuranceID;
        this.providerName = providerName;
        this.coveragePercent = coveragePercent;
        this.status = status;
    }

    public String getInsuranceID()    { return insuranceID; }
    public String getProviderName()   { return providerName; }
    public double getCoveragePercent(){ return coveragePercent; }
    public String getStatus()         { return status; }

    public boolean setProviderName(String newName) {
        if (Validator.isNotEmpty(newName) && Validator.hasNoDelimiter(newName)) {
            this.providerName = newName.trim();
            return true;
        }
        return false;
    }

    public boolean setCoveragePercent(double newPercent) {
        if (Validator.isInRange(newPercent, 0.0, 100.0)) {
            this.coveragePercent = newPercent;
            return true;
        }
        return false;
    }

    public boolean setStatus(String newStatus) {
        if (newStatus != null && (newStatus.equals("ACTIVE") || newStatus.equals("INACTIVE"))) {
            this.status = newStatus;
            return true;
        }
        return false;
    }

    public boolean isActive() {
        return status.equals("ACTIVE");
    }
}
