package com.internship.learninghub.repository;

import com.internship.learninghub.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    // JPQL aggregate: category name, enrollment count, average rating
    // Uses entity navigation (Course.enrollments, Course.reviews) instead of raw SQL
    @Query("""
            SELECT cat.name, COUNT(DISTINCT e.id), COALESCE(AVG(r.rating), 0.0)
            FROM Category cat
            LEFT JOIN cat.courses c
            LEFT JOIN c.enrollments e
            LEFT JOIN c.reviews r
            GROUP BY cat.id, cat.name
            ORDER BY COUNT(DISTINCT e.id) DESC
            """)
    List<Object[]> categoryStatsRaw();
}
