package com.hms.service;

import java.util.EnumSet;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hms.entity.Appointment;
import com.hms.entity.AppointmentStatus;
import com.hms.exception.BusinessException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.AppointmentRepo;
import com.hms.repository.DoctorRepo;
import com.hms.repository.PatientRepo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.hms.entity.Patient;
import com.hms.entity.Doctor;

@Service
@Transactional(readOnly = true)
public class AppointmentService {

	private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);
	private static final Map<AppointmentStatus, Set<AppointmentStatus>> ALLOWED_TRANSITIONS = Map.of(
			AppointmentStatus.PENDING, EnumSet.of(AppointmentStatus.CONFIRMED, AppointmentStatus.CANCELLED),
			AppointmentStatus.CONFIRMED, EnumSet.of(AppointmentStatus.IN_PROGRESS, AppointmentStatus.CANCELLED),
			AppointmentStatus.IN_PROGRESS, EnumSet.of(AppointmentStatus.COMPLETED), AppointmentStatus.COMPLETED,
			EnumSet.noneOf(AppointmentStatus.class), AppointmentStatus.CANCELLED,
			EnumSet.noneOf(AppointmentStatus.class));

	private final AppointmentRepo appointmentRepo;
	private final DoctorRepo doctorRepo;
	private final PatientRepo patientRepo;

	public AppointmentService(AppointmentRepo appointmentRepo, DoctorRepo doctorRepo, PatientRepo patientRepo) {

		this.appointmentRepo = appointmentRepo;
		this.doctorRepo = doctorRepo;
		this.patientRepo = patientRepo;
	}

	@Transactional
	public Appointment addAppointment(Appointment appointment) {
		appointment.setAppointmentId(0);
		Doctor doctor = doctorRepo.findById(appointment.getDoctor().getDoctorId())
				.orElseThrow(() -> new RuntimeException("Doctor not found"));

		appointment.setDoctor(doctor);
		appointment.setConsultationFee(doctor.getConsultCharge());

		appointment.setStatus(AppointmentStatus.PENDING);
		validateAvailability(appointment);
		Appointment saved = appointmentRepo.save(appointment);
		log.info("Appointment {} booked for patient {}", saved.getAppointmentId(), saved.getPatient().getPatientName());
		return saved;
	}

	public List<Appointment> getAllAppointments() {
		return appointmentRepo.findAll();
	}

	public List<Appointment> getAppointmentsForPatient(Patient patient) {
		return appointmentRepo.findByPatient(patient);
	}

	public List<Appointment> getConfirmedAppointmentsForDoctor(Doctor doctor) {
		return appointmentRepo.findByDoctorAndStatusIn(doctor,
				List.of(AppointmentStatus.CONFIRMED, AppointmentStatus.IN_PROGRESS));
	}

	public Appointment getAppointmentById(int id) {
		return appointmentRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Appointment", id));
	}

	@Transactional
	public Appointment updateAppointment(Appointment submitted) {
		Appointment current = getAppointmentById(submitted.getAppointmentId());
		if (current.getStatus() == AppointmentStatus.COMPLETED || current.getStatus() == AppointmentStatus.CANCELLED) {
			throw new BusinessException("Completed or cancelled appointments cannot be edited");
		}
		current.setPatient(submitted.getPatient());
		current.setDoctor(submitted.getDoctor());
		current.setAppointmentDate(submitted.getAppointmentDate());
		current.setAppointmentTime(submitted.getAppointmentTime());
		current.setDisease(submitted.getDisease());
		validateAvailability(current);
		return appointmentRepo.save(current);
	}

	@Transactional
	public Appointment transitionStatus(int id, AppointmentStatus target) {
		Appointment appointment = getAppointmentById(id);
		if (!ALLOWED_TRANSITIONS.get(appointment.getStatus()).contains(target)) {
			throw new BusinessException("Invalid appointment transition from "
					+ appointment.getStatus().getDisplayName() + " to " + target.getDisplayName());
		}
		appointment.setStatus(target);
		log.info("Appointment {} changed to {}", id, target);

		Doctor doctor = doctorRepo.findById(appointment.getDoctor().getDoctorId()).orElseThrow();

		appointment.setDoctor(doctor);

		Patient patient = patientRepo.findById(appointment.getPatient().getPatientId()).orElseThrow();

		appointment.setPatient(patient);

		return appointmentRepo.save(appointment);

	}

	@Transactional
	public void cancelAppointment(int id) {
		transitionStatus(id, AppointmentStatus.CANCELLED);
	}

	private void validateAvailability(Appointment appointment) {
		boolean conflict = appointmentRepo.existsByDoctorAndAppointmentDateAndAppointmentTimeAndStatusNot(
				appointment.getDoctor(), appointment.getAppointmentDate(), appointment.getAppointmentTime(),
				AppointmentStatus.CANCELLED);
		if (conflict && appointment.getAppointmentId() == 0) {
			throw new BusinessException("The selected doctor already has an appointment in this time slot");
		}
	}

	public List<Appointment> getConfirmedAppointments() {
		return appointmentRepo.findByStatus(AppointmentStatus.CONFIRMED);
	}

}
