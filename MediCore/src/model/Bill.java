package model;

/** Entity class for `bills`. */
public class Bill {
    private int billId;
    private int patientId;
    private int appointmentId;
    private double consultationCharge;
    private double otherCharges;
    private double totalAmount;
    private String paymentMethod;
    private String paymentStatus;
    private String billDate;
    private String patientName;

    public Bill() { }

    public int getBillId() { return billId; }
    public void setBillId(int v) { this.billId = v; }
    public int getPatientId() { return patientId; }
    public void setPatientId(int v) { this.patientId = v; }
    public int getAppointmentId() { return appointmentId; }
    public void setAppointmentId(int v) { this.appointmentId = v; }
    public double getConsultationCharge() { return consultationCharge; }
    public void setConsultationCharge(double v) { this.consultationCharge = v; }
    public double getOtherCharges() { return otherCharges; }
    public void setOtherCharges(double v) { this.otherCharges = v; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double v) { this.totalAmount = v; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String v) { this.paymentMethod = v; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String v) { this.paymentStatus = v; }
    public String getBillDate() { return billDate; }
    public void setBillDate(String v) { this.billDate = v; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String v) { this.patientName = v; }

    @Override
    public String toString() {
        return String.format("Bill#%-3d | %s (ID %d) | Appt#%d | Consult: %.2f | Other: %.2f | TOTAL: %.2f | %s | %s | %s",
                billId, patientName, patientId, appointmentId, consultationCharge, otherCharges,
                totalAmount, paymentMethod, paymentStatus, billDate);
    }
}
