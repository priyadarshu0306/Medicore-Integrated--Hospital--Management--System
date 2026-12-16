package service;

import dao.AppointmentDAO;
import dao.DoctorDAO;
import dao.PatientDAO;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import model.Appointment;
import model.Doctor;
import model.Patient;
import util.InputUtil;

/** Appointment Management menu + logic. */
public class AppointmentService {

    private final AppointmentDAO dao = new AppointmentDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();

    // Fixed time slots so the admin just picks a number
    private static final String[] SLOTS = {
        "09:00-09:30", "09:30-10:00", "10:00-10:30", "10:30-11:00",
        "11:00-11:30", "14:00-14:30", "14:30-15:00", "15:00-15:30"
    };

    public void menu() {
        while (true) {
            System.out.println("\n===== APPOINTMENT MANAGEMENT =====");
            System.out.println("1. Book Appointment");
            System.out.println("2. View All Appointments");
            System.out.println("3. Search Appointments (by Patient ID / Doctor ID / Appointment ID)");
            System.out.println("4. Cancel Appointment");
            System.out.println("5. Back");
            int choice = InputUtil.readIntInRange("Enter choice: ", 1, 5);
            try {
                switch (choice) {
                    case 1: book(); break;
                    case 2: viewAll(); break;
                    case 3: search(); break;
                    case 4: cancel(); break;
                    default: return;
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private void book() throws SQLException {
        int patientId = InputUtil.readInt("Patient ID: ");
        Patient p = patientDAO.getPatientById(patientId);
        if (p == null) {
            System.out.println("No patient found with ID " + patientId);
            return;
        }
        int doctorId = InputUtil.readInt("Doctor ID: ");
        Doctor d = doctorDAO.getDoctorById(doctorId);
        if (d == null) {
            System.out.println("No doctor found with ID " + doctorId);
            return;
        }
        LocalDate date = InputUtil.readDate("Appointment date (yyyy-MM-dd): ");
        if (date.isBefore(LocalDate.now())) {
            System.out.println("Appointment date cannot be in the past.");
            return;
        }
        System.out.println("Available time slots:");
        for (int i = 0; i < SLOTS.length; i++) System.out.println("  " + (i + 1) + ". " + SLOTS[i]);
        String slot = SLOTS[InputUtil.readIntInRange("Choose slot: ", 1, SLOTS.length) - 1];

        // Duplicate prevention: same doctor + same date + same slot is not allowed
        if (dao.isSlotTaken(doctorId, date.toString(), slot)) {
            System.out.println("This slot is already booked for " + d.getName() + ". Please choose another slot.");
            return;
        }
        int id = dao.bookAppointment(patientId, doctorId, date.toString(), slot);
        System.out.println("Appointment booked. Appointment ID = " + id);
        ActivityService.log("Booked appointment #" + id + " for " + p.getName() + " with " + d.getName());
    }

    private void viewAll() throws SQLException {
        List<Appointment> list = dao.getAllAppointments();
        if (list.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        System.out.println("\n--- All Appointments ---");
        for (Appointment a : list) System.out.println(a);
        ActivityService.log("Viewed all appointments");
    }

    private void search() throws SQLException {
        System.out.println("1. By Patient ID   2. By Doctor ID   3. By Appointment ID");
        int type = InputUtil.readIntInRange("Search by: ", 1, 3);
        int id = InputUtil.readInt("Enter ID: ");
        if (type == 3) {
            Appointment a = dao.getById(id);
            System.out.println(a == null ? "No appointment found." : a.toString());
        } else {
            List<Appointment> list = (type == 1) ? dao.getByPatient(id) : dao.getByDoctor(id);
            if (list.isEmpty()) System.out.println("No appointments found.");
            else for (Appointment a : list) System.out.println(a);
        }
        ActivityService.log("Searched appointments");
    }

    private void cancel() throws SQLException {
        int id = InputUtil.readInt("Appointment ID to cancel: ");
        Appointment a = dao.getById(id);
        if (a == null) {
            System.out.println("No appointment found with ID " + id);
            return;
        }
        System.out.println(a);
        if (!InputUtil.confirm("Cancel this appointment?")) {
            System.out.println("Cancel aborted.");
            return;
        }
        if (dao.cancelAppointment(id)) {
            System.out.println("Appointment cancelled.");
            ActivityService.log("Cancelled appointment #" + id);
        } else {
            System.out.println("Appointment was already cancelled.");
        }
    }
}
