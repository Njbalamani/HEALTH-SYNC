package com.healthsync.modules.pharmacy.entity;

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
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "prescriptions", indexes = {
        @Index(name = "idx_prescription_number", columnList = "prescription_number", unique = true),
        @Index(name = "idx_prescription_patient", columnList = "patient_id"),
        @Index(name = "idx_prescription_status", columnList = "status")
})
public class Prescription extends BaseEntity {

    public enum Status {
        ACTIVE, PARTIALLY_DISPENSED, DISPENSED, CANCELLED, EXPIRED
    }

    @Column(name = "prescription_number", nullable = false, unique = true, length = 40)
    private String prescriptionNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false, foreignKey = @ForeignKey(name = "fk_prescription_patient"))
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", foreignKey = @ForeignKey(name = "fk_prescription_doctor"))
    private Doctor doctor;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private Status status = Status.ACTIVE;

    @Column(name = "instructions", columnDefinition = "text")
    private String instructions;

    @Column(name = "prescribed_at", nullable = false)
    private Instant prescribedAt;
}
