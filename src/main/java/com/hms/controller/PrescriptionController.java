package com.hms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.Doctor;
import com.hms.entity.Patient;
import com.hms.entity.Prescription;
import com.hms.service.DoctorService;
import com.hms.service.PatientService;
import com.hms.service.PrescriptionService;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.security.core.Authentication;
import com.hms.entity.PrescriptionStatus;
import com.hms.entity.User;
import com.hms.service.UserService;

@Controller
public class PrescriptionController {
	@Autowired
	private PrescriptionService prService;

	@Autowired
	private PatientService patientService;

	@Autowired
	private DoctorService doctorService;
	@Autowired
	private UserService userService;

	// =================== Thymeleaf Mapping ===================

	@GetMapping("/dashboard/prescription")
	public String prescriptionRegistration(HttpSession session, Model model) {

		model.addAttribute("patientList", patientService.getAllPatients());
		model.addAttribute("doctorList", doctorService.getAllDoctors());

		return "prescriptionRegistration";
	}

	@PostMapping("/dashboard/prsregistersubmit")
	public String registerPrescription(@ModelAttribute Prescription prsregistration,
			@RequestParam("doctorId") int doctorId, @RequestParam("patientId") int patientId,
			RedirectAttributes redirectAttributes) {

		System.out.println("RegisterPrescription: " + prsregistration);

		
		Doctor doctor = doctorService.getDoctorById(doctorId);
		Patient patient = patientService.getPatientById(patientId);
		prsregistration.setDoctor(doctor);
		prsregistration.setPatient(patient);

		
		prService.addPrescription(prsregistration);

	
		redirectAttributes.addFlashAttribute("successMessage", "Prescription registered successfully");

		return "redirect:/dashboard";
	}

	@GetMapping("/prescription/list")
	public String viewPrescriptions(Model model, HttpSession session, Authentication authentication) {

		if (hasRole(authentication, "PATIENT")) {

			User user = userService.findByUserName(authentication.getName());

			if (user != null) {

				Patient patient = patientService.findByEmail(user.getEmail());

				if (patient != null) {
					model.addAttribute("prescriptions", prService.getPrescriptionsForPatient(patient.getPatientId()));
				} else {
					model.addAttribute("prescriptions", List.of());
				}

			} else {
				model.addAttribute("prescriptions", List.of());
			}

		} else if (hasRole(authentication, "PHARMACIST")) {
			model.addAttribute("prescriptions", prService.getIssuedPrescriptions());
		} else {
			model.addAttribute("prescriptions", prService.getAllPrescriptions());
		}

		return "prescriptionList";
	}

	@GetMapping("/prescription/edit/{pid}")
	public String editPrescription(@PathVariable int pid, Model model, HttpSession session) {

		model.addAttribute("prescription", prService.getPrescriptionById(pid));

		model.addAttribute("patientList", patientService.getAllPatients());

		model.addAttribute("doctorList", doctorService.getAllDoctors());

		return "editPrescription";
	}

	@PostMapping("/prescription/update")
	public String updatePrescription(@ModelAttribute Prescription prescription, @RequestParam("doctorId") int doctorId,
			@RequestParam("patientId") int patientId, RedirectAttributes redirectAttributes) {

		Doctor doctor = doctorService.getDoctorById(doctorId);
		Patient patient = patientService.getPatientById(patientId);

		prescription.setDoctor(doctor);
		prescription.setPatient(patient);

		prService.updatePrescription(prescription);

		redirectAttributes.addFlashAttribute("successMessage", "Prescription updated successfully");

		return "redirect:/prescription/list";
	}

	@PostMapping("/prescription/delete/{pid}")
	public String deletePrescription(@PathVariable int pid, RedirectAttributes redirectAttributes) {

		prService.deletePrescription(pid);

		redirectAttributes.addFlashAttribute("successMessage", "Prescription deleted successfully");

		return "redirect:/prescription/list";
	}

	@PostMapping("/prescription/dispense/{pid}")
	public String dispensePrescription(@PathVariable int pid, RedirectAttributes redirectAttributes) {
		prService.dispense(pid);
		redirectAttributes.addFlashAttribute("successMessage", "Medicines dispensed and prescription updated");
		return "redirect:/prescription/list";
	}

	private boolean hasRole(Authentication authentication, String role) {
		return authentication != null && authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
	}

	// ===================== REST API =====================

	@GetMapping("/api/prescriptions")
	@ResponseBody
	public List<Prescription> getAllPrescriptions() {
		return prService.getAllPrescriptions();
	}

	@GetMapping("/api/prescriptions/{id}")
	@ResponseBody
	public Prescription getPrescriptionById(@PathVariable int id) {
		return prService.getPrescriptionById(id);
	}

	@PostMapping("/api/prescriptions")
	@ResponseBody
	public Prescription addPrescription(@RequestBody Prescription prescription) {
		prService.addPrescription(prescription);
		return prescription;
	}

	@PutMapping("/api/prescriptions/{id}")
	@ResponseBody
	public Prescription updatePrescription(@PathVariable int id, @RequestBody Prescription prescription) {

		prescription.setPid(id);
		prService.updatePrescription(prescription);
		return prescription;
	}

	@DeleteMapping("/api/prescriptions/{id}")
	@ResponseBody
	public String deletePrescription(@PathVariable int id) {

		prService.deletePrescription(id);
		return "Prescription deleted successfully";
	}

}
