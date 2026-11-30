package com.healthsync.modules.clinical.entity;

import com.healthsync.common.BaseEntity;
import com.healthsync.common.EncryptedStringConverter;
import com.healthsync.modules.identity.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "staff", indexes = {
        @Index(name = "idx_staff_type", columnList = "staff_type"),
        @Index(name = "idx_staff_department", columnList = "department_id"),
        @Index(name = "idx_staff_active", columnList = "active")
})
public class Staff extends BaseEntity {

    public enum StaffType {
        NURSE, RECEPTIONIST, PHARMACIST, BILLING_OFFICER, TECHNICIAN, ADMINISTRATOR, OTHER
    }

    public enum AvailabilityStatus {
        AVAILABLE, ON_SHIFT, ON_LEAVE, OFF_DUTY
    }

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "fk_staff_user"))
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", foreignKey = @ForeignKey(name = "fk_staff_department"))
    private Department department;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "email", length = 255)
    private String email;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(name = "phone", length = 512)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "staff_type", nullable = false, length = 40)
    private StaffType staffType;

    @Column(name = "job_title", length = 100)
    private String jobTitle;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false, length = 30)
    private AvailabilityStatus availabilityStatus = AvailabilityStatus.AVAILABLE;

    @Column(name = "active", nullable = false)
    private boolean active = true;
}
