package com.healthsync.modules.clinical.repository;

import com.healthsync.modules.clinical.entity.StaffShift;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffShiftRepository extends JpaRepository<StaffShift, UUID> {

    List<StaffShift> findByStaffIdAndShiftDateBetween(UUID staffId, LocalDate start, LocalDate end);
}
