-- ============================================================
-- LearningHub – Schema  (H2-compatible DDL)
-- Domain: Online Tech Course Platform
-- ============================================================

DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS lessons;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS instructors;
DROP TABLE IF EXISTS categories;

-- ── Categories ────────────────────────────────────────────────
CREATE TABLE categories (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    CONSTRAINT uq_category_name UNIQUE (name)
);

-- ── Instructors ───────────────────────────────────────────────
CREATE TABLE instructors (
    id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    bio   VARCHAR(2000),
    CONSTRAINT uq_instructor_email UNIQUE (email)
);

-- ── Courses ───────────────────────────────────────────────────
CREATE TABLE courses (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(200)  NOT NULL,
    description   VARCHAR(2000),
    price         DECIMAL(8,2)  NOT NULL DEFAULT 0.00,
    category_id   BIGINT REFERENCES categories(id),
    instructor_id BIGINT NOT NULL REFERENCES instructors(id),
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ── Lessons (OneToMany: Course → Lesson, cascade delete) ─────
CREATE TABLE lessons (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id        BIGINT NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    title            VARCHAR(200) NOT NULL,
    duration_minutes INT NOT NULL,
    order_index      INT NOT NULL
);

-- ── Students ─────────────────────────────────────────────────
CREATE TABLE students (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(100) NOT NULL,
    email     VARCHAR(150) NOT NULL,
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_student_email UNIQUE (email)
);

-- ── Enrollments (junction: Student ↔ Course with extra cols) ─
CREATE TABLE enrollments (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id   BIGINT NOT NULL REFERENCES students(id),
    course_id    BIGINT NOT NULL REFERENCES courses(id),
    enrolled_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    progress_pct INT NOT NULL DEFAULT 0,
    completed    BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uq_enrollment UNIQUE (student_id, course_id)
);

-- ── Reviews (Student reviews a Course, one review per pair) ──
CREATE TABLE reviews (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id  BIGINT NOT NULL REFERENCES courses(id),
    student_id BIGINT NOT NULL REFERENCES students(id),
    rating     INT NOT NULL,
    comment    VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_review       UNIQUE (course_id, student_id),
    CONSTRAINT chk_review_rating CHECK (rating BETWEEN 1 AND 5)
);
