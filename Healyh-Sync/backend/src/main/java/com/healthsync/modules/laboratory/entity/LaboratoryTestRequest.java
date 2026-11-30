package com.healthsync.modules.laboratory.entity;

import com.healthsync.common.BaseEntity;
import com.healthsync.modules.clinical.entity.Department;
import com.healthsync.modules.clinical.entity.Doctor;
import com.healthsync.modules.identity.entity.User;
import com.healthsync.modules.patient.entity.Patient;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "laboratory_test_requests", indexes = {
        @Index(name = "idx_lab_request_number", columnList = "request_number", unique = true),
        @Index(name = "idx_lab_request_patient", columnList = "patient_id"),
        @Index(name = "idx_lab_request_status", columnList = "status"),
        @Index(name = "idx_lab_request_requested", columnList = "requested_at")
})
public class LaboratoryTestRequest extends BaseEntity {

    public enum Status {
        REQUESTED, SAMPLE_COLLECTED, IN_PROGRESS, RESULT_READY, APPROVED, CANCELLED
    }

    public enum Priority {
        ROUTINE, URGENT, STAT
    }

    @Column(name = "request_number", nullable = false, unique = true, length = 40)
    private String requestNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false, foreignKey = @ForeignKey(name = "fk_lab_request_patient"))
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", foreignKey = @ForeignKey(name = "fk_lab_request_doctor"))
    private Doctor doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", foreignKey = @ForeignKey(name = "fk_lab_request_department"))
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "test_id", nullable = false, foreignKey = @ForeignKey(name = "fk_lab_request_test"))
    private LaboratoryTest test;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by", foreignKey = @ForeignKey(name = "fk_lab_request_requester"))
    private User requestedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private Status status = Status.REQUESTED;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private Priority priority = Priority.ROUTINE;

    @Column(name = "sample_type", length = 80)
    private String sampleType;

    @Column(name = "sample_collected_at")
    private Instant sampleCollectedAt;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @Column(name = "notes", columnDefinition = "text")
    private String notes;
}
