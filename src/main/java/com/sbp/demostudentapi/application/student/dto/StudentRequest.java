package com.sbp.demostudentapi.application.student.dto;

import jakarta.validation.constraints.*;

public record StudentRequest(
        @NotBlank @Size(max = 100) String id,
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 100) String surname,
        @NotNull @Pattern(regexp = "ACTIVE|INACTIVE") String status,
        @Min(0) @Max(150) int age
) {}