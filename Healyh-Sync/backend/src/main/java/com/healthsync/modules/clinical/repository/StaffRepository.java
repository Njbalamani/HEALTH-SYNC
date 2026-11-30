package com.healthsync.modules.clinical.repository;

import com.healthsync.modules.clinical.entity.Staff;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffRepository extends JpaRepository<Staff, UUID> {

    long countByActiveTrue();
}
