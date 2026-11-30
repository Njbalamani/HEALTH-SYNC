package com.healthsync.modules.billing.repository;

import com.healthsync.modules.billing.entity.InsuranceClaim;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InsuranceClaimRepository extends JpaRepository<InsuranceClaim, UUID> {

    boolean existsByClaimNumber(String claimNumber);

    List<InsuranceClaim> findByPolicyPatientIdOrderByCreatedAtDesc(UUID patientId);
}
