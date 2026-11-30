package com.healthsync.modules.patient.repository;

import com.healthsync.modules.patient.entity.Patient;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, UUID> {

    Optional<Patient> findByMrn(String mrn);

    boolean existsByMrn(String mrn);

    @Query("select p from Patient p where lower(p.firstName) like lower(concat('%', :term, '%')) "
            + "or lower(p.lastName) like lower(concat('%', :term, '%')) or p.mrn like concat('%', :term, '%')")
    Page<Patient> search(@Param("term") String term, Pageable pageable);
}
