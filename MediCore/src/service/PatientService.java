package service;

import dao.PatientDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import model.Patient;
import util.InputUtil;

/** Patient Management menu + logic. Uses ArrayList, HashMap and Queue. */
public class PatientService {

    private final PatientDAO dao = new PatientDAO();

    /**
     * ARRAYLIST: an array that grows automatically. We load all patients from the
     * database into it so we can loop over them, sort them and print them.
     */
    private List<Patient> patientList = new ArrayList<>();

    /**
     * HASHMAP: stores key -> value pairs. Key = Patient ID, value = Patient object.
     * Searching by ID with map.get(id) is very fast (no need to loop over the whole list).
     */
    private Map<Integer, Patient> patientMap = new HashMap<>();

    /**
     * QUEUE (FIFO - First In, First Out): the patient who joins the waiting line first is
     * called first. LinkedList implements the Queue interface: offer() = join, poll() = call next.
     */
    private static final Queue<Patient> waitingQueue = new LinkedList<>();

    /** Reloads the ArrayList and the HashMap from the database so they match the table. */
    private void refreshData() throws SQLException {
        patientList = dao.getAllPatients();
        patientMap.clear();
        for (Patient p : patientList) {
            patientMap.put(p.getPatientId(), p);
        }
    }

    public void menu() {
        while (true) {
            System.out.println("\n===== PATIENT MANAGEMENT =====");
            System.out.println("1. Register New Patient");
            System.out.println("2. View All Patients");
            System.out.println("3. Search Patient by ID");
            System.out.println("4. Update Patient");
            System.out.println("5. Delete Patient");
            System.out.println("6. Add Patient to Waiting Queue");
            System.out.println("7. Call Next Patient from Queue");
            System.out.println("8. View Waiting Queue");
            System.out.println("9. Back");
            int choice = InputUtil.readIntInRange("Enter choice: ", 1, 9);
            try {
                switch (choice) {
                    case 1: register(); break;
                    case 2: viewAll(); break;
                    case 3: search(); break;
                    case 4: update(); break;
                    case 5: delete(); break;
                    case 6: addToQueue(); break;
                    case 7: callNext(); break;
                    case 8: viewQueue(); break;
                    default: return;
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private void register() throws SQLException {
        Patient p = new Patient();
        p.setName(InputUtil.readString("Name: "));
        p.setAge(InputUtil.readIntInRange("Age (0-120): ", 0, 120));
        p.setGender(InputUtil.readGender("Gender (Male/Female/Other): "));
        p.setPhone(InputUtil.readPhone("Phone (10 digits): "));
        p.setAddress(InputUtil.readOptional("Address: "));
        int id = dao.addPatient(p);
        System.out.println("Patient registered successfully. Generated Patient ID = " + id);
        ActivityService.log("Registered patient " + p.getName() + " (ID " + id + ")");
    }

    private void viewAll() throws SQLException {
        refreshData();
        if (patientList.isEmpty()) {
            System.out.println("No patients found.");
            return;
        }
        // Sort the ArrayList by name using a Comparator
        List<Patient> sorted = new ArrayList<>(patientList);
        sorted.sort(Comparator.comparing(Patient::getName, String.CASE_INSENSITIVE_ORDER));
        System.out.println("\n--- All Patients (sorted by name) --- Total: " + sorted.size());
        for (Patient p : sorted) System.out.println(p);
        ActivityService.log("Viewed all patients");
    }

    private void search() throws SQLException {
        refreshData();
        int id = InputUtil.readInt("Enter Patient ID: ");
        Patient p = patientMap.get(id);          // HashMap lookup by key
        if (p == null) System.out.println("No patient found with ID " + id);
        else System.out.println(p);
        ActivityService.log("Searched patient ID " + id);
    }

    private void update() throws SQLException {
        int id = InputUtil.readInt("Enter Patient ID to update: ");
        Patient p = dao.getPatientById(id);
        if (p == null) {
            System.out.println("No patient found with ID " + id);
            return;
        }
        System.out.println("Current: " + p);
        System.out.println("(Press Enter to keep the current value)");
        String name = InputUtil.readOptional("New name [" + p.getName() + "]: ");
        if (!name.isEmpty()) p.setName(name);
        String age = InputUtil.readOptional("New age [" + p.getAge() + "]: ");
        if (!age.isEmpty()) {
            try {
                int a = Integer.parseInt(age);
                if (a < 0 || a > 120) System.out.println("Invalid age, keeping old value.");
                else p.setAge(a);
            } catch (NumberFormatException e) {
                System.out.println("Invalid age, keeping old value.");
            }
        }
        String gender = InputUtil.readOptional("New gender [" + p.getGender() + "]: ");
        if (gender.equalsIgnoreCase("male") || gender.equalsIgnoreCase("female") || gender.equalsIgnoreCase("other")) {
            p.setGender(gender.substring(0, 1).toUpperCase() + gender.substring(1).toLowerCase());
        } else if (!gender.isEmpty()) {
            System.out.println("Invalid gender, keeping old value.");
        }
        String phone = InputUtil.readOptional("New phone [" + p.getPhone() + "]: ");
        if (phone.matches("\\d{10}")) p.setPhone(phone);
        else if (!phone.isEmpty()) System.out.println("Invalid phone, keeping old value.");
        String address = InputUtil.readOptional("New address [" + p.getAddress() + "]: ");
        if (!address.isEmpty()) p.setAddress(address);

        if (dao.updatePatient(p)) {
            System.out.println("Patient updated successfully.");
            ActivityService.log("Updated patient ID " + id);
        }
    }

    private void delete() throws SQLException {
        int id = InputUtil.readInt("Enter Patient ID to delete: ");
        Patient p = dao.getPatientById(id);
        if (p == null) {
            System.out.println("No patient found with ID " + id);
            return;
        }
        System.out.println(p);
        if (!InputUtil.confirm("Are you sure you want to delete this patient?")) {
            System.out.println("Delete cancelled.");
            return;
        }
        try {
            if (dao.deletePatient(id)) {
                System.out.println("Patient deleted.");
                waitingQueue.removeIf(w -> w.getPatientId() == id);
                ActivityService.log("Deleted patient ID " + id);
            }
        } catch (SQLException e) {
            // Foreign keys stop us from deleting a patient who has appointments, records or bills.
            if (e.getMessage() != null && e.getMessage().toLowerCase().contains("foreign key")) {
                System.out.println("Cannot delete: this patient has appointments, medical records or bills.");
            } else {
                throw e;
            }
        }
    }

    private void addToQueue() throws SQLException {
        int id = InputUtil.readInt("Enter Patient ID to add to the queue: ");
        Patient p = dao.getPatientById(id);
        if (p == null) {
            System.out.println("No patient found with ID " + id);
            return;
        }
        for (Patient w : waitingQueue) {
            if (w.getPatientId() == id) {
                System.out.println("Patient is already in the waiting queue.");
                return;
            }
        }
        waitingQueue.offer(p);                   // offer() adds at the END of the queue
        System.out.println(p.getName() + " added. Position in queue: " + waitingQueue.size());
        ActivityService.log("Added " + p.getName() + " to waiting queue");
    }

    private void callNext() {
        Patient next = waitingQueue.poll();      // poll() removes the FIRST patient (null if empty)
        if (next == null) {
            System.out.println("Waiting queue is empty.");
            return;
        }
        System.out.println("Now calling: " + next.getName() + " (ID " + next.getPatientId() + ")");
        System.out.println("Patients still waiting: " + waitingQueue.size());
        ActivityService.log("Called next patient from queue: " + next.getName());
    }

    private void viewQueue() {
        if (waitingQueue.isEmpty()) {
            System.out.println("Waiting queue is empty.");
            return;
        }
        System.out.println("\n--- Waiting Queue (first = next to be called) ---");
        int pos = 1;
        for (Patient p : waitingQueue) {
            System.out.println(pos++ + ". " + p.getName() + " (ID " + p.getPatientId() + ")");
        }
    }
}
