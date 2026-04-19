package com.sbp.demostudentapi.common.exception;

import java.util.List;

public record ValidationErrorResponse(
        String message,
        List<FieldErrorItem> errors
) {
    public record FieldErrorItem(
            String field,
            String message,
            Object rejectedValue
    ) {}
}
