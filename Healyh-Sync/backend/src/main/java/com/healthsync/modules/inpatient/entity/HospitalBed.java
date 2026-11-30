package com.healthsync.modules.inpatient.entity;

import com.healthsync.common.BaseEntity;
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
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "hospital_beds", indexes = {
        @Index(name = "idx_bed_ward", columnList = "ward_id"),
        @Index(name = "idx_bed_status", columnList = "status")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_bed_ward_number", columnNames = {"ward_id", "bed_number"})
})
public class HospitalBed extends BaseEntity {

    public enum BedStatus {
        AVAILABLE, OCCUPIED, RESERVED, MAINTENANCE
    }

    public enum BedType {
        STANDARD, PRIVATE, SEMI_PRIVATE, ICU, EMERGENCY, PEDIATRIC, MATERNITY
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ward_id", nullable = false, foreignKey = @ForeignKey(name = "fk_bed_ward"))
    private HospitalWard ward;

    @Column(name = "bed_number", nullable = false, length = 30)
    private String bedNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "bed_type", nullable = false, length = 30)
    private BedType bedType = BedType.STANDARD;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private BedStatus status = BedStatus.AVAILABLE;

    @Column(name = "active", nullable = false)
    private boolean active = true;
}
