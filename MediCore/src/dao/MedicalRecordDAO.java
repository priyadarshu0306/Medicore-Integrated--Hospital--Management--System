package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.MedicalRecord;
import util.DBConnection;

/** All JDBC code for the `medical_records` table. */
public class MedicalRecordDAO {

    public int addRecord(MedicalRecord r) throws SQLException {
        String sql = "INSERT INTO medical_records (patient_id, doctor_id, diagnosis, notes, visit_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getPatientId());
            ps.setInt(2, r.getDoctorId());
            ps.setString(3, r.getDiagnosis());
            ps.setString(4, r.getNotes());
            ps.setString(5, r.getVisitDate());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    /** Medical history of one patient (oldest visit first). */
    public List<MedicalRecord> getByPatient(int patientId) throws SQLException {
        List<MedicalRecord> list = new ArrayList<>();
        String sql = "SELECT m.*, d.name AS doctor_name FROM medical_records m " +
                     "JOIN doctors d ON m.doctor_id = d.doctor_id WHERE m.patient_id = ? ORDER BY m.visit_date, m.record_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MedicalRecord r = new MedicalRecord();
                    r.setRecordId(rs.getInt("record_id"));
                    r.setPatientId(rs.getInt("patient_id"));
                    r.setDoctorId(rs.getInt("doctor_id"));
                    r.setDiagnosis(rs.getString("diagnosis"));
                    r.setNotes(rs.getString("notes"));
                    r.setVisitDate(rs.getString("visit_date"));
                    r.setDoctorName(rs.getString("doctor_name"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    /** Returns the patient_id that owns a record, or -1 if the record does not exist. */
    public int getPatientIdOfRecord(int recordId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT patient_id FROM medical_records WHERE record_id = ?")) {
            ps.setInt(1, recordId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }
}
