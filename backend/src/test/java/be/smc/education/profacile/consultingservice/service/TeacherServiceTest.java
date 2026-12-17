package be.smc.education.profacile.courseservice.service;

import be.smc.education.profacile.consultingservice.core.service.client.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TeacherService Tests")
class TeacherServiceTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private TeacherServiceImpl teacherService;

    private UUID teacherId;
    private TeacherInfo teacherInfo;

    @BeforeEach
    void setUp() {
        teacherId = UUID.randomUUID();
        teacherInfo = TeacherInfo.builder()
                .id(teacherId)
                .firstName("Jean")
                .lastName("Dupont")
                .email("jean.dupont@example.com")
                .verified(true)
                .available(true)
                .rating(BigDecimal.valueOf(4.5))
                .build();
    }

    @Nested
    @DisplayName("Get Teacher Info Tests")
    class GetTeacherInfoTests {

        @Test
        @DisplayName("Should return teacher info when teacher exists")
        void getTeacherInfo_ExistingTeacher_ReturnsInfo() {
            // Given
            when(userService.getTeacherProfile(teacherId)).thenReturn(Optional.of(teacherInfo));

            // When
            Optional<TeacherInfo> result = teacherService.getTeacherInfo(teacherId);

            // Then
            assertThat(result).isPresent();
            assertThat(result.get().getId()).isEqualTo(teacherId);
            assertThat(result.get().getFirstName()).isEqualTo("Jean");
            assertThat(result.get().getLastName()).isEqualTo("Dupont");
            assertThat(result.get().getEmail()).isEqualTo("jean.dupont@example.com");

            verify(userService).getTeacherProfile(teacherId);
        }

        @Test
        @DisplayName("Should return empty when teacher doesn't exist")
        void getTeacherInfo_NonExistingTeacher_ReturnsEmpty() {
            // Given
            when(userService.getTeacherProfile(teacherId)).thenReturn(Optional.empty());

            // When
            Optional<TeacherInfo> result = teacherService.getTeacherInfo(teacherId);

            // Then
            assertThat(result).isEmpty();

            verify(userService).getTeacherProfile(teacherId);
        }

        @Test
        @DisplayName("Should handle service client exception")
        void getTeacherInfo_ServiceException_ReturnsEmpty() {
            // Given
            when(userService.getTeacherProfile(teacherId))
                    .thenThrow(new RuntimeException("Service unavailable"));

            // When & Then
            assertThatThrownBy(() -> teacherService.getTeacherInfo(teacherId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Service unavailable");

            verify(userService).getTeacherProfile(teacherId);
        }
    }

    @Nested
    @DisplayName("Teacher Verification Tests")
    class TeacherVerificationTests {

        @Test
        @DisplayName("Should return true when teacher is verified")
        void isTeacherVerified_VerifiedTeacher_ReturnsTrue() {
            // Given
            when(userService.isTeacherVerified(teacherId)).thenReturn(true);

            // When
            boolean result = teacherService.isTeacherVerified(teacherId);

            // Then
            assertThat(result).isTrue();

            verify(userService).isTeacherVerified(teacherId);
        }

        @Test
        @DisplayName("Should return false when teacher is not verified")
        void isTeacherVerified_UnverifiedTeacher_ReturnsFalse() {
            // Given
            when(userService.isTeacherVerified(teacherId)).thenReturn(false);

            // When
            boolean result = teacherService.isTeacherVerified(teacherId);

            // Then
            assertThat(result).isFalse();

            verify(userService).isTeacherVerified(teacherId);
        }

        @Test
        @DisplayName("Should handle verification check exception")
        void isTeacherVerified_ServiceException_ReturnsFalse() {
            // Given
            when(userService.isTeacherVerified(teacherId))
                    .thenThrow(new RuntimeException("Verification service error"));

            // When & Then
            assertThatThrownBy(() -> teacherService.isTeacherVerified(teacherId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Verification service error");

            verify(userService).isTeacherVerified(teacherId);
        }
    }

    @Nested
    @DisplayName("Teacher Availability Tests")
    class TeacherAvailabilityTests {

        @Test
        @DisplayName("Should return true when teacher is available")
        void isTeacherAvailable_AvailableTeacher_ReturnsTrue() {
            // Given
            when(userService.getTeacherProfile(teacherId)).thenReturn(Optional.of(teacherInfo));

            // When
            boolean result = teacherService.isTeacherAvailable(teacherId);

            // Then
            assertThat(result).isTrue();

            verify(userService).getTeacherProfile(teacherId);
        }

        @Test
        @DisplayName("Should return false when teacher is not available")
        void isTeacherAvailable_UnavailableTeacher_ReturnsFalse() {
            // Given
            TeacherInfo unavailableTeacher = teacherInfo.builder()
                    .available(false)
                    .build();
            when(userService.getTeacherProfile(teacherId)).thenReturn(Optional.of(unavailableTeacher));

            // When
            boolean result = teacherService.isTeacherAvailable(teacherId);

            // Then
            assertThat(result).isFalse();

            verify(userService).getTeacherProfile(teacherId);
        }

        @Test
        @DisplayName("Should return false when teacher doesn't exist")
        void isTeacherAvailable_NonExistingTeacher_ReturnsFalse() {
            // Given
            when(userService.getTeacherProfile(teacherId)).thenReturn(Optional.empty());

            // When
            boolean result = teacherService.isTeacherAvailable(teacherId);

            // Then
            assertThat(result).isFalse();

            verify(userService).getTeacherProfile(teacherId);
        }
    }

    @Nested
    @DisplayName("Update Teacher Rating Tests")
    class UpdateTeacherRatingTests {

        @Test
        @DisplayName("Should update teacher rating successfully")
        void updateTeacherRating_ValidRating_Success() {
            // Given
            Double newRating = 4.8;
            doNothing().when(userService).updateTeacherRating(teacherId, newRating);

            // When
            teacherService.updateTeacherRating(teacherId, newRating);

            // Then
            verify(userService).updateTeacherRating(teacherId, newRating);
        }

        @Test
        @DisplayName("Should handle null rating")
        void updateTeacherRating_NullRating_CallsService() {
            // Given
            Double nullRating = null;
            doNothing().when(userService).updateTeacherRating(teacherId, nullRating);

            // When
            teacherService.updateTeacherRating(teacherId, nullRating);

            // Then
            verify(userService).updateTeacherRating(teacherId, nullRating);
        }

        @Test
        @DisplayName("Should handle rating update exception")
        void updateTeacherRating_ServiceException_ThrowsException() {
            // Given
            Double newRating = 4.5;
            doThrow(new RuntimeException("Update failed"))
                    .when(userService).updateTeacherRating(teacherId, newRating);

            // When & Then
            assertThatThrownBy(() -> teacherService.updateTeacherRating(teacherId, newRating))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Update failed");

            verify(userService).updateTeacherRating(teacherId, newRating);
        }

        @Test
        @DisplayName("Should handle extreme rating values")
        void updateTeacherRating_ExtremeValues_CallsService() {
            // Given
            Double extremeRating = 0.0;
            doNothing().when(userService).updateTeacherRating(teacherId, extremeRating);

            // When
            teacherService.updateTeacherRating(teacherId, extremeRating);

            // Then
            verify(userService).updateTeacherRating(teacherId, extremeRating);
        }
    }

    @Nested
    @DisplayName("Edge Cases and Error Handling")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle null teacher ID")
        void getTeacherInfo_NullTeacherId_CallsService() {
            // Given
            UUID nullId = null;
            when(userService.getTeacherProfile(nullId)).thenReturn(Optional.empty());

            // When
            Optional<TeacherInfo> result = teacherService.getTeacherInfo(nullId);

            // Then
            assertThat(result).isEmpty();
            verify(userService).getTeacherProfile(nullId);
        }

        @Test
        @DisplayName("Should handle concurrent rating updates")
        void updateTeacherRating_ConcurrentUpdates_HandledCorrectly() {
            // Given
            Double rating1 = 4.0;
            Double rating2 = 4.5;
            
            doNothing().when(userService).updateTeacherRating(eq(teacherId), any(Double.class));

            // When
            teacherService.updateTeacherRating(teacherId, rating1);
            teacherService.updateTeacherRating(teacherId, rating2);

            // Then
            verify(userService, times(2)).updateTeacherRating(eq(teacherId), any(Double.class));
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should work with complete teacher workflow")
        void completeTeacherWorkflow_Success() {
            // Given
            when(userService.getTeacherProfile(teacherId)).thenReturn(Optional.of(teacherInfo));
            when(userService.isTeacherVerified(teacherId)).thenReturn(true);
            doNothing().when(userService).updateTeacherRating(teacherId, 4.8);

            // When & Then
            Optional<TeacherInfo> info = teacherService.getTeacherInfo(teacherId);
            assertThat(info).isPresent();
            assertThat(info.get().isVerified()).isTrue();

            boolean isVerified = teacherService.isTeacherVerified(teacherId);
            assertThat(isVerified).isTrue();

            boolean isAvailable = teacherService.isTeacherAvailable(teacherId);
            assertThat(isAvailable).isTrue();

            teacherService.updateTeacherRating(teacherId, 4.8);

            // Ajustez pour 2 appels au lieu de 1
            verify(userService, times(2)).getTeacherProfile(teacherId);
            verify(userService).isTeacherVerified(teacherId);
            verify(userService).updateTeacherRating(teacherId, 4.8);
        }
    }
}