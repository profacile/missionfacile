package be.smc.education.profacile.consultingservice.rest.mapper;

import be.smc.education.profacile.consultingservice.core.dto.request.CreateMissionRequest;
import be.smc.education.profacile.consultingservice.core.dto.request.UpdateMissionRequest;
import be.smc.education.profacile.consultingservice.core.dto.response.MissionResponse;
import be.smc.education.profacile.consultingservice.core.entity.Mission;

import java.util.List;

public interface MissionMapper {
    Mission toEntity(CreateMissionRequest request);
    Mission updateEntity(Mission existingMission, UpdateMissionRequest request);
    MissionResponse toResponse(Mission mission);
    List<MissionResponse> toResponseList(List<Mission> missions);
}

