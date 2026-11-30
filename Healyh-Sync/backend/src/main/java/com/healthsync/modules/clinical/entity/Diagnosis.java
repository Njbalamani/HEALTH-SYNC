package com.healthsync.modules.clinical.entity;

import com.healthsync.common.BaseEntity;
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
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "diagnoses", indexes = {
        @Index(name = "idx_diagnosis_record", columnList = "medical_record_id"),
        @Index(name = "idx_diagnosis_patient", columnList = "patient_id"),
        @Index(name = "idx_diagnosis_code", columnList = "code")
})
public class Diagnosis extends BaseEntity {

    public enum Status {
        SUSPECTED, CONFIRMED, RESOLVED, RULED_OUT
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medical_record_id", nullable = false, foreignKey = @ForeignKey(name = "fk_diagnosis_record"))
    private MedicalRecord medicalRecord;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false, foreignKey = @ForeignKey(name = "fk_diagnosis_patient"))
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "diagnosed_by", foreignKey = @ForeignKey(name = "fk_diagnosis_doctor"))
    private User diagnosedBy;

    @Column(name = "code", length = 40)
    private String code;

    @Column(name = "description", nullable = false, columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private Status status = Status.SUSPECTED;

    @Column(name = "diagnosed_at", nullable = false)
    private LocalDateTime diagnosedAt;
}
