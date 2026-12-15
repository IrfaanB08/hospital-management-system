package model;

public class ServiceRequest {
    public static final String PENDING = "PENDING";
    public static final String APPROVED = "APPROVED";
    public static final String COMPLETED = "COMPLETED";
    public static final String REJECTED = "REJECTED";

    private String requestType, detail;
    private String requestID;
    private String consultationID;
    private String patientID;
    private String requestDate;      // yyyy-MM-dd
    private String status;
    private String assignedAssetID;  // empty until the admin approves it

    public ServiceRequest(String requestType, String requestID, String consultationID, String patientID,
                          String requestDate, String status, String assignedAssetID, String detail) {
        this.requestType = requestType;
        this.detail = detail;
        this.requestID = requestID;
        this.consultationID = consultationID;
        this.patientID = patientID;
        this.requestDate = requestDate;
        this.status = status;
        this.assignedAssetID = assignedAssetID;
    }

    public String getRequestID()       { return requestID; }
    public String getConsultationID()  { return consultationID; }
    public String getPatientID()       { return patientID; }
    public String getRequestDate()     { return requestDate; }
    public String getStatus()          { return status; }
    public String getAssignedAssetID() { return assignedAssetID; }

    public boolean approve(String assetID) {
        if (!status.equals(PENDING)) {
            return false;
        }
        if (assetID == null || assetID.trim().length() == 0) {
            return false;
        }

        this.assignedAssetID = assetID.trim();
        this.status = APPROVED;
        return true;
    }

    public boolean reject() {
        if (!status.equals(PENDING)) {
            return false;
        }

        this.status = REJECTED;
        return true;
    }

    public boolean markAsCompleted() {
        if (!status.equals(APPROVED)) {
            return false;
        }

        this.status = COMPLETED;
        return true;
    }

    public boolean isPending()  { return status.equals(PENDING); }
    public boolean isApproved() { return status.equals(APPROVED); }
    public String getRequestType() { return requestType; }
    public String getDetail() { return detail; }
    // Sample charges: RM 50 for a lab test and RM 150 for imaging.
    public double getCharge() { return requestType.equals("LAB") ? 50.0 : 150.0; }
}
