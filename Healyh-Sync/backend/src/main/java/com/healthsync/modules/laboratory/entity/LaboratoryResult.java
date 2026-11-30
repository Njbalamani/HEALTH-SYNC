package com.healthsync.modules.laboratory.entity;

import com.healthsync.common.BaseEntity;
import com.healthsync.modules.identity.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "laboratory_results", indexes = {
        @Index(name = "idx_lab_result_request", columnList = "request_id", unique = true),
        @Index(name = "idx_lab_result_status", columnList = "status")
})
public class LaboratoryResult extends BaseEntity {

    public enum ResultStatus {
        PRELIMINARY, FINAL, APPROVED, REJECTED
    }

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false, foreignKey = @ForeignKey(name = "fk_lab_result_request"))
    private LaboratoryTestRequest request;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entered_by", foreignKey = @ForeignKey(name = "fk_lab_result_entered_by"))
    private User enteredBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by", foreignKey = @ForeignKey(name = "fk_lab_result_approved_by"))
    private User approvedBy;

    @Column(name = "result_value", nullable = false, columnDefinition = "text")
    private String resultValue;

    @Column(name = "reference_range", length = 200)
    private String referenceRange;

    @Column(name = "interpretation", columnDefinition = "text")
    private String interpretation;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ResultStatus status = ResultStatus.PRELIMINARY;

    @Column(name = "entered_at", nullable = false)
    private Instant enteredAt;

    @Column(name = "approved_at")
    private Instant approvedAt;
}
