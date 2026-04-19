package com.sbp.demostudentapi.domain.student.model;

import java.util.Objects;

public class Student {

    public enum Status {ACTIVE, INACTIVE}

    private final String id;      // null for new
    private final String name;
    private final String surname;
    private final Status status;
    private final int age;

    public Student(String id, String name, String surname, Status status, int age) {
        this.id = id;
        this.name = Objects.requireNonNull(name);
        this.surname = Objects.requireNonNull(surname);
        this.status = Objects.requireNonNull(status);
        this.age = age;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }

    public Status getStatus() {
        return status;
    }

    public int getAge() {
        return age;
    }

    public Student withId(String newId) {
        return new Student(newId, name, surname, status, age);
    }

}