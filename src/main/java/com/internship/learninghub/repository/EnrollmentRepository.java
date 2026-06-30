package com.internship.learninghub.repository;

import com.internship.learninghub.model.Course;
import com.internship.learninghub.model.Enrollment;
import com.internship.learninghub.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    Optional<Enrollment> findByStudentAndCourse(Student student, Course course);

    List<Enrollment> findByStudent(Student student);

    List<Enrollment> findByCourse(Course course);

    boolean existsByStudentAndCourse(Student student, Course course);

    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.course.id = :courseId")
    long countByCourseId(Long courseId);
}
