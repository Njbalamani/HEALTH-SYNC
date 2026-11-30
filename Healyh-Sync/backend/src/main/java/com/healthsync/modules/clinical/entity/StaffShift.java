package com.healthsync.modules.clinical.entity;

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
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "staff_shifts", indexes = {
        @Index(name = "idx_shift_staff_date", columnList = "staff_id, shift_date")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_shift_staff_date_type", columnNames = {"staff_id", "shift_date", "shift_type"})
})
public class StaffShift extends BaseEntity {

    public enum ShiftType {
        MORNING, AFTERNOON, EVENING, NIGHT, ON_CALL
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "staff_id", nullable = false, foreignKey = @ForeignKey(name = "fk_shift_staff"))
    private Staff staff;

    @Column(name = "shift_date", nullable = false)
    private LocalDate shiftDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "shift_type", nullable = false, length = 20)
    private ShiftType shiftType;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "assigned_by", length = 36)
    private UUID assignedBy;

    @Column(name = "notes", columnDefinition = "text")
    private String notes;
}
