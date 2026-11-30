package com.healthsync.modules.billing.repository;

import com.healthsync.modules.billing.entity.InsurancePolicy;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InsurancePolicyRepository extends JpaRepository<InsurancePolicy, UUID> {

    boolean existsByPolicyNumber(String policyNumber);

    List<InsurancePolicy> findByPatientId(UUID patientId);
}
