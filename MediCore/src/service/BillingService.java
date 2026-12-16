package service;

import dao.AppointmentDAO;
import dao.BillDAO;
import dao.DoctorDAO;
import dao.PatientDAO;
import java.sql.SQLException;
import java.util.List;
import model.Appointment;
import model.Bill;
import model.Doctor;
import util.InputUtil;

/** Billing Management menu + logic. */
public class BillingService {

    private final BillDAO dao = new BillDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final PatientDAO patientDAO = new PatientDAO();

    public void menu() {
        while (true) {
            System.out.println("\n===== BILLING MANAGEMENT =====");
            System.out.println("1. Generate Bill");
            System.out.println("2. View All Billing History");
            System.out.println("3. View Billing History of a Patient");
            System.out.println("4. Back");
            int choice = InputUtil.readIntInRange("Enter choice: ", 1, 4);
            try {
                switch (choice) {
                    case 1: generate(); break;
                    case 2: viewAll(); break;
                    case 3: viewByPatient(); break;
                    default: return;
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private void generate() throws SQLException {
        int appId = InputUtil.readInt("Appointment ID to bill: ");
        Appointment a = appointmentDAO.getById(appId);
        if (a == null) {
            System.out.println("No appointment found with ID " + appId);
            return;
        }
        if (a.getStatus().equals("CANCELLED")) {
            System.out.println("Cannot bill a cancelled appointment.");
            return;
        }
        if (dao.billExistsForAppointment(appId)) {
            System.out.println("A bill has already been generated for this appointment.");
            return;
        }
        // Consultation charge comes from the doctor's fee stored in the database
        Doctor d = doctorDAO.getDoctorById(a.getDoctorId());
        double consultation = d.getConsultationFee();
        System.out.println("Patient: " + a.getPatientName() + " | Doctor: " + d.getName());
        System.out.printf("Consultation charge: %.2f%n", consultation);
        double other = InputUtil.readDouble("Other charges (medicines/tests, 0 if none): ", 0);
        double total = consultation + other;
        System.out.printf("TOTAL AMOUNT: %.2f%n", total);

        System.out.println("Payment method: 1. CASH  2. CARD  3. UPI");
        int m = InputUtil.readIntInRange("Choose: ", 1, 3);
        String method = (m == 1) ? "CASH" : (m == 2) ? "CARD" : "UPI";
        String status = InputUtil.confirm("Has the payment been received?") ? "PAID" : "PENDING";

        Bill b = new Bill();
        b.setPatientId(a.getPatientId());
        b.setAppointmentId(appId);
        b.setConsultationCharge(consultation);
        b.setOtherCharges(other);
        b.setTotalAmount(total);
        b.setPaymentMethod(method);
        b.setPaymentStatus(status);
        int id = dao.addBill(b);
        System.out.println("Bill generated. Bill ID = " + id + " | Status: " + status);
        ActivityService.log("Generated bill #" + id + " for " + a.getPatientName());
    }

    private void print(List<Bill> list) {
        if (list.isEmpty()) {
            System.out.println("No bills found.");
            return;
        }
        double sum = 0;
        for (Bill b : list) {
            System.out.println(b);
            sum += b.getTotalAmount();
        }
        System.out.printf("Total billed: %.2f%n", sum);
    }

    private void viewAll() throws SQLException {
        print(dao.getAllBills());
        ActivityService.log("Viewed all billing history");
    }

    private void viewByPatient() throws SQLException {
        int id = InputUtil.readInt("Patient ID: ");
        if (patientDAO.getPatientById(id) == null) {
            System.out.println("No patient found with ID " + id);
            return;
        }
        print(dao.getByPatient(id));
        ActivityService.log("Viewed billing history of patient ID " + id);
    }
}
