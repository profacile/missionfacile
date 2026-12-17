package be.smc.education.profacile.consultingservice.core.service.client.impl;

import be.smc.education.profacile.consultingservice.core.dto.records.ConsultantRatingStats;
import be.smc.education.profacile.consultingservice.core.service.client.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final RestTemplate restTemplate;

    @Value("${app.integration.user-service.url:http://localhost:8081/user-service}")
    private String userServiceUrl;

    @Override
    public boolean userExists(Long userId) {
        try {
            String url = userServiceUrl + "/api/users/" + userId;
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.error("Failed to check if user exists: {}", userId, e);
            return false;
        }
    }

    @Override
    public Optional<UserResponse> getUserInfo(Long userId) {
        try {
            String url = userServiceUrl + "/api/users/" + userId;
            UserResponse user = restTemplate.getForObject(url, UserResponse.class);
            return Optional.ofNullable(user);
        } catch (Exception e) {
            log.error("Failed to get user info for: {}", userId, e);
            return Optional.empty();
        }
    }

    @Override
    public Optional<ConsultantProfileResponse> getConsultantProfile(UUID consultantId) {
        try {
            String url = userServiceUrl + "/api/profiles/consultant/" + consultantId;
            ConsultantProfileResponse profile = restTemplate.getForObject(url, ConsultantProfileResponse.class);
            log.debug("Retrieved consultant profile for: {}", consultantId);
            return Optional.ofNullable(profile);
        } catch (Exception e) {
            log.error("Failed to get consultant profile for: {}", consultantId, e);
            return Optional.empty();
        }
    }

    @Override
    public boolean isConsultantVerified(UUID consultantId) {
        try {
            Optional<ConsultantProfileResponse> profile = getConsultantProfile(consultantId);
            return profile.map(p -> p.isActive() && p.isIdentityVerified()).orElse(false);
        } catch (Exception e) {
            log.error("Failed to check consultant verification: {}", consultantId, e);
            return false;
        }
    }

    @Override
    public boolean consultantHasSkills(Long consultantId, Set<String> requiredSkills) {
        try {
            Optional<ConsultantProfileResponse> profile = getConsultantProfile(consultantId);
            return profile.map(p -> {
                Set<String> skills = p.getSkills();
                return skills != null && skills.containsAll(requiredSkills);
            }).orElse(false);
        } catch (Exception e) {
            log.error("Failed to check consultant skills: {}", consultantId, e);
            return false;
        }
    }

    @Override
    public Optional<CompanyResponse> getCompanyInfo(UUID companyId) {
        try {
            String url = userServiceUrl + "/api/companies/" + companyId;
            CompanyResponse company = restTemplate.getForObject(url, CompanyResponse.class);
            log.debug("Retrieved company info for: {}", companyId);
            return Optional.ofNullable(company);
        } catch (Exception e) {
            log.error("Failed to get company info: {}", companyId, e);
            return Optional.empty();
        }
    }

    @Override
    public boolean isCompanyVerified(UUID companyId) {
        try {
            Optional<CompanyResponse> company = getCompanyInfo(companyId);
            return company.map(CompanyResponse::isVerified).orElse(false);
        } catch (Exception e) {
            log.error("Failed to check company verification: {}", companyId, e);
            return false;
        }
    }

    // À ajouter dans UserServiceClientImpl.java

    @Override
    public void updateConsultantRatingStats(UUID consultantId, ConsultantRatingStats stats) {
        try {
            String url = userServiceUrl + "/api/consultants/" + consultantId + "/rating-stats";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> request = new HashMap<>();
            request.put("totalRatings", stats.totalRatings());
            request.put("averageRating", stats.averageRating());
            request.put("averageCommunication", stats.avgCommunicationScore());
            request.put("averageProfessionalism", stats.avgProfessionalismScore());
            request.put("averageExpertise", stats.avgExpertiseScore());
            request.put("averageTimeliness", stats.avgTimelinessScore());

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

            restTemplate.exchange(url, HttpMethod.PUT, entity, Void.class);

            log.debug("Updated rating stats for consultant: {}", consultantId);

        } catch (Exception e) {
            log.error("Failed to update consultant rating stats: {}", consultantId, e);
        }
    }
}
