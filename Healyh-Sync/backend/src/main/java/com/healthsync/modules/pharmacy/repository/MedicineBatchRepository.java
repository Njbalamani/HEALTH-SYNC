package com.healthsync.modules.pharmacy.repository;

import com.healthsync.modules.pharmacy.entity.MedicineBatch;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineBatchRepository extends JpaRepository<MedicineBatch, UUID> {

    List<MedicineBatch> findByExpiryDateBefore(LocalDate date);

    List<MedicineBatch> findByInventoryIdOrderByExpiryDateAsc(UUID inventoryId);
}
