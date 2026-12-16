package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Bill;
import util.DBConnection;

/** All JDBC code for the `bills` table. */
public class BillDAO {

    public int addBill(Bill b) throws SQLException {
        String sql = "INSERT INTO bills (patient_id, appointment_id, consultation_charge, other_charges, " +
                     "total_amount, payment_method, payment_status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, b.getPatientId());
            ps.setInt(2, b.getAppointmentId());
            ps.setDouble(3, b.getConsultationCharge());
            ps.setDouble(4, b.getOtherCharges());
            ps.setDouble(5, b.getTotalAmount());
            ps.setString(6, b.getPaymentMethod());
            ps.setString(7, b.getPaymentStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    private static final String SELECT =
        "SELECT b.*, p.name AS patient_name FROM bills b JOIN patients p ON b.patient_id = p.patient_id ";

    private Bill map(ResultSet rs) throws SQLException {
        Bill b = new Bill();
        b.setBillId(rs.getInt("bill_id"));
        b.setPatientId(rs.getInt("patient_id"));
        b.setAppointmentId(rs.getInt("appointment_id"));
        b.setConsultationCharge(rs.getDouble("consultation_charge"));
        b.setOtherCharges(rs.getDouble("other_charges"));
        b.setTotalAmount(rs.getDouble("total_amount"));
        b.setPaymentMethod(rs.getString("payment_method"));
        b.setPaymentStatus(rs.getString("payment_status"));
        String bd = rs.getString("bill_date");
        b.setBillDate(bd == null ? "" : (bd.length() > 19 ? bd.substring(0, 19) : bd));
        b.setPatientName(rs.getString("patient_name"));
        return b;
    }

    public List<Bill> getAllBills() throws SQLException {
        List<Bill> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "ORDER BY b.bill_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Bill> getByPatient(int patientId) throws SQLException {
        List<Bill> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE b.patient_id = ? ORDER BY b.bill_id")) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** True if a bill already exists for this appointment (prevents double billing). */
    public boolean billExistsForAppointment(int appointmentId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM bills WHERE appointment_id = ?")) {
            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }
}
