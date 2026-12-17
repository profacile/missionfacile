package be.smc.education.profacile.consultingservice.rest.mapper.impl;

import be.smc.education.profacile.consultingservice.core.dto.request.CreateMissionRequest;
import be.smc.education.profacile.consultingservice.core.dto.request.UpdateMissionRequest;
import be.smc.education.profacile.consultingservice.core.dto.response.MissionResponse;
import be.smc.education.profacile.consultingservice.core.entity.Mission;
import be.smc.education.profacile.consultingservice.rest.mapper.MissionMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class MissionMapperImpl implements MissionMapper {

    @Override
    public Mission toEntity(CreateMissionRequest request) {
        return Mission.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .responsibilities(request.getResponsibilities())
                .deliverables(request.getDeliverables())
                .missionType(request.getMissionType())
                .workMode(request.getWorkMode())
                .location(request.getLocation())
                .city(request.getCity())
                .countryCode(request.getCountryCode())
                .remoteAllowed(request.getRemoteAllowed())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .durationMonths(request.getDurationMonths())
                .isExtendable(request.getIsExtendable())
                .rateType(request.getRateType())
                .minRate(request.getMinRate())
                .maxRate(request.getMaxRate())
                .currency(request.getCurrency())
                .totalBudget(request.getTotalBudget())
                .requiredSkills(request.getRequiredSkills())
                .preferredSkills(request.getPreferredSkills())
                .minYearsExperience(request.getMinYearsExperience())
                .maxApplications(request.getMaxApplications())
                .build();
    }

    @Override
    public Mission updateEntity(Mission existingMission, UpdateMissionRequest request) {
        if (request.getTitle() != null) {
            existingMission.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            existingMission.setDescription(request.getDescription());
        }
        if (request.getRequirements() != null) {
            existingMission.setRequirements(request.getRequirements());
        }
        if (request.getResponsibilities() != null) {
            existingMission.setResponsibilities(request.getResponsibilities());
        }
        if (request.getDeliverables() != null) {
            existingMission.setDeliverables(request.getDeliverables());
        }
        if (request.getWorkMode() != null) {
            existingMission.setWorkMode(request.getWorkMode());
        }
        if (request.getLocation() != null) {
            existingMission.setLocation(request.getLocation());
        }
        if (request.getStartDate() != null) {
            existingMission.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            existingMission.setEndDate(request.getEndDate());
        }
        if (request.getMinRate() != null) {
            existingMission.setMinRate(request.getMinRate());
        }
        if (request.getMaxRate() != null) {
            existingMission.setMaxRate(request.getMaxRate());
        }
        if (request.getRequiredSkills() != null) {
            existingMission.setRequiredSkills(request.getRequiredSkills());
        }
        if (request.getPreferredSkills() != null) {
            existingMission.setPreferredSkills(request.getPreferredSkills());
        }
        return existingMission;
    }

    @Override
    public MissionResponse toResponse(Mission mission) {
        return MissionResponse.builder()
                .id(mission.getId())
                .title(mission.getTitle())
                .reference(mission.getReference())
                .companyId(mission.getCompanyId())
                .companyName(mission.getCompanyName())
                .description(mission.getDescription())
                .requirements(mission.getRequirements())
                .responsibilities(mission.getResponsibilities())
                .deliverables(mission.getDeliverables())
                .missionType(mission.getMissionType())
                .workMode(mission.getWorkMode())
                .status(mission.getStatus())
                .location(mission.getLocation())
                .city(mission.getCity())
                .countryCode(mission.getCountryCode())
                .remoteAllowed(mission.getRemoteAllowed())
                .startDate(mission.getStartDate())
                .endDate(mission.getEndDate())
                .durationMonths(mission.getDurationMonths())
                .isExtendable(mission.getIsExtendable())
                .rateType(mission.getRateType())
                .minRate(mission.getMinRate())
                .maxRate(mission.getMaxRate())
                .currency(mission.getCurrency())
                .totalBudget(mission.getTotalBudget())
                .requiredSkills(mission.getRequiredSkills())
                .preferredSkills(mission.getPreferredSkills())
                .minYearsExperience(mission.getMinYearsExperience())
                .viewCount(mission.getViewCount())
                .applicationCount(mission.getApplicationCount())
                .shortlistCount(mission.getShortlistCount())
                .selectedConsultantId(mission.getSelectedConsultantId())
                .publishedAt(mission.getPublishedAt())
                .expiresAt(mission.getExpiresAt())
                .maxApplications(mission.getMaxApplications())
                .isFeatured(mission.getIsFeatured())
                .createdAt(mission.getCreatedAt())
                .updatedAt(mission.getUpdatedAt())
                .canReceiveApplications(mission.canReceiveApplications())
                .isExpired(mission.isExpired())
                .durationInDays(mission.getDurationInDays())
                .build();
    }

    @Override
    public List<MissionResponse> toResponseList(List<Mission> missions) {
        return missions.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}
