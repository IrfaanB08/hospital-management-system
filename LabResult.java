package model;

public class LabResult {
    private String resultID;
    private String requestID;
    private String resultValue;
    private String remarks;
    private String resultDate;   // yyyy-MM-dd

    public LabResult(String resultID, String requestID, String resultValue,
                     String remarks, String resultDate) {
        this.resultID = resultID;
        this.requestID = requestID;
        this.resultValue = resultValue;
        this.remarks = remarks;
        this.resultDate = resultDate;
    }

    public String getResultID()    { return resultID; }
    public String getRequestID()   { return requestID; }
    public String getResultValue() { return resultValue; }
    public String getRemarks()     { return remarks; }
    public String getResultDate()  { return resultDate; }
}
