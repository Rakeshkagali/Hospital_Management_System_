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
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.service.DoctorService;

import jakarta.servlet.http.HttpSession;

import com.hms.entity.Doctor;

@Controller
public class DoctorController {
	@Autowired
	private DoctorService doctorService;
	
	// =================== Thymeleaf Mapping ===================
	 
	@GetMapping("/dashboard/dregister")
	public String doctorRegistration(HttpSession session) {

		return "doctorRegistration";
	}

	@PostMapping("/dashboard/dregistersubmit")
	public String registerPatient(@ModelAttribute Doctor doctor, RedirectAttributes redirectAttributes) {
		System.out.println("Registering Patient: " + doctor);

		doctorService.addDoctor(doctor);
		redirectAttributes.addFlashAttribute("successMessage", "Doctor registered successfully");
		return "redirect:/dashboard";
	}

	@GetMapping("/dashboard/doctors")
	public String viewDoctors(Model model, HttpSession session) {

		List<Doctor> doctors = doctorService.getAllDoctors();

		model.addAttribute("doctors", doctors);

		return "doctorList";
	}

	@GetMapping("/dashboard/doctor/edit/{id}")
	public String editDoctor(@PathVariable("id") Integer id, Model model) {

		Doctor doctor = doctorService.getDoctorById(id);

		model.addAttribute("doctor", doctor);

		return "editDoctor";
	}

	@PostMapping("/dashboard/doctor/update")
	public String updateDoctor(@ModelAttribute Doctor doctor, RedirectAttributes redirectAttributes) {

		doctorService.updateDoctor(doctor);

		redirectAttributes.addFlashAttribute("successMessage", "Doctor updated successfully");

		return "redirect:/dashboard/doctors";
	}

	@PostMapping("/dashboard/doctor/delete/{id}")
	public String deleteDoctor(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {

		doctorService.deleteDoctor(id);

		redirectAttributes.addFlashAttribute("successMessage", "Doctor deleted successfully");

		return "redirect:/dashboard/doctors";
	}

	// ====================== REST API =====================

	@GetMapping("/api/doctors")
	@ResponseBody
	public List<Doctor> getAllDoctors() {
		return doctorService.getAllDoctors();
	}

	@GetMapping("/api/doctors/{id}")
	@ResponseBody
	public Doctor getDoctor(@PathVariable Integer id) {
		return doctorService.getDoctorById(id);
	}

	@PostMapping("/api/doctors")
	@ResponseBody
	public Doctor addDoctor(@RequestBody Doctor doctor) {
		doctorService.addDoctor(doctor);
		return doctor;
	}

	@PutMapping("/api/doctors/{id}")
	@ResponseBody
	public Doctor updateDoctorApi(@PathVariable Integer id, @RequestBody Doctor doctor) {
		doctor.setDoctorId(id);
		doctorService.updateDoctor(doctor);
		return doctor;
	}

	@DeleteMapping("/api/doctors/{id}")
	@ResponseBody
	public String deleteDoctorApi(@PathVariable Integer id) {
		doctorService.deleteDoctor(id);
		return "Doctor deleted successfully";
	}

}
