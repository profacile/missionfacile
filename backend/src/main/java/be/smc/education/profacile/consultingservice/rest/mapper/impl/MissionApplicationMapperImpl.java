package be.smc.education.profacile.consultingservice.rest.mapper.impl;

import be.smc.education.profacile.consultingservice.core.dto.request.CreateMissionApplicationRequest;
import be.smc.education.profacile.consultingservice.core.dto.request.UpdateMissionApplicationRequest;
import be.smc.education.profacile.consultingservice.core.dto.response.MissionApplicationCardResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.MissionApplicationResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.MissionApplicationSummaryResponse;
import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;
import be.smc.education.profacile.consultingservice.rest.mapper.MissionApplicationMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of MissionApplicationMapper
 * Maps between MissionApplication entity and DTOs
 */
@Component
public class MissionApplicationMapperImpl implements MissionApplicationMapper {

    @Override
    public MissionApplication toEntity(CreateMissionApplicationRequest request) {
        return MissionApplication.builder()
                // Mission and consultant will be set by the service
                .coverMessage(request.getCoverMessage())
                .motivation(request.getMotivation())
                .relevantExperience(request.getRelevantExperience())
                .rateType(request.getRateType())
                .proposedRate(request.getProposedRate())
                .currency(request.getCurrency() != null ? request.getCurrency() : "EUR")
                .availableFrom(request.getAvailableFrom())
                .noticePeriodDays(request.getNoticePeriodDays())
                .cvUrl(request.getCvUrl())
                .portfolioUrl(request.getPortfolioUrl())
                .build();
    }

    @Override
    public MissionApplication updateEntity(MissionApplication existingApplication, 
                                          UpdateMissionApplicationRequest request) {
        if (request.getCoverMessage() != null) {
            existingApplication.setCoverMessage(request.getCoverMessage());
        }
        if (request.getMotivation() != null) {
            existingApplication.setMotivation(request.getMotivation());
        }
        if (request.getRelevantExperience() != null) {
            existingApplication.setRelevantExperience(request.getRelevantExperience());
        }
        if (request.getRateType() != null) {
            existingApplication.setRateType(request.getRateType());
        }
        if (request.getProposedRate() != null) {
            existingApplication.setProposedRate(request.getProposedRate());
        }
        if (request.getCurrency() != null) {
            existingApplication.setCurrency(request.getCurrency());
        }
        if (request.getAvailableFrom() != null) {
            existingApplication.setAvailableFrom(request.getAvailableFrom());
        }
        if (request.getNoticePeriodDays() != null) {
            existingApplication.setNoticePeriodDays(request.getNoticePeriodDays());
        }
        if (request.getCvUrl() != null) {
            existingApplication.setCvUrl(request.getCvUrl());
        }
        if (request.getPortfolioUrl() != null) {
            existingApplication.setPortfolioUrl(request.getPortfolioUrl());
        }
        
        return existingApplication;
    }

    @Override
    public MissionApplicationResponse toResponse(MissionApplication application) {
        if (application == null) {
            return null;
        }

        return MissionApplicationResponse.builder()
                .id(application.getId())
                .missionId(application.getMission() != null ? application.getMission().getId() : null)
                .missionTitle(application.getMission() != null ? application.getMission().getTitle() : null)
                .missionReference(application.getMission() != null ? application.getMission().getReference() : null)
                .companyName(application.getMission() != null ? application.getMission().getCompanyName() : null)
                .consultantId(application.getConsultantId())
                .consultantName(application.getConsultantName())
                .consultantEmail(application.getConsultantEmail())
                .status(application.getStatus())
                .coverMessage(application.getCoverMessage())
                .motivation(application.getMotivation())
                .relevantExperience(application.getRelevantExperience())
                .rateType(application.getRateType())
                .proposedRate(application.getProposedRate())
                .currency(application.getCurrency())
                .availableFrom(application.getAvailableFrom())
                .noticePeriodDays(application.getNoticePeriodDays())
                .cvUrl(application.getCvUrl())
                .portfolioUrl(application.getPortfolioUrl())
                .reviewedBy(application.getReviewedBy())
                .reviewedAt(application.getReviewedAt())
                .reviewNotes(application.getReviewNotes())
                .rejectionReason(application.getRejectionReason())
                .createdAt(application.getCreatedAt())
                .updatedAt(application.getUpdatedAt())
                .withdrawnAt(application.getWithdrawnAt())
                .isPending(application.isPending())
                .isFinal(application.isFinal())
                .canWithdraw(!application.isFinal())
                .daysActive(calculateDaysActive(application))
                .build();
    }

    @Override
    public MissionApplicationSummaryResponse toSummaryResponse(MissionApplication application) {
        if (application == null) {
            return null;
        }

        return MissionApplicationSummaryResponse.builder()
                .id(application.getId())
                .missionId(application.getMission() != null ? application.getMission().getId() : null)
                .missionTitle(application.getMission() != null ? application.getMission().getTitle() : null)
                .companyName(application.getMission() != null ? application.getMission().getCompanyName() : null)
                .consultantId(application.getConsultantId())
                .consultantName(application.getConsultantName())
                .status(application.getStatus())
                .proposedDailyRate(application.getProposedRate())
                .currency(application.getCurrency())
                .availableFrom(application.getAvailableFrom() != null ? 
                        application.getAvailableFrom().toLocalDate() : null)
                .appliedAt(application.getCreatedAt())
                .reviewedAt(application.getReviewedAt())
                .canWithdraw(!application.isFinal())
                .build();
    }

    @Override
    public MissionApplicationCardResponse toCardResponse(MissionApplication application) {
        if (application == null) {
            return null;
        }

        return MissionApplicationCardResponse.builder()
                .id(application.getId())
                .missionTitle(application.getMission() != null ? application.getMission().getTitle() : null)
                .companyName(application.getMission() != null ? application.getMission().getCompanyName() : null)
                .location(application.getMission() != null ? application.getMission().getLocation() : null)
                .status(application.getStatus())
                .proposedRate(application.getProposedRate())
                .currency(application.getCurrency())
                .appliedAt(application.getCreatedAt())
                .daysAgo(calculateDaysAgo(application))
                .missionType(application.getMission() != null ? application.getMission().getMissionType() : null)
                .missionStartDate(application.getMission() != null ? application.getMission().getStartDate() : null)
                .build();
    }

    @Override
    public List<MissionApplicationResponse> toResponseList(List<MissionApplication> applications) {
        if (applications == null) {
            return List.of();
        }
        
        return applications.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MissionApplicationSummaryResponse> toSummaryResponseList(List<MissionApplication> applications) {
        if (applications == null) {
            return List.of();
        }
        
        return applications.stream()
                .map(this::toSummaryResponse)
                .collect(Collectors.toList());
    }

    // ========================================
    // PRIVATE HELPER METHODS
    // ========================================

    private Integer calculateDaysActive(MissionApplication application) {
        if (application.getCreatedAt() == null) {
            return 0;
        }
        
        LocalDateTime endDate = application.isFinal() && application.getReviewedAt() != null 
                ? application.getReviewedAt() 
                : LocalDateTime.now();
                
        return (int) ChronoUnit.DAYS.between(application.getCreatedAt(), endDate);
    }

    private Integer calculateDaysAgo(MissionApplication application) {
        if (application.getCreatedAt() == null) {
            return 0;
        }
        
        return (int) ChronoUnit.DAYS.between(application.getCreatedAt(), LocalDateTime.now());
    }
}