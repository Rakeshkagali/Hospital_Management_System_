package com.hms.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.hms.entity.Medicine;

public interface MedicineRepo extends JpaRepository<Medicine, Integer> {
    Optional<Medicine> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
}
