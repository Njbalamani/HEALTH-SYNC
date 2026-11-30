package com.healthsync.modules.patient.entity;

import com.healthsync.common.BaseEntity;
import com.healthsync.common.EncryptedStringConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "patients", indexes = {
        @Index(name = "idx_patient_mrn", columnList = "mrn", unique = true),
        @Index(name = "idx_patient_name", columnList = "last_name, first_name"),
        @Index(name = "idx_patient_active", columnList = "active")
})
public class Patient extends BaseEntity {

    public enum Gender {
        MALE, FEMALE, OTHER, PREFER_NOT_TO_SAY
    }

    public enum BloodType {
        A_POSITIVE, A_NEGATIVE, B_POSITIVE, B_NEGATIVE, AB_POSITIVE, AB_NEGATIVE, O_POSITIVE, O_NEGATIVE, UNKNOWN
    }

    @Column(name = "mrn", nullable = false, unique = true, length = 30)
    private String mrn;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 30)
    private Gender gender;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(name = "national_id", length = 512)
    private String nationalId;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(name = "phone", length = 512)
    private String phone;

    @Column(name = "email", length = 255)
    private String email;

    @Column(name = "address_line", length = 255)
    private String addressLine;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "state", length = 100)
    private String state;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(name = "country", length = 100)
    private String country;

    @Column(name = "emergency_contact_name", length = 150)
    private String emergencyContactName;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(name = "emergency_contact_phone", length = 512)
    private String emergencyContactPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "blood_type", length = 20)
    private BloodType bloodType = BloodType.UNKNOWN;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "user_id", length = 36)
    private UUID userId;
}
