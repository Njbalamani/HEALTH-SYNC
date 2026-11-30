package com.healthsync.modules.clinical.repository;

import com.healthsync.modules.clinical.entity.StaffLeave;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffLeaveRepository extends JpaRepository<StaffLeave, UUID> {

    List<StaffLeave> findByStatus(com.healthsync.modules.clinical.entity.StaffLeave.LeaveStatus status);
}
