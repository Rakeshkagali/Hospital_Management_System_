package com.hms.repository;
 
import org.springframework.data.jpa.repository.JpaRepository;
 
import com.hms.entity.Report;
 
public interface ReportRepo extends JpaRepository<Report, Integer> {
 
}
 