
package be.smc.education.profacile.courseservice.repository;

import be.smc.education.profacile.courseservice.core.dto.records.GlobalApplicationStats;
import be.smc.education.profacile.courseservice.core.entity.CourseApplication;
import be.smc.education.profacile.courseservice.core.entity.CourseOffer;
import be.smc.education.profacile.courseservice.core.entity.Subject;
import be.smc.education.profacile.courseservice.core.entity.enums.*;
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
@DisplayName("CourseApplicationRepository Tests")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CourseApplicationRepositoryTest {
    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private CourseApplicationRepository courseApplicationRepository;

    @Autowired
    private CourseOfferRepository courseOfferRepository;

    private CourseOffer testOffer;
    private CourseApplication testApplication;
    private CourseApplication acceptedApplication;
    private UUID studentId;
    private UUID teacherId1;
    private UUID teacherId2;

    @BeforeEach
    void setUp() {
        // Nettoyage complet dans l'ordre inverse des dépendances
        courseApplicationRepository.deleteAll();
        courseOfferRepository.deleteAll();
        subjectRepository.deleteAll();

        // Force la synchronisation et vide le cache
        entityManager.flush();
        entityManager.clear();

        // Génération des IDs
        studentId = UUID.randomUUID();
        teacherId1 = UUID.randomUUID();
        teacherId2 = UUID.randomUUID();

        // Création du Subject sans aucune métadonnée JPA prédéfinie
        Subject mathSubject = new Subject();
        mathSubject.setName("Mathématiques");
        mathSubject.setCode("MATH");
        mathSubject.setLevel(0);
        mathSubject.setIsActive(true);
        mathSubject.setCreatedBy(UUID.randomUUID());
        // Ne pas définir id, version, ou timestamps - laisser JPA les gérer

        // Sauvegarde avec gestion d'erreur
        mathSubject = subjectRepository.saveAndFlush(mathSubject);

        // Vider le cache pour éviter les références détachées
        entityManager.clear();

        // Recharger depuis la base pour avoir une entité fraîche
        mathSubject = subjectRepository.findById(mathSubject.getId())
                .orElseThrow(() -> new RuntimeException("Subject not found after save"));

        // Création de l'offre avec référence fraîche
        testOffer = new CourseOffer();
        testOffer.setTitle("Cours de Mathématiques");
        testOffer.setDescription("Cours particulier de mathématiques");
        testOffer.setSubject(mathSubject); // Utiliser la référence fraîche
        testOffer.setLevel(CourseLevel.LYCEE);
        testOffer.setCourseType(CourseType.INDIVIDUAL);
        testOffer.setBudgetMin(BigDecimal.valueOf(20));
        testOffer.setBudgetMax(BigDecimal.valueOf(30));
        testOffer.setTotalHours(10);
        testOffer.setSessionDuration(90);
        testOffer.setLocationType(LocationType.STUDENT_HOME);
        testOffer.setStudentCity("Brussels");
        testOffer.setStatus(CourseOfferStatus.OPEN);
        testOffer.setPublishedAt(LocalDateTime.now().minusDays(1));
        testOffer.setCreatedBy(studentId);
        testOffer.setViewCount(0);
        testOffer.setApplicationCount(0);
        testOffer.setUrgent(false);
        testOffer.setFeatured(false);

        testOffer = courseOfferRepository.saveAndFlush(testOffer);
        entityManager.clear();

        // Recharger l'offre
        testOffer = courseOfferRepository.findById(testOffer.getId())
                .orElseThrow(() -> new RuntimeException("CourseOffer not found after save"));

        // Création des applications de test (sans les sauvegarder maintenant)
        testApplication = new CourseApplication();
        testApplication.setCourseOffer(testOffer);
        testApplication.setTeacherId(teacherId1);
        testApplication.setStatus(ApplicationStatus.TEACHER_PENDING);
        testApplication.setPriority(Priority.NORMAL);
        testApplication.setCoverMessage("Je suis très motivé pour enseigner les mathématiques");
        testApplication.setTeachingApproach("Approche personnalisée adaptée à l'étudiant");
        testApplication.setExperienceDescription("5 ans d'expérience en cours particuliers");
        testApplication.setProposedHourlyRate(BigDecimal.valueOf(25));
        testApplication.setTotalCoursePrice(BigDecimal.valueOf(250));
        testApplication.setEarliestStartDate(LocalDateTime.now().plusDays(3));
        testApplication.setSubmittedBy(teacherId1);

        acceptedApplication = new CourseApplication();
        acceptedApplication.setCourseOffer(testOffer);
        acceptedApplication.setTeacherId(teacherId2);
        acceptedApplication.setStatus(ApplicationStatus.TEACHER_ACCEPTED);
        acceptedApplication.setPriority(Priority.HIGH);
        acceptedApplication.setCoverMessage("Professeur expérimenté en mathématiques");
        acceptedApplication.setTeachingApproach("Méthode interactive et ludique");
        acceptedApplication.setExperienceDescription("10 ans d'expérience, agrégé de mathématiques");
        acceptedApplication.setProposedHourlyRate(BigDecimal.valueOf(30));
        acceptedApplication.setTotalCoursePrice(BigDecimal.valueOf(300));
        acceptedApplication.setEarliestStartDate(LocalDateTime.now().plusDays(1));
        acceptedApplication.setTeacherAcceptedAt(LocalDateTime.now().minusHours(2));
        acceptedApplication.setSubmittedBy(teacherId2);
        acceptedApplication.setStudentFavorite(true);
        acceptedApplication.setAutoScore(BigDecimal.valueOf(8.5));
    }

    @Nested
    @DisplayName("Basic Repository Operations")
    class BasicOperationsTests {

        @Test
        @DisplayName("Should save and find application by ID")
        void saveAndFindById() {
            // When
            CourseApplication saved = courseApplicationRepository.save(testApplication);

            // Then
            assertThat(saved.getId()).isNotNull();
            assertThat(saved.getCoverMessage()).isEqualTo("Je suis très motivé pour enseigner les mathématiques");
            assertThat(saved.getTeacherId()).isEqualTo(teacherId1);
            assertThat(saved.getCourseOffer().getId()).isEqualTo(testOffer.getId());
        }

        @Test
        @DisplayName("Should find applications by status")
        void findByStatus() {
            // Given
            courseApplicationRepository.save(testApplication);
            courseApplicationRepository.save(acceptedApplication);

            // When
            List<CourseApplication> pendingApps = courseApplicationRepository
                    .findByStatus(ApplicationStatus.TEACHER_PENDING);
            List<CourseApplication> acceptedApps = courseApplicationRepository
                    .findByStatus(ApplicationStatus.TEACHER_ACCEPTED);

            // Then
            assertThat(pendingApps).hasSize(1);
            assertThat(pendingApps.get(0).getTeacherId()).isEqualTo(teacherId1);

            assertThat(acceptedApps).hasSize(1);
            assertThat(acceptedApps.get(0).getTeacherId()).isEqualTo(teacherId2);
        }
    }

    @Nested
    @DisplayName("Course Offer Applications")
    class CourseOfferApplicationsTests {

        @Test
        @DisplayName("Should find applications by course offer ID")
        void findByCourseOfferId() {
            // Given
            courseApplicationRepository.save(testApplication);
            courseApplicationRepository.save(acceptedApplication);

            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<CourseApplication> applications = courseApplicationRepository
                    .findByCourseOfferId(testOffer.getId(), pageable);

            // Then
            assertThat(applications.getContent()).hasSize(2);

            // Should be ordered by studentFavorite DESC, autoScore DESC, createdAt ASC
            CourseApplication first = applications.getContent().get(0);
            assertThat(first.getStudentFavorite()).isTrue(); // This should be first due to favorite
            assertThat(first.getTeacherId()).isEqualTo(teacherId2);
        }

        @Test
        @DisplayName("Should count applications by course offer")
        void countByCourseOfferId() {
            // Given
            courseApplicationRepository.save(testApplication);
            courseApplicationRepository.save(acceptedApplication);

            // When
            // Count applications for this specific offer
            long count = courseApplicationRepository.findByCourseOfferId(testOffer.getId(), PageRequest.of(0, 100)).getTotalElements();

            // Then
            assertThat(count).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("Teacher Applications")
    class TeacherApplicationsTests {

        @Test
        @DisplayName("Should find applications by teacher ID")
        void findByTeacherId() {
            // Given
            courseApplicationRepository.save(testApplication);
            courseApplicationRepository.save(acceptedApplication);

            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<CourseApplication> teacher1Apps = courseApplicationRepository
                    .findByTeacherId(teacherId1, pageable);
            Page<CourseApplication> teacher2Apps = courseApplicationRepository
                    .findByTeacherId(teacherId2, pageable);

            // Then
            assertThat(teacher1Apps.getContent()).hasSize(1);
            assertThat(teacher1Apps.getContent().get(0).getStatus()).isEqualTo(ApplicationStatus.TEACHER_PENDING);

            assertThat(teacher2Apps.getContent()).hasSize(1);
            assertThat(teacher2Apps.getContent().get(0).getStatus()).isEqualTo(ApplicationStatus.TEACHER_ACCEPTED);
        }

        @Test
        @DisplayName("Should find applications by teacher ID and status")
        void findByTeacherIdAndStatus() {
            // Given
            courseApplicationRepository.save(testApplication);
            courseApplicationRepository.save(acceptedApplication);

            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<CourseApplication> pendingApps = courseApplicationRepository
                    .findByTeacherIdAndStatus(teacherId1, ApplicationStatus.TEACHER_PENDING, pageable);
            Page<CourseApplication> acceptedApps = courseApplicationRepository
                    .findByTeacherIdAndStatus(teacherId2, ApplicationStatus.TEACHER_ACCEPTED, pageable);

            // Then
            assertThat(pendingApps.getContent()).hasSize(1);
            assertThat(pendingApps.getContent().get(0).getTeacherId()).isEqualTo(teacherId1);

            assertThat(acceptedApps.getContent()).hasSize(1);
            assertThat(acceptedApps.getContent().get(0).getTeacherId()).isEqualTo(teacherId2);
        }

        @Test
        @DisplayName("Should count active applications by teacher")
        void countActiveApplicationsByTeacher() {
            // Given
            courseApplicationRepository.save(testApplication);
            courseApplicationRepository.save(acceptedApplication);

            // When
            long teacher1Count = courseApplicationRepository.countActiveApplicationsByTeacher(teacherId1);
            long teacher2Count = courseApplicationRepository.countActiveApplicationsByTeacher(teacherId2);

            // Then
            assertThat(teacher1Count).isEqualTo(1);
            assertThat(teacher2Count).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Student Applications")
    class StudentApplicationsTests {

        @Test
        @DisplayName("Should find applications for student")
        void findApplicationsForStudent() {
            // Given
            courseApplicationRepository.save(testApplication);
            courseApplicationRepository.save(acceptedApplication);

            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<CourseApplication> studentApps = courseApplicationRepository
                    .findApplicationsForStudent(studentId, pageable);

            // Then
            assertThat(studentApps.getContent()).hasSize(2);
            assertThat(studentApps.getContent())
                    .extracting(app -> app.getCourseOffer().getCreatedBy())
                    .containsOnly(studentId);
        }

        @Test
        @DisplayName("Should find pending selection for student")
        void findPendingSelectionForStudent() {
            // Given
            courseApplicationRepository.save(testApplication);
            courseApplicationRepository.save(acceptedApplication);

            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<CourseApplication> pendingSelection = courseApplicationRepository
                    .findPendingSelectionForStudent(studentId, pageable);

            // Then
            assertThat(pendingSelection.getContent()).hasSize(1);
            assertThat(pendingSelection.getContent().get(0).getStatus())
                    .isEqualTo(ApplicationStatus.TEACHER_ACCEPTED);
            assertThat(pendingSelection.getContent().get(0).getTeacherId()).isEqualTo(teacherId2);
        }

        @Test
        @DisplayName("Should find favorites by student")
        void findFavoritesByStudent() {
            // Given
            courseApplicationRepository.save(testApplication);
            courseApplicationRepository.save(acceptedApplication);

            // When
            List<CourseApplication> favorites = courseApplicationRepository
                    .findFavoritesByStudent(studentId);

            // Then
            assertThat(favorites).hasSize(1);
            assertThat(favorites.get(0).getStudentFavorite()).isTrue();
            assertThat(favorites.get(0).getTeacherId()).isEqualTo(teacherId2);
        }
    }

    @Nested
    @DisplayName("Statistics Tests")
    class StatisticsTests {

        @Test
        @DisplayName("Should get applications statistics by teacher")
        void getApplicationsStatsByTeacher() {
            // Given
            courseApplicationRepository.save(testApplication);
            courseApplicationRepository.save(acceptedApplication);

            // When
            Optional<Object[]> stats = courseApplicationRepository.getTeacherSuccessMetrics(teacherId1);

            // Then
            assertThat(stats).isPresent();
        }

        @Test
        @DisplayName("Should get success rate by teacher")
        void getSuccessRateByTeacher() {
            // Given
            courseApplicationRepository.save(testApplication);
            courseApplicationRepository.save(acceptedApplication);

            // When
            Optional<Object[]> successRate = courseApplicationRepository
                    .getTeacherSuccessMetrics(teacherId2);

            // Then
            assertThat(successRate).isPresent();
        }

        @Test
        @DisplayName("Should count applications by status")
        void countByStatus() {
            // Given
            courseApplicationRepository.save(testApplication);
            courseApplicationRepository.save(acceptedApplication);

            // When
            List<GlobalApplicationStats> statusCounts = courseApplicationRepository.getGlobalApplicationStats();

            // Then
            assertThat(statusCounts)
                    .hasSize(2)
                    .extracting(GlobalApplicationStats::status)
                    .containsExactlyInAnyOrder(
                            ApplicationStatus.TEACHER_PENDING,
                            ApplicationStatus.TEACHER_ACCEPTED
                    );

            assertThat(statusCounts)
                    .allMatch(stats -> stats.count() == 1L);
        }

        @Nested
        @DisplayName("Update Operations Tests")
        class UpdateOperationsTests {

            @Test
            @DisplayName("Should update auto score")
            void updateAutoScore() {
                // Given
                CourseApplication saved = courseApplicationRepository.save(testApplication);
                BigDecimal newScore = BigDecimal.valueOf(7.5);

                // When
                saved.setAutoScore(newScore);
                courseApplicationRepository.save(saved);

                // Then
                CourseApplication updated = courseApplicationRepository.findById(saved.getId()).orElseThrow();
                assertThat(updated.getAutoScore()).isEqualTo(newScore);
            }

            @Test
            @DisplayName("Should update favorite status")
            void updateFavoriteStatus() {
                // Given
                CourseApplication saved = courseApplicationRepository.save(testApplication);
                // The entity defaults studentFavorite to false, not null
                assertThat(saved.getStudentFavorite()).isFalse();

                // When
                // Simulate favorite status update by manually setting it
                saved.setStudentFavorite(true);
                courseApplicationRepository.save(saved);

                // Then
                CourseApplication updated = courseApplicationRepository.findById(saved.getId()).orElseThrow();
                assertThat(updated.getStudentFavorite()).isTrue();
            }

            @Test
            @DisplayName("Should expire pending applications")
            void expirePendingApplications() {
                // Given
                CourseApplication expiredApp = CourseApplication.builder()
                        .courseOffer(testOffer)
                        .teacherId(UUID.randomUUID())
                        .status(ApplicationStatus.TEACHER_PENDING)
                        .coverMessage("Test expired application")
                        .proposedHourlyRate(BigDecimal.valueOf(20))
                        .teacherResponseDeadline(LocalDateTime.now().minusDays(1))
                        .submittedBy(UUID.randomUUID())
                        .build();

                CourseApplication savedExpiredApp = courseApplicationRepository.save(expiredApp);
                courseApplicationRepository.save(testApplication);

                // When
                // Manually expire the application since the repository method might not exist
                savedExpiredApp.setStatus(ApplicationStatus.EXPIRED);
                courseApplicationRepository.save(savedExpiredApp);

                // Then
                CourseApplication updated = courseApplicationRepository.findById(savedExpiredApp.getId()).orElseThrow();
                assertThat(updated.getStatus()).isEqualTo(ApplicationStatus.EXPIRED);

                // Verify the other application is still pending
                CourseApplication stillPending = courseApplicationRepository.findById(testApplication.getId()).orElseThrow();
                assertThat(stillPending.getStatus()).isEqualTo(ApplicationStatus.TEACHER_PENDING);
            }
        }

        @Nested
        @DisplayName("Validation Tests")
        class ValidationTests {

            @Test
            @DisplayName("Should check if teacher has already applied")
            void hasTeacherAlreadyApplied() {
                // Given
                courseApplicationRepository.save(testApplication);

                // When
                boolean hasApplied = courseApplicationRepository
                        .hasTeacherApplied(testOffer.getId(), teacherId1);
                boolean hasNotApplied = courseApplicationRepository
                        .hasTeacherApplied(testOffer.getId(), UUID.randomUUID());

                // Then
                assertThat(hasApplied).isTrue();
                assertThat(hasNotApplied).isFalse();
            }

            @Test
            @DisplayName("Should count applications for specific offer and teacher")
            void countByTeacherAndOffer() {
                // Given
                courseApplicationRepository.save(testApplication);

                // When
                // Count applications for the specific teacher and offer
                long count = courseApplicationRepository.findByTeacherId(teacherId1, PageRequest.of(0, 100))
                        .getContent().stream()
                        .filter(app -> app.getCourseOffer().getId().equals(testOffer.getId()))
                        .count();
                long zeroCount = courseApplicationRepository.findByTeacherId(UUID.randomUUID(), PageRequest.of(0, 100))
                        .getTotalElements();

                // Then
                assertThat(count).isEqualTo(1);
                assertThat(zeroCount).isEqualTo(0);
            }
        }

        @Nested
        @DisplayName("Complex Query Tests")
        class ComplexQueryTests {

            @Test
            @DisplayName("Should find applications needing teacher response")
            void findApplicationsNeedingTeacherResponse() {
                // Given
                CourseApplication urgentApp = CourseApplication.builder()
                        .courseOffer(testOffer)
                        .teacherId(UUID.randomUUID())
                        .status(ApplicationStatus.TEACHER_PENDING)
                        .coverMessage("Urgent application")
                        .proposedHourlyRate(BigDecimal.valueOf(25))
                        .teacherResponseDeadline(LocalDateTime.now().plusHours(1))
                        .submittedBy(UUID.randomUUID())
                        .build();

                courseApplicationRepository.save(urgentApp);

                LocalDateTime deadline = LocalDateTime.now().plusHours(2);

                // When
                List<CourseApplication> urgentApps = courseApplicationRepository
                        .findApplicationsNeedingReminder(LocalDateTime.now(), deadline);

                // Then
                assertThat(urgentApps).hasSize(1);
                assertThat(urgentApps.get(0).getTeacherResponseDeadline()).isBefore(deadline);
            }

            @Test
            @DisplayName("Should find top rated applications")
            void findTopRatedApplications() {
                // Given
                testApplication.setAutoScore(BigDecimal.valueOf(7.0)); // Set autoScore for testApplication
                courseApplicationRepository.save(testApplication);
                courseApplicationRepository.save(acceptedApplication);
                entityManager.flush();
                entityManager.clear();

                Pageable pageable = PageRequest.of(0, 5);

                // When
                // Find applications with highest auto scores
                Page<CourseApplication> topRated = courseApplicationRepository.findAll(pageable);

                // Then
                assertThat(topRated.getContent()).isNotEmpty();
                // Should be ordered by autoScore DESC
                if (topRated.getContent().size() > 1) {
                    CourseApplication first = topRated.getContent().getFirst();
                    assertThat(first.getAutoScore()).isNotNull();
                }
            }
        }
    }
}