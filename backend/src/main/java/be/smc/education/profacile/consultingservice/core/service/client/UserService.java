package be.smc.education.profacile.consultingservice.core.service.client;

import be.smc.education.profacile.consultingservice.core.dto.records.ConsultantRatingStats;

import java.util.*;

/**
 * Client interface for User Service communication.
 */
public interface UserService {

    boolean userExists(Long userId);

    Optional<UserResponse> getUserInfo(Long userId);

    Optional<ConsultantProfileResponse> getConsultantProfile(UUID consultantId);

    boolean isConsultantVerified(UUID consultantId);

    boolean consultantHasSkills(Long consultantId, Set<String> requiredSkills);

    Optional<CompanyResponse> getCompanyInfo(UUID companyId);

    boolean isCompanyVerified(UUID companyId);

    void updateConsultantRatingStats(UUID consultantId, ConsultantRatingStats stats);


    // DTOs as nested classes
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    class UserResponse {
        private Long id;
        private String email;
        private String role;
        private String status;
        private boolean emailVerified;
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    class ConsultantProfileResponse {
        private Long id;
        private Long userId;
        private boolean active;
        private String bio;
        private Set<String> skills;
        private Set<String> domains;
        private Integer yearsOfExperience;
        private boolean identityVerified;
        private boolean skillsVerified;
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    class CompanyResponse {
        private UUID id;
        private String name;
        private String vatNumber;
        private boolean verified;
        private String status;
    }
}

