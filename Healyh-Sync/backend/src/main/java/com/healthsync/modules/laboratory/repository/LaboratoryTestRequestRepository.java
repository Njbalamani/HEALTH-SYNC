package com.healthsync.modules.laboratory.repository;

import com.healthsync.modules.laboratory.entity.LaboratoryTestRequest;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LaboratoryTestRequestRepository extends JpaRepository<LaboratoryTestRequest, UUID> {

    boolean existsByRequestNumber(String requestNumber);

    List<LaboratoryTestRequest> findByPatientIdOrderByRequestedAtDesc(UUID patientId);

    long countByRequestedAtBetween(Instant start, Instant end);

    long countByStatus(LaboratoryTestRequest.Status status);
}
