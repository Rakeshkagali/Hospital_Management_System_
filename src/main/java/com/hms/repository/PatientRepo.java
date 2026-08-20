package com.hms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hms.entity.Patient;

@Repository
public interface PatientRepo extends JpaRepository<Patient, Integer> {

    List<Patient> findAll();

    List<Patient> findTop5ByOrderByAdmissionDateDesc();
    
    Patient findByPatientName(String patientName);
    
    Optional<Patient> findByEmailIgnoreCase(String email);
    
    

}
