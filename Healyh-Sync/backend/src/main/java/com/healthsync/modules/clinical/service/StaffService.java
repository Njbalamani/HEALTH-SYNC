package com.healthsync.modules.clinical.service;

import com.healthsync.common.ApiException;
import com.healthsync.modules.clinical.entity.Staff;
import com.healthsync.modules.clinical.entity.StaffLeave;
import com.healthsync.modules.clinical.entity.StaffShift;
import com.healthsync.modules.clinical.entity.WorkSchedule;
import com.healthsync.modules.clinical.repository.DepartmentRepository;
import com.healthsync.modules.clinical.repository.DoctorRepository;
import com.healthsync.modules.clinical.repository.StaffLeaveRepository;
import com.healthsync.modules.clinical.repository.StaffRepository;
import com.healthsync.modules.clinical.repository.StaffShiftRepository;
import com.healthsync.modules.clinical.repository.WorkScheduleRepository;
import com.healthsync.modules.identity.entity.Role;
import com.healthsync.modules.identity.repository.UserRepository;
import com.healthsync.security.SecurityUtils;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final StaffRepository staffRepository;
    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final WorkScheduleRepository workScheduleRepository;
    private final StaffShiftRepository staffShiftRepository;
    private final StaffLeaveRepository staffLeaveRepository;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public List<Map<String, Object>> list() {
        return staffRepository.findAll().stream().map(this::toMap).toList();
    }

    @Transactional
    public Map<String, Object> create(Map<String, Object> body) {
        requireManager();
        Staff staff = new Staff();
        apply(staff, body);
        return toMap(staffRepository.save(staff));
    }

    @Transactional
    public Map<String, Object> update(UUID id, Map<String, Object> body) {
        requireManager();
        Staff staff = staffRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Staff member not found"));
        apply(staff, body);
        return toMap(staffRepository.save(staff));
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> schedules() {
        return workScheduleRepository.findAll().stream().map(schedule -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", schedule.getId());
            map.put("staffId", schedule.getStaff() == null ? null : schedule.getStaff().getId());
            map.put("doctorId", schedule.getDoctor() == null ? null : schedule.getDoctor().getId());
            map.put("dayOfWeek", schedule.getDayOfWeek().name());
            map.put("startTime", schedule.getStartTime().toString());
            map.put("endTime", schedule.getEndTime().toString());
            map.put("active", schedule.isActive());
            return map;
        }).toList();
    }

    @Transactional
    public Map<String, Object> createSchedule(Map<String, Object> body) {
        requireManager();
        WorkSchedule schedule = new WorkSchedule();
        Object staffId = body.get("staffId");
        if (staffId != null) {
            schedule.setStaff(staffRepository.findById(uuid(staffId))
                    .orElseThrow(() -> ApiException.notFound("Staff member not found")));
        }
        Object doctorId = body.get("doctorId");
        if (doctorId != null) {
            schedule.setDoctor(doctorRepository.findById(uuid(doctorId))
                    .orElseThrow(() -> ApiException.notFound("Doctor not found")));
        }
        schedule.setDayOfWeek(DayOfWeek.valueOf(string(body, "dayOfWeek")));
        schedule.setStartTime(LocalTime.parse(string(body, "startTime")));
        schedule.setEndTime(LocalTime.parse(string(body, "endTime")));
        Object effectiveFrom = body.get("effectiveFrom");
        Object effectiveTo = body.get("effectiveTo");
        if (effectiveFrom != null) {
            schedule.setEffectiveFrom(LocalDate.parse(effectiveFrom.toString()));
        }
        if (effectiveTo != null) {
            schedule.setEffectiveTo(LocalDate.parse(effectiveTo.toString()));
        }
        WorkSchedule saved = workScheduleRepository.save(schedule);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", saved.getId());
        map.put("dayOfWeek", saved.getDayOfWeek().name());
        map.put("startTime", saved.getStartTime().toString());
        map.put("endTime", saved.getEndTime().toString());
        return map;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> shifts(UUID staffId, LocalDate from, LocalDate to) {
        return staffShiftRepository.findByStaffIdAndShiftDateBetween(staffId, from, to).stream().map(shift -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", shift.getId());
            map.put("staffId", shift.getStaff().getId());
            map.put("shiftDate", shift.getShiftDate());
            map.put("shiftType", shift.getShiftType().name());
            map.put("startTime", shift.getStartTime().toString());
            map.put("endTime", shift.getEndTime().toString());
            return map;
        }).toList();
    }

    @Transactional
    public Map<String, Object> createShift(Map<String, Object> body) {
        requireManager();
        StaffShift shift = new StaffShift();
        shift.setStaff(staffRepository.findById(uuid(body.get("staffId")))
                .orElseThrow(() -> ApiException.notFound("Staff member not found")));
        shift.setShiftDate(LocalDate.parse(string(body, "shiftDate")));
        shift.setShiftType(StaffShift.ShiftType.valueOf(string(body, "shiftType")));
        shift.setStartTime(LocalTime.parse(string(body, "startTime")));
        shift.setEndTime(LocalTime.parse(string(body, "endTime")));
        shift.setNotes((String) body.get("notes"));
        StaffShift saved = staffShiftRepository.save(shift);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", saved.getId());
        map.put("staffId", saved.getStaff().getId());
        map.put("shiftType", saved.getShiftType().name());
        return map;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> leaves() {
        return staffLeaveRepository.findAll().stream().map(leave -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", leave.getId());
            map.put("staffId", leave.getStaff().getId());
            map.put("leaveType", leave.getLeaveType());
            map.put("startDate", leave.getStartDate());
            map.put("endDate", leave.getEndDate());
            map.put("status", leave.getStatus().name());
            return map;
        }).toList();
    }

    @Transactional
    public Map<String, Object> createLeave(Map<String, Object> body) {
        StaffLeave leave = new StaffLeave();
        leave.setStaff(staffRepository.findById(uuid(body.get("staffId")))
                .orElseThrow(() -> ApiException.notFound("Staff member not found")));
        leave.setLeaveType(string(body, "leaveType"));
        leave.setStartDate(LocalDate.parse(string(body, "startDate")));
        leave.setEndDate(LocalDate.parse(string(body, "endDate")));
        leave.setReason((String) body.get("reason"));
        StaffLeave saved = staffLeaveRepository.save(leave);
        return Map.of("id", saved.getId(), "status", saved.getStatus().name());
    }

    @Transactional
    public Map<String, Object> approveLeave(UUID id, String status) {
        requireManager();
        StaffLeave leave = staffLeaveRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Leave request not found"));
        leave.setStatus(StaffLeave.LeaveStatus.valueOf(status));
        leave.setApprovedBy(securityUtils.currentUserId());
        staffLeaveRepository.save(leave);
        return Map.of("id", leave.getId(), "status", leave.getStatus().name());
    }

    private void requireManager() {
        securityUtils.requireAnyRole(Role.SUPER_ADMIN, Role.HOSPITAL_ADMIN, Role.NURSE);
    }

    private void apply(Staff staff, Map<String, Object> body) {
        Object departmentId = body.get("departmentId");
        if (departmentId != null) {
            staff.setDepartment(departmentRepository.findById(uuid(departmentId))
                    .orElseThrow(() -> ApiException.notFound("Department not found")));
        }
        Object userId = body.get("userId");
        if (userId != null) {
            staff.setUser(userRepository.findById(uuid(userId))
                    .orElseThrow(() -> ApiException.notFound("User not found")));
        }
        staff.setFirstName(string(body, "firstName"));
        staff.setLastName(string(body, "lastName"));
        staff.setEmail((String) body.get("email"));
        staff.setPhone((String) body.get("phone"));
        staff.setStaffType(Staff.StaffType.valueOf(string(body, "staffType")));
        staff.setJobTitle((String) body.get("jobTitle"));
        Object availability = body.get("availabilityStatus");
        if (availability != null) {
            staff.setAvailabilityStatus(Staff.AvailabilityStatus.valueOf(availability.toString()));
        }
        staff.setActive(!Boolean.FALSE.equals(body.get("active")));
    }

    private Map<String, Object> toMap(Staff staff) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", staff.getId());
        map.put("firstName", staff.getFirstName());
        map.put("lastName", staff.getLastName());
        map.put("email", staff.getEmail());
        map.put("staffType", staff.getStaffType().name());
        map.put("availabilityStatus", staff.getAvailabilityStatus().name());
        map.put("jobTitle", staff.getJobTitle());
        map.put("departmentId", staff.getDepartment() == null ? null : staff.getDepartment().getId());
        map.put("active", staff.isActive());
        return map;
    }

    private UUID uuid(Object value) {
        try {
            return UUID.fromString(value.toString());
        } catch (IllegalArgumentException exception) {
            throw ApiException.badRequest("Invalid UUID value");
        }
    }

    private String string(Map<String, Object> body, String key) {
        Object value = body.get(key);
        if (value == null || value.toString().isBlank()) {
            throw ApiException.badRequest(key + " is required");
        }
        return value.toString();
    }
}
