package model;

/** Entity class for `appointments`. patientName/doctorName are filled by JOIN queries for display. */
public class Appointment {
    private int appointmentId;
    private int patientId;
    private int doctorId;
    private String appointmentDate;
    private String timeSlot;
    private String status;
    private String patientName;
    private String doctorName;

    public Appointment() { }

    public int getAppointmentId() { return appointmentId; }
    public void setAppointmentId(int v) { this.appointmentId = v; }
    public int getPatientId() { return patientId; }
    public void setPatientId(int v) { this.patientId = v; }
    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int v) { this.doctorId = v; }
    public String getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(String v) { this.appointmentDate = v; }
    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String v) { this.timeSlot = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String v) { this.patientName = v; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String v) { this.doctorName = v; }

    @Override
    public String toString() {
        return String.format("Appt#%-3d | %s (ID %d) | %s (ID %d) | %s | %s | %s",
                appointmentId, patientName, patientId, doctorName, doctorId, appointmentDate, timeSlot, status);
    }
}
