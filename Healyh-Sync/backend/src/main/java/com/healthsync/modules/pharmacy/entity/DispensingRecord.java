package com.healthsync.modules.pharmacy.entity;

import com.healthsync.common.BaseEntity;
import com.healthsync.modules.identity.entity.User;
import com.healthsync.modules.patient.entity.Patient;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "dispensing_records", indexes = {
        @Index(name = "idx_dispensing_prescription", columnList = "prescription_id"),
        @Index(name = "idx_dispensing_patient", columnList = "patient_id"),
        @Index(name = "idx_dispensing_time", columnList = "dispensed_at")
})
public class DispensingRecord extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prescription_id", nullable = false, foreignKey = @ForeignKey(name = "fk_dispensing_prescription"))
    private Prescription prescription;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inventory_id", nullable = false, foreignKey = @ForeignKey(name = "fk_dispensing_inventory"))
    private PharmacyInventory inventory;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false, foreignKey = @ForeignKey(name = "fk_dispensing_patient"))
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dispensed_by", foreignKey = @ForeignKey(name = "fk_dispensing_user"))
    private User dispensedBy;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "dispensed_at", nullable = false)
    private Instant dispensedAt;
}
