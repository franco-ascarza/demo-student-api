package com.sbp.demostudentapi.application.student.dto;

public record StudentResponse(
        String id,
        String name,
        String surname,
        String status,
        int age
) {}