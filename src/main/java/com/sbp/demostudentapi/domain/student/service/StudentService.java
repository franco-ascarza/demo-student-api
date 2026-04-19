package com.sbp.demostudentapi.domain.student.service;

import com.sbp.demostudentapi.domain.student.model.Student;
import com.sbp.demostudentapi.domain.student.port.in.CreateStudentUseCase;
import com.sbp.demostudentapi.domain.student.port.in.ListStudentsUseCase;
import com.sbp.demostudentapi.domain.student.port.out.LoadStudentsPort;
import com.sbp.demostudentapi.domain.student.port.out.SaveStudentPort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class StudentService implements CreateStudentUseCase, ListStudentsUseCase {

    private final SaveStudentPort saveStudentPort;
    private final LoadStudentsPort loadStudentsPort;

    public StudentService(SaveStudentPort saveStudentPort, LoadStudentsPort loadStudentsPort) {
        this.saveStudentPort = saveStudentPort;
        this.loadStudentsPort = loadStudentsPort;
    }

    @Override
    public Mono<Student> create(Student student) {
        return saveStudentPort.save(student);
    }

    @Override
    public Flux<Student> listAll() {
        return loadStudentsPort.findAll();
    }

    @Override
    public Flux<Student> listActiveStudents() {
        return loadStudentsPort.findActiveStudents();
    }
}