package com.internship.learninghub.controller;

import com.internship.learninghub.dto.CategoryStatsRow;
import com.internship.learninghub.jdbc.CourseJdbcDao;
import com.internship.learninghub.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Shows both JDBC and JPA implementations returning the SAME data.
 * Useful for mentor demo: compare the SQL logs of each approach.
 */
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final CourseService service;
    private final CourseJdbcDao jdbcDao;

    /** Category stats via JPQL (Spring Data JPA). */
    @GetMapping("/category-stats/jpa")
    public List<CategoryStatsRow> jpaStats() {
        return service.getCategoryStatsJpa();
    }

    /** Category stats via raw JDBC (PreparedStatement + ResultSet). */
    @GetMapping("/category-stats/jdbc")
    public List<CategoryStatsRow> jdbcStats() {
        return jdbcDao.getCategoryStats();
    }
}
