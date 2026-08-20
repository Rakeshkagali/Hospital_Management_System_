package com.hms.controller;

import org.springframework.web.bind.annotation.GetMapping;


import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hms.entity.*;
import com.hms.service.*;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

import java.util.Date;
import com.hms.entity.Patient;
import com.hms.security.Role;
import com.hms.service.PatientService;

@Controller
public class UserController {
	@Autowired
	private UserService srv;

	@Autowired
	private DashboardStatisticsService dashboardStatisticsService;

	@Autowired
	private PatientService patientService;

	@GetMapping("/")
	public String home() {
		System.out.println("Index");
		return "index";
	}

	@GetMapping("/about")
	public String About() {
		System.out.println("Enter inside about section");
		return "about";
	}

	@GetMapping("/service")
	public String Service() {
		System.out.println("Enter into service section");
		return "service";
	}

	@GetMapping("/signin")
	public String signin(HttpSession session) {

		session.removeAttribute("successMessage");
//	    session.removeAttribute("error");
		session.removeAttribute("msg");

		System.out.println("Enter to signin section");
		return "signin";
	}

	@GetMapping("/contact")
	public String contact() {
		System.out.println("Enter into contact section");
		return "contact";
	}

	@GetMapping("feature")
	public String feature() {
		System.out.println("Enter into feature section");
		return "feature";
	}

	@GetMapping("team")
	public String team() {
		System.out.println("Enter into team section");
		return "team";
	}

	@GetMapping("testimonial")
	public String testimonial() {
		System.out.println("Enter into testimonial section");
		return "testimonial";
	}

	@GetMapping("404")
	public String Error404() {
		System.out.println("Enter into Error404 section");
		return "404";
	}

	@GetMapping("createaccount")
	public String createAccount() {
		System.out.println("Enter into CreateAccount section");
		return "createaccount";
	}

	@PostMapping("createuser")
	public String createuser(@Valid @ModelAttribute User u, BindingResult errors,
			RedirectAttributes redirectAttributes) {
		if (errors.hasErrors()) {
			redirectAttributes.addFlashAttribute("errorMessage", errors.getAllErrors().get(0).getDefaultMessage());
			return "redirect:/createaccount";
		}
		srv.addUser(u);
		 
		if (u.getRole() == Role.PATIENT) {
		 
		    // Check whether a Patient with this email already exists
		    Patient existingPatient = patientService.findByEmail(u.getEmail());
		 
		    if (existingPatient == null) {
		 
		        // No Patient exists -> create a new Patient
		        Patient patient = new Patient();
		 
		        patient.setPatientName(u.getFullName());
		        patient.setAdmissionDate(new Date());
		        patient.setAge(0);
		        patient.setGender("Male");
		        patient.setEmail(u.getEmail());
		        patient.setConsultationFee(0.0);
		 
		        patientService.addPatient(patient);
		    }
		 
		    // If Patient already exists, do NOT create another Patient.
		}
		 

		redirectAttributes.addFlashAttribute("successMessage", "Account created successfully. Please sign in.");
		return "redirect:/signin";
	}

	@GetMapping("/dashboard")
	public String dashboard(Model model) {
		model.addAttribute("statistics", dashboardStatisticsService.getStatistics());
		return "dashboard";
	}

}
