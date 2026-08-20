package com.hms.controller;

import java.util.List;

import java.util.Objects;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.hms.entity.Appointment;
import com.hms.entity.AppointmentStatus;
import com.hms.entity.Doctor;
import com.hms.entity.Patient;
import com.hms.entity.User;
import com.hms.service.AppointmentService;
import com.hms.service.DoctorService;
import com.hms.service.PatientService;
import com.hms.service.UserService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/appointment")
public class AppointmentController {
	private final AppointmentService appointmentService;
	private final UserService userService;
	private final PatientService patientService;
	private final DoctorService doctorService;

	public AppointmentController(AppointmentService appointmentService, UserService userService,
			PatientService patientService, DoctorService doctorService) {

		this.appointmentService = appointmentService;
		this.userService = userService;
		this.patientService = patientService;
		this.doctorService = doctorService;
	}

	// ===================== Thymeleaf Mapping=====================

	@GetMapping
	public String showAppointmentForm(Model model, Authentication authentication) {

		Appointment appointment = new Appointment();

		if (hasRole(authentication, "PATIENT")) {

			User user = userService.findByUserName(authentication.getName());

			if (user != null) {
				Patient patient = patientService.findByEmail(user.getEmail());

				if (patient != null) {
					appointment.setPatient(patient);
				}
			}
		}

		model.addAttribute("appointment", appointment);
		model.addAttribute("doctors", doctorService.getAllDoctors());
		model.addAttribute("patients", patientService.getAllPatients());

		return "appointment";
	}

	@PostMapping("/save")
	public String saveAppointment(@Valid @ModelAttribute Appointment appointment, BindingResult errors,
			Authentication authentication, Model model, RedirectAttributes redirect) {

		if (hasRole(authentication, "PATIENT")) {

			User user = userService.findByUserName(authentication.getName());

			if (user != null) {
				Patient patient = patientService.findByEmail(user.getEmail());

				if (patient != null) {
					appointment.setPatient(patient);
				}
			}
		}

		if (errors.hasErrors()) {
			model.addAttribute("errorMessage", errors.getAllErrors().get(0).getDefaultMessage());
			return "appointment";
		}

		appointmentService.addAppointment(appointment);

		redirect.addFlashAttribute("successMessage", "Appointment booked and sent for receptionist verification");

		return "redirect:/appointment/list";
	}

	@GetMapping("/list")
	public String viewAppointments(Model model, Authentication authentication) {

		if (hasRole(authentication, "PATIENT")) {

			User user = userService.findByUserName(authentication.getName());

			if (user != null) {

				Patient patient = patientService.findByEmail(user.getEmail());

				if (patient != null) {
					model.addAttribute("appointments", appointmentService.getAppointmentsForPatient(patient));
				}
			}
		} else if (hasRole(authentication, "DOCTOR")) {

			model.addAttribute("appointments", appointmentService.getConfirmedAppointments());
		} else {

			model.addAttribute("appointments", appointmentService.getAllAppointments());
		}

		model.addAttribute("appointmentStatuses", AppointmentStatus.values());

		return "appointmentList";
	}

	@GetMapping("/edit/{id}")
	public String editAppointment(@PathVariable int id, Model model) {
		model.addAttribute("appointment", appointmentService.getAppointmentById(id));
		return "editAppointment";
	}

	@PostMapping("/update")
	public String updateAppointment(@Valid @ModelAttribute Appointment appointment, BindingResult errors, Model model,
			RedirectAttributes redirect) {
		if (errors.hasErrors()) {
			model.addAttribute("errorMessage", errors.getAllErrors().get(0).getDefaultMessage());
			return "editAppointment";
		}
		appointmentService.updateAppointment(appointment);
		redirect.addFlashAttribute("successMessage", "Appointment updated successfully");
		return "redirect:/appointment/list";
	}

	@PostMapping("/status/{id}")
	public String updateStatus(@PathVariable int id, @RequestParam AppointmentStatus status,
			Authentication authentication, RedirectAttributes redirect) {
		Appointment appointment = appointmentService.getAppointmentById(id);
		if (hasRole(authentication, "DOCTOR")) {
			boolean ownsAppointment = appointment.getDoctor().getDoctorName()
					.equalsIgnoreCase(currentName(authentication));

			boolean doctorTransition = status == AppointmentStatus.IN_PROGRESS || status == AppointmentStatus.COMPLETED;
			if (!ownsAppointment || !doctorTransition)
				throw new org.springframework.security.access.AccessDeniedException("Invalid doctor workflow action");
		} else if (hasRole(authentication, "RECEPTIONIST") && status != AppointmentStatus.CONFIRMED
				&& status != AppointmentStatus.CANCELLED) {
			throw new org.springframework.security.access.AccessDeniedException(
					"Receptionists can only confirm or cancel appointments");
		}
		appointmentService.transitionStatus(id, status);
		redirect.addFlashAttribute("successMessage", "Appointment status updated to " + status.getDisplayName());
		return "redirect:/appointment/list";
	}

	@PostMapping("/cancel/{id}")
	public String cancel(@PathVariable int id, Authentication authentication, RedirectAttributes redirect) {
		Appointment appointment = appointmentService.getAppointmentById(id);
		if (hasRole(authentication, "PATIENT")
				&& !Objects.equals(appointment.getPatient().getPatientName().toLowerCase(),
						currentName(authentication).toLowerCase())) {
			throw new org.springframework.security.access.AccessDeniedException(
					"You can only cancel your own appointment");
		}
		appointmentService.cancelAppointment(id);
		redirect.addFlashAttribute("successMessage", "Appointment cancelled successfully");
		return "redirect:/appointment/list";
	}

	private boolean hasRole(Authentication auth, String role) {
		return auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
	}

	private String currentName(Authentication auth) {
		return userService.getDisplayName(auth.getName());
	}

	// =================== REST API ===================

	@GetMapping("/api/appointments")
	@ResponseBody
	public List<Appointment> getAllAppointments() {
		return appointmentService.getAllAppointments();
	}

	@GetMapping("/api/appointments/{id}")
	@ResponseBody
	public Appointment getAppointment(@PathVariable int id) {
		return appointmentService.getAppointmentById(id);
	}

	@PostMapping("/api/appointments")
	@ResponseBody
	public Appointment addAppointment(@RequestBody Appointment appointment) {
		return appointmentService.addAppointment(appointment);
	}

	@PutMapping("/api/appointments/{id}")
	@ResponseBody
	public Appointment updateAppointmentApi(@PathVariable int id, @RequestBody Appointment appointment) {
		appointment.setAppointmentId(id);
		return appointmentService.updateAppointment(appointment);
	}

	@DeleteMapping("/api/appointments/{id}")
	@ResponseBody
	public String deleteAppointment(@PathVariable int id) {
		appointmentService.cancelAppointment(id);
		return "Appointment cancelled successfully";
	}

}
