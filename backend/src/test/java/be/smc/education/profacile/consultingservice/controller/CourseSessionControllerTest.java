package be.smc.education.profacile.courseservice.controller;

import be.smc.education.profacile.courseservice.core.dto.request.attendance.CreateSessionAttendanceRequest;
import be.smc.education.profacile.courseservice.core.dto.request.session.CreateCourseSessionRequest;
import be.smc.education.profacile.courseservice.core.dto.request.session.RescheduleSessionRequest;
import be.smc.education.profacile.courseservice.core.dto.request.session.SessionCompletionRequest;
import be.smc.education.profacile.courseservice.core.dto.request.session.UpdateCourseSessionRequest;
import be.smc.education.profacile.courseservice.core.dto.response.attendance.SessionAttendanceResponse;
import be.smc.education.profacile.courseservice.core.entity.CourseOffer;
import be.smc.education.profacile.courseservice.core.entity.CourseSession;
import be.smc.education.profacile.courseservice.core.entity.enums.LocationType;
import be.smc.education.profacile.courseservice.core.entity.enums.SessionStatus;
import be.smc.education.profacile.courseservice.interceptor.CourseAccessInterceptor;
import be.smc.education.profacile.courseservice.rest.mapper.CourseSessionMapper;
import be.smc.education.profacile.courseservice.rest.mapper.SessionAttendanceMapper;
import be.smc.education.profacile.courseservice.security.SecurityService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.MOCK,
        properties = {
                "spring.security.method.enabled=false",
                "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration"
        }
)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("CourseSessionController Tests")
class CourseSessionControllerTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        public SecurityService securityService() {
            SecurityService mock = mock(SecurityService.class);
            lenient().when(mock.getCurrentUserId()).thenReturn(UUID.randomUUID().toString());
            lenient().when(mock.canAccessResource(any())).thenReturn(true);
            return mock;
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CourseSessionService courseSessionService;

    @MockitoBean
    private SecurityService securityService;

    @MockitoBean
    private CourseSessionMapper courseSessionMapper;

    @MockitoBean
    private SessionAttendanceMapper sessionAttendanceMapper;

    @MockitoBean
    private CourseAccessInterceptor courseAccessInterceptor;

    private CourseSession testSession;
    private UUID teacherId;
    private UUID studentId;
    private UUID offerId;

    @BeforeEach
    void setUp() throws Exception {
        teacherId = UUID.randomUUID();
        studentId = UUID.randomUUID();
        offerId = UUID.randomUUID();

        testSession = CourseSession.builder()
                .id(UUID.randomUUID())
                .courseOffer(CourseOffer.builder().id(offerId).build())
                .teacherId(teacherId)
                .studentId(studentId)
                .sessionNumber(1)
                .scheduledStartTime(LocalDateTime.now().plusDays(1))
                .scheduledEndTime(LocalDateTime.now().plusDays(1).plusMinutes(90))
                .plannedDurationMinutes(90)
                .status(SessionStatus.SCHEDULED)
                .locationType(LocationType.ONLINE)
                .lessonTitle("Test Session")
                .lessonObjectives("Learn basics")
                .createdBy(teacherId)
                .build();

        // Configuration globale des mocks
        when(securityService.getCurrentUserId()).thenReturn(teacherId.toString());
        when(securityService.canAccessResource(any())).thenReturn(true);

        // Configuration de l'intercepteur pour laisser passer toutes les requêtes
        when(courseAccessInterceptor.preHandle(any(), any(), any())).thenReturn(true);

        // Configuration par défaut avec rôle TEACHER
        setupSecurityContext("TEACHER");
    }

    private void setupSecurityContext(String role) {
        var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
        var authentication = new UsernamePasswordAuthenticationToken(
                teacherId.toString(), "password", authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @Nested
    @DisplayName("Create Session Tests")
    class CreateSessionTests {

        @Test
        @DisplayName("Should create session successfully")
        void shouldCreateSessionSuccessfully() throws Exception {
            // Given
            CreateCourseSessionRequest request = CreateCourseSessionRequest.builder()
                    .courseOfferId(offerId)
                    .teacherId(teacherId)
                    .studentId(studentId)
                    .sessionNumber(1)
                    .plannedDurationMinutes(90)
                    .locationType(LocationType.ONLINE)
                    .lessonTitle("Test Session")
                    .lessonObjectives("Learn basic concepts")
                    .build();

            when(courseSessionMapper.toEntity(request)).thenReturn(testSession);
            when(courseSessionService.createSession(any(), eq(teacherId))).thenReturn(testSession);
            when(courseSessionMapper.toResponse(testSession)).thenReturn(null);

            // When & Then
            mockMvc.perform(post("/api/sessions")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Session created successfully"));

            verify(courseSessionService).createSession(any(), eq(teacherId));
        }

        @Test
        @DisplayName("Should return 400 for invalid request")
        void shouldReturn400ForInvalidRequest() throws Exception {
            // Given
            CreateCourseSessionRequest request = CreateCourseSessionRequest.builder()
                    // Missing required fields
                    .build();

            // When & Then
            mockMvc.perform(post("/api/sessions")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("Get Session Tests")
    class GetSessionTests {

        @Test
        @DisplayName("Should get session by ID successfully")
        void shouldGetSessionByIdSuccessfully() throws Exception {
            // Given
            UUID sessionId = testSession.getId();
            when(courseSessionService.getSessionById(sessionId)).thenReturn(Optional.of(testSession));
            when(courseSessionMapper.toResponse(testSession)).thenReturn(null);

            // When & Then
            mockMvc.perform(get("/api/sessions/{sessionId}", sessionId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @DisplayName("Should return 404 for non-existent session")
        void shouldReturn404ForNonExistentSession() throws Exception {
            // Given
            UUID sessionId = UUID.randomUUID();
            when(courseSessionService.getSessionById(sessionId)).thenReturn(Optional.empty());

            // When & Then
            mockMvc.perform(get("/api/sessions/{sessionId}", sessionId))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Update Session Tests")
    class UpdateSessionTests {

        @Test
        @DisplayName("Should update session successfully")
        void shouldUpdateSessionSuccessfully() throws Exception {
            // Given
            UUID sessionId = testSession.getId();
            UpdateCourseSessionRequest request = UpdateCourseSessionRequest.builder()
                    .lessonTitle("Updated Session")
                    .lessonObjectives("Updated objectives")
                    .build();

            when(courseSessionService.getSessionById(sessionId)).thenReturn(Optional.of(testSession));
            when(courseSessionMapper.updateEntity(any(), eq(request))).thenReturn(testSession);
            when(courseSessionService.updateSession(eq(sessionId), any(), eq(teacherId))).thenReturn(testSession);
            when(courseSessionMapper.toResponse(testSession)).thenReturn(null);

            // When & Then
            mockMvc.perform(put("/api/sessions/{sessionId}", sessionId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Session updated successfully"));
        }
    }

    @Nested
    @DisplayName("Session Scheduling Tests")
    class SessionSchedulingTests {

        @Test
        @DisplayName("Should schedule session successfully")
        void shouldScheduleSessionSuccessfully() throws Exception {
            // Given
            UUID sessionId = testSession.getId();
            LocalDateTime startTime = LocalDateTime.now().plusDays(1);
            LocalDateTime endTime = startTime.plusMinutes(90);

            when(courseSessionService.scheduleSession(sessionId, startTime, endTime, teacherId))
                    .thenReturn(testSession);
            when(courseSessionMapper.toResponse(testSession)).thenReturn(null);

            // When & Then
            mockMvc.perform(post("/api/sessions/{sessionId}/schedule", sessionId)
                            .with(csrf())
                            .param("startTime", startTime.toString())
                            .param("endTime", endTime.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Session scheduled successfully"));
        }

        @Test
        @DisplayName("Should confirm session successfully")
        void shouldConfirmSessionSuccessfully() throws Exception {
            // Given
            UUID sessionId = testSession.getId();
            when(courseSessionService.confirmSession(sessionId, teacherId)).thenReturn(testSession);
            when(courseSessionMapper.toResponse(testSession)).thenReturn(null);

            // When & Then
            mockMvc.perform(post("/api/sessions/{sessionId}/confirm", sessionId)
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Session confirmed successfully"));
        }

        @Test
        @DisplayName("Should reschedule session successfully")
        void shouldRescheduleSessionSuccessfully() throws Exception {
            // Given
            UUID sessionId = testSession.getId();
            LocalDateTime newStartTime = LocalDateTime.now().plusDays(2);
            LocalDateTime newEndTime = newStartTime.plusMinutes(90);
            RescheduleSessionRequest request = RescheduleSessionRequest.builder()
                    .newStartTime(newStartTime)
                    .newEndTime(newEndTime)
                    .reason("Schedule conflict")
                    .build();

            when(courseSessionService.rescheduleSession(sessionId, newStartTime, newEndTime, request.getReason(), teacherId))
                    .thenReturn(testSession);
            when(courseSessionMapper.toResponse(testSession)).thenReturn(null);

            // When & Then
            mockMvc.perform(post("/api/sessions/{sessionId}/reschedule", sessionId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Session rescheduled successfully"));
        }
    }

    @Nested
    @DisplayName("Session Execution Tests")
    class SessionExecutionTests {

        @Test
        @DisplayName("Should start session successfully")
        void shouldStartSessionSuccessfully() throws Exception {
            // Given
            UUID sessionId = testSession.getId();
            when(courseSessionService.startSession(sessionId, teacherId)).thenReturn(testSession);
            when(courseSessionMapper.toResponse(testSession)).thenReturn(null);

            // When & Then
            mockMvc.perform(post("/api/sessions/{sessionId}/start", sessionId)
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Session started successfully"));
        }

        @Test
        @DisplayName("Should complete session successfully")
        void shouldCompleteSessionSuccessfully() throws Exception {
            // Given
            UUID sessionId = testSession.getId();
            SessionCompletionRequest request = SessionCompletionRequest.builder()
                    .coveredTopics(List.of("Topic 1", "Topic 2"))
                    .homeworkAssigned("Read chapter 3")
                    .nextSessionPreparation("Review previous lesson")
                    .studentPresent(true)
                    .studentParticipationScore(BigDecimal.valueOf(4.5))
                    .studentUnderstandingLevel(BigDecimal.valueOf(4.0))
                    .progressMade("GOOD")
                    .difficultyAreas("Math equations")
                    .strengthsObserved("Good problem solving")
                    .teacherNotes("Student progressing well")
                    .sessionSummary("Successful session")
                    .build();

            when(courseSessionService.updateSession(eq(sessionId), any(), eq(teacherId))).thenReturn(testSession);
            when(courseSessionService.completeSession(eq(sessionId), eq(teacherId), any())).thenReturn(testSession);
            when(courseSessionMapper.toResponse(testSession)).thenReturn(null);

            // When & Then
            mockMvc.perform(post("/api/sessions/{sessionId}/complete", sessionId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Session completed successfully"));
        }

        @Test
        @DisplayName("Should cancel session successfully")
        void shouldCancelSessionSuccessfully() throws Exception {
            // Given
            UUID sessionId = testSession.getId();
            String reason = "Student illness";

            when(courseSessionService.cancelSession(sessionId, teacherId, reason)).thenReturn(testSession);
            when(courseSessionMapper.toResponse(testSession)).thenReturn(null);

            // When & Then
            mockMvc.perform(post("/api/sessions/{sessionId}/cancel", sessionId)
                            .with(csrf())
                            .param("reason", reason))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Session cancelled successfully"));
        }
    }

    @Nested
    @DisplayName("Attendance Tests")
    class AttendanceTests {

        @Test
        @DisplayName("Should record attendance successfully")
        void shouldRecordAttendanceSuccessfully() throws Exception {
            // Given
            UUID sessionId = testSession.getId();
            CreateSessionAttendanceRequest request = CreateSessionAttendanceRequest.builder()
                    .sessionId(sessionId)
                    .participantId(studentId)
                    .participantType("STUDENT")
                    .isPresent(true)
                    .arrivalTime(LocalDateTime.now())
                    .build();

            SessionAttendanceResponse mockResponse = mock(SessionAttendanceResponse.class);


            when(courseSessionService.getSessionById(sessionId)).thenReturn(Optional.of(testSession));
            when(sessionAttendanceMapper.toEntity(request)).thenReturn(null);
            when(courseSessionService.recordAttendance(eq(sessionId), any(), eq(teacherId))).thenReturn(testSession);
            when(sessionAttendanceMapper.toResponse(any())).thenReturn(mockResponse);
            // When & Then
            mockMvc.perform(post("/api/sessions/{sessionId}/attendance", sessionId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Attendance recorded successfully"));
        }

        @Test
        @DisplayName("Should return 400 for mismatched session ID")
        void shouldReturn400ForMismatchedSessionId() throws Exception {
            // Given
            UUID sessionId = testSession.getId();
            UUID differentSessionId = UUID.randomUUID();
            CreateSessionAttendanceRequest request = CreateSessionAttendanceRequest.builder()
                    .sessionId(differentSessionId) // Different from path
                    .participantId(studentId) // Ajout du participantId obligatoire
                    .participantType("STUDENT")
                    .isPresent(true)
                    .build();

            // When & Then
            mockMvc.perform(post("/api/sessions/{sessionId}/attendance", sessionId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Session ID in path and request body do not match"));
        }
    }

    @Nested
    @DisplayName("Session Listing Tests")
    class SessionListingTests {

        @Test
        @DisplayName("Should get teacher sessions")
        void shouldGetTeacherSessions() throws Exception {
            // Given
            setupSecurityContext("TEACHER");
            Page<CourseSession> mockPage = new PageImpl<>(List.of(testSession));
            when(courseSessionService.getTeacherSessions(eq(teacherId), any(Pageable.class))).thenReturn(mockPage);
            when(courseSessionMapper.toResponseList(any())).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/api/sessions/my-sessions")
                            .param("page", "0")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.total_elements").value(1));
        }

        @Test
        @DisplayName("Should get student sessions")
        void shouldGetStudentSessions() throws Exception {
            // Given
            setupSecurityContext("STUDENT");
            when(securityService.getCurrentUserId()).thenReturn(studentId.toString());
            Page<CourseSession> mockPage = new PageImpl<>(List.of(testSession));
            when(courseSessionService.getStudentSessions(eq(studentId), any(Pageable.class))).thenReturn(mockPage);
            when(courseSessionMapper.toResponseList(any())).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/api/sessions/student/my-sessions")
                            .param("page", "0")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.total_elements").value(1));
        }

        @Test
        @DisplayName("Should get upcoming sessions")
        void shouldGetUpcomingSessions() throws Exception {
            // Given
            when(courseSessionService.getUpcomingSessions(teacherId, 5)).thenReturn(List.of(testSession));
            when(courseSessionMapper.toResponseList(any())).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/api/sessions/upcoming")
                            .param("limit", "5"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("Session Management Edge Cases")
    class SessionManagementEdgeCasesTests {

        @Test
        @DisplayName("Should handle session not found on update")
        void shouldHandleSessionNotFoundOnUpdate() throws Exception {
            // Given
            UUID sessionId = UUID.randomUUID();
            UpdateCourseSessionRequest request = UpdateCourseSessionRequest.builder()
                    .lessonTitle("Updated")
                    .build();

            when(courseSessionService.getSessionById(sessionId)).thenReturn(Optional.empty());

            // When & Then
            mockMvc.perform(put("/api/sessions/{sessionId}", sessionId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isInternalServerError()); // Exception thrown
        }

        @Test
        @DisplayName("Should handle schedule conflicts")
        void shouldHandleScheduleConflicts() throws Exception {
            // Given
            UUID sessionId = testSession.getId();
            LocalDateTime startTime = LocalDateTime.now().plusDays(1);
            LocalDateTime endTime = startTime.plusMinutes(90);

            when(courseSessionService.scheduleSession(sessionId, startTime, endTime, teacherId))
                    .thenThrow(new RuntimeException("Schedule conflict"));

            // When & Then
            mockMvc.perform(post("/api/sessions/{sessionId}/schedule", sessionId)
                            .with(csrf())
                            .param("startTime", startTime.toString())
                            .param("endTime", endTime.toString()))
                    .andExpect(status().isInternalServerError());
        }

        @Test
        @DisplayName("Should validate completion request data")
        void shouldValidateCompletionRequestData() throws Exception {
            // Given
            UUID sessionId = testSession.getId();
            SessionCompletionRequest request = SessionCompletionRequest.builder()
                    // Missing required fields or invalid data
                    .studentParticipationScore(BigDecimal.valueOf(11.0)) // Invalid: > 10
                    .build();

            // When & Then
            mockMvc.perform(post("/api/sessions/{sessionId}/complete", sessionId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("Authorization Tests")
    class AuthorizationTests {

        @Test
        @DisplayName("Should allow access with security disabled")
        void shouldAllowAccessWithSecurityDisabled() throws Exception {
            // Given - Configuration avec intercepteur mocké
            CreateCourseSessionRequest request = CreateCourseSessionRequest.builder()
                    .courseOfferId(offerId)
                    .teacherId(teacherId)
                    .studentId(studentId)
                    .sessionNumber(1)
                    .plannedDurationMinutes(90)
                    .locationType(LocationType.ONLINE)
                    .lessonTitle("Test Session")
                    .lessonObjectives("Learn concepts")
                    .build();

            when(courseSessionMapper.toEntity(request)).thenReturn(testSession);
            when(courseSessionService.createSession(any(), any())).thenReturn(testSession);
            when(courseSessionMapper.toResponse(testSession)).thenReturn(null);

            // When & Then - Devrait réussir car l'intercepteur est mocké
            mockMvc.perform(post("/api/sessions")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }

        @Test
        @DisplayName("Should handle access control for specific sessions")
        void shouldHandleAccessControlForSpecificSessions() throws Exception {
            // Given
            UUID sessionId = testSession.getId();
            when(courseSessionService.getSessionById(sessionId)).thenReturn(Optional.of(testSession));
            when(courseSessionMapper.toResponse(testSession)).thenReturn(null);

            // When & Then
            mockMvc.perform(get("/api/sessions/{sessionId}", sessionId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }
}