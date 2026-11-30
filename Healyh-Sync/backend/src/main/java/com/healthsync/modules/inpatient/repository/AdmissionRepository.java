package com.healthsync.modules.inpatient.repository;

import com.healthsync.modules.inpatient.entity.Admission;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdmissionRepository extends JpaRepository<Admission, UUID> {

    boolean existsByAdmissionNumber(String admissionNumber);

    List<Admission> findByPatientIdOrderByAdmittedAtDesc(UUID patientId);

    Optional<Admission> findFirstByBedIdAndStatusOrderByAdmittedAtDesc(UUID bedId, Admission.Status status);

    long countByStatus(Admission.Status status);
}
