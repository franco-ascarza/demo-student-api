package com.sbp.demostudentapi.infrastructure.persistence.student.adapter;

import com.sbp.demostudentapi.adapters.out.persistence.StudentPersistenceAdapter;
import com.sbp.demostudentapi.common.exception.RedundantStudentException;
import com.sbp.demostudentapi.domain.student.model.Student;
import com.sbp.demostudentapi.adapters.out.persistence.entity.StudentEntity;
import com.sbp.demostudentapi.adapters.out.persistence.repository.SpringR2dbcStudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.r2dbc.core.ReactiveInsertOperation;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StudentPersistenceAdapterTest {

    @Mock
    private SpringR2dbcStudentRepository springR2dbcStudentRepository;

    @Mock
    private R2dbcEntityTemplate r2dbcEntityTemplate;

    @Mock
    private ReactiveInsertOperation.ReactiveInsert<StudentEntity> studentEntityReactiveInsert;

    private StudentPersistenceAdapter studentPersistenceAdapter;

    @BeforeEach
    void setUp() {
        studentPersistenceAdapter = new StudentPersistenceAdapter(r2dbcEntityTemplate, springR2dbcStudentRepository);
    }

    @Test
    void shouldInsertStudent() {
        Student s = new Student("s1", "John", "Doe", Student.Status.ACTIVE, 21);

        when(springR2dbcStudentRepository.existsById("s1")).thenReturn(Mono.just(false));
        when(r2dbcEntityTemplate.insert(StudentEntity.class)).thenReturn(studentEntityReactiveInsert);
        when(studentEntityReactiveInsert.using(any(StudentEntity.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(studentPersistenceAdapter.save(s)).assertNext(saved -> {
            assertThat(saved.getId()).isEqualTo("s1");
            assertThat(saved.getName()).isEqualTo("John");
            assertThat(saved.getSurname()).isEqualTo("Doe");
            assertThat(saved.getStatus()).isEqualTo(Student.Status.ACTIVE);
            assertThat(saved.getAge()).isEqualTo(21);
        }).verifyComplete();

        verify(springR2dbcStudentRepository).existsById("s1");
        verify(r2dbcEntityTemplate).insert(StudentEntity.class);
        verify(studentEntityReactiveInsert).using(any(StudentEntity.class));
    }

    @Test
    void shouldThrowErrorWhenDuplicatedStudent() {
        Student s = new Student("s1", "John", "Doe", Student.Status.ACTIVE, 21);
        when(springR2dbcStudentRepository.existsById("s1")).thenReturn(Mono.just(true));

        StepVerifier.create(studentPersistenceAdapter.save(s)).expectError(RedundantStudentException.class).verify();

        verify(springR2dbcStudentRepository).existsById("s1");
        verifyNoInteractions(r2dbcEntityTemplate);
    }

    @Test
    void shouldReturnAllStudents() {
        StudentEntity e1 = new StudentEntity("s1", "John", "Doe", "ACTIVE", 21);
        StudentEntity e2 = new StudentEntity("s2", "Jane", "Roe", "INACTIVE", 30);
        when(springR2dbcStudentRepository.findAll()).thenReturn(Flux.just(e1, e2));

        StepVerifier.create(studentPersistenceAdapter.findAll()).assertNext(st -> {
            assertThat(st.getId()).isEqualTo("s1");
            assertThat(st.getStatus()).isEqualTo(Student.Status.ACTIVE);
        }).assertNext(st -> {
            assertThat(st.getId()).isEqualTo("s2");
            assertThat(st.getStatus()).isEqualTo(Student.Status.INACTIVE);
        }).verifyComplete();

        verify(springR2dbcStudentRepository).findAll();
        verifyNoInteractions(r2dbcEntityTemplate);
    }

    @Test
    void shouldReturnOnlyActiveStudents() {
        StudentEntity e1 = new StudentEntity("s1", "John", "Doe", "ACTIVE", 21);
        StudentEntity e2 = new StudentEntity("s2", "Johny", "Run", "ACTIVE", 21);
        StudentEntity e3 = new StudentEntity("s3", "Jane", "Roe", "INACTIVE", 30);
        when(springR2dbcStudentRepository.findAllByStatus("ACTIVE")).thenReturn(Flux.just(e1,e2));

        StepVerifier.create(studentPersistenceAdapter.findActiveStudents()).assertNext(st -> {
            assertThat(st.getId()).isEqualTo("s1");
            assertThat(st.getStatus()).isEqualTo(Student.Status.ACTIVE);
        }).assertNext(st -> {
            assertThat(st.getId()).isEqualTo("s2");
            assertThat(st.getStatus()).isEqualTo(Student.Status.ACTIVE);
        }).verifyComplete();

        verify(springR2dbcStudentRepository).findAllByStatus("ACTIVE");
        verifyNoInteractions(r2dbcEntityTemplate);
    }
}