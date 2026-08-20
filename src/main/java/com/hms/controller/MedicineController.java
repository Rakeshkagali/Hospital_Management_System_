package com.hms.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.hms.entity.Medicine;
import com.hms.service.MedicineService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/inventory")
public class MedicineController {
    private final MedicineService medicineService;

    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }
    
 // =================== Thymeleaf Mapping ===================
    

    @GetMapping
    public String inventory(Model model) {
        model.addAttribute("medicines", medicineService.getAll());
        if (!model.containsAttribute("medicine")) model.addAttribute("medicine", new Medicine());
        return "inventory";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Medicine medicine, BindingResult errors,
            Model model, RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            model.addAttribute("medicines", medicineService.getAll());
            model.addAttribute("errorMessage", errors.getAllErrors().get(0).getDefaultMessage());
            return "inventory";
        }
        medicineService.save(medicine);
        redirect.addFlashAttribute("successMessage", medicine.getMedicineId() == 0
                ? "Medicine added to inventory" : "Medicine stock updated");
        return "redirect:/inventory";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model) {
        model.addAttribute("medicines", medicineService.getAll());
        model.addAttribute("medicine", medicineService.getById(id));
        return "inventory";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id, RedirectAttributes redirect) {
        medicineService.delete(id);
        redirect.addFlashAttribute("successMessage", "Medicine removed from inventory");
        return "redirect:/inventory";
    }
    
 // ===================== REST API =====================
    
    @GetMapping("/api/medicines")
    @ResponseBody
    public List<Medicine> getAllMedicines() {
        return medicineService.getAll();
    }
     
    @GetMapping("/api/medicines/{id}")
    @ResponseBody
    public Medicine getMedicine(@PathVariable int id) {
        return medicineService.getById(id);
    }
     
    @PostMapping("/api/medicines")
    @ResponseBody
    public Medicine addMedicine(@RequestBody Medicine medicine) {
        medicineService.save(medicine);
        return medicine;
    }
     
    @PutMapping("/api/medicines/{id}")
    @ResponseBody
    public Medicine updateMedicine(@PathVariable int id,
                                   @RequestBody Medicine medicine) {
     
        medicine.setMedicineId(id);   
        medicineService.save(medicine);
        return medicine;
    }
     
    @DeleteMapping("/api/medicines/{id}")
    @ResponseBody
    public String deleteMedicine(@PathVariable int id) {
     
        medicineService.delete(id);
        return "Medicine deleted successfully";
    }
     
}
