package com.hms.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hms.entity.BillStatus;
import com.hms.entity.PatientBill;
import com.hms.exception.BusinessException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.PatientBillRepo;

@Service
@Transactional(readOnly = true)
public class PatientBillService {
    private final PatientBillRepo patientBillRepo;

    public PatientBillService(PatientBillRepo patientBillRepo) {
        this.patientBillRepo = patientBillRepo;
    }

    @Transactional
    public PatientBill addPatientBill(PatientBill bill) {
        bill.setBillId(0);
        bill.setStatus(BillStatus.PENDING);
        recalculate(bill);
        return patientBillRepo.save(bill);
    }
    public List<PatientBill> getPatientBillList(int count) { return patientBillRepo.findTop5ByOrderByBillIdDesc(); }
    public PatientBill getPatientBillById(int id) {
        return patientBillRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Bill", id));
    }
    public List<PatientBill> getAllBills() { return patientBillRepo.findAll(); }
    public List<PatientBill> getBillsForPatient(String name) {
        return patientBillRepo.findByPrescriptionPatientPatientNameIgnoreCase(name);
    }
    @Transactional
    public PatientBill updatePatientBill(PatientBill submitted) {
        PatientBill current = getPatientBillById(submitted.getBillId());
        if (current.getStatus() != BillStatus.PENDING) throw new BusinessException("Only pending bills can be edited");
        current.setPrescription(submitted.getPrescription());
        current.setMedicineCost(submitted.getMedicineCost());
        current.setRoomCharge(submitted.getRoomCharge());
        current.setServiceCharge(submitted.getServiceCharge());
        current.setTestCharge(submitted.getTestCharge());
        recalculate(current);
        return patientBillRepo.save(current);
    }
    @Transactional
    public PatientBill pay(int id) {
        PatientBill bill = getPatientBillById(id);
        if (bill.getStatus() != BillStatus.PENDING) throw new BusinessException("Only pending bills can be paid");
        bill.setStatus(BillStatus.PAID);
        return patientBillRepo.save(bill);
    }
    @Transactional
    public void deletePatientBill(int id) {
        PatientBill bill = getPatientBillById(id);
        if (bill.getStatus() == BillStatus.PAID) throw new BusinessException("Paid bills cannot be deleted");
        bill.setStatus(BillStatus.CANCELLED);
        patientBillRepo.save(bill);
    }
    private void recalculate(PatientBill bill) {
        BigDecimal total = BigDecimal.valueOf(bill.getMedicineCost())
                .add(BigDecimal.valueOf(bill.getRoomCharge()))
                .add(BigDecimal.valueOf(bill.getServiceCharge()))
                .add(BigDecimal.valueOf(bill.getTestCharge())).setScale(2, RoundingMode.HALF_UP);
        bill.setTotalCost(total.doubleValue());
    }
}
