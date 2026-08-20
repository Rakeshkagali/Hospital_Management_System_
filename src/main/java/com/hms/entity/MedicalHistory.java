package com.hms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "MEDICAL_HISTORY")
public class MedicalHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int historyId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    @NotNull(message = "Patient is required")
    private Patient patient;

    @NotBlank(message = "Disease or diagnosis is required")
    private String disease;
    private String allergies;
    private String medications;
    private String bloodGroup;

    @Column(length = 500)
    private String remarks;

    public MedicalHistory() { }
    public MedicalHistory(int historyId, Patient patient, String disease, String allergies, String medications,
            String bloodGroup, String remarks) {
        this.historyId = historyId;
        this.patient = patient;
        this.disease = disease;
        this.allergies = allergies;
        this.medications = medications;
        this.bloodGroup = bloodGroup;
        this.remarks = remarks;
    }
    public int getHistoryId() { return historyId; }
    public void setHistoryId(int historyId) { this.historyId = historyId; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    public String getDisease() { return disease; }
    public void setDisease(String disease) { this.disease = disease; }
    public String getAllergies() { return allergies; }
    public void setAllergies(String allergies) { this.allergies = allergies; }
    public String getMedications() { return medications; }
    public void setMedications(String medications) { this.medications = medications; }
    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
