package be.smc.education.profacile.courseservice.repository;

import be.smc.education.profacile.courseservice.core.dto.records.CourseOfferDetails;
import be.smc.education.profacile.courseservice.core.dto.records.CourseOfferSummary;
import be.smc.education.profacile.courseservice.core.dto.records.StatusCount;
import be.smc.education.profacile.courseservice.core.entity.CourseOffer;
import be.smc.education.profacile.courseservice.core.entity.Subject;
import be.smc.education.profacile.courseservice.core.entity.enums.CourseLevel;
import be.smc.education.profacile.courseservice.core.entity.enums.CourseOfferStatus;
import be.smc.education.profacile.courseservice.core.entity.enums.CourseType;
import be.smc.education.profacile.courseservice.core.entity.enums.LocationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("CourseOfferRepository Tests")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CourseOfferRepositoryTest {
    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CourseOfferRepository courseOfferRepository;
    @Autowired
    private SubjectRepository subjectRepository;

    private CourseOffer testOffer;
    private CourseOffer expiredOffer;
    private UUID studentId;
    private UUID teacherId;
    Subject mathSubject, frenchSubject;

    @BeforeEach
    void setUp() {
        subjectRepository.deleteAll();
        courseOfferRepository.deleteAll();
        entityManager.flush();
        entityManager.clear(); // Clear the persistence context

        studentId = UUID.randomUUID();
        teacherId = UUID.randomUUID();

        mathSubject = Subject.builder()
                .name("Mathématiques")
                .code("MATH")
                .level(0)
                .version(1L)
                .isActive(true)
                .createdBy(UUID.randomUUID())
                .build();

        frenchSubject = Subject.builder()
                .name("Français")
                .code("FR")
                .level(0)
                .version(1L)
                .isActive(true)
                .createdBy(UUID.randomUUID())
                .build();

        mathSubject = subjectRepository.save(mathSubject);
        frenchSubject = subjectRepository.save(frenchSubject);

        entityManager.flush(); // Ensure entities are persisted
        entityManager.clear(); // Clear the persistence context to avoid stale references

        testOffer = CourseOffer.builder()
                .title("Cours de Mathématiques")
                .description("Cours particulier de mathématiques niveau lycée")
                .subject(mathSubject)
                .level(CourseLevel.LYCEE)
                .courseType(CourseType.INDIVIDUAL)
                .budgetMin(BigDecimal.valueOf(20))
                .budgetMax(BigDecimal.valueOf(30))
                .totalHours(10)
                .sessionDuration(90)
                .sessionsPerWeek(2)
                .locationType(LocationType.STUDENT_HOME)
                .studentCity("Brussels")
                .studentPostalCode("1000")
                .status(CourseOfferStatus.OPEN)
                .publishedAt(LocalDateTime.now().minusDays(1))
                .teacherSelectionDeadline(LocalDateTime.now().plusDays(7))
                .createdBy(studentId)
                .requireVerifiedTeacher(true)
                .minTeacherRating(BigDecimal.valueOf(4.0))
                .viewCount(0)
                .applicationCount(0)
                .urgent(false)
                .featured(false)
                .build();

        expiredOffer = CourseOffer.builder()
                .title("Cours de Français expiré")
                .description("Cours expiré pour test")
                .subject(frenchSubject)
                .level(CourseLevel.COLLEGE)
                .courseType(CourseType.INDIVIDUAL)
                .budgetMin(BigDecimal.valueOf(15))
                .budgetMax(BigDecimal.valueOf(25))
                .totalHours(8)
                .sessionDuration(60)
                .locationType(LocationType.ONLINE)
                .studentCity("Antwerp")
                .status(CourseOfferStatus.OPEN)
                .publishedAt(LocalDateTime.now().minusDays(10))
                .teacherSelectionDeadline(LocalDateTime.now().minusDays(1))
                .createdBy(studentId)
                .viewCount(5)
                .applicationCount(2)
                .urgent(true)
                .featured(false)
                .build();
    }

    @Nested
    @DisplayName("Basic Repository Operations")
    class BasicOperationsTests {

        @Test
        @DisplayName("Should save and find course offer by ID")
        void saveAndFindById() {
            // When
            CourseOffer saved = courseOfferRepository.save(testOffer);

            // Then
            assertThat(saved.getId()).isNotNull();
            assertThat(saved.getTitle()).isEqualTo("Cours de Mathématiques");

            Optional<CourseOffer> found = courseOfferRepository.findById(saved.getId());
            assertThat(found).isPresent();
            assertThat(found.get().getSubject().getName()).isEqualTo("Mathématiques");
        }

        @Test
        @DisplayName("Should find offers by status")
        void findByStatus() {
            // Given
            courseOfferRepository.save(testOffer);
            courseOfferRepository.save(expiredOffer);

            // When
            List<CourseOffer> openOffers = courseOfferRepository.findByStatus(CourseOfferStatus.OPEN);

            // Then
            assertThat(openOffers).hasSize(2);
            assertThat(openOffers)
                    .extracting(CourseOffer::getStatus)
                    .containsOnly(CourseOfferStatus.OPEN);
        }

        @Test
        @DisplayName("Should find offers by student ID with pagination")
        void findByStudentId() {
            // Given
            courseOfferRepository.save(testOffer);
            courseOfferRepository.save(expiredOffer);

            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<CourseOffer> studentOffers = courseOfferRepository.findByStudentId(studentId, pageable);

            // Then
            assertThat(studentOffers.getContent()).hasSize(2);
            assertThat(studentOffers.getContent())
                    .extracting(CourseOffer::getCreatedBy)
                    .containsOnly(studentId);
        }
    }

    @Nested
    @DisplayName("Active and Expired Offers")
    class ActiveExpiredOffersTests {

        @Test
        @DisplayName("Should find active offers (non-expired)")
        void findActiveOffers() {
            // Given
            courseOfferRepository.save(testOffer);
            courseOfferRepository.save(expiredOffer);

            Pageable pageable = PageRequest.of(0, 10);
            LocalDateTime now = LocalDateTime.now();

            // When
            Page<CourseOffer> activeOffers = courseOfferRepository.findActiveOffers(now, pageable);

            // Then
            assertThat(activeOffers.getContent()).hasSize(1);
            assertThat(activeOffers.getContent().get(0).getTitle()).isEqualTo("Cours de Mathématiques");
        }

        @Test
        @DisplayName("Should find expired offers")
        void findExpiredOffers() {
            // Given
            courseOfferRepository.save(testOffer);
            courseOfferRepository.save(expiredOffer);

            LocalDateTime now = LocalDateTime.now();

            // When
            List<CourseOffer> expiredOffers = courseOfferRepository.findExpiredOffers(now);

            // Then
            assertThat(expiredOffers).hasSize(1);
            assertThat(expiredOffers.get(0).getTitle()).isEqualTo("Cours de Français expiré");
        }
    }

    @Nested
    @DisplayName("Advanced Search Tests")
    class AdvancedSearchTests {

        @Test
        @DisplayName("Should search offers by criteria")
        void searchOffers() {
            // Given
            courseOfferRepository.save(testOffer);
            courseOfferRepository.save(expiredOffer);

            Pageable pageable = PageRequest.of(0, 10);
            LocalDateTime now = LocalDateTime.now();

            // When
            Page<CourseOffer> results = courseOfferRepository.searchOffers(
                    "MATH",  // Use subject code instead of subject name
                    CourseLevel.LYCEE,
                    LocationType.STUDENT_HOME,
                    "Brussels",
                    BigDecimal.valueOf(15),
                    BigDecimal.valueOf(35),
                    now,
                    pageable
            );

            // Then
            assertThat(results.getContent()).hasSize(1);
            assertThat(results.getContent().getFirst().getSubject().getName()).isEqualTo("Mathématiques");
            assertThat(results.getContent().getFirst().getLevel()).isEqualTo(CourseLevel.LYCEE);
        }

        @Test
        @DisplayName("Should search offers by keyword")
        void searchByKeyword() {
            // Given
            courseOfferRepository.save(testOffer);
            courseOfferRepository.save(expiredOffer);

            Pageable pageable = PageRequest.of(0, 10);
            LocalDateTime now = LocalDateTime.now();

            // When
            Page<CourseOffer> results = courseOfferRepository.searchByKeyword("mathématiques", now, pageable);

            // Then
            assertThat(results.getContent()).hasSize(1);
            assertThat(results.getContent().get(0).getTitle()).containsIgnoringCase("mathématiques");
        }

        @Test
        @DisplayName("Should find offers by location")
        void findByLocation() {
            // Given
            courseOfferRepository.save(testOffer);
            courseOfferRepository.save(expiredOffer);

            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<CourseOffer> results = courseOfferRepository.findByLocation("Brussels", LocalDateTime.now(), pageable);

            // Then
            assertThat(results.getContent()).hasSize(1);
            assertThat(results.getContent().get(0).getStudentCity()).isEqualTo("Brussels");
        }
    }

    @Nested
    @DisplayName("Projection Tests")
    class ProjectionTests {

        @Test
        @DisplayName("Should return offer summaries")
        void findOfferSummaries() {
            // Given
            courseOfferRepository.save(testOffer);
            entityManager.flush();
            entityManager.clear();

            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<CourseOfferSummary> summaries =
                    courseOfferRepository.findOfferSummaries(pageable);

            // Then
            assertThat(summaries.getContent()).hasSize(1);

            CourseOfferSummary summary = summaries.getContent().getFirst();
            assertThat(summary.title()).isEqualTo("Cours de Mathématiques");
            assertThat(summary.subjectName()).isEqualTo("Mathématiques");
            assertThat(summary.level()).isEqualTo(CourseLevel.LYCEE);
            assertThat(summary.budgetMin()).isEqualByComparingTo(BigDecimal.valueOf(20));
            assertThat(summary.budgetMax()).isEqualByComparingTo(BigDecimal.valueOf(30));
        }

        @Test
        @DisplayName("Should return offer details")
        void findOfferDetails() {
            // Given
            CourseOffer saved = courseOfferRepository.save(testOffer);

            // When
            Optional<CourseOfferDetails> details =
                    courseOfferRepository.findOfferDetails(saved.getId());

            // Then
            assertThat(details).isPresent();

            CourseOfferDetails detail = details.get();
            assertThat(detail.title()).isEqualTo("Cours de Mathématiques");
            assertThat(detail.sessionDuration()).isEqualTo(90);
            assertThat(detail.locationType()).isEqualTo(LocationType.STUDENT_HOME);
            assertThat(detail.studentCity()).isEqualTo("Brussels");
        }
    }

    @Nested
    @DisplayName("Statistics Tests")
    class StatisticsTests {

        @Test
        @DisplayName("Should count offers by subject")
        void countCourseOffersBySubject() {
            // Given
            courseOfferRepository.save(testOffer);
            courseOfferRepository.save(expiredOffer);

            // When - Utiliser l'ID du subject au lieu du nom
            long mathCount = courseOfferRepository.countCourseOffersBySubject(mathSubject.getName());
            long frenchCount = courseOfferRepository.countCourseOffersBySubject(frenchSubject.getName());

            // Then
            assertThat(mathCount).isEqualTo(1);
            assertThat(frenchCount).isEqualTo(1);
        }

        @Test
        @DisplayName("Should count active offers by subject")
        void countActiveCourseOffersBySubject() {
            // Given
            courseOfferRepository.save(testOffer);

            CourseOffer completedOffer = CourseOffer.builder()
                    .title("Cours Terminé")
                    .subject(mathSubject)
                    .level(CourseLevel.LYCEE)
                    .courseType(CourseType.INDIVIDUAL)
                    .totalHours(10)
                    .sessionDuration(60)
                    .locationType(LocationType.ONLINE)
                    .status(CourseOfferStatus.COMPLETED)
                    .createdBy(studentId)
                    .build();
            courseOfferRepository.save(completedOffer);

            // When - Utiliser l'ID du subject
            long activeCount = courseOfferRepository.countActiveCourseOffersBySubject(mathSubject.getName());

            // Then
            assertThat(activeCount).isEqualTo(1);
        }

        @Test
        @DisplayName("Should count offers by status")
        void countByStatus() {
            // Given
            courseOfferRepository.save(testOffer);
            courseOfferRepository.save(expiredOffer);

            // When - Utiliser le record au lieu de Object[]
            List<StatusCount> statusCounts = courseOfferRepository.countByStatus();

            // Then
            assertThat(statusCounts).hasSize(1);
            StatusCount openCount = statusCounts.get(0);
            assertThat(openCount.status()).isEqualTo(CourseOfferStatus.OPEN);
            assertThat(openCount.count()).isEqualTo(2L);
        }
    }

    @Nested
    @DisplayName("Update Operations Tests")
    class UpdateOperationsTests {

        @Test
        @DisplayName("Should increment view count")
        void incrementViewCount() {
            // Given
            CourseOffer saved = courseOfferRepository.save(testOffer);
            assertThat(saved.getViewCount()).isEqualTo(0);

            // When
            courseOfferRepository.incrementViewCount(saved.getId());
            entityManager.flush();
            entityManager.clear();

            // Then
            CourseOffer updated = courseOfferRepository.findById(saved.getId()).orElseThrow();
            assertThat(updated.getViewCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("Should expire old offers")
        void expireOldOffers() {
            // Given
            courseOfferRepository.save(testOffer);
            courseOfferRepository.save(expiredOffer);

            LocalDateTime now = LocalDateTime.now();

            // When
            int expiredCount = courseOfferRepository.expireOldOffers(now);
            entityManager.flush();
            entityManager.clear();

            // Then
            assertThat(expiredCount).isEqualTo(1);

            CourseOffer updatedExpired = courseOfferRepository.findById(expiredOffer.getId()).orElseThrow();
            assertThat(updatedExpired.getStatus()).isEqualTo(CourseOfferStatus.EXPIRED);
        }

        @Test
        @DisplayName("Should update featured status")
        void updateFeaturedStatus() {
            // Given
            CourseOffer saved = courseOfferRepository.save(testOffer);
            entityManager.flush(); // Ensure it's persisted
            assertThat(saved.getFeatured()).isFalse();

            // When
            courseOfferRepository.updateFeaturedStatus(saved.getId(), true);
            entityManager.flush(); // Execute the update
            entityManager.clear(); // Clear the L1 cache

            // Then
            CourseOffer updated = courseOfferRepository.findById(saved.getId()).orElseThrow();
            assertThat(updated.getFeatured()).isTrue();
        }
    }

    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {

        @Test
        @DisplayName("Should check if student has active offer for subject")
        void hasActiveOfferForSubject() {
            // Given
            courseOfferRepository.save(testOffer);

            // When
            boolean hasMath = courseOfferRepository.hasActiveOfferForSubject(studentId, "Mathématiques");
            boolean hasPhysics = courseOfferRepository.hasActiveOfferForSubject(studentId, "Physique");

            // Then
            assertThat(hasMath).isTrue();
            assertThat(hasPhysics).isFalse();
        }

        @Test
        @DisplayName("Should count active offers by student")
        void countActiveOffersByStudent() {
            // Given
            courseOfferRepository.save(testOffer);
            courseOfferRepository.save(expiredOffer);

            // When
            long activeCount = courseOfferRepository.countActiveOffersByStudent(studentId);

            // Then
            assertThat(activeCount).isEqualTo(2); // Both offers are OPEN status
        }

        @Test
        @DisplayName("Should check existence by title and creator")
        void existsByTitleAndCreatedBy() {
            // Given
            courseOfferRepository.save(testOffer);

            // When
            boolean exists = courseOfferRepository.existsByTitleAndCreatedBy(
                    "Cours de Mathématiques", studentId);
            boolean notExists = courseOfferRepository.existsByTitleAndCreatedBy(
                    "Cours inexistant", studentId);

            // Then
            assertThat(exists).isTrue();
            assertThat(notExists).isFalse();
        }
    }

    @Nested
    @DisplayName("Specialized Search Tests")
    class SpecializedSearchTests {

        @Test
        @DisplayName("Should find urgent offers")
        void findUrgentOffers() {
            // Given
            courseOfferRepository.save(testOffer);
            courseOfferRepository.save(expiredOffer); // This one is urgent

            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<CourseOffer> urgentOffers = courseOfferRepository.findUrgentOffers(pageable);

            // Then
            assertThat(urgentOffers.getContent()).hasSize(1);
            assertThat(urgentOffers.getContent().get(0).getUrgent()).isTrue();
        }

        @Test
        @DisplayName("Should find recent offers")
        void findRecentOffers() {
            // Given
            courseOfferRepository.save(testOffer);
            courseOfferRepository.save(expiredOffer);

            LocalDateTime since = LocalDateTime.now().minusDays(2);
            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<CourseOffer> recentOffers = courseOfferRepository.findRecentOffers(since, pageable);

            // Then
            assertThat(recentOffers.getContent()).hasSize(1);
            assertThat(recentOffers.getContent().get(0).getTitle()).isEqualTo("Cours de Mathématiques");
        }
    }
}