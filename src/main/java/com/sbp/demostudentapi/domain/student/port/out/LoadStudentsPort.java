package com.sbp.demostudentapi.domain.student.port.out;

import com.sbp.demostudentapi.domain.student.model.Student;
import reactor.core.publisher.Flux;

public interface LoadStudentsPort {
    Flux<Student> findAll();
    Flux<Student> findActiveStudents();
}