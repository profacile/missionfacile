package be.smc.education.profacile.consultingservice.rest.mapper;

import be.smc.education.profacile.consultingservice.core.dto.request.CreateMissionApplicationRequest;

import be.smc.education.profacile.consultingservice.core.dto.request.UpdateMissionApplicationRequest;
import be.smc.education.profacile.consultingservice.core.dto.response.MissionApplicationCardResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.MissionApplicationResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.MissionApplicationSummaryResponse;
import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;

import java.util.List;

/**
 * Mapper interface for MissionApplication entity
 */
public interface MissionApplicationMapper {

    /**
     * Convert CreateMissionApplicationRequest to MissionApplication entity
     *
     * @param request the creation request
     * @return new MissionApplication entity
     */
    MissionApplication toEntity(CreateMissionApplicationRequest request);

    /**
     * Update existing MissionApplication entity with UpdateMissionApplicationRequest data
     *
     * @param existingApplication the application to update
     * @param request the update request
     * @return updated MissionApplication entity
     */
    MissionApplication updateEntity(MissionApplication existingApplication, UpdateMissionApplicationRequest request);

    /**
     * Convert MissionApplication entity to MissionApplicationResponse
     *
     * @param application the application entity
     * @return MissionApplicationResponse DTO
     */
    MissionApplicationResponse toResponse(MissionApplication application);

    /**
     * Convert MissionApplication entity to MissionApplicationSummaryResponse
     *
     * @param application the application entity
     * @return MissionApplicationSummaryResponse DTO
     */
    MissionApplicationSummaryResponse toSummaryResponse(MissionApplication application);

    /**
     * Convert MissionApplication entity to MissionApplicationCardResponse
     *
     * @param application the application entity
     * @return MissionApplicationCardResponse DTO
     */
    MissionApplicationCardResponse toCardResponse(MissionApplication application);

    /**
     * Convert list of MissionApplication entities to list of MissionApplicationResponse
     *
     * @param applications list of application entities
     * @return list of MissionApplicationResponse DTOs
     */
    List<MissionApplicationResponse> toResponseList(List<MissionApplication> applications);

    /**
     * Convert list of MissionApplication entities to list of MissionApplicationSummaryResponse
     *
     * @param applications list of application entities
     * @return list of MissionApplicationSummaryResponse DTOs
     */
    List<MissionApplicationSummaryResponse> toSummaryResponseList(List<MissionApplication> applications);
}