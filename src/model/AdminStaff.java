package model;

import service.Validator;

public class AdminStaff extends User {
    private String position;

    public AdminStaff(String userID, String username, String password,
                      String fullName, String email, String phone,
                      String status, String position) {
        super(userID, username, password, fullName, email, phone, status);

        this.position = position;
    }

    public String getPosition() {
        return position;
    }

    public boolean setPosition(String newPosition) {
        if (Validator.isNotEmpty(newPosition) && Validator.hasNoDelimiter(newPosition)) {
            this.position = newPosition.trim();
            return true;
        }
        return false;
    }

    @Override
    public String getRole() {
        return "Admin Staff";
    }

    @Override
    public String getDashboardTitle() {
        return "Admin Dashboard";
    }

}
