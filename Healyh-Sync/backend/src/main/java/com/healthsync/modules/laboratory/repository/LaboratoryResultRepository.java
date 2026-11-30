package com.healthsync.modules.laboratory.repository;

import com.healthsync.modules.laboratory.entity.LaboratoryResult;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LaboratoryResultRepository extends JpaRepository<LaboratoryResult, UUID> {

    List<LaboratoryResult> findByStatus(LaboratoryResult.ResultStatus status);

    List<LaboratoryResult> findByRequestPatientIdOrderByCreatedAtDesc(UUID patientId);

    Optional<LaboratoryResult> findByRequestId(UUID requestId);
}
