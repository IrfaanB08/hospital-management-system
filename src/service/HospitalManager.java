package service;

import java.util.ArrayList;
import model.WardAllocation;
import model.User;
import model.Patient;
import model.AssessmentType;
import model.ConsultationRate;
import model.HospitalAsset;
import model.Department;
import model.Insurance;
import model.Specialty;

public class HospitalManager {
    public ArrayList<WardAllocation> getWardAllocations() {
        ArrayList<WardAllocation> allocations = new ArrayList<>();
        for (String line : FileManager.readAll("wardallocations.txt")) {
            String[] f = FileManager.splitLine(line);
            allocations.add(new WardAllocation(f[0], f[1], f[2], f[3], f[4]));
        }
        return allocations;
    }

    public int allocatedPatients(String wardID) {
        int count = 0;
        for (WardAllocation a : getWardAllocations()) {
            if (a.isActive() && a.getWardID().equals(wardID)) count++;
        }
        return count;
    }

    public boolean allocateWard(String wardID, String patientID) {
        HospitalAsset asset = getAssetByID(wardID);
        User patient = new UserManager().getUserByID(patientID);
        if (!((asset != null && asset.getAssetType().equals("Ward"))) || !(patient instanceof Patient) || !patient.isActive()) return false;
        HospitalAsset ward = asset;
        if (!ward.getStatus().equals("AVAILABLE") || ward.getAvailableBeds() <= 0) return false;
        for (WardAllocation a : getWardAllocations()) {
            if (a.isActive() && a.getPatientID().equals(patientID)) return false;
        }
        WardAllocation allocation = new WardAllocation(
                FileManager.nextID("WAL", "wardallocations.txt"), wardID, patientID,
                java.time.LocalDate.now().toString(), "");
        ArrayList<String> lines = FileManager.readAll("wardallocations.txt");
        lines.add(allocation.toFileString());
        return saveWardAllocation(ward, ward.getOccupiedBeds() + 1, lines);
    }

    public boolean releaseWard(String allocationID) {
        ArrayList<String> lines = FileManager.readAll("wardallocations.txt");
        ArrayList<WardAllocation> allocations = getWardAllocations();
        for (int i = 0; i < allocations.size(); i++) {
            WardAllocation a = allocations.get(i);
            if (a.getAllocationID().equals(allocationID) && a.isActive()) {
                HospitalAsset ward = getAssetByID(a.getWardID());
                if (ward == null || ward.getOccupiedBeds() <= 0) return false;
                a.release(java.time.LocalDate.now().toString());
                lines.set(i, a.toFileString());
                return saveWardAllocation(ward, ward.getOccupiedBeds() - 1, lines);
            }
        }
        return false;
    }

    private boolean saveWardAllocation(HospitalAsset ward, int occupied, ArrayList<String> allocations) {
        HospitalAsset updated = new HospitalAsset("Ward", ward.getAssetID(), ward.getAssetName(), ward.getLocation(),
                ward.getStatus(), ward.getNumberOfBeds(), occupied);
        ArrayList<String> assets = FileManager.readAll("assets.txt");
        for (int i = 0; i < assets.size(); i++) {
            if (FileManager.splitLine(assets.get(i))[0].equals(ward.getAssetID())) {
                assets.set(i, assetLineFor(updated));
            }
        }
        return FileManager.writePair("assets.txt", assets, "wardallocations.txt", allocations);
    }

    // Departments

    public ArrayList<Department> getAllDepartments() {
        ArrayList<Department> list = new ArrayList<>();
        ArrayList<String> lines = FileManager.readAll("departments.txt");

        for (int i = 0; i < lines.size(); i++) {
            String[] fields = FileManager.splitLine(lines.get(i));
            if (fields.length < 3) {
                continue;
            }
            list.add(new Department(fields[0], fields[1], fields[2]));
        }

        return list;
    }

    public Department getDepartmentByID(String departmentID) {
        ArrayList<Department> list = getAllDepartments();

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getDepartmentID().equals(departmentID)) {
                return list.get(i);
            }
        }

        return null;
    }

    public boolean isDepartmentNameTaken(String name, String skipDepartmentID) {
        ArrayList<Department> list = getAllDepartments();

        for (Department d : list) {
            if (d.getDepartmentID().equals(skipDepartmentID)) {
                continue;
            }
            if (d.getDepartmentName().equalsIgnoreCase(name.trim())) {
                return true;
            }
        }

        return false;
    }

    public String generateDepartmentID() {
        return FileManager.nextID("DEP", "departments.txt");
    }

    public boolean addDepartment(Department department) {
        if (getDepartmentByID(department.getDepartmentID()) != null) {
            return false;
        }
        if (isDepartmentNameTaken(department.getDepartmentName(), "")) {
            return false;
        }

        return FileManager.append("departments.txt", departmentLineFor(department));
    }

    public boolean updateDepartment(Department department) {
        return FileManager.update("departments.txt", department.getDepartmentID(),
                                  departmentLineFor(department));
    }

    // Keep the department for existing specialties.
    public boolean deactivateDepartment(String departmentID) {
        Department d = getDepartmentByID(departmentID);
        if (d == null) {
            return false;
        }

        d.setStatus("INACTIVE");
        return updateDepartment(d);
    }

    private String departmentLineFor(Department d) {
        return d.getDepartmentID() + "|" + d.getDepartmentName() + "|" + d.getStatus();
    }
    // Specialties

    public ArrayList<Specialty> getAllSpecialties() {
        ArrayList<Specialty> list = new ArrayList<>();
        ArrayList<String> lines = FileManager.readAll("specialties.txt");

        for (int i = 0; i < lines.size(); i++) {
            String[] fields = FileManager.splitLine(lines.get(i));
            if (fields.length < 3) {
                continue;
            }
            list.add(new Specialty(fields[0], fields[1], fields[2]));
        }

        return list;
    }

    public Specialty getSpecialtyByID(String specialtyID) {
        ArrayList<Specialty> list = getAllSpecialties();

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getSpecialtyID().equals(specialtyID)) {
                return list.get(i);
            }
        }

        return null;
    }

    public ArrayList<Specialty> getSpecialtiesByDepartment(String departmentID) {
        ArrayList<Specialty> result = new ArrayList<>();
        ArrayList<Specialty> all = getAllSpecialties();

        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getDepartmentID().equals(departmentID)) {
                result.add(all.get(i));
            }
        }

        return result;
    }

    public boolean isSpecialtyNameTaken(String name, String skipSpecialtyID) {
        ArrayList<Specialty> list = getAllSpecialties();

        for (Specialty s : list) {
            if (s.getSpecialtyID().equals(skipSpecialtyID)) {
                continue;
            }
            if (s.getSpecialtyName().equalsIgnoreCase(name.trim())) {
                return true;
            }
        }

        return false;
    }

    public String generateSpecialtyID() {
        return FileManager.nextID("SPC", "specialties.txt");
    }

    // Check that the department exists.
    public boolean addSpecialty(Specialty specialty) {
        if (getSpecialtyByID(specialty.getSpecialtyID()) != null) {
            return false;
        }
        if (getDepartmentByID(specialty.getDepartmentID()) == null) {
            return false;
        }
        if (isSpecialtyNameTaken(specialty.getSpecialtyName(), "")) {
            return false;
        }

        return FileManager.append("specialties.txt", specialtyLineFor(specialty));
    }

    public boolean updateSpecialty(Specialty specialty) {
        if (getDepartmentByID(specialty.getDepartmentID()) == null) {
            return false;
        }

        return FileManager.update("specialties.txt", specialty.getSpecialtyID(),
                                  specialtyLineFor(specialty));
    }

    private String specialtyLineFor(Specialty s) {
        return s.getSpecialtyID() + "|" + s.getSpecialtyName() + "|" + s.getDepartmentID();
    }
    // Assessment types

    public ArrayList<AssessmentType> getAllAssessmentTypes() {
        ArrayList<AssessmentType> list = new ArrayList<>();
        ArrayList<String> lines = FileManager.readAll("assessmenttypes.txt");

        for (int i = 0; i < lines.size(); i++) {
            String[] fields = FileManager.splitLine(lines.get(i));
            if (fields.length < 6) {
                continue;
            }

            double normalMax = 0;
            double borderlineMax = 0;
            if (Validator.isDouble(fields[3])) {
                normalMax = Double.parseDouble(fields[3]);
            }
            if (Validator.isDouble(fields[4])) {
                borderlineMax = Double.parseDouble(fields[4]);
            }

            list.add(new AssessmentType(fields[0], fields[1], fields[2],
                                        normalMax, borderlineMax, fields[5]));
        }

        return list;
    }

    public AssessmentType getAssessmentTypeByID(String typeID) {
        ArrayList<AssessmentType> list = getAllAssessmentTypes();

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getTypeID().equals(typeID)) {
                return list.get(i);
            }
        }

        return null;
    }

    public boolean isAssessmentTypeNameTaken(String name, String skipTypeID) {
        ArrayList<AssessmentType> list = getAllAssessmentTypes();

        for (AssessmentType t : list) {
            if (t.getTypeID().equals(skipTypeID)) {
                continue;
            }
            if (t.getTypeName().equalsIgnoreCase(name.trim())) {
                return true;
            }
        }

        return false;
    }

    public String generateAssessmentTypeID() {
        return FileManager.nextID("ATY", "assessmenttypes.txt");
    }

    public boolean addAssessmentType(AssessmentType type) {
        if (getAssessmentTypeByID(type.getTypeID()) != null) {
            return false;
        }
        if (isAssessmentTypeNameTaken(type.getTypeName(), "")) {
            return false;
        }
        if (type.getNormalMax() >= type.getBorderlineMax()) {
            return false;
        }

        return FileManager.append("assessmenttypes.txt", assessmentTypeLineFor(type));
    }

    public boolean updateAssessmentType(AssessmentType type) {
        if (type.getNormalMax() >= type.getBorderlineMax()) {
            return false;
        }

        return FileManager.update("assessmenttypes.txt", type.getTypeID(),
                                  assessmentTypeLineFor(type));
    }

    // Keep the assessment type for old results.
    public boolean deactivateAssessmentType(String typeID) {
        AssessmentType t = getAssessmentTypeByID(typeID);
        if (t == null) {
            return false;
        }

        t.setStatus("INACTIVE");
        return FileManager.update("assessmenttypes.txt", typeID, assessmentTypeLineFor(t));
    }

    private String assessmentTypeLineFor(AssessmentType t) {
        return t.getTypeID() + "|" + t.getTypeName() + "|" + t.getUnit() + "|"
             + t.getNormalMax() + "|" + t.getBorderlineMax() + "|" + t.getStatus();
    }

    // Assets, rates and insurance
    public ArrayList<HospitalAsset> getAllAssets() {
        ArrayList<HospitalAsset> assets = new ArrayList<>();
        ArrayList<String> lines = FileManager.readAll("assets.txt");

        for (int i = 0; i < lines.size(); i++) {
            String[] fields = FileManager.splitLine(lines.get(i));
            if (fields.length < 7) {
                continue;
            }
            HospitalAsset asset = buildAsset(fields);
            if (asset != null) {
                assets.add(asset);
            }
        }

        return assets;
    }

    public HospitalAsset getAssetByID(String assetID) {
        ArrayList<String> lines = FileManager.readAll("assets.txt");

        for (int i = 0; i < lines.size(); i++) {
            String[] fields = FileManager.splitLine(lines.get(i));
            if (fields.length < 7) {
                continue;
            }
            if (fields[0].equals(assetID)) {
                return buildAsset(fields);
            }
        }

        return null;
    }

    public String generateAssetID(String type) {
        String prefix;
        if (type.equals("Ward")) prefix = "WRD";
        else if (type.equals("ConsultationRoom")) prefix = "ROM";
        else if (type.equals("Laboratory")) prefix = "LBR";
        else if (type.equals("ImagingRoom")) prefix = "XRR";
        else throw new IllegalArgumentException("Unknown asset type.");
        return FileManager.nextID(prefix, "assets.txt");
    }

    public boolean addAsset(HospitalAsset asset) {
        if (getAssetByID(asset.getAssetID()) != null) return false;
        return FileManager.append("assets.txt", assetLineFor(asset));
    }

    public boolean updateAsset(HospitalAsset asset) {
        if (asset.getAssetType().equals("Ward")) {
            if (asset.getNumberOfBeds() < 1 || asset.getOccupiedBeds() < allocatedPatients(asset.getAssetID())
                    || asset.getOccupiedBeds() > asset.getNumberOfBeds()) return false;
        }
        return FileManager.update("assets.txt", asset.getAssetID(), assetLineFor(asset));
    }

    private HospitalAsset buildAsset(String[] fields) {
        String type = fields[1];
        if (type.equals("Ward")) {
            int beds = Validator.isInteger(fields[5]) ? Integer.parseInt(fields[5]) : 0;
            int occupied = Validator.isInteger(fields[6]) ? Integer.parseInt(fields[6]) : 0;
            return new HospitalAsset(type, fields[0], fields[2], fields[3], fields[4], beds, occupied);
        }
        if (type.equals("ConsultationRoom") || type.equals("Laboratory") || type.equals("ImagingRoom")) {
            return new HospitalAsset(type, fields[0], fields[2], fields[3], fields[4], fields[5]);
        }
        return null;
    }

    private String assetLineFor(HospitalAsset asset) {
        String common = asset.getAssetID() + "|" + asset.getAssetType() + "|"
                + asset.getAssetName() + "|" + asset.getLocation() + "|" + asset.getStatus() + "|";
        if (asset.getAssetType().equals("Ward")) {
            return common + asset.getNumberOfBeds() + "|" + asset.getOccupiedBeds();
        }
        return common + asset.getDetail() + "|";
    }
    public ArrayList<ConsultationRate> getAllRates() {
        ArrayList<ConsultationRate> rates = new ArrayList<>();
        ArrayList<String> lines = FileManager.readAll("rates.txt");

        for (int i = 0; i < lines.size(); i++) {
            String[] fields = FileManager.splitLine(lines.get(i));
            if (fields.length < 4) {
                continue;
            }
            ConsultationRate rate = buildRate(fields);
            if (rate != null) {
                rates.add(rate);
            }
        }

        return rates;
    }

    public ConsultationRate getRateByID(String rateID) {
        ArrayList<ConsultationRate> rates = getAllRates();

        for (int i = 0; i < rates.size(); i++) {
            if (rates.get(i).getRateID().equals(rateID)) {
                return rates.get(i);
            }
        }

        return null;
    }

    public ConsultationRate getRateBySpecialty(String specialtyID) {
        ArrayList<ConsultationRate> rates = getAllRates();

        for (int i = 0; i < rates.size(); i++) {
            if (rates.get(i).getSpecialtyID().equals(specialtyID)) {
                return rates.get(i);
            }
        }

        return null;
    }

    public String generateRateID() {
        return FileManager.nextID("RTE", "rates.txt");
    }

    public boolean addRate(ConsultationRate rate) {
        if (getRateBySpecialty(rate.getSpecialtyID()) != null) {
            return false;
        }

        return FileManager.append("rates.txt", rateLineFor(rate));
    }

    public boolean updateRate(ConsultationRate rate) {
        return FileManager.update("rates.txt", rate.getRateID(), rateLineFor(rate));
    }

    private ConsultationRate buildRate(String[] fields) {
        double baseRate = 0;
        if (Validator.isDouble(fields[2])) {
            baseRate = Double.parseDouble(fields[2]);
        }

        return new ConsultationRate(fields[0], fields[1], baseRate, fields[3]);
    }

    private String rateLineFor(ConsultationRate rate) {
        return rate.getRateID() + "|" + rate.getSpecialtyID() + "|"
             + rate.getBaseRate() + "|" + rate.getEffectiveDate();
    }
    // Insurance

    public ArrayList<Insurance> getAllInsurance() {
        ArrayList<Insurance> list = new ArrayList<>();
        ArrayList<String> lines = FileManager.readAll("insurance.txt");

        for (int i = 0; i < lines.size(); i++) {
            String[] fields = FileManager.splitLine(lines.get(i));
            if (fields.length < 4) {
                continue;
            }
            Insurance insurance = buildInsurance(fields);
            if (insurance != null) {
                list.add(insurance);
            }
        }

        return list;
    }

    public Insurance getInsuranceByID(String insuranceID) {
        ArrayList<Insurance> list = getAllInsurance();

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getInsuranceID().equals(insuranceID)) {
                return list.get(i);
            }
        }

        return null;
    }

    public String generateInsuranceID() {
        return FileManager.nextID("INS", "insurance.txt");
    }

    public boolean addInsurance(Insurance insurance) {
        if (getInsuranceByID(insurance.getInsuranceID()) != null) {
            return false;
        }

        return FileManager.append("insurance.txt", insuranceLineFor(insurance));
    }

    public boolean updateInsurance(Insurance insurance) {
        return FileManager.update("insurance.txt", insurance.getInsuranceID(),
                                  insuranceLineFor(insurance));
    }

    public boolean deactivateInsurance(String insuranceID) {
        Insurance insurance = getInsuranceByID(insuranceID);
        if (insurance == null) {
            return false;
        }

        insurance.setStatus("INACTIVE");
        return updateInsurance(insurance);
    }

    private Insurance buildInsurance(String[] fields) {
        double coverage = 0;
        if (Validator.isDouble(fields[2])) {
            coverage = Double.parseDouble(fields[2]);
        }

        return new Insurance(fields[0], fields[1], coverage, fields[3]);
    }

    private String insuranceLineFor(Insurance insurance) {
        return insurance.getInsuranceID() + "|" + insurance.getProviderName() + "|"
             + insurance.getCoveragePercent() + "|" + insurance.getStatus();
    }
}
