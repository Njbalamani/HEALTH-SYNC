package com.healthsync.modules.inpatient.entity;

import com.healthsync.common.BaseEntity;
import com.healthsync.modules.clinical.entity.Department;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "hospital_wards", indexes = {
        @Index(name = "idx_ward_code", columnList = "code", unique = true),
        @Index(name = "idx_ward_department", columnList = "department_id")
})
public class HospitalWard extends BaseEntity {

    @Column(name = "code", nullable = false, unique = true, length = 30)
    private String code;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "floor", length = 30)
    private String floor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", foreignKey = @ForeignKey(name = "fk_ward_department"))
    private Department department;

    @Column(name = "capacity", nullable = false)
    private Integer capacity = 0;

    @Column(name = "active", nullable = false)
    private boolean active = true;
}
