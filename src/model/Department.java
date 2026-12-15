package model;

public class Department {
    private String departmentID;
    private String departmentName;
    private String status;          // ACTIVE or INACTIVE

    public Department(String departmentID, String departmentName, String status) {
        this.departmentID = departmentID;
        this.departmentName = departmentName;
        this.status = status;
    }

    public String getDepartmentID()   { return departmentID; }
    public String getDepartmentName() { return departmentName; }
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
