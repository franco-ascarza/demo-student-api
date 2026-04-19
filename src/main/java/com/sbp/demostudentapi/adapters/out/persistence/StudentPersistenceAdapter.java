package com.sbp.demostudentapi.adapters.out.persistence;

import com.sbp.demostudentapi.adapters.out.persistence.repository.SpringR2dbcStudentRepository;
import com.sbp.demostudentapi.common.exception.RedundantStudentException;
import com.sbp.demostudentapi.domain.student.model.Student;
import com.sbp.demostudentapi.domain.student.port.out.LoadStudentsPort;
import com.sbp.demostudentapi.domain.student.port.out.SaveStudentPort;
import com.sbp.demostudentapi.adapters.out.persistence.entity.StudentEntity;
import com.sbp.demostudentapi.adapters.out.persistence.mapper.StudentEntityMapper;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class StudentPersistenceAdapter implements SaveStudentPort, LoadStudentsPort {

    private final SpringR2dbcStudentRepository springR2dbcStudentRepository;
    private final R2dbcEntityTemplate r2dbcEntityTemplate;
    private final StudentEntityMapper studentEntityMapper = new StudentEntityMapper();

    public StudentPersistenceAdapter(R2dbcEntityTemplate template, SpringR2dbcStudentRepository repo) {
        this.r2dbcEntityTemplate = template;
        this.springR2dbcStudentRepository = repo;
    }

    @Override
    public Mono<Student> save(Student student) {

        return springR2dbcStudentRepository.existsById(student.getId()).flatMap(exists -> {
            if (exists) {
                return Mono.error(new RedundantStudentException(student.getId(), "Student " + student.getId() + " already exists"));
            }
            var entity = studentEntityMapper.toEntity(student);
            return r2dbcEntityTemplate.insert(StudentEntity.class).using(entity).map(studentEntityMapper::toDomain);
        });
    }

    @Override
    public Flux<Student> findActiveStudents() {
        return springR2dbcStudentRepository.findAllByStatus("ACTIVE").map(studentEntityMapper::toDomain);
    }

    @Override
    public Flux<Student> findAll() {
        return springR2dbcStudentRepository.findAll().map(studentEntityMapper::toDomain);
    }
}