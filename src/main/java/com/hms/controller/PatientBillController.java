package com.hms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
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

import com.hms.entity.Patient;
import com.hms.entity.PatientBill;
import com.hms.entity.Prescription;
import com.hms.repository.PatientBillRepo;
import com.hms.service.PatientBillService;
import com.hms.service.PatientService;
import com.hms.service.PrescriptionService;

import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import com.hms.service.UserService;

@Controller
public class PatientBillController {

	@Autowired
	private PatientBillService patientBillService;

	@Autowired
	private PatientService patientService;
	@Autowired
	private PrescriptionService prescriptionService;
	@Autowired
	private UserService userService;

	// =================== Thymeleaf Mapping ===================

	@GetMapping("/dashboard/payment")
	public String paymentBill(HttpSession session, Model model) {

		model.addAttribute("prescriptionList", prescriptionService.getAllPrescriptions());

		return "patientBillRegistration";
	}

	@PostMapping("/dashboard/billregistersubmit")
	public String registerBill(@ModelAttribute PatientBill patientBill, @RequestParam("prescriptionId") int pid,
			RedirectAttributes redirectAttributes) {

		Prescription prescription = prescriptionService.getPrescriptionById(pid);
		patientBill.setPrescription(prescription);

		patientBillService.addPatientBill(patientBill);

		redirectAttributes.addFlashAttribute("successMessage", "Bill generated successfully");

		return "redirect:/dashboard";
	}

	@GetMapping("/dashboard/editBill/{id}")
	public String editBill(@PathVariable int id, Model model) {
		model.addAttribute("patientBill", patientBillService.getPatientBillById(id));
		return "editPatientBill";
	}

	@PostMapping("/dashboard/updateBill")
	public String updateBill(@ModelAttribute PatientBill patientBill,
			@RequestParam("prescriptionId") int prescriptionId, RedirectAttributes redirectAttributes) {

		Prescription prescription = prescriptionService.getPrescriptionById(prescriptionId);

		patientBill.setPrescription(prescription);

		patientBillService.updatePatientBill(patientBill);

		redirectAttributes.addFlashAttribute("successMessage", "Bill updated successfully");

		return "redirect:/dashboard/viewBills";
	}

	@PostMapping("/dashboard/deleteBill/{id}")
	public String deleteBill(@PathVariable int id, RedirectAttributes redirectAttributes) {

		patientBillService.deletePatientBill(id);

		redirectAttributes.addFlashAttribute("successMessage", "Bill deleted successfully");

		return "redirect:/dashboard/viewBills";
	}

	@GetMapping("/dashboard/viewBills")
	public String viewBills(HttpSession session, Model model, Authentication authentication) {

		if (hasPatientRole(authentication)) {
			model.addAttribute("billList",
					patientBillService.getBillsForPatient(userService.getDisplayName(authentication.getName())));
		} else {
			model.addAttribute("billList", patientBillService.getAllBills());
		}

		return "patientBillList";
	}

	@PostMapping("/dashboard/payBill/{id}")
	public String payBill(@PathVariable int id, Authentication authentication, RedirectAttributes redirectAttributes) {
		PatientBill bill = patientBillService.getPatientBillById(id);
		if (hasPatientRole(authentication) && !bill.getPrescription().getPatient().getPatientName()
				.equalsIgnoreCase(userService.getDisplayName(authentication.getName()))) {
			throw new AccessDeniedException("You can only pay your own bills");
		}
		patientBillService.pay(id);
		redirectAttributes.addFlashAttribute("successMessage", "Bill paid successfully");
		return "redirect:/dashboard/viewBills";
	}

	private boolean hasPatientRole(Authentication authentication) {
		return authentication != null && authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_PATIENT"));
	}

	// ===================== REST API =====================

	@GetMapping("/api/bills")
	@ResponseBody
	public List<PatientBill> getAllBills() {
		return patientBillService.getAllBills();
	}

	@GetMapping("/api/bills/{id}")
	@ResponseBody
	public PatientBill getBillById(@PathVariable int id) {
		return patientBillService.getPatientBillById(id);
	}

	@PostMapping("/api/bills")
	@ResponseBody
	public PatientBill addBill(@RequestBody PatientBill patientBill) {
		patientBillService.addPatientBill(patientBill);
		return patientBill;
	}

	@PutMapping("/api/bills/{id}")
	@ResponseBody
	public PatientBill updateBill(@PathVariable int id, @RequestBody PatientBill patientBill) {

		patientBill.setBillId(id);
		patientBillService.updatePatientBill(patientBill);
		return patientBill;
	}

	@DeleteMapping("/api/bills/{id}")
	@ResponseBody
	public String deleteBill(@PathVariable int id) {

		patientBillService.deletePatientBill(id);
		return "Patient bill deleted successfully";
	}

}
