package be.smc.education.profacile.courseservice.service;

import be.smc.education.profacile.courseservice.core.dto.publisher.EventPublisher;
import be.smc.education.profacile.courseservice.core.dto.records.ApplicationStatistics;
import be.smc.education.profacile.courseservice.core.dto.records.GlobalApplicationStats;
import be.smc.education.profacile.courseservice.core.dto.records.TeacherApplicationStats;
import be.smc.education.profacile.courseservice.core.dto.records.TeacherConversionStats;
import be.smc.education.profacile.courseservice.core.entity.CourseApplication;
import be.smc.education.profacile.courseservice.core.entity.CourseOffer;
import be.smc.education.profacile.courseservice.core.entity.Subject;
import be.smc.education.profacile.courseservice.core.entity.enums.ApplicationStatus;
import be.smc.education.profacile.courseservice.core.entity.enums.CourseLevel;
import be.smc.education.profacile.courseservice.core.entity.enums.CourseOfferStatus;
import be.smc.education.profacile.courseservice.core.entity.enums.Priority;
import be.smc.education.profacile.courseservice.core.exception.ApplicationValidationException;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CourseApplicationServiceTest {

    @Mock
    private CourseApplicationRepository applicationRepository;

    @Mock
    private CourseOfferRepository offerRepository;

    @Mock
    private SubjectRepository subjectRepository;

    @InjectMocks
    private CourseApplicationServiceImpl courseApplicationService;

    @Mock
    private EventPublisher eventPublisher;

    @Mock
    private NotificationService notificationService;

    private UUID teacherId;
    private UUID studentId;
    private UUID offerId;
    private CourseOffer testOffer;
    private CourseApplication testApplication;

    @BeforeEach
    void setUp() {
        teacherId = UUID.randomUUID();
        studentId = UUID.randomUUID();
        offerId = UUID.randomUUID();

        Subject mathSubject = Subject.builder()
                .id(UUID.randomUUID())
                .name("Mathématiques")
                .code("MATH")
                .level(0)
                .isActive(true)
                .createdBy(UUID.randomUUID())
                .build();

        mathSubject = subjectRepository.save(mathSubject);

        // Create test offer
        testOffer = CourseOffer.builder()
                .id(offerId)
                .title("Cours de mathématiques")
                .subject(mathSubject)
                .level(CourseLevel.LYCEE)
                .totalHours(20)
                .budgetMin(new BigDecimal("25.00"))
                .budgetMax(new BigDecimal("40.00"))
                .createdBy(studentId)
                .status(CourseOfferStatus.OPEN)
                .teacherSelectionDeadline(LocalDateTime.now().plusDays(7))
                .build();

        // Create test application
        testApplication = CourseApplication.builder()
                .id(UUID.randomUUID())
                .courseOffer(testOffer)
                .teacherId(teacherId)
                .submittedBy(teacherId)
                .status(ApplicationStatus.TEACHER_PENDING)
                .coverMessage("Je suis très motivé pour enseigner les mathématiques car j'ai une expérience de 5 ans.")
                .proposedHourlyRate(new BigDecimal("35.00"))
                .travelFee(new BigDecimal("5.00"))
                .flexibleScheduling(true)
                .weekendAvailability(false)
                .eveningAvailability(true)
                .priority(Priority.NORMAL)
                .viewCount(0)
                .conversationCount(0)
                .studentFavorite(false)
                .build();
    }

    // ========================================
    // TESTS CRUD
    // ========================================

    @Test
    void createApplication_ShouldSucceed_WhenValidData() {
        // Given
        when(offerRepository.findById(offerId)).thenReturn(Optional.of(testOffer));
        when(applicationRepository.hasTeacherApplied(offerId, teacherId)).thenReturn(false);
        when(applicationRepository.countActiveApplicationsByTeacher(teacherId)).thenReturn(5L);
        when(applicationRepository.countTodayApplicationsByTeacher(teacherId)).thenReturn(2L);
        when(applicationRepository.save(any(CourseApplication.class))).thenReturn(testApplication);
        when(applicationRepository.findById(testApplication.getId())).thenReturn(Optional.of(testApplication));

        // When
        CourseApplication result = courseApplicationService.createApplication(testApplication, teacherId);

        // Then
        assertNotNull(result);
        assertEquals(teacherId, result.getTeacherId());
        assertEquals(ApplicationStatus.TEACHER_PENDING, result.getStatus());
        assertEquals(testApplication.getCoverMessage(), result.getCoverMessage());

        // Vérifiez 2 appels au lieu de 1
        verify(applicationRepository, times(2)).save(any(CourseApplication.class));
        verify(offerRepository).updateApplicationCount(offerId);
    }

    @Test
    void createApplication_ShouldThrowException_WhenTeacherAlreadyApplied() {
        // Given
        when(offerRepository.findById(offerId)).thenReturn(Optional.of(testOffer));
        when(applicationRepository.hasTeacherApplied(offerId, teacherId)).thenReturn(true);

        // When & Then
        assertThrows(ApplicationValidationException.class,
                () -> courseApplicationService.createApplication(testApplication, teacherId));
    }

    @Test
    void createApplication_ShouldThrowException_WhenInvalidCoverMessage() {
        // Given
        testApplication.setCoverMessage("Too short"); // Less than 50 characters
        when(offerRepository.findById(offerId)).thenReturn(Optional.of(testOffer));
        when(applicationRepository.hasTeacherApplied(offerId, teacherId)).thenReturn(false);
        when(applicationRepository.countActiveApplicationsByTeacher(teacherId)).thenReturn(5L);
        when(applicationRepository.countTodayApplicationsByTeacher(teacherId)).thenReturn(2L);

        // When & Then
        assertThrows(ApplicationValidationException.class,
                () -> courseApplicationService.createApplication(testApplication, teacherId));
    }

    @Test
    void getApplicationById_ShouldReturnApplication_WhenExists() {
        // Given
        UUID applicationId = testApplication.getId();
        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(testApplication));

        // When
        Optional<CourseApplication> result = courseApplicationService.getApplicationById(applicationId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(applicationId, result.get().getId());
    }

    @Test
    void updateApplication_ShouldSucceed_WhenValidData() {
        // Given
        UUID applicationId = testApplication.getId();
        CourseApplication updatedData = CourseApplication.builder()
                .coverMessage("Message de motivation mis à jour avec plus de cinquante caractères pour respecter la validation")
                .proposedHourlyRate(new BigDecimal("38.00"))
                .teachingApproach("Approche pédagogique mise à jour")
                .build();

        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(testApplication));
        when(applicationRepository.save(any(CourseApplication.class))).thenReturn(testApplication);

        // When
        CourseApplication result = courseApplicationService.updateApplication(applicationId, updatedData, teacherId);

        // Then
        assertNotNull(result);
        verify(applicationRepository).save(any(CourseApplication.class));
    }

    @Test
    void updateApplication_ShouldThrowException_WhenNotOwner() {
        // Given
        UUID applicationId = testApplication.getId();
        UUID otherTeacherId = UUID.randomUUID();
        CourseApplication updatedData = CourseApplication.builder().build();

        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(testApplication));

        // When & Then
        assertThrows(SecurityException.class,
                () -> courseApplicationService.updateApplication(applicationId, updatedData, otherTeacherId));
    }

    @Test
    void deleteApplication_ShouldSucceed_WhenPendingStatus() {
        // Given
        UUID applicationId = testApplication.getId();
        testApplication.setStatus(ApplicationStatus.TEACHER_PENDING);

        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(testApplication));

        // When
        courseApplicationService.deleteApplication(applicationId, teacherId);

        // Then
        verify(applicationRepository).delete(testApplication);
        verify(offerRepository).updateApplicationCount(offerId);
    }

    // ========================================
    // TESTS WORKFLOW
    // ========================================

    @Test
    void acceptByTeacher_ShouldSucceed_WhenPendingStatus() {
        // Given
        UUID applicationId = testApplication.getId();
        testApplication.setStatus(ApplicationStatus.TEACHER_PENDING);

        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(testApplication));
        when(applicationRepository.save(any(CourseApplication.class))).thenReturn(testApplication);

        // When
        CourseApplication result = courseApplicationService.acceptByTeacher(applicationId, teacherId);

        // Then
        assertNotNull(result);
        assertEquals(ApplicationStatus.TEACHER_ACCEPTED, result.getStatus());
        assertNotNull(result.getTeacherAcceptedAt());
        verify(applicationRepository).save(any(CourseApplication.class));
    }

    @Test
    void rejectByTeacher_ShouldSucceed_WhenPendingStatus() {
        // Given
        UUID applicationId = testApplication.getId();
        String reason = "Pas disponible aux créneaux demandés";
        testApplication.setStatus(ApplicationStatus.TEACHER_PENDING);

        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(testApplication));
        when(applicationRepository.save(any(CourseApplication.class))).thenReturn(testApplication);

        // When
        CourseApplication result = courseApplicationService.rejectByTeacher(applicationId, teacherId, reason);

        // Then
        assertNotNull(result);
        assertEquals(ApplicationStatus.TEACHER_REJECTED, result.getStatus());
        assertEquals(reason, result.getTeacherRejectionReason());
        assertNotNull(result.getTeacherRejectedAt());
        verify(applicationRepository).save(any(CourseApplication.class));
    }

    @Test
    void selectByStudent_ShouldSucceed_WhenTeacherAccepted() {
        // Given
        UUID applicationId = testApplication.getId();
        String reason = "Excellent profil et tarif adapté";
        testApplication.setStatus(ApplicationStatus.TEACHER_ACCEPTED);

        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(testApplication));
        when(applicationRepository.save(any(CourseApplication.class))).thenReturn(testApplication);

        // When
        CourseApplication result = courseApplicationService.selectByStudent(applicationId, studentId, reason);

        // Then
        assertNotNull(result);
        assertEquals(ApplicationStatus.STUDENT_ACCEPTED, result.getStatus());
        assertEquals(reason, result.getStudentSelectionReason());
        assertNotNull(result.getStudentDecisionAt());
        verify(applicationRepository).rejectOtherApplications(eq(offerId), eq(applicationId), any(LocalDateTime.class));
    }

    @Test
    void selectByStudent_ShouldThrowException_WhenNotOwner() {
        // Given
        UUID applicationId = testApplication.getId();
        UUID otherStudentId = UUID.randomUUID();
        String reason = "Test reason";
        testApplication.setStatus(ApplicationStatus.TEACHER_ACCEPTED);

        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(testApplication));

        // When & Then
        assertThrows(SecurityException.class,
                () -> courseApplicationService.selectByStudent(applicationId, otherStudentId, reason));
    }

    @Test
    void setFavoriteStatus_ShouldSucceed_WhenOwner() {
        // Given
        UUID applicationId = testApplication.getId();

        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(testApplication));
        when(applicationRepository.save(any(CourseApplication.class))).thenReturn(testApplication);

        // When
        courseApplicationService.setFavoriteStatus(applicationId, studentId, true);

        // Then
        assertTrue(testApplication.getStudentFavorite());
        verify(applicationRepository).save(testApplication);
    }

    // ========================================
    // TESTS RECHERCHE
    // ========================================

    @Test
    void getApplicationsForOffer_ShouldReturnPagedResults() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<CourseApplication> applicationPage = new PageImpl<>(Arrays.asList(testApplication));
        when(applicationRepository.findByCourseOfferId(offerId, pageable)).thenReturn(applicationPage);

        // When
        Page<CourseApplication> result = courseApplicationService.getApplicationsForOffer(offerId, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(testApplication.getId(), result.getContent().get(0).getId());
    }

    @Test
    void getTeacherApplications_ShouldReturnPagedResults() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<CourseApplication> applicationPage = new PageImpl<>(Arrays.asList(testApplication));
        when(applicationRepository.findByTeacherId(teacherId, pageable)).thenReturn(applicationPage);

        // When
        Page<CourseApplication> result = courseApplicationService.getTeacherApplications(teacherId, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(testApplication.getId(), result.getContent().get(0).getId());
    }

    @Test
    void getPendingSelectionForStudent_ShouldReturnAcceptedApplications() {
        // Given
        testApplication.setStatus(ApplicationStatus.TEACHER_ACCEPTED);
        Pageable pageable = PageRequest.of(0, 10);
        Page<CourseApplication> applicationPage = new PageImpl<>(Arrays.asList(testApplication));
        when(applicationRepository.findPendingSelectionForStudent(studentId, pageable)).thenReturn(applicationPage);

        // When
        Page<CourseApplication> result = courseApplicationService.getPendingSelectionForStudent(studentId, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(ApplicationStatus.TEACHER_ACCEPTED, result.getContent().get(0).getStatus());
    }

    @Test
    void getFavoritesByStudent_ShouldReturnFavoriteApplications() {
        // Given
        testApplication.setStudentFavorite(true);
        List<CourseApplication> favorites = Arrays.asList(testApplication);
        when(applicationRepository.findFavoritesByStudent(studentId)).thenReturn(favorites);

        // When
        List<CourseApplication> result = courseApplicationService.getFavoritesByStudent(studentId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getStudentFavorite());
    }

    // ========================================
    // TESTS SCORING
    // ========================================

    @Test
    void calculateAutoScore_ShouldReturnValidScore() {
        // Given
        UUID applicationId = testApplication.getId();
        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(testApplication));

        // When
        BigDecimal score = courseApplicationService.calculateAutoScore(applicationId);

        // Then
        assertNotNull(score);
        assertTrue(score.compareTo(BigDecimal.ZERO) >= 0);
        assertTrue(score.compareTo(BigDecimal.valueOf(100)) <= 0);
    }

    @Test
    void calculateCompatibilityScore_ShouldReturnValidScore() {
        // Given
        UUID applicationId = testApplication.getId();
        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(testApplication));

        // When
        BigDecimal score = courseApplicationService.calculateCompatibilityScore(applicationId);

        // Then
        assertNotNull(score);
        assertTrue(score.compareTo(BigDecimal.ZERO) >= 0);
    }

    @Test
    void getBestApplicationsForOffer_ShouldReturnSortedApplications() {
        // Given
        int limit = 5;
        List<CourseApplication> bestApplications = Arrays.asList(testApplication);
        when(applicationRepository.findBestApplicationsForOffer(offerId, Pageable.ofSize(limit)))
                .thenReturn(bestApplications);

        // When
        List<CourseApplication> result = courseApplicationService.getBestApplicationsForOffer(offerId, limit);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ========================================
    // TESTS VALIDATION
    // ========================================

    @Test
    void validateTeacherCanApply_ShouldPass_WhenValidConditions() {
        // Given
        when(offerRepository.findById(offerId)).thenReturn(Optional.of(testOffer));
        when(applicationRepository.hasTeacherApplied(offerId, teacherId)).thenReturn(false);
        when(applicationRepository.countActiveApplicationsByTeacher(teacherId)).thenReturn(5L);
        when(applicationRepository.countTodayApplicationsByTeacher(teacherId)).thenReturn(2L);

        // When & Then
        assertDoesNotThrow(() -> courseApplicationService.validateTeacherCanApply(teacherId, offerId));
    }

    @Test
    void validateTeacherCanApply_ShouldFail_WhenOfferNotFound() {
        // Given
        when(offerRepository.findById(offerId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class,
                () -> courseApplicationService.validateTeacherCanApply(teacherId, offerId));
    }

    @Test
    void validateApplicationContent_ShouldPass_WhenValidApplication() {
        // Given
        CourseApplication validApplication = CourseApplication.builder()
                .courseOffer(testOffer)
                .coverMessage("Message de motivation valide avec plus de cinquante caractères pour respecter les règles")
                .proposedHourlyRate(new BigDecimal("30.00"))
                .travelFee(new BigDecimal("5.00"))
                .discountOffered(new BigDecimal("10.00"))
                .build();

        // When & Then
        assertDoesNotThrow(() -> courseApplicationService.validateApplicationContent(validApplication));
    }

    @Test
    void validateApplicationContent_ShouldFail_WhenInvalidRate() {
        // Given
        CourseApplication invalidApplication = CourseApplication.builder()
                .courseOffer(testOffer)
                .coverMessage("Message de motivation valide avec plus de cinquante caractères")
                .proposedHourlyRate(new BigDecimal("-10.00")) // Invalid negative rate
                .build();

        // When & Then
        assertThrows(ApplicationValidationException.class,
                () -> courseApplicationService.validateApplicationContent(invalidApplication));
    }

    @Test
    void canTeacherApply_ShouldReturnTrue_WhenWithinLimits() {
        // Given
        when(applicationRepository.countActiveApplicationsByTeacher(teacherId)).thenReturn(5L);
        when(applicationRepository.countTodayApplicationsByTeacher(teacherId)).thenReturn(2L);

        // When
        boolean canApply = courseApplicationService.canTeacherApply(teacherId);

        // Then
        assertTrue(canApply);
    }

    @Test
    void canTeacherApply_ShouldReturnFalse_WhenExceedsLimits() {
        // Given
        when(applicationRepository.countActiveApplicationsByTeacher(teacherId)).thenReturn(25L); // Over limit
        when(applicationRepository.countTodayApplicationsByTeacher(teacherId)).thenReturn(2L);

        // When
        boolean canApply = courseApplicationService.canTeacherApply(teacherId);

        // Then
        assertFalse(canApply);
    }

    // ========================================
    // TESTS EXPIRATION
    // ========================================

    @Test
    void expireOldApplications_ShouldProcessExpiredApplications() {
        // Given
        when(applicationRepository.expireOldApplications(any(LocalDateTime.class))).thenReturn(3);

        // When
        int expired = courseApplicationService.expireOldApplications();

        // Then
        assertEquals(3, expired);
        verify(applicationRepository).expireOldApplications(any(LocalDateTime.class));
    }

    // ========================================
    // TESTS STATISTIQUES
    // ========================================

    @Test
    void getGlobalStatistics_ShouldReturnValidStats() {
        // Given
        List<GlobalApplicationStats> statusData = Arrays.asList(
                new GlobalApplicationStats(ApplicationStatus.TEACHER_PENDING, 10L, null),
                new GlobalApplicationStats(ApplicationStatus.TEACHER_ACCEPTED, 15L, null),
                new GlobalApplicationStats(ApplicationStatus.STUDENT_ACCEPTED, 8L, null)
        );
        when(applicationRepository.getGlobalApplicationStats()).thenReturn(statusData);
        when(applicationRepository.getAverageResponseTime()).thenReturn(24.5);

        // When
        ApplicationStatistics stats = courseApplicationService.getGlobalStatistics();

        // Then
        assertNotNull(stats);
        assertEquals(33L, stats.totalApplications());
        assertEquals(10L, stats.pendingApplications());
        assertEquals(15L, stats.acceptedApplications());
        assertEquals(8L, stats.selectedApplications());
        assertTrue(stats.acceptanceRate() > 0);
        assertEquals(24.5, stats.averageResponseTime(), 0.1);
    }


    @Test
    void getTeacherStatistics_ShouldReturnValidStats() {
        // Given
        TeacherConversionStats conversionStats = new TeacherConversionStats(
                teacherId,
                5L, // total applications
                3L, // teacher accepted
                2L  // student accepted (selected)
        );

        // Mock pour getTeacherConversionStats
        when(applicationRepository.getTeacherConversionStats(teacherId))
                .thenReturn(Optional.of(conversionStats));

        // Mock pour getTeacherSuccessMetrics
        Object[] metrics = {null, null, null, null, 2.5, new BigDecimal("35.00")};
        when(applicationRepository.getTeacherSuccessMetrics(teacherId))
                .thenReturn(Optional.of(metrics));

        // Mock pour getAverageCompatibilityScore
        when(applicationRepository.getAverageCompatibilityScore(teacherId))
                .thenReturn(Optional.of(new BigDecimal("4.2")));

        // When
        TeacherApplicationStats stats = courseApplicationService.getTeacherStatistics(teacherId);

        // Then
        assertNotNull(stats);
        assertEquals(teacherId, stats.teacherId());
        assertEquals(5L, stats.totalApplications());
        assertEquals(3L, stats.acceptedByTeacher());
        assertEquals(2L, stats.selectedByStudent());

        // Test des pourcentages (votre service multiplie par 100)
        assertEquals(60.0, stats.acceptanceRate(), 0.001); // (3/5) * 100
        assertEquals(66.66666666666667, stats.selectionRate(), 0.001); // (2/3) * 100

        assertEquals(2.5, stats.averageResponseTime(), 0.001);
        assertEquals(new BigDecimal("35.00"), stats.averageProposedRate());
        assertEquals(new BigDecimal("4.2"), stats.averageScore());
    }

    // ========================================
    // TESTS INTERACTIONS
    // ========================================

    @Test
    void incrementViewCount_ShouldUpdateRepository() {
        // Given
        UUID applicationId = testApplication.getId();
        UUID viewerId = UUID.randomUUID();

        // When
        courseApplicationService.incrementViewCount(applicationId, viewerId);

        // Then
        verify(applicationRepository).incrementViewCount(eq(applicationId), any(LocalDateTime.class));
    }

    @Test
    void incrementConversationCount_ShouldUpdateApplication() {
        // Given
        UUID applicationId = testApplication.getId();
        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(testApplication));
        when(applicationRepository.save(any(CourseApplication.class))).thenReturn(testApplication);

        // When
        courseApplicationService.incrementConversationCount(applicationId);

        // Then
        verify(applicationRepository).save(testApplication);
    }

    // ========================================
    // TESTS D'INTÉGRATION
    // ========================================

    @Test
    void completeApplicationWorkflow_ShouldWorkEndToEnd() {
        // Given
        UUID applicationId = testApplication.getId();
        testApplication.setStatus(ApplicationStatus.TEACHER_PENDING);

        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(testApplication));
        when(applicationRepository.save(any(CourseApplication.class))).thenReturn(testApplication);

        // When - Teacher accepts
        CourseApplication accepted = courseApplicationService.acceptByTeacher(applicationId, teacherId);
        assertEquals(ApplicationStatus.TEACHER_ACCEPTED, accepted.getStatus());

        // When - Student selects
        CourseApplication selected = courseApplicationService.selectByStudent(applicationId, studentId, "Great teacher!");
        assertEquals(ApplicationStatus.STUDENT_ACCEPTED, selected.getStatus());

        // Then
        verify(applicationRepository, atLeast(2)).save(any(CourseApplication.class));
        verify(applicationRepository).rejectOtherApplications(eq(offerId), eq(applicationId), any(LocalDateTime.class));
    }

    // ========================================
    // TESTS DES CAS D'ERREUR
    // ========================================

    @Test
    void acceptByTeacher_ShouldThrowException_WhenAlreadyAccepted() {
        // Given
        UUID applicationId = testApplication.getId();
        testApplication.setStatus(ApplicationStatus.TEACHER_ACCEPTED);

        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(testApplication));

        // When & Then
        assertThrows(IllegalStateException.class,
                () -> courseApplicationService.acceptByTeacher(applicationId, teacherId));
    }

    @Test
    void selectByStudent_ShouldThrowException_WhenNotAcceptedByTeacher() {
        // Given
        UUID applicationId = testApplication.getId();
        testApplication.setStatus(ApplicationStatus.TEACHER_PENDING);

        when(applicationRepository.findById(applicationId)).thenReturn(Optional.of(testApplication));

        // When & Then
        assertThrows(IllegalStateException.class,
                () -> courseApplicationService.selectByStudent(applicationId, studentId, "reason"));
    }

    @Test
    void getApplicationById_ShouldReturnEmpty_WhenNotExists() {
        // Given
        UUID applicationId = UUID.randomUUID();
        when(applicationRepository.findById(applicationId)).thenReturn(Optional.empty());

        // When
        Optional<CourseApplication> result = courseApplicationService.getApplicationById(applicationId);

        // Then
        assertFalse(result.isPresent());
    }
}