package com.sbp.demostudentapi.domain.student.port.in;

import com.sbp.demostudentapi.domain.student.model.Student;
import reactor.core.publisher.Flux;

public interface ListStudentsUseCase {
    Flux<Student> listAll();
    Flux<Student> listActiveStudents();
}