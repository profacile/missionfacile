package be.smc.education.profacile.consultingservice.core.service.impl;

import be.smc.education.profacile.consultingservice.core.entity.Mission;
import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionApplicationStatus;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionStatus;
import be.smc.education.profacile.consultingservice.core.exception.ApplicationAccessException;
import be.smc.education.profacile.consultingservice.core.exception.ApplicationNotFoundException;
import be.smc.education.profacile.consultingservice.core.exception.ApplicationValidationException;
import be.smc.education.profacile.consultingservice.core.exception.MissionNotFoundException;
import be.smc.education.profacile.consultingservice.core.repository.MissionApplicationRepository;
import be.smc.education.profacile.consultingservice.core.repository.MissionRepository;
import be.smc.education.profacile.consultingservice.core.service.MissionApplicationService;
import be.smc.education.profacile.consultingservice.core.service.client.NotificationService;
import be.smc.education.profacile.consultingservice.core.service.client.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of MissionApplicationService - CORRECTED VERSION
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MissionApplicationServiceImpl implements MissionApplicationService {

    private final MissionApplicationRepository applicationRepository;
    private final MissionRepository missionRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    private static final int MAX_APPLICATIONS_PER_DAY = 5;

    // ========================================
    // CRUD OPERATIONS
    // ========================================

    @Override
    public MissionApplication applyToMission(UUID missionId, UUID consultantId, String coverMessage) {
        log.info("Consultant {} applying to mission {}", consultantId, missionId);

        // Validate mission exists and is open
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new MissionNotFoundException("Mission not found: " + missionId));

        if (mission.getStatus() != MissionStatus.PUBLISHED) {
            throw new ApplicationValidationException("Mission is not open for applications");
        }

        // Check if consultant can apply
        if (!canConsultantApply(consultantId, missionId)) {
            throw new ApplicationValidationException("Consultant cannot apply to this mission");
        }

        // Check daily limit
        if (hasReachedDailyLimit(consultantId)) {
            throw new ApplicationValidationException("Daily application limit reached");
        }

        // Get consultant profile from user service
        var consultantProfileOpt = userService.getConsultantProfile(consultantId);
        if (consultantProfileOpt.isEmpty()) {
            throw new ApplicationValidationException("Consultant profile not found");
        }

        var consultantProfile = consultantProfileOpt.get();

        // Get user info for name and email
        var userInfoOpt = userService.getUserInfo(consultantProfile.getUserId());
        if (userInfoOpt.isEmpty()) {
            throw new ApplicationValidationException("User information not found");
        }

        var userInfo = userInfoOpt.get();

        // Validate cover message
        validateCoverMessage(coverMessage);

        // Create application
        MissionApplication application = MissionApplication.builder()
                .mission(mission)
                .consultantId(consultantId)
                .consultantName(userInfo.getEmail()) // Using email as name for now
                .consultantEmail(userInfo.getEmail())
                .coverMessage(coverMessage)
                .status(MissionApplicationStatus.SUBMITTED)
                .build();

        MissionApplication savedApplication = applicationRepository.save(application);

        // Increment mission application count
        mission.incrementApplicationCount();
        missionRepository.save(mission);

        // Send notifications
        notificationService.notifyNewApplication(savedApplication);

        log.info("Application created: {}", savedApplication.getId());
        return savedApplication;
    }

    @Override
    public MissionApplication updateApplication(UUID applicationId, UUID consultantId, String coverMessage) {
        log.info("Updating application: {}", applicationId);

        MissionApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found: " + applicationId));

        // Check authorization
        if (!application.getConsultantId().equals(consultantId)) {
            throw new ApplicationAccessException("Consultant not authorized to update this application");
        }

        // Can only update if submitted or under review
        if (application.getStatus() != MissionApplicationStatus.SUBMITTED &&
                application.getStatus() != MissionApplicationStatus.UNDER_REVIEW) {
            throw new ApplicationValidationException("Cannot update application in status: " + application.getStatus());
        }

        // Update cover message
        if (coverMessage != null && !coverMessage.trim().isEmpty()) {
            validateCoverMessage(coverMessage);
            application.setCoverMessage(coverMessage);
        }

        MissionApplication savedApplication = applicationRepository.save(application);

        log.info("Application updated: {}", applicationId);
        return savedApplication;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MissionApplication> getApplicationById(UUID applicationId) {
        return applicationRepository.findById(applicationId);
    }

    @Override
    public void withdrawApplication(UUID applicationId, UUID consultantId) {
        log.info("Withdrawing application: {} by consultant: {}", applicationId, consultantId);

        MissionApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found: " + applicationId));

        // Check authorization
        if (!application.getConsultantId().equals(consultantId)) {
            throw new ApplicationAccessException("Consultant not authorized to withdraw this application");
        }

        // Can only withdraw if not yet accepted/rejected
        if (application.getStatus() == MissionApplicationStatus.ACCEPTED ||
                application.getStatus() == MissionApplicationStatus.REJECTED ||
                application.getStatus() == MissionApplicationStatus.WITHDRAWN) {
            throw new ApplicationValidationException("Cannot withdraw application in status: " + application.getStatus());
        }

        application.withdraw();
        applicationRepository.save(application);

        // Decrement mission application count
        Mission mission = application.getMission();
        if (mission.getApplicationCount() > 0) {
            mission.setApplicationCount(mission.getApplicationCount() - 1);
            missionRepository.save(mission);
        }

        log.info("Application withdrawn: {}", applicationId);
    }

    @Override
    public void deleteApplication(UUID applicationId) {
        log.info("Deleting application: {}", applicationId);

        MissionApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found: " + applicationId));

        applicationRepository.delete(application);

        log.info("Application deleted: {}", applicationId);
    }

    // ========================================
    // REVIEW & SELECTION
    // ========================================

    @Override
    public MissionApplication reviewApplication(UUID applicationId, UUID reviewerId,
                                                MissionApplicationStatus status, String notes) {
        log.info("Reviewing application: {} with status: {}", applicationId, status);

        MissionApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found: " + applicationId));

        // Update review fields based on status
        application.setReviewedBy(reviewerId);
        application.setReviewedAt(LocalDateTime.now());
        application.setReviewNotes(notes);
        application.setStatus(status);

        // If rejected, set rejection reason
        if (status == MissionApplicationStatus.REJECTED) {
            application.setRejectionReason(notes);
        }

        MissionApplication savedApplication = applicationRepository.save(application);

        // Send notification to consultant
        notificationService.notifyNewApplication(savedApplication);

        log.info("Application reviewed: {}", applicationId);
        return savedApplication;
    }

    @Override
    public MissionApplication shortlistApplication(UUID applicationId, UUID reviewerId) {
        log.info("Shortlisting application: {}", applicationId);

        MissionApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found: " + applicationId));

        // Use entity method (without parameters)
        application.shortlist();
        application.setReviewedBy(reviewerId);
        application.setReviewedAt(LocalDateTime.now());

        MissionApplication savedApplication = applicationRepository.save(application);

        // Send notification
        notificationService.notifyNewApplication(savedApplication);

        log.info("Application shortlisted: {}", applicationId);
        return savedApplication;
    }

    @Override
    public MissionApplication scheduleInterview(UUID applicationId, String interviewDetails) {
        log.info("Scheduling interview for application: {}", applicationId);

        MissionApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found: " + applicationId));

        // Use entity method
        application.scheduleInterview();
        application.setReviewNotes(interviewDetails);

        MissionApplication savedApplication = applicationRepository.save(application);

        // Send notification
        notificationService.notifyNewApplication(savedApplication);

        log.info("Interview scheduled for application: {}", applicationId);
        return savedApplication;
    }

    @Override
    public MissionApplication acceptApplication(UUID applicationId, UUID reviewerId, String notes) {
        log.info("Accepting application: {}", applicationId);

        MissionApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found: " + applicationId));

        // Use entity method
        application.accept(reviewerId);
        if (notes != null && !notes.trim().isEmpty()) {
            application.setReviewNotes(notes);
        }

        MissionApplication savedApplication = applicationRepository.save(application);

        // Send notification
        notificationService.notifyNewApplication(savedApplication);

        log.info("Application accepted: {}", applicationId);
        return savedApplication;
    }

    @Override
    public MissionApplication rejectApplication(UUID applicationId, UUID reviewerId, String reason) {
        log.info("Rejecting application: {}", applicationId);

        MissionApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found: " + applicationId));

        // Use entity method
        application.reject(reviewerId, reason);

        MissionApplication savedApplication = applicationRepository.save(application);

        // Send notification
        notificationService.notifyNewApplication(savedApplication);

        log.info("Application rejected: {}", applicationId);
        return savedApplication;
    }

    @Override
    public MissionApplication selectConsultant(UUID missionId, UUID applicationId, UUID companyAdminId) {
        log.info("Selecting consultant for mission: {} via application: {}", missionId, applicationId);

        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new MissionNotFoundException("Mission not found: " + missionId));

        MissionApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found: " + applicationId));

        // Validate application belongs to mission
        if (!application.getMission().getId().equals(missionId)) {
            throw new ApplicationValidationException("Application does not belong to this mission");
        }

        // Validate application is accepted
        if (application.getStatus() != MissionApplicationStatus.ACCEPTED) {
            throw new ApplicationValidationException("Application must be accepted before selection");
        }

        // Select consultant in mission (Mission only has selectConsultant(UUID consultantId))
        mission.selectConsultant(application.getConsultantId());

        // Mark this application as selected
        application.setReviewedBy(companyAdminId);
        application.setReviewedAt(LocalDateTime.now());

        // Reject other applications
        List<MissionApplication> otherApplications = applicationRepository.findByMission(mission);
        for (MissionApplication other : otherApplications) {
            if (!other.getId().equals(applicationId) &&
                    other.getStatus() != MissionApplicationStatus.REJECTED &&
                    other.getStatus() != MissionApplicationStatus.WITHDRAWN) {
                other.reject(companyAdminId, "Another consultant was selected");
                applicationRepository.save(other);
                notificationService.notifyNewApplication(other);
            }
        }

        missionRepository.save(mission);
        MissionApplication savedApplication = applicationRepository.save(application);

        // Send notifications
        notificationService.notifyConsultantSelected(savedApplication);

        log.info("Consultant selected for mission: {}", missionId);
        return savedApplication;
    }

    // ========================================
    // SEARCH & RETRIEVAL
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public Page<MissionApplication> getApplicationsForMission(UUID missionId, Pageable pageable) {
        return applicationRepository.findByMissionId(missionId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MissionApplication> getApplicationsForMissionByStatus(UUID missionId,
                                                                      MissionApplicationStatus status,
                                                                      Pageable pageable) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new MissionNotFoundException("Mission not found: " + missionId));

        return applicationRepository.findByMissionAndStatus(mission, status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MissionApplication> getConsultantApplications(UUID consultantId, Pageable pageable) {
        return applicationRepository.findByConsultantId(consultantId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MissionApplication> getConsultantApplicationsByStatus(UUID consultantId,
                                                                      MissionApplicationStatus status,
                                                                      Pageable pageable) {
        return applicationRepository.findByConsultantIdAndStatus(consultantId, status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MissionApplication> getPendingApplications(Pageable pageable) {
        return applicationRepository.findByStatus(MissionApplicationStatus.SUBMITTED, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MissionApplication> getShortlistedApplications(UUID missionId) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new MissionNotFoundException("Mission not found: " + missionId));

        return applicationRepository.findByMissionAndStatusOrderByCreatedAtAsc(
                mission, MissionApplicationStatus.SHORTLISTED);
    }

    // ========================================
    // STATISTICS
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public Long countApplicationsForMission(UUID missionId) {
        return applicationRepository.countByMissionId(missionId);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countConsultantApplications(UUID consultantId) {
        return applicationRepository.countByConsultantId(consultantId);
    }

    @Override
    @Transactional(readOnly = true)
    public Double getConsultantAcceptanceRate(UUID consultantId) {
        return applicationRepository.getAcceptanceRateForConsultant(consultantId);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countTodayApplicationsByConsultant(UUID consultantId) {
        return applicationRepository.countTodayApplicationsByConsultant(consultantId);
    }

    // ========================================
    // VALIDATION
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public boolean canConsultantApply(UUID consultantId, UUID missionId) {
        // Check if already applied
        if (hasConsultantApplied(consultantId, missionId)) {
            return false;
        }

        // Check if mission is open
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new MissionNotFoundException("Mission not found: " + missionId));

        if (mission.getStatus() != MissionStatus.PUBLISHED) {
            return false;
        }

        // Check if consultant profile exists and is active
        var consultantProfileOpt = userService.getConsultantProfile(consultantId);
        return consultantProfileOpt.isPresent() && consultantProfileOpt.get().isActive();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasConsultantApplied(UUID consultantId, UUID missionId) {
        return applicationRepository.existsByMissionIdAndConsultantId(missionId, consultantId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasReachedDailyLimit(UUID consultantId) {
        Long todayCount = countTodayApplicationsByConsultant(consultantId);
        return todayCount >= MAX_APPLICATIONS_PER_DAY;
    }

    // ========================================
    // PRIVATE HELPER METHODS
    // ========================================

    private void validateCoverMessage(String coverMessage) {
        if (coverMessage == null || coverMessage.trim().isEmpty()) {
            throw new ApplicationValidationException("Cover message is required");
        }

        if (coverMessage.length() < 50) {
            throw new ApplicationValidationException("Cover message must be at least 50 characters");
        }

        if (coverMessage.length() > 2000) {
            throw new ApplicationValidationException("Cover message cannot exceed 2000 characters");
        }
    }
}