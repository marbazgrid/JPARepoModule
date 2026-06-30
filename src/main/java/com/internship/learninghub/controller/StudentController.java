package com.internship.learninghub.controller;

import com.internship.learninghub.dto.EnrollRequest;
import com.internship.learninghub.jdbc.CourseJdbcDao;
import com.internship.learninghub.model.Enrollment;
import com.internship.learninghub.model.Student;
import com.internship.learninghub.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class StudentController {

    private final CourseService  service;
    private final CourseJdbcDao  jdbcDao;

    @GetMapping("/api/students")
    public List<Student> list() {
        return service.listStudents();
    }

    @GetMapping("/api/students/{id}/enrollments")
    public List<Enrollment> enrollments(@PathVariable Long id) {
        return service.enrollmentsForStudent(id);
    }

    /** Enroll via Spring Data JPA. */
    @PostMapping("/api/jpa/enroll")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> enrollJpa(@Valid @RequestBody EnrollRequest req) {
        Enrollment e = service.enrollStudentJpa(req.getStudentId(), req.getCourseId());
        return Map.of("enrollmentId", e.getId(), "via", "JPA");
    }

    /** Enroll via raw JDBC — same result, different implementation. */
    @PostMapping("/api/jdbc/enroll")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> enrollJdbc(@Valid @RequestBody EnrollRequest req) {
        Long id = jdbcDao.enrollStudent(req.getStudentId(), req.getCourseId());
        return Map.of("enrollmentId", id, "via", "JDBC");
    }

    /** Update progress on an enrollment (demonstrates dirty checking). */
    @PatchMapping("/api/enrollments/{id}/progress")
    public Enrollment updateProgress(@PathVariable Long id,
                                     @RequestParam int progressPct) {
        return service.updateProgress(id, progressPct);
    }
}
