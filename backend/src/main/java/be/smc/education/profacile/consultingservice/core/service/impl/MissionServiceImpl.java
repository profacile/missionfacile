package be.smc.education.profacile.consultingservice.core.service.impl;

import be.smc.education.profacile.consultingservice.core.dto.criteria.MissionSearchCriteria;
import be.smc.education.profacile.consultingservice.core.entity.Mission;
import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionStatus;
import be.smc.education.profacile.consultingservice.core.exception.MissionNotFoundException;
import be.smc.education.profacile.consultingservice.core.exception.MissionStateException;
import be.smc.education.profacile.consultingservice.core.exception.UnauthorizedException;
import be.smc.education.profacile.consultingservice.core.repository.MissionApplicationRepository;
import be.smc.education.profacile.consultingservice.core.repository.MissionRepository;
import be.smc.education.profacile.consultingservice.core.service.MissionService;
import be.smc.education.profacile.consultingservice.core.service.client.NotificationService;
import be.smc.education.profacile.consultingservice.core.service.client.PaymentService;
import be.smc.education.profacile.consultingservice.core.service.client.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of Mission management service.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MissionServiceImpl implements MissionService {

    private final MissionRepository missionRepository;
    private final MissionApplicationRepository applicationRepository;
    private final UserService userService;
    private final NotificationService notificationService;
    private final PaymentService paymentServiceClient;

    // ========================================
    // CRUD OPERATIONS
    // ========================================

    @Override
    public Mission createMission(Mission mission, UUID createdBy) {
        log.info("Creating new mission by user: {}", createdBy);

        // Verify company exists and is verified
        if (!userService.isCompanyVerified(mission.getCompanyId())) {
            throw new IllegalStateException("Company must be verified to create missions");
        }

        // Configure mission
        mission.setCreatedBy(createdBy);
        mission.setStatus(MissionStatus.DRAFT);
        mission.setViewCount(0);
        mission.setApplicationCount(0);
        mission.setShortlistCount(0);
        mission.setIsFeatured(false);

        Mission savedMission = missionRepository.save(mission);
        log.info("Mission created with ID: {}", savedMission.getId());

        return savedMission;
    }

    @Override
    public Mission updateMission(UUID missionId, Mission updatedMission, UUID updatedBy) {
        log.info("Updating mission: {} by user: {}", missionId, updatedBy);

        Mission existingMission = missionRepository.findById(missionId)
                .orElseThrow(() -> new MissionNotFoundException("Mission not found: " + missionId));

        // Check permissions
        validateMissionOwnership(existingMission, updatedBy);

        // Check if mission can be modified
        if (existingMission.getStatus() != MissionStatus.DRAFT &&
                existingMission.getStatus() != MissionStatus.PUBLISHED) {
            throw new MissionStateException("Mission cannot be modified in status: " + existingMission.getStatus());
        }

        // Update fields
        existingMission.setTitle(updatedMission.getTitle());
        existingMission.setDescription(updatedMission.getDescription());
        existingMission.setRequirements(updatedMission.getRequirements());
        existingMission.setResponsibilities(updatedMission.getResponsibilities());
        existingMission.setDeliverables(updatedMission.getDeliverables());
        existingMission.setMissionType(updatedMission.getMissionType());
        existingMission.setWorkMode(updatedMission.getWorkMode());
        existingMission.setLocation(updatedMission.getLocation());
        existingMission.setCity(updatedMission.getCity());
        existingMission.setRemoteAllowed(updatedMission.getRemoteAllowed());
        existingMission.setStartDate(updatedMission.getStartDate());
        existingMission.setEndDate(updatedMission.getEndDate());
        existingMission.setDurationMonths(updatedMission.getDurationMonths());
        existingMission.setRateType(updatedMission.getRateType());
        existingMission.setMinRate(updatedMission.getMinRate());
        existingMission.setMaxRate(updatedMission.getMaxRate());
        existingMission.setRequiredSkills(updatedMission.getRequiredSkills());
        existingMission.setPreferredSkills(updatedMission.getPreferredSkills());
        existingMission.setMinYearsExperience(updatedMission.getMinYearsExperience());
        existingMission.setUpdatedBy(updatedBy);

        Mission savedMission = missionRepository.save(existingMission);
        log.info("Mission updated: {}", missionId);

        return savedMission;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Mission> getMissionById(UUID missionId) {
        return missionRepository.findById(missionId);
    }

    @Override
    public void deleteMission(UUID missionId, UUID deletedBy) {
        log.info("Deleting mission: {} by user: {}", missionId, deletedBy);

        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new MissionNotFoundException("Mission not found: " + missionId));

        // Check permissions
        validateMissionOwnership(mission, deletedBy);

        // Check if mission can be deleted
        if (mission.getStatus() != MissionStatus.DRAFT) {
            throw new MissionStateException("Only draft missions can be deleted");
        }

        missionRepository.delete(mission);
        log.info("Mission deleted: {}", missionId);
    }

    // ========================================
    // WORKFLOW OPERATIONS
    // ========================================

    @Override
    public Mission publishMission(UUID missionId, UUID publishedBy) {
        log.info("Publishing mission: {} by user: {}", missionId, publishedBy);

        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new MissionNotFoundException("Mission not found: " + missionId));

        // Check permissions
        validateMissionOwnership(mission, publishedBy);

        // Check if mission can be published
        if (!canMissionBePublished(missionId)) {
            throw new MissionStateException("Mission cannot be published - incomplete information");
        }

        // Publish mission
        mission.publish();

        Mission savedMission = missionRepository.save(mission);

        // Notify consultants
        notificationService.notifyMissionPublished(savedMission);

        log.info("Mission published: {}", missionId);
        return savedMission;
    }

    @Override
    public Mission selectConsultant(UUID missionId, UUID applicationId, UUID selectedBy) {
        log.info("Selecting consultant for mission: {} application: {}", missionId, applicationId);

        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new MissionNotFoundException("Mission not found: " + missionId));

        // Check permissions
        validateMissionOwnership(mission, selectedBy);

        // Check mission state
        if (mission.getStatus() != MissionStatus.IN_REVIEW) {
            throw new MissionStateException("Can only select consultant for missions IN_REVIEW");
        }

        // Retrieve application
        MissionApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new MissionNotFoundException("Application not found: " + applicationId));

        // Verify application belongs to this mission
        if (!application.getMission().getId().equals(missionId)) {
            throw new IllegalArgumentException("Application does not belong to this mission");
        }

        // Select consultant
        mission.selectConsultant(application.getConsultantId());

        // Update application status
        application.accept(selectedBy);
        applicationRepository.save(application);

        // Reject other applications
        rejectOtherApplications(missionId, applicationId);

        Mission savedMission = missionRepository.save(mission);

        // Notify consultant
        notificationService.notifyConsultantSelected(application);

        log.info("Consultant {} selected for mission: {}", application.getConsultantId(), missionId);
        return savedMission;
    }

    @Override
    public Mission startMission(UUID missionId, UUID startedBy) {
        log.info("Starting mission: {}", missionId);

        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new MissionNotFoundException("Mission not found: " + missionId));

        // Check state
        if (mission.getStatus() != MissionStatus.CONSULTANT_SELECTED) {
            throw new MissionStateException("Mission can only be started after consultant selection");
        }

        mission.activate();

        Mission savedMission = missionRepository.save(mission);

        // Notify stakeholders
        notificationService.notifyMissionStarted(savedMission);

        log.info("Mission started: {}", missionId);
        return savedMission;
    }

    @Override
    public Mission completeMission(UUID missionId, UUID completedBy) {
        log.info("Completing mission: {}", missionId);

        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new MissionNotFoundException("Mission not found: " + missionId));

        // Check state
        if (mission.getStatus() != MissionStatus.ACTIVE) {
            throw new MissionStateException("Only active missions can be completed");
        }

        mission.complete();

        Mission savedMission = missionRepository.save(mission);

        // Process final payment
        if (mission.getSelectedConsultantId() != null && mission.getMaxRate() != null) {
            BigDecimal finalPayment = calculateFinalPayment(mission);
            paymentServiceClient.processConsultantPayout(
                    mission.getSelectedConsultantId(),
                    finalPayment,
                    missionId
            );
        }

        // Notify stakeholders
        notificationService.notifyMissionCompleted(savedMission);

        log.info("Mission completed: {}", missionId);
        return savedMission;
    }

    @Override
    public Mission cancelMission(UUID missionId, UUID cancelledBy, String reason) {
        log.info("Cancelling mission: {} by user: {}", missionId, cancelledBy);

        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new MissionNotFoundException("Mission not found: " + missionId));

        // Check permissions
        validateMissionOwnership(mission, cancelledBy);

        // Check if mission can be cancelled
        if (mission.getStatus().isFinal()) {
            throw new MissionStateException("Cannot cancel finalized mission");
        }

        mission.cancel();

        Mission savedMission = missionRepository.save(mission);
        log.info("Mission cancelled: {}", missionId);

        return savedMission;
    }

    // ========================================
    // SEARCH OPERATIONS
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public Page<Mission> searchMissions(MissionSearchCriteria criteria, Pageable pageable) {
        log.debug("Searching missions with criteria: {}", criteria);

        // Implementation depends on your MissionSearchCriteria and repository
        return missionRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Mission> getCompanyMissions(UUID companyId, Pageable pageable) {
        return missionRepository.findByCompanyId(companyId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Mission> getMissionsByStatus(MissionStatus status, Pageable pageable) {
        return missionRepository.findByStatus(status, pageable);
    }

    // ========================================
    // VALIDATION
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public boolean canMissionBePublished(UUID missionId) {
        Optional<Mission> missionOpt = missionRepository.findById(missionId);
        if (missionOpt.isEmpty()) {
            return false;
        }

        Mission mission = missionOpt.get();

        if (mission.getStatus() != MissionStatus.DRAFT) {
            return false;
        }

        return mission.getTitle() != null && !mission.getTitle().trim().isEmpty() &&
                mission.getDescription() != null && !mission.getDescription().trim().isEmpty() &&
                mission.getStartDate() != null &&
                mission.getMaxRate() != null && mission.getMaxRate().compareTo(BigDecimal.ZERO) > 0 &&
                mission.getRequiredSkills() != null && !mission.getRequiredSkills().isEmpty();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isConsultantEligible(UUID missionId, UUID consultantId) {
        Optional<Mission> missionOpt = missionRepository.findById(missionId);
        if (missionOpt.isEmpty()) {
            return false;
        }

        Mission mission = missionOpt.get();

        // Check mission status
        if (!mission.canReceiveApplications()) {
            return false;
        }

        // Check if already applied
        if (applicationRepository.existsByMissionIdAndConsultantId(missionId, consultantId)) {
            return false;
        }

        // Check consultant verification
        return userService.isConsultantVerified(consultantId);
    }

    // ========================================
    // STATISTICS
    // ========================================

    @Override
    public void incrementViewCount(UUID missionId) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new MissionNotFoundException("Mission not found: " + missionId));

        mission.setViewCount(mission.getViewCount() + 1);
        missionRepository.save(mission);

        log.debug("Incremented view count for mission: {}", missionId);
    }

    // ========================================
    // PRIVATE HELPER METHODS
    // ========================================

    private void validateMissionOwnership(Mission mission, UUID userId) {
        if (!mission.getCreatedBy().equals(userId)) {
            throw new UnauthorizedException("User not authorized to modify this mission");
        }
    }

    private void rejectOtherApplications(UUID missionId, UUID selectedApplicationId) {
        applicationRepository.findByMissionId(missionId).stream()
                .filter(app -> !app.getId().equals(selectedApplicationId))
                .forEach(app -> {
                    app.reject(null, "Another consultant was selected");
                    applicationRepository.save(app);
                });
    }

    private BigDecimal calculateFinalPayment(Mission mission) {
        if (mission.getMaxRate() != null && mission.getDurationMonths() != null) {
            // Estimate: maxRate * 20 days/month * duration
            return mission.getMaxRate()
                    .multiply(BigDecimal.valueOf(20))
                    .multiply(BigDecimal.valueOf(mission.getDurationMonths()));
        }
        return BigDecimal.ZERO;
    }
}
