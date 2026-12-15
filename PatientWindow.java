package gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;
import model.*;
import service.*;

public class PatientWindow extends JFrame implements ActionListener {
    private User patient;
    private ClinicalManager clinical = new ClinicalManager();
    private ScheduleManager schedule = new ScheduleManager();
    private Ui.Table history = new Ui.Table("Consultation", "Date", "Doctor", "Diagnosis");
    private Ui.Table prescriptions = new Ui.Table("Prescription", "Date", "Doctor", "Instructions");
    private Ui.Table bills = new Ui.Table("Bill", "Appointment", "Base", "Services", "Discount", "Total (RM)", "Status");
    private Ui.Table ratings = new Ui.Table("Rating", "Target", "Target ID", "Score", "Comment", "Date");

    public PatientWindow(User patient) {
        this.patient = patient;

        history.action("Details", "historyDetails", this);
        prescriptions.action("Medicines", "prescriptionsMedicines", this);
        ratings.action("Rate a Completed Visit", "ratingsRateACompletedVisit", this);
        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Medical History", history); tabs.add("Prescriptions", prescriptions); tabs.add("Bills",
                bills); tabs.add("Feedback", ratings);
        history.action("Refresh", "historyRefresh", this); refreshHistory();
        prescriptions.action("Refresh", "prescriptionsRefresh", this); refreshPrescriptions();
        bills.action("Refresh", "billsRefresh", this); refreshBills();
        ratings.action("Refresh", "ratingsRefresh", this); refreshRatings();

        Ui.open(this, "My Records", tabs);
    }

    private void rate() {
        Ui.Form f = new Ui.Form();
        JComboBox<String> visit = f.choice("Completed visit");
        for (Appointment a : schedule.getAppointmentsByPatient(patient.getUserID())) if (a.getStatus().equals(Appointment.COMPLETED)) visit.addItem(a.getAppointmentID() + " - " + a.getDoctorID() + " - " + a.getAppointmentDate());
        JComboBox<String> target = f.choice("Rate", "DOCTOR", "CLINIC"), score = f.choice("Score", "5", "4", "3", "2", "1");
        JTextField comment = f.field("Comment", "");
        while (f.confirm(this, "Patient Feedback")) {
            try {
                Appointment a = schedule.getAppointmentByID(Ui.id(visit));
                Ui.require(a != null && a.getPatientID().equals(patient.getUserID()) && a.getStatus().equals(Appointment.COMPLETED), "Select one of your completed visits.");
                String type = Ui.selected(target), id = type.equals("DOCTOR") ? a.getDoctorID() : a.getAppointmentID();
                Rating r = new Rating(schedule.generateRatingID(), patient.getUserID(), type, id,
                Integer.parseInt(Ui.selected(score)), Ui.required(comment, "Comment"), java.time.LocalDate.now().toString());
                Ui.require(schedule.addRating(r), "Could not save. You may have already rated this clinic visit.");
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
        refreshRatings();
    }

    private void refreshHistory() {
        history.rows.setRowCount(0);
        for (Consultation c : clinical.getConsultationsByPatient(patient.getUserID())) {
            history.row(c.getConsultationID(), c.getConsultationDate(), c.getDoctorID(), c.getDiagnosis());
        }
    }

    private void refreshPrescriptions() {
        prescriptions.rows.setRowCount(0);
        for (Prescription p : clinical.getPrescriptionsByPatient(patient.getUserID())) {
            prescriptions.row(p.getPrescriptionID(), p.getIssueDate(), p.getDoctorID(), p.getInstructions());
        }
    }

    private void refreshBills() {
        bills.rows.setRowCount(0);
        for (Bill b : new FinanceManager().getAllBills()) {
            if (b.getPatientID().equals(patient.getUserID())) bills.row(b.getBillID(), b.getAppointmentID(),
                    b.getBaseRate(), b.getServiceCharges(), b.getInsuranceDiscount(), String.format("%.2f",
                    b.calculateTotal()), b.getStatus());
        }
    }

    private void refreshRatings() {
        ratings.rows.setRowCount(0);
        for (Rating r : schedule.getRatingsByPatient(patient.getUserID())) {
            ratings.row(r.getRatingID(), r.getTargetType(), r.getTargetID(), r.getScore(), r.getComment(),
                    r.getRatingDate());
        }
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        try {
            String command = event.getActionCommand();
            if (command.equals("historyDetails")) historyDetails();
            else if (command.equals("prescriptionsMedicines")) prescriptionsMedicines();
            else if (command.equals("ratingsRateACompletedVisit")) ratingsRateACompletedVisit();
            else if (command.equals("historyRefresh")) historyRefresh();
            else if (command.equals("prescriptionsRefresh")) prescriptionsRefresh();
            else if (command.equals("billsRefresh")) billsRefresh();
            else if (command.equals("ratingsRefresh")) ratingsRefresh();
        } catch (RuntimeException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(), "Please check", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void historyDetails() {
        Ui.showText(this, "Medical History", ClinicalWindow.history(clinical.getConsultationByID(history.selectedID())));
    }

    private void prescriptionsMedicines() {
        Ui.showText(this, "Prescription",
                ClinicalWindow.prescriptionText(clinical.getPrescriptionByID(prescriptions.selectedID())));
    }

    private void ratingsRateACompletedVisit() {
        rate();
    }

    private void historyRefresh() {
        refreshHistory();
    }

    private void prescriptionsRefresh() {
        refreshPrescriptions();
    }

    private void billsRefresh() {
        refreshBills();
    }

    private void ratingsRefresh() {
        refreshRatings();
    }

}
