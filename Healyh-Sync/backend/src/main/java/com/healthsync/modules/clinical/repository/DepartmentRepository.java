package com.healthsync.modules.clinical.repository;

import com.healthsync.modules.clinical.entity.Department;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, UUID> {

    boolean existsByCode(String code);
}
