package com.healthsync.modules.inpatient.repository;

import com.healthsync.modules.inpatient.entity.HospitalBed;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HospitalBedRepository extends JpaRepository<HospitalBed, UUID> {

    long countByStatus(HospitalBed.BedStatus status);

    long countByActiveTrue();

    List<HospitalBed> findByWardId(UUID wardId);

    long countByWardIdAndStatus(UUID wardId, HospitalBed.BedStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from HospitalBed b where b.id = :id")
    Optional<HospitalBed> findByIdForUpdate(@Param("id") UUID id);
}
