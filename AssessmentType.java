package model;

public class AssessmentType {
    private String typeID;
    private String typeName;
    private String unit;            // for example mmHg or kg/m2
    private double normalMax;
    private double borderlineMax;
    private String status;          // ACTIVE or INACTIVE

    public AssessmentType(String typeID, String typeName, String unit,
                          double normalMax, double borderlineMax, String status) {
        this.typeID = typeID;
        this.typeName = typeName;
        this.unit = unit;
        this.normalMax = normalMax;
        this.borderlineMax = borderlineMax;
        this.status = status;
    }

    public String getTypeID()         { return typeID; }
    public String getTypeName()       { return typeName; }
    public String getUnit()           { return unit; }
    public double getNormalMax()      { return normalMax; }
    public double getBorderlineMax()  { return borderlineMax; }
    public String getStatus()         { return status; }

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
