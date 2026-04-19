package com.sbp.demostudentapi.application.student.web;

import com.sbp.demostudentapi.adapters.in.web.StudentController;
import com.sbp.demostudentapi.application.student.dto.StudentRequest;
import com.sbp.demostudentapi.application.student.dto.StudentResponse;
import com.sbp.demostudentapi.domain.student.model.Student;
import com.sbp.demostudentapi.domain.student.port.in.CreateStudentUseCase;
import com.sbp.demostudentapi.domain.student.port.in.ListStudentsUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StudentControllerTest {

    private CreateStudentUseCase createStudentUseCase;
    private ListStudentsUseCase listStudentsUseCase;
    private WebTestClient webTestClient;

    @BeforeEach
    void setup() {
        createStudentUseCase = Mockito.mock(CreateStudentUseCase.class);
        listStudentsUseCase = Mockito.mock(ListStudentsUseCase.class);

        StudentController controller = new StudentController(createStudentUseCase, listStudentsUseCase);

        webTestClient = WebTestClient.bindToController(controller).configureClient().baseUrl("/students").build();
    }

    @Test
    void shouldPersisStudent() {

        StudentRequest req = new StudentRequest("s1", "John", "Doe", "ACTIVE", 21);
        Student domain = new Student("s1", "John", "Doe", Student.Status.ACTIVE, 21);

        when(createStudentUseCase.create(any(Student.class))).thenReturn(Mono.just(domain));

        webTestClient.post().uri("").contentType(MediaType.APPLICATION_JSON).bodyValue("""
                {
                  "id":"s1",
                  "name":"John",
                  "surname":"Doe",
                  "status":"ACTIVE",
                  "age":21
                }
                """).exchange().expectStatus().isCreated().expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON).expectBody(StudentResponse.class).value(resp -> {

            org.assertj.core.api.Assertions.assertThat(resp.id()).isEqualTo("s1");
            org.assertj.core.api.Assertions.assertThat(resp.name()).isEqualTo("John");
            org.assertj.core.api.Assertions.assertThat(resp.surname()).isEqualTo("Doe");
            org.assertj.core.api.Assertions.assertThat(resp.status()).isEqualTo("ACTIVE");
            org.assertj.core.api.Assertions.assertThat(resp.age()).isEqualTo(21);
        });

        verify(createStudentUseCase, times(1)).create(any(Student.class));
        verifyNoInteractions(listStudentsUseCase);
    }

    @Test
    void shouldReturnErrorWhenValidatingInputs() {

        webTestClient.post().uri("").contentType(MediaType.APPLICATION_JSON).bodyValue("""
                {
                  "id":"s1",
                  "name":"",                // NotBlank violation
                  "surname":"Doe",
                  "status":"UNKNOWN",       // Pattern violation
                  "age":21
                }
                """).exchange().expectStatus().isBadRequest();

        verifyNoInteractions(createStudentUseCase, listStudentsUseCase);
    }

    @Test
    void shouldReturnErrorWhenValidatingNumbers() {

        webTestClient.post().uri("").contentType(MediaType.APPLICATION_JSON).bodyValue("""
                {
                  "id":"s1",
                  "name":"John",
                  "surname":"Doe",
                  "status":"ACTIVE",
                  "age":"abc"
                }
                """).exchange().expectStatus().isBadRequest();

        verifyNoInteractions(createStudentUseCase, listStudentsUseCase);
    }

    @Test
    void shouldReturnActiveStudents() {
        Student s1 = new Student("s1", "John", "Doe", Student.Status.ACTIVE, 21);
        Student s2 = new Student("s2", "Reegan", "Mendoza", Student.Status.ACTIVE, 21);
        Student s3 = new Student("s3", "Jane", "Roe", Student.Status.INACTIVE, 30);
        when(listStudentsUseCase.listActiveStudents()).thenReturn(Flux.just(s1, s2));

        webTestClient.get().uri("").accept(MediaType.APPLICATION_JSON).exchange().expectStatus().isOk().expectBodyList(StudentResponse.class).hasSize(2).value(list -> {
            org.assertj.core.api.Assertions.assertThat(list.get(0).id()).isEqualTo("s1");
            org.assertj.core.api.Assertions.assertThat(list.get(0).status()).isEqualTo("ACTIVE");
            org.assertj.core.api.Assertions.assertThat(list.get(1).id()).isEqualTo("s2");
            org.assertj.core.api.Assertions.assertThat(list.get(1).status()).isEqualTo("ACTIVE");
        });

        verify(listStudentsUseCase, times(1)).listActiveStudents();
        verifyNoInteractions(createStudentUseCase);
    }

    @Test
    void shouldThrowServerError() {
        when(listStudentsUseCase.listAll()).thenReturn(Flux.error(new RuntimeException("downstream error")));

        webTestClient.get().uri("").exchange().expectStatus().is5xxServerError();

        verify(listStudentsUseCase).listActiveStudents();
        verifyNoInteractions(createStudentUseCase);
    }
}