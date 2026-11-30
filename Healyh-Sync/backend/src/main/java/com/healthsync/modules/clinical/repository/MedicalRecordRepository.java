package com.healthsync.modules.clinical.repository;

import com.healthsync.modules.clinical.entity.MedicalRecord;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, UUID> {

    List<MedicalRecord> findByPatientIdOrderByVisitDateDesc(UUID patientId);
}
