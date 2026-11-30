package com.healthsync.modules.inpatient.entity;

import com.healthsync.common.BaseEntity;
import com.healthsync.modules.clinical.entity.Doctor;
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
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "admissions", indexes = {
        @Index(name = "idx_admission_number", columnList = "admission_number", unique = true),
        @Index(name = "idx_admission_patient", columnList = "patient_id"),
        @Index(name = "idx_admission_bed", columnList = "bed_id"),
        @Index(name = "idx_admission_status", columnList = "status")
})
public class Admission extends BaseEntity {

    public enum Status {
        ACTIVE, DISCHARGED, CANCELLED
    }

    @Column(name = "admission_number", nullable = false, unique = true, length = 40)
    private String admissionNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false, foreignKey = @ForeignKey(name = "fk_admission_patient"))
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bed_id", nullable = false, foreignKey = @ForeignKey(name = "fk_admission_bed"))
    private HospitalBed bed;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", foreignKey = @ForeignKey(name = "fk_admission_doctor"))
    private Doctor doctor;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private Status status = Status.ACTIVE;

    @Column(name = "admitted_at", nullable = false)
    private LocalDateTime admittedAt;

    @Column(name = "reason", columnDefinition = "text")
    private String reason;

    @Column(name = "notes", columnDefinition = "text")
    private String notes;
}
