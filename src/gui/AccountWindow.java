package gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.awt.Component;
import javax.swing.*;
import model.*;
import service.*;

public class AccountWindow extends JFrame implements ActionListener {
    private UserManager users = new UserManager();
    private Ui.Table table = new Ui.Table("ID", "Username", "Name", "Role", "Status");

    private User loggedIn;

    public AccountWindow(User loggedIn) {
        this.loggedIn = loggedIn;

        table.action("Add", "tableAdd", this);
        table.action("Edit / Assign Doctor", "tableEditAssignDoctor", this);
        table.action("Delete", "tableDelete", this);
        table.action("Reactivate", "tableReactivate", this);
        table.action("Refresh", "tableRefresh", this);
        refreshTable(); Ui.open(this, "User Accounts", table);
    }

    public static void register(Component owner) { edit(owner, null, "Patient"); }

    private static void edit(Component owner, User old, String role) {
        UserManager users = new UserManager();
        HospitalManager hospital = new HospitalManager();
        Ui.Form f = new Ui.Form();
        JTextField username = f.field("Username", old == null ? "" : old.getUsername());
        username.setEditable(old == null);
        JPasswordField password = f.password(old == null ? "Password" : "New password (blank to keep)");
        JTextField name = f.field("Full name", old == null ? "" : old.getFullName());
        JTextField email = f.field("Email", old == null ? "" : old.getEmail());
        JTextField phone = f.field("Phone", old == null ? "" : old.getPhone());
        JTextField position = null, dob = null;
        JComboBox<String> department = null, specialty = null, manager = null, gender = null, blood = null, insurance = null;
        if (role.equals("Admin Staff")) position = f.field("Position", old == null ? "" : ((AdminStaff)old).getPosition());
        if (role.equals("Medical Manager")) {
            department = f.choice("Department");
            for (Department d : hospital.getAllDepartments()) department.addItem(d.getDepartmentID() + " - " + d.getDepartmentName());
            if (old != null) Ui.selectID(department, ((MedicalManager)old).getDepartmentID());
        }
        if (role.equals("Doctor")) {
            specialty = f.choice("Specialty"); manager = f.choice("Medical manager");
            for (Specialty s : hospital.getAllSpecialties()) specialty.addItem(s.getSpecialtyID() + " - " + s.getSpecialtyName());
            for (User u : users.getAllUsers()) if (u instanceof MedicalManager && u.isActive()) manager.addItem(u.getUserID() + " - " + u.getFullName());
            if (old != null) { Ui.selectID(specialty, ((Doctor)old).getSpecialtyID()); Ui.selectID(manager,
                    ((Doctor)old).getManagerID()); }
        }
        if (role.equals("Patient")) {
            Patient patient = (Patient)old;
            dob = f.field("Date of birth (yyyy-MM-dd)", old == null ? "" : patient.getDateOfBirth());
            gender = f.choice("Gender", "Male", "Female", "Other");
            blood = f.choice("Blood group", "Unknown", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
            insurance = insuranceChoices(f);
            if (old != null) { gender.setSelectedItem(patient.getGender()); blood.setSelectedItem(patient.getBloodType()); Ui.selectID(insurance, patient.getInsuranceID()); }
        }
        while (f.confirm(owner, old == null ? "Register " + role : "Edit " + old.getUserID())) {
            try {
                String pass = new String(password.getPassword());
                if (pass.isEmpty() && old != null) pass = old.getPassword();
                Ui.require(Validator.isValidPassword(pass), "Password: at least six characters, no whitespace or |.");
                Ui.require(Validator.isValidEmail(Ui.text(email)), "Enter a valid email.");
                Ui.require(Validator.isValidPhone(Ui.text(phone)), "Phone must contain 9–12 digits.");
                String login = Ui.required(username, "Username"), fullName = Ui.required(name, "Full name");
                Ui.require(!login.matches(".*\\s.*"), "Username cannot contain spaces.");
                String id = old == null ? users.generateUserID(role) : old.getUserID();
                String status = old == null ? "ACTIVE" : old.getStatus();
                User user;
                if (role.equals("Admin Staff")) user = new AdminStaff(id, login, pass, fullName, Ui.text(email),
                        Ui.text(phone), status, Ui.required(position, "Position"));
                else if (role.equals("Medical Manager")) user = new MedicalManager(id, login, pass, fullName,
                        Ui.text(email), Ui.text(phone), status, Ui.id(department));
                else if (role.equals("Doctor")) user = new Doctor(id, login, pass, fullName, Ui.text(email),
                        Ui.text(phone), status, Ui.id(specialty), Ui.id(manager));
                else user = new Patient(id, login, pass, fullName, Ui.text(email), Ui.text(phone), status, Ui.date(dob),
                        Ui.selected(gender), Ui.selected(blood), Ui.id(insurance));
                Ui.require(old == null ? users.addUser(user) : users.updateUser(user),
                        "Could not save. Check for a duplicate username, future dob date, or missing role details.");
                break;
            } catch (RuntimeException error) {
                Ui.error(owner, error);
            }
        }
    }

    public static JComboBox<String> insuranceChoices(Ui.Form form) {
        JComboBox<String> box = form.choice("Insurance", "(none)");
        for (Insurance i : new HospitalManager().getAllInsurance()) box.addItem(i.getInsuranceID() + " - " + i.getProviderName() + (i.isActive() ? "" : " (inactive)"));
        return box;
    }

    public static void profile(Component owner, User loggedIn) {
        UserManager users = new UserManager();
        User user = users.getUserByID(loggedIn.getUserID());
        Ui.Form f = new Ui.Form();
        JTextField name = f.field("Name", user.getFullName()), email = f.field("Email", user.getEmail()),
                phone = f.field("Phone", user.getPhone());
        JPasswordField password = f.password("New password (blank to keep)");
        JComboBox<String> insurance = user instanceof Patient ? insuranceChoices(f) : null;
        JComboBox<String> blood = user instanceof Patient ? f.choice("Blood group", "Unknown", "A+", "A-", "B+", "B-",
                "AB+", "AB-", "O+", "O-") : null;
        if (user instanceof Patient) { Ui.selectID(insurance,
                ((Patient)user).getInsuranceID()); blood.setSelectedItem(((Patient)user).getBloodType()); }
        while (f.confirm(owner, "My Profile")) {
            try {
                Ui.require(user.setFullName(Ui.required(name, "Name")), "Invalid name.");
                Ui.require(user.setEmail(Ui.text(email)), "Invalid email.");
                Ui.require(user.setPhone(Ui.text(phone)), "Phone must contain 9–12 digits.");
                String pass = new String(password.getPassword());
                Ui.require(pass.isEmpty() || user.setPassword(pass), "Invalid password.");
                if (user instanceof Patient) { ((Patient)user).setInsuranceID(Ui.id(insurance)); ((Patient)user).setBloodType(Ui.selected(blood)); }
                Ui.require(users.updateUser(user), "Could not save your profile.");
                break;
            } catch (RuntimeException error) {
                Ui.error(owner, error);
            }
        }
    }

    private void refreshTable() {
        table.rows.setRowCount(0);
        for (User u : users.getAllUsers()) table.row(u.getUserID(), u.getUsername(), u.getFullName(), u.getRole(),
                u.getStatus());
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        try {
            String command = event.getActionCommand();
            if (command.equals("tableAdd")) tableAdd();
            else if (command.equals("tableEditAssignDoctor")) tableEditAssignDoctor();
            else if (command.equals("tableDelete")) tableDelete();
            else if (command.equals("tableReactivate")) tableReactivate();
            else if (command.equals("tableRefresh")) tableRefresh();
        } catch (RuntimeException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(), "Please check", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tableAdd() {
        String role = (String) JOptionPane.showInputDialog(this, "Account type", "Add User",
        JOptionPane.PLAIN_MESSAGE, null, new String[]{"Admin Staff", "Medical Manager", "Doctor", "Patient"}, "Patient");
        if (role != null) edit(this, null, role);
        refreshTable();
    }

    private void tableEditAssignDoctor() {
        User user = users.getUserByID(table.selectedID());
        edit(this, user, user.getRole()); refreshTable();
    }

    private void tableDelete() {
        String id = table.selectedID();
        Ui.require(!id.equals(loggedIn.getUserID()), "You cannot delete your own account while logged in.");
        String message = users.hasUserHistory(id)
        ? "This account has linked records. Delete access by making it inactive and retain its history?"
        : "Permanently delete this unused account?";
        if (Ui.confirm(this, message)) {
            Ui.require(users.deleteUser(id), "Cannot delete the last active administrator.");
            refreshTable();
        }
    }

    private void tableReactivate() {
        User user = users.getUserByID(table.selectedID());
        user.setStatus("ACTIVE");
        Ui.require(users.updateUser(user), "Could not reactivate the account. Check its role details.");
        refreshTable();
    }

    private void tableRefresh() {
        refreshTable();
    }

}
