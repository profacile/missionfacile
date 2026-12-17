package be.smc.education.profacile.courseservice.controller;

import be.smc.education.profacile.courseservice.core.dto.records.OfferStatistics;
import be.smc.education.profacile.courseservice.core.dto.request.application.SelectTeacherRequest;
import be.smc.education.profacile.courseservice.core.dto.request.offer.CancelOfferRequest;
import be.smc.education.profacile.courseservice.core.dto.request.offer.CourseOfferSearchRequest;
import be.smc.education.profacile.courseservice.core.dto.request.offer.CreateCourseOfferRequest;
import be.smc.education.profacile.courseservice.core.dto.request.offer.UpdateCourseOfferRequest;
import be.smc.education.profacile.courseservice.core.entity.CourseOffer;
import be.smc.education.profacile.courseservice.core.entity.Subject;
import be.smc.education.profacile.courseservice.core.entity.enums.CourseLevel;
import be.smc.education.profacile.courseservice.core.entity.enums.CourseOfferStatus;
import be.smc.education.profacile.courseservice.core.entity.enums.CourseType;
import be.smc.education.profacile.courseservice.core.entity.enums.LocationType;
import be.smc.education.profacile.courseservice.interceptor.CourseAccessInterceptor;
import be.smc.education.profacile.courseservice.rest.mapper.CourseApplicationMapper;
import be.smc.education.profacile.courseservice.rest.mapper.CourseOfferMapper;
import be.smc.education.profacile.courseservice.rest.mapper.CourseSessionMapper;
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
import java.util.List;
import java.util.Map;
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
@AutoConfigureMockMvc(addFilters = false) // Désactive tous les filtres de sécurité
@DisplayName("CourseController Tests")
class CourseControllerTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        public SecurityService securityService() {
            SecurityService mock = mock(SecurityService.class);
            // Configuration par défaut pour tous les tests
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
    private CourseOfferService courseOfferService;

    @MockitoBean
    private CourseApplicationService courseApplicationService;

    @MockitoBean
    private CourseSessionService courseSessionService;

    @MockitoBean
    private SecurityService securityService;

    @MockitoBean
    private CourseOfferMapper courseOfferMapper;

    @MockitoBean
    private CourseApplicationMapper courseApplicationMapper;

    @MockitoBean
    private CourseSessionMapper courseSessionMapper;

    @MockitoBean
    private CourseAccessInterceptor courseAccessInterceptor;

    private CourseOffer testOffer;
    private Subject testSubject;
    private UUID studentId;
    private UUID teacherId;

    @BeforeEach
    void setUp() {
        studentId = UUID.randomUUID();
        teacherId = UUID.randomUUID();

        testSubject = Subject.builder()
                .id(UUID.randomUUID())
                .name("Mathématiques")
                .code("MATH")
                .build();

        testOffer = CourseOffer.builder()
                .id(UUID.randomUUID())
                .title("Cours de Mathématiques")
                .description("Cours particulier de mathématiques")
                .subject(testSubject)
                .level(CourseLevel.LYCEE)
                .courseType(CourseType.INDIVIDUAL)
                .budgetMin(BigDecimal.valueOf(20))
                .budgetMax(BigDecimal.valueOf(30))
                .totalHours(10)
                .sessionDuration(90)
                .locationType(LocationType.STUDENT_HOME)
                .status(CourseOfferStatus.DRAFT)
                .createdBy(studentId)
                .viewCount(0)
                .applicationCount(0)
                .build();

        // Configuration globale des mocks pour tous les tests
        when(securityService.getCurrentUserId()).thenReturn(studentId.toString());
        when(securityService.canAccessResource(any())).thenReturn(true);

        try {
            when(courseAccessInterceptor.preHandle(any(), any(), any())).thenReturn(true);
        } catch (Exception e) {
            // Ignore
        }

        // Configuration du contexte de sécurité avec un utilisateur STUDENT par défaut
        setupSecurityContext("STUDENT");
    }

    private void setupSecurityContext(String role) {
        var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
        var authentication = new UsernamePasswordAuthenticationToken(
                studentId.toString(), "password", authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private CreateCourseOfferRequest createValidOfferRequest() {
        return CreateCourseOfferRequest.builder()
                .title("Cours de Mathématiques")
                .description("Cours particulier de mathématiques pour élèves de lycée")
                .subjectName("Mathématiques")
                .level(CourseLevel.LYCEE)
                .courseType(CourseType.INDIVIDUAL)
                .budgetMin(BigDecimal.valueOf(20))
                .budgetMax(BigDecimal.valueOf(30))
                .totalHours(10)
                .sessionDuration(90)
                .locationType(LocationType.STUDENT_HOME)
                .studentCity("Brussels")
                .build();
    }

    @Nested
    @DisplayName("Create Course Offer Tests")
    class CreateCourseOfferTests {

        @Test
        @DisplayName("Should create course offer successfully")
        void shouldCreateCourseOfferSuccessfully() throws Exception {
            // Given
            CreateCourseOfferRequest request = createValidOfferRequest();
            when(courseOfferMapper.toEntity(request)).thenReturn(testOffer);
            when(courseOfferService.createOffer(any(), eq(studentId))).thenReturn(testOffer);
            when(courseOfferMapper.toResponse(testOffer)).thenReturn(null);

            // When & Then
            mockMvc.perform(post("/api/courses")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Course offer created successfully"));

            verify(courseOfferService).createOffer(any(), eq(studentId));
        }

        @Test
        @DisplayName("Should return 400 for invalid request")
        void shouldReturn400ForInvalidRequest() throws Exception {
            // Given - requête invalide
            CreateCourseOfferRequest request = CreateCourseOfferRequest.builder()
                    .title("") // Invalid: empty title
                    .build();

            // When & Then
            mockMvc.perform(post("/api/courses")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("Get Course Offer Tests")
    class GetCourseOfferTests {

        @Test
        @DisplayName("Should get course offer by ID successfully")
        void shouldGetCourseOfferByIdSuccessfully() throws Exception {
            // Given
            UUID offerId = testOffer.getId();
            when(courseOfferService.getOfferById(offerId)).thenReturn(Optional.of(testOffer));
            when(courseOfferMapper.toResponse(testOffer)).thenReturn(null);

            // When & Then
            mockMvc.perform(get("/api/courses/{offerId}", offerId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(courseOfferService).incrementViewCount(eq(offerId), any());
        }

        @Test
        @DisplayName("Should return 404 for non-existent offer")
        void shouldReturn404ForNonExistentOffer() throws Exception {
            // Given
            UUID offerId = UUID.randomUUID();
            when(courseOfferService.getOfferById(offerId)).thenReturn(Optional.empty());

            // When & Then
            mockMvc.perform(get("/api/courses/{offerId}", offerId))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Update Course Offer Tests")
    class UpdateCourseOfferTests {

        @Test
        @DisplayName("Should update course offer successfully")
        void shouldUpdateCourseOfferSuccessfully() throws Exception {
            // Given
            UUID offerId = testOffer.getId();
            UpdateCourseOfferRequest request = UpdateCourseOfferRequest.builder()
                    .title("Updated Course Title")
                    .description("Updated description")
                    .budgetMax(BigDecimal.valueOf(35))
                    .build();

            when(courseOfferService.getOfferById(offerId)).thenReturn(Optional.of(testOffer));
            when(courseOfferMapper.updateEntity(any(), eq(request))).thenReturn(testOffer);
            when(courseOfferService.updateOffer(eq(offerId), any(), eq(studentId))).thenReturn(testOffer);
            when(courseOfferMapper.toResponse(testOffer)).thenReturn(null);

            // When & Then
            mockMvc.perform(put("/api/courses/{offerId}", offerId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Course offer updated successfully"));
        }

        @Test
        @DisplayName("Should return 500 when updating non-existent offer")
        void shouldReturn500WhenUpdatingNonExistentOffer() throws Exception {
            // Given
            UUID offerId = UUID.randomUUID();
            UpdateCourseOfferRequest request = UpdateCourseOfferRequest.builder()
                    .title("Updated Title")
                    .build();

            // Mock pour retourner Optional.empty() et provoquer RuntimeException dans le contrôleur
            when(courseOfferService.getOfferById(offerId)).thenReturn(Optional.empty());

            // When & Then
            mockMvc.perform(put("/api/courses/{offerId}", offerId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isInternalServerError()); // Le contrôleur lance RuntimeException -> 500
        }
    }

    @Nested
    @DisplayName("Delete Course Offer Tests")
    class DeleteCourseOfferTests {

        @Test
        @DisplayName("Should delete course offer successfully")
        void shouldDeleteCourseOfferSuccessfully() throws Exception {
            // Given
            UUID offerId = testOffer.getId();
            doNothing().when(courseOfferService).deleteOffer(offerId, studentId);

            // When & Then
            mockMvc.perform(delete("/api/courses/{offerId}", offerId)
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Course offer deleted successfully"));

            verify(courseOfferService).deleteOffer(offerId, studentId);
        }
    }

    @Nested
    @DisplayName("Course Offer Workflow Tests")
    class CourseOfferWorkflowTests {

        @Test
        @DisplayName("Should publish course offer successfully")
        void shouldPublishCourseOfferSuccessfully() throws Exception {
            // Given
            UUID offerId = testOffer.getId();
            when(courseOfferService.publishOffer(offerId, studentId)).thenReturn(testOffer);
            when(courseOfferMapper.toResponse(testOffer)).thenReturn(null);

            // When & Then
            mockMvc.perform(post("/api/courses/{offerId}/publish", offerId)
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Course offer published successfully"));

            verify(courseOfferService).publishOffer(offerId, studentId);
        }

        @Test
        @DisplayName("Should select teacher successfully")
        void shouldSelectTeacherSuccessfully() throws Exception {
            // Given
            UUID offerId = testOffer.getId();
            UUID applicationId = UUID.randomUUID();
            SelectTeacherRequest request = SelectTeacherRequest.builder()
                    .applicationId(applicationId)
                    .reason("Best qualified candidate")
                    .build();

            when(courseOfferService.selectTeacher(offerId, applicationId, studentId, request.getReason()))
                    .thenReturn(testOffer);
            when(courseOfferMapper.toResponse(testOffer)).thenReturn(null);

            // When & Then
            mockMvc.perform(post("/api/courses/{offerId}/select-teacher", offerId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Teacher selected successfully"));
        }

        @Test
        @DisplayName("Should cancel course offer successfully")
        void shouldCancelCourseOfferSuccessfully() throws Exception {
            // Given
            UUID offerId = testOffer.getId();
            CancelOfferRequest request = CancelOfferRequest.builder()
                    .reason("Changed my mind")
                    .build();

            when(courseOfferService.cancelOffer(offerId, studentId, request.getReason()))
                    .thenReturn(testOffer);
            when(courseOfferMapper.toResponse(testOffer)).thenReturn(null);

            // When & Then
            mockMvc.perform(post("/api/courses/{offerId}/cancel", offerId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Course offer cancelled successfully"));
        }
    }

    @Nested
    @DisplayName("Search and Filter Tests")
    class SearchAndFilterTests {

        @Test
        @DisplayName("Should search offers with filters")
        void shouldSearchOffersWithFilters() throws Exception {
            // Given
            CourseOfferSearchRequest searchRequest = CourseOfferSearchRequest.builder()
                    .subject("MATH")
                    .level(CourseLevel.LYCEE)
                    .city("Brussels")
                    .minBudget(BigDecimal.valueOf(20))
                    .maxBudget(BigDecimal.valueOf(50))
                    .build();

            Page<CourseOffer> mockPage = new PageImpl<>(List.of(testOffer));
            when(courseOfferService.searchActiveOffers(any(), any(Pageable.class))).thenReturn(mockPage);
            when(courseOfferMapper.toResponseList(any())).thenReturn(List.of());

            // When & Then
            mockMvc.perform(post("/api/courses/search")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(searchRequest))
                            .param("page", "0")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.total_elements").value(1));
        }

        @Test
        @DisplayName("Should search by keyword")
        void shouldSearchByKeyword() throws Exception {
            // Given
            String keyword = "mathématiques";
            Page<CourseOffer> mockPage = new PageImpl<>(List.of(testOffer));
            when(courseOfferService.searchByKeyword(eq(keyword), any(Pageable.class))).thenReturn(mockPage);
            when(courseOfferMapper.toResponseList(any())).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/api/courses/search")
                            .param("keyword", keyword)
                            .param("page", "0")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @DisplayName("Should get my offers for student")
        void shouldGetMyOffersForStudent() throws Exception {
            // Given
            Page<CourseOffer> mockPage = new PageImpl<>(List.of(testOffer));
            when(courseOfferService.getStudentOffers(eq(studentId), any(Pageable.class))).thenReturn(mockPage);
            when(courseOfferMapper.toResponseList(any())).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/api/courses/my-offers")
                            .param("page", "0")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.total_elements").value(1));
        }

        @Test
        @DisplayName("Should get urgent offers")
        void shouldGetUrgentOffers() throws Exception {
            // Given
            Page<CourseOffer> mockPage = new PageImpl<>(List.of(testOffer));
            when(courseOfferService.getUrgentOffers(any(Pageable.class))).thenReturn(mockPage);
            when(courseOfferMapper.toResponseList(any())).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/api/courses/urgent"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @DisplayName("Should get featured offers")
        void shouldGetFeaturedOffers() throws Exception {
            // Given
            Page<CourseOffer> mockPage = new PageImpl<>(List.of(testOffer));
            when(courseOfferService.getFeaturedOffers(any(Pageable.class))).thenReturn(mockPage);
            when(courseOfferMapper.toResponseList(any())).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/api/courses/featured"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("Teacher Recommendations Tests")
    class TeacherRecommendationsTests {

        @BeforeEach
        void setUpTeacher() {
            // Configuration spécifique pour les tests d'enseignant
            when(securityService.getCurrentUserId()).thenReturn(teacherId.toString());
            setupSecurityContext("TEACHER");
        }

        @Test
        @DisplayName("Should get recommended offers for teacher")
        void shouldGetRecommendedOffersForTeacher() throws Exception {
            // Given
            Page<CourseOffer> mockPage = new PageImpl<>(List.of(testOffer));
            when(courseOfferService.getRecommendedOffers(eq(teacherId), any(), any(), any(Pageable.class)))
                    .thenReturn(mockPage);
            when(courseOfferMapper.toResponseList(any())).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/api/courses/recommendations")
                            .param("subjects", "MATH", "PHYS")
                            .param("minBudget", "25")
                            .param("page", "0")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("Applications Tests")
    class ApplicationsTests {

        @Test
        @DisplayName("Should get offer applications")
        void shouldGetOfferApplications() throws Exception {
            // Given
            UUID offerId = testOffer.getId();
            Page mockPage = new PageImpl<>(List.of());
            when(courseApplicationService.getApplicationsForOffer(eq(offerId), any(Pageable.class)))
                    .thenReturn(mockPage);
            when(courseApplicationMapper.toResponseList(any())).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/api/courses/{offerId}/applications", offerId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("Sessions Tests")
    class SessionsTests {

        @Test
        @DisplayName("Should get offer sessions")
        void shouldGetOfferSessions() throws Exception {
            // Given
            UUID offerId = testOffer.getId();
            when(courseSessionService.getOfferSessions(offerId)).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/api/courses/{offerId}/sessions", offerId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("Statistics Tests")
    class StatisticsTests {

        @Test
        @DisplayName("Should get offer statistics")
        void shouldGetOfferStatistics() throws Exception {
            // Given
            Map<CourseOfferStatus, Long> statusDistribution = Map.of(
                    CourseOfferStatus.OPEN, 25L,
                    CourseOfferStatus.COMPLETED, 15L,
                    CourseOfferStatus.CANCELLED, 5L
            );

            OfferStatistics mockStats = OfferStatistics.builder()
                    .totalOffers(100L)
                    .activeOffers(25L)
                    .completedOffers(15L)
                    .averageBudget(35.5)
                    .completionRate(0.75)
                    .statusDistribution(statusDistribution)
                    .build();

            when(courseOfferService.getGlobalStatistics()).thenReturn(mockStats);

            // When & Then
            mockMvc.perform(get("/api/courses/stats"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @DisplayName("Should get statistics by subject")
        void shouldGetStatisticsBySubject() throws Exception {
            // Given
            when(courseOfferService.getStatisticsBySubject()).thenReturn(List.of());

            // When & Then
            mockMvc.perform(get("/api/courses/stats/by-subject"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }
}