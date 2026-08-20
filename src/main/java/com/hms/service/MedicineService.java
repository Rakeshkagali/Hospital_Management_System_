package com.hms.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hms.entity.Medicine;
import com.hms.exception.BusinessException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.MedicineRepo;

@Service
@Transactional(readOnly = true)
public class MedicineService {
    private final MedicineRepo medicineRepo;

    public MedicineService(MedicineRepo medicineRepo) {
        this.medicineRepo = medicineRepo;
    }

    public List<Medicine> getAll() { return medicineRepo.findAll(); }
    public Medicine getById(int id) {
        return medicineRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Medicine", id));
    }
    @Transactional
    public Medicine save(Medicine submitted) {
        if (submitted.getMedicineId() == 0 && medicineRepo.existsByNameIgnoreCase(submitted.getName())) {
            throw new BusinessException("Medicine already exists in inventory");
        }
        return medicineRepo.save(submitted);
    }
    @Transactional
    public void delete(int id) { medicineRepo.delete(getById(id)); }
}
