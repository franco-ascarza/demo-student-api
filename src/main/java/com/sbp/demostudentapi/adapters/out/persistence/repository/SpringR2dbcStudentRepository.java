package com.sbp.demostudentapi.adapters.out.persistence.repository;

import com.sbp.demostudentapi.adapters.out.persistence.entity.StudentEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface SpringR2dbcStudentRepository extends ReactiveCrudRepository<StudentEntity, String> {
    Flux<StudentEntity> findAllByStatus(String status);
}