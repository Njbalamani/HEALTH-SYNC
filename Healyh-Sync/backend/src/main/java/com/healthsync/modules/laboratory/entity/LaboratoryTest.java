package com.healthsync.modules.laboratory.entity;

import com.healthsync.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "laboratory_tests", indexes = {
        @Index(name = "idx_lab_test_code", columnList = "code", unique = true),
        @Index(name = "idx_lab_test_category", columnList = "category")
})
public class LaboratoryTest extends BaseEntity {

    @Column(name = "code", nullable = false, unique = true, length = 40)
    private String code;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "category", nullable = false, length = 100)
    private String category;

    @Column(name = "sample_type", length = 80)
    private String sampleType;

    @Column(name = "price", precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "turnaround_hours")
    private Integer turnaroundHours;

    @Column(name = "active", nullable = false)
    private boolean active = true;
}
