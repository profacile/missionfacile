package be.smc.education.profacile.consultingservice.interceptor;

import be.smc.education.profacile.consultingservice.core.entity.ConsultantRating;
import be.smc.education.profacile.consultingservice.core.entity.Contract;
import be.smc.education.profacile.consultingservice.core.entity.Mission;
import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionStatus;
import be.smc.education.profacile.consultingservice.core.entity.enums.ResourceType;
import be.smc.education.profacile.consultingservice.core.repository.ConsultantRatingRepository;
import be.smc.education.profacile.consultingservice.core.repository.ContractRepository;
import be.smc.education.profacile.consultingservice.core.repository.MissionApplicationRepository;
import be.smc.education.profacile.consultingservice.core.repository.MissionRepository;
import be.smc.education.profacile.consultingservice.security.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Access control interceptor for Consulting Service resources.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ConsultingAccessInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;
    private final MissionRepository missionRepository;
    private final MissionApplicationRepository missionApplicationRepository;
    private final ContractRepository contractRepository;
    private final ConsultantRatingRepository consultantRatingRepository;

    // URL patterns to extract IDs
    private static final Pattern MISSION_ID_PATTERN = Pattern.compile("/api/missions/([\\w-]+)(?:/.*)?");
    private static final Pattern APPLICATION_ID_PATTERN = Pattern.compile("/api/applications/([\\w-]+)(?:/.*)?");
    private static final Pattern CONTRACT_ID_PATTERN = Pattern.compile("/api/contracts/([\\w-]+)(?:/.*)?");
    private static final Pattern RATING_ID_PATTERN = Pattern.compile("/api/ratings/([\\w-]+)(?:/.*)?");
    private static final Pattern CONSULTANT_ID_PATTERN = Pattern.compile("/api/consultants/([\\w-]+)(?:/.*)?");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        String requestURI = request.getRequestURI();
        String method = request.getMethod();

        log.debug("ConsultingAccessInterceptor - Checking access: {} {}", method, requestURI);

        // Extract JWT information
        String token = jwtUtils.extractTokenFromRequest(request);
        if (token == null) {
            log.debug("No JWT token found");
            return unauthorizedResponse(response, "Authentication token required");
        }

        String userId = jwtUtils.extractUserId(token);
        String userRole = jwtUtils.extractRole(token);
        String companyId = jwtUtils.extractCompanyId(token);

        if (userId == null || userRole == null) {
            log.debug("Invalid JWT token - userId: {}, role: {}", userId, userRole);
            return unauthorizedResponse(response, "Invalid authentication token");
        }

        // Resource-specific access checks
        return switch (getResourceType(requestURI)) {
            case MISSION -> checkMissionAccess(requestURI, method, userId, userRole, companyId, response);
            case APPLICATION -> checkApplicationAccess(requestURI, method, userId, userRole, response);
            case CONTRACT -> checkContractAccess(requestURI, method, userId, userRole, response);
            case RATING -> checkRatingAccess(requestURI, method, userId, userRole, response);
            case CONSULTANT -> checkConsultantAccess(requestURI, method, userId, userRole, response);
            case UNKNOWN -> true;
        };
    }

    // ========== MISSION ACCESS CHECKS ==========

    private boolean checkMissionAccess(String requestURI, String method, String userId,
                                       String userRole, String companyId, HttpServletResponse response) {

        String missionId = extractMissionId(requestURI);
        if (missionId == null) {
            return true;
        }

        Optional<Mission> missionOpt = missionRepository.findById(UUID.fromString(missionId));
        if (missionOpt.isEmpty()) {
            return notFoundResponse(response, "Mission not found");
        }

        Mission mission = missionOpt.get();

        if ("ADMIN".equals(userRole)) {
            return true;
        }

        if ("CLIENT".equals(userRole) && mission.getCompanyId() != null &&
                mission.getCompanyId().toString().equals(companyId)) {
            return true;
        }

        // PUBLISHED missions are visible to consultants
        if (mission.getStatus() == MissionStatus.PUBLISHED && "CONSULTANT".equals(userRole)) {
            return true;
        }

        if (mission.getSelectedConsultantId() != null &&
                "CONSULTANT".equals(userRole) &&
                mission.getSelectedConsultantId().toString().equals(userId)) {
            return true;
        }

        if ("POST".equals(method)) {
            return checkMissionActions(requestURI, mission, userId, userRole, companyId, response);
        }

        log.warn("Access denied to mission {} for user {}", missionId, userId);
        return forbiddenResponse(response, "Access denied to this mission");
    }

    private boolean checkMissionActions(String requestURI, Mission mission, String userId,
                                        String userRole, String companyId, HttpServletResponse response) {

        if (requestURI.contains("/publish")) {
            if ("CLIENT".equals(userRole) && mission.getCompanyId() != null &&
                    mission.getCompanyId().toString().equals(companyId)) {
                return true;
            }
            return forbiddenResponse(response, "Only the company can publish this mission");
        }

        if (requestURI.contains("/select-consultant")) {
            if ("CLIENT".equals(userRole) && mission.getCompanyId() != null &&
                    mission.getCompanyId().toString().equals(companyId)) {
                return true;
            }
            return forbiddenResponse(response, "Only the company can select a consultant");
        }

        return true;
    }

    // ========== APPLICATION ACCESS CHECKS ==========

    private boolean checkApplicationAccess(String requestURI, String method, String userId,
                                           String userRole, HttpServletResponse response) {

        String applicationId = extractApplicationId(requestURI);
        if (applicationId == null) {
            return true;
        }

        Optional<MissionApplication> applicationOpt =
                missionApplicationRepository.findById(UUID.fromString(applicationId));

        if (applicationOpt.isEmpty()) {
            return notFoundResponse(response, "Application not found");
        }

        MissionApplication application = applicationOpt.get();

        if ("ADMIN".equals(userRole)) {
            return true;
        }

        if ("CONSULTANT".equals(userRole) && application.getConsultantId().toString().equals(userId)) {
            return true;
        }

        if ("CLIENT".equals(userRole) && application.getMission() != null &&
                application.getMission().getCompanyId().toString().equals(userId)) {
            return true;
        }

        if ("POST".equals(method)) {
            return checkApplicationActions(requestURI, application, userId, userRole, response);
        }

        log.warn("Access denied to application {} for user {}", applicationId, userId);
        return forbiddenResponse(response, "Access denied to this application");
    }

    private boolean checkApplicationActions(String requestURI, MissionApplication application,
                                            String userId, String userRole, HttpServletResponse response) {

        if (requestURI.contains("/accept") || requestURI.contains("/reject") || requestURI.contains("/shortlist")) {
            if ("CONSULTANT".equals(userRole) &&
                    application.getConsultantId().toString().equals(userId)) {
                return true;
            }
            if ("CLIENT".equals(userRole) && application.getMission() != null &&
                    application.getMission().getCompanyId().toString().equals(userId)) {
                return true;
            }
            return forbiddenResponse(response, "Access denied for this action");
        }

        return true;
    }


    private boolean checkContractAccess(String requestURI, String method, String userId,
                                        String userRole, HttpServletResponse response) {

        String contractId = extractContractId(requestURI);
        if (contractId == null) {
            return true;
        }

        Optional<Contract> contractOpt = contractRepository.findById(UUID.fromString(contractId));
        if (contractOpt.isEmpty()) {
            return notFoundResponse(response, "Contract not found");
        }

        Contract contract = contractOpt.get();

        if ("ADMIN".equals(userRole)) {
            return true;
        }

        boolean isCompany = "CLIENT".equals(userRole) &&
                contract.getCompanyId().toString().equals(userId);
        boolean isConsultant = "CONSULTANT".equals(userRole) &&
                contract.getConsultantId().toString().equals(userId);

        if (!isCompany && !isConsultant) {
            log.warn("Access denied to contract {} for user {}", contractId, userId);
            return forbiddenResponse(response, "Access denied to this contract");
        }

        return true;
    }

// ========== RATING ACCESS CHECKS ==========

    private boolean checkRatingAccess(String requestURI, String method, String userId,
                                      String userRole, HttpServletResponse response) {

        String ratingId = extractRatingId(requestURI);
        if (ratingId == null) {
            return true;
        }

        Optional<ConsultantRating> ratingOpt = consultantRatingRepository.findById(UUID.fromString(ratingId));
        if (ratingOpt.isEmpty()) {
            return notFoundResponse(response, "Rating not found");
        }

        ConsultantRating rating = ratingOpt.get();

        if ("ADMIN".equals(userRole)) {
            return true;
        }

        if ("CLIENT".equals(userRole) && rating.getModeratedBy().toString().equals(userId)) {
            return true;
        }

        if ("CONSULTANT".equals(userRole) &&
                rating.getConsultantId().toString().equals(userId) &&
                "GET".equals(method)) {
            return true;
        }

        if (rating.getIsPublished() && "GET".equals(method)) {
            return true;
        }

        return forbiddenResponse(response, "Access denied to this rating");
    }

// ========== CONSULTANT ACCESS CHECKS ==========

    private boolean checkConsultantAccess(String requestURI, String method, String userId,
                                          String userRole, HttpServletResponse response) {

        String consultantId = extractConsultantId(requestURI);
        if (consultantId == null) {
            return true;
        }

        if ("ADMIN".equals(userRole)) {
            return true;
        }

        if (requestURI.contains("/me")) {
            if ("CONSULTANT".equals(userRole) && consultantId.equals(userId)) {
                return true;
            }
            return forbiddenResponse(response, "Access denied to this consultant's data");
        }

        if (requestURI.contains("/public")) {
            return true;
        }

        if (requestURI.contains("/applications") || requestURI.contains("/contracts") ||
                requestURI.contains("/availability")) {
            if ("CONSULTANT".equals(userRole) && consultantId.equals(userId)) {
                return true;
            }
            return forbiddenResponse(response, "Access denied to this consultant's private data");
        }

        return true;
    }

// ========== UTILITY METHODS ==========

    private ResourceType getResourceType(String requestURI) {
        if (requestURI.matches(".*/missions/[\\w-]+.*")) return ResourceType.MISSION;
        if (requestURI.matches(".*/applications/[\\w-]+.*")) return ResourceType.APPLICATION;
        if (requestURI.matches(".*/contracts/[\\w-]+.*")) return ResourceType.CONTRACT;
        if (requestURI.matches(".*/ratings/[\\w-]+.*")) return ResourceType.RATING;
        if (requestURI.matches(".*/consultants/[\\w-]+.*")) return ResourceType.CONSULTANT;
        return ResourceType.UNKNOWN;
    }

    private String extractMissionId(String requestURI) {
        Matcher matcher = MISSION_ID_PATTERN.matcher(requestURI);
        return matcher.find() ? matcher.group(1) : null;
    }

    private String extractApplicationId(String requestURI) {
        Matcher matcher = APPLICATION_ID_PATTERN.matcher(requestURI);
        return matcher.find() ? matcher.group(1) : null;
    }

    private String extractContractId(String requestURI) {
        Matcher matcher = CONTRACT_ID_PATTERN.matcher(requestURI);
        return matcher.find() ? matcher.group(1) : null;
    }

    private String extractRatingId(String requestURI) {
        Matcher matcher = RATING_ID_PATTERN.matcher(requestURI);
        return matcher.find() ? matcher.group(1) : null;
    }

    private String extractConsultantId(String requestURI) {
        Matcher matcher = CONSULTANT_ID_PATTERN.matcher(requestURI);
        return matcher.find() ? matcher.group(1) : null;
    }

    // HTTP Response methods
    private boolean unauthorizedResponse(HttpServletResponse response, String message) {
        try {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json");
            response.getWriter().write(String.format(
                    "{\"error\":\"Unauthorized\",\"message\":\"%s\",\"timestamp\":\"%s\"}",
                    message, java.time.Instant.now()
            ));
            response.getWriter().flush();
        } catch (Exception e) {
            log.error("Error writing unauthorized response", e);
        }
        return false;
    }

    private boolean forbiddenResponse(HttpServletResponse response, String message) {
        try {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType("application/json");
            response.getWriter().write(String.format(
                    "{\"error\":\"Forbidden\",\"message\":\"%s\",\"timestamp\":\"%s\"}",
                    message, java.time.Instant.now()
            ));
            response.getWriter().flush();
        } catch (Exception e) {
            log.error("Error writing forbidden response", e);
        }
        return false;
    }

    private boolean notFoundResponse(HttpServletResponse response, String message) {
        try {
            response.setStatus(HttpStatus.NOT_FOUND.value());
            response.setContentType("application/json");
            response.getWriter().write(String.format(
                    "{\"error\":\"Not Found\",\"message\":\"%s\",\"timestamp\":\"%s\"}",
                    message, java.time.Instant.now()
            ));
            response.getWriter().flush();
        } catch (Exception e) {
            log.error("Error writing not found response", e);
        }
        return false;
    }
}
