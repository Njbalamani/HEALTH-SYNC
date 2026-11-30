package com.healthsync.modules.inpatient.entity;

import com.healthsync.common.BaseEntity;
import com.healthsync.modules.identity.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "discharges", indexes = {
        @Index(name = "idx_discharge_admission", columnList = "admission_id", unique = true),
        @Index(name = "idx_discharge_time", columnList = "discharged_at")
})
public class Discharge extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "admission_id", nullable = false, foreignKey = @ForeignKey(name = "fk_discharge_admission"))
    private Admission admission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "discharged_by", foreignKey = @ForeignKey(name = "fk_discharge_user"))
    private User dischargedBy;

    @Column(name = "discharged_at", nullable = false)
    private LocalDateTime dischargedAt;

    @Column(name = "discharge_summary", columnDefinition = "text")
    private String dischargeSummary;

    @Column(name = "follow_up_instructions", columnDefinition = "text")
    private String followUpInstructions;
}
