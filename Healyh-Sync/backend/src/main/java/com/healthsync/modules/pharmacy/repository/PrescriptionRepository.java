package com.healthsync.modules.pharmacy.repository;

import com.healthsync.modules.pharmacy.entity.Prescription;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionRepository extends JpaRepository<Prescription, UUID> {

    boolean existsByPrescriptionNumber(String prescriptionNumber);
}
