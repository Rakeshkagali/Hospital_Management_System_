package com.hms.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hms.entity.Prescription;
import com.hms.entity.PrescriptionStatus;
import com.hms.exception.BusinessException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.PrescriptionRepo;
import com.hms.repository.MedicineRepo;
import com.hms.entity.Medicine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@Transactional(readOnly = true)
public class PrescriptionService {
	private static final Logger log = LoggerFactory.getLogger(PrescriptionService.class);
	private final PrescriptionRepo prescriptionRepo;
	private final MedicineRepo medicineRepo;

	public PrescriptionService(PrescriptionRepo prescriptionRepo, MedicineRepo medicineRepo) {
		this.prescriptionRepo = prescriptionRepo;
		this.medicineRepo = medicineRepo;
	}

	@Transactional
	public Prescription addPrescription(Prescription prescription) {
		prescription.setPid(0);
		prescription.setStatus(PrescriptionStatus.ISSUED);
		return prescriptionRepo.save(prescription);
	}

	public List<Prescription> getAllPrescriptions() {
		return prescriptionRepo.findAll();
	}

	public List<Prescription> getIssuedPrescriptions() {
		return prescriptionRepo.findByStatus(PrescriptionStatus.ISSUED);
	}

	public List<Prescription> getPrescriptionsForPatient(int patientId) {
		return prescriptionRepo.findByPatientPatientId(patientId);
	}

	public List<Prescription> getLatestPrescriptions(int count) {
		return prescriptionRepo.findTop5ByOrderByPidDesc();
	}

	public Prescription getPrescriptionById(int id) {
		return prescriptionRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Prescription", id));
	}

	@Transactional
	public Prescription updatePrescription(Prescription submitted) {
		Prescription current = getPrescriptionById(submitted.getPid());
		if (current.getStatus() == PrescriptionStatus.DISPENSED) {
			throw new BusinessException("A dispensed prescription cannot be edited");
		}
		current.setPatient(submitted.getPatient());
		current.setDoctor(submitted.getDoctor());
		current.setTablet(submitted.getTablet());
		current.setQuantity(submitted.getQuantity());
		current.setPrescriptionDetail(submitted.getPrescriptionDetail());
		return prescriptionRepo.save(current);
	}

	@Transactional
	public Prescription dispense(int id) {
		Prescription prescription = getPrescriptionById(id);
		if (prescription.getStatus() != PrescriptionStatus.ISSUED) {
			throw new BusinessException("Only issued prescriptions can be dispensed");
		}
		Medicine medicine = medicineRepo.findByNameIgnoreCase(prescription.getTablet()).orElseThrow(
				() -> new BusinessException("Add " + prescription.getTablet() + " to inventory before dispensing"));
		if (medicine.getStockQuantity() < prescription.getQuantity()) {
			throw new BusinessException("Insufficient stock for " + medicine.getName());
		}
		medicine.setStockQuantity(medicine.getStockQuantity() - prescription.getQuantity());
		medicineRepo.save(medicine);
		prescription.setStatus(PrescriptionStatus.DISPENSED);
		log.info("Prescription {} dispensed", id);
		return prescriptionRepo.save(prescription);
	}

	@Transactional
	public void deletePrescription(int id) {
		prescriptionRepo.delete(getPrescriptionById(id));
	}
}
