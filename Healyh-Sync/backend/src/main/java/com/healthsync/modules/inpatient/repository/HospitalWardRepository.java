package com.healthsync.modules.inpatient.repository;

import com.healthsync.modules.inpatient.entity.HospitalWard;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HospitalWardRepository extends JpaRepository<HospitalWard, UUID> {

    boolean existsByCode(String code);
}
