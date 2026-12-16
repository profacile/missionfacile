package be.smc.education.profacile.courseservice.service;

import be.smc.education.profacile.courseservice.core.entity.CourseOffer;
import be.smc.education.profacile.courseservice.core.entity.CourseSession;
import be.smc.education.profacile.courseservice.core.entity.Subject;
import be.smc.education.profacile.courseservice.core.entity.enums.LocationType;
import be.smc.education.profacile.courseservice.core.entity.enums.SessionStatus;
import be.smc.education.profacile.courseservice.core.exception.SchedulingException;
import be.smc.education.profacile.courseservice.core.exception.SessionValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CourseSessionServiceTest {

    @Mock
    private CourseSessionRepository sessionRepository;

    @InjectMocks
    private CourseSessionServiceImpl courseSessionService;

    private UUID teacherId;
    private UUID studentId;
    private UUID createdBy;
    private UUID offerId;
    private CourseSession testSession;
    private CourseOffer testOffer;
    private Subject subject;

    @BeforeEach
    void setUp() {
        teacherId = UUID.randomUUID();
        studentId = UUID.randomUUID();
        createdBy = UUID.randomUUID();
        offerId = UUID.randomUUID();

        subject = Subject.builder()
                .id(UUID.randomUUID())
                .name("Mathématiques")
                .code("MATH")
                .level(0)
                .isActive(true)
                .createdBy(UUID.randomUUID())
                .build();

        // Create test offer
        testOffer = CourseOffer.builder()
                .id(offerId)
                .title("Mathématiques - Niveau Lycée")
                .subject(subject)
                .build();

        // Create test session
        testSession = CourseSession.builder()
                .id(UUID.randomUUID())
                .courseOffer(testOffer)
                .teacherId(teacherId)
                .studentId(studentId)
                .sessionNumber(1)
                .plannedDurationMinutes(60)
                .status(SessionStatus.PENDING)
                .locationType(LocationType.ONLINE)
                .sessionFee(new BigDecimal("30.00"))
                .scheduledStartTime(LocalDateTime.now().plusMinutes(30))
                .createdBy(createdBy)
                .build();
    }

    // ========================================
    // TESTS CRUD
    // ========================================

    @Test
    void createSession_ShouldSucceed_WhenValidData() {
        // Given
        when(sessionRepository.save(any(CourseSession.class))).thenReturn(testSession);

        // When
        CourseSession result = courseSessionService.createSession(testSession, createdBy);

        // Then
        assertNotNull(result);
        assertEquals(testSession.getId(), result.getId());
        assertEquals(SessionStatus.PENDING, result.getStatus());
        verify(sessionRepository).save(testSession);
    }

    @Test
    void createSession_ShouldThrowException_WhenInvalidData() {
        // Given
        CourseSession invalidSession = CourseSession.builder()
                .teacherId(null) // Invalid: missing teacher
                .studentId(studentId)
                .build();

        // When & Then
        assertThrows(SessionValidationException.class,
                () -> courseSessionService.createSession(invalidSession, createdBy));
    }

    @Test
    void getSessionById_ShouldReturnSession_WhenExists() {
        // Given
        UUID sessionId = testSession.getId();
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(testSession));

        // When
        Optional<CourseSession> result = courseSessionService.getSessionById(sessionId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(sessionId, result.get().getId());
    }

    @Test
    void getSessionById_ShouldReturnEmpty_WhenNotExists() {
        // Given
        UUID sessionId = UUID.randomUUID();
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.empty());

        // When
        Optional<CourseSession> result = courseSessionService.getSessionById(sessionId);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void updateSession_ShouldSucceed_WhenValidData() {
        // Given
        UUID sessionId = testSession.getId();
        CourseSession updatedData = CourseSession.builder()
                .lessonTitle("Algèbre avancée")
                .plannedDurationMinutes(90)
                .build();

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(testSession));
        when(sessionRepository.save(any(CourseSession.class))).thenReturn(testSession);

        // When
        CourseSession result = courseSessionService.updateSession(sessionId, updatedData, createdBy);

        // Then
        assertNotNull(result);
        verify(sessionRepository).save(any(CourseSession.class));
    }

    // ========================================
    // TESTS PLANIFICATION
    // ========================================

    @Test
    void scheduleSession_ShouldSucceed_WhenNoConflict() {
        // Given
        UUID sessionId = testSession.getId();
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        LocalDateTime endTime = startTime.plusHours(1);

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(testSession));
        when(sessionRepository.hasTeacherConflict(any(UUID.class), any(LocalDateTime.class),
                any(LocalDateTime.class), any(UUID.class)))
                .thenReturn(false);
        when(sessionRepository.hasStudentConflict(any(UUID.class), any(LocalDateTime.class),
                any(LocalDateTime.class), any(UUID.class)))
                .thenReturn(false);
        when(sessionRepository.save(any(CourseSession.class))).thenReturn(testSession);

        // When
        CourseSession result = courseSessionService.scheduleSession(sessionId, startTime, endTime, createdBy);

        // Then
        assertNotNull(result);
        assertEquals(SessionStatus.SCHEDULED, result.getStatus());
        verify(sessionRepository).save(any(CourseSession.class));
    }

    @Test
    void scheduleSession_ShouldThrowException_WhenTeacherConflict() {
        // Given
        UUID sessionId = testSession.getId();
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        LocalDateTime endTime = startTime.plusHours(1);

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(testSession));
        when(sessionRepository.hasTeacherConflict(eq(teacherId), eq(startTime), eq(endTime), eq(sessionId)))
                .thenReturn(true);

        // When & Then
        assertThrows(SchedulingException.class,
                () -> courseSessionService.scheduleSession(sessionId, startTime, endTime, createdBy));
    }

    @Test
    void hasScheduleConflict_ShouldDetectTeacherConflict() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        LocalDateTime endTime = startTime.plusHours(1);
        UUID excludeSessionId = UUID.randomUUID();

        when(sessionRepository.hasTeacherConflict(teacherId, startTime, endTime, excludeSessionId))
                .thenReturn(true);

        // When
        boolean hasConflict = courseSessionService.hasScheduleConflict(teacherId, startTime, endTime, excludeSessionId);

        // Then
        assertTrue(hasConflict);
    }

    // ========================================
    // TESTS CYCLE DE VIE
    // ========================================

    @Test
    void startSession_ShouldSucceed_WhenConfirmed() {
        // Given
        testSession.setStatus(SessionStatus.CONFIRMED);
        UUID sessionId = testSession.getId();

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(testSession));

        when(sessionRepository.canSessionBeStarted(eq(sessionId), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(true);

        when(sessionRepository.save(any(CourseSession.class))).thenReturn(testSession);

        // When
        CourseSession result = courseSessionService.startSession(sessionId, teacherId);

        // Then
        assertNotNull(result);
        assertEquals(SessionStatus.IN_PROGRESS, result.getStatus());
        assertNotNull(result.getActualStartTime());
    }

    @Test
    void completeSession_ShouldSucceed_WhenInProgress() {
        // Given
        testSession.setStatus(SessionStatus.IN_PROGRESS);
        testSession.setActualStartTime(LocalDateTime.now().minusHours(1));
        UUID sessionId = testSession.getId();

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(testSession));
        when(sessionRepository.save(any(CourseSession.class))).thenReturn(testSession);

        // When
        CourseSession result = courseSessionService.completeSession(sessionId, teacherId, "Session completed successfully");

        // Then
        assertNotNull(result);
        assertEquals(SessionStatus.COMPLETED, result.getStatus());
        assertNotNull(result.getActualEndTime());
    }

    @Test
    void cancelSession_ShouldSucceed_WhenNotFinal() {
        // Given
        testSession.setStatus(SessionStatus.SCHEDULED);
        UUID sessionId = testSession.getId();
        String reason = "Étudiant malade";

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(testSession));
        when(sessionRepository.save(any(CourseSession.class))).thenReturn(testSession);

        // When
        CourseSession result = courseSessionService.cancelSession(sessionId, teacherId, reason);

        // Then
        assertNotNull(result);
        assertEquals(SessionStatus.CANCELLED, result.getStatus());
        assertEquals(reason, result.getCancellationReason());
        assertNotNull(result.getCancelledAt());
    }

    // ========================================
    // TESTS RECHERCHE
    // ========================================

    @Test
    void getOfferSessions_ShouldReturnOrderedSessions() {
        // Given
        List<CourseSession> sessions = Arrays.asList(testSession);
        when(sessionRepository.findByCourseOfferId(offerId)).thenReturn(sessions);

        // When
        List<CourseSession> result = courseSessionService.getOfferSessions(offerId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testSession.getId(), result.get(0).getId());
    }

    @Test
    void getTeacherSessions_ShouldReturnPagedResults() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<CourseSession> sessionPage = new PageImpl<>(Arrays.asList(testSession));
        when(sessionRepository.findByTeacherId(teacherId, pageable)).thenReturn(sessionPage);

        // When
        Page<CourseSession> result = courseSessionService.getTeacherSessions(teacherId, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(testSession.getId(), result.getContent().get(0).getId());
    }

    @Test
    void getUpcomingSessions_ShouldReturnFutureSessions() {
        // Given
        int limit = 5;
        List<CourseSession> upcomingSessions = Arrays.asList(testSession);
        when(sessionRepository.findUpcomingTeacherSessions(eq(teacherId), any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(upcomingSessions);

        // When
        List<CourseSession> result = courseSessionService.getUpcomingSessions(teacherId, limit);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ========================================
    // TESTS NOTIFICATIONS
    // ========================================

    @Test
    void send24HourReminders_ShouldProcessPendingReminders() {
        // Given
        List<CourseSession> sessionsNeedingReminder = Arrays.asList(testSession);
        when(sessionRepository.findSessionsNeeding24hReminder(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(sessionsNeedingReminder);

        // When
        int count = courseSessionService.send24HourReminders();

        // Then
        assertTrue(count >= 0);
        verify(sessionRepository).markReminder24hSent(anyList());
    }

    // ========================================
    // TESTS VALIDATION
    // ========================================

    @Test
    void validateSessionCreation_ShouldPass_WhenValidSession() {
        // Given
        CourseSession validSession = CourseSession.builder()
                .courseOffer(testOffer)
                .teacherId(teacherId)
                .studentId(studentId)
                .sessionNumber(1)
                .scheduledStartTime(LocalDateTime.now().plusDays(1))
                .plannedDurationMinutes(60)
                .build();

        // When & Then
        assertDoesNotThrow(() -> courseSessionService.validateSessionCreation(validSession));
    }

    @Test
    void validateSessionCreation_ShouldFail_WhenMissingRequired() {
        // Given
        CourseSession invalidSession = CourseSession.builder()
                .courseOffer(null) // Missing required field
                .teacherId(teacherId)
                .studentId(studentId)
                .build();

        // When & Then
        assertThrows(SessionValidationException.class,
                () -> courseSessionService.validateSessionCreation(invalidSession));
    }

    @Test
    void validateSessionTiming_ShouldPass_WhenValidTiming() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        LocalDateTime endTime = startTime.plusHours(1);

        // When & Then
        assertDoesNotThrow(() -> courseSessionService.validateSessionTiming(startTime, endTime));
    }

    @Test
    void validateSessionTiming_ShouldFail_WhenEndBeforeStart() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        LocalDateTime endTime = startTime.minusHours(1); // End before start

        // When & Then
        assertThrows(SessionValidationException.class,
                () -> courseSessionService.validateSessionTiming(startTime, endTime));
    }

    // ========================================
    // TESTS CALCULS
    // ========================================

    @Test
    void calculateSessionAmount_ShouldReturnCorrectTotal() {
        // Given
        UUID sessionId = testSession.getId();
        testSession.setSessionFee(new BigDecimal("30.00"));
        testSession.setTravelFee(new BigDecimal("5.00"));
        testSession.setMaterialFee(new BigDecimal("2.50"));

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(testSession));

        // When
        BigDecimal result = courseSessionService.calculateSessionAmount(sessionId);

        // Then
        assertEquals(new BigDecimal("37.50"), result);
    }

    // ========================================
    // TESTS D'ÉTAT
    // ========================================

    @Test
    void canSessionBeStarted_ShouldReturnTrue_WhenValidConditions() {
        // Given
        UUID sessionId = testSession.getId();
        testSession.setStatus(SessionStatus.CONFIRMED);
        testSession.setScheduledStartTime(LocalDateTime.now().minusMinutes(5));

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(testSession));

        // Mock de la méthode canSessionBeStarted du repository
        when(sessionRepository.canSessionBeStarted(eq(sessionId), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(true);

        // When
        boolean canStart = courseSessionService.canSessionBeStarted(sessionId);

        // Then
        assertTrue(canStart);
    }

    @Test
    void canSessionBeRescheduled_ShouldReturnFalse_WhenCompleted() {
        // Given
        UUID sessionId = testSession.getId();
        testSession.setStatus(SessionStatus.COMPLETED);

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(testSession));

        // When
        boolean canReschedule = courseSessionService.canSessionBeRescheduled(sessionId);

        // Then
        assertFalse(canReschedule);
    }

    // ========================================
    // TESTS D'INTÉGRATION
    // ========================================

    @Test
    void completeSessionWorkflow_ShouldWorkEndToEnd() {
        // Given
        testSession.setStatus(SessionStatus.CONFIRMED);
        testSession.setScheduledStartTime(LocalDateTime.now().minusMinutes(5));
        UUID sessionId = testSession.getId();

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(testSession));

        // AJOUTEZ CE MOCK - c'est ce qui manque
        when(sessionRepository.canSessionBeStarted(any(UUID.class), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(true);

        when(sessionRepository.save(any(CourseSession.class))).thenReturn(testSession);

        // When
        CourseSession result = courseSessionService.startSession(sessionId, teacherId);

        // Then
        assertNotNull(result);
        verify(sessionRepository).save(any(CourseSession.class));
    }
}