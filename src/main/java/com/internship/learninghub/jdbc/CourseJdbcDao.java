package com.internship.learninghub.jdbc;

import com.internship.learninghub.dto.CategoryStatsRow;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Raw JDBC implementation – Module 6 Capstone requirement.
 * The same operations are also provided by CourseService (JPA) so the two
 * approaches can be compared side by side.
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class CourseJdbcDao {

    private final DataSource dataSource;

    /**
     * Enroll a student in a course with raw JDBC.
     * Demonstrates manual PreparedStatement usage and transaction control.
     */
    public Long enrollStudent(Long studentId, Long courseId) {
        final String checkSql =
                "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND course_id = ?";
        final String insertSql =
                "INSERT INTO enrollments (student_id, course_id, progress_pct, completed) " +
                "VALUES (?, ?, 0, false)";

        Connection conn = null;
        try {
            conn = dataSource.getConnection();
            conn.setAutoCommit(false);

            // Guard: prevent duplicate enrollment
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setLong(1, studentId);
                ps.setLong(2, courseId);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    if (rs.getLong(1) > 0) {
                        conn.rollback();
                        throw new IllegalStateException(
                                "Student " + studentId + " is already enrolled in course " + courseId);
                    }
                }
            }

            long enrollmentId;
            try (PreparedStatement ps = conn.prepareStatement(
                    insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, studentId);
                ps.setLong(2, courseId);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    enrollmentId = keys.getLong(1);
                }
            }

            conn.commit();
            log.info("[JDBC] Enrolled student={} in course={}, enrollmentId={}", studentId, courseId, enrollmentId);
            return enrollmentId;

        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new RuntimeException("JDBC enrollStudent failed", e);
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * Category statistics report using a multi-table JOIN with GROUP BY.
     * Illustrates complex SQL that would be verbose with JPA/JPQL.
     */
    public List<CategoryStatsRow> getCategoryStats() {
        final String sql = """
                SELECT cat.name                     AS category,
                       COUNT(DISTINCT e.id)          AS enrollment_count,
                       COALESCE(AVG(r.rating), 0)   AS avg_rating
                FROM categories cat
                LEFT JOIN courses c     ON c.category_id = cat.id
                LEFT JOIN enrollments e ON e.course_id   = c.id
                LEFT JOIN reviews r     ON r.course_id   = c.id
                GROUP BY cat.id, cat.name
                ORDER BY enrollment_count DESC
                """;

        List<CategoryStatsRow> result = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(new CategoryStatsRow(
                        rs.getString("category"),
                        rs.getLong("enrollment_count"),
                        rs.getDouble("avg_rating")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("JDBC getCategoryStats failed", e);
        }
        log.info("[JDBC] getCategoryStats returned {} rows", result.size());
        return result;
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) try { conn.rollback(); } catch (SQLException ignore) {}
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignore) {}
    }
}
