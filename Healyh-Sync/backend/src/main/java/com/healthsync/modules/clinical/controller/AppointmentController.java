package com.healthsync.modules.clinical.controller;

import com.healthsync.common.ApiResponse;
import com.healthsync.modules.clinical.dto.AppointmentRequest;
import com.healthsync.modules.clinical.dto.AppointmentResponse;
import com.healthsync.modules.clinical.entity.Appointment;
import com.healthsync.modules.clinical.service.AppointmentService;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @GetMapping
    public ApiResponse<List<AppointmentResponse>> list(
            @RequestParam(required = false) UUID patientId,
            @RequestParam(required = false) UUID doctorId,
            @RequestParam(required = false) LocalDateTime from,
            @RequestParam(required = false) LocalDateTime to) {
        return ApiResponse.ok(appointmentService.list(patientId, doctorId, from, to));
    }

    @GetMapping("/{id}")
    public ApiResponse<AppointmentResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(appointmentService.get(id));
    }

    @PostMapping
    public ApiResponse<AppointmentResponse> create(@Valid @RequestBody AppointmentRequest request) {
        return ApiResponse.created(appointmentService.create(request));
    }

    @PatchMapping("/{id}/reschedule")
    public ApiResponse<AppointmentResponse> reschedule(@PathVariable UUID id,
                                                       @Valid @RequestBody AppointmentRequest request) {
        return ApiResponse.ok("Appointment rescheduled", appointmentService.reschedule(id, request));
    }

    @PatchMapping("/{id}/cancel")
    public ApiResponse<AppointmentResponse> cancel(@PathVariable UUID id,
                                                   @RequestParam(required = false) String reason) {
        return ApiResponse.ok("Appointment cancelled", appointmentService.cancel(id, reason));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<AppointmentResponse> status(@PathVariable UUID id, @RequestParam Appointment.Status status) {
        return ApiResponse.ok("Status updated", appointmentService.updateStatus(id, status));
    }
}
