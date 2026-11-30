package com.healthsync.modules.analytics.service;

import com.healthsync.modules.analytics.dto.AnalyticsSummary;
import com.healthsync.modules.billing.repository.PaymentRepository;
import com.healthsync.modules.clinical.repository.AppointmentRepository;
import com.healthsync.modules.clinical.repository.DepartmentRepository;
import com.healthsync.modules.clinical.repository.DoctorRepository;
import com.healthsync.modules.inpatient.repository.AdmissionRepository;
import com.healthsync.modules.inpatient.repository.HospitalBedRepository;
import com.healthsync.modules.laboratory.repository.LaboratoryTestRequestRepository;
import com.healthsync.modules.patient.repository.PatientRepository;
import com.healthsync.modules.pharmacy.repository.PharmacyInventoryRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final HospitalBedRepository bedRepository;
    private final AdmissionRepository admissionRepository;
    private final PharmacyInventoryRepository inventoryRepository;
    private final LaboratoryTestRequestRepository labRequestRepository;
    private final PaymentRepository paymentRepository;

    @Transactional(readOnly = true)
    public AnalyticsSummary summary() {
        LocalDate today = LocalDate.now();
        LocalDateTime dayStart = today.atStartOfDay();
        LocalDateTime dayEnd = today.plusDays(1).atStartOfDay();
        Instant startInstant = dayStart.toInstant(ZoneOffset.UTC);
        Instant endInstant = dayEnd.toInstant(ZoneOffset.UTC);

        long totalBeds = bedRepository.countByActiveTrue();
        long occupiedBeds = bedRepository.countByStatus(com.healthsync.modules.inpatient.entity.HospitalBed.BedStatus.OCCUPIED);
        double occupancy = totalBeds == 0 ? 0 : Math.round((occupiedBeds * 10000.0) / totalBeds) / 100.0;
        BigDecimal revenue = paymentRepository.sumCapturedBetween(
                com.healthsync.modules.billing.entity.Payment.Status.CAPTURED, startInstant, endInstant);

        List<AnalyticsSummary.DepartmentStat> departmentStats = departmentRepository.findAll().stream()
                .map(department -> new AnalyticsSummary.DepartmentStat(department.getName(),
                        appointmentRepository.countDistinctPatientsByDepartmentId(department.getId()),
                        appointmentRepository.countByDepartmentId(department.getId())))
                .toList();

        return new AnalyticsSummary(
                patientRepository.count(),
                appointmentRepository.countByStartTimeBetween(dayStart, dayEnd),
                doctorRepository.countByAvailableTrue(),
                occupancy,
                inventoryRepository.count(),
                labRequestRepository.countByRequestedAtBetween(startInstant, endInstant),
                revenue == null ? BigDecimal.ZERO : revenue,
                departmentStats,
                inventoryRepository.countReorderAlerts(),
                admissionRepository.countByStatus(
                        com.healthsync.modules.inpatient.entity.Admission.Status.ACTIVE));
    }
}
