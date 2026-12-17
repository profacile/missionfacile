package be.smc.education.profacile.consultingservice.core.repository;

import be.smc.education.profacile.consultingservice.core.entity.Contract;
import be.smc.education.profacile.consultingservice.core.entity.Invoice;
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
 * Repository for Invoice entity
 */
@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, UUID>, 
                                           JpaSpecificationExecutor<Invoice> {

    // ========== BASIC QUERIES ==========

    /**
     * Find invoice by invoice number
     */
    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    /**
     * Check if invoice number exists
     */
    boolean existsByInvoiceNumber(String invoiceNumber);

    // ========== CONTRACT QUERIES ==========

    /**
     * Find invoices by contract
     */
    List<Invoice> findByContract(Contract contract);

    /**
     * Find invoices by contract with pagination
     */
    Page<Invoice> findByContract(Contract contract, Pageable pageable);

    /**
     * Find invoices by contract ID
     */
    List<Invoice> findByContractId(UUID contractId);

    /**
     * Count invoices by contract
     */
    Long countByContract(Contract contract);

    // ========== TIMESHEET QUERIES ==========

    /**
     * Find invoice by timesheet
     */
    Optional<Invoice> findByTimesheet(Timesheet timesheet);

    /**
     * Check if timesheet has invoice
     */
    boolean existsByTimesheet(Timesheet timesheet);

    // ========== CONSULTANT QUERIES ==========

    /**
     * Find invoices by consultant
     */
    List<Invoice> findByConsultantId(Long consultantId);

    /**
     * Find invoices by consultant with pagination
     */
    Page<Invoice> findByConsultantId(UUID consultantId, Pageable pageable);

    /**
     * Count invoices by consultant
     */
    Long countByConsultantId(UUID consultantId);

    // ========== COMPANY QUERIES ==========

    /**
     * Find invoices by company
     */
    List<Invoice> findByCompanyId(UUID companyId);

    /**
     * Find invoices by company with pagination
     */
    Page<Invoice> findByCompanyId(UUID companyId, Pageable pageable);

    /**
     * Count invoices by company
     */
    Long countByCompanyId(UUID companyId);

    // ========== STATUS QUERIES ==========

    /**
     * Find invoices by status
     */
    List<Invoice> findByStatus(String status);

    /**
     * Find invoices by consultant and status
     */
    List<Invoice> findByConsultantIdAndStatus(UUID consultantId, String status);

    /**
     * Count invoices by status
     */
    Long countByStatus(String status);

    /**
     * Find overdue invoices
     */
    @Query("SELECT i FROM Invoice i WHERE i.status = 'SENT' " +
           "AND i.dueDate < :today")
    List<Invoice> findOverdueInvoices(@Param("today") LocalDate today);

    /**
     * Find unpaid invoices
     */
    @Query("SELECT i FROM Invoice i WHERE i.status IN ('SENT', 'OVERDUE')")
    List<Invoice> findUnpaidInvoices();

    // ========== DATE QUERIES ==========

    /**
     * Find invoices by invoice date range
     */
    @Query("SELECT i FROM Invoice i WHERE i.invoiceDate BETWEEN :startDate AND :endDate")
    List<Invoice> findByInvoiceDateBetween(@Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);

    /**
     * Find invoices by due date
     */
    List<Invoice> findByDueDate(LocalDate dueDate);

    /**
     * Find invoices created after date
     */
    List<Invoice> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Count invoices created after date
     */
    Long countByCreatedAtAfter(LocalDateTime date);

    // ========== PAYMENT QUERIES ==========

    /**
     * Find paid invoices
     */
    @Query("SELECT i FROM Invoice i WHERE i.status = 'PAID'")
    List<Invoice> findPaidInvoices();

    /**
     * Find invoices paid in period
     */
    @Query("SELECT i FROM Invoice i WHERE i.paidAt BETWEEN :startDate AND :endDate")
    List<Invoice> findInvoicesPaidInPeriod(@Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate);

    // ========== STATISTICS QUERIES ==========

    /**
     * Get total invoiced amount by consultant
     */
    @Query("SELECT SUM(i.totalAmount) FROM Invoice i " +
           "WHERE i.consultantId = :consultantId")
    Optional<java.math.BigDecimal> getTotalInvoicedByConsultant(@Param("consultantId") UUID consultantId);

    /**
     * Get total paid amount by consultant
     */
    @Query("SELECT SUM(i.paidAmount) FROM Invoice i " +
           "WHERE i.consultantId = :consultantId AND i.status = 'PAID'")
    Optional<java.math.BigDecimal> getTotalPaidToConsultant(@Param("consultantId") UUID consultantId);

    /**
     * Get outstanding amount by company
     */
    @Query("SELECT SUM(i.totalAmount - i.paidAmount) FROM Invoice i " +
           "WHERE i.companyId = :companyId AND i.status IN ('SENT', 'OVERDUE')")
    Optional<java.math.BigDecimal> getOutstandingAmountByCompany(@Param("companyId") UUID companyId);

    /**
     * Get average payment delay in days
     */
    @Query("SELECT AVG(DATEDIFF(i.paidAt, i.dueDate)) FROM Invoice i " +
           "WHERE i.status = 'PAID' AND i.paidAt > i.dueDate")
    Double getAveragePaymentDelayInDays();

    /**
     * Get invoice count by month
     */
    @Query("SELECT YEAR(i.invoiceDate), MONTH(i.invoiceDate), COUNT(i) " +
           "FROM Invoice i GROUP BY YEAR(i.invoiceDate), MONTH(i.invoiceDate)")
    List<Object[]> getInvoiceCountByMonth();

    // ========== SEARCH QUERIES ==========

    /**
     * Search invoices by invoice number or company name
     */
    @Query("SELECT i FROM Invoice i WHERE " +
           "LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(i.companyName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(i.consultantName) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Invoice> fullTextSearch(@Param("search") String search, Pageable pageable);
}