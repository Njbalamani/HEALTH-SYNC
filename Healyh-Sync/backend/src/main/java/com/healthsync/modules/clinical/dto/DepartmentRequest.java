package com.healthsync.modules.clinical.dto;

import jakarta.validation.constraints.NotBlank;

public record DepartmentRequest(@NotBlank String code, @NotBlank String name, String description, boolean active) {
}
