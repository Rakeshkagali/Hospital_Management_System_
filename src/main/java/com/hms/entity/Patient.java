package com.hms.entity;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "PATIENT")
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer patientId;

    @NotNull(message = "Admission date is required")
    private Date admissionDate;

    @NotBlank(message = "Patient name is required")
    private String patientName;

    @Min(value = 0, message = "Age cannot be negative")
    @Max(value = 120, message = "Age must be realistic")
    private int age;

    @NotBlank(message = "Gender is required")
    private String gender;

    @Min(value = 0, message = "Patient amount cannot be negative")
    private double consultationFee;

    @Column(unique = true)
    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;

    public Patient() {
    }

    public Patient(Integer patientId, Date admissionDate, String patientName, int age, String gender, String email,
                   double consultationFee) {
        this.patientId = patientId;
        this.admissionDate = admissionDate;
        this.patientName = patientName;
        this.age = age;
        this.gender = gender;
        this.email = email;
        this.consultationFee = consultationFee;
    }

    public Integer getPatientId() {
        return patientId;
    }

    public void setPatientId(Integer patientId) {
        this.patientId = patientId;
    }

    public Date getAdmissionDate() {
        return admissionDate;
    }

    public void setAdmissionDate(Date admissionDate) {
        this.admissionDate = admissionDate;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return "Patient [patientId=" + patientId + ", admissionDate=" + admissionDate + ", patientName=" + patientName
                + ", age=" + age + ", gender=" + gender + ",email=" + email + ", consultationFee=" + consultationFee + "]";
    }
}
