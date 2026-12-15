package model;

import service.Validator;

public class MedicalManager extends User {
    private String departmentID;

    public MedicalManager(String userID, String username, String password,
                          String fullName, String email, String phone,
                          String status, String departmentID) {
        super(userID, username, password, fullName, email, phone, status);

        this.departmentID = departmentID;
    }

    public String getDepartmentID() {
        return departmentID;
    }

    public boolean setDepartmentID(String newDepartmentID) {
        if (Validator.isNotEmpty(newDepartmentID) && Validator.hasNoDelimiter(newDepartmentID)) {
            this.departmentID = newDepartmentID.trim();
            return true;
        }
        return false;
    }

    @Override
    public String getRole() {
        return "Medical Manager";
    }

    @Override
    public String getDashboardTitle() {
        return "Medical Manager Dashboard";
    }

}
