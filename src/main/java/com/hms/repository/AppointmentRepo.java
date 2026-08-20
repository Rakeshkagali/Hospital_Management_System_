package com.hms.repository;

import java.util.List;
import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hms.entity.Patient;
import com.hms.entity.Doctor;

import com.hms.entity.Appointment;
import com.hms.entity.AppointmentStatus;

@Repository
public interface AppointmentRepo extends JpaRepository<Appointment, Integer> {
	List<Appointment> findByPatient(Patient patient);

	List<Appointment> findByDoctorAndStatusIn(Doctor doctor, List<com.hms.entity.AppointmentStatus> statuses);

	boolean existsByDoctorAndAppointmentDateAndAppointmentTimeAndStatusNot(Doctor doctor, LocalDate appointmentDate,
			String appointmentTime, com.hms.entity.AppointmentStatus status);

	long countByStatus(com.hms.entity.AppointmentStatus status);

	List<Appointment> findByStatus(AppointmentStatus status);

}
