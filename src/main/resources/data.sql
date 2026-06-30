-- ============================================================
-- LearningHub – Seed Data
-- ============================================================

-- Categories
INSERT INTO categories (name) VALUES
('Java'), ('Spring'), ('DevOps'), ('Databases'), ('Frontend');

-- Instructors
INSERT INTO instructors (name, email, bio) VALUES
('Alice Smith',  'alice@learninghub.io',  '10-year Java veteran and Spring Framework contributor'),
('Bob Johnson',  'bob@learninghub.io',    'DevOps engineer with expertise in Docker and Kubernetes'),
('Carol Lee',    'carol@learninghub.io',  'Backend architect specialising in databases and JPA');

-- Courses
INSERT INTO courses (title, description, price, category_id, instructor_id) VALUES
('Java Core Mastery',         'Master Java from OOP to Streams and Concurrency',  49.99, 1, 1),
('Spring Boot in Practice',   'Build production-grade REST APIs with Spring Boot', 79.99, 2, 1),
('JPA & Hibernate Deep Dive', 'Everything JPA: entities, relationships, JPQL',     69.99, 4, 3),
('Docker for Developers',     'Containerise your apps end to end',                  59.99, 3, 2),
('React Fundamentals',        'Modern frontend development with React 18',           44.99, 5, 2);

-- Lessons – Java Core Mastery (course_id=1)
INSERT INTO lessons (course_id, title, duration_minutes, order_index) VALUES
(1, 'OOP Principles',           40, 1),
(1, 'Collections Framework',    55, 2),
(1, 'Generics & Lambdas',       50, 3),
(1, 'Exception Handling',       35, 4),
(1, 'Concurrency Basics',       60, 5);

-- Lessons – Spring Boot in Practice (course_id=2)
INSERT INTO lessons (course_id, title, duration_minutes, order_index) VALUES
(2, 'Spring Core & IoC',        50, 1),
(2, 'Spring Data JPA',          65, 2),
(2, 'Building REST APIs',       55, 3),
(2, 'Security with JWT',        60, 4);

-- Lessons – JPA & Hibernate Deep Dive (course_id=3)
INSERT INTO lessons (course_id, title, duration_minutes, order_index) VALUES
(3, 'Entity Mapping Basics',    45, 1),
(3, 'Relationships & Cascade',  70, 2),
(3, 'JPQL & Criteria API',      60, 3),
(3, 'Performance & N+1',        55, 4);

-- Lessons – Docker (course_id=4)
INSERT INTO lessons (course_id, title, duration_minutes, order_index) VALUES
(4, 'Docker Basics',            35, 1),
(4, 'Docker Compose',           45, 2),
(4, 'CI/CD with Docker',        50, 3);

-- Students
INSERT INTO students (name, email) VALUES
('Hamza Dev',   'hamza@intern.io'),
('Sara Coder',  'sara@intern.io'),
('Mike Builder','mike@intern.io'),
('Priya Java',  'priya@intern.io');

-- Enrollments
INSERT INTO enrollments (student_id, course_id, progress_pct, completed) VALUES
(1, 1, 80,  false),
(1, 2, 40,  false),
(1, 3, 10,  false),
(2, 1, 100, true),
(2, 3, 60,  false),
(3, 2, 55,  false),
(3, 4, 30,  false),
(4, 1, 75,  false),
(4, 3, 90,  false);

-- Reviews
INSERT INTO reviews (course_id, student_id, rating, comment) VALUES
(1, 2, 5, 'Best Java course I have taken. Crystal clear explanations!'),
(1, 4, 4, 'Great content, exercises could be harder'),
(2, 3, 5, 'Excellent Spring Boot course, very practical'),
(3, 4, 5, 'JPA finally makes sense. The N+1 section is gold'),
(4, 3, 4, 'Good Docker intro, would love more Kubernetes content');
