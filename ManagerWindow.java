package gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.awt.Component;
import javax.swing.*;
import model.*;
import service.*;

public class ManagerWindow extends JFrame implements ActionListener {
    private HospitalManager hospital = new HospitalManager();
    private Ui.Table departments = new Ui.Table("ID", "Department", "Status");
    private Ui.Table specialties = new Ui.Table("ID", "Specialty", "Department ID");
    private Ui.Table assessments = new Ui.Table("ID", "Assessment", "Unit", "Normal up to", "Borderline up to", "Status");

    public ManagerWindow() {

        departments.action("Add", "departmentsAdd", this);
        departments.action("Edit", "departmentsEdit", this);
        specialties.action("Add", "specialtiesAdd", this);
        specialties.action("Edit", "specialtiesEdit", this);
        assessments.action("Add", "assessmentsAdd", this);
        assessments.action("Edit", "assessmentsEdit", this);
        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Departments", departments); tabs.add("Specialties", specialties); tabs.add("Assessment Types",
                assessments);
        refreshDepartments(); refreshSpecialties(); refreshAssessments();
        Ui.open(this, "Clinical Setup", tabs);
    }

    private void department(Department old) {
        Ui.Form f = new Ui.Form();
        JTextField name = f.field("Department", old == null ? "" : old.getDepartmentName());
        JComboBox<String> status = f.choice("Status", "ACTIVE", "INACTIVE");
        if (old != null) status.setSelectedItem(old.getStatus());
        while (f.confirm(this, "Department")) {
            try {
                String id = old == null ? hospital.generateDepartmentID() : old.getDepartmentID();
                String value = Ui.required(name, "Department name");
                Ui.require(!hospital.isDepartmentNameTaken(value, id), "Department name already exists.");
                Department d = new Department(id, value, Ui.selected(status));
                Ui.require(old == null ? hospital.addDepartment(d) : hospital.updateDepartment(d),
                        "Could not save department.");
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
        refreshDepartments();
    }

    private void specialty(Specialty old) {
        Ui.Form f = new Ui.Form();
        JTextField name = f.field("Specialty", old == null ? "" : old.getSpecialtyName());
        JComboBox<String> department = f.choice("Department");
        for (Department d : hospital.getAllDepartments()) department.addItem(d.getDepartmentID() + " - " + d.getDepartmentName());
        if (old != null) Ui.selectID(department, old.getDepartmentID());
        while (f.confirm(this, "Specialty")) {
            try {
                String id = old == null ? hospital.generateSpecialtyID() : old.getSpecialtyID();
                String value = Ui.required(name, "Specialty name");
                Ui.require(!hospital.isSpecialtyNameTaken(value, id), "Specialty name already exists.");
                Specialty s = new Specialty(id, value, Ui.id(department));
                Ui.require(old == null ? hospital.addSpecialty(s) : hospital.updateSpecialty(s),
                        "Could not save specialty.");
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
        refreshSpecialties();
    }

    private void assessment(AssessmentType old) {
        Ui.Form f = new Ui.Form();
        JTextField name = f.field("Assessment", old == null ? "" : old.getTypeName());
        JTextField unit = f.field("Unit", old == null ? "" : old.getUnit());
        JTextField normal = f.field("Normal up to", old == null ? "" : "" + old.getNormalMax());
        JTextField borderline = f.field("Borderline up to", old == null ? "" : "" + old.getBorderlineMax());
        JComboBox<String> status = f.choice("Status", "ACTIVE", "INACTIVE");
        if (old != null) status.setSelectedItem(old.getStatus());
        while (f.confirm(this, "Assessment Type")) {
            try {
                double first = Ui.number(normal, "Normal limit", 0, 1000000);
                double second = Ui.number(borderline, "Borderline limit", 0, 1000000);
                Ui.require(first < second, "Borderline limit must exceed normal limit.");
                String id = old == null ? hospital.generateAssessmentTypeID() : old.getTypeID();
                String value = Ui.required(name, "Assessment name");
                Ui.require(!hospital.isAssessmentTypeNameTaken(value, id), "Assessment name already exists.");
                AssessmentType a = new AssessmentType(id, value, Ui.required(unit, "Unit"), first, second,
                        Ui.selected(status));
                Ui.require(old == null ? hospital.addAssessmentType(a) : hospital.updateAssessmentType(a),
                        "Could not save assessment type.");
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
        refreshAssessments();
    }

    public static void report(Component owner, User user) {
        String type = (String) JOptionPane.showInputDialog(owner, "Choose report", "Reports", JOptionPane.PLAIN_MESSAGE,
        null, new String[]{FinanceManager.HOSPITAL_METRICS, FinanceManager.REVENUE}, FinanceManager.HOSPITAL_METRICS);
        if (type != null) {
            String report = new FinanceManager().createReport(type, user.getUserID());
            Ui.showText(owner, type, report);
        }
    }

    private void refreshDepartments() {
        departments.rows.setRowCount(0);
        for (Department d : hospital.getAllDepartments()) {
            departments.row(d.getDepartmentID(), d.getDepartmentName(), d.getStatus());
        }
    }

    private void refreshSpecialties() {
        specialties.rows.setRowCount(0);
        for (Specialty s : hospital.getAllSpecialties()) {
            specialties.row(s.getSpecialtyID(), s.getSpecialtyName(), s.getDepartmentID());
        }
    }

    private void refreshAssessments() {
        assessments.rows.setRowCount(0);
        for (AssessmentType a : hospital.getAllAssessmentTypes()) {
            assessments.row(a.getTypeID(), a.getTypeName(), a.getUnit(), a.getNormalMax(), a.getBorderlineMax(),
                    a.getStatus());
        }
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        try {
            String command = event.getActionCommand();
            if (command.equals("departmentsAdd")) departmentsAdd();
            else if (command.equals("departmentsEdit")) departmentsEdit();
            else if (command.equals("specialtiesAdd")) specialtiesAdd();
            else if (command.equals("specialtiesEdit")) specialtiesEdit();
            else if (command.equals("assessmentsAdd")) assessmentsAdd();
            else if (command.equals("assessmentsEdit")) assessmentsEdit();
        } catch (RuntimeException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(), "Please check", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void departmentsAdd() {
        department(null);
    }

    private void departmentsEdit() {
        department(hospital.getDepartmentByID(departments.selectedID()));
    }

    private void specialtiesAdd() {
        specialty(null);
    }

    private void specialtiesEdit() {
        specialty(hospital.getSpecialtyByID(specialties.selectedID()));
    }

    private void assessmentsAdd() {
        assessment(null);
    }

    private void assessmentsEdit() {
        assessment(hospital.getAssessmentTypeByID(assessments.selectedID()));
    }

}
