package com.sbp.demostudentapi.domain.student.port.in;

import com.sbp.demostudentapi.domain.student.model.Student;
import reactor.core.publisher.Mono;

public interface CreateStudentUseCase {
    Mono<Student> create(Student student);
}