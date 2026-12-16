package be.smc.education.profacile.consultingservice.core.repository;

import be.smc.education.profacile.consultingservice.core.entity.Mission;
import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for MissionApplication entity - CORRECTED VERSION
 */
@Repository
public interface MissionApplicationRepository extends JpaRepository<MissionApplication, UUID>,
        JpaSpecificationExecutor<MissionApplication> {

    // ========== BASIC QUERIES ==========

    /**
     * Find application by mission and consultant
     */
    Optional<MissionApplication> findByMissionAndConsultantId(Mission mission, UUID consultantId);

    /**
     * Check if consultant already applied to mission
     */
    boolean existsByMissionAndConsultantId(Mission mission, UUID consultantId);

    /**
     * Check if consultant applied to mission by IDs (FIXED: UUID instead of Long)
     */
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM MissionApplication a " +
            "WHERE a.mission.id = :missionId AND a.consultantId = :consultantId")
    boolean existsByMissionIdAndConsultantId(@Param("missionId") UUID missionId,
                                             @Param("consultantId") UUID consultantId);

    // ========== MISSION QUERIES ==========

    /**
     * Find applications for a mission
     */
    List<MissionApplication> findByMission(Mission mission);

    /**
     * Find applications for a mission with pagination
     */
    Page<MissionApplication> findByMission(Mission mission, Pageable pageable);

    /**
     * Find applications by mission ID (NEW: Added pagination)
     */
    Page<MissionApplication> findByMissionId(UUID missionId, Pageable pageable);

    /**
     * Find applications by mission ID (List version)
     */
    List<MissionApplication> findByMissionId(UUID missionId);

    /**
     * Count applications for a mission
     */
    Long countByMission(Mission mission);

    /**
     * Count applications by mission ID
     */
    Long countByMissionId(UUID missionId);

    // ========== CONSULTANT QUERIES (FIXED: UUID instead of Long) ==========

    /**
     * Find applications by consultant
     */
    List<MissionApplication> findByConsultantId(UUID consultantId);

    /**
     * Find applications by consultant with pagination
     */
    Page<MissionApplication> findByConsultantId(UUID consultantId, Pageable pageable);

    /**
     * Count applications by consultant
     */
    Long countByConsultantId(UUID consultantId);

    // ========== STATUS QUERIES (FIXED: Added Page versions) ==========

    /**
     * Find applications by status (List version)
     */
    List<MissionApplication> findByStatus(MissionApplicationStatus status);

    /**
     * Find applications by status with pagination
     */
    Page<MissionApplication> findByStatus(MissionApplicationStatus status, Pageable pageable);

    /**
     * Find applications by mission and status (List version)
     */
    List<MissionApplication> findByMissionAndStatus(Mission mission, MissionApplicationStatus status);

    /**
     * Find applications by mission and status with pagination
     */
    Page<MissionApplication> findByMissionAndStatus(Mission mission, MissionApplicationStatus status, Pageable pageable);

    /**
     * Find applications by consultant and status (List version)
     */
    List<MissionApplication> findByConsultantIdAndStatus(UUID consultantId, MissionApplicationStatus status);

    /**
     * Find applications by consultant and status with pagination
     */
    Page<MissionApplication> findByConsultantIdAndStatus(UUID consultantId, MissionApplicationStatus status, Pageable pageable);

    /**
     * Count applications by status
     */
    Long countByStatus(MissionApplicationStatus status);

    /**
     * Find pending applications for a mission
     */
    @Query("SELECT a FROM MissionApplication a WHERE a.mission = :mission " +
            "AND a.status IN ('SUBMITTED', 'UNDER_REVIEW', 'SHORTLISTED', 'INTERVIEW_SCHEDULED')")
    List<MissionApplication> findPendingApplicationsByMission(@Param("mission") Mission mission);

    /**
     * Find shortlisted applications for a mission
     */
    List<MissionApplication> findByMissionAndStatusOrderByCreatedAtAsc(Mission mission, MissionApplicationStatus status);

    // ========== DATE QUERIES ==========

    /**
     * Find applications created after date
     */
    List<MissionApplication> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Count applications created after date
     */
    Long countByCreatedAtAfter(LocalDateTime date);

    /**
     * Find applications created today by consultant (FIXED: UUID parameter)
     */
    @Query("SELECT COUNT(a) FROM MissionApplication a WHERE a.consultantId = :consultantId " +
            "AND DATE(a.createdAt) = CURRENT_DATE")
    Long countTodayApplicationsByConsultant(@Param("consultantId") UUID consultantId);

    // ========== REVIEW QUERIES (FIXED: UUID parameter) ==========

    /**
     * Find applications reviewed by user
     */
    List<MissionApplication> findByReviewedBy(UUID reviewerId);

    /**
     * Find applications pending review
     */
    @Query("SELECT a FROM MissionApplication a WHERE a.status = 'SUBMITTED' " +
            "ORDER BY a.createdAt ASC")
    List<MissionApplication> findApplicationsPendingReview();

    // ========== STATISTICS QUERIES (FIXED: UUID parameter) ==========

    /**
     * Get acceptance rate for consultant
     */
    @Query("SELECT " +
            "(COUNT(CASE WHEN a.status = 'ACCEPTED' THEN 1 END) * 100.0 / COUNT(a)) " +
            "FROM MissionApplication a WHERE a.consultantId = :consultantId")
    Double getAcceptanceRateForConsultant(@Param("consultantId") UUID consultantId);

    /**
     * Get average applications per mission
     */
    @Query("SELECT m.id, COUNT(a) FROM MissionApplication a " +
            "JOIN a.mission m GROUP BY m.id")
    List<Object[]> getApplicationsPerMission();

    /**
     * Get top consultants by application count
     */
    @Query("SELECT a.consultantId, a.consultantName, COUNT(a) as appCount " +
            "FROM MissionApplication a " +
            "GROUP BY a.consultantId, a.consultantName " +
            "ORDER BY appCount DESC")
    List<Object[]> getTopConsultantsByApplications(Pageable pageable);

    // ========== SEARCH QUERIES ==========

    /**
     * Search applications by consultant name
     */
    @Query("SELECT a FROM MissionApplication a WHERE " +
            "LOWER(a.consultantName) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<MissionApplication> searchByConsultantName(@Param("search") String search);
}