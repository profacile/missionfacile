package be.smc.education.profacile.consultingservice.core.repository;

import be.smc.education.profacile.consultingservice.core.entity.Mission;

import be.smc.education.profacile.consultingservice.core.entity.enums.MissionStatus;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionType;
import be.smc.education.profacile.consultingservice.core.entity.enums.WorkMode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Mission entity
 */
@Repository
public interface MissionRepository extends JpaRepository<Mission, UUID>, JpaSpecificationExecutor<Mission> {

    // ========== BASIC QUERIES ==========

    /**
     * Find mission by reference
     */
    Optional<Mission> findByReference(String reference);

    /**
     * Check if reference exists
     */
    boolean existsByReference(String reference);

    // ========== COMPANY QUERIES ==========

    /**
     * Find missions by company ID
     */
    List<Mission> findByCompanyId(UUID companyId);

    /**
     * Find missions by company ID with pagination
     */
    Page<Mission> findByCompanyId(UUID companyId, Pageable pageable);

    /**
     * Find missions created by user
     */
    List<Mission> findByCreatedBy(Long userId);

    // ========== STATUS QUERIES ==========

    /**
     * Find missions by status
     */
    List<Mission> findByStatus(MissionStatus status);

    /**
     * Find missions by status with pagination
     */
    Page<Mission> findByStatus(MissionStatus status, Pageable pageable);

    /**
     * Count missions by status
     */
    Long countByStatus(MissionStatus status);

    /**
     * Find active missions
     */
    @Query("SELECT m FROM Mission m WHERE m.status = 'ACTIVE' AND m.deletedAt IS NULL")
    List<Mission> findActiveMissions();

    /**
     * Find published missions accepting applications
     */
    @Query("SELECT m FROM Mission m WHERE m.status = 'PUBLISHED' " +
           "AND (m.expiresAt IS NULL OR m.expiresAt > :now) " +
           "AND (m.maxApplications IS NULL OR m.applicationCount < m.maxApplications) " +
           "AND m.deletedAt IS NULL")
    List<Mission> findPublishedMissionsAcceptingApplications(@Param("now") LocalDateTime now);

    // ========== TYPE & MODE QUERIES ==========

    /**
     * Find missions by type
     */
    List<Mission> findByMissionType(MissionType type);

    /**
     * Find missions by work mode
     */
    List<Mission> findByWorkMode(WorkMode workMode);

    // ========== LOCATION QUERIES ==========

    /**
     * Find missions by city
     */
    List<Mission> findByCity(String city);

    /**
     * Find missions by country
     */
    List<Mission> findByCountryCode(String countryCode);

    /**
     * Find remote missions
     */
    List<Mission> findByRemoteAllowedTrue();

    // ========== DATE QUERIES ==========

    /**
     * Find missions starting after date
     */
    List<Mission> findByStartDateAfter(LocalDate date);

    /**
     * Find missions created after date
     */
    List<Mission> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Count missions created after date
     */
    Long countByCreatedAtAfter(LocalDateTime date);

    // ========== EXPIRATION QUERIES ==========

    /**
     * Find expired missions
     */
    @Query("SELECT m FROM Mission m WHERE m.expiresAt < :now " +
           "AND m.status IN ('PUBLISHED', 'IN_REVIEW') " +
           "AND m.deletedAt IS NULL")
    List<Mission> findExpiredMissions(@Param("now") LocalDateTime now);

    /**
     * Find missions expiring soon
     */
    @Query("SELECT m FROM Mission m WHERE m.expiresAt BETWEEN :now AND :threshold " +
           "AND m.status = 'PUBLISHED' " +
           "AND m.deletedAt IS NULL")
    List<Mission> findMissionsExpiringSoon(@Param("now") LocalDateTime now, 
                                           @Param("threshold") LocalDateTime threshold);

    // ========== FEATURED QUERIES ==========

    /**
     * Find featured missions
     */
    @Query("SELECT m FROM Mission m WHERE m.isFeatured = true " +
           "AND m.status = 'PUBLISHED' " +
           "AND m.deletedAt IS NULL " +
           "ORDER BY m.publishedAt DESC")
    List<Mission> findFeaturedMissions(Pageable pageable);

    // ========== SEARCH QUERIES ==========

    /**
     * Search missions by title
     */
    @Query("SELECT m FROM Mission m WHERE LOWER(m.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "AND m.deletedAt IS NULL")
    List<Mission> searchByTitle(@Param("search") String search);

    /**
     * Full text search
     */
    @Query("SELECT m FROM Mission m WHERE " +
           "(LOWER(m.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(m.description) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(m.companyName) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND m.deletedAt IS NULL")
    Page<Mission> fullTextSearch(@Param("search") String search, Pageable pageable);

    // ========== STATISTICS QUERIES ==========

    /**
     * Count missions by company
     */
    Long countByCompanyId(UUID companyId);

    /**
     * Get mission statistics by type
     */
    @Query("SELECT m.missionType, COUNT(m) FROM Mission m " +
           "WHERE m.deletedAt IS NULL GROUP BY m.missionType")
    List<Object[]> getMissionStatsByType();

    /**
     * Get mission statistics by work mode
     */
    @Query("SELECT m.workMode, COUNT(m) FROM Mission m " +
           "WHERE m.deletedAt IS NULL GROUP BY m.workMode")
    List<Object[]> getMissionStatsByWorkMode();

    /**
     * Average applications per mission
     */
    @Query("SELECT AVG(m.applicationCount) FROM Mission m WHERE m.status IN ('PUBLISHED', 'IN_REVIEW', 'CONSULTANT_SELECTED')")
    Double getAverageApplicationsPerMission();

    @Modifying
    @Query("UPDATE Mission m SET m.viewCount = m.viewCount + 1 WHERE m.id = :missionId")
    void incrementViewCount(@Param("missionId") UUID missionId);
}