package be.smc.education.profacile.courseservice.service;

import be.smc.education.profacile.courseservice.core.dto.filter.OfferSearchFilters;
import be.smc.education.profacile.courseservice.core.dto.filter.TeacherOfferFilters;
import be.smc.education.profacile.courseservice.core.dto.publisher.EventPublisher;
import be.smc.education.profacile.courseservice.core.dto.records.*;
import be.smc.education.profacile.courseservice.core.entity.CourseApplication;
import be.smc.education.profacile.courseservice.core.entity.CourseOffer;
import be.smc.education.profacile.courseservice.core.entity.Subject;
import be.smc.education.profacile.courseservice.core.entity.enums.*;
import be.smc.education.profacile.courseservice.core.exception.OfferNotFoundException;
import be.smc.education.profacile.courseservice.core.exception.OfferStateException;
import be.smc.education.profacile.courseservice.core.exception.OfferValidationException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CourseOfferService Tests")
class CourseOfferServiceTest {

    @Mock
    private CourseOfferRepository courseOfferRepository;

    @Mock
    private SubjectRepository subjectRepository;

    @Mock
    private CourseApplicationRepository applicationRepository;

    @Mock
    private SubjectService subjectService;

    @Mock
    private EventPublisher eventPublisher;

    @Mock
    private TeacherService teacherService;

    @InjectMocks
    private CourseOfferServiceImpl courseOfferService;

    private CourseOffer testOffer;
    private CourseApplication testApplication;
    private UUID studentId;
    private UUID teacherId;
    Subject mathSubject;

    @BeforeEach
    void setUp() {
        studentId = UUID.randomUUID();
        teacherId = UUID.randomUUID();

        mathSubject = Subject.builder()
                .id(UUID.randomUUID())
                .name("Mathématiques")
                .code("MATH")
                .level(0)
                .isActive(true)
                .createdBy(UUID.randomUUID())
                .build();

        testOffer = CourseOffer.builder()
                .id(UUID.randomUUID())
                .title("Cours de Mathématiques")
                .description("Cours particulier de mathématiques niveau lycée")
                .subject(mathSubject)
                .level(CourseLevel.LYCEE)
                .courseType(CourseType.INDIVIDUAL)
                .budgetMin(BigDecimal.valueOf(20))
                .budgetMax(BigDecimal.valueOf(30))
                .totalHours(10)
                .sessionDuration(90)
                .locationType(LocationType.STUDENT_HOME)
                .studentCity("Brussels")
                .studentAddress("Rue de la Paix 123")
                .status(CourseOfferStatus.DRAFT)
                .createdBy(studentId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .viewCount(0)
                .applicationCount(0)
                .urgent(false)
                .featured(false)
                .build();

        testApplication = CourseApplication.builder()
                .id(UUID.randomUUID())
                .courseOffer(testOffer)
                .teacherId(teacherId)
                .status(ApplicationStatus.TEACHER_ACCEPTED)
                .createdAt(LocalDateTime.now())
                .coverMessage("Je suis intéressé par cette offre")
                .proposedHourlyRate(BigDecimal.valueOf(25))
                .build();
    }

    private CourseOffer copyOfferWithChanges(CourseOfferStatus status) {
        return copyOfferWithChanges(testOffer.getId(), status, testOffer.getCreatedBy());
    }

    private CourseOffer copyOfferWithChanges(UUID id, CourseOfferStatus status, UUID createdBy) {
        return CourseOffer.builder()
                .id(id)
                .title(testOffer.getTitle())
                .description(testOffer.getDescription())
                .subject(testOffer.getSubject())
                .level(testOffer.getLevel())
                .courseType(testOffer.getCourseType())
                .budgetMin(testOffer.getBudgetMin())
                .budgetMax(testOffer.getBudgetMax())
                .totalHours(testOffer.getTotalHours())
                .sessionDuration(testOffer.getSessionDuration())
                .locationType(testOffer.getLocationType())
                .studentCity(testOffer.getStudentCity())
                .studentAddress(testOffer.getStudentAddress())
                .createdBy(createdBy)
                .createdAt(testOffer.getCreatedAt())
                .updatedAt(testOffer.getUpdatedAt())
                .viewCount(testOffer.getViewCount())
                .applicationCount(testOffer.getApplicationCount())
                .urgent(testOffer.getUrgent())
                .featured(testOffer.getFeatured())
                .status(status)
                .build();
    }

    @Nested
    @DisplayName("Create Offer Tests")
    class CreateOfferTests {

        @Test
        @DisplayName("Should create offer successfully with valid data")
        void createOffer_ValidData_Success() {
            // Given
            CourseOffer newOffer = CourseOffer.builder()
                    .title("Nouveau Cours")
                    .subject(mathSubject)
                    .level(CourseLevel.COLLEGE)
                    .courseType(CourseType.INDIVIDUAL)
                    .totalHours(8)
                    .sessionDuration(60)
                    .locationType(LocationType.ONLINE)
                    .budgetMin(BigDecimal.valueOf(15))
                    .budgetMax(BigDecimal.valueOf(25))
                    .build();

            when(subjectService.existsByCode("MATH")).thenReturn(true);
            when(courseOfferRepository.hasActiveOfferForSubject(studentId, "Mathématiques")).thenReturn(false);
            when(courseOfferRepository.save(any(CourseOffer.class))).thenAnswer(invocation -> {
                CourseOffer saved = invocation.getArgument(0);
                saved.setId(UUID.randomUUID());
                return saved;
            });

            // When
            CourseOffer result = courseOfferService.createOffer(newOffer, studentId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getCreatedBy()).isEqualTo(studentId);
            assertThat(result.getStatus()).isEqualTo(CourseOfferStatus.DRAFT);
            assertThat(result.getViewCount()).isEqualTo(0);
            assertThat(result.getApplicationCount()).isEqualTo(0);
            assertThat(result.getFeatured()).isFalse();
            assertThat(result.getUrgent()).isFalse();

            verify(subjectService).existsByCode("MATH");
            verify(courseOfferRepository).hasActiveOfferForSubject(studentId, "Mathématiques");
            verify(courseOfferRepository).save(any(CourseOffer.class));
            verify(eventPublisher).publishEvent(any());
        }

        @Test
        @DisplayName("Should throw exception when subject doesn't exist")
        void createOffer_InvalidSubject_ThrowsException() {
            // Given

            Subject newSubject = Subject.builder()
                    .id(UUID.randomUUID())
                    .name("UNKNOWN")
                    .code("UNKNOWN")
                    .level(0)
                    .isActive(true)
                    .createdBy(UUID.randomUUID())
                    .build();

            CourseOffer newOffer = CourseOffer.builder()
                    .title("Test Course")
                    .subject(newSubject)
                    .level(CourseLevel.LYCEE)
                    .courseType(CourseType.INDIVIDUAL)
                    .totalHours(10)
                    .sessionDuration(90)
                    .locationType(LocationType.ONLINE)
                    .budgetMin(BigDecimal.valueOf(20))
                    .budgetMax(BigDecimal.valueOf(30))
                    .build();

            when(subjectService.existsByCode("UNKNOWN")).thenReturn(false);

            // When & Then
            assertThatThrownBy(() -> courseOfferService.createOffer(newOffer, studentId))
                    .isInstanceOf(OfferValidationException.class)
                    .hasMessageContaining("Subject code not found: UNKNOWN");
        }

        @Test
        @DisplayName("Should throw exception when creating offer with invalid budget range")
        void createOffer_InvalidBudgetRange_ThrowsException() {
            // Given
            CourseOffer invalidOffer = CourseOffer.builder()
                    .title("Test Course")
                    .subject(mathSubject)
                    .level(CourseLevel.LYCEE)
                    .courseType(CourseType.INDIVIDUAL)
                    .totalHours(10)
                    .sessionDuration(90)
                    .locationType(LocationType.STUDENT_HOME)
                    .budgetMin(BigDecimal.valueOf(50))
                    .budgetMax(BigDecimal.valueOf(20))
                    .build();

            // When & Then
            assertThatThrownBy(() -> courseOfferService.createOffer(invalidOffer, studentId))
                    .isInstanceOf(OfferValidationException.class)
                    .hasMessageContaining("Minimum budget cannot be greater than maximum budget");
        }

        @Test
        @DisplayName("Should throw exception when student already has active offer for subject")
        void createOffer_DuplicateActiveOffer_ThrowsException() {
            // Given
            lenient().when(subjectService.existsByCode("Mathématiques")).thenReturn(true);
            when(courseOfferRepository.hasActiveOfferForSubject(studentId, "Mathématiques")).thenReturn(true);

            // When & Then
            assertThatThrownBy(() -> courseOfferService.createOffer(testOffer, studentId))
                    .isInstanceOf(OfferValidationException.class)
                    .hasMessageContaining("Student already has an active offer for this subject");
        }

        @Test
        @DisplayName("Should throw exception for missing required fields")
        void createOffer_MissingRequiredFields_ThrowsException() {
            // Given
            CourseOffer invalidOffer = CourseOffer.builder()
                    .subject(null)
                    .description("Description without title")
                    .build();

            // When & Then
            assertThatThrownBy(() -> courseOfferService.createOffer(invalidOffer, studentId))
                    .isInstanceOf(OfferValidationException.class)
                    .hasMessageContaining("Title is required");
        }
    }

    @Nested
    @DisplayName("Update Offer Tests")
    class UpdateOfferTests {

        @Test
        @DisplayName("Should update draft offer successfully")
        void updateOffer_DraftStatus_Success() {
            // Given
            CourseOffer updatedOffer = CourseOffer.builder()
                    .id(testOffer.getId())
                    .title("Titre Modifié")
                    .description("Description modifiée")
                    .subject(testOffer.getSubject())
                    .level(testOffer.getLevel())
                    .courseType(testOffer.getCourseType())
                    .totalHours(testOffer.getTotalHours())
                    .sessionDuration(testOffer.getSessionDuration())
                    .locationType(testOffer.getLocationType())
                    .budgetMin(testOffer.getBudgetMin())
                    .budgetMax(testOffer.getBudgetMax())
                    .status(testOffer.getStatus())
                    .createdBy(testOffer.getCreatedBy())
                    .build();

            when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(testOffer));
            when(courseOfferRepository.save(any(CourseOffer.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // When
            CourseOffer result = courseOfferService.updateOffer(testOffer.getId(), updatedOffer, studentId);

            // Then
            assertThat(result.getTitle()).isEqualTo("Titre Modifié");
            assertThat(result.getDescription()).isEqualTo("Description modifiée");
            assertThat(result.getUpdatedBy()).isEqualTo(studentId);

            verify(courseOfferRepository).findById(testOffer.getId());
            verify(courseOfferRepository).save(any(CourseOffer.class));
        }

        @Test
        @DisplayName("Should throw exception when updating non-draft offer")
        void updateOffer_PublishedStatus_ThrowsException() {
            // Given
            CourseOffer publishedOffer = copyOfferWithChanges(CourseOfferStatus.OPEN);

            CourseOffer updatedData = CourseOffer.builder()
                    .title("New Title")
                    .subject(testOffer.getSubject())
                    .level(testOffer.getLevel())
                    .courseType(testOffer.getCourseType())
                    .totalHours(testOffer.getTotalHours())
                    .sessionDuration(testOffer.getSessionDuration())
                    .locationType(testOffer.getLocationType())
                    .budgetMin(testOffer.getBudgetMin())
                    .budgetMax(testOffer.getBudgetMax())
                    .build();

            when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(publishedOffer));

            // When & Then
            assertThatThrownBy(() -> courseOfferService.updateOffer(testOffer.getId(), updatedData, studentId))
                    .isInstanceOf(OfferStateException.class)
                    .hasMessageContaining("Offer cannot be modified in status");
        }

        @Test
        @DisplayName("Should throw exception when non-owner tries to update")
        void updateOffer_UnauthorizedUser_ThrowsException() {
            // Given
            UUID unauthorizedUserId = UUID.randomUUID();
            when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(testOffer));

            // When & Then
            assertThatThrownBy(() ->
                    courseOfferService.updateOffer(testOffer.getId(), testOffer, unauthorizedUserId))
                    .isInstanceOf(SecurityException.class)
                    .hasMessageContaining("User not authorized to update this offer");
        }

        @Test
        @DisplayName("Should throw exception when offer not found")
        void updateOffer_NotFound_ThrowsException() {
            // Given
            when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> courseOfferService.updateOffer(testOffer.getId(), testOffer, studentId))
                    .isInstanceOf(OfferNotFoundException.class)
                    .hasMessageContaining("Offer not found");
        }
    }

    @Nested
    @DisplayName("Publish Offer Tests")
    class PublishOfferTests {

        @Test
        @DisplayName("Should publish valid draft offer successfully")
        void publishOffer_ValidDraftOffer_Success() {
            // Given
            when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(testOffer));
            when(courseOfferRepository.save(any(CourseOffer.class))).thenAnswer(invocation -> {
                CourseOffer offer = invocation.getArgument(0);
                offer.setStatus(CourseOfferStatus.OPEN);
                offer.setPublishedAt(LocalDateTime.now());
                return offer;
            });

            // When
            CourseOffer result = courseOfferService.publishOffer(testOffer.getId(), studentId);

            // Then
            assertThat(result.getStatus()).isEqualTo(CourseOfferStatus.OPEN);
            assertThat(result.getPublishedAt()).isNotNull();

            verify(courseOfferRepository, times(2)).findById(testOffer.getId());
            verify(courseOfferRepository).save(any(CourseOffer.class));
        }

        @Test
        @DisplayName("Should throw exception when publishing already published offer")
        void publishOffer_AlreadyPublished_ThrowsException() {
            // Given
            CourseOffer publishedOffer = copyOfferWithChanges(CourseOfferStatus.OPEN);

            when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(publishedOffer));

            // When & Then
            assertThatThrownBy(() -> courseOfferService.publishOffer(testOffer.getId(), studentId))
                    .isInstanceOf(OfferStateException.class)
                    .hasMessageContaining("Offer cannot be published in current state");
        }

        @Test
        @DisplayName("Should throw exception when non-owner tries to publish")
        void publishOffer_UnauthorizedUser_ThrowsException() {
            // Given
            UUID unauthorizedUserId = UUID.randomUUID();
            when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(testOffer));

            // When & Then
            assertThatThrownBy(() -> courseOfferService.publishOffer(testOffer.getId(), unauthorizedUserId))
                    .isInstanceOf(SecurityException.class)
                    .hasMessageContaining("User not authorized to publish this offer");
        }
    }

    @Nested
    @DisplayName("Teacher Selection Tests")
    class TeacherSelectionTests {

        @Test
        @DisplayName("Should select teacher successfully for open offer")
        void selectTeacher_OpenOfferValidApplication_Success() {
            // Given
            CourseOffer openOffer = testOffer.builder()
                    .status(CourseOfferStatus.OPEN)
                    .createdBy(studentId) // Assurer que createdBy est défini
                    .build();

            when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(openOffer));
            when(applicationRepository.findById(testApplication.getId())).thenReturn(Optional.of(testApplication));
            when(applicationRepository.save(any(CourseApplication.class))).thenReturn(testApplication);
            when(courseOfferRepository.save(any(CourseOffer.class))).thenAnswer(invocation -> {
                CourseOffer offer = invocation.getArgument(0);
                offer.setStatus(CourseOfferStatus.TEACHER_SELECTED);
                offer.setSelectedTeacherId(teacherId);
                offer.setSelectedAt(LocalDateTime.now());
                return offer;
            });

            String reason = "Meilleur profil pour ce cours";

            // When
            CourseOffer result = courseOfferService.selectTeacher(
                    testOffer.getId(), testApplication.getId(), studentId, reason);

            // Then
            assertThat(result.getStatus()).isEqualTo(CourseOfferStatus.TEACHER_SELECTED);
            assertThat(result.getSelectedTeacherId()).isEqualTo(teacherId);
            assertThat(result.getSelectedAt()).isNotNull();

            verify(applicationRepository).findById(testApplication.getId());
            verify(applicationRepository).save(any(CourseApplication.class));
            verify(applicationRepository).rejectOtherApplications(eq(testOffer.getId()), eq(testApplication.getId()), any(LocalDateTime.class));
            verify(courseOfferRepository).save(any(CourseOffer.class));
        }

        @Test
        @DisplayName("Should throw exception when selecting teacher for non-open offer")
        void selectTeacher_NonOpenOffer_ThrowsException() {
            // Given
            CourseOffer draftOffer = copyOfferWithChanges(CourseOfferStatus.DRAFT);

            when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(draftOffer));

            // When & Then
            assertThatThrownBy(() ->
                    courseOfferService.selectTeacher(testOffer.getId(), testApplication.getId(), studentId, "reason"))
                    .isInstanceOf(OfferStateException.class)
                    .hasMessageContaining("Can only select teacher for OPEN offers");
        }

        @Test
        @DisplayName("Should throw exception when application not accepted by teacher")
        void selectTeacher_NonAcceptedApplication_ThrowsException() {
            // Given
            CourseOffer openOffer = CourseOffer.builder()
                    .id(testOffer.getId())
                    .status(CourseOfferStatus.OPEN)
                    .createdBy(studentId)
                    .build();

            CourseApplication pendingApplication = CourseApplication.builder()
                    .id(testApplication.getId())
                    .courseOffer(openOffer)
                    .teacherId(testApplication.getTeacherId())
                    .status(ApplicationStatus.TEACHER_PENDING)
                    .createdAt(testApplication.getCreatedAt())
                    .coverMessage(testApplication.getCoverMessage())
                    .proposedHourlyRate(testApplication.getProposedHourlyRate())
                    .build();

            when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(openOffer));
            when(applicationRepository.findById(testApplication.getId())).thenReturn(Optional.of(pendingApplication));

            // When & Then
            assertThatThrownBy(() ->
                    courseOfferService.selectTeacher(testOffer.getId(), testApplication.getId(), studentId, "reason"))
                    .isInstanceOf(OfferStateException.class)
                    .hasMessageContaining("Can only select applications accepted by teacher");
        }

        @Nested
        @DisplayName("Course Lifecycle Tests")
        class CourseLifecycleTests {

            @Test
            @DisplayName("Should start course when teacher is selected")
            void startCourse_TeacherSelected_Success() {
                // Given
                CourseOffer offerWithTeacher = copyOfferWithChanges(CourseOfferStatus.TEACHER_SELECTED);
                offerWithTeacher.setSelectedTeacherId(teacherId);

                when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(offerWithTeacher));
                when(courseOfferRepository.save(any(CourseOffer.class))).thenAnswer(invocation -> {
                    CourseOffer offer = invocation.getArgument(0);
                    offer.setStatus(CourseOfferStatus.IN_PROGRESS);
                    offer.setStartedAt(LocalDateTime.now());
                    return offer;
                });

                // When
                CourseOffer result = courseOfferService.startCourse(testOffer.getId(), studentId);

                // Then
                assertThat(result.getStatus()).isEqualTo(CourseOfferStatus.IN_PROGRESS);
                assertThat(result.getStartedAt()).isNotNull();

                verify(courseOfferRepository).save(any(CourseOffer.class));
            }

            @Test
            @DisplayName("Should complete course when in progress")
            void completeCourse_InProgress_Success() {
                // Given
                CourseOffer inProgressOffer = copyOfferWithChanges(CourseOfferStatus.IN_PROGRESS);

                when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(inProgressOffer));
                when(courseOfferRepository.save(any(CourseOffer.class))).thenAnswer(invocation -> {
                    CourseOffer offer = invocation.getArgument(0);
                    offer.setStatus(CourseOfferStatus.COMPLETED);
                    offer.setCompletedAt(LocalDateTime.now());
                    return offer;
                });

                String feedback = "Cours terminé avec succès";

                // When
                CourseOffer result = courseOfferService.completeCourse(testOffer.getId(), studentId, feedback);

                // Then
                assertThat(result.getStatus()).isEqualTo(CourseOfferStatus.COMPLETED);
                assertThat(result.getCompletedAt()).isNotNull();
                assertThat(result.getInternalNotes()).isEqualTo(feedback);

                verify(courseOfferRepository).save(any(CourseOffer.class));
            }

            @Test
            @DisplayName("Should cancel offer with reason")
            void cancelOffer_ValidOffer_Success() {
                // Given
                when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(testOffer));
                when(courseOfferRepository.save(any(CourseOffer.class))).thenAnswer(invocation -> {
                    CourseOffer offer = invocation.getArgument(0);
                    offer.setStatus(CourseOfferStatus.CANCELLED);
                    offer.setCancelledAt(LocalDateTime.now());
                    return offer;
                });

                String reason = "Plus besoin du cours";

                // When
                CourseOffer result = courseOfferService.cancelOffer(testOffer.getId(), studentId, reason);

                // Then
                assertThat(result.getStatus()).isEqualTo(CourseOfferStatus.CANCELLED);
                assertThat(result.getCancelledAt()).isNotNull();
                assertThat(result.getCancellationReason()).isEqualTo(reason);

                verify(courseOfferRepository).save(any(CourseOffer.class));
            }
        }

        @Nested
        @DisplayName("Search and Filter Tests")
        class SearchFilterTests {

            @Test
            @DisplayName("Should search active offers with filters")
            void searchActiveOffers_WithFilters_Success() {
                // Given
                Pageable pageable = PageRequest.of(0, 10);
                List<CourseOffer> offers = Arrays.asList(testOffer);
                Page<CourseOffer> page = new PageImpl<>(offers, pageable, offers.size());

                OfferSearchFilters filters = new OfferSearchFilters(
                        "Mathématiques",
                        CourseLevel.LYCEE,
                        LocationType.STUDENT_HOME,
                        "Brussels",
                        BigDecimal.valueOf(15),
                        BigDecimal.valueOf(35)
                );

                when(courseOfferRepository.searchOffers(
                        eq("Mathématiques"),
                        eq(CourseLevel.LYCEE),
                        eq(LocationType.STUDENT_HOME),
                        eq("Brussels"),
                        eq(BigDecimal.valueOf(15)),
                        eq(BigDecimal.valueOf(35)),
                        any(LocalDateTime.class),
                        eq(pageable)
                )).thenReturn(page);

                // When
                Page<CourseOffer> result = courseOfferService.searchActiveOffers(filters, pageable);

                // Then
                assertThat(result.getContent()).hasSize(1);
                assertThat(result.getContent().get(0).getSubject().getName()).isEqualTo("Mathématiques"); // Utiliser getName()
            }

            @Test
            @DisplayName("Should search by keyword")
            void searchByKeyword_ValidKeyword_Success() {
                // Given
                String keyword = "mathématiques";
                Pageable pageable = PageRequest.of(0, 10);
                List<CourseOffer> offers = Arrays.asList(testOffer);
                Page<CourseOffer> page = new PageImpl<>(offers, pageable, offers.size());

                when(courseOfferRepository.searchByKeyword(eq(keyword), any(LocalDateTime.class), eq(pageable)))
                        .thenReturn(page);

                // When
                Page<CourseOffer> result = courseOfferService.searchByKeyword(keyword, pageable);

                // Then
                assertThat(result.getContent()).hasSize(1);
                verify(courseOfferRepository).searchByKeyword(eq(keyword), any(LocalDateTime.class), eq(pageable));
            }

            @Test
            @DisplayName("Should get student offers")
            void getStudentOffers_ValidStudentId_Success() {
                // Given
                Pageable pageable = PageRequest.of(0, 10);
                List<CourseOffer> offers = Arrays.asList(testOffer);
                Page<CourseOffer> page = new PageImpl<>(offers, pageable, offers.size());

                when(courseOfferRepository.findByStudentId(studentId, pageable)).thenReturn(page);

                // When
                Page<CourseOffer> result = courseOfferService.getStudentOffers(studentId, pageable);

                // Then
                assertThat(result.getContent()).hasSize(1);
                assertThat(result.getContent().get(0).getCreatedBy()).isEqualTo(studentId);
            }

            @Test
            @DisplayName("Should get eligible offers for teacher")
            void getEligibleOffers_ValidTeacher_Success() {
                // Given
                Pageable pageable = PageRequest.of(0, 10);
                List<CourseOffer> offers = Arrays.asList(testOffer);
                Page<CourseOffer> page = new PageImpl<>(offers, pageable, offers.size());

                TeacherOfferFilters filters = new TeacherOfferFilters(
                        Arrays.asList("Mathématiques"),
                        BigDecimal.valueOf(20),
                        BigDecimal.valueOf(40),
                        Arrays.asList(LocationType.STUDENT_HOME, LocationType.ONLINE),
                        "Brussels"
                );

                when(courseOfferRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

                // When
                Page<CourseOffer> result = courseOfferService.getEligibleOffers(teacherId, filters, pageable);

                // Then
                assertThat(result.getContent()).hasSize(1);
                verify(courseOfferRepository).findAll(any(Specification.class), eq(pageable));
            }
        }

        @Nested
        @DisplayName("Statistics Tests")
        class StatisticsTests {

            @Test
            @DisplayName("Should get global statistics")
            void getGlobalStatistics_Success() {
                // Given - Utiliser les records au lieu d'Object[]
                when(courseOfferRepository.countByStatus()).thenReturn(Arrays.asList(
                        new StatusCount(CourseOfferStatus.OPEN, 25L),
                        new StatusCount(CourseOfferStatus.IN_PROGRESS, 20L),
                        new StatusCount(CourseOfferStatus.COMPLETED, 55L)
                ));

                when(courseOfferRepository.getAverageBudgetBySubject()).thenReturn(Arrays.asList(
                        new SubjectBudgetAnalysis("Mathématiques", 22.5, 30.0, 10L)
                ));

                // When
                OfferStatistics result = courseOfferService.getGlobalStatistics();

                // Then
                assertThat(result.totalOffers()).isEqualTo(100L);
                assertThat(result.activeOffers()).isEqualTo(45L);
                assertThat(result.completedOffers()).isEqualTo(55L);
                assertThat(result.averageBudget()).isEqualTo(30.0);
            }

            @Test
            @DisplayName("Should get statistics by subject")
            void getStatisticsBySubject_Success() {
                // Given - Utiliser SubjectBudgetAnalysis record
                when(courseOfferRepository.getAverageBudgetBySubject()).thenReturn(Arrays.asList(
                        new SubjectBudgetAnalysis("Mathématiques", 22.5, 30.0, 15L),
                        new SubjectBudgetAnalysis("Physique", 18.0, 25.0, 8L)
                ));

                // When
                List<SubjectStats> result = courseOfferService.getStatisticsBySubject();

                // Then
                assertThat(result).hasSize(2);
                assertThat(result.get(0).subject()).isEqualTo("Mathématiques");
                assertThat(result.get(0).offerCount()).isEqualTo(15L);
                assertThat(result.get(0).averageBudget()).isEqualTo(30.0);
            }

            @Test
            @DisplayName("Should increment view count")
            void incrementViewCount_ValidOffer_Success() {
                // When
                courseOfferService.incrementViewCount(testOffer.getId(), studentId);

                // Then
                verify(courseOfferRepository).incrementViewCount(testOffer.getId());
            }
        }

        @Nested
        @DisplayName("Validation Tests")
        class ValidationTests {

            @Test
            @DisplayName("Should validate complete offer creation")
            void validateOfferCreation_CompleteValidOffer_Success() {
                // Given
                when(courseOfferRepository.hasActiveOfferForSubject(studentId, "Mathématiques")).thenReturn(false);

                // When & Then
                assertThatCode(() -> courseOfferService.validateOfferCreation(testOffer, studentId))
                        .doesNotThrowAnyException();
            }

            @Test
            @DisplayName("Should validate location requirements")
            void validateOfferCreation_LocationTypeRequiresAddress_Success() {
                // Given
                CourseOffer offerWithAddress = copyOfferWithChanges(testOffer.getStatus());
                offerWithAddress.setLocationType(LocationType.STUDENT_HOME);
                offerWithAddress.setStudentAddress("Rue de la Paix 123");

                when(courseOfferRepository.hasActiveOfferForSubject(studentId, "Mathématiques")).thenReturn(false);

                // When & Then
                assertThatCode(() -> courseOfferService.validateOfferCreation(offerWithAddress, studentId))
                        .doesNotThrowAnyException();
            }

            @Test
            @DisplayName("Should check if student can create offer")
            void canStudentCreateOffer_NoActiveOffer_Success() {
                // Given
                when(courseOfferRepository.hasActiveOfferForSubject(studentId, "Mathématiques")).thenReturn(false);

                // When
                boolean result = courseOfferService.canStudentCreateOffer(studentId, "Mathématiques");

                // Then
                assertThat(result).isTrue();
            }

            @Test
            @DisplayName("Should prevent duplicate active offers for same subject")
            void canStudentCreateOffer_HasActiveOffer_ReturnsFalse() {
                // Given
                when(courseOfferRepository.hasActiveOfferForSubject(studentId, "Mathématiques")).thenReturn(true);

                // When
                boolean result = courseOfferService.canStudentCreateOffer(studentId, "Mathématiques");

                // Then
                assertThat(result).isFalse();
            }

            @Test
            @DisplayName("Should check if offer can be published")
            void canOfferBePublished_ValidDraftOffer_ReturnsTrue() {
                // Given
                when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(testOffer));

                // When
                boolean result = courseOfferService.canOfferBePublished(testOffer.getId());

                // Then
                assertThat(result).isTrue();
            }

            @Test
            @DisplayName("Should prevent publishing incomplete offer")
            void canOfferBePublished_IncompleteOffer_ReturnsFalse() {
                // Given
                CourseOffer incompleteOffer = copyOfferWithChanges(testOffer.getStatus());
                incompleteOffer.setTitle("");

                when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(incompleteOffer));

                // When
                boolean result = courseOfferService.canOfferBePublished(testOffer.getId());

                // Then
                assertThat(result).isFalse();
            }
        }

        @Nested
        @DisplayName("Teacher Eligibility Tests")
        class TeacherEligibilityTests {

            @Test
            @DisplayName("Should check teacher eligibility for active offer")
            void isTeacherEligibleForOffer_ActiveOfferNoApplication_ReturnsTrue() {
                // Given
                CourseOffer activeOffer = copyOfferWithChanges(CourseOfferStatus.OPEN);
                activeOffer.setTeacherSelectionDeadline(LocalDateTime.now().plusDays(7)); // Deadline future
                activeOffer.setPublishedAt(LocalDateTime.now()); // Offre publiée

                when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(activeOffer));
                when(applicationRepository.hasTeacherApplied(testOffer.getId(), teacherId)).thenReturn(false);

                // When
                boolean result = courseOfferService.isTeacherEligibleForOffer(testOffer.getId(), teacherId);

                // Then
                assertThat(result).isTrue();
            }

            @Test
            @DisplayName("Should prevent teacher from applying twice")
            void isTeacherEligibleForOffer_TeacherAlreadyApplied_ReturnsFalse() {
                // Given
                CourseOffer activeOffer = testOffer.builder()
                        .status(CourseOfferStatus.OPEN)
                        .build();

                lenient().when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(activeOffer));
                lenient().when(applicationRepository.hasTeacherApplied(testOffer.getId(), teacherId)).thenReturn(true);

                // When
                boolean result = courseOfferService.isTeacherEligibleForOffer(testOffer.getId(), teacherId);

                // Then
                assertThat(result).isFalse();
            }

            @Test
            @DisplayName("Should prevent application to inactive offer")
            void isTeacherEligibleForOffer_InactiveOffer_ReturnsFalse() {
                // Given
                CourseOffer inactiveOffer = copyOfferWithChanges(CourseOfferStatus.DRAFT);

                when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(inactiveOffer));

                // When
                boolean result = courseOfferService.isTeacherEligibleForOffer(testOffer.getId(), teacherId);

                // Then
                assertThat(result).isFalse();
            }

            @Test
            @DisplayName("Should get recommended offers for teacher")
            void getRecommendedOffers_TeacherWithSubjects_Success() {
                // Given
                List<String> teacherSubjects = Arrays.asList("Mathématiques", "Physique");
                BigDecimal minHourlyRate = BigDecimal.valueOf(20);
                Pageable pageable = PageRequest.of(0, 10);
                List<CourseOffer> offers = Arrays.asList(testOffer);
                Page<CourseOffer> page = new PageImpl<>(offers, pageable, offers.size());

                when(courseOfferRepository.findOffersForTeacher(
                        eq(teacherId),
                        eq("Mathématiques"),
                        eq(minHourlyRate),
                        any(LocalDateTime.class),
                        eq(pageable)
                )).thenReturn(page);

                // When
                Page<CourseOffer> result = courseOfferService.getRecommendedOffers(
                        teacherId, teacherSubjects, minHourlyRate, pageable);

                // Then
                assertThat(result.getContent()).hasSize(1);
            }

            @Test
            @DisplayName("Should return empty page when teacher has no subjects")
            void getRecommendedOffers_NoSubjects_ReturnsEmptyPage() {
                // Given
                List<String> emptySubjects = Collections.emptyList();
                Pageable pageable = PageRequest.of(0, 10);

                // When
                Page<CourseOffer> result = courseOfferService.getRecommendedOffers(
                        teacherId, emptySubjects, BigDecimal.valueOf(20), pageable);

                // Then
                assertThat(result.getContent()).isEmpty();
            }
        }

        @Nested
        @DisplayName("Offer Management Tests")
        class OfferManagementTests {

            @Test
            @DisplayName("Should set featured status")
            void setFeaturedStatus_ValidOffer_Success() {
                // Given
                when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(testOffer));
                when(courseOfferRepository.save(any(CourseOffer.class))).thenAnswer(invocation -> invocation.getArgument(0));

                // When
                courseOfferService.setFeaturedStatus(testOffer.getId(), true, UUID.randomUUID());

                // Then
                verify(courseOfferRepository).findById(testOffer.getId());
                verify(courseOfferRepository).save(any(CourseOffer.class));
            }

            @Test
            @DisplayName("Should set urgent status by owner")
            void setUrgentStatus_OfferOwner_Success() {
                // Given
                when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(testOffer));
                when(courseOfferRepository.save(any(CourseOffer.class))).thenAnswer(invocation -> invocation.getArgument(0));

                // When
                courseOfferService.setUrgentStatus(testOffer.getId(), true, studentId);

                // Then
                verify(courseOfferRepository).findById(testOffer.getId());
                verify(courseOfferRepository).save(any(CourseOffer.class));
            }

            @Test
            @DisplayName("Should throw exception when non-owner tries to set urgent status")
            void setUrgentStatus_NonOwner_ThrowsException() {
                // Given
                UUID unauthorizedUserId = UUID.randomUUID();
                when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(testOffer));

                // When & Then
                assertThatThrownBy(() ->
                        courseOfferService.setUrgentStatus(testOffer.getId(), true, unauthorizedUserId))
                        .isInstanceOf(SecurityException.class)
                        .hasMessageContaining("User not authorized to update urgent status");
            }

            @Test
            @DisplayName("Should delete draft offer")
            void deleteOffer_DraftOffer_Success() {
                // Given
                when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(testOffer));

                // When
                courseOfferService.deleteOffer(testOffer.getId(), studentId);

                // Then
                verify(courseOfferRepository).delete(testOffer);
            }

            @Test
            @DisplayName("Should throw exception when deleting published offer")
            void deleteOffer_PublishedOffer_ThrowsException() {
                // Given
                CourseOffer publishedOffer = copyOfferWithChanges(CourseOfferStatus.OPEN);

                when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(publishedOffer));

                // When & Then
                assertThatThrownBy(() -> courseOfferService.deleteOffer(testOffer.getId(), studentId))
                        .isInstanceOf(OfferStateException.class)
                        .hasMessageContaining("Only draft offers can be deleted");
            }

            @Test
            @DisplayName("Should expire old offers")
            void expireOldOffers_HasExpiredOffers_Success() {
                // Given
                List<CourseOffer> expiredOffers = Arrays.asList(
                        testOffer.builder()
                                .status(CourseOfferStatus.OPEN)
                                .build()
                );

                when(courseOfferRepository.findExpiredOffers(any(LocalDateTime.class))).thenReturn(expiredOffers);
                when(courseOfferRepository.saveAll(any())).thenReturn(expiredOffers);

                // When
                int result = courseOfferService.expireOldOffers();

                // Then
                assertThat(result).isEqualTo(1);
                verify(courseOfferRepository).findExpiredOffers(any(LocalDateTime.class));
                verify(courseOfferRepository).saveAll(expiredOffers);
            }
        }

        @Nested
        @DisplayName("Reporting Tests")
        class ReportingTests {

            @Test
            @DisplayName("Should generate monthly report")
            void getMonthlyReport_ValidPeriod_Success() {
                // Given
                int year = 2024;
                int month = 3;

                // Utiliser DailyOfferByStatus au lieu d'Object[]
                when(courseOfferRepository.getDailyOffersByStatus(any(LocalDateTime.class), any(LocalDateTime.class)))
                        .thenReturn(Arrays.asList(
                                new DailyOfferByStatus(LocalDate.of(2024, 3, 1), 5L, CourseOfferStatus.OPEN),
                                new DailyOfferByStatus(LocalDate.of(2024, 3, 15), 3L, CourseOfferStatus.COMPLETED)
                        ));

                // Utiliser SubjectCount au lieu d'Object[]
                when(courseOfferRepository.countBySubject()).thenReturn(Arrays.asList(
                        new SubjectCount(UUID.randomUUID(), "Mathématiques", "MATH", 10L),
                        new SubjectCount(UUID.randomUUID(), "Physique", "PHYS", 5L)
                ));

                // When
                MonthlyOfferReport result = courseOfferService.getMonthlyReport(year, month);

                // Then
                assertThat(result.year()).isEqualTo(year);
                assertThat(result.month()).isEqualTo(month);
                assertThat(result.offersCreated()).isEqualTo(5L);
                assertThat(result.offersCompleted()).isEqualTo(3L);
                assertThat(result.subjectDistribution()).hasSize(2);
                assertThat(result.dailyStats()).hasSize(31);
            }

            @Test
            @DisplayName("Should analyze trends")
            void analyzeTrends_ValidPeriod_Success() {
                // Given
                int days = 30;
                Pageable unpaged = Pageable.unpaged();
                Page<CourseOffer> recentOffers = new PageImpl<>(Arrays.asList(testOffer));

                when(courseOfferRepository.findRecentOffers(any(LocalDateTime.class), eq(unpaged)))
                        .thenReturn(recentOffers);
                when(courseOfferRepository.count()).thenReturn(100L);

                // Utiliser SubjectCount au lieu d'Object[]
                when(courseOfferRepository.countBySubject()).thenReturn(Arrays.asList(
                        new SubjectCount("Mathématiques", 25L),
                        new SubjectCount("Physique", 15L),
                        new SubjectCount("Chimie", 10L)
                ));

                // Utiliser SubjectBudgetAnalysis au lieu d'Object[]
                when(courseOfferRepository.getAverageBudgetBySubject()).thenReturn(Arrays.asList(
                        new SubjectBudgetAnalysis("Mathématiques", 22.5, 30.0, 10L)
                ));

                // When
                OfferTrendsAnalysis result = courseOfferService.analyzeTrends(days);

                // Then
                assertThat(result.growthRate()).isEqualTo(1.0);
                assertThat(result.trendingSubjects()).contains("Mathématiques", "Physique");
                assertThat(result.decliningSubjects()).contains("Latin", "Grec ancien");
                assertThat(result.budgetTrends()).containsKey("Mathématiques");
            }

           /* @Test
            @DisplayName("Should find offers needing attention")
            void getOffersNeedingAttention_HasProblematicOffers_Success() {
                // Given
                List<CourseOffer> problematicOffers = List.of(
                        copyOfferWithChanges(CourseOfferStatus.OPEN)
                );

                when(courseOfferRepository.findOffersNeedingAttention(
                        any(LocalDateTime.class), any(LocalDateTime.class), any(LocalDateTime.class)))
                        .thenReturn(problematicOffers);

                // When
                List<CourseOffer> result = courseOfferService.getOffersNeedingAttention();

                // Then
                assertThat(result).hasSize(1);
                assertThat(result.getFirst().getStatus()).isEqualTo(CourseOfferStatus.OPEN);
                verify(courseOfferRepository).findOffersNeedingAttention(
                        any(LocalDateTime.class), any(LocalDateTime.class), any(LocalDateTime.class));
            }*/

            @Nested
            @DisplayName("Edge Cases and Error Handling")
            class EdgeCasesTests {

                @Test
                @DisplayName("Should handle null filter gracefully")
                void searchActiveOffers_NullFilters_HandlesGracefully() {
                    // Given
                    Pageable pageable = PageRequest.of(0, 10);
                    OfferSearchFilters nullFilters = null;

                    // When & Then
                    assertThatThrownBy(() -> courseOfferService.searchActiveOffers(nullFilters, pageable))
                            .isInstanceOf(NullPointerException.class);
                }

                @Test
                @DisplayName("Should handle empty search results")
                void searchByKeyword_EmptyResults_ReturnsEmptyPage() {
                    // Given
                    String keyword = "nonexistent";
                    Pageable pageable = PageRequest.of(0, 10);
                    Page<CourseOffer> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);

                    when(courseOfferRepository.searchByKeyword(eq(keyword), any(LocalDateTime.class), eq(pageable)))
                            .thenReturn(emptyPage);

                    // When
                    Page<CourseOffer> result = courseOfferService.searchByKeyword(keyword, pageable);

                    // Then
                    assertThat(result.getContent()).isEmpty();
                    assertThat(result.getTotalElements()).isEqualTo(0);
                }

                @Test
                @DisplayName("Should handle missing application in teacher selection")
                void selectTeacher_ApplicationNotFound_ThrowsException() {
                    // Given
                    CourseOffer openOffer = CourseOffer.builder()
                            .id(testOffer.getId())
                            .title(testOffer.getTitle())
                            .description(testOffer.getDescription())
                            .subject(testOffer.getSubject())
                            .level(testOffer.getLevel())
                            .courseType(testOffer.getCourseType())
                            .budgetMin(testOffer.getBudgetMin())
                            .budgetMax(testOffer.getBudgetMax())
                            .totalHours(testOffer.getTotalHours())
                            .sessionDuration(testOffer.getSessionDuration())
                            .locationType(testOffer.getLocationType())
                            .studentCity(testOffer.getStudentCity())
                            .studentAddress(testOffer.getStudentAddress())
                            .createdBy(studentId)
                            .createdAt(testOffer.getCreatedAt())
                            .updatedAt(testOffer.getUpdatedAt())
                            .viewCount(testOffer.getViewCount())
                            .applicationCount(testOffer.getApplicationCount())
                            .urgent(testOffer.getUrgent())
                            .featured(testOffer.getFeatured())
                            .status(CourseOfferStatus.OPEN)
                            .build();

                    when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(openOffer));
                    when(applicationRepository.findById(testApplication.getId())).thenReturn(Optional.empty());

                    // When & Then
                    assertThatThrownBy(() ->
                            courseOfferService.selectTeacher(testOffer.getId(), testApplication.getId(), studentId, "reason"))
                            .isInstanceOf(EntityNotFoundException.class)
                            .hasMessageContaining("Application not found:");
                }

                @Test
                @DisplayName("Should handle application for wrong offer")
                void selectTeacher_ApplicationForWrongOffer_ThrowsException() {
                    // Given
                    UUID wrongOfferId = UUID.randomUUID();
                    CourseOffer wrongOffer = CourseOffer.builder()
                            .id(wrongOfferId)
                            .title(testOffer.getTitle())
                            .description(testOffer.getDescription())
                            .subject(testOffer.getSubject())
                            .level(testOffer.getLevel())
                            .courseType(testOffer.getCourseType())
                            .budgetMin(testOffer.getBudgetMin())
                            .budgetMax(testOffer.getBudgetMax())
                            .totalHours(testOffer.getTotalHours())
                            .sessionDuration(testOffer.getSessionDuration())
                            .locationType(testOffer.getLocationType())
                            .studentCity(testOffer.getStudentCity())
                            .studentAddress(testOffer.getStudentAddress())
                            .createdBy(studentId)
                            .createdAt(testOffer.getCreatedAt())
                            .updatedAt(testOffer.getUpdatedAt())
                            .viewCount(testOffer.getViewCount())
                            .applicationCount(testOffer.getApplicationCount())
                            .urgent(testOffer.getUrgent())
                            .featured(testOffer.getFeatured())
                            .status(CourseOfferStatus.DRAFT)
                            .build();

                    CourseOffer openOffer = CourseOffer.builder()
                            .id(testOffer.getId())
                            .title(testOffer.getTitle())
                            .description(testOffer.getDescription())
                            .subject(testOffer.getSubject())
                            .level(testOffer.getLevel())
                            .courseType(testOffer.getCourseType())
                            .budgetMin(testOffer.getBudgetMin())
                            .budgetMax(testOffer.getBudgetMax())
                            .totalHours(testOffer.getTotalHours())
                            .sessionDuration(testOffer.getSessionDuration())
                            .locationType(testOffer.getLocationType())
                            .studentCity(testOffer.getStudentCity())
                            .studentAddress(testOffer.getStudentAddress())
                            .createdBy(studentId)
                            .createdAt(testOffer.getCreatedAt())
                            .updatedAt(testOffer.getUpdatedAt())
                            .viewCount(testOffer.getViewCount())
                            .applicationCount(testOffer.getApplicationCount())
                            .urgent(testOffer.getUrgent())
                            .featured(testOffer.getFeatured())
                            .status(CourseOfferStatus.OPEN)
                            .build();

                    CourseApplication wrongApplication = testApplication.builder()
                            .courseOffer(wrongOffer)
                            .build();

                    when(courseOfferRepository.findById(testOffer.getId())).thenReturn(Optional.of(openOffer));
                    when(applicationRepository.findById(testApplication.getId())).thenReturn(Optional.of(wrongApplication));

                    // When & Then
                    assertThatThrownBy(() ->
                            courseOfferService.selectTeacher(testOffer.getId(), testApplication.getId(), studentId, "reason"))
                            .isInstanceOf(IllegalArgumentException.class)
                            .hasMessageContaining("Application does not belong to this offer");
                }

                @Test
                @DisplayName("Should handle zero budget gracefully")
                void validateOfferCreation_ZeroBudget_ThrowsException() {
                    // Given
                    CourseOffer zeroBudgetOffer = copyOfferWithChanges(testOffer.getStatus());
                    zeroBudgetOffer.setBudgetMax(BigDecimal.ZERO);

                    // When & Then
                    assertThatThrownBy(() -> courseOfferService.validateOfferCreation(zeroBudgetOffer, studentId))
                            .isInstanceOf(OfferValidationException.class);
                }

                @Test
                @DisplayName("Should handle negative session duration")
                void validateOfferCreation_NegativeSessionDuration_ThrowsException() {
                    // Given
                    CourseOffer invalidOffer = copyOfferWithChanges(testOffer.getStatus());
                    invalidOffer.setSessionDuration(-30);

                    // When & Then
                    assertThatThrownBy(() -> courseOfferService.validateOfferCreation(invalidOffer, studentId))
                            .isInstanceOf(OfferValidationException.class)
                            .hasMessageContaining("Session duration must be positive");
                }
            }

            @Nested
            @DisplayName("Performance and Batch Operations")
            class PerformanceTests {

                @Test
                @DisplayName("Should handle batch expiration efficiently")
                void expireOldOffers_LargeBatch_HandlesEfficiently() {
                    // Given
                    List<CourseOffer> manyExpiredOffers = new ArrayList<>();
                    for (int i = 0; i < 100; i++) {
                        manyExpiredOffers.add(copyOfferWithChanges(UUID.randomUUID(), CourseOfferStatus.OPEN, studentId));
                    }

                    when(courseOfferRepository.findExpiredOffers(any(LocalDateTime.class))).thenReturn(manyExpiredOffers);
                    when(courseOfferRepository.saveAll(any())).thenReturn(manyExpiredOffers);

                    // When
                    int result = courseOfferService.expireOldOffers();

                    // Then
                    assertThat(result).isEqualTo(100);
                    verify(courseOfferRepository, times(1)).saveAll(any()); // Should batch save
                }

                @Test
                @DisplayName("Should handle pagination correctly")
                void getStudentOffers_LargePagination_HandlesCorrectly() {
                    // Given
                    Pageable largePage = PageRequest.of(10, 50); // Page 10 with 50 items per page
                    Page<CourseOffer> emptyPage = new PageImpl<>(Collections.emptyList(), largePage, 0);

                    when(courseOfferRepository.findByStudentId(studentId, largePage)).thenReturn(emptyPage);

                    // When
                    Page<CourseOffer> result = courseOfferService.getStudentOffers(studentId, largePage);

                    // Then
                    assertThat(result.getContent()).isEmpty();
                    assertThat(result.getPageable().getPageNumber()).isEqualTo(10);
                    assertThat(result.getPageable().getPageSize()).isEqualTo(50);
                }
            }
        }
    }
}