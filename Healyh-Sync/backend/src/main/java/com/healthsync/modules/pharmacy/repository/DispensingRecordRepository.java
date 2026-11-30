package com.healthsync.modules.pharmacy.repository;

import com.healthsync.modules.pharmacy.entity.DispensingRecord;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DispensingRecordRepository extends JpaRepository<DispensingRecord, UUID> {

    List<DispensingRecord> findByPrescriptionId(UUID prescriptionId);

    List<DispensingRecord> findByPatientIdOrderByDispensedAtDesc(UUID patientId);
}
