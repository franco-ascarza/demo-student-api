package com.sbp.demostudentapi.adapters.in.web;

import com.sbp.demostudentapi.application.student.mapper.StudentDtoMapper;
import com.sbp.demostudentapi.application.student.dto.StudentRequest;
import com.sbp.demostudentapi.application.student.dto.StudentResponse;
import com.sbp.demostudentapi.domain.student.port.in.CreateStudentUseCase;
import com.sbp.demostudentapi.domain.student.port.in.ListStudentsUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final CreateStudentUseCase createStudentUseCase;
    private final ListStudentsUseCase listStudentsUseCase;

    public StudentController(CreateStudentUseCase createStudentUseCase, ListStudentsUseCase listStudentsUseCase) {
        this.createStudentUseCase = createStudentUseCase;
        this.listStudentsUseCase = listStudentsUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<StudentResponse> create(@Valid @RequestBody Mono<StudentRequest> studentRequestMono) {
        return studentRequestMono.map(StudentDtoMapper::toDomain).flatMap(createStudentUseCase::create).map(StudentDtoMapper::toResponse);
    }

    @GetMapping
    public Flux<StudentResponse> list() {
        return listStudentsUseCase.listActiveStudents().map(StudentDtoMapper::toResponse);
    }
}