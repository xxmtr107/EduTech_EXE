package com.edutech.user.domain.specification;

import com.edutech.user.domain.model.Student;

import java.util.Objects;
import java.util.Optional;

/**
 * Composable specification for student search filters (domain-level).
 */
public final class StudentSearchSpecification {

    private final String nameContains;
    private final String studentCodeContains;
    private final String major;
    private final String faculty;
    private final Double minGpa;

    private StudentSearchSpecification(
            String nameContains,
            String studentCodeContains,
            String major,
            String faculty,
            Double minGpa
    ) {
        this.nameContains = nameContains;
        this.studentCodeContains = studentCodeContains;
        this.major = major;
        this.faculty = faculty;
        this.minGpa = minGpa;
    }

    public static StudentSearchSpecification of(
            String nameContains,
            String studentCodeContains,
            String major,
            String faculty,
            Double minGpa
    ) {
        return new StudentSearchSpecification(nameContains, studentCodeContains, major, faculty, minGpa);
    }

    public boolean isSatisfiedBy(Student student) {
        if (nameContains != null && !nameContains.isBlank()) {
            String needle = nameContains.toLowerCase();
            if (student.getFullName() == null
                    || !student.getFullName().toLowerCase().contains(needle)) {
                return false;
            }
        }
        if (studentCodeContains != null && !studentCodeContains.isBlank()) {
            String code = student.getStudentCode().value();
            if (!code.contains(studentCodeContains.toUpperCase())) {
                return false;
            }
        }
        if (major != null && !major.isBlank()
                && (student.getMajor() == null || !student.getMajor().equalsIgnoreCase(major))) {
            return false;
        }
        if (faculty != null && !faculty.isBlank()
                && (student.getFaculty() == null || !student.getFaculty().equalsIgnoreCase(faculty))) {
            return false;
        }
        if (minGpa != null && student.getGpa().value() < minGpa) {
            return false;
        }
        return true;
    }

    public Optional<String> nameContains() {
        return Optional.ofNullable(nameContains).filter(s -> !s.isBlank());
    }

    public Optional<String> studentCodeContains() {
        return Optional.ofNullable(studentCodeContains).filter(s -> !s.isBlank());
    }

    public Optional<String> major() {
        return Optional.ofNullable(major).filter(s -> !s.isBlank());
    }

    public Optional<String> faculty() {
        return Optional.ofNullable(faculty).filter(s -> !s.isBlank());
    }

    public Optional<Double> minGpa() {
        return Optional.ofNullable(minGpa);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StudentSearchSpecification that)) {
            return false;
        }
        return Objects.equals(nameContains, that.nameContains)
                && Objects.equals(studentCodeContains, that.studentCodeContains)
                && Objects.equals(major, that.major)
                && Objects.equals(faculty, that.faculty)
                && Objects.equals(minGpa, that.minGpa);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nameContains, studentCodeContains, major, faculty, minGpa);
    }
}
