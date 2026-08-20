package com.hms.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "DOCTOR")
public class Doctor {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer doctorId;

	@NotBlank(message = "Doctor name is required")
	private String doctorName;

	@NotBlank(message = "Specialization is required")
	private String dSpacialist;

	@DecimalMin(value = "0.0", message = "Consultation charge cannot be negative")
	private double consultCharge;

	@DecimalMin(value = "0.0", message = "Salary cannot be negative")
	private double salary;

	public Doctor() {
	}

	public Doctor(int doctorId, String doctorName, String dSpacialist, double consultCharge, double salary) {
		this.doctorId = doctorId;
		this.doctorName = doctorName;
		this.dSpacialist = dSpacialist;
		this.consultCharge = consultCharge;
		this.salary = salary;
	}

	public Integer getDoctorId() {
		return doctorId;
	}

	public void setDoctorId(Integer doctorId) {
		this.doctorId = doctorId;
	}

	public String getDoctorName() {
		return doctorName;
	}

	public void setDoctorName(String doctorName) {
		this.doctorName = doctorName;
	}

	public String getdSpacialist() {
		return dSpacialist;
	}

	public void setdSpacialist(String dSpacialist) {
		this.dSpacialist = dSpacialist;
	}

	public double getConsultCharge() {
		return consultCharge;
	}

	public void setConsultCharge(double consultCharge) {
		this.consultCharge = consultCharge;
	}

	public double getSalary() {
		return salary;
	}

	public void setSalary(double salary) {
		this.salary = salary;
	}

	@Override
	public String toString() {
		return "Doctor [doctorId=" + doctorId + ", doctorName=" + doctorName + ", dSpacialist=" + dSpacialist
				+ ", consultCharge=" + consultCharge + ", salary=" + salary + "]";
	}

}
