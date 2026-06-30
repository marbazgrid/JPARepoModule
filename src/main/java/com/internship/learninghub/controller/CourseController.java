package com.internship.learninghub.controller;

import com.internship.learninghub.dto.CreateCourseRequest;
import com.internship.learninghub.dto.ReviewRequest;
import com.internship.learninghub.model.Course;
import com.internship.learninghub.model.Review;
import com.internship.learninghub.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService service;

    /** List all courses with category + instructor info. */
    @GetMapping
    public List<Course> list() {
        return service.listCourses();
    }

    /** Course detail including ordered lessons (fetch-join avoids N+1). */
    @GetMapping("/{id}")
    public Course detail(@PathVariable Long id) {
        return service.getCourse(id);
    }

    /**
     * Create a course with lessons in ONE transaction.
     * CascadeType.ALL on Course.lessons persists every lesson automatically.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Course create(@Valid @RequestBody CreateCourseRequest req) {
        return service.createCourse(req);
    }

    /** Leave a review for a course (JPA). */
    @PostMapping("/{courseId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public Review addReview(@PathVariable Long courseId,
                            @Valid @RequestBody ReviewRequest req) {
        return service.addReview(courseId, req);
    }

    /** List all reviews for a course. */
    @GetMapping("/{courseId}/reviews")
    public List<Review> reviews(@PathVariable Long courseId) {
        return service.getReviews(courseId);
    }
}
