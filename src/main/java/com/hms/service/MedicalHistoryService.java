package com.hms.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.hms.entity.MedicalHistory;
import com.hms.repository.MedicalHistoryRepo;

@Service
public class MedicalHistoryService {

	@Autowired
	private MedicalHistoryRepo medicalHistoryRepo;

	public void addMedicalHistory(MedicalHistory medicalHistory) {
		medicalHistoryRepo.save(medicalHistory);
	}

	public List<MedicalHistory> getAllMedicalHistory() {
		return medicalHistoryRepo.findAll();
	}

	public List<MedicalHistory> getMedicalHistoryForPatient(String patientName) {
		return medicalHistoryRepo.findByPatientPatientNameIgnoreCase(patientName);
	}

	public MedicalHistory getMedicalHistoryById(int id) {
		return medicalHistoryRepo.findById(id).orElse(null);
	}

	public void updateMedicalHistory(MedicalHistory medicalHistory) {
		medicalHistoryRepo.save(medicalHistory);
	}

	public void deleteMedicalHistory(int id) {
		medicalHistoryRepo.deleteById(id);
	}
}
