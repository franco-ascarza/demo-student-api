package com.sbp.demostudentapi.domain.student.service;

import com.sbp.demostudentapi.domain.student.model.Student;
import com.sbp.demostudentapi.domain.student.port.out.LoadStudentsPort;
import com.sbp.demostudentapi.domain.student.port.out.SaveStudentPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private SaveStudentPort saveStudentPort;

    @Mock
    private LoadStudentsPort loadStudentsPort;

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentService(saveStudentPort, loadStudentsPort);
    }

    @Test
    void shouldCreateStudent() {
        Student input = new Student("1234", "John", "Doe", Student.Status.ACTIVE, 21);
        Student saved = new Student("1234", "John", "Doe", Student.Status.ACTIVE, 21);

        when(saveStudentPort.save(input)).thenReturn(Mono.just(saved));

        Mono<Student> result = studentService.create(input);

        StepVerifier.create(result).assertNext(s -> {
            assertThat(s.getId()).isEqualTo("1234");
            assertThat(s.getName()).isEqualTo("John");
            assertThat(s.getSurname()).isEqualTo("Doe");
            assertThat(s.getStatus()).isEqualTo(Student.Status.ACTIVE);
            assertThat(s.getAge()).isEqualTo(21);
        }).verifyComplete();

        verify(saveStudentPort).save(input);
        verifyNoInteractions(loadStudentsPort);
    }

    @Test
    void shouldReturnAllStudents() {
        Student s1 = new Student("s1", "John", "Doe", Student.Status.ACTIVE, 21);
        Student s2 = new Student("s2", "Jane", "Roe", Student.Status.INACTIVE, 30);
        when(loadStudentsPort.findAll()).thenReturn(Flux.just(s1, s2));

        Flux<Student> result = studentService.listAll();

        StepVerifier.create(result).expectNextMatches(s -> s.getId().equals("s1") && s.getStatus().equals(Student.Status.ACTIVE)).expectNextMatches(s -> s.getId().equals("s2") && s.getStatus().equals(Student.Status.INACTIVE)).verifyComplete();

        verify(loadStudentsPort).findAll();
        verifyNoInteractions(saveStudentPort);
    }

    @Test
    void shouldReturnOnlyActiveStudents() {
        Student s1 = new Student("s1", "John", "Doe", Student.Status.ACTIVE, 21);
        Student s2 = new Student("s2", "Carol", "Quispe", Student.Status.ACTIVE, 30);
        Student s3 = new Student("s3", "Jane", "Roe", Student.Status.INACTIVE, 30);
        when(loadStudentsPort.findActiveStudents()).thenReturn(Flux.just(s1, s2));

        Flux<Student> result = studentService.listActiveStudents();

        StepVerifier.create(result).expectNextMatches(s -> s.getId().equals("s1") && s.getStatus().equals(Student.Status.ACTIVE)).expectNextMatches(s -> s.getId().equals("s2") && s.getStatus().equals(Student.Status.ACTIVE)).verifyComplete();

        verify(loadStudentsPort).findActiveStudents();
        verifyNoInteractions(saveStudentPort);
    }

}