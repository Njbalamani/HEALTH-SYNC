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
@Table(name = "medical_records", indexes = {
        @Index(name = "idx_medical_record_patient", columnList = "patient_id, visit_date"),
        @Index(name = "idx_medical_record_doctor", columnList = "doctor_id"),
        @Index(name = "idx_medical_record_type", columnList = "record_type")
})
public class MedicalRecord extends BaseEntity {

    public enum RecordType {
        ENCOUNTER, CLINICAL_NOTE, TREATMENT, OBSERVATION, FOLLOW_UP
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false, foreignKey = @ForeignKey(name = "fk_medical_record_patient"))
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", foreignKey = @ForeignKey(name = "fk_medical_record_doctor"))
    private Doctor doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", foreignKey = @ForeignKey(name = "fk_medical_record_department"))
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id", foreignKey = @ForeignKey(name = "fk_medical_record_appointment"))
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id", foreignKey = @ForeignKey(name = "fk_medical_record_creator"))
    private User createdByUser;

    @Enumerated(EnumType.STRING)
    @Column(name = "record_type", nullable = false, length = 30)
    private RecordType recordType = RecordType.ENCOUNTER;

    @Column(name = "visit_date", nullable = false)
    private LocalDateTime visitDate;

    @Column(name = "clinical_notes", columnDefinition = "text")
    private String clinicalNotes;

    @Column(name = "observations", columnDefinition = "text")
    private String observations;

    @Column(name = "treatment_plan", columnDefinition = "text")
    private String treatmentPlan;
}
