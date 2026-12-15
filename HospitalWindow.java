package gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;
import model.*;
import service.*;

public class HospitalWindow extends JFrame implements ActionListener {
    private HospitalManager hospital = new HospitalManager();
    private Ui.Table assets = new Ui.Table("ID", "Type", "Name", "Location", "Status", "Details");
    private Ui.Table allocations = new Ui.Table("Allocation", "Ward", "Patient", "Admitted", "Released");
    private Ui.Table rates = new Ui.Table("ID", "Specialty", "Base Rate", "Effective Date");
    private Ui.Table insurance = new Ui.Table("ID", "Provider", "Coverage %", "Status");

    public HospitalWindow() {

        allocations.action("Allocate Ward", "allocationsAllocateWard", this);
        allocations.action("Release Ward", "allocationsReleaseWard", this);

        assets.action("Add", "assetsAdd", this);
        assets.action("Edit", "assetsEdit", this);
        assets.action("Allocate Consultation Room", "assetsAllocateConsultationRoom", this);
        assets.action("Ward Occupancy", "assetsWardOccupancy", this);
        rates.action("Add", "ratesAdd", this);
        rates.action("Edit", "ratesEdit", this);
        insurance.action("Add", "insuranceAdd", this);
        insurance.action("Edit", "insuranceEdit", this);
        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Hospital Assets", assets); tabs.add("Ward Allocations", allocations); tabs.add("Consultation Rates",
                rates); tabs.add("Insurance", insurance);
        refreshAssets(); refreshAllocations(); refreshRates(); refreshInsurance();
        Ui.open(this, "Hospital Setup", tabs);
    }

    private void allocateRoom() {
        ScheduleManager schedule = new ScheduleManager();
        Ui.Form form = new Ui.Form();
        JComboBox<String> shifts = form.choice("Doctor shift");
        JComboBox<String> rooms = form.choice("Consultation room", "(none)");
        String today = java.time.LocalDate.now().toString();
        for (Shift shift : schedule.getAllShifts()) {
            if (shift.getShiftDate().compareTo(today) >= 0) {
                shifts.addItem(shift.getShiftID() + " - " + shift.getDoctorID() + " "
                + shift.getShiftDate() + " " + shift.getStartTime() + "–" + shift.getEndTime()
                + " (room: " + shift.getRoomID() + ")");
            }
        }
        for (HospitalAsset asset : hospital.getAllAssets()) {
            if ((asset != null && asset.getAssetType().equals("ConsultationRoom")) && asset.getStatus().equals("AVAILABLE")) {
                rooms.addItem(asset.getAssetID() + " - " + asset.getAssetName());
            }
        }
        while (form.confirm(this, "Allocate Consultation Room")) {
            try {
                Shift old = schedule.getShiftByID(Ui.id(shifts));
                Shift updated = new Shift(old.getShiftID(), old.getDoctorID(), old.getShiftDate(),
                old.getStartTime(), old.getEndTime(), Ui.id(rooms));
                Ui.require(schedule.updateShift(updated),
                        "Cannot allocate: the room may be unavailable or overlap another shift.");
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
    }

    private void allocateWard() {
        Ui.Form form = new Ui.Form();
        JComboBox<String> patient = form.choice("Patient");
        JComboBox<String> ward = form.choice("Ward");
        for (User user : new UserManager().getAllUsers()) {
            if (user instanceof Patient && user.isActive()) {
                patient.addItem(user.getUserID() + " - " + user.getFullName());
            }
        }
        for (HospitalAsset asset : hospital.getAllAssets()) {
            if ((asset != null && asset.getAssetType().equals("Ward")) && asset.getStatus().equals("AVAILABLE")) {
                HospitalAsset w = asset;
                if (w.getAvailableBeds() > 0) {
                    ward.addItem(w.getAssetID() + " - " + w.getAssetName() + " (" + w.getAvailableBeds() + " free)");
                }
            }
        }
        while (form.confirm(this, "Allocate Ward")) {
            try {
                Ui.require(hospital.allocateWard(Ui.id(ward), Ui.id(patient)),
                "Cannot allocate: check ward capacity and whether the patient already has a ward.");
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
        refreshAllocations();
        refreshAssets();
    }

    private void asset(HospitalAsset old, String type) {
        Ui.Form f = new Ui.Form();
        JTextField name = f.field("Name", old == null ? "" : old.getAssetName());
        JTextField location = f.field("Location", old == null ? "" : old.getLocation());
        JComboBox<String> status = f.choice("Status", "AVAILABLE", "OCCUPIED", "MAINTENANCE");
        if (old != null) status.setSelectedItem(old.getStatus());
        String detail = "";
        if ((old != null && old.getAssetType().equals("ConsultationRoom"))) detail = old.getDetail();
        if ((old != null && old.getAssetType().equals("Laboratory"))) detail = old.getDetail();
        if ((old != null && old.getAssetType().equals("ImagingRoom"))) detail = old.getDetail();
        JTextField extra = f.field(type.equals("Ward") ? "Total beds" : "Room / lab / machine type",
        (old != null && old.getAssetType().equals("Ward")) ? "" + old.getNumberOfBeds() : detail);
        JTextField occupied = type.equals("Ward") ? f.field("Occupied beds",
                old == null ? "0" : "" + old.getOccupiedBeds()) : null;
        while (f.confirm(this, "Edit " + type)) {
            try {
                String id = old == null ? hospital.generateAssetID(type) : old.getAssetID();
                String n = Ui.required(name, "Name"), place = Ui.required(location, "Location"), state = Ui.selected(status);
                HospitalAsset a;
                if (type.equals("Ward")) {
                    int beds = Ui.whole(extra, "Total beds", 1, 10000);
                    int used = Ui.whole(occupied, "Occupied beds", 0, beds);
                    a = new HospitalAsset("Ward", id, n, place, state, beds, used);
                } else if (type.equals("ConsultationRoom")) a = new HospitalAsset("ConsultationRoom", id, n, place,
                        state, Ui.required(extra, "Room type"));
                else if (type.equals("Laboratory")) a = new HospitalAsset("Laboratory", id, n, place, state,
                        Ui.required(extra, "Lab type"));
                else a = new HospitalAsset("ImagingRoom", id, n, place, state, Ui.required(extra, "Machine type"));
                Ui.require(old == null ? hospital.addAsset(a) : hospital.updateAsset(a),
                        "Could not save asset. Occupied beds cannot be fewer than its active patient allocations.");
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
        refreshAssets();
    }

    private void rate(ConsultationRate old) {
        Ui.Form f = new Ui.Form();
        JComboBox<String> specialty = f.choice("Specialty");
        for (Specialty s : hospital.getAllSpecialties()) specialty.addItem(s.getSpecialtyID() + " - " + s.getSpecialtyName());
        if (old != null) { Ui.selectID(specialty, old.getSpecialtyID()); specialty.setEnabled(false); }
        JTextField amount = f.field("Base rate (RM)", old == null ? "" : "" + old.getBaseRate());
        JTextField date = f.field("Effective date",
                old == null ? java.time.LocalDate.now().toString() : old.getEffectiveDate());
        while (f.confirm(this, "Consultation Rate")) {
            try {
                ConsultationRate r = new ConsultationRate(old == null ? hospital.generateRateID() : old.getRateID(),
                Ui.id(specialty), Ui.number(amount, "Rate", 0.01, 1000000), Ui.date(date));
                Ui.require(old == null ? hospital.addRate(r) : hospital.updateRate(r),
                        "Cannot save: this specialty may already have a rate.");
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
        refreshRates();
    }

    private void insurance(Insurance old) {
        Ui.Form f = new Ui.Form();
        JTextField name = f.field("Provider", old == null ? "" : old.getProviderName());
        JTextField coverage = f.field("Coverage %", old == null ? "" : "" + old.getCoveragePercent());
        JComboBox<String> status = f.choice("Status", "ACTIVE", "INACTIVE");
        if (old != null) status.setSelectedItem(old.getStatus());
        while (f.confirm(this, "Insurance")) {
            try {
                Insurance i = new Insurance(old == null ? hospital.generateInsuranceID() : old.getInsuranceID(),
                Ui.required(name, "Provider"), Ui.number(coverage, "Coverage", 0, 100), Ui.selected(status));
                Ui.require(old == null ? hospital.addInsurance(i) : hospital.updateInsurance(i),
                        "Could not save insurance.");
                break;
            } catch (RuntimeException error) {
                Ui.error(this, error);
            }
        }
        refreshInsurance();
    }

    private void occupancy() {
        StringBuilder text = new StringBuilder();
        int beds = 0, used = 0;
        for (HospitalAsset a : hospital.getAllAssets()) {
            if ((a != null && a.getAssetType().equals("Ward"))) {
                HospitalAsset w = a;
                beds += w.getNumberOfBeds(); used += w.getOccupiedBeds();
                text.append(w.getAssetName()).append(": ").append(w.getOccupiedBeds()).append(" / ")
                .append(w.getNumberOfBeds()).append(" occupied; ").append(w.getAvailableBeds()).append(" free\n");
            }
        }
        text.append("\nTOTAL: ").append(used).append(" / ").append(beds).append(" occupied; ").append(beds - used).append(" free.");
        Ui.showText(this, "Ward Occupancy", text.toString());
    }

    private void refreshAllocations() {
        allocations.rows.setRowCount(0);
        for (WardAllocation a : hospital.getWardAllocations()) {
            allocations.row(a.getAllocationID(), a.getWardID(), a.getPatientID(),
            a.getAdmittedDate(), a.isActive() ? "Still allocated" : a.getReleasedDate());
        }
    }

    private void refreshAssets() {
        assets.rows.setRowCount(0);
        for (HospitalAsset a : hospital.getAllAssets()) {
            assets.row(a.getAssetID(), a.getAssetType(), a.getAssetName(), a.getLocation(), a.getStatus(), a.getDetails());
        }
    }

    private void refreshRates() {
        rates.rows.setRowCount(0);
        for (ConsultationRate r : hospital.getAllRates()) {
            rates.row(r.getRateID(), r.getSpecialtyID(), r.getBaseRate(), r.getEffectiveDate());
        }
    }

    private void refreshInsurance() {
        insurance.rows.setRowCount(0);
        for (Insurance i : hospital.getAllInsurance()) {
            insurance.row(i.getInsuranceID(), i.getProviderName(), i.getCoveragePercent(), i.getStatus());
        }
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        try {
            String command = event.getActionCommand();
            if (command.equals("allocationsAllocateWard")) allocationsAllocateWard();
            else if (command.equals("allocationsReleaseWard")) allocationsReleaseWard();
            else if (command.equals("assetsAdd")) assetsAdd();
            else if (command.equals("assetsEdit")) assetsEdit();
            else if (command.equals("assetsAllocateConsultationRoom")) assetsAllocateConsultationRoom();
            else if (command.equals("assetsWardOccupancy")) assetsWardOccupancy();
            else if (command.equals("ratesAdd")) ratesAdd();
            else if (command.equals("ratesEdit")) ratesEdit();
            else if (command.equals("insuranceAdd")) insuranceAdd();
            else if (command.equals("insuranceEdit")) insuranceEdit();
        } catch (RuntimeException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(), "Please check", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void allocationsAllocateWard() {
        allocateWard();
    }

    private void allocationsReleaseWard() {
        String id = allocations.selectedID();
        if (Ui.confirm(this, "Release this patient's ward place?")) {
            Ui.require(hospital.releaseWard(id), "This allocation has already been released.");
            refreshAllocations();
            refreshAssets();
        }
    }

    private void assetsAdd() {
        String type = (String) JOptionPane.showInputDialog(this, "Asset type", "Add Asset", JOptionPane.PLAIN_MESSAGE,
        null, new String[]{"Ward", "ConsultationRoom", "Laboratory", "ImagingRoom"}, "Ward");
        if (type != null) asset(null, type);
    }

    private void assetsEdit() {
        HospitalAsset a = hospital.getAssetByID(assets.selectedID()); asset(a, a.getAssetType());
    }

    private void assetsAllocateConsultationRoom() {
        allocateRoom();
    }

    private void assetsWardOccupancy() {
        occupancy();
    }

    private void ratesAdd() {
        rate(null);
    }

    private void ratesEdit() {
        rate(hospital.getRateByID(rates.selectedID()));
    }

    private void insuranceAdd() {
        insurance(null);
    }

    private void insuranceEdit() {
        insurance(hospital.getInsuranceByID(insurance.selectedID()));
    }

}
