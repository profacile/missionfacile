package be.smc.education.profacile.courseservice.controller;

import be.smc.education.profacile.courseservice.core.dto.records.TeacherApplicationStats;
import be.smc.education.profacile.courseservice.core.dto.request.application.CreateCourseApplicationRequest;
import be.smc.education.profacile.courseservice.core.dto.request.application.RejectApplicationRequest;
import be.smc.education.profacile.courseservice.core.dto.request.application.SelectApplicationRequest;
import be.smc.education.profacile.courseservice.core.dto.request.application.UpdateCourseApplicationRequest;
import be.smc.education.profacile.courseservice.core.entity.CourseApplication;
import be.smc.education.profacile.courseservice.core.entity.enums.ApplicationStatus;
import be.smc.education.profacile.courseservice.rest.mapper.CourseApplicationMapper;
import be.smc.education.profacile.courseservice.security.SecurityService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("CourseApplicationController Tests")
class CourseApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CourseApplicationService courseApplicationService;

    @MockitoBean
    private SecurityService securityService;

    @MockitoBean
    private CourseApplicationMapper courseApplicationMapper;

    private CourseApplication testApplication;
    private UUID teacherId;
    private UUID studentId;
    private UUID offerId;

    @BeforeEach
    void setUp() {
        teacherId = UUID.randomUUID();
        studentId = UUID.randomUUID();
        offerId = UUID.randomUUID();

        testApplication = CourseApplication.builder()
                .id(UUID.randomUUID())
                .teacherId(teacherId)
                .status(ApplicationStatus.TEACHER_PENDING)
                .coverMessage("Test cover message")
                .proposedHourlyRate(BigDecimal.valueOf(30.0))
                .createdAt(LocalDateTime.now())
                .build();
    }

    private CreateCourseApplicationRequest createValidApplicationRequest() {
        return CreateCourseApplicationRequest.builder()
                .courseOfferId(offerId)
                .coverMessage("I am very interested in this teaching position and would like to offer my services. I have extensive experience in this subject matter and believe I can provide excellent educational support to students. My approach focuses on personalized learning and helping students achieve their academic goals through clear explanations and practical examples.")
                .proposedHourlyRate(BigDecimal.valueOf(30.0))
                .teachingApproach("Student-centered approach with personalized learning")
                .build();
    }

    private UpdateCourseApplicationRequest createValidUpdateRequest() {
        return UpdateCourseApplicationRequest.builder()
                .coverMessage("This is my updated cover message with much more detailed information about my qualifications and teaching approach. I want to emphasize my commitment to student success and my ability to adapt teaching methods to individual learning styles.")
                .proposedHourlyRate(BigDecimal.valueOf(35.0))
                .build();
    }

    @Nested
    @DisplayName("Create Application Tests")
    class CreateApplicationTests {

        @Test
        @DisplayName("Should create application successfully")
        @WithMockUser(roles = "TEACHER")
        void shouldCreateApplicationSuccessfully() throws Exception {
            // Given
            CreateCourseApplicationRequest request = createValidApplicationRequest();

            when(securityService.getCurrentUserId()).thenReturn(teacherId.toString());
            when(courseApplicationMapper.toEntity(request)).thenReturn(testApplication);
            when(courseApplicationService.createApplication(any(), eq(teacherId))).thenReturn(testApplication);
            when(courseApplicationMapper.toResponse(testApplication)).thenReturn(null);

            // When & Then
            mockMvc.perform(post("/api/applications")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Application created successfully"));
        }

        @Test
        @DisplayName("Should return 403 for non-teacher user")
        @WithMockUser(roles = "STUDENT")
        void shouldReturn403ForNonTeacher() throws Exception {
            // Given - données VALIDES mais utilisateur avec mauvais rôle
            CreateCourseApplicationRequest request = createValidApplicationRequest();

            // When & Then
            mockMvc.perform(post("/api/applications")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("Update Application Tests")
    class UpdateApplicationTests {

        @Test
        @DisplayName("Should update application successfully")
        @WithMockUser(roles = "TEACHER")
        void shouldUpdateApplicationSuccessfully() throws Exception {
            // Given
            UUID applicationId = testApplication.getId();
            UpdateCourseApplicationRequest request = createValidUpdateRequest();

            when(securityService.getCurrentUserId()).thenReturn(teacherId.toString());
            when(courseApplicationService.getApplicationById(applicationId))
                    .thenReturn(Optional.of(testApplication));
            when(courseApplicationMapper.updateEntity(any(), eq(request))).thenReturn(testApplication);
            when(courseApplicationService.updateApplication(eq(applicationId), any(), eq(teacherId)))
                    .thenReturn(testApplication);
            when(courseApplicationMapper.toResponse(testApplication)).thenReturn(null);

            // When & Then
            mockMvc.perform(put("/api/applications/{applicationId}", applicationId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Application updated successfully"));
        }
    }


    @Nested
    @DisplayName("Application Workflow Tests")
    class ApplicationWorkflowTests {

        @Test
        @DisplayName("Should accept application by teacher")
        @WithMockUser(roles = "TEACHER")
        void shouldAcceptApplicationByTeacher() throws Exception {
            // Given
            UUID applicationId = testApplication.getId();
            when(securityService.getCurrentUserId()).thenReturn(teacherId.toString());
            when(courseApplicationService.acceptByTeacher(applicationId, teacherId))
                    .thenReturn(testApplication);
            when(courseApplicationMapper.toResponse(testApplication)).thenReturn(null);

            // When & Then
            mockMvc.perform(post("/api/applications/{applicationId}/accept", applicationId)
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Application accepted successfully"));
        }

        @Test
        @DisplayName("Should reject application by teacher")
        @WithMockUser(roles = "TEACHER")
        void shouldRejectApplicationByTeacher() throws Exception {
            // Given
            UUID applicationId = testApplication.getId();
            RejectApplicationRequest request = RejectApplicationRequest.builder()
                    .reason("Schedule conflict")
                    .build();

            when(securityService.getCurrentUserId()).thenReturn(teacherId.toString());
            when(courseApplicationService.rejectByTeacher(applicationId, teacherId, request.getReason()))
                    .thenReturn(testApplication);
            when(courseApplicationMapper.toResponse(testApplication)).thenReturn(null);

            // When & Then
            mockMvc.perform(post("/api/applications/{applicationId}/reject", applicationId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Application rejected successfully"));
        }

        @Test
        @DisplayName("Should select application by student")
        @WithMockUser(roles = "STUDENT")
        void shouldSelectApplicationByStudent() throws Exception {
            // Given
            UUID applicationId = testApplication.getId();
            SelectApplicationRequest request = SelectApplicationRequest.builder()
                    .reason("Best qualified candidate")
                    .build();

            when(securityService.getCurrentUserId()).thenReturn(studentId.toString());
            when(courseApplicationService.selectByStudent(applicationId, studentId, request.getReason()))
                    .thenReturn(testApplication);
            when(courseApplicationMapper.toResponse(testApplication)).thenReturn(null);

            // When & Then
            mockMvc.perform(post("/api/applications/{applicationId}/select", applicationId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Application selected successfully"));
        }

        @Test
        @DisplayName("Should set favorite status")
        @WithMockUser(roles = "STUDENT")
        void shouldSetFavoriteStatus() throws Exception {
            // Given
            UUID applicationId = testApplication.getId();
            when(securityService.getCurrentUserId()).thenReturn(studentId.toString());

            // When & Then
            mockMvc.perform(post("/api/applications/{applicationId}/favorite", applicationId)
                            .with(csrf())
                            .param("favorite", "true"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Application marked as favorite"));

            verify(courseApplicationService).setFavoriteStatus(applicationId, studentId, true);
        }
    }

    @Nested
    @DisplayName("Search and Filter Tests")
    class SearchAndFilterTests {

        @Test
        @DisplayName("Should get teacher applications")
        @WithMockUser(roles = "TEACHER")
        void shouldGetTeacherApplications() throws Exception {
            // Given
            when(securityService.getCurrentUserId()).thenReturn(teacherId.toString());
            Page<CourseApplication> mockPage = new PageImpl<>(List.of(testApplication));
            when(courseApplicationService.getTeacherApplications(eq(teacherId), any(Pageable.class)))
                    .thenReturn(mockPage);
            when(courseApplicationMapper.toResponseList(any())).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/api/applications/my-applications")
                            .param("page", "0")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.total_elements").value(1));
        }

        @Test
        @DisplayName("Should get teacher applications by status")
        @WithMockUser(roles = "TEACHER")
        void shouldGetTeacherApplicationsByStatus() throws Exception {
            // Given
            when(securityService.getCurrentUserId()).thenReturn(teacherId.toString());
            Page<CourseApplication> mockPage = new PageImpl<>(List.of(testApplication));
            when(courseApplicationService.getTeacherApplicationsByStatus(eq(teacherId), eq(ApplicationStatus.TEACHER_ACCEPTED), any(Pageable.class)))
                    .thenReturn(mockPage);
            when(courseApplicationMapper.toResponseList(any())).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/api/applications/my-applications")
                            .param("status", "TEACHER_ACCEPTED")
                            .param("page", "0")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(courseApplicationService).getTeacherApplicationsByStatus(eq(teacherId), eq(ApplicationStatus.TEACHER_ACCEPTED), any(Pageable.class));
        }

        @Test
        @DisplayName("Should get pending selection for student")
        @WithMockUser(roles = "STUDENT")
        void shouldGetPendingSelectionForStudent() throws Exception {
            // Given
            when(securityService.getCurrentUserId()).thenReturn(studentId.toString());
            Page<CourseApplication> mockPage = new PageImpl<>(List.of(testApplication));
            when(courseApplicationService.getPendingSelectionForStudent(eq(studentId), any(Pageable.class)))
                    .thenReturn(mockPage);
            when(courseApplicationMapper.toResponseList(any())).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/api/applications/pending-selection"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @DisplayName("Should get favorite applications")
        @WithMockUser(roles = "STUDENT")
        void shouldGetFavoriteApplications() throws Exception {
            // Given
            when(securityService.getCurrentUserId()).thenReturn(studentId.toString());
            when(courseApplicationService.getFavoritesByStudent(studentId))
                    .thenReturn(List.of(testApplication));
            when(courseApplicationMapper.toResponseList(any())).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/api/applications/favorites"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("Statistics Tests")
    class StatisticsTests {

        @Test
        @DisplayName("Should get teacher application statistics")
        @WithMockUser(roles = "TEACHER")
        void shouldGetTeacherApplicationStatistics() throws Exception {
            // Given - Utilisez la structure exacte de votre record
            TeacherApplicationStats mockStats = new TeacherApplicationStats(
                    teacherId,
                    15L,                              // totalApplications
                    10L,                              // acceptedByTeacher
                    8L,                               // selectedByStudent
                    0.67,                             // acceptanceRate (67%)
                    0.53,                             // selectionRate (53%)
                    24.5,                             // averageResponseTime (heures)
                    BigDecimal.valueOf(28.50),        // averageProposedRate
                    BigDecimal.valueOf(4.3)           // averageScore
            );

            when(securityService.getCurrentUserId()).thenReturn(teacherId.toString());
            when(courseApplicationService.getTeacherStatistics(teacherId))
                    .thenReturn(mockStats); // Plus de null !

            // When & Then
            mockMvc.perform(get("/api/applications/my-stats"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @DisplayName("Should get best applications for offer")
        @WithMockUser
        void shouldGetBestApplicationsForOffer() throws Exception {
            // Given
            when(courseApplicationService.getBestApplicationsForOffer(offerId, 5))
                    .thenReturn(List.of(testApplication));
            when(courseApplicationMapper.toResponseList(any())).thenReturn(List.of());

            // Mock explicite pour ce test spécifique
            when(securityService.canAccessResource(any())).thenReturn(true);

            // When & Then
            mockMvc.perform(get("/api/applications/offer/{offerId}/best", offerId)
                            .param("limit", "5"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }
}
