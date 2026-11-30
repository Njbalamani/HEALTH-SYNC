package com.healthsync.modules.inpatient.repository;

import com.healthsync.modules.inpatient.entity.Discharge;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DischargeRepository extends JpaRepository<Discharge, UUID> {

    Optional<Discharge> findByAdmissionId(UUID admissionId);
}
