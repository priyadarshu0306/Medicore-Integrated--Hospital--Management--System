package service;

import dao.MedicalRecordDAO;
import dao.PatientDAO;
import dao.PrescriptionDAO;
import java.sql.SQLException;
import java.util.List;
import model.Prescription;
import util.InputUtil;

/** Prescription Management menu + logic. */
public class PrescriptionService {

    private final PrescriptionDAO dao = new PrescriptionDAO();
    private final MedicalRecordDAO recordDAO = new MedicalRecordDAO();
    private final PatientDAO patientDAO = new PatientDAO();

    public void menu() {
        while (true) {
            System.out.println("\n===== PRESCRIPTION MANAGEMENT =====");
            System.out.println("1. Add Prescription (medicine, dosage, duration)");
            System.out.println("2. View Prescriptions by Medical Record ID");
            System.out.println("3. View Prescriptions by Patient ID");
            System.out.println("4. Back");
            int choice = InputUtil.readIntInRange("Enter choice: ", 1, 4);
            try {
                switch (choice) {
                    case 1: add(); break;
                    case 2: viewByRecord(); break;
                    case 3: viewByPatient(); break;
                    default: return;
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private void add() throws SQLException {
        int recordId = InputUtil.readInt("Medical Record ID: ");
        if (recordDAO.getPatientIdOfRecord(recordId) == -1) {
            System.out.println("No medical record found with ID " + recordId + ". Add a diagnosis first.");
            return;
        }
        Prescription p = new Prescription();
        p.setRecordId(recordId);
        p.setMedicineName(InputUtil.readString("Medicine name: "));
        p.setDosage(InputUtil.readString("Dosage (e.g. 1 tablet twice a day): "));
        p.setDuration(InputUtil.readString("Duration (e.g. 5 days): "));
        int id = dao.addPrescription(p);
        System.out.println("Prescription added. Prescription ID = " + id);
        ActivityService.log("Added prescription #" + id + " to record #" + recordId);
    }

    private void print(List<Prescription> list) {
        if (list.isEmpty()) System.out.println("No prescriptions found.");
        else for (Prescription p : list) System.out.println(p);
    }

    private void viewByRecord() throws SQLException {
        int recordId = InputUtil.readInt("Medical Record ID: ");
        print(dao.getByRecord(recordId));
        ActivityService.log("Viewed prescriptions of record #" + recordId);
    }

    private void viewByPatient() throws SQLException {
        int patientId = InputUtil.readInt("Patient ID: ");
        if (patientDAO.getPatientById(patientId) == null) {
            System.out.println("No patient found with ID " + patientId);
            return;
        }
        print(dao.getByPatient(patientId));
        ActivityService.log("Viewed prescriptions of patient ID " + patientId);
    }
}
