package service;

import dao.DoctorDAO;
import java.sql.SQLException;
import java.util.List;
import model.Doctor;
import util.InputUtil;

/** Doctor Management menu + logic. */
public class DoctorService {

    private final DoctorDAO dao = new DoctorDAO();

    public void menu() {
        while (true) {
            System.out.println("\n===== DOCTOR MANAGEMENT =====");
            System.out.println("1. Add Doctor");
            System.out.println("2. View All Doctors");
            System.out.println("3. Search Doctor (name / specialization)");
            System.out.println("4. Update Doctor");
            System.out.println("5. Delete Doctor");
            System.out.println("6. Back");
            int choice = InputUtil.readIntInRange("Enter choice: ", 1, 6);
            try {
                switch (choice) {
                    case 1: add(); break;
                    case 2: viewAll(); break;
                    case 3: search(); break;
                    case 4: update(); break;
                    case 5: delete(); break;
                    default: return;
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private void add() throws SQLException {
        Doctor d = new Doctor();
        d.setName(InputUtil.readString("Doctor name: "));
        d.setSpecialization(InputUtil.readString("Specialization: "));
        d.setPhone(InputUtil.readPhone("Phone (10 digits): "));
        d.setEmail(InputUtil.readOptional("Email: "));
        d.setConsultationFee(InputUtil.readDouble("Consultation fee: ", 0));
        int id = dao.addDoctor(d);
        System.out.println("Doctor added. Doctor ID = " + id);
        ActivityService.log("Added doctor " + d.getName() + " (ID " + id + ")");
    }

    private void viewAll() throws SQLException {
        List<Doctor> list = dao.getAllDoctors();
        if (list.isEmpty()) {
            System.out.println("No doctors found.");
            return;
        }
        System.out.println("\n--- All Doctors ---");
        for (Doctor d : list) System.out.println(d);
        ActivityService.log("Viewed all doctors");
    }

    private void search() throws SQLException {
        String key = InputUtil.readString("Enter name or specialization: ");
        List<Doctor> list = dao.searchDoctors(key);
        if (list.isEmpty()) System.out.println("No matching doctors.");
        else for (Doctor d : list) System.out.println(d);
        ActivityService.log("Searched doctor '" + key + "'");
    }

    private void update() throws SQLException {
        int id = InputUtil.readInt("Enter Doctor ID to update: ");
        Doctor d = dao.getDoctorById(id);
        if (d == null) {
            System.out.println("No doctor found with ID " + id);
            return;
        }
        System.out.println("Current: " + d);
        System.out.println("(Press Enter to keep the current value)");
        String s = InputUtil.readOptional("New name [" + d.getName() + "]: ");
        if (!s.isEmpty()) d.setName(s);
        s = InputUtil.readOptional("New specialization [" + d.getSpecialization() + "]: ");
        if (!s.isEmpty()) d.setSpecialization(s);
        s = InputUtil.readOptional("New phone [" + d.getPhone() + "]: ");
        if (s.matches("\\d{10}")) d.setPhone(s);
        else if (!s.isEmpty()) System.out.println("Invalid phone, keeping old value.");
        s = InputUtil.readOptional("New email [" + d.getEmail() + "]: ");
        if (!s.isEmpty()) d.setEmail(s);
        s = InputUtil.readOptional("New fee [" + d.getConsultationFee() + "]: ");
        if (!s.isEmpty()) {
            try {
                double fee = Double.parseDouble(s);
                if (fee >= 0) d.setConsultationFee(fee);
                else System.out.println("Invalid fee, keeping old value.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid fee, keeping old value.");
            }
        }
        if (dao.updateDoctor(d)) {
            System.out.println("Doctor updated successfully.");
            ActivityService.log("Updated doctor ID " + id);
        }
    }

    private void delete() throws SQLException {
        int id = InputUtil.readInt("Enter Doctor ID to delete: ");
        Doctor d = dao.getDoctorById(id);
        if (d == null) {
            System.out.println("No doctor found with ID " + id);
            return;
        }
        System.out.println(d);
        if (!InputUtil.confirm("Are you sure you want to delete this doctor?")) {
            System.out.println("Delete cancelled.");
            return;
        }
        try {
            if (dao.deleteDoctor(id)) {
                System.out.println("Doctor deleted.");
                ActivityService.log("Deleted doctor ID " + id);
            }
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().toLowerCase().contains("foreign key")) {
                System.out.println("Cannot delete: this doctor has appointments or medical records.");
            } else {
                throw e;
            }
        }
    }
}
