package service;

import dao.DoctorDAO;
import dao.MedicalRecordDAO;
import dao.PatientDAO;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;
import model.MedicalRecord;
import model.Patient;
import util.InputUtil;

/** Medical Records menu + logic. Uses LinkedList for the visit history. */
public class MedicalRecordService {

    private final MedicalRecordDAO dao = new MedicalRecordDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();

    public void menu() {
        while (true) {
            System.out.println("\n===== MEDICAL RECORDS =====");
            System.out.println("1. Add Diagnosis Record");
            System.out.println("2. View Patient Medical History / Search by Patient ID");
            System.out.println("3. Back");
            int choice = InputUtil.readIntInRange("Enter choice: ", 1, 3);
            try {
                switch (choice) {
                    case 1: addRecord(); break;
                    case 2: viewHistory(); break;
                    default: return;
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private void addRecord() throws SQLException {
        int patientId = InputUtil.readInt("Patient ID: ");
        Patient p = patientDAO.getPatientById(patientId);
        if (p == null) {
            System.out.println("No patient found with ID " + patientId);
            return;
        }
        int doctorId = InputUtil.readInt("Doctor ID: ");
        if (doctorDAO.getDoctorById(doctorId) == null) {
            System.out.println("No doctor found with ID " + doctorId);
            return;
        }
        MedicalRecord r = new MedicalRecord();
        r.setPatientId(patientId);
        r.setDoctorId(doctorId);
        r.setDiagnosis(InputUtil.readString("Diagnosis: "));
        r.setNotes(InputUtil.readOptional("Notes (optional): "));
        r.setVisitDate(LocalDate.now().toString());
        int id = dao.addRecord(r);
        System.out.println("Medical record added. Record ID = " + id + " (use it to add prescriptions)");
        ActivityService.log("Added medical record #" + id + " for " + p.getName());
    }

    private void viewHistory() throws SQLException {
        int patientId = InputUtil.readInt("Patient ID: ");
        Patient p = patientDAO.getPatientById(patientId);
        if (p == null) {
            System.out.println("No patient found with ID " + patientId);
            return;
        }
        List<MedicalRecord> records = dao.getByPatient(patientId);

        /*
         * LINKEDLIST: each element is linked to the next one. It is good for a history because
         * we add visits one after another with addLast() and can read the oldest (getFirst)
         * and latest (getLast) visit easily.
         */
        LinkedList<MedicalRecord> visitHistory = new LinkedList<>();
        for (MedicalRecord r : records) visitHistory.addLast(r);

        System.out.println("\n--- Medical History of " + p.getName() + " (ID " + patientId + ") ---");
        if (visitHistory.isEmpty()) {
            System.out.println("No medical records found for this patient.");
            return;
        }
        for (MedicalRecord r : visitHistory) System.out.println(r);
        System.out.println("Total visits: " + visitHistory.size());
        System.out.println("First visit : " + visitHistory.getFirst().getVisitDate());
        System.out.println("Latest visit: " + visitHistory.getLast().getVisitDate());
        ActivityService.log("Viewed medical history of patient ID " + patientId);
    }
}
