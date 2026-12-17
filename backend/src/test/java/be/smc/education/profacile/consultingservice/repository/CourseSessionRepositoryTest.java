package be.smc.education.profacile.courseservice.repository;

import be.smc.education.profacile.courseservice.core.dto.records.*;
import be.smc.education.profacile.courseservice.core.entity.CourseOffer;
import be.smc.education.profacile.courseservice.core.entity.CourseSession;
import be.smc.education.profacile.courseservice.core.entity.Subject;
import be.smc.education.profacile.courseservice.core.entity.enums.*;
import org.junit.jupiter.api.*;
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
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("CourseSessionRepository Tests")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CourseSessionRepositoryTest {
    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CourseSessionRepository courseSessionRepository;

    @Autowired
    private CourseOfferRepository courseOfferRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    private CourseOffer testOffer;
    private CourseSession testSession;
    private CourseSession completedSession;
    private UUID studentId;
    private UUID teacherId;

    @BeforeEach
    void setUp() {
        subjectRepository.deleteAll();
        courseOfferRepository.deleteAll();
        courseSessionRepository.deleteAll();
        entityManager.flush();

        studentId = UUID.randomUUID();
        teacherId = UUID.randomUUID();

        Subject mathSubject = Subject.builder()
               // .id(UUID.randomUUID())
                .name("Mathématiques")
                .code("MATH")
                .level(0)
                .version(1L)
                .isActive(true)
                .createdBy(UUID.randomUUID())
                .build();

        mathSubject = subjectRepository.save(mathSubject);

        // Create test course offer
        testOffer = CourseOffer.builder()
                .title("Cours de Mathématiques")
                .description("Cours particulier de mathématiques")
                .subject(mathSubject)
                .level(CourseLevel.LYCEE)
                .courseType(CourseType.INDIVIDUAL)
                .budgetMin(BigDecimal.valueOf(20))
                .budgetMax(BigDecimal.valueOf(30))
                .totalHours(10)
                .sessionDuration(90)
                .locationType(LocationType.STUDENT_HOME)
                .studentCity("Brussels")
                .status(CourseOfferStatus.IN_PROGRESS)
                .selectedTeacherId(teacherId)
                .createdBy(studentId)
                .viewCount(0)
                .applicationCount(0)
                .urgent(false)
                .featured(false)
                .build();

        testOffer = courseOfferRepository.save(testOffer);

        // Create test sessions
        testSession = CourseSession.builder()
                .courseOffer(testOffer)
                .teacherId(teacherId)
                .studentId(studentId)
                .sessionNumber(1)
                .scheduledStartTime(LocalDateTime.now().plusDays(1))
                .scheduledEndTime(LocalDateTime.now().plusDays(1).plusMinutes(90))
                .plannedDurationMinutes(90)
                .status(SessionStatus.SCHEDULED)
                .locationType(LocationType.STUDENT_HOME)
                .lessonTitle("Introduction aux équations")
                .lessonObjectives("Comprendre les équations du premier degré")
                .priority(Priority.NORMAL)
                .createdBy(teacherId)
                .build();

        completedSession = CourseSession.builder()
                .courseOffer(testOffer)
                .teacherId(teacherId)
                .studentId(studentId)
                .sessionNumber(2)
                .scheduledStartTime(LocalDateTime.now().minusDays(1))
                .scheduledEndTime(LocalDateTime.now().minusDays(1).plusMinutes(90))
                .actualStartTime(LocalDateTime.now().minusDays(1))
                .actualEndTime(LocalDateTime.now().minusDays(1).plusMinutes(85))
                .plannedDurationMinutes(90)
                .actualDurationMinutes(85)
                .status(SessionStatus.COMPLETED)
                .locationType(LocationType.STUDENT_HOME)
                .lessonTitle("Résolution d'équations")
                .lessonObjectives("Maîtriser la résolution d'équations")
                .teacherNotes("Très bonne session, étudiant motivé")
                .studentParticipationScore(BigDecimal.valueOf(4.5))
                .studentUnderstandingLevel(BigDecimal.valueOf(4.8))
                .homeworkAssigned("Exercices 1 à 10 page 45")
                .createdBy(teacherId)
                .build();
    }

    @Nested
    @DisplayName("Basic Repository Operations")
    class BasicOperationsTests {

        @Test
        @DisplayName("Should save and find session by ID")
        void saveAndFindById() {
            // When
            CourseSession saved = courseSessionRepository.save(testSession);

            // Then
            assertThat(saved.getId()).isNotNull();
            assertThat(saved.getLessonTitle()).isEqualTo("Introduction aux équations");

            Optional<CourseSession> found = courseSessionRepository.findById(saved.getId());
            assertThat(found).isPresent();
            assertThat(found.get().getStatus()).isEqualTo(SessionStatus.SCHEDULED);
        }

        @Test
        @DisplayName("Should find sessions by status")
        void findByStatus() {
            // Given
            courseSessionRepository.save(testSession);
            courseSessionRepository.save(completedSession);

            // When
            List<CourseSession> scheduledSessions = courseSessionRepository.findByStatus(SessionStatus.SCHEDULED);
            List<CourseSession> completedSessions = courseSessionRepository.findByStatus(SessionStatus.COMPLETED);

            // Then
            assertThat(scheduledSessions).hasSize(1);
            assertThat(scheduledSessions.getFirst().getSessionNumber()).isEqualTo(1);

            assertThat(completedSessions).hasSize(1);
            assertThat(completedSessions.getFirst().getSessionNumber()).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("Course Offer Sessions")
    class CourseOfferSessionsTests {

        @Test
        @DisplayName("Should find sessions by course offer ID")
        void findByCourseOfferId() {
            // Given
            courseSessionRepository.save(testSession);
            courseSessionRepository.save(completedSession);

            // When
            List<CourseSession> sessions = courseSessionRepository.findByCourseOfferId(testOffer.getId());

            // Then
            assertThat(sessions).hasSize(2);
            // Should be ordered by session number ASC
            assertThat(sessions.get(0).getSessionNumber()).isEqualTo(1);
            assertThat(sessions.get(1).getSessionNumber()).isEqualTo(2);
        }

        @Test
        @DisplayName("Should find sessions in order")
        void findOfferSessionsInOrder() {
            // Given
            courseSessionRepository.save(testSession);
            courseSessionRepository.save(completedSession);

            // When
            List<CourseSession> sessions = courseSessionRepository.findOfferSessionsInOrder(testOffer.getId());

            // Then
            assertThat(sessions).hasSize(2);
            assertThat(sessions.get(0).getSessionNumber()).isEqualTo(1);
            assertThat(sessions.get(1).getSessionNumber()).isEqualTo(2);
        }

        @Test
        @DisplayName("Should check if student has completed sessions")
        void existsSessionByOfferStudentAndStatus() {
            // Given
            courseSessionRepository.save(completedSession);

            // When
            boolean hasCompletedSession = courseSessionRepository.existsSessionByOfferStudentAndStatus(
                    testOffer.getId(), studentId, SessionStatus.COMPLETED);

            // Then
            assertThat(hasCompletedSession).isTrue();
        }
    }

    @Nested
    @DisplayName("Teacher Sessions")
    class TeacherSessionsTests {

        @Test
        @DisplayName("Should find sessions by teacher ID")
        void findByTeacherId() {
            // Given
            courseSessionRepository.save(testSession);
            courseSessionRepository.save(completedSession);

            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<CourseSession> teacherSessions = courseSessionRepository.findByTeacherId(teacherId, pageable);

            // Then
            assertThat(teacherSessions.getContent()).hasSize(2);
            assertThat(teacherSessions.getContent())
                    .extracting(CourseSession::getTeacherId)
                    .containsOnly(teacherId);
        }

        @Test
        @DisplayName("Should find teacher schedule between dates")
        void findTeacherScheduleBetween() {
            // Given
            courseSessionRepository.save(testSession);
            courseSessionRepository.save(completedSession);

            LocalDateTime start = LocalDateTime.now().minusDays(2);
            LocalDateTime end = LocalDateTime.now().plusDays(2);

            // When
            List<CourseSession> schedule = courseSessionRepository
                    .findTeacherScheduleBetween(teacherId, start, end);

            // Then
            assertThat(schedule).hasSize(2);
            // Should be ordered by scheduled start time ASC
            assertThat(schedule.get(0).getScheduledStartTime())
                    .isBefore(schedule.get(1).getScheduledStartTime());
        }

        @Test
        @DisplayName("Should find upcoming sessions for teacher")
        void findUpcomingTeacherSessions() {
            // Given
            courseSessionRepository.save(testSession);
            courseSessionRepository.save(completedSession);

            LocalDateTime now = LocalDateTime.now();
            Pageable pageable = PageRequest.of(0, 10);

            // When
            List<CourseSession> upcomingSessions = courseSessionRepository
                    .findUpcomingTeacherSessions(teacherId, now, pageable);

            // Then
            assertThat(upcomingSessions).hasSize(1);
            assertThat(upcomingSessions.get(0).getSessionNumber()).isEqualTo(1);
            assertThat(upcomingSessions.get(0).getScheduledStartTime()).isAfter(now);
        }

        @Test
        @DisplayName("Should count active sessions by teacher")
        void countActiveSessionsByTeacher() {
            // Given
            courseSessionRepository.save(testSession);
            courseSessionRepository.save(completedSession);

            // When
            long activeCount = courseSessionRepository.countActiveSessionsByTeacher(teacherId);

            // Then
            assertThat(activeCount).isEqualTo(1); // Only the scheduled session is active
        }
    }

    @Nested
    @DisplayName("Student Sessions")
    class StudentSessionsTests {

        @Test
        @DisplayName("Should find sessions by student ID")
        void findByStudentId() {
            // Given
            courseSessionRepository.save(testSession);
            courseSessionRepository.save(completedSession);

            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<CourseSession> studentSessions = courseSessionRepository.findByStudentId(studentId, pageable);

            // Then
            assertThat(studentSessions.getContent()).hasSize(2);
            assertThat(studentSessions.getContent())
                    .extracting(CourseSession::getStudentId)
                    .containsOnly(studentId);
        }

        @Test
        @DisplayName("Should find student schedule between dates")
        void findStudentScheduleBetween() {
            // Given
            courseSessionRepository.save(testSession);
            courseSessionRepository.save(completedSession);

            LocalDateTime start = LocalDateTime.now().minusDays(2);
            LocalDateTime end = LocalDateTime.now().plusDays(2);

            // When
            List<CourseSession> schedule = courseSessionRepository
                    .findStudentScheduleBetween(studentId, start, end);

            // Then
            assertThat(schedule).hasSize(2);
            assertThat(schedule)
                    .extracting(CourseSession::getStudentId)
                    .containsOnly(studentId);
        }

        @Test
        @DisplayName("Should find upcoming sessions for student")
        void findUpcomingStudentSessions() {
            // Given
            courseSessionRepository.save(testSession);
            courseSessionRepository.save(completedSession);

            LocalDateTime now = LocalDateTime.now();
            Pageable pageable = PageRequest.of(0, 10);

            // When
            List<CourseSession> upcomingSessions = courseSessionRepository
                    .findUpcomingStudentSessions(studentId, now, pageable);

            // Then
            assertThat(upcomingSessions).hasSize(1);
            assertThat(upcomingSessions.get(0).getStudentId()).isEqualTo(studentId);
            assertThat(upcomingSessions.get(0).getScheduledStartTime()).isAfter(now);
        }

        @Test
        @DisplayName("Should get student progress by subject")
        void getStudentProgressBySubject() {
            // Given
            courseSessionRepository.save(completedSession);

            // When
            List<StudentProgressBySubject> progress = courseSessionRepository.getStudentProgressBySubject(studentId);

            // Then
            assertThat(progress).hasSize(1);
            StudentProgressBySubject progressItem = progress.get(0);
            assertThat(progressItem.subject()).isEqualTo("Mathématiques"); // subject
            assertThat(progressItem.totalSessions()).isEqualTo(1L); // totalSessions
        }
    }

    @Nested
    @DisplayName("Schedule Management")
    class ScheduleManagementTests {

        @Test
        @DisplayName("Should find scheduled sessions between dates")
        void findScheduledBetween() {
            // Given
            courseSessionRepository.save(testSession);
            courseSessionRepository.save(completedSession);

            LocalDateTime start = LocalDateTime.now().minusDays(2);
            LocalDateTime end = LocalDateTime.now().plusDays(2);

            // When
            List<CourseSession> scheduled = courseSessionRepository.findScheduledBetween(start, end);

            // Then
            assertThat(scheduled).hasSize(1); // Only the scheduled one should be found
            assertThat(scheduled.get(0).getStatus()).isEqualTo(SessionStatus.SCHEDULED);
        }

        @Test
        @DisplayName("Should check for teacher scheduling conflicts")
        void hasTeacherConflict() {
            // Given
            courseSessionRepository.save(testSession);

            LocalDateTime conflictStart = testSession.getScheduledStartTime().minusMinutes(30);
            LocalDateTime conflictEnd = testSession.getScheduledEndTime().minusMinutes(30);

            // When
            boolean hasConflict = courseSessionRepository.hasTeacherConflict(
                    teacherId, conflictStart, conflictEnd, UUID.randomUUID());

            // Then
            assertThat(hasConflict).isTrue();
        }

        @Test
        @DisplayName("Should check for student scheduling conflicts")
        void hasStudentConflict() {
            // Given
            courseSessionRepository.save(testSession);

            LocalDateTime conflictStart = testSession.getScheduledStartTime().minusMinutes(30);
            LocalDateTime conflictEnd = testSession.getScheduledEndTime().minusMinutes(30);

            // When
            boolean hasConflict = courseSessionRepository.hasStudentConflict(
                    studentId, conflictStart, conflictEnd, UUID.randomUUID());

            // Then
            assertThat(hasConflict).isTrue();
        }

        @Test
        @DisplayName("Should not find conflict for different time slots")
        void noSchedulingConflict() {
            // Given
            courseSessionRepository.save(testSession);

            LocalDateTime noConflictStart = testSession.getScheduledEndTime().plusHours(1);
            LocalDateTime noConflictEnd = noConflictStart.plusMinutes(90);

            // When
            boolean hasConflict = courseSessionRepository.hasTeacherConflict(
                    teacherId, noConflictStart, noConflictEnd, UUID.randomUUID());

            // Then
            assertThat(hasConflict).isFalse();
        }

        @Test
        @DisplayName("Should check if session can be started")
        void canSessionBeStarted() {
            // Given
            CourseSession confirmedSession = CourseSession.builder()
                    .courseOffer(testOffer)
                    .teacherId(teacherId)
                    .studentId(studentId)
                    .sessionNumber(3)
                    .scheduledStartTime(LocalDateTime.now().minusMinutes(5))
                    .scheduledEndTime(LocalDateTime.now().minusMinutes(5).plusMinutes(90))
                    .plannedDurationMinutes(90)
                    .status(SessionStatus.CONFIRMED)
                    .locationType(LocationType.STUDENT_HOME)
                    .createdBy(teacherId)
                    .build();
            courseSessionRepository.save(confirmedSession);

            LocalDateTime now = LocalDateTime.now();
            LocalDateTime tooEarly = now.minusHours(2);

            // When
            boolean canStart = courseSessionRepository.canSessionBeStarted(
                    confirmedSession.getId(), now, tooEarly);

            // Then
            assertThat(canStart).isTrue();
        }
    }

    @Nested
    @DisplayName("Statistics Tests")
    class StatisticsTests {

        @Test
        @DisplayName("Should count sessions by status")
        void countByStatus() {
            // Given
            courseSessionRepository.save(testSession);
            courseSessionRepository.save(completedSession);

            // When
            List<SessionStatusCount> statusCounts = courseSessionRepository.countByStatus();

            // Then
            assertThat(statusCounts).hasSize(2);

            boolean foundScheduled = false;
            boolean foundCompleted = false;

            for (SessionStatusCount row : statusCounts) {
                SessionStatus status = row.status();
                Long count = row.count();

                if (status == SessionStatus.SCHEDULED) {
                    foundScheduled = true;
                    assertThat(count).isEqualTo(1L);
                } else if (status == SessionStatus.COMPLETED) {
                    foundCompleted = true;
                    assertThat(count).isEqualTo(1L);
                }
            }

            assertThat(foundScheduled).isTrue();
            assertThat(foundCompleted).isTrue();
        }

        @Test
        @DisplayName("Should get average session duration by teacher")
        void getAverageSessionDurationByTeacher() {
            // Given
            courseSessionRepository.save(testSession);
            courseSessionRepository.save(completedSession);

            // When
            List<TeacherAverageDuration> stats = courseSessionRepository.getAverageDuration();

            // Then
            assertThat(stats).hasSize(1);
            TeacherAverageDuration row = stats.get(0);
            assertThat(row.teacherId()).isEqualTo(teacherId); // teacherId
            assertThat(row.averageDurationMinutes()).isNotNull(); // average duration
            assertThat(row.sessionCount()).isEqualTo(1L); // count of completed sessions
        }

        @Test
        @DisplayName("Should get teacher performance stats")
        void getTeacherPerformanceStats() {
            // Given
            courseSessionRepository.save(testSession);
            courseSessionRepository.save(completedSession);
            entityManager.flush();
            entityManager.clear();

            // When
            TeacherPerformanceStats stats = courseSessionRepository
                    .getTeacherPerformanceStats(teacherId).orElseThrow();

            // Then
            assertThat(stats.teacherId()).isEqualTo(teacherId);
            assertThat(stats.totalSessions()).isEqualTo(2L);
            assertThat(stats.completedSessions()).isEqualTo(1L);
            assertThat(stats.cancelledSessions()).isEqualTo(0L);
            assertThat(stats.avgLateMinutes()).isEqualTo(0.0);
        }

        @Test
        @DisplayName("Should get offer progress")
        void getOfferProgress() {
            // Given
            courseSessionRepository.save(testSession);
            courseSessionRepository.save(completedSession);

            // When
            Optional<OfferProgress> progressOptional = courseSessionRepository.getOfferProgress(testOffer.getId());

            // Then
            assertThat(progressOptional).isPresent();
            OfferProgress progress = progressOptional.get();
            assertThat(progress.totalSessions()).isEqualTo(2L);
            assertThat(progress.completedSessions()).isEqualTo(1L);
            assertThat(progress.upcomingSessions()).isEqualTo(1L);
        }
    }

    @Nested
    @DisplayName("Reminder Tests")
    class ReminderTests {

        @Test
        @DisplayName("Should find sessions needing 24h reminder")
        void findSessionsNeeding24hReminder() {
            // Given
            CourseSession reminderSession = CourseSession.builder()
                    .courseOffer(testOffer)
                    .teacherId(teacherId)
                    .studentId(studentId)
                    .sessionNumber(3)
                    .scheduledStartTime(LocalDateTime.now().plusHours(23).plusMinutes(30))
                    .scheduledEndTime(LocalDateTime.now().plusHours(23).plusMinutes(30).plusMinutes(90))
                    .plannedDurationMinutes(90)
                    .status(SessionStatus.SCHEDULED)
                    .locationType(LocationType.STUDENT_HOME)
                    .reminderSent24h(false)
                    .createdBy(teacherId)
                    .build();
            courseSessionRepository.save(reminderSession);

            LocalDateTime start24h = LocalDateTime.now().plusHours(23);
            LocalDateTime end24h = LocalDateTime.now().plusHours(25);

            // When
            List<CourseSession> sessions = courseSessionRepository
                    .findSessionsNeeding24hReminder(start24h, end24h);

            // Then
            assertThat(sessions).hasSize(1);
            assertThat(sessions.get(0).getReminderSent24h()).isFalse();
        }

        @Test
        @DisplayName("Should find sessions needing 2h reminder")
        void findSessionsNeeding2hReminder() {
            // Given
            CourseSession reminderSession = CourseSession.builder()
                    .courseOffer(testOffer)
                    .teacherId(teacherId)
                    .studentId(studentId)
                    .sessionNumber(3)
                    .scheduledStartTime(LocalDateTime.now().plusHours(1).plusMinutes(30))
                    .scheduledEndTime(LocalDateTime.now().plusHours(1).plusMinutes(30).plusMinutes(90))
                    .plannedDurationMinutes(90)
                    .status(SessionStatus.SCHEDULED)
                    .locationType(LocationType.STUDENT_HOME)
                    .reminderSent2h(false)
                    .createdBy(teacherId)
                    .build();
            courseSessionRepository.save(reminderSession);

            LocalDateTime start2h = LocalDateTime.now().plusHours(1);
            LocalDateTime end2h = LocalDateTime.now().plusHours(3);

            // When
            List<CourseSession> sessions = courseSessionRepository
                    .findSessionsNeeding2hReminder(start2h, end2h);

            // Then
            assertThat(sessions).hasSize(1);
            assertThat(sessions.get(0).getReminderSent2h()).isFalse();
        }

        @Test
        @DisplayName("Should mark reminders as sent")
        void markRemindersSent() {
            // Given
            CourseSession saved = courseSessionRepository.save(testSession);
            entityManager.flush(); // Ensure the entity is persisted

            // Verify initial state
            assertThat(saved.getReminderSent24h()).isFalse(); // Updated to expect false instead of null

            // When
            courseSessionRepository.markReminder24hSent(List.of(saved.getId()));
            entityManager.flush(); // Force the update to be executed
            entityManager.clear(); // Clear the persistence context to force a fresh fetch

            // Then
            CourseSession updated = courseSessionRepository.findById(saved.getId()).orElseThrow();
            assertThat(updated.getReminderSent24h()).isTrue();
        }
    }

    @Nested
    @DisplayName("Attendance Tests")
    class AttendanceTests {

        @Test
        @DisplayName("Should get student attendance stats")
        void getStudentAttendanceStats() {
            // Given
            CourseSession presentSession = CourseSession.builder()
                    .courseOffer(testOffer)
                    .teacherId(teacherId)
                    .studentId(studentId)
                    .sessionNumber(3)
                    .scheduledStartTime(LocalDateTime.now().minusDays(1))
                    .scheduledEndTime(LocalDateTime.now().minusDays(1).plusMinutes(90))
                    .actualStartTime(LocalDateTime.now().minusDays(1))
                    .actualEndTime(LocalDateTime.now().minusDays(1).plusMinutes(90))
                    .plannedDurationMinutes(90)
                    .actualDurationMinutes(90)
                    .status(SessionStatus.COMPLETED)
                    .locationType(LocationType.STUDENT_HOME)
                    .studentPresent(true)
                    .createdBy(teacherId)
                    .build();

            CourseSession absentSession = CourseSession.builder()
                    .courseOffer(testOffer)
                    .teacherId(teacherId)
                    .studentId(studentId)
                    .sessionNumber(4)
                    .scheduledStartTime(LocalDateTime.now().minusDays(2))
                    .scheduledEndTime(LocalDateTime.now().minusDays(2).plusMinutes(90))
                    .plannedDurationMinutes(90)
                    .status(SessionStatus.STUDENT_ABSENT)
                    .locationType(LocationType.STUDENT_HOME)
                    .studentPresent(false)
                    .createdBy(teacherId)
                    .build();

            courseSessionRepository.save(presentSession);
            courseSessionRepository.save(absentSession);

            // When
            List<StudentAttendanceStats> stats = courseSessionRepository.getStudentAttendanceStats();

            // Then
            assertThat(stats).hasSize(1);
            StudentAttendanceStats row = stats.get(0);
            assertThat(row.studentId()).isEqualTo(studentId); // studentId
            assertThat(row.totalSessions()).isEqualTo(2L); // totalSessions
            assertThat(row.presentSessions()).isEqualTo(1L); // presentSessions
            assertThat(row.absentSessions()).isEqualTo(1L); // absentSessions
        }
    }

    @Nested
    @DisplayName("Billing Tests")
    class BillingTests {

        @Test
        @DisplayName("Should find sessions pending payment")
        void findSessionsPendingPayment() {
            // Given
            CourseSession pendingSession = CourseSession.builder()
                    .courseOffer(testOffer)
                    .teacherId(teacherId)
                    .studentId(studentId)
                    .sessionNumber(3)
                    .scheduledStartTime(LocalDateTime.now().minusDays(1))
                    .scheduledEndTime(LocalDateTime.now().minusDays(1).plusMinutes(90))
                    .actualStartTime(LocalDateTime.now().minusDays(1))
                    .actualEndTime(LocalDateTime.now().minusDays(1).plusMinutes(90))
                    .plannedDurationMinutes(90)
                    .actualDurationMinutes(90)
                    .status(SessionStatus.COMPLETED)
                    .locationType(LocationType.STUDENT_HOME)
                    .paymentStatus("PENDING")
                    .invoiceGenerated(false)
                    .createdBy(teacherId)
                    .build();
            courseSessionRepository.save(pendingSession);

            // When
            List<CourseSession> pendingSessions = courseSessionRepository.findSessionsPendingPayment();

            // Then
            assertThat(pendingSessions).hasSize(1);
            assertThat(pendingSessions.get(0).getPaymentStatus()).isEqualTo("PENDING");
        }

        @Test
        @DisplayName("Should get teacher revenue between dates")
        void getTeacherRevenueBetween() {
            // Given
            CourseSession paidSession = CourseSession.builder()
                    .courseOffer(testOffer)
                    .teacherId(teacherId)
                    .studentId(studentId)
                    .sessionNumber(3)
                    .scheduledStartTime(LocalDateTime.now().minusDays(1))
                    .scheduledEndTime(LocalDateTime.now().minusDays(1).plusMinutes(90))
                    .actualStartTime(LocalDateTime.now().minusDays(1))
                    .actualEndTime(LocalDateTime.now().minusDays(1).plusMinutes(90))
                    .plannedDurationMinutes(90)
                    .actualDurationMinutes(90)
                    .status(SessionStatus.COMPLETED)
                    .locationType(LocationType.STUDENT_HOME)
                    .sessionFee(BigDecimal.valueOf(30))
                    .travelFee(BigDecimal.valueOf(5))
                    .totalAmount(BigDecimal.valueOf(35))
                    .paymentStatus("PAID")
                    .createdBy(teacherId)
                    .build();
            courseSessionRepository.save(paidSession);

            LocalDateTime start = LocalDateTime.now().minusDays(2);
            LocalDateTime end = LocalDateTime.now();

            // When
            List<TeacherRevenue> revenue = courseSessionRepository.getTeacherRevenueBetween(start, end);

            // Then
            assertThat(revenue).hasSize(1);
            TeacherRevenue revenueItem = revenue.get(0);
            assertThat(revenueItem.teacherId()).isEqualTo(teacherId); // teacherId
            assertThat(revenueItem.sessionCount()).isEqualTo(1L); // sessionCount
        }
    }

    @Nested
    @DisplayName("Analysis Tests")
    class AnalysisTests {

        @Test
        @DisplayName("Should get monthly activity report")
        void getMonthlyActivityReport() {
            // Given
            courseSessionRepository.save(completedSession);

            LocalDateTime start = LocalDateTime.now().minusDays(2);
            LocalDateTime end = LocalDateTime.now();

            // When
            List<MonthlyActivityReport> report = courseSessionRepository.getMonthlyActivityReport(start, end);

            // Then
            assertThat(report).isNotEmpty();
        }

        @Test
        @DisplayName("Should get efficiency by time slot")
        void getEfficiencyByTimeSlot() {
            // Given
            courseSessionRepository.save(testSession);
            courseSessionRepository.save(completedSession);

            // When
            List<TimeSlotEfficiency> efficiency = courseSessionRepository.getEfficiencyByTimeSlot();

            // Then
            assertThat(efficiency).isNotEmpty();
        }
    }

    @Nested
    @DisplayName("Specialized Sessions Tests")
    class SpecializedSessionsTests {

        @Test
        @DisplayName("Should find makeup sessions")
        void findMakeupSessions() {
            // Given
            CourseSession makeupSession = CourseSession.builder()
                    .courseOffer(testOffer)
                    .teacherId(teacherId)
                    .studentId(studentId)
                    .sessionNumber(3)
                    .scheduledStartTime(LocalDateTime.now().plusDays(1))
                    .scheduledEndTime(LocalDateTime.now().plusDays(1).plusMinutes(90))
                    .plannedDurationMinutes(90)
                    .status(SessionStatus.SCHEDULED)
                    .locationType(LocationType.STUDENT_HOME)
                    .isMakeupSession(true)
                    .createdBy(teacherId)
                    .build();
            CourseSession saved = courseSessionRepository.save(makeupSession);
            entityManager.flush();
            entityManager.clear();

            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<CourseSession> makeupSessions = courseSessionRepository.findMakeupSessions(pageable);

            // Then
            assertThat(makeupSessions.getContent()).hasSize(1);
            assertThat(makeupSessions.getContent().getFirst().getIsMakeupSession()).isTrue();
            assertThat(makeupSessions.getContent().getFirst().getId()).isEqualTo(saved.getId());
        }

        @Test
        @DisplayName("Should find sessions with recordings")
        void findSessionsWithRecordings() {
            // Given
            CourseSession recordedSession = CourseSession.builder()
                    .courseOffer(testOffer)
                    .teacherId(teacherId)
                    .studentId(studentId)
                    .sessionNumber(3)
                    .scheduledStartTime(LocalDateTime.now().minusDays(1))
                    .scheduledEndTime(LocalDateTime.now().minusDays(1).plusMinutes(90))
                    .actualStartTime(LocalDateTime.now().minusDays(1))
                    .actualEndTime(LocalDateTime.now().minusDays(1).plusMinutes(90))
                    .plannedDurationMinutes(90)
                    .actualDurationMinutes(90)
                    .status(SessionStatus.COMPLETED)
                    .locationType(LocationType.STUDENT_HOME)
                    .recordingUrl("https://example.com/recording.mp4")
                    .createdBy(teacherId)
                    .build();
            courseSessionRepository.save(recordedSession);

            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<CourseSession> recordedSessions = courseSessionRepository.findSessionsWithRecordings(pageable);

            // Then
            assertThat(recordedSessions.getContent()).hasSize(1);
            assertThat(recordedSessions.getContent().get(0).getRecordingUrl()).isNotNull();
        }
    }
}