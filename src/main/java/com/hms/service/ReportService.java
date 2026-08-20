package com.hms.service;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import com.hms.entity.*;
import com.hms.repository.*;

@Service
public class ReportService {
    private final AppointmentRepo appointmentRepo;
    private final PrescriptionRepo prescriptionRepo;
    private final PatientBillRepo patientBillRepo;
    private final PatientRepo patientRepo;
    private final DoctorRepo doctorRepo;
    private final MedicineRepo medicineRepo;

    public ReportService(AppointmentRepo appointmentRepo, PrescriptionRepo prescriptionRepo,
            PatientBillRepo patientBillRepo, PatientRepo patientRepo, DoctorRepo doctorRepo,
            MedicineRepo medicineRepo) {
        this.appointmentRepo = appointmentRepo;
        this.prescriptionRepo = prescriptionRepo;
        this.patientBillRepo = patientBillRepo;
        this.patientRepo = patientRepo;
        this.doctorRepo = doctorRepo;
        this.medicineRepo = medicineRepo;
    }

    public Map<String, Long> operationalSummary() {
        Map<String, Long> summary = new LinkedHashMap<>();
        summary.put("Patients", patientRepo.count());
        summary.put("Doctors", doctorRepo.count());
        summary.put("Pending Appointments", appointmentRepo.countByStatus(AppointmentStatus.PENDING));
        summary.put("Confirmed Appointments", appointmentRepo.countByStatus(AppointmentStatus.CONFIRMED));
        summary.put("Completed Appointments", appointmentRepo.countByStatus(AppointmentStatus.COMPLETED));
        summary.put("Issued Prescriptions", prescriptionRepo.countByStatus(PrescriptionStatus.ISSUED)
                + prescriptionRepo.countByStatusIsNull());
        summary.put("Dispensed Prescriptions", prescriptionRepo.countByStatus(PrescriptionStatus.DISPENSED));
        summary.put("Pending Bills", patientBillRepo.countByStatus(BillStatus.PENDING)
                + patientBillRepo.countByStatusIsNull());
        summary.put("Paid Bills", patientBillRepo.countByStatus(BillStatus.PAID));
        summary.put("Inventory Items", medicineRepo.count());
        return summary;
    }
}
