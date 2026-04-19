package com.sbp.demostudentapi.application.student.mapper;

import com.sbp.demostudentapi.application.student.dto.StudentRequest;
import com.sbp.demostudentapi.application.student.dto.StudentResponse;
import com.sbp.demostudentapi.domain.student.model.Student;

public class StudentDtoMapper {
    public static Student toDomain(StudentRequest studentRequest) {
        var status = Student.Status.valueOf(studentRequest.status());
        return new Student(studentRequest.id(), studentRequest.name(), studentRequest.surname(), status, studentRequest.age());
    }

    public static StudentResponse toResponse(Student student) {
        return new StudentResponse(student.getId(), student.getName(), student.getSurname(), student.getStatus().name(), student.getAge());
    }
}