package com.hms.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.hms.entity.Patient;
import com.hms.repository.PatientRepo;
import java.util.List;

@Service
public class PatientService {

	@Autowired
	private PatientRepo patientRepository;

	public void addPatient(Patient patient) {
		patientRepository.save(patient);
	}

	public List<Patient> getAllPatients() {
		return patientRepository.findAll();
	}

	public List<Patient> getLatestPatients(int count) {

		return patientRepository.findTop5ByOrderByAdmissionDateDesc();
	}


	public Patient getPatientById(int patientId) {
		return patientRepository.findById(patientId).orElse(null);
	}

	public void updatePatient(Patient patient) {
		patientRepository.save(patient);
	}
	public void deletePatient(int id) {
	    patientRepository.deleteById(id);
	}
	
	public Patient findByPatientName(String patientName) {
	    return patientRepository.findByPatientName(patientName);
	}
	public Patient findByUserName(String patientName) {
	    return patientRepository.findByPatientName(patientName);
	}
	
	public Patient findByEmail(String email) {
	    return patientRepository.findByEmailIgnoreCase(email)
	            .orElse(null);
	}

}
