package com.healthsync.modules.billing.entity;

import com.healthsync.common.BaseEntity;
import com.healthsync.modules.patient.entity.Patient;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "insurance_policies", indexes = {
        @Index(name = "idx_policy_number", columnList = "policy_number", unique = true),
        @Index(name = "idx_policy_patient", columnList = "patient_id"),
        @Index(name = "idx_policy_active", columnList = "active")
})
public class InsurancePolicy extends BaseEntity {

    @Column(name = "policy_number", nullable = false, unique = true, length = 50)
    private String policyNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false, foreignKey = @ForeignKey(name = "fk_policy_patient"))
    private Patient patient;

    @Column(name = "provider_name", nullable = false, length = 150)
    private String providerName;

    @Column(name = "plan_name", length = 150)
    private String planName;

    @Column(name = "group_number", length = 80)
    private String groupNumber;

    @Column(name = "coverage_amount", precision = 14, scale = 2)
    private BigDecimal coverageAmount;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "active", nullable = false)
    private boolean active = true;
}
