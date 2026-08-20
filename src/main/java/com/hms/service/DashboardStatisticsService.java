package com.hms.service;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.hms.repository.AppointmentRepo;
import com.hms.repository.DoctorRepo;
import com.hms.repository.PatientBillRepo;
import com.hms.repository.PatientRepo;
import com.hms.repository.PrescriptionRepo;

@Service
public class DashboardStatisticsService {

	private final PatientRepo patientRepo;
	private final DoctorRepo doctorRepo;
	private final AppointmentRepo appointmentRepo;
	private final PatientBillRepo patientBillRepo;
	private final PrescriptionRepo prescriptionRepo;

	public DashboardStatisticsService(PatientRepo patientRepo, DoctorRepo doctorRepo,
			AppointmentRepo appointmentRepo, PatientBillRepo patientBillRepo,
			PrescriptionRepo prescriptionRepo) {
		this.patientRepo = patientRepo;
		this.doctorRepo = doctorRepo;
		this.appointmentRepo = appointmentRepo;
		this.patientBillRepo = patientBillRepo;
		this.prescriptionRepo = prescriptionRepo;
	}

	public Map<String, Long> getStatistics() {
		return Map.of(
				"totalPatients", patientRepo.count(),
				"totalDoctors", doctorRepo.count(),
				"totalAppointments", appointmentRepo.count(),
				"totalBills", patientBillRepo.count(),
				"totalPrescriptions", prescriptionRepo.count());
	}
}
