package com.internship.learninghub.repository;

import com.internship.learninghub.model.Course;
import com.internship.learninghub.model.Instructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByInstructor(Instructor instructor);

    List<Course> findByCategory_Name(String categoryName);

    List<Course> findByPriceLessThanEqual(BigDecimal maxPrice);

    // One query fetches courses + lessons + category + instructor — no N+1
    @Query("SELECT DISTINCT c FROM Course c LEFT JOIN FETCH c.lessons LEFT JOIN FETCH c.category LEFT JOIN FETCH c.instructor")
    List<Course> findAllWithDetails();

    // Detail view: course + lessons + category + instructor in one query
    @Query("SELECT DISTINCT c FROM Course c LEFT JOIN FETCH c.lessons LEFT JOIN FETCH c.category LEFT JOIN FETCH c.instructor WHERE c.id = :id")
    java.util.Optional<Course> findByIdWithLessons(Long id);
}
