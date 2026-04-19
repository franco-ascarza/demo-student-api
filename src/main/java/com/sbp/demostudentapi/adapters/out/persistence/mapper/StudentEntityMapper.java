package com.sbp.demostudentapi.adapters.out.persistence.mapper;

import com.sbp.demostudentapi.domain.student.model.Student;
import com.sbp.demostudentapi.adapters.out.persistence.entity.StudentEntity;

public class StudentEntityMapper {
    public StudentEntity toEntity(Student s) {
        var e = new StudentEntity();
        e.setId(s.getId());
        e.setName(s.getName());
        e.setSurname(s.getSurname());
        e.setStatus(s.getStatus().name());
        e.setAge(s.getAge());
        return e;
    }

    public Student toDomain(StudentEntity e) {
        return new Student(e.getId(), e.getName(), e.getSurname(), Student.Status.valueOf(e.getStatus()), e.getAge());
    }
}