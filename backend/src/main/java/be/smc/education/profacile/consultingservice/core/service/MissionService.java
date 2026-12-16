package be.smc.education.profacile.consultingservice.core.service;

import be.smc.education.profacile.consultingservice.core.entity.Mission;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionStatus;
import be.smc.education.profacile.consultingservice.core.dto.criteria.MissionSearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

/**
 * Service interface for Mission management operations.
 */
public interface MissionService {

    // ========== CRUD OPERATIONS ==========
    
    Mission createMission(Mission mission, UUID createdBy);
    
    Mission updateMission(UUID missionId, Mission updatedMission, UUID updatedBy);
    
    Optional<Mission> getMissionById(UUID missionId);
    
    void deleteMission(UUID missionId, UUID deletedBy);

    // ========== WORKFLOW OPERATIONS ==========
    
    Mission publishMission(UUID missionId, UUID publishedBy);
    
    Mission selectConsultant(UUID missionId, UUID applicationId, UUID selectedBy);
    
    Mission startMission(UUID missionId, UUID startedBy);
    
    Mission completeMission(UUID missionId, UUID completedBy);
    
    Mission cancelMission(UUID missionId, UUID cancelledBy, String reason);

    // ========== SEARCH OPERATIONS ==========
    
    Page<Mission> searchMissions(MissionSearchCriteria criteria, Pageable pageable);
    
    Page<Mission> getCompanyMissions(UUID companyId, Pageable pageable);
    
    Page<Mission> getMissionsByStatus(MissionStatus status, Pageable pageable);

    // ========== VALIDATION ==========
    
    boolean canMissionBePublished(UUID missionId);
    
    boolean isConsultantEligible(UUID missionId, UUID consultantId);

    // ========== STATISTICS ==========
    
    void incrementViewCount(UUID missionId);
}




