package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Prescription;
import util.DBConnection;

/** All JDBC code for the `prescriptions` table. */
public class PrescriptionDAO {

    public int addPrescription(Prescription p) throws SQLException {
        String sql = "INSERT INTO prescriptions (record_id, medicine_name, dosage, duration) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getRecordId());
            ps.setString(2, p.getMedicineName());
            ps.setString(3, p.getDosage());
            ps.setString(4, p.getDuration());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    private Prescription map(ResultSet rs) throws SQLException {
        Prescription p = new Prescription();
        p.setPrescriptionId(rs.getInt("prescription_id"));
        p.setRecordId(rs.getInt("record_id"));
        p.setMedicineName(rs.getString("medicine_name"));
        p.setDosage(rs.getString("dosage"));
        p.setDuration(rs.getString("duration"));
        return p;
    }

    public List<Prescription> getByRecord(int recordId) throws SQLException {
        List<Prescription> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM prescriptions WHERE record_id = ?")) {
            ps.setInt(1, recordId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** All prescriptions of a patient (joined through medical_records). */
    public List<Prescription> getByPatient(int patientId) throws SQLException {
        List<Prescription> list = new ArrayList<>();
        String sql = "SELECT pr.* FROM prescriptions pr JOIN medical_records m ON pr.record_id = m.record_id " +
                     "WHERE m.patient_id = ? ORDER BY pr.prescription_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }
}
