package com.healthsync.modules.clinical.repository;

import com.healthsync.modules.clinical.entity.Appointment;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    @Query("select count(a) > 0 from Appointment a where a.doctor.id = :doctorId "
            + "and a.status not in :excludedStatuses and (:excludeId is null or a.id <> :excludeId) "
            + "and a.startTime < :endTime and a.endTime > :startTime")
    boolean hasConflict(@Param("doctorId") UUID doctorId,
                        @Param("startTime") LocalDateTime startTime,
                        @Param("endTime") LocalDateTime endTime,
                        @Param("excludedStatuses") List<Appointment.Status> excludedStatuses,
                        @Param("excludeId") UUID excludeId);

    List<Appointment> findByPatientIdOrderByStartTimeDesc(UUID patientId);

    List<Appointment> findByDoctorIdAndStartTimeBetween(UUID doctorId, LocalDateTime start, LocalDateTime end);

    List<Appointment> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);

    long countByStartTimeBetween(LocalDateTime start, LocalDateTime end);

    long countByDepartmentId(UUID departmentId);

    @Query("select count(distinct a.patient.id) from Appointment a where a.department.id = :departmentId")
    long countDistinctPatientsByDepartmentId(@Param("departmentId") UUID departmentId);
}
