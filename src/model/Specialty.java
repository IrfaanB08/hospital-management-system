package model;

public class Specialty {
    private String specialtyID;
    private String specialtyName;
    private String departmentID;

    public Specialty(String specialtyID, String specialtyName, String departmentID) {
        this.specialtyID = specialtyID;
        this.specialtyName = specialtyName;
        this.departmentID = departmentID;
    }

    public String getSpecialtyID()   { return specialtyID; }
    public String getSpecialtyName() { return specialtyName; }
    public String getDepartmentID()  { return departmentID; }
}
