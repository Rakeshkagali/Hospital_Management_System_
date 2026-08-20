package com.hms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.Patient;
import com.hms.service.PatientService;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class PatientController {

	@Autowired
	private PatientService patientService;

	// ===================== Thymeleaf Mapping=====================

	@GetMapping("/dashboard/pregister")
	public String patientRegistration(Model model) {
		model.addAttribute("patient", new Patient());
		return "patientRegistration";
	}

	@PostMapping("/dashboard/patientsubmit")
	public String registerPatient(@ModelAttribute Patient patient, RedirectAttributes redirectAttributes) {

		System.out.println("Registering Patient: " + patient);

		
		Patient existingPatient = patientService.findByEmail(patient.getEmail());

		if (existingPatient != null) {

			redirectAttributes.addFlashAttribute("errorMessage", "Patient with this email already exists.");

			return "redirect:/dashboard/patients";
		}

		
		patientService.addPatient(patient);

		redirectAttributes.addFlashAttribute("successMessage", "Patient registered successfully");

		return "redirect:/dashboard";
	}

	@GetMapping("/dashboard/history")
	public String viewPatientHistory() {
		System.out.println("Viewing Patient History");
		return "redirect:/dashboard/viewMedicalHistory";
	}

	@GetMapping("/dashboard/patients")
	public String viewPatients(Model model, HttpSession session) {

		List<Patient> patients = patientService.getAllPatients();
		model.addAttribute("patients", patients);

		return "patientList";
	}

	@GetMapping("/dashboard/patient/edit/{id}")
	public String editPatient(@PathVariable("id") Integer id, Model model) {

		Patient patient = patientService.getPatientById(id);

		model.addAttribute("patient", patient);

		return "editPatient";
	}

	@PostMapping("/dashboard/patient/update")
	public String updatePatient(@ModelAttribute Patient patient, RedirectAttributes redirectAttributes) {

		patientService.updatePatient(patient);

		redirectAttributes.addFlashAttribute("successMessage", "Patient updated successfully");

		return "redirect:/dashboard/patients";
	}

	@PostMapping("/dashboard/patient/delete/{id}")
	public String deletePatient(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {

		patientService.deletePatient(id);

		redirectAttributes.addFlashAttribute("successMessage", "Patient deleted successfully");

		return "redirect:/dashboard/patients";
	}

	// ===================== REST API =====================

	@GetMapping("/api/patients")
	@ResponseBody
	public List<Patient> getAllPatients() {
		return patientService.getAllPatients();
	}

	@GetMapping("/api/patients/{id}")
	@ResponseBody
	public Patient getPatient(@PathVariable Integer id) {
		return patientService.getPatientById(id);
	}

	@PostMapping("/api/patients")
	@ResponseBody
	public Patient addPatient(@RequestBody Patient patient) {
		patientService.addPatient(patient);
		return patient;
	}

	@PutMapping("/api/patients/{id}")
	@ResponseBody
	public Patient updatePatientApi(@PathVariable Integer id, @RequestBody Patient patient) {
		patient.setPatientId(id);
		patientService.updatePatient(patient);
		return patient;
	}

	@DeleteMapping("/api/patients/{id}")
	@ResponseBody
	public String deletePatientApi(@PathVariable Integer id) {
		patientService.deletePatient(id);
		return "Patient deleted successfully";
	}

}
