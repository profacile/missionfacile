package be.smc.education.profacile.consultingservice.core.service;

import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing mission applications - CORRECTED VERSION
 * All consultantId parameters changed from Long to UUID
 */
public interface MissionApplicationService {

    // ========================================
    // CRUD OPERATIONS
    // ========================================

    /**
     * Apply to a mission (FIXED: UUID consultantId)
     */
    MissionApplication applyToMission(UUID missionId, UUID consultantId, String coverMessage);

    /**
     * Update application (FIXED: UUID consultantId)
     */
    MissionApplication updateApplication(UUID applicationId, UUID consultantId, String coverMessage);

    /**
     * Get application by ID
     */
    Optional<MissionApplication> getApplicationById(UUID applicationId);

    /**
     * Withdraw application (FIXED: UUID consultantId)
     */
    void withdrawApplication(UUID applicationId, UUID consultantId);

    /**
     * Delete application
     */
    void deleteApplication(UUID applicationId);

    // ========================================
    // REVIEW & SELECTION
    // ========================================

    /**
     * Review application (FIXED: UUID reviewerId)
     */
    MissionApplication reviewApplication(UUID applicationId, UUID reviewerId,
                                         MissionApplicationStatus status, String notes);

    /**
     * Shortlist application (FIXED: UUID reviewerId)
     */
    MissionApplication shortlistApplication(UUID applicationId, UUID reviewerId);

    /**
     * Schedule interview
     */
    MissionApplication scheduleInterview(UUID applicationId, String interviewDetails);

    /**
     * Accept application (FIXED: UUID reviewerId)
     */
    MissionApplication acceptApplication(UUID applicationId, UUID reviewerId, String notes);

    /**
     * Reject application (FIXED: UUID reviewerId)
     */
    MissionApplication rejectApplication(UUID applicationId, UUID reviewerId, String reason);

    /**
     * Select consultant for mission (FIXED: UUID companyAdminId)
     */
    MissionApplication selectConsultant(UUID missionId, UUID applicationId, UUID companyAdminId);

    // ========================================
    // SEARCH & RETRIEVAL
    // ========================================

    /**
     * Get all applications for a mission
     */
    Page<MissionApplication> getApplicationsForMission(UUID missionId, Pageable pageable);

    /**
     * Get applications for mission by status
     */
    Page<MissionApplication> getApplicationsForMissionByStatus(UUID missionId,
                                                               MissionApplicationStatus status,
                                                               Pageable pageable);

    /**
     * Get consultant applications (FIXED: UUID consultantId)
     */
    Page<MissionApplication> getConsultantApplications(UUID consultantId, Pageable pageable);

    /**
     * Get consultant applications by status (FIXED: UUID consultantId)
     */
    Page<MissionApplication> getConsultantApplicationsByStatus(UUID consultantId,
                                                               MissionApplicationStatus status,
                                                               Pageable pageable);

    /**
     * Get pending applications
     */
    Page<MissionApplication> getPendingApplications(Pageable pageable);

    /**
     * Get shortlisted applications for mission
     */
    List<MissionApplication> getShortlistedApplications(UUID missionId);

    // ========================================
    // STATISTICS
    // ========================================

    /**
     * Count applications for mission
     */
    Long countApplicationsForMission(UUID missionId);

    /**
     * Count consultant applications (FIXED: UUID consultantId)
     */
    Long countConsultantApplications(UUID consultantId);

    /**
     * Get consultant acceptance rate (FIXED: UUID consultantId)
     */
    Double getConsultantAcceptanceRate(UUID consultantId);

    /**
     * Count today applications by consultant (FIXED: UUID consultantId)
     */
    Long countTodayApplicationsByConsultant(UUID consultantId);

    // ========================================
    // VALIDATION
    // ========================================

    /**
     * Check if consultant can apply (FIXED: UUID consultantId)
     */
    boolean canConsultantApply(UUID consultantId, UUID missionId);

    /**
     * Check if consultant has already applied (FIXED: UUID consultantId)
     */
    boolean hasConsultantApplied(UUID consultantId, UUID missionId);

    /**
     * Check if consultant reached daily limit (FIXED: UUID consultantId)
     */
    boolean hasReachedDailyLimit(UUID consultantId);
}