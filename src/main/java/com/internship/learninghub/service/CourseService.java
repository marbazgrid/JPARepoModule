package com.internship.learninghub.service;

import com.internship.learninghub.dto.CategoryStatsRow;
import com.internship.learninghub.dto.CreateCourseRequest;
import com.internship.learninghub.dto.ReviewRequest;
import com.internship.learninghub.model.*;
import com.internship.learninghub.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * JPA / Spring Data implementation of all business operations.
 * The same enroll + stats operations are also available via CourseJdbcDao.
 */
@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository      courseRepo;
    private final CategoryRepository    categoryRepo;
    private final InstructorRepository  instructorRepo;
    private final LessonRepository      lessonRepo;
    private final StudentRepository     studentRepo;
    private final EnrollmentRepository  enrollmentRepo;
    private final ReviewRepository      reviewRepo;

    // ── Course CRUD ───────────────────────────────────────────────────────────

    public List<Course> listCourses() {
        return courseRepo.findAllWithDetails();
    }

    public Course getCourse(Long id) {
        // Fetch-join avoids N+1 for lessons
        return courseRepo.findByIdWithLessons(id)
                .orElseThrow(() -> new IllegalArgumentException("Course not found: " + id));
    }

    /**
     * Creates a Course with its Lessons in one transaction.
     * Because Course.lessons has CascadeType.ALL, saving the Course
     * automatically persists all lessons — no need to call lessonRepo.save().
     */
    @Transactional
    public Course createCourse(CreateCourseRequest req) {
        Instructor instructor = instructorRepo.findById(req.getInstructorId())
                .orElseThrow(() -> new IllegalArgumentException("Instructor not found: " + req.getInstructorId()));

        Category category = req.getCategoryId() != null
                ? categoryRepo.findById(req.getCategoryId())
                        .orElseThrow(() -> new IllegalArgumentException("Category not found: " + req.getCategoryId()))
                : null;

        Course course = Course.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .price(req.getPrice())
                .category(category)
                .instructor(instructor)
                .build();

        // Use helper to maintain both sides of the bidirectional link
        if (req.getLessons() != null) {
            for (CreateCourseRequest.LessonRequest lr : req.getLessons()) {
                Lesson lesson = Lesson.builder()
                        .title(lr.getTitle())
                        .durationMinutes(lr.getDurationMinutes())
                        .orderIndex(lr.getOrderIndex())
                        .build();
                course.addLesson(lesson); // adds to list + sets lesson.course = course
            }
        }

        // One save() call persists Course + all Lessons via CascadeType.ALL
        return courseRepo.save(course);
    }

    // ── Enrollment (JPA) ─────────────────────────────────────────────────────

    @Transactional
    public Enrollment enrollStudentJpa(Long studentId, Long courseId) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentId));
        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found: " + courseId));

        if (enrollmentRepo.existsByStudentAndCourse(student, course)) {
            throw new IllegalStateException("Student is already enrolled in this course");
        }

        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .build();
        return enrollmentRepo.save(enrollment);
    }

    // ── Reviews ──────────────────────────────────────────────────────────────

    @Transactional
    public Review addReview(Long courseId, ReviewRequest req) {
        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found: " + courseId));
        Student student = studentRepo.findById(req.getStudentId())
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + req.getStudentId()));

        Review review = Review.builder()
                .course(course)
                .student(student)
                .rating(req.getRating())
                .comment(req.getComment())
                .build();
        return reviewRepo.save(review);
    }

    public List<Review> getReviews(Long courseId) {
        return reviewRepo.findByCourse_Id(courseId);
    }

    // ── Category Stats (JPA / JPQL) ──────────────────────────────────────────

    public List<CategoryStatsRow> getCategoryStatsJpa() {
        return categoryRepo.categoryStatsRaw().stream()
                .map(row -> new CategoryStatsRow(
                        (String) row[0],
                        ((Number) row[1]).longValue(),
                        ((Number) row[2]).doubleValue()))
                .toList();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    public List<Student> listStudents() {
        return studentRepo.findAll();
    }

    public List<Enrollment> enrollmentsForStudent(Long studentId) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentId));
        return enrollmentRepo.findByStudent(student);
    }

    @Transactional
    public Enrollment updateProgress(Long enrollmentId, int progressPct) {
        Enrollment enrollment = enrollmentRepo.findById(enrollmentId)
                .orElseThrow(() -> new IllegalArgumentException("Enrollment not found: " + enrollmentId));
        enrollment.setProgressPct(progressPct);
        enrollment.setCompleted(progressPct >= 100);
        // Dirty checking: no explicit save() needed — the managed entity is flushed on commit
        return enrollment;
    }
}
