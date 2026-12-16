package be.smc.education.profacile.courseservice.controller;

import be.smc.education.profacile.courseservice.config.RateLimitingConfig;
import be.smc.education.profacile.courseservice.core.dto.records.TeacherRatingStats;
import be.smc.education.profacile.courseservice.core.dto.request.rating.CreateCourseRatingRequest;
import be.smc.education.profacile.courseservice.core.dto.request.rating.UpdateCourseRatingRequest;
import be.smc.education.profacile.courseservice.core.entity.CourseOffer;
import be.smc.education.profacile.courseservice.core.entity.CourseRating;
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
import org.springframework.test.web.servlet.MvcResult;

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
@DisplayName("CourseRatingController Tests")
class CourseRatingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CourseRatingService courseRatingService;

    @MockitoBean
    private SecurityService securityService;

    @MockitoBean
    private RateLimitingConfig rateLimitingConfig;

    private CourseRating testRating;
    private UUID studentId;
    private UUID teacherId;
    private UUID offerId;

    @BeforeEach
    void setUp() {
        studentId = UUID.randomUUID();
        teacherId = UUID.randomUUID();
        offerId = UUID.randomUUID();

        testRating = CourseRating.builder()
                .id(UUID.randomUUID())
                .courseOffer(CourseOffer.builder().id(offerId).build())
                .teacherId(teacherId)
                .ratedBy(studentId)
                .overallRating(BigDecimal.valueOf(4.5))
                .teacherRating(BigDecimal.valueOf(4.0))
                .contentRating(BigDecimal.valueOf(4.5))
                .methodRating(BigDecimal.valueOf(4.0))
                .progressRating(BigDecimal.valueOf(5.0))
                .title("Excellent course")
                .detailedComment("Great teacher, very helpful")
                .positiveAspects("Clear explanations")
                .wouldRecommend(true)
                .isPublished(true)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("Create Rating Tests")
    class CreateRatingTests {

        @Test
        @DisplayName("Should create rating successfully")
        @WithMockUser(roles = "STUDENT")
        void shouldCreateRatingSuccessfully() throws Exception {
            // Given
            CreateCourseRatingRequest request = CreateCourseRatingRequest.builder()
                    .courseOfferId(offerId)
                    .teacherId(teacherId)  // Maintenant inclus
                    .overallRating(BigDecimal.valueOf(4.5))
                    .teacherRating(BigDecimal.valueOf(4.0))      // Obligatoire
                    .contentRating(BigDecimal.valueOf(4.5))      // Obligatoire
                    .methodRating(BigDecimal.valueOf(4.0))       // Obligatoire
                    .progressRating(BigDecimal.valueOf(5.0))     // Obligatoire
                    .title("Great course")
                    // Commentaire de minimum 50 caractères
                    .detailedComment("This is a very detailed and comprehensive comment about the course experience that meets the minimum length requirement of 50 characters")
                    .wouldRecommend(true)
                    .totalSessionsAttended(10)
                    .goalsAchieved(true)
                    .isAnonymous(false)
                    .build();

            when(securityService.getCurrentUserId()).thenReturn(studentId.toString());
            when(courseRatingService.canStudentRateOffer(studentId, offerId)).thenReturn(true);
            when(courseRatingService.createRating(any(), eq(studentId))).thenReturn(testRating);

            // When & Then
            mockMvc.perform(post("/api/ratings")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Évaluation créée avec succès"));

            verify(courseRatingService).canStudentRateOffer(studentId, offerId);
            verify(courseRatingService).createRating(any(), eq(studentId));
        }

        @Test
        @DisplayName("Should update rating successfully")
        @WithMockUser(roles = "STUDENT")
        void shouldUpdateRatingSuccessfully() throws Exception {
            // Given
            UUID ratingId = testRating.getId();
            UpdateCourseRatingRequest request = UpdateCourseRatingRequest.builder()
                    .overallRating(BigDecimal.valueOf(5.0))
                    // Commentaire suffisamment long
                    .detailedComment("This is an updated and much more detailed comment about my experience with this course that definitely meets the minimum character requirement")
                    .wouldRecommend(true)
                    .build();

            when(securityService.getCurrentUserId()).thenReturn(studentId.toString());
            when(courseRatingService.updateRating(eq(ratingId), any(), eq(studentId))).thenReturn(testRating);

            // When & Then
            mockMvc.perform(put("/api/ratings/{ratingId}", ratingId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Évaluation mise à jour"));
        }

        @Test
        @DisplayName("Should return 400 for invalid rating request")
        @WithMockUser(roles = "STUDENT")
        void shouldReturn400ForInvalidRatingRequest() throws Exception {
            // Given - requête intentionnellement invalide
            CreateCourseRatingRequest request = CreateCourseRatingRequest.builder()
                    .courseOfferId(offerId)
                    // teacherId manquant (obligatoire)
                    // notes obligatoires manquantes
                    // commentaire trop court
                    .detailedComment("Too short")
                    .overallRating(BigDecimal.valueOf(4.0))
                    .build();

            when(securityService.getCurrentUserId()).thenReturn(studentId.toString());

            // When & Then
            mockMvc.perform(post("/api/ratings")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error_code").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.error_details").exists());
        }

        @Test
        @DisplayName("Should return 403 for non-student user")
        @WithMockUser(roles = "TEACHER")
        void shouldReturn403ForNonStudent() throws Exception {
            // Given - données VALIDES mais utilisateur avec mauvais rôle
            CreateCourseRatingRequest request = CreateCourseRatingRequest.builder()
                    .courseOfferId(offerId)
                    .teacherId(teacherId)  // Inclus maintenant
                    .overallRating(BigDecimal.valueOf(4.0))
                    .teacherRating(BigDecimal.valueOf(4.0))      // Obligatoire
                    .contentRating(BigDecimal.valueOf(4.5))      // Obligatoire
                    .methodRating(BigDecimal.valueOf(4.0))       // Obligatoire
                    .progressRating(BigDecimal.valueOf(5.0))     // Obligatoire
                    // Commentaire suffisamment long
                    .detailedComment("This is a detailed comment that is definitely longer than 50 characters and should pass validation requirements")
                    .wouldRecommend(true)
                    .isAnonymous(false)
                    .build();

            // When & Then
            mockMvc.perform(post("/api/ratings")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden()); // Maintenant cela devrait fonctionner
        }
    }

    @Test
    @DisplayName("Should provide detailed validation errors")
    @WithMockUser(roles = "STUDENT")
    void shouldProvideDetailedValidationErrors() throws Exception {
        // Given - objet complètement vide pour déclencher toutes les validations
        CreateCourseRatingRequest request = new CreateCourseRatingRequest();

        when(securityService.getCurrentUserId()).thenReturn(studentId.toString());

        // When & Then
        MvcResult result = mockMvc.perform(post("/api/ratings")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error_code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.error_details").exists())
                .andReturn();

        // Vérifier le contenu de la réponse
        String content = result.getResponse().getContentAsString();
        System.out.println("Validation response: " + content);
    }

    @Nested
    @DisplayName("Get Rating Tests")
    class GetRatingTests {

        @Test
        @DisplayName("Should get rating by ID successfully")
        @WithMockUser
        void shouldGetRatingByIdSuccessfully() throws Exception {
            // Given
            UUID ratingId = testRating.getId();
            when(courseRatingService.getRatingById(ratingId)).thenReturn(Optional.of(testRating));

            // When & Then
            mockMvc.perform(get("/api/ratings/{ratingId}", ratingId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @DisplayName("Should return 404 for non-existent rating")
        @WithMockUser
        void shouldReturn404ForNonExistentRating() throws Exception {
            // Given
            UUID ratingId = UUID.randomUUID();
            when(courseRatingService.getRatingById(ratingId)).thenReturn(Optional.empty());

            // When & Then
            mockMvc.perform(get("/api/ratings/{ratingId}", ratingId))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Update Rating Tests")
    class UpdateRatingTests {

        @Test
        @DisplayName("Should update rating successfully")
        @WithMockUser(roles = "STUDENT")
        void shouldUpdateRatingSuccessfully() throws Exception {
            // Given
            UUID ratingId = testRating.getId();
            UpdateCourseRatingRequest request = UpdateCourseRatingRequest.builder()
                    .overallRating(BigDecimal.valueOf(5.0))
                    // Commentaire suffisamment long (minimum 50 caractères)
                    .detailedComment("This is a much longer updated comment that definitely meets the minimum character requirement of 50 characters")
                    .wouldRecommend(true)
                    .build();

            when(securityService.getCurrentUserId()).thenReturn(studentId.toString());
            when(courseRatingService.updateRating(eq(ratingId), any(), eq(studentId))).thenReturn(testRating);

            // When & Then
            mockMvc.perform(put("/api/ratings/{ratingId}", ratingId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Évaluation mise à jour"));
        }

        @Test
        @DisplayName("Should return 403 for unauthorized update")
        @WithMockUser(roles = "TEACHER")
        void shouldReturn403ForUnauthorizedUpdate() throws Exception {
            // Given
            UUID ratingId = testRating.getId();
            UpdateCourseRatingRequest request = UpdateCourseRatingRequest.builder()
                    .overallRating(BigDecimal.valueOf(5.0))
                    .build();

            // When & Then
            mockMvc.perform(put("/api/ratings/{ratingId}", ratingId)
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("Delete Rating Tests")
    class DeleteRatingTests {

        @Test
        @DisplayName("Should delete rating successfully")
        @WithMockUser(roles = "STUDENT")
        void shouldDeleteRatingSuccessfully() throws Exception {
            // Given
            UUID ratingId = testRating.getId();
            when(securityService.getCurrentUserId()).thenReturn(studentId.toString());

            // When & Then
            mockMvc.perform(delete("/api/ratings/{ratingId}", ratingId)
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Évaluation supprimée"));

            verify(courseRatingService).deleteRating(ratingId, studentId);
        }
    }

    @Nested
    @DisplayName("Get Ratings Tests")
    class GetRatingsTests {

        @Test
        @DisplayName("Should get ratings for offer")
        @WithMockUser
        void shouldGetRatingsForOffer() throws Exception {
            // Given
            Page<CourseRating> mockPage = new PageImpl<>(List.of(testRating));
            when(courseRatingService.getPublishedRatingsForOffer(eq(offerId), any(Pageable.class)))
                    .thenReturn(mockPage);

            // When & Then
            mockMvc.perform(get("/api/ratings/offer/{offerId}", offerId)
                            .param("page", "0")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.total_elements").value(1))  // Changé
                    .andExpect(jsonPath("$.data.total_pages").value(1));    // Et ici aussi
        }

        @Test
        @DisplayName("Should get ratings for teacher")
        @WithMockUser
        void shouldGetRatingsForTeacher() throws Exception {
            // Given
            Page<CourseRating> mockPage = new PageImpl<>(List.of(testRating));
            when(courseRatingService.getPublishedRatingsForTeacher(eq(teacherId), any(Pageable.class)))
                    .thenReturn(mockPage);

            // When & Then
            mockMvc.perform(get("/api/ratings/teacher/{teacherId}", teacherId)
                            .param("page", "0")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.total_elements").value(1));  // Changé
        }

        @Test
        @DisplayName("Should get my ratings for student")
        @WithMockUser(roles = "STUDENT")
        void shouldGetMyRatingsForStudent() throws Exception {
            // Given
            when(securityService.getCurrentUserId()).thenReturn(studentId.toString());
            Page<CourseRating> mockPage = new PageImpl<>(List.of(testRating));
            when(courseRatingService.getRatingsByStudent(eq(studentId), any(Pageable.class)))
                    .thenReturn(mockPage);

            // When & Then
            mockMvc.perform(get("/api/ratings/my-ratings")
                            .param("page", "0")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @DisplayName("Should get top ratings")
        @WithMockUser
        void shouldGetTopRatings() throws Exception {
            // Given
            Page<CourseRating> mockPage = new PageImpl<>(List.of(testRating));
            when(courseRatingService.getTopRatings(any(Pageable.class))).thenReturn(mockPage);

            // When & Then
            mockMvc.perform(get("/api/ratings/top")
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Nested
    @DisplayName("Interaction Tests")
    class InteractionTests {

        @Test
        @DisplayName("Should vote helpful successfully")
        @WithMockUser
        void shouldVoteHelpfulSuccessfully() throws Exception {
            // Given
            UUID ratingId = testRating.getId();
            when(securityService.getCurrentUserId()).thenReturn(studentId.toString());

            // When & Then
            mockMvc.perform(post("/api/ratings/{ratingId}/vote-helpful", ratingId)
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Vote enregistré"));

            verify(courseRatingService).voteHelpful(ratingId, studentId);
        }

        @Test
        @DisplayName("Should add teacher response successfully")
        @WithMockUser(roles = "TEACHER")
        void shouldAddTeacherResponseSuccessfully() throws Exception {
            // Given
            UUID ratingId = testRating.getId();
            String response = "Thank you for your feedback";
            when(securityService.getCurrentUserId()).thenReturn(teacherId.toString());
            when(courseRatingService.addTeacherResponse(ratingId, response, teacherId))
                    .thenReturn(testRating);

            // When & Then
            mockMvc.perform(post("/api/ratings/{ratingId}/teacher-response", ratingId)
                            .with(csrf())
                            .param("response", response))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Réponse ajoutée"));
        }

        @Test
        @DisplayName("Should return 403 for non-teacher adding response")
        @WithMockUser(roles = "STUDENT")
        void shouldReturn403ForNonTeacherAddingResponse() throws Exception {
            // Given
            UUID ratingId = testRating.getId();

            // When & Then
            mockMvc.perform(post("/api/ratings/{ratingId}/teacher-response", ratingId)
                            .with(csrf())
                            .param("response", "Test response"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("Statistics Tests")
    class StatisticsTests {

        @Test
        @DisplayName("Should get teacher average rating")
        @WithMockUser
        void shouldGetTeacherAverageRating() throws Exception {
            // Given
            when(courseRatingService.getAverageRatingByTeacher(teacherId))
                    .thenReturn(Optional.of(4.5));

            // When & Then
            mockMvc.perform(get("/api/ratings/teacher/{teacherId}/average-rating", teacherId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").value(4.5))
                    .andExpect(jsonPath("$.message").value("Note moyenne récupérée"));
        }

        @Test
        @DisplayName("Should return 0.0 when no ratings found")
        @WithMockUser
        void shouldReturn0WhenNoRatingsFound() throws Exception {
            // Given
            when(courseRatingService.getAverageRatingByTeacher(teacherId))
                    .thenReturn(Optional.empty());

            // When & Then
            mockMvc.perform(get("/api/ratings/teacher/{teacherId}/average-rating", teacherId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").value(0.0))
                    .andExpect(jsonPath("$.message").value("Aucune évaluation trouvée"));
        }

        @Test
        @DisplayName("Should get teacher rating statistics")
        @WithMockUser
        void shouldGetTeacherRatingStatistics() throws Exception {
            // Given
            TeacherRatingStats mockStats = new TeacherRatingStats(
                    10L,        // totalRatings
                    4.5,        // averageOverallRating
                    4.3,        // averageTeacherRating
                    4.6,        // averageContentRating
                    4.4,        // averageMethodRating
                    4.7         // averageProgressRating
            );
            when(courseRatingService.getTeacherRatingStatistics(teacherId))
                    .thenReturn(mockStats);

            // When & Then
            mockMvc.perform(get("/api/ratings/teacher/{teacherId}/stats", teacherId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Statistiques récupérées"));
        }
    }
}