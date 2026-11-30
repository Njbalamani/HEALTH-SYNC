package com.healthsync.modules.pharmacy.repository;

import com.healthsync.modules.pharmacy.entity.MedicineCategory;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineCategoryRepository extends JpaRepository<MedicineCategory, UUID> {

    boolean existsByCode(String code);

    Optional<MedicineCategory> findByCode(String code);
}
