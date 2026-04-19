package com.sbp.demostudentapi.common.exception;

public class RedundantStudentException extends RuntimeException {
    private final String studentId;
    private String message;

    public RedundantStudentException(String studentId, String message) {
        super(message);
        this.studentId = studentId;
    }

    public String getStudentId() {
        return studentId;
    }
}
