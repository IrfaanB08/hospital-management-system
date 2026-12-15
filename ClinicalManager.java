package service;

import java.util.ArrayList;
import model.Consultation;
import model.ServiceRequest;
import model.LabResult;
import model.MedicalAssessment;
import model.Medication;
import model.Prescription;
import model.PrescriptionItem;
import model.VitalSigns;

public class ClinicalManager {
    // Consultations

    public ArrayList<Consultation> getAllConsultations() {
        ArrayList<Consultation> list = new ArrayList<>();
        ArrayList<String> lines = FileManager.readAll("consultations.txt");

        for (int i = 0; i < lines.size(); i++) {
            String[] f = FileManager.splitLine(lines.get(i));
            if (f.length < 7) {
                continue;
            }
            list.add(new Consultation(f[0], f[1], f[2], f[3], f[4], f[5], f[6]));
        }

        return list;
    }

    public Consultation getConsultationByID(String consultationID) {
        ArrayList<Consultation> list = getAllConsultations();

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getConsultationID().equals(consultationID)) {
                return list.get(i);
            }
        }

        return null;
    }

    public ArrayList<Consultation> getConsultationsByDoctor(String doctorID) {
        ArrayList<Consultation> result = new ArrayList<>();
        ArrayList<Consultation> all = getAllConsultations();

        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getDoctorID().equals(doctorID)) {
                result.add(all.get(i));
            }
        }

        return result;
    }

    public ArrayList<Consultation> getConsultationsByPatient(String patientID) {
        ArrayList<Consultation> result = new ArrayList<>();
        ArrayList<Consultation> all = getAllConsultations();

        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getPatientID().equals(patientID)) {
                result.add(all.get(i));
            }
        }

        return result;
    }

    public Consultation getConsultationByAppointment(String appointmentID) {
        ArrayList<Consultation> all = getAllConsultations();

        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getAppointmentID().equals(appointmentID)) {
                return all.get(i);
            }
        }

        return null;
    }

    public String generateConsultationID() {
        return FileManager.nextID("CON", "consultations.txt");
    }

    public boolean addConsultation(Consultation c) {
        model.Appointment appointment = new ScheduleManager().getAppointmentByID(c.getAppointmentID());
        if (appointment == null || !appointment.isBooked()
                || !appointment.getPatientID().equals(c.getPatientID())
                || !appointment.getDoctorID().equals(c.getDoctorID())
                || getConsultationByAppointment(c.getAppointmentID()) != null) return false;
        if (getConsultationByID(c.getConsultationID()) != null) {
            return false;
        }

        ArrayList<String> consultations = FileManager.readAll("consultations.txt");
        ArrayList<String> appointments = FileManager.readAll("appointments.txt");
        consultations.add(consultationLineFor(c));
        appointment.markAsCompleted();
        for (int i = 0; i < appointments.size(); i++) {
            if (FileManager.splitLine(appointments.get(i))[0].equals(appointment.getAppointmentID())) {
                appointments.set(i, appointment.toFileString());
            }
        }
        return FileManager.writePair("consultations.txt", consultations, "appointments.txt", appointments);
    }

    public boolean updateConsultation(Consultation c) {
        return FileManager.update("consultations.txt", c.getConsultationID(),
                                  consultationLineFor(c));
    }

    private String consultationLineFor(Consultation c) {
        return c.getConsultationID() + "|" + c.getAppointmentID() + "|"
             + c.getDoctorID() + "|" + c.getPatientID() + "|"
             + c.getConsultationDate() + "|" + c.getNotes() + "|" + c.getDiagnosis();
    }
    // Vital signs

    public ArrayList<VitalSigns> getAllVitalSigns() {
        ArrayList<VitalSigns> list = new ArrayList<>();
        ArrayList<String> lines = FileManager.readAll("vitalsigns.txt");

        for (int i = 0; i < lines.size(); i++) {
            String[] f = FileManager.splitLine(lines.get(i));
            if (f.length < 7) {
                continue;
            }

            double temperature = 0;
            int pulse = 0;
            double weight = 0;
            double height = 0;

            if (Validator.isDouble(f[2]))  { temperature = Double.parseDouble(f[2]); }
            if (Validator.isInteger(f[4])) { pulse = Integer.parseInt(f[4]); }
            if (Validator.isDouble(f[5]))  { weight = Double.parseDouble(f[5]); }
            if (Validator.isDouble(f[6]))  { height = Double.parseDouble(f[6]); }

            list.add(new VitalSigns(f[0], f[1], temperature, f[3], pulse, weight, height));
        }

        return list;
    }

    public VitalSigns getVitalSignsByConsultation(String consultationID) {
        ArrayList<VitalSigns> list = getAllVitalSigns();

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getConsultationID().equals(consultationID)) {
                return list.get(i);
            }
        }

        return null;
    }

    public String generateVitalSignsID() {
        return FileManager.nextID("VIT", "vitalsigns.txt");
    }

    public boolean addVitalSigns(VitalSigns v) {
        // Allow one set of vital signs per consultation.
        if (getVitalSignsByConsultation(v.getConsultationID()) != null) {
            return false;
        }

        return FileManager.append("vitalsigns.txt", vitalSignsLineFor(v));
    }

    public boolean updateVitalSigns(VitalSigns v) {
        return FileManager.update("vitalsigns.txt", v.getRecordID(), vitalSignsLineFor(v));
    }

    private String vitalSignsLineFor(VitalSigns v) {
        return v.getRecordID() + "|" + v.getConsultationID() + "|"
             + v.getTemperature() + "|" + v.getBloodPressure() + "|"
             + v.getPulse() + "|" + v.getWeight() + "|" + v.getHeight();
    }
    // Medical assessments

    public ArrayList<MedicalAssessment> getAllAssessments() {
        ArrayList<MedicalAssessment> list = new ArrayList<>();
        ArrayList<String> lines = FileManager.readAll("assessments.txt");

        for (int i = 0; i < lines.size(); i++) {
            String[] f = FileManager.splitLine(lines.get(i));
            if (f.length < 5) {
                continue;
            }

            double reading = 0;
            if (Validator.isDouble(f[3])) {
                reading = Double.parseDouble(f[3]);
            }

            list.add(new MedicalAssessment(f[0], f[1], f[2], reading, f[4]));
        }

        return list;
    }

    public MedicalAssessment getAssessmentByID(String assessmentID) {
        ArrayList<MedicalAssessment> list = getAllAssessments();

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getAssessmentID().equals(assessmentID)) {
                return list.get(i);
            }
        }

        return null;
    }

    public ArrayList<MedicalAssessment> getAssessmentsByConsultation(String consultationID) {
        ArrayList<MedicalAssessment> result = new ArrayList<>();
        ArrayList<MedicalAssessment> all = getAllAssessments();

        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getConsultationID().equals(consultationID)) {
                result.add(all.get(i));
            }
        }

        return result;
    }

    public String generateAssessmentID() {
        return FileManager.nextID("ASM", "assessments.txt");
    }

    public boolean addAssessment(MedicalAssessment a) {
        if (getAssessmentByID(a.getAssessmentID()) != null) {
            return false;
        }

        return FileManager.append("assessments.txt", assessmentLineFor(a));
    }

    private String assessmentLineFor(MedicalAssessment a) {
        return a.getAssessmentID() + "|" + a.getConsultationID() + "|"
             + a.getAssessmentTypeID() + "|" + a.getReadingValue() + "|" + a.getGrade();
    }
    // Lab results

    public ArrayList<LabResult> getAllLabResults() {
        ArrayList<LabResult> list = new ArrayList<>();
        ArrayList<String> lines = FileManager.readAll("labresults.txt");

        for (int i = 0; i < lines.size(); i++) {
            String[] f = FileManager.splitLine(lines.get(i));
            if (f.length < 5) {
                continue;
            }
            list.add(new LabResult(f[0], f[1], f[2], f[3], f[4]));
        }

        return list;
    }

    public LabResult getLabResultByID(String resultID) {
        ArrayList<LabResult> list = getAllLabResults();

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getResultID().equals(resultID)) {
                return list.get(i);
            }
        }

        return null;
    }

    // Allow one result per lab request.
    public LabResult getLabResultByRequest(String requestID) {
        ArrayList<LabResult> list = getAllLabResults();

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getRequestID().equals(requestID)) {
                return list.get(i);
            }
        }

        return null;
    }

    public String generateLabResultID() {
        return FileManager.nextID("RES", "labresults.txt");
    }

    public boolean addLabResult(LabResult r) {
        if (getLabResultByID(r.getResultID()) != null) {
            return false;
        }
        if (getLabResultByRequest(r.getRequestID()) != null) {
            return false;
        }

        model.ServiceRequest request = getRequestByID(r.getRequestID());
        if (!((request != null && request.getRequestType().equals("LAB"))) || !request.isApproved()) return false;
        ArrayList<String> results = FileManager.readAll("labresults.txt");
        ArrayList<String> requests = FileManager.readAll("servicerequests.txt");
        results.add(labResultLineFor(r));
        for (int i = 0; i < requests.size(); i++) {
            String[] fields = FileManager.splitLine(requests.get(i));
            if (fields[0].equals(r.getRequestID())) {
                fields[6] = model.ServiceRequest.COMPLETED;
                requests.set(i, String.join("|", fields));
            }
        }
        return FileManager.writePair("labresults.txt", results, "servicerequests.txt", requests);
    }

    public boolean updateLabResult(LabResult r) {
        return FileManager.update("labresults.txt", r.getResultID(), labResultLineFor(r));
    }

    private String labResultLineFor(LabResult r) {
        return r.getResultID() + "|" + r.getRequestID() + "|" + r.getResultValue()
             + "|" + r.getRemarks() + "|" + r.getResultDate();
    }

    // Medicine list

    public ArrayList<Medication> getAllMedications() {
        ArrayList<Medication> list = new ArrayList<>();
        ArrayList<String> lines = FileManager.readAll("medications.txt");

        for (int i = 0; i < lines.size(); i++) {
            String[] f = FileManager.splitLine(lines.get(i));
            if (f.length < 4) {
                continue;
            }

            double price = 0;
            int stock = 0;
            if (Validator.isDouble(f[2]))  { price = Double.parseDouble(f[2]); }
            if (Validator.isInteger(f[3])) { stock = Integer.parseInt(f[3]); }

            list.add(new Medication(f[0], f[1], price, stock));
        }

        return list;
    }

    public Medication getMedicationByID(String medicationID) {
        ArrayList<Medication> list = getAllMedications();

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getMedicationID().equals(medicationID)) {
                return list.get(i);
            }
        }

        return null;
    }

    public String generateMedicationID() {
        return FileManager.nextID("MED", "medications.txt");
    }

    public boolean addMedication(Medication m) {
        if (getMedicationByID(m.getMedicationID()) != null) {
            return false;
        }

        return FileManager.append("medications.txt", medicationLineFor(m));
    }

    public void createDefaultMedicationsIfEmpty() {
        if (FileManager.readAll("medications.txt").size() > 0) {
            return;
        }

        FileManager.append("medications.txt", "MED001|Paracetamol 500mg|0.50|500");
        FileManager.append("medications.txt", "MED002|Amoxicillin 250mg|1.20|300");
        FileManager.append("medications.txt", "MED003|Ibuprofen 400mg|0.80|400");
        FileManager.append("medications.txt", "MED004|Metformin 500mg|0.90|250");
        FileManager.append("medications.txt", "MED005|Amlodipine 5mg|1.10|200");
        FileManager.append("medications.txt", "MED006|Salbutamol Inhaler|18.00|60");
        FileManager.append("medications.txt", "MED007|Cetirizine 10mg|0.60|350");
        FileManager.append("medications.txt", "MED008|Omeprazole 20mg|1.50|180");
        FileManager.append("medications.txt", "MED009|Atorvastatin 20mg|1.80|150");
        FileManager.append("medications.txt", "MED010|Insulin Injection|35.00|40");
    }

    private String medicationLineFor(Medication m) {
        return m.getMedicationID() + "|" + m.getMedicationName() + "|"
             + m.getUnitPrice() + "|" + m.getStock();
    }
    // Prescriptions and their items

    public ArrayList<Prescription> getAllPrescriptions() {
        ArrayList<Prescription> list = new ArrayList<>();
        ArrayList<String> lines = FileManager.readAll("prescriptions.txt");

        for (int i = 0; i < lines.size(); i++) {
            String[] f = FileManager.splitLine(lines.get(i));
            if (f.length < 6) {
                continue;
            }

            Prescription p = new Prescription(f[0], f[1], f[2], f[3], f[4], f[5]);

            // Add the saved medicine items to their prescription.
            ArrayList<PrescriptionItem> items = getItemsByPrescription(p.getPrescriptionID());
            for (int j = 0; j < items.size(); j++) {
                p.addItem(items.get(j));
            }

            list.add(p);
        }

        return list;
    }

    public Prescription getPrescriptionByID(String prescriptionID) {
        ArrayList<Prescription> list = getAllPrescriptions();

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getPrescriptionID().equals(prescriptionID)) {
                return list.get(i);
            }
        }

        return null;
    }

    public ArrayList<Prescription> getPrescriptionsByConsultation(String consultationID) {
        ArrayList<Prescription> result = new ArrayList<>();
        ArrayList<Prescription> all = getAllPrescriptions();

        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getConsultationID().equals(consultationID)) {
                result.add(all.get(i));
            }
        }

        return result;
    }

    public ArrayList<Prescription> getPrescriptionsByPatient(String patientID) {
        ArrayList<Prescription> result = new ArrayList<>();
        ArrayList<Prescription> all = getAllPrescriptions();

        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getPatientID().equals(patientID)) {
                result.add(all.get(i));
            }
        }

        return result;
    }

    public String generatePrescriptionID() {
        return FileManager.nextID("PRE", "prescriptions.txt");
    }

    public String generateItemID() {
        return FileManager.nextID("ITM", "prescriptionitems.txt");
    }

    public boolean addPrescription(Prescription p) {
        model.Consultation consultation = getConsultationByID(p.getConsultationID());
        if (consultation == null || !consultation.getDoctorID().equals(p.getDoctorID())
                || !consultation.getPatientID().equals(p.getPatientID())) return false;
        if (getPrescriptionByID(p.getPrescriptionID()) != null) {
            return false;
        }
        if (!p.hasItems()) {
            return false;
        }

        ArrayList<PrescriptionItem> items = p.getItems();

        for (int i = 0; i < items.size(); i++) {
            if (getMedicationByID(items.get(i).getMedicationID()) == null) {
                return false;
            }
        }

        ArrayList<String> headers = FileManager.readAll("prescriptions.txt");
        ArrayList<String> savedItems = FileManager.readAll("prescriptionitems.txt");
        headers.add(prescriptionLineFor(p));
        for (PrescriptionItem item : items) {
            if (!item.getPrescriptionID().equals(p.getPrescriptionID())) return false;
            for (String saved : savedItems) {
                if (FileManager.splitLine(saved)[0].equals(item.getItemID())) return false;
            }
            savedItems.add(itemLineFor(item));
        }
        return FileManager.writePair("prescriptions.txt", headers,
                "prescriptionitems.txt", savedItems);
    }

    public ArrayList<PrescriptionItem> getItemsByPrescription(String prescriptionID) {
        ArrayList<PrescriptionItem> result = new ArrayList<>();
        ArrayList<String> lines = FileManager.readAll("prescriptionitems.txt");

        for (int i = 0; i < lines.size(); i++) {
            String[] f = FileManager.splitLine(lines.get(i));
            if (f.length < 5) {
                continue;
            }
            if (f[1].equals(prescriptionID)) {
                result.add(new PrescriptionItem(f[0], f[1], f[2], f[3], f[4]));
            }
        }

        return result;
    }

    private String prescriptionLineFor(Prescription p) {
        return p.getPrescriptionID() + "|" + p.getConsultationID() + "|"
             + p.getDoctorID() + "|" + p.getPatientID() + "|"
             + p.getIssueDate() + "|" + p.getInstructions();
    }

    private String itemLineFor(PrescriptionItem item) {
        return item.getItemID() + "|" + item.getPrescriptionID() + "|"
             + item.getMedicationID() + "|" + item.getDosage() + "|" + item.getDuration();
    }

    // Lab and imaging requests
    public ArrayList<ServiceRequest> getAllRequests() {
        ArrayList<ServiceRequest> list = new ArrayList<>();
        ArrayList<String> lines = FileManager.readAll("servicerequests.txt");

        for (int i = 0; i < lines.size(); i++) {
            String[] f = FileManager.splitLine(lines.get(i));
            if (f.length < 8) {
                continue;
            }
            ServiceRequest r = buildRequest(f);
            if (r != null) {
                list.add(r);
            }
        }

        return list;
    }

    public ServiceRequest getRequestByID(String requestID) {
        ArrayList<ServiceRequest> list = getAllRequests();

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getRequestID().equals(requestID)) {
                return list.get(i);
            }
        }

        return null;
    }

    public ArrayList<ServiceRequest> getRequestsByConsultation(String consultationID) {
        ArrayList<ServiceRequest> result = new ArrayList<>();
        ArrayList<ServiceRequest> all = getAllRequests();

        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getConsultationID().equals(consultationID)) {
                result.add(all.get(i));
            }
        }

        return result;
    }

    public ArrayList<ServiceRequest> getRequestsByStatus(String status) {
        ArrayList<ServiceRequest> result = new ArrayList<>();
        ArrayList<ServiceRequest> all = getAllRequests();

        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getStatus().equals(status)) {
                result.add(all.get(i));
            }
        }

        return result;
    }

    public ArrayList<ServiceRequest> getApprovedLabRequests() {
        ArrayList<ServiceRequest> result = new ArrayList<>();
        ArrayList<ServiceRequest> all = getAllRequests();

        for (ServiceRequest r : all) {
            if (r.isApproved() && r.getRequestType().equals("LAB")) {
                result.add(r);
            }
        }

        return result;
    }

    public String generateLabRequestID() {
        return FileManager.nextID("LAB", "servicerequests.txt");
    }

    public String generateImagingRequestID() {
        return FileManager.nextID("IMG", "servicerequests.txt");
    }

    public boolean addRequest(ServiceRequest request) {
        if (getRequestByID(request.getRequestID()) != null) {
            return false;
        }

        return FileManager.append("servicerequests.txt", requestLineFor(request));
    }

    public boolean updateRequest(ServiceRequest request) {
        return FileManager.update("servicerequests.txt", request.getRequestID(),
                                  requestLineFor(request));
    }

    public boolean approveRequest(String requestID, String assetID) {
        ServiceRequest request = getRequestByID(requestID);
        if (request == null) {
            return false;
        }

        model.HospitalAsset asset = new HospitalManager().getAssetByID(assetID);
        if (asset == null || !asset.getStatus().equals("AVAILABLE")) return false;
        if ((request != null && request.getRequestType().equals("LAB")) && !((asset != null && asset.getAssetType().equals("Laboratory")))) return false;
        if ((request != null && request.getRequestType().equals("IMAGING")) && !((asset != null && asset.getAssetType().equals("ImagingRoom")))) return false;
        if (!request.approve(assetID)) {
            return false;
        }

        return updateRequest(request);
    }

    public boolean rejectRequest(String requestID) {
        ServiceRequest request = getRequestByID(requestID);
        if (request == null) {
            return false;
        }

        if (!request.reject()) {
            return false;
        }

        return updateRequest(request);
    }

    public boolean completeRequest(String requestID) {
        ServiceRequest request = getRequestByID(requestID);
        if (request == null) {
            return false;
        }

        if (!request.markAsCompleted()) {
            return false;
        }

        return updateRequest(request);
    }

    private ServiceRequest buildRequest(String[] f) {
        String requestID = f[0];
        String requestType = f[1];
        String consultationID = f[2];
        String patientID = f[3];
        String requestDate = f[4];
        String detail = f[5];
        String status = f[6];
        String assignedAssetID = f[7];

        if (requestType.equals("LAB")) {
            return new ServiceRequest("LAB", requestID, consultationID, patientID,
                                  requestDate, status, assignedAssetID, detail);

        } else if (requestType.equals("IMAGING")) {
            return new ServiceRequest("IMAGING", requestID, consultationID, patientID,
                                      requestDate, status, assignedAssetID, detail);
        }

        return null;
    }

    // Lab and imaging requests use the same file format.
    private String requestLineFor(ServiceRequest r) {
        return r.getRequestID() + "|" + r.getRequestType() + "|"
             + r.getConsultationID() + "|" + r.getPatientID() + "|"
             + r.getRequestDate() + "|" + r.getDetail() + "|"
             + r.getStatus() + "|" + r.getAssignedAssetID();
    }
}
