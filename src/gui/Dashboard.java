package gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.awt.*;
import javax.swing.*;
import model.User;

public class Dashboard extends JFrame implements ActionListener {
    private User user;

    public Dashboard(User user) {
        this.user = user;
        JPanel menu = new JPanel(new GridLayout(0, 1, 8, 8));
        menu.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        menu.add(new JLabel("Welcome, " + user.getFullName() + " (" + user.getRole() + ")"));
        switch (user.getRole()) {
            case "Admin Staff":
            menu.add(Ui.button("Users and Doctor Assignments", "usersAndDoctorAssignments", this));
            menu.add(Ui.button("Assets, Rates and Insurance", "assetsRatesAndInsurance", this));
            menu.add(Ui.button("Service Requests and Billing", "serviceRequestsAndBilling", this));
            break;
            case "Medical Manager":
            menu.add(Ui.button("Departments, Specialties and Assessments", "departmentsSpecialtiesAndAssessments", this));
            menu.add(Ui.button("Doctor Shift Roster", "doctorShiftRoster", this));
            menu.add(Ui.button("Hospital and Revenue Reports", "hospitalAndRevenueReports", this));
            break;
            case "Doctor":
            menu.add(Ui.button("My Appointments", "myAppointments", this));
            menu.add(Ui.button("Consultations and Clinical Records", "consultationsAndClinicalRecords", this));
            break;
            case "Patient":
            menu.add(Ui.button("Book and Manage Appointments", "bookAndManageAppointments", this));
            menu.add(Ui.button("My Records and Feedback", "myRecordsAndFeedback", this));
            break;
            default: throw new IllegalArgumentException("Unknown role.");
        }
        if (!user.getRole().equals("Admin Staff")) {
            menu.add(Ui.button("Edit My Profile", "editMyProfile", this));
        }
        menu.add(Ui.button("Logout", "logout", this));
        Ui.open(this, user.getDashboardTitle(), menu);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        try {
            String command = event.getActionCommand();
            if (command.equals("usersAndDoctorAssignments")) usersAndDoctorAssignments();
            else if (command.equals("assetsRatesAndInsurance")) assetsRatesAndInsurance();
            else if (command.equals("serviceRequestsAndBilling")) serviceRequestsAndBilling();
            else if (command.equals("departmentsSpecialtiesAndAssessments")) departmentsSpecialtiesAndAssessments();
            else if (command.equals("doctorShiftRoster")) doctorShiftRoster();
            else if (command.equals("hospitalAndRevenueReports")) hospitalAndRevenueReports();
            else if (command.equals("myAppointments")) myAppointments();
            else if (command.equals("consultationsAndClinicalRecords")) consultationsAndClinicalRecords();
            else if (command.equals("bookAndManageAppointments")) bookAndManageAppointments();
            else if (command.equals("myRecordsAndFeedback")) myRecordsAndFeedback();
            else if (command.equals("editMyProfile")) editMyProfile();
            else if (command.equals("logout")) logout();
        } catch (RuntimeException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(), "Please check", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void usersAndDoctorAssignments() {
        new AccountWindow(user);
    }

    private void assetsRatesAndInsurance() {
        new HospitalWindow();
    }

    private void serviceRequestsAndBilling() {
        new BillingWindow();
    }

    private void departmentsSpecialtiesAndAssessments() {
        new ManagerWindow();
    }

    private void doctorShiftRoster() {
        new ScheduleWindow(user);
    }

    private void hospitalAndRevenueReports() {
        ManagerWindow.report(this, user);
    }

    private void myAppointments() {
        new ScheduleWindow(user);
    }

    private void consultationsAndClinicalRecords() {
        new ClinicalWindow(user);
    }

    private void bookAndManageAppointments() {
        new ScheduleWindow(user);
    }

    private void myRecordsAndFeedback() {
        new PatientWindow(user);
    }

    private void editMyProfile() {
        AccountWindow.profile(this, user);
    }

    private void logout() {
        for (Window window : Window.getWindows()) window.dispose();
        new LoginFrame();
    }

}
