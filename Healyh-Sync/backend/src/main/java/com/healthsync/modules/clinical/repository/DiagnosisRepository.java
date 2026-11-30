package com.healthsync.modules.clinical.repository;

import com.healthsync.modules.clinical.entity.Diagnosis;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiagnosisRepository extends JpaRepository<Diagnosis, UUID> {

    List<Diagnosis> findByPatientIdOrderByDiagnosedAtDesc(UUID patientId);
}
