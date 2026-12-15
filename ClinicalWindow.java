package gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.*;
import model.*;
import service.*;

public class ClinicalWindow extends JFrame implements ActionListener {
    private User doctor;
    private ClinicalManager clinical = new ClinicalManager();
    private ScheduleManager schedule = new ScheduleManager();
    private Ui.Table visits = new Ui.Table("Consultation", "Appointment", "Patient", "Date", "Diagnosis");
    private Ui.Table labs = new Ui.Table("Request", "Patient", "Test", "Status", "Result");

    public ClinicalWindow(User doctor) {
        this.doctor = doctor;

        visits.action("New Consultation", "visitsNewConsultation", this);
        visits.action("Edit Notes", "visitsEditNotes", this);
        visits.action("Vitals", "visitsVitals", this);
        visits.action("Assessment", "visitsAssessment", this);
        visits.action("Prescription", "visitsPrescription", this);
        visits.action("Request Test / Scan", "visitsRequestTestScan", this);
        visits.action("View Record", "visitsViewRecord", this);
        visits.action("Refresh", "visitsRefresh", this);
        labs.action("Enter Result", "labsEnterResult", this);
        labs.action("Refresh", "labsRefresh", this);
        JTabbedPane tabs = new JTabbedPane(); tabs.add("Consultations", visits); tabs.add("Lab Results", labs);
        refreshVisits(); refreshLabs(); Ui.open(this, "Doctor Clinical Records", tabs);
    }

    private Consultation selected() {
        Consultation c = clinical.getConsultationByID(visits.selectedID());
        Ui.require(c != null && c.getDoctorID().equals(doctor.getUserID()), "This consultation is not available to you.");
        return c;
    }

    private void notes(Consultation old) {
        Ui.Form f = new Ui.Form();
        JComboBox<String> appointment = f.choice("Appointment");
        if (old == null) {
            for (Appointment a : schedule.getBookedAppointmentsByDoctor(doctor.getUserID())) appointment.addItem(a.getAppointmentID() + " - " + a.getPatientID() + " - " + a.getAppointmentDate() + " " + a.getStartTime());
            Ui.require(appointment.getItemCount() > 0, "No booked appointments. A patient must book first.");
        } else { appointment.addItem(old.getAppointmentID()); appointment.setEnabled(false); }
        JTextField notes = f.field("Clinical notes", old == null ? "" : old.getNotes());
        JTextField diagnosis = f.field("Diagnosis / feedback", old == null ? "" : old.getDiagnosis());
        while (f.confirm(this, "Consultation Notes")) {
            try {
                Appointment a = schedule.getAppointmentByID(Ui.id(appointment));
                Ui.require(a != null, "Appointment no longer exists.");
                Consultation c = new Consultation(old == null ? clinical.generateConsultationID() : old.getConsultationID(),
                a.getAppointmentID(), doctor.getUserID(), a.getPatientID(),
                        old == null ? a.getAppointmentDate() : old.getConsultationDate(),
                Ui.required(notes, "Notes"), Ui.required(diagnosis, "Diagnosis"));
                Ui.require(old == null ? clinical.addConsultation(c) : clinical.updateConsultation(c),
                        "Could not save. The appointment may already be completed or cancelled.");
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
        refreshVisits();
    }

    private void vitals(Consultation c) {
        VitalSigns old = clinical.getVitalSignsByConsultation(c.getConsultationID());
        Ui.Form f = new Ui.Form();
        JTextField temperature = f.field("Temperature (C)", old == null ? "" : "" + old.getTemperature());
        JTextField pressure = f.field("Blood pressure (e.g. 120/80)", old == null ? "" : old.getBloodPressure());
        JTextField pulse = f.field("Pulse per minute", old == null ? "" : "" + old.getPulse());
        JTextField weight = f.field("Weight (kg)", old == null ? "" : "" + old.getWeight());
        JTextField height = f.field("Height (cm)", old == null ? "" : "" + old.getHeight());
        while (f.confirm(this, "Vital Signs")) {
            try {
                String bp = Ui.required(pressure, "Blood pressure");
                Ui.require(bp.matches("[1-9][0-9]{1,2}/[1-9][0-9]{1,2}"),
                        "Enter blood pressure as two numbers, such as 120/80.");
                VitalSigns v = new VitalSigns(old == null ? clinical.generateVitalSignsID() : old.getRecordID(),
                        c.getConsultationID(),
                Ui.number(temperature, "Temperature", 20, 50), bp, Ui.whole(pulse, "Pulse", 1, 300),
                Ui.number(weight, "Weight", 0.1, 1000), Ui.number(height, "Height", 1, 300));
                Ui.require(old == null ? clinical.addVitalSigns(v) : clinical.updateVitalSigns(v),
                        "Could not save vital signs.");
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
    }

    private void assessment(Consultation c) {
        HospitalManager hospital = new HospitalManager();
        Ui.Form f = new Ui.Form();
        JComboBox<String> type = f.choice("Assessment");
        for (AssessmentType a : hospital.getAllAssessmentTypes()) if (a.isActive()) type.addItem(a.getTypeID() + " - " + a.getTypeName() + " (" + a.getUnit() + ")");
        JTextField value = f.field("Reading", "");
        while (f.confirm(this, "Medical Assessment")) {
            try {
                AssessmentType a = hospital.getAssessmentTypeByID(Ui.id(type));
                Ui.require(a != null && a.isActive(), "Choose an active assessment type.");
                MedicalAssessment record = new MedicalAssessment(clinical.generateAssessmentID(), c.getConsultationID(),
                        a.getTypeID(), Ui.number(value, "Reading", 0, 1000000), "");
                record.calculateGrade(a);
                Ui.require(clinical.addAssessment(record), "Could not save assessment.");
                JOptionPane.showMessageDialog(this, "Saved grade: " + record.getGrade());
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
    }

    private void request(Consultation c) {
        Ui.Form f = new Ui.Form();
        JComboBox<String> type = f.choice("Service", "LAB", "IMAGING");
        JTextField detail = f.field("Test / scan requested", "");
        while (f.confirm(this, "Request Medical Service")) {
            try {
                String description = Ui.required(detail, "Test or scan name");
                String today = LocalDate.now().toString();
                ServiceRequest r;
                if (Ui.selected(type).equals("LAB")) r = new ServiceRequest("LAB", clinical.generateLabRequestID(),
                        c.getConsultationID(), c.getPatientID(), today, ServiceRequest.PENDING, "", description);
                else r = new ServiceRequest("IMAGING", clinical.generateImagingRequestID(), c.getConsultationID(),
                        c.getPatientID(), today, ServiceRequest.PENDING, "", description);
                Ui.require(clinical.addRequest(r), "Could not save request.");
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
        refreshLabs();
    }

    private void result() {
        ServiceRequest r = clinical.getRequestByID(labs.selectedID());
        Ui.require(r != null && r.isApproved() && clinical.getLabResultByRequest(r.getRequestID()) == null,
                "Select an approved lab request without a result.");
        Ui.Form f = new Ui.Form();
        JTextField value = f.field("Result", ""), remarks = f.field("Remarks", "");
        while (f.confirm(this, "Lab Result")) {
            try {
                LabResult result = new LabResult(clinical.generateLabResultID(), r.getRequestID(), Ui.required(value,
                        "Result"), Ui.text(remarks), LocalDate.now().toString());
                Ui.require(clinical.addLabResult(result), "Could not save result. Refresh the requests and try again.");
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
        refreshLabs();
    }

    private void prescription(Consultation c) {
        ArrayList<PrescriptionItem> items = new ArrayList<>();
        do {
            Ui.Form itemForm = new Ui.Form();
            JComboBox<String> medicine = itemForm.choice("Medicine");
            for (Medication m : clinical.getAllMedications()) medicine.addItem(m.getMedicationID() + " - " + m.getMedicationName());
            JTextField dose = itemForm.field("Dosage", ""), duration = itemForm.field("Duration", "");
            boolean saved = false;
            while (itemForm.confirm(this, "Add Medicine " + (items.size() + 1))) {
                try {
                    String id = Ui.id(medicine);
                    for (PrescriptionItem i : items) Ui.require(!i.getMedicationID().equals(id),
                            "This medicine is already included.");
                    items.add(new PrescriptionItem("", "", id, Ui.required(dose, "Dosage"), Ui.required(duration,
                            "Duration")));
                    saved = true;
                    break;
                } catch (RuntimeException error) {
                    Ui.error(this, error);
                }
            }
            if (!saved) return;
        } while (Ui.confirm(this, "Add another medicine to this prescription?"));
        Ui.Form f = new Ui.Form();
        JTextField instructions = f.field("Patient instructions", "");
        while (f.confirm(this, "Save Prescription (" + items.size() + " medicines)")) {
            try {
                String id = clinical.generatePrescriptionID();
                Prescription p = new Prescription(id, c.getConsultationID(), doctor.getUserID(), c.getPatientID(),
                        LocalDate.now().toString(), Ui.required(instructions, "Instructions"));
                int next = Integer.parseInt(clinical.generateItemID().substring(3));
                for (PrescriptionItem item : items) {
                    p.addItem(new PrescriptionItem(String.format(java.util.Locale.ROOT, "ITM%03d", next++), id,
                            item.getMedicationID(), item.getDosage(), item.getDuration()));
                }
                Ui.require(clinical.addPrescription(p), "Could not save prescription.");
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
    }

    public static String history(Consultation c) {
        ClinicalManager clinical = new ClinicalManager();
        HospitalManager hospital = new HospitalManager();
        StringBuilder text = new StringBuilder("Date: " + c.getConsultationDate() + "\nDoctor: " + c.getDoctorID()
        + "\nDiagnosis: " + c.getDiagnosis() + "\nNotes: " + c.getNotes() + "\n\n");
        VitalSigns v = clinical.getVitalSignsByConsultation(c.getConsultationID());
        if (v != null) text.append("Temperature: ").append(v.getTemperature()).append(" C\nBlood pressure: ").append(v.getBloodPressure())
        .append("\nPulse: ").append(v.getPulse()).append("\nWeight: ").append(v.getWeight()).append(" kg\nHeight: ").append(v.getHeight())
        .append(" cm\nBMI: ").append(String.format("%.2f", v.getBMI())).append("\n\n");
        for (MedicalAssessment a : clinical.getAssessmentsByConsultation(c.getConsultationID())) {
            AssessmentType type = hospital.getAssessmentTypeByID(a.getAssessmentTypeID());
            text.append(type == null ? a.getAssessmentTypeID() : type.getTypeName()).append(": ").append(a.getReadingValue()).append(" — ").append(a.getGrade()).append("\n");
        }
        for (ServiceRequest r : clinical.getRequestsByConsultation(c.getConsultationID())) {
            text.append("\n").append(r.getDetail()).append(": ").append(r.getStatus());
            LabResult result = clinical.getLabResultByRequest(r.getRequestID());
            if (result != null) text.append("\nResult: ").append(result.getResultValue()).append("\nRemarks: ").append(result.getRemarks());
        }
        return text.toString();
    }

    public static String prescriptionText(Prescription p) {
        ClinicalManager clinical = new ClinicalManager();
        StringBuilder text = new StringBuilder("Date: " + p.getIssueDate() + "\nInstructions: " + p.getInstructions() + "\n\n");
        for (PrescriptionItem item : p.getItems()) {
            Medication m = clinical.getMedicationByID(item.getMedicationID());
            text.append(m == null ? item.getMedicationID() : m.getMedicationName()).append("\n")
            .append(item.getDosage()).append(" for ").append(item.getDuration()).append("\n\n");
        }
        return text.toString();
    }

    private void refreshVisits() {
        visits.rows.setRowCount(0);
        for (Consultation c : clinical.getConsultationsByDoctor(doctor.getUserID())) {
            visits.row(c.getConsultationID(), c.getAppointmentID(), c.getPatientID(), c.getConsultationDate(),
                    c.getDiagnosis());
        }
    }

    private void refreshLabs() {
        labs.rows.setRowCount(0);
        for (ServiceRequest r : clinical.getAllRequests()) {
            Consultation c = clinical.getConsultationByID(r.getConsultationID());
            if ((r != null && r.getRequestType().equals("LAB")) && c != null && c.getDoctorID().equals(doctor.getUserID())) {
                LabResult result = clinical.getLabResultByRequest(r.getRequestID());
                labs.row(r.getRequestID(), r.getPatientID(), r.getDetail(), r.getStatus(),
                        result == null ? "" : result.getResultValue());
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        try {
            String command = event.getActionCommand();
            if (command.equals("visitsNewConsultation")) visitsNewConsultation();
            else if (command.equals("visitsEditNotes")) visitsEditNotes();
            else if (command.equals("visitsVitals")) visitsVitals();
            else if (command.equals("visitsAssessment")) visitsAssessment();
            else if (command.equals("visitsPrescription")) visitsPrescription();
            else if (command.equals("visitsRequestTestScan")) visitsRequestTestScan();
            else if (command.equals("visitsViewRecord")) visitsViewRecord();
            else if (command.equals("visitsRefresh")) visitsRefresh();
            else if (command.equals("labsEnterResult")) labsEnterResult();
            else if (command.equals("labsRefresh")) labsRefresh();
        } catch (RuntimeException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(), "Please check", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void visitsNewConsultation() {
        notes(null);
    }

    private void visitsEditNotes() {
        notes(selected());
    }

    private void visitsVitals() {
        vitals(selected());
    }

    private void visitsAssessment() {
        assessment(selected());
    }

    private void visitsPrescription() {
        prescription(selected());
    }

    private void visitsRequestTestScan() {
        request(selected());
    }

    private void visitsViewRecord() {
        Ui.showText(this, "Clinical Record", history(selected()));
    }

    private void visitsRefresh() {
        refreshVisits();
    }

    private void labsEnterResult() {
        result();
    }

    private void labsRefresh() {
        refreshLabs();
    }

}
