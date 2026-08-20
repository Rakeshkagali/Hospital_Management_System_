package com.hms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;

@Entity
@Table(name = "PRESCRIPTION")
public class Prescription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int pid;

    @ManyToOne(optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    @NotNull(message = "Patient is required")
    private Patient patient;

    @ManyToOne(optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    @NotNull(message = "Doctor is required")
    private Doctor doctor;

    @NotBlank(message = "Medicine is required")
    private String tablet;

    @Min(value = 1, message = "Medicine quantity must be at least one")
    private Integer quantity = 1;

    @NotBlank(message = "Diagnosis and dosage details are required")
    @Column(length = 1000)
    private String prescriptionDetail;

    @Enumerated(EnumType.STRING)
    @Column
    private PrescriptionStatus status = PrescriptionStatus.ISSUED;

    public Prescription() { }
    public Prescription(int pid, Patient patient, Doctor doctor, String tablet, Integer quantity,
            String prescriptionDetail, PrescriptionStatus status) {
        this.pid = pid;
        this.patient = patient;
        this.doctor = doctor;
        this.tablet = tablet;
        this.quantity = quantity;
        this.prescriptionDetail = prescriptionDetail;
        this.status = status;
    }
    public int getPid() { return pid; }
    public void setPid(int pid) { this.pid = pid; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }
    public String getTablet() { return tablet; }
    public void setTablet(String tablet) { this.tablet = tablet; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getPrescriptionDetail() { return prescriptionDetail; }
    public void setPrescriptionDetail(String prescriptionDetail) { this.prescriptionDetail = prescriptionDetail; }
    public PrescriptionStatus getStatus() { return status; }
    public void setStatus(PrescriptionStatus status) { this.status = status; }

    @PostLoad
    @PrePersist
    void applyStatusDefault() {
        if (status == null) status = PrescriptionStatus.ISSUED;
        if (quantity == null || quantity < 1) quantity = 1;
    }

    @Override public String toString() {
        return "Prescription [pid=" + pid + ", tablet=" + tablet + ", quantity=" + quantity
                + ", prescriptionDetail=" + prescriptionDetail + ", status=" + status + "]";
    }
}
