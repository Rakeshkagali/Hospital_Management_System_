package com.hms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "PATIENT_BILL")
public class PatientBill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int billId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "prescription_id", nullable = false)
    @NotNull(message = "Prescription is required")
    private Prescription prescription;

    @DecimalMin(value = "0.0", message = "Medicine cost cannot be negative")
    private double medicineCost;
    @DecimalMin(value = "0.0", message = "Room charge cannot be negative")
    private double roomCharge;
    @DecimalMin(value = "0.0", message = "Service charge cannot be negative")
    private double serviceCharge;
    @DecimalMin(value = "0.0", message = "Test charge cannot be negative")
    private double testCharge;
    private double totalCost;

    @Enumerated(EnumType.STRING)
    @Column
    private BillStatus status = BillStatus.PENDING;

    public PatientBill() { }
    public PatientBill(int billId, Prescription prescription, double medicineCost, double roomCharge,
            double serviceCharge, double testCharge, double totalCost, BillStatus status) {
        this.billId = billId;
        this.prescription = prescription;
        this.medicineCost = medicineCost;
        this.roomCharge = roomCharge;
        this.serviceCharge = serviceCharge;
        this.testCharge = testCharge;
        this.totalCost = totalCost;
        this.status = status;
    }
    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }
    public Prescription getPrescription() { return prescription; }
    public void setPrescription(Prescription prescription) { this.prescription = prescription; }
    public double getMedicineCost() { return medicineCost; }
    public void setMedicineCost(double medicineCost) { this.medicineCost = medicineCost; }
    public double getRoomCharge() { return roomCharge; }
    public void setRoomCharge(double roomCharge) { this.roomCharge = roomCharge; }
    public double getServiceCharge() { return serviceCharge; }
    public void setServiceCharge(double serviceCharge) { this.serviceCharge = serviceCharge; }
    public double getTestCharge() { return testCharge; }
    public void setTestCharge(double testCharge) { this.testCharge = testCharge; }
    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }
    public BillStatus getStatus() { return status; }
    public void setStatus(BillStatus status) { this.status = status; }

    @PostLoad
    @PrePersist
    void applyStatusDefault() {
        if (status == null) status = BillStatus.PENDING;
    }

    @Override public String toString() {
        return "PatientBill [billId=" + billId + ", medicineCost=" + medicineCost + ", roomCharge=" + roomCharge
                + ", serviceCharge=" + serviceCharge + ", testCharge=" + testCharge + ", totalCost=" + totalCost
                + ", status=" + status + "]";
    }
}
