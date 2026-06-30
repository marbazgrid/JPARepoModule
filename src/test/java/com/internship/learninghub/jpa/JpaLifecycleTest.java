package com.internship.learninghub.jpa;

import com.internship.learninghub.model.*;
import com.internship.learninghub.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

/**
 * Module 6 – "Getting Along with JPA"
 *
 * Pair under test: Course (Parent) → Lesson (Child)
 * Course.lessons has CascadeType.ALL + orphanRemoval = true.
 *
 * Tests are NOT @Transactional — each test controls its own transaction
 * boundary via TransactionTemplate. Database is wiped after each test.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
class JpaLifecycleTest {

    @PersistenceContext  private EntityManager em;
    @Autowired private TransactionTemplate    tx;
    @Autowired private CourseRepository       courseRepo;
    @Autowired private LessonRepository       lessonRepo;
    @Autowired private CategoryRepository     categoryRepo;
    @Autowired private InstructorRepository   instructorRepo;
    @Autowired private StudentRepository      studentRepo;
    @Autowired private EnrollmentRepository   enrollmentRepo;
    @Autowired private ReviewRepository       reviewRepo;

    private Long instructorId;
    private Long categoryId;

    @BeforeEach
    void setUp() {
        tx.execute(s -> {
            Instructor inst = Instructor.builder()
                    .name("Test Instructor").email("test@hub.io").build();
            instructorRepo.save(inst);
            instructorId = inst.getId();

            Category cat = Category.builder().name("Test Category").build();
            categoryRepo.save(cat);
            categoryId = cat.getId();
            return null;
        });
    }

    @AfterEach
    void cleanUp() {
        tx.execute(s -> {
            reviewRepo.deleteAll();
            enrollmentRepo.deleteAll();
            // Cascade ALL on Course.lessons handles lesson deletion
            courseRepo.deleteAll();
            instructorRepo.deleteAll();
            categoryRepo.deleteAll();
            studentRepo.deleteAll();
            return null;
        });
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Course newCourse() {
        return Course.builder()
                .title("Test Course")
                .price(BigDecimal.TEN)
                .instructor(instructorRepo.findById(instructorId).orElseThrow())
                .build();
    }

    private Lesson newLesson(int index) {
        return Lesson.builder()
                .title("Lesson " + index)
                .durationMinutes(30)
                .orderIndex(index)
                .build();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GROUP 1  Save Parent (Course) without ID
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("1a – repository.save() null ID → persist path → INSERT, ID assigned on same object")
    void save_nullId_repositorySave() {
        Course course = newCourse();
        tx.execute(s -> courseRepo.save(course));

        // FINDING: save() checks isNew() → null ID → true → calls em.persist()
        // The id field is populated on the SAME object after the call.
        assertThat(course.getId()).isNotNull();
        assertThat(courseRepo.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("1b – em.persist() null ID → INSERT, id populated on the original object")
    void save_nullId_emPersist() {
        Course course = newCourse();
        tx.execute(s -> { em.persist(course); return null; });

        // FINDING: persist() transitions NEW → MANAGED.
        // The id is populated directly on the passed object.
        assertThat(course.getId()).isNotNull();
        assertThat(courseRepo.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("1c – em.merge() null ID → INSERT, id on RETURNED COPY; original id stays null")
    void save_nullId_emMerge() {
        Course course = newCourse();
        Course managed = tx.execute(s -> em.merge(course));

        // FINDING: merge() never modifies the passed object.
        // It copies state into a new managed entity and returns it.
        assertThat(course.getId()).isNull();            // original untouched
        assertThat(managed).isNotSameAs(course);
        assertThat(managed.getId()).isNotNull();         // managed copy has ID
        assertThat(courseRepo.count()).isEqualTo(1);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GROUP 2  Save Parent with pre-set ID (not in DB) – IDENTITY generation caveat
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("2 – save() with pre-set ID and IDENTITY generation ignores the forced ID")
    void save_preSetId_identityIgnoresIt() {
        Course course = newCourse();
        course.setId(9999L);
        Course saved = tx.execute(s -> courseRepo.save(course));

        // FINDING: With @GeneratedValue(IDENTITY), Hibernate omits the id column
        // from INSERT — the DB assigns its own auto-increment value.
        // Setting id manually has NO effect on the actual DB record.
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getId()).isNotEqualTo(9999L); // DB generated a different id
        assertThat(courseRepo.count()).isEqualTo(1);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GROUP 3  Save Parent with same existing ID → UPDATE
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("3 – save() existing ID → merge path → SELECT then UPDATE, no duplicate record")
    void save_existingId_updatesRecord() {
        final Long[] id = {null};
        tx.execute(s -> {
            Course c = newCourse();
            courseRepo.save(c);
            id[0] = c.getId();
            return null;
        });

        Course updated = newCourse();
        updated.setId(id[0]);
        updated.setTitle("Updated Title");
        tx.execute(s -> courseRepo.save(updated));

        // FINDING: save() with non-null id → isNew()=false → merge() → SELECT → UPDATE.
        // Count stays at 1 — no duplicate created.
        assertThat(courseRepo.count()).isEqualTo(1);
        assertThat(courseRepo.findById(id[0]).orElseThrow().getTitle()).isEqualTo("Updated Title");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GROUP 4  Save Parent WITH Children (CascadeType.ALL demo)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("4a – save Course with Lessons (cascade ALL) → Course + all Lessons in ONE save()")
    void saveParentWithChildren_cascade_allSavedTogether() {
        Course course = newCourse();
        course.addLesson(newLesson(1));
        course.addLesson(newLesson(2));
        course.addLesson(newLesson(3));

        tx.execute(s -> courseRepo.save(course)); // ONE call persists 1 course + 3 lessons

        // FINDING: CascadeType.ALL on Course.lessons means a single save() on the parent
        // propagates to all children. No lessonRepo.save() calls needed.
        assertThat(courseRepo.count()).isEqualTo(1);
        assertThat(lessonRepo.count()).isEqualTo(3);
    }

    @Test
    @DisplayName("4b – save Course WITHOUT adding Lessons → 0 lessons in DB")
    void saveParentWithoutChildren_noCascadeEffect() {
        Course course = newCourse();
        // Lessons intentionally NOT added to course.lessons list
        Lesson orphan = newLesson(1); // exists only in memory

        tx.execute(s -> courseRepo.save(course));

        // FINDING: The lesson was never added to course.lessons list,
        // so cascade has nothing to propagate. Zero lessons in DB.
        assertThat(lessonRepo.count()).isEqualTo(0);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GROUP 5  OrphanRemoval – remove Child from managed Parent list
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("5 – remove Lesson from managed Course list → orphanRemoval deletes it from DB")
    void orphanRemoval_removeChildFromList_deletedFromDb() {
        final Long[] courseId = {null};
        tx.execute(s -> {
            Course course = newCourse();
            course.addLesson(newLesson(1));
            course.addLesson(newLesson(2));
            courseRepo.save(course);
            courseId[0] = course.getId();
            return null;
        });

        assertThat(lessonRepo.count()).isEqualTo(2);

        tx.execute(s -> {
            // Fetch managed course, remove one lesson from the list
            Course managed = courseRepo.findByIdWithLessons(courseId[0]).orElseThrow();
            Lesson toRemove = managed.getLessons().get(0);
            managed.removeLesson(toRemove);
            // No explicit delete call — orphanRemoval handles it at flush
            return null;
        });

        // FINDING: orphanRemoval=true means removing from the list automatically
        // issues DELETE SQL at flush time. Powerful but requires care!
        assertThat(lessonRepo.count()).isEqualTo(1);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GROUP 6  Save Child without Parent
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("6 – persist Lesson without Course → FK constraint violation")
    void saveChild_withoutParent_violation() {
        Lesson lesson = newLesson(1);
        // course is null — FK course_id will be null but column is NOT NULL

        assertThatThrownBy(() -> tx.execute(s -> { em.persist(lesson); return null; }))
                .isInstanceOf(Exception.class);

        // FINDING: lessons.course_id is NOT NULL → inserting without a parent violates the constraint.
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GROUP 7  Dirty Checking
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("7a – change DETACHED entity outside transaction → change silently lost")
    void dirtyCheck_detached_changeLost() {
        final Long[] id = {null};
        tx.execute(s -> {
            Course c = newCourse();
            courseRepo.save(c);
            id[0] = c.getId();
            return null;
        });

        // findById outside a transaction returns a DETACHED entity
        Course detached = courseRepo.findById(id[0]).orElseThrow();
        detached.setTitle("Will not be saved");

        // No active persistence context → change is invisible to Hibernate
        assertThat(courseRepo.findById(id[0]).orElseThrow().getTitle()).isEqualTo("Test Course");
    }

    @Test
    @DisplayName("7b – change MANAGED entity inside transaction → dirty check saves it without save()")
    void dirtyCheck_managed_savedAutomatically() {
        final Long[] id = {null};
        tx.execute(s -> {
            Course c = newCourse();
            courseRepo.save(c);
            id[0] = c.getId();
            return null;
        });

        tx.execute(s -> {
            Course managed = courseRepo.findById(id[0]).orElseThrow(); // MANAGED
            managed.setTitle("Auto-saved by dirty check"); // no save() call!
            em.flush(); // explicit flush for demo; commit also flushes
            return null;
        });

        // FINDING: Hibernate's dirty-checking mechanism detects field changes
        // on managed entities and generates UPDATE SQL automatically.
        assertThat(courseRepo.findById(id[0]).orElseThrow().getTitle())
                .isEqualTo("Auto-saved by dirty check");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GROUP 8  First-Level Cache
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("8 – two findById calls in same transaction → same Java object (L1 cache)")
    void firstLevelCache_sameTransaction_identityEquality() {
        final Long[] id = {null};
        tx.execute(s -> {
            Course c = newCourse();
            courseRepo.save(c);
            id[0] = c.getId();
            return null;
        });

        tx.execute(s -> {
            Course first  = courseRepo.findById(id[0]).orElseThrow(); // SELECT issued
            Course second = courseRepo.findById(id[0]).orElseThrow(); // cache hit – NO SELECT

            // FINDING: Both calls return the exact same Java object reference.
            // Hibernate's first-level cache (Session / persistence context)
            // avoids redundant DB round-trips within the same transaction.
            assertThat(first).isSameAs(second);
            return null;
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GROUP 9  Add Child to MANAGED Parent (cascade demo in an active session)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("9 – add Lesson to managed Course list mid-transaction → lesson persisted by cascade")
    void addChildToManagedParent_cascade_lessonPersisted() {
        final Long[] courseId = {null};
        tx.execute(s -> {
            Course c = newCourse();
            courseRepo.save(c);
            courseId[0] = c.getId();
            return null;
        });

        assertThat(lessonRepo.count()).isEqualTo(0);

        tx.execute(s -> {
            Course managed = courseRepo.findByIdWithLessons(courseId[0]).orElseThrow();
            Lesson newLesson = newLesson(1);
            managed.addLesson(newLesson); // adds to list + sets newLesson.course = managed
            // No lessonRepo.save() — cascade + dirty-check propagates the new lesson
            em.flush();
            return null;
        });

        // FINDING: Adding to the managed collection triggers CascadeType.PERSIST,
        // so the new Lesson is INSERT-ed at flush time without any explicit save() call.
        assertThat(lessonRepo.count()).isEqualTo(1);
    }
}
