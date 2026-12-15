package gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;
import model.*;
import service.*;

public class BillingWindow extends JFrame implements ActionListener {
    private ClinicalManager clinical = new ClinicalManager();
    private FinanceManager finance = new FinanceManager();
    private Ui.Table requests = new Ui.Table("Request", "Type", "Patient", "Detail", "Status", "Asset");
    private Ui.Table bills = new Ui.Table("Bill", "Appointment", "Patient", "Base", "Services", "Discount",
            "Total (RM)", "Status");

    public BillingWindow() {

        requests.action("Approve / Allocate", "requestsApproveAllocate", this);
        requests.action("Reject", "requestsReject", this);
        requests.action("Complete Imaging", "requestsCompleteImaging", this);
        bills.action("Generate Bill", "billsGenerateBill", this);
        bills.action("Mark Paid", "billsMarkPaid", this);
        requests.action("Refresh", "requestsRefresh", this); bills.action("Refresh", "billsRefresh", this);
        JTabbedPane tabs = new JTabbedPane(); tabs.add("Lab / Imaging Requests", requests); tabs.add("Bills", bills);
        refreshRequests(); refreshBills(); Ui.open(this, "Services and Billing", tabs);
    }

    private void approve() {
        ServiceRequest r = clinical.getRequestByID(requests.selectedID());
        Ui.require(r.isPending(), "Only pending requests can be approved.");
        Ui.Form f = new Ui.Form(); JComboBox<String> asset = f.choice("Allocate asset");
        for (HospitalAsset a : new HospitalManager().getAllAssets()) {
            if (a.getStatus().equals("AVAILABLE") && (((r != null && r.getRequestType().equals("LAB")) && (a != null && a.getAssetType().equals("Laboratory")))
            || ((r != null && r.getRequestType().equals("IMAGING")) && (a != null && a.getAssetType().equals("ImagingRoom"))))) asset.addItem(a.getAssetID() + " - " + a.getAssetName());
        }
        while (f.confirm(this, "Approve Request")) {
            try {
                Ui.require(clinical.approveRequest(r.getRequestID(), Ui.id(asset)),
                        "Could not approve request. Check the request and asset status.");
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
        refreshRequests();
    }

    private void bill() {
        Ui.Form f = new Ui.Form(); JComboBox<String> visit = f.choice("Completed appointment");
        for (Appointment a : new ScheduleManager().getAllAppointments()) {
            boolean billed = false;
            for (Bill b : finance.getAllBills()) if (b.getAppointmentID().equals(a.getAppointmentID())) billed = true;
            if (a.getStatus().equals(Appointment.COMPLETED) && !billed) visit.addItem(a.getAppointmentID() + " - " + a.getPatientID() + " - " + a.getDoctorID());
        }
        while (f.confirm(this, "Generate Bill")) {
            try {
                Appointment a = new ScheduleManager().getAppointmentByID(Ui.id(visit));
                User u = new UserManager().getUserByID(a.getDoctorID());
                Ui.require(u instanceof Doctor, "The appointment has no valid doctor.");
                Bill b = finance.createBill(a.getAppointmentID(), a.getPatientID(), ((Doctor)u).getSpecialtyID(),
                        finance.calculateServiceCharges(a.getAppointmentID()));
                Ui.require(b != null, "Configure the doctor's consultation rate and complete or reject all outstanding requests first.");
                if (!Ui.confirm(this, "Consultation: RM " + b.getBaseRate() + "\nServices: RM " + b.getServiceCharges()
                + "\nInsurance discount: RM " + b.getInsuranceDiscount() + "\nTotal: RM " + String.format("%.2f",
                        b.calculateTotal()) + "\nCreate this bill?")) return;
                Ui.require(finance.addBill(b), "Could not save bill. The visit may already be billed.");
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
        refreshBills();
    }

    private void refreshRequests() {
        requests.rows.setRowCount(0);
        for (ServiceRequest r : clinical.getAllRequests()) {
            requests.row(r.getRequestID(), r.getRequestType(), r.getPatientID(), r.getDetail(), r.getStatus(),
                    r.getAssignedAssetID());
        }
    }

    private void refreshBills() {
        bills.rows.setRowCount(0);
        for (Bill b : finance.getAllBills()) {
            bills.row(b.getBillID(), b.getAppointmentID(), b.getPatientID(), b.getBaseRate(), b.getServiceCharges(),
                    b.getInsuranceDiscount(), String.format("%.2f", b.calculateTotal()), b.getStatus());
        }
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        try {
            String command = event.getActionCommand();
            if (command.equals("requestsApproveAllocate")) requestsApproveAllocate();
            else if (command.equals("requestsReject")) requestsReject();
            else if (command.equals("requestsCompleteImaging")) requestsCompleteImaging();
            else if (command.equals("billsGenerateBill")) billsGenerateBill();
            else if (command.equals("billsMarkPaid")) billsMarkPaid();
            else if (command.equals("requestsRefresh")) requestsRefresh();
            else if (command.equals("billsRefresh")) billsRefresh();
        } catch (RuntimeException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(), "Please check", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void requestsApproveAllocate() {
        approve();
    }

    private void requestsReject() {
        String id = requests.selectedID();
        if (Ui.confirm(this, "Reject this request?")) { Ui.require(clinical.rejectRequest(id),
                "Only pending requests can be rejected."); refreshRequests(); }
    }

    private void requestsCompleteImaging() {
        ServiceRequest r = clinical.getRequestByID(requests.selectedID());
        Ui.require((r != null && r.getRequestType().equals("IMAGING")) && r.isApproved(),
                "Choose an approved imaging request.");
        if (Ui.confirm(this, "Has this scan been performed?")) { Ui.require(clinical.completeRequest(r.getRequestID()),
                "Could not complete request."); refreshRequests(); }
    }

    private void billsGenerateBill() {
        bill();
    }

    private void billsMarkPaid() {
        Bill b = finance.getBillByID(bills.selectedID());
        Ui.require(!b.isPaid(), "This bill is already paid.");
        if (Ui.confirm(this, "Confirm payment of RM " + String.format("%.2f", b.calculateTotal()) + "?")) {
            b.markAsPaid(); Ui.require(finance.updateBill(b), "Could not save payment."); refreshBills();
        }
    }

    private void requestsRefresh() {
        refreshRequests();
    }

    private void billsRefresh() {
        refreshBills();
    }

}
