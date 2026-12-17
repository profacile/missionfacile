package be.smc.education.profacile.consultingservice.core.service;

import be.smc.education.profacile.consultingservice.core.entity.Invoice;
import be.smc.education.profacile.consultingservice.core.entity.InvoiceLineItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing invoices
 */
public interface InvoiceService {

    // ========================================
    // CRUD OPERATIONS
    // ========================================

    /**
     * Create a new invoice
     */
    Invoice createInvoice(UUID contractId, UUID timesheetId, LocalDate invoiceDate, LocalDate dueDate);

    /**
     * Update invoice
     */
    Invoice updateInvoice(UUID invoiceId, Invoice invoiceData);

    /**
     * Get invoice by ID
     */
    Optional<Invoice> getInvoiceById(UUID invoiceId);

    /**
     * Get invoice by invoice number
     */
    Optional<Invoice> getInvoiceByNumber(String invoiceNumber);

    /**
     * Delete invoice
     */
    void deleteInvoice(UUID invoiceId);

    // ========================================
    // LINE ITEMS MANAGEMENT
    // ========================================

    /**
     * Add line item to invoice
     */
    Invoice addLineItem(UUID invoiceId, String description, BigDecimal quantity,
                        String unit, BigDecimal unitPrice);

    /**
     * Remove line item from invoice
     */
    Invoice removeLineItem(UUID invoiceId, UUID lineItemId);

    /**
     * Update line item
     */
    Invoice updateLineItem(UUID invoiceId, UUID lineItemId, InvoiceLineItem lineItemData);

    /**
     * Recalculate invoice totals
     */
    Invoice recalculateTotals(UUID invoiceId);

    // ========================================
    // INVOICE LIFECYCLE
    // ========================================

    /**
     * Send invoice to company
     */
    Invoice sendInvoice(UUID invoiceId, String email);

    /**
     * Mark invoice as paid
     */
    Invoice markAsPaid(UUID invoiceId, BigDecimal amount, String paymentReference, String paymentMethod);

    /**
     * Cancel invoice
     */
    Invoice cancelInvoice(UUID invoiceId);

    /**
     * Generate PDF for invoice
     */
    String generateInvoicePdf(UUID invoiceId);

    // ========================================
    // SEARCH & RETRIEVAL
    // ========================================

    /**
     * Get invoices by contract
     */
    Page<Invoice> getInvoicesByContract(UUID contractId, Pageable pageable);

    /**
     * Get invoices by consultant
     */
    Page<Invoice> getInvoicesByConsultant(UUID consultantId, Pageable pageable);

    /**
     * Get invoices by company
     */
    Page<Invoice> getInvoicesByCompany(UUID companyId, Pageable pageable);

    /**
     * Get invoices by status
     */
    List<Invoice> getInvoicesByStatus(String status);

    /**
     * Get invoices by consultant and status
     */
    List<Invoice> getInvoicesByConsultantAndStatus(UUID consultantId, String status);


    Page <Invoice> getInvoicesByConsultantAndStatus (UUID consultantId, String status, Pageable pageable);

    /**
     * Get overdue invoices
     */
    List<Invoice> getOverdueInvoices();

    /**
     * Get unpaid invoices
     */
    List<Invoice> getUnpaidInvoices();

    /**
     * Get invoices by date range
     */
    List<Invoice> getInvoicesByDateRange(LocalDate startDate, LocalDate endDate);

    /**
     * Full text search
     */
    Page<Invoice> searchInvoices(String searchTerm, Pageable pageable);

    // ========================================
    // STATISTICS
    // ========================================

    /**
     * Get total invoiced amount by consultant
     */
    BigDecimal getTotalInvoicedByConsultant(UUID consultantId);

    /**
     * Get total paid amount to consultant
     */
    BigDecimal getTotalPaidToConsultant(UUID consultantId);

    /**
     * Get outstanding amount by company
     */
    BigDecimal getOutstandingAmountByCompany(UUID companyId);

    /**
     * Get average payment delay
     */
    Double getAveragePaymentDelay();

    /**
     * Count invoices by consultant
     */
    Long countInvoicesByConsultant(UUID consultantId);

    /**
     * Count invoices by company
     */
    Long countInvoicesByCompany(UUID companyId);

    /**
     * Count invoices by status
     */
    Long countInvoicesByStatus(String status);

    // ========================================
    // VALIDATION
    // ========================================

    /**
     * Check if invoice number exists
     */
    boolean invoiceNumberExists(String invoiceNumber);

    /**
     * Check if timesheet has invoice
     */
    boolean timesheetHasInvoice(UUID timesheetId);

    /**
     * Validate invoice can be sent
     */
    boolean canSendInvoice(UUID invoiceId);

    /**
     * Validate invoice can be paid
     */
    boolean canMarkAsPaid(UUID invoiceId);
}