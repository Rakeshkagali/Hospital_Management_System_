package com.hms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hms.entity.MedicalHistory;

@Repository
public interface MedicalHistoryRepo extends JpaRepository<MedicalHistory, Integer> {
	List<MedicalHistory> findByPatientPatientNameIgnoreCase(String patientName);
}
 
