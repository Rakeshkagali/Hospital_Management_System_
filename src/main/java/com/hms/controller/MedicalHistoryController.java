package com.hms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.MedicalHistory;
import com.hms.entity.Patient;
import com.hms.service.MedicalHistoryService;
import com.hms.service.PatientService;
import com.hms.entity.User;
import com.hms.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class MedicalHistoryController {

	@Autowired
	private MedicalHistoryService medicalHistoryService;

	@Autowired
	private PatientService patientService;

	@Autowired
	private UserService userService;

	// =================== Thymeleaf Mapping ===================

	@GetMapping("/dashboard/medicalHistory")
	public String medicalHistory(HttpSession session, Model model) {

		model.addAttribute("patients", patientService.getAllPatients());
		model.addAttribute("medicalHistory", new MedicalHistory());

		return "medicalHistory";
	}

	@PostMapping("/dashboard/saveMedicalHistory")
	public String saveMedicalHistory(@ModelAttribute MedicalHistory medicalHistory,
			@RequestParam("patientId") int patientId, RedirectAttributes redirectAttributes) {

		Patient patient = patientService.getPatientById(patientId);

		medicalHistory.setPatient(patient);

		medicalHistoryService.addMedicalHistory(medicalHistory);

		redirectAttributes.addFlashAttribute("successMessage", "Medical History Added Successfully");

		return "redirect:/dashboard";
	}

	@GetMapping("/dashboard/viewMedicalHistory")
	public String viewMedicalHistory(Model model, Authentication authentication) {
		boolean patient = authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_PATIENT"));
		if (patient) {
			User user = userService.findByUserName(authentication.getName());
			String patientName = user.getfullName() == null || user.getfullName().isBlank() ? user.getUserName()
					: user.getfullName();
			model.addAttribute("historyList", medicalHistoryService.getMedicalHistoryForPatient(patientName));
		} else {
			model.addAttribute("historyList", medicalHistoryService.getAllMedicalHistory());
		}

		return "medicalHistoryList";
	}

	@GetMapping("/dashboard/editMedicalHistory/{id}")
	public String editMedicalHistory(@PathVariable int id, Model model) {

		model.addAttribute("medicalHistory", medicalHistoryService.getMedicalHistoryById(id));

		model.addAttribute("patients", patientService.getAllPatients());

		return "editMedicalHistory";
	}

	@PostMapping("/dashboard/updateMedicalHistory")
	public String updateMedicalHistory(@ModelAttribute MedicalHistory medicalHistory,
			@RequestParam("patientId") int patientId, RedirectAttributes redirectAttributes) {

		Patient patient = patientService.getPatientById(patientId);

		medicalHistory.setPatient(patient);

		medicalHistoryService.updateMedicalHistory(medicalHistory);

		redirectAttributes.addFlashAttribute("successMessage", "Medical History Updated Successfully");

		return "redirect:/dashboard/viewMedicalHistory";
	}

	@PostMapping("/dashboard/deleteMedicalHistory/{id}")
	public String deleteMedicalHistory(@PathVariable int id, RedirectAttributes redirectAttributes) {

		medicalHistoryService.deleteMedicalHistory(id);

		redirectAttributes.addFlashAttribute("successMessage", "Medical History Deleted Successfully");

		return "redirect:/dashboard/viewMedicalHistory";
	}

	// ===================== REST API =================================

	@GetMapping("/api/medicalHistories")
	@ResponseBody
	public List<MedicalHistory> getAllMedicalHistories() {
		return medicalHistoryService.getAllMedicalHistory();
	}

	@GetMapping("/api/medicalHistories/{id}")
	@ResponseBody
	public MedicalHistory getMedicalHistory(@PathVariable int id) {
		return medicalHistoryService.getMedicalHistoryById(id);
	}

	@PostMapping("/api/medicalHistories")
	@ResponseBody
	public MedicalHistory addMedicalHistory(@RequestBody MedicalHistory medicalHistory,
			@RequestParam("patientId") int patientId) {

		Patient patient = patientService.getPatientById(patientId);
		medicalHistory.setPatient(patient);

		medicalHistoryService.addMedicalHistory(medicalHistory);
		return medicalHistory;
	}

	@PutMapping("/api/medicalHistories/{id}")
	@ResponseBody
	public MedicalHistory updateMedicalHistoryApi(@PathVariable int id, @RequestBody MedicalHistory medicalHistory,
			@RequestParam("patientId") int patientId) {

		Patient patient = patientService.getPatientById(patientId);
		medicalHistory.setHistoryId(id); // change this if your ID setter has a different name
		medicalHistory.setPatient(patient);

		medicalHistoryService.updateMedicalHistory(medicalHistory);
		return medicalHistory;
	}

	@DeleteMapping("/api/medicalHistories/{id}")
	@ResponseBody
	public String deleteMedicalHistoryApi(@PathVariable int id) {

		medicalHistoryService.deleteMedicalHistory(id);
		return "Medical History deleted successfully";
	}

}
