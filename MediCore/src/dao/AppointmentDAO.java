package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Appointment;
import util.DBConnection;

/** All JDBC code for the `appointments` table. */
public class AppointmentDAO {

    private static final String SELECT =
        "SELECT a.appointment_id, a.patient_id, a.doctor_id, a.appointment_date, a.time_slot, a.status, " +
        "p.name AS patient_name, d.name AS doctor_name " +
        "FROM appointments a JOIN patients p ON a.patient_id = p.patient_id " +
        "JOIN doctors d ON a.doctor_id = d.doctor_id ";

    private Appointment map(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setAppointmentId(rs.getInt("appointment_id"));
        a.setPatientId(rs.getInt("patient_id"));
        a.setDoctorId(rs.getInt("doctor_id"));
        a.setAppointmentDate(rs.getString("appointment_date"));
        a.setTimeSlot(rs.getString("time_slot"));
        a.setStatus(rs.getString("status"));
        a.setPatientName(rs.getString("patient_name"));
        a.setDoctorName(rs.getString("doctor_name"));
        return a;
    }

    /** True if this doctor already has a BOOKED appointment at the same date and time slot. */
    public boolean isSlotTaken(int doctorId, String date, String slot) throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND appointment_date = ? " +
                     "AND time_slot = ? AND status = 'BOOKED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setString(2, date);
            ps.setString(3, slot);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public int bookAppointment(int patientId, int doctorId, String date, String slot) throws SQLException {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, time_slot, status) " +
                     "VALUES (?, ?, ?, ?, 'BOOKED')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);
            ps.setString(3, date);
            ps.setString(4, slot);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public List<Appointment> getAllAppointments() throws SQLException {
        List<Appointment> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "ORDER BY a.appointment_date, a.time_slot");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Appointment> getByPatient(int patientId) throws SQLException {
        List<Appointment> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE a.patient_id = ? ORDER BY a.appointment_date")) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<Appointment> getByDoctor(int doctorId) throws SQLException {
        List<Appointment> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE a.doctor_id = ? ORDER BY a.appointment_date")) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Appointment getById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE a.appointment_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    /** Cancel = change status to CANCELLED (the record stays for history; the slot becomes free). */
    public boolean cancelAppointment(int id) throws SQLException {
        String sql = "UPDATE appointments SET status = 'CANCELLED' WHERE appointment_id = ? AND status = 'BOOKED'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
