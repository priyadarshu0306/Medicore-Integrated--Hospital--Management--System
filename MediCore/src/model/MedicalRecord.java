package model;

/** Entity class for `medical_records`. */
public class MedicalRecord {
    private int recordId;
    private int patientId;
    private int doctorId;
    private String diagnosis;
    private String notes;
    private String visitDate;
    private String doctorName;

    public MedicalRecord() { }

    public int getRecordId() { return recordId; }
    public void setRecordId(int v) { this.recordId = v; }
    public int getPatientId() { return patientId; }
    public void setPatientId(int v) { this.patientId = v; }
    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int v) { this.doctorId = v; }
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String v) { this.diagnosis = v; }
    public String getNotes() { return notes; }
    public void setNotes(String v) { this.notes = v; }
    public String getVisitDate() { return visitDate; }
    public void setVisitDate(String v) { this.visitDate = v; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String v) { this.doctorName = v; }

    @Override
    public String toString() {
        return String.format("Record#%-3d | %s | Dr: %s | Diagnosis: %s | Notes: %s",
                recordId, visitDate, doctorName, diagnosis, notes == null || notes.isEmpty() ? "-" : notes);
    }
}
