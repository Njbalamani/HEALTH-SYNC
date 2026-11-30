package com.healthsync.modules.laboratory.repository;

import com.healthsync.modules.laboratory.entity.LaboratoryTest;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LaboratoryTestRepository extends JpaRepository<LaboratoryTest, UUID> {

    boolean existsByCode(String code);
}
