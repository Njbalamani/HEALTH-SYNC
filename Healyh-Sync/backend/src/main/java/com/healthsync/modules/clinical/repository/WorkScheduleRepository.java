package com.healthsync.modules.clinical.repository;

import com.healthsync.modules.clinical.entity.WorkSchedule;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkScheduleRepository extends JpaRepository<WorkSchedule, UUID> {

    List<WorkSchedule> findByDoctorId(UUID doctorId);

    List<WorkSchedule> findByStaffId(UUID staffId);
}
