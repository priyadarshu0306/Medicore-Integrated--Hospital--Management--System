package model;

/** Entity class for `prescriptions`. */
public class Prescription {
    private int prescriptionId;
    private int recordId;
    private String medicineName;
    private String dosage;
    private String duration;

    public Prescription() { }

    public int getPrescriptionId() { return prescriptionId; }
    public void setPrescriptionId(int v) { this.prescriptionId = v; }
    public int getRecordId() { return recordId; }
    public void setRecordId(int v) { this.recordId = v; }
    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String v) { this.medicineName = v; }
    public String getDosage() { return dosage; }
    public void setDosage(String v) { this.dosage = v; }
    public String getDuration() { return duration; }
    public void setDuration(String v) { this.duration = v; }

    @Override
    public String toString() {
        return String.format("Rx#%-3d | Record#%-3d | %-18s | Dosage: %-12s | Duration: %s",
                prescriptionId, recordId, medicineName, dosage, duration);
    }
}
