package be.smc.education.profacile.consultingservice.core.repository;

import be.smc.education.profacile.consultingservice.core.entity.Contract;
import be.smc.education.profacile.consultingservice.core.entity.Timesheet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Timesheet entity
 */
@Repository
public interface TimesheetRepository extends JpaRepository<Timesheet, UUID>, 
                                             JpaSpecificationExecutor<Timesheet> {

    // ========== BASIC QUERIES ==========

    /**
     * Find timesheet by reference
     */
    Optional<Timesheet> findByReference(String reference);

    /**
     * Check if reference exists
     */
    boolean existsByReference(String reference);

    // ========== CONTRACT QUERIES ==========

    /**
     * Find timesheets by contract
     */
    List<Timesheet> findByContract(Contract contract);

    /**
     * Find timesheets by contract with pagination
     */
    Page<Timesheet> findByContract(Contract contract, Pageable pageable);

    /**
     * Find timesheets by contract ID
     */
    List<Timesheet> findByContractId(UUID contractId);

    /**
     * Count timesheets by contract
     */
    Long countByContract(Contract contract);

    /**
     * Find timesheet by contract and period
     */
    Optional<Timesheet> findByContractAndPeriodStartAndPeriodEnd(
        Contract contract, LocalDate periodStart, LocalDate periodEnd);

    // ========== CONSULTANT QUERIES ==========

    /**
     * Find timesheets by consultant
     */
    List<Timesheet> findByConsultantId(UUID consultantId);

    /**
     * Find timesheets by consultant with pagination
     */
    Page<Timesheet> findByConsultantId(UUID consultantId, Pageable pageable);

    /**
     * Count timesheets by consultant
     */
    Long countByConsultantId(Long consultantId);

    // ========== STATUS QUERIES ==========

    /**
     * Find timesheets by status
     */
    List<Timesheet> findByStatus(String status);

    /**
     * Find timesheets by consultant and status
     */
    Page<Timesheet> findByConsultantIdAndStatus(UUID consultantId, String status, Pageable pageable);

    /**
     * Count timesheets by status
     */
    Long countByStatus(String status);

    /**
     * Find submitted timesheets pending approval
     */
    @Query("SELECT t FROM Timesheet t WHERE t.status = 'SUBMITTED' " +
           "ORDER BY t.submittedAt ASC")
    List<Timesheet> findTimesheetsPendingApproval();

    /**
     * Find approved timesheets not yet paid
     */
    @Query("SELECT t FROM Timesheet t WHERE t.status = 'APPROVED'")
    List<Timesheet> findApprovedTimesheetsNotPaid();

    // ========== PERIOD QUERIES ==========

    /**
     * Find timesheets by month and year
     */
    List<Timesheet> findByMonthAndYear(Integer month, Integer year);

    /**
     * Find timesheets by consultant, month and year
     */
    List<Timesheet> findByConsultantIdAndMonthAndYear(Long consultantId, Integer month, Integer year);

    /**
     * Find timesheets in period range
     */
    @Query("SELECT t FROM Timesheet t WHERE t.periodStart >= :startDate " +
           "AND t.periodEnd <= :endDate")
    List<Timesheet> findTimesheetsInPeriod(@Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);

    // ========== APPROVAL QUERIES ==========

    /**
     * Find timesheets approved by user
     */
    List<Timesheet> findByApprovedBy(Long approverId);

    /**
     * Find timesheets rejected by user
     */
    List<Timesheet> findByRejectedBy(Long rejectorId);

    // ========== DATE QUERIES ==========

    /**
     * Find timesheets created after date
     */
    List<Timesheet> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Count timesheets created after date
     */
    Long countByCreatedAtAfter(LocalDateTime date);

    /**
     * Find timesheets submitted after date
     */
    List<Timesheet> findBySubmittedAtAfter(LocalDateTime date);

    // ========== STATISTICS QUERIES ==========

    /**
     * Get total hours by consultant
     */
    @Query("SELECT SUM(t.totalHours) FROM Timesheet t " +
           "WHERE t.consultantId = :consultantId AND t.status = 'APPROVED'")
    Optional<java.math.BigDecimal> getTotalHoursByConsultant(@Param("consultantId") Long consultantId);

    /**
     * Get total days by consultant
     */
    @Query("SELECT SUM(t.totalDays) FROM Timesheet t " +
           "WHERE t.consultantId = :consultantId AND t.status = 'APPROVED'")
    Optional<java.math.BigDecimal> getTotalDaysByConsultant(@Param("consultantId") Long consultantId);

    /**
     * Get total hours by contract
     */
    @Query("SELECT SUM(t.totalHours) FROM Timesheet t " +
           "WHERE t.contract.id = :contractId AND t.status = 'APPROVED'")
    Optional<java.math.BigDecimal> getTotalHoursByContract(@Param("contractId") UUID contractId);

    /**
     * Get average approval time
     */
    @Query("SELECT AVG(FUNCTION('TIMESTAMPDIFF', HOUR, t.submittedAt, t.approvedAt)) " +
            "FROM Timesheet t WHERE t.status = 'APPROVED'")
    Double getAverageApprovalTimeInHours();

    // ========== SEARCH QUERIES ==========

    /**
     * Search timesheets by contract or consultant
     */
    @Query("SELECT t FROM Timesheet t WHERE " +
           "LOWER(t.contract.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "t.consultantId = :consultantId")
    List<Timesheet> searchTimesheets(@Param("search") String search, 
                                     @Param("consultantId") Long consultantId);
}