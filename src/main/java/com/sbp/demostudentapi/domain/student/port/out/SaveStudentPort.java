package com.sbp.demostudentapi.domain.student.port.out;

import com.sbp.demostudentapi.domain.student.model.Student;
import reactor.core.publisher.Mono;

public interface SaveStudentPort {
    Mono<Student> save(Student student);
}