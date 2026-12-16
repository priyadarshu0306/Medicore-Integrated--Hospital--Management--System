package main;

import dao.UserDAO;
import java.sql.SQLException;
import model.User;
import service.ActivityService;
import service.AppointmentService;
import service.BillingService;
import service.DoctorService;
import service.MedicalRecordService;
import service.PatientService;
import service.PrescriptionService;
import util.InputUtil;

/** Entry point of MediCore. Shows the login menu and the main admin menu. */
public class MediCoreApp {

    public static void main(String[] args) {
        System.out.println("=============================================");
        System.out.println("   MediCore - Integrated Hospital Management System");
        System.out.println("=============================================");
        while (true) {
            System.out.println("\n1. Admin Login");
            System.out.println("2. Exit");
            int choice = InputUtil.readIntInRange("Enter choice: ", 1, 2);
            if (choice == 2) {
                System.out.println("Thank you for using MediCore. Goodbye!");
                return;
            }
            User user = login();
            if (user != null) {
                mainMenu(user);
            }
        }
    }

    /** Allows 3 attempts, then returns to the first menu. */
    private static User login() {
        UserDAO userDAO = new UserDAO();
        for (int attempt = 1; attempt <= 3; attempt++) {
            String username = InputUtil.readString("Username: ");
            String password = InputUtil.readString("Password: ");
            try {
                User u = userDAO.login(username, password);
                if (u != null) {
                    System.out.println("\nLogin successful. Welcome, " + u.getUsername() + "!");
                    return u;
                }
                System.out.println("Invalid username or password. Attempt " + attempt + " of 3.");
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
                System.out.println("Check db.properties and make sure MySQL is running.");
                return null;
            }
        }
        System.out.println("Too many failed attempts.");
        return null;
    }

    private static void mainMenu(User user) {
        PatientService patientService = new PatientService();
        DoctorService doctorService = new DoctorService();
        AppointmentService appointmentService = new AppointmentService();
        MedicalRecordService recordService = new MedicalRecordService();
        PrescriptionService prescriptionService = new PrescriptionService();
        BillingService billingService = new BillingService();

        ActivityService.log("Admin '" + user.getUsername() + "' logged in");
        while (true) {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Patient Management");
            System.out.println("2. Doctor Management");
            System.out.println("3. Appointment Management");
            System.out.println("4. Medical Records");
            System.out.println("5. Prescription Management");
            System.out.println("6. Billing Management");
            System.out.println("7. Logout");
            System.out.println("8. View Recent Activities");
            int choice = InputUtil.readIntInRange("Enter choice: ", 1, 8);
            switch (choice) {
                case 1: patientService.menu(); break;
                case 2: doctorService.menu(); break;
                case 3: appointmentService.menu(); break;
                case 4: recordService.menu(); break;
                case 5: prescriptionService.menu(); break;
                case 6: billingService.menu(); break;
                case 8: ActivityService.showRecent(10); break;
                default:
                    ActivityService.clear();
                    System.out.println("Logged out successfully.");
                    return;
            }
        }
    }
}
