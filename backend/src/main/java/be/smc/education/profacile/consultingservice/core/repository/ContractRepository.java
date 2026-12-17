package be.smc.education.profacile.consultingservice.core.repository;

import be.smc.education.profacile.consultingservice.core.entity.Contract;
import be.smc.education.profacile.consultingservice.core.entity.enums.ContractStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Contract entity
 */
@Repository
public interface ContractRepository extends JpaRepository<Contract, UUID>,
        JpaSpecificationExecutor<Contract> {

    // ========================================
    // BASIC QUERIES
    // ========================================

    Optional<Contract> findByReference(String reference);

    boolean existsByReference(String reference);

    // ========================================
    // MISSION QUERIES
    // ========================================

    Optional<Contract> findByMissionId(UUID missionId);

    List<Contract> findAllByMissionId(UUID missionId);

    boolean existsByMissionId(UUID missionId);

    // ========================================
    // CONSULTANT QUERIES
    // ========================================

    List<Contract> findByConsultantId(UUID consultantId);

    Page<Contract> findByConsultantId(UUID consultantId, Pageable pageable);

    Long countByConsultantId(UUID consultantId);

    List<Contract> findByConsultantIdAndStatus(UUID consultantId, ContractStatus status);

    Page<Contract> findByConsultantIdAndStatus(UUID consultantId, ContractStatus status, Pageable pageable);

    @Query("SELECT c FROM Contract c WHERE c.consultantId = :consultantId " +
            "AND c.status = 'ACTIVE' AND :today BETWEEN c.startDate AND c.endDate")
    List<Contract> findActiveContractsByConsultant(@Param("consultantId") UUID consultantId,
                                                   @Param("today") LocalDate today);

    // ========================================
    // COMPANY QUERIES
    // ========================================

    List<Contract> findByCompanyId(UUID companyId);

    Page<Contract> findByCompanyId(UUID companyId, Pageable pageable);

    Long countByCompanyId(UUID companyId);

    List<Contract> findByCompanyIdAndStatus(UUID companyId, ContractStatus status);

    Page<Contract> findByCompanyIdAndStatus(UUID companyId, ContractStatus status, Pageable pageable);

    // ========================================
    // STATUS QUERIES
    // ========================================

    List<Contract> findByStatus(ContractStatus status);

    Page<Contract> findByStatus(ContractStatus status, Pageable pageable);

    Long countByStatus(ContractStatus status);

    @Query("SELECT c FROM Contract c WHERE c.status = 'ACTIVE' " +
            "AND :today BETWEEN c.startDate AND c.endDate")
    List<Contract> findAllActiveContracts(@Param("today") LocalDate today);

    // ========================================
    // DATE QUERIES
    // ========================================

    List<Contract> findByStartDate(LocalDate date);

    List<Contract> findByEndDate(LocalDate date);

    List<Contract> findByCreatedAtAfter(LocalDateTime date);

    Long countByCreatedAtAfter(LocalDateTime date);

    // ========================================
    // EXPIRING CONTRACTS
    // ========================================

    @Query("SELECT c FROM Contract c WHERE c.endDate BETWEEN :startDate AND :endDate " +
            "AND c.status = 'ACTIVE'")
    List<Contract> findContractsExpiringSoon(@Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);

    @Query("SELECT c FROM Contract c WHERE c.endDate BETWEEN :today AND :threshold " +
            "AND c.status = 'ACTIVE'")
    List<Contract> findExpiringContracts(@Param("today") LocalDate today,
                                         @Param("threshold") LocalDate threshold);

    @Query("SELECT c FROM Contract c WHERE c.endDate = :date AND c.status = 'ACTIVE'")
    List<Contract> findContractsExpiringOnDate(@Param("date") LocalDate date);

    @Query("SELECT c FROM Contract c WHERE c.endDate < :today AND c.status = 'ACTIVE'")
    List<Contract> findExpiredActiveContracts(@Param("today") LocalDate today);

    @Query("SELECT c FROM Contract c WHERE c.endDate < :today AND c.status = 'ACTIVE'")
    List<Contract> findExpiredContracts(@Param("today") LocalDate today);

    // ========================================
    // SIGNATURE QUERIES
    // ========================================

    @Query("SELECT c FROM Contract c WHERE c.isFullySigned = false " +
            "AND c.status = 'PENDING_SIGNATURE'")
    List<Contract> findUnsignedContracts();

    @Query("SELECT c FROM Contract c WHERE c.companySignedAt IS NULL " +
            "AND c.status = 'PENDING_SIGNATURE'")
    List<Contract> findContractsPendingCompanySignature();

    @Query("SELECT c FROM Contract c WHERE c.consultantSignedAt IS NULL " +
            "AND c.status = 'PENDING_SIGNATURE'")
    List<Contract> findContractsPendingConsultantSignature();

    // ========================================
    // STATISTICS QUERIES
    // ========================================

    @Query("SELECT SUM(c.totalContractValue) FROM Contract c " +
            "WHERE c.companyId = :companyId AND c.status != 'TERMINATED'")
    Optional<BigDecimal> getTotalContractValueByCompany(@Param("companyId") UUID companyId);

    @Query("SELECT SUM(c.paidAmount) FROM Contract c WHERE c.consultantId = :consultantId")
    Optional<BigDecimal> getTotalEarnedByConsultant(@Param("consultantId") UUID consultantId);

    @Query("SELECT AVG(c.durationDays) FROM Contract c WHERE c.status = 'COMPLETED'")
    Double getAverageContractDuration();

    @Query("SELECT COUNT(c) FROM Contract c WHERE c.extensionCount > 0")
    Long countExtendedContracts();

    // ========================================
    // SEARCH QUERIES
    // ========================================

    @Query("SELECT c FROM Contract c WHERE LOWER(c.title) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Contract> searchByTitle(@Param("search") String search);

    @Query("SELECT c FROM Contract c WHERE " +
            "LOWER(c.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(c.consultantName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(c.companyName) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Contract> fullTextSearch(@Param("search") String search, Pageable pageable);
}