package be.smc.education.profacile.consultingservice.core.service.impl;

import be.smc.education.profacile.consultingservice.core.entity.Contract;
import be.smc.education.profacile.consultingservice.core.entity.Invoice;
import be.smc.education.profacile.consultingservice.core.entity.InvoiceLineItem;
import be.smc.education.profacile.consultingservice.core.entity.Timesheet;
import be.smc.education.profacile.consultingservice.core.exception.InvoiceNotFoundException;
import be.smc.education.profacile.consultingservice.core.exception.InvoiceValidationException;
import be.smc.education.profacile.consultingservice.core.exception.ContractNotFoundException;
import be.smc.education.profacile.consultingservice.core.exception.TimesheetNotFoundException;
import be.smc.education.profacile.consultingservice.core.repository.ContractRepository;
import be.smc.education.profacile.consultingservice.core.repository.InvoiceRepository;
import be.smc.education.profacile.consultingservice.core.repository.TimesheetRepository;
import be.smc.education.profacile.consultingservice.core.service.InvoiceService;
import be.smc.education.profacile.consultingservice.core.service.client.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of InvoiceService
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ContractRepository contractRepository;
    private final TimesheetRepository timesheetRepository;
    private final NotificationService notificationService;

    // ========================================
    // CRUD OPERATIONS
    // ========================================

    @Override
    public Invoice createInvoice(UUID contractId, UUID timesheetId, LocalDate invoiceDate, LocalDate dueDate) {
        log.info("Creating invoice for contract: {}, timesheet: {}", contractId, timesheetId);

        // Validate contract exists
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));

        // Validate timesheet if provided
        Timesheet timesheet = null;
        if (timesheetId != null) {
            timesheet = timesheetRepository.findById(timesheetId)
                    .orElseThrow(() -> new TimesheetNotFoundException("Timesheet not found: " + timesheetId));

            // Check if timesheet already has invoice
            if (invoiceRepository.existsByTimesheet(timesheet)) {
                throw new InvoiceValidationException("Timesheet already has an invoice");
            }
        }

        // Create invoice
        Invoice invoice = Invoice.builder()
                .contract(contract)
                .timesheet(timesheet)
                .consultantId(contract.getConsultantId())
                .consultantName(contract.getConsultantName())
                .companyId(contract.getCompanyId())
                .companyName(contract.getCompanyName())
                .invoiceDate(invoiceDate != null ? invoiceDate : LocalDate.now())
                .dueDate(dueDate != null ? dueDate : LocalDate.now().plusDays(30))
                .status("DRAFT")
                .build();

        Invoice savedInvoice = invoiceRepository.save(invoice);

        log.info("Invoice created: {}", savedInvoice.getId());
        return savedInvoice;
    }

    @Override
    public Invoice updateInvoice(UUID invoiceId, Invoice invoiceData) {
        log.info("Updating invoice: {}", invoiceId);

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + invoiceId));

        // Can only update draft invoices
        if (!"DRAFT".equals(invoice.getStatus())) {
            throw new InvoiceValidationException("Can only update draft invoices");
        }

        // Update fields
        if (invoiceData.getInvoiceDate() != null) {
            invoice.setInvoiceDate(invoiceData.getInvoiceDate());
        }
        if (invoiceData.getDueDate() != null) {
            invoice.setDueDate(invoiceData.getDueDate());
        }
        if (invoiceData.getNotes() != null) {
            invoice.setNotes(invoiceData.getNotes());
        }
        if (invoiceData.getTerms() != null) {
            invoice.setTerms(invoiceData.getTerms());
        }

        Invoice savedInvoice = invoiceRepository.save(invoice);

        log.info("Invoice updated: {}", invoiceId);
        return savedInvoice;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Invoice> getInvoiceById(UUID invoiceId) {
        return invoiceRepository.findById(invoiceId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Invoice> getInvoiceByNumber(String invoiceNumber) {
        return invoiceRepository.findByInvoiceNumber(invoiceNumber);
    }

    @Override
    public void deleteInvoice(UUID invoiceId) {
        log.info("Deleting invoice: {}", invoiceId);

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + invoiceId));

        // Can only delete draft invoices
        if (!"DRAFT".equals(invoice.getStatus())) {
            throw new InvoiceValidationException("Can only delete draft invoices");
        }

        invoiceRepository.delete(invoice);

        log.info("Invoice deleted: {}", invoiceId);
    }

    // ========================================
    // LINE ITEMS MANAGEMENT
    // ========================================

    @Override
    public Invoice addLineItem(UUID invoiceId, String description, BigDecimal quantity, 
                               String unit, BigDecimal unitPrice) {
        log.info("Adding line item to invoice: {}", invoiceId);

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + invoiceId));

        // Can only modify draft invoices
        if (!"DRAFT".equals(invoice.getStatus())) {
            throw new InvoiceValidationException("Can only modify draft invoices");
        }

        // Create line item
        int lineNumber = invoice.getLineItems().size() + 1;
        InvoiceLineItem lineItem = InvoiceLineItem.builder()
                .invoice(invoice)
                .lineNumber(lineNumber)
                .description(description)
                .quantity(quantity)
                .unit(unit)
                .unitPrice(unitPrice)
                .totalPrice(quantity.multiply(unitPrice))
                .build();

        invoice.addLineItem(lineItem);
        Invoice savedInvoice = invoiceRepository.save(invoice);

        log.info("Line item added to invoice: {}", invoiceId);
        return savedInvoice;
    }

    @Override
    public Invoice removeLineItem(UUID invoiceId, UUID lineItemId) {
        log.info("Removing line item {} from invoice: {}", lineItemId, invoiceId);

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + invoiceId));

        // Can only modify draft invoices
        if (!"DRAFT".equals(invoice.getStatus())) {
            throw new InvoiceValidationException("Can only modify draft invoices");
        }

        // Find and remove line item
        InvoiceLineItem lineItemToRemove = invoice.getLineItems().stream()
                .filter(item -> item.getId().equals(lineItemId))
                .findFirst()
                .orElseThrow(() -> new InvoiceValidationException("Line item not found: " + lineItemId));

        invoice.removeLineItem(lineItemToRemove);
        Invoice savedInvoice = invoiceRepository.save(invoice);

        log.info("Line item removed from invoice: {}", invoiceId);
        return savedInvoice;
    }

    @Override
    public Invoice updateLineItem(UUID invoiceId, UUID lineItemId, InvoiceLineItem lineItemData) {
        log.info("Updating line item {} in invoice: {}", lineItemId, invoiceId);

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + invoiceId));

        // Can only modify draft invoices
        if (!"DRAFT".equals(invoice.getStatus())) {
            throw new InvoiceValidationException("Can only modify draft invoices");
        }

        // Find and update line item
        InvoiceLineItem lineItem = invoice.getLineItems().stream()
                .filter(item -> item.getId().equals(lineItemId))
                .findFirst()
                .orElseThrow(() -> new InvoiceValidationException("Line item not found: " + lineItemId));

        if (lineItemData.getDescription() != null) {
            lineItem.setDescription(lineItemData.getDescription());
        }
        if (lineItemData.getQuantity() != null) {
            lineItem.setQuantity(lineItemData.getQuantity());
        }
        if (lineItemData.getUnit() != null) {
            lineItem.setUnit(lineItemData.getUnit());
        }
        if (lineItemData.getUnitPrice() != null) {
            lineItem.setUnitPrice(lineItemData.getUnitPrice());
        }

        lineItem.calculateTotal();
        invoice.recalculateTotals();

        Invoice savedInvoice = invoiceRepository.save(invoice);

        log.info("Line item updated in invoice: {}", invoiceId);
        return savedInvoice;
    }

    @Override
    public Invoice recalculateTotals(UUID invoiceId) {
        log.info("Recalculating totals for invoice: {}", invoiceId);

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + invoiceId));

        invoice.recalculateTotals();
        Invoice savedInvoice = invoiceRepository.save(invoice);

        log.info("Totals recalculated for invoice: {}", invoiceId);
        return savedInvoice;
    }

    // ========================================
    // INVOICE LIFECYCLE
    // ========================================

    @Override
    public Invoice sendInvoice(UUID invoiceId, String email) {
        log.info("Sending invoice: {} to {}", invoiceId, email);

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + invoiceId));

        // Validate can send
        if (!canSendInvoice(invoiceId)) {
            throw new InvoiceValidationException("Invoice cannot be sent");
        }

        // Send invoice
        invoice.send(email);
        Invoice savedInvoice = invoiceRepository.save(invoice);

        // TODO: Send notification
        // notificationService.notifyInvoiceSent(savedInvoice);

        log.info("Invoice sent: {}", invoiceId);
        return savedInvoice;
    }

    @Override
    public Invoice markAsPaid(UUID invoiceId, BigDecimal amount, String paymentReference, String paymentMethod) {
        log.info("Marking invoice as paid: {}", invoiceId);

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + invoiceId));

        // Validate can mark as paid
        if (!canMarkAsPaid(invoiceId)) {
            throw new InvoiceValidationException("Invoice cannot be marked as paid");
        }

        // Mark as paid
        invoice.markAsPaid(amount, paymentReference, paymentMethod);
        Invoice savedInvoice = invoiceRepository.save(invoice);

        // TODO: Send notification
        // notificationService.notifyInvoicePaid(savedInvoice);

        log.info("Invoice marked as paid: {}", invoiceId);
        return savedInvoice;
    }

    @Override
    public Invoice cancelInvoice(UUID invoiceId) {
        log.info("Cancelling invoice: {}", invoiceId);

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + invoiceId));

        invoice.cancel();
        Invoice savedInvoice = invoiceRepository.save(invoice);

        log.info("Invoice cancelled: {}", invoiceId);
        return savedInvoice;
    }

    @Override
    public String generateInvoicePdf(UUID invoiceId) {
        log.info("Generating PDF for invoice: {}", invoiceId);

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + invoiceId));

        // TODO: Implement PDF generation logic using iText or Apache PDFBox
        // For now, return a placeholder URL
        String pdfUrl = "https://storage.example.com/invoices/" + invoice.getInvoiceNumber() + ".pdf";
        invoice.setPdfUrl(pdfUrl);
        invoiceRepository.save(invoice);

        log.info("PDF generated for invoice: {}", invoiceId);
        return pdfUrl;
    }

    // ========================================
    // SEARCH & RETRIEVAL
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public Page<Invoice> getInvoicesByContract(UUID contractId, Pageable pageable) {
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ContractNotFoundException("Contract not found: " + contractId));
        return invoiceRepository.findByContract(contract, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Invoice> getInvoicesByConsultant(UUID consultantId, Pageable pageable) {
        return invoiceRepository.findByConsultantId(consultantId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Invoice> getInvoicesByCompany(UUID companyId, Pageable pageable) {
        return invoiceRepository.findByCompanyId(companyId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Invoice> getInvoicesByStatus(String status) {
        return invoiceRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Invoice> getInvoicesByConsultantAndStatus(UUID consultantId, String status) {
        return invoiceRepository.findByConsultantIdAndStatus(consultantId, status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Invoice> getOverdueInvoices() {
        return invoiceRepository.findOverdueInvoices(LocalDate.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Invoice> getUnpaidInvoices() {
        return invoiceRepository.findUnpaidInvoices();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Invoice> getInvoicesByDateRange(LocalDate startDate, LocalDate endDate) {
        return invoiceRepository.findByInvoiceDateBetween(startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Invoice> searchInvoices(String searchTerm, Pageable pageable) {
        return invoiceRepository.fullTextSearch(searchTerm, pageable);
    }

    // ========================================
    // STATISTICS
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalInvoicedByConsultant(UUID consultantId) {
        return invoiceRepository.getTotalInvoicedByConsultant(consultantId)
                .orElse(BigDecimal.ZERO);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalPaidToConsultant(UUID consultantId) {
        return invoiceRepository.getTotalPaidToConsultant(consultantId)
                .orElse(BigDecimal.ZERO);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getOutstandingAmountByCompany(UUID companyId) {
        return invoiceRepository.getOutstandingAmountByCompany(companyId)
                .orElse(BigDecimal.ZERO);
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAveragePaymentDelay() {
        return invoiceRepository.getAveragePaymentDelayInDays();
    }

    @Override
    @Transactional(readOnly = true)
    public Long countInvoicesByConsultant(UUID consultantId) {
        return invoiceRepository.countByConsultantId(consultantId);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countInvoicesByCompany(UUID companyId) {
        return invoiceRepository.countByCompanyId(companyId);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countInvoicesByStatus(String status) {
        return invoiceRepository.countByStatus(status);
    }

    // ========================================
    // VALIDATION
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public boolean invoiceNumberExists(String invoiceNumber) {
        return invoiceRepository.existsByInvoiceNumber(invoiceNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean timesheetHasInvoice(UUID timesheetId) {
        Timesheet timesheet = timesheetRepository.findById(timesheetId)
                .orElseThrow(() -> new TimesheetNotFoundException("Timesheet not found: " + timesheetId));
        return invoiceRepository.existsByTimesheet(timesheet);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canSendInvoice(UUID invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + invoiceId));

        return "DRAFT".equals(invoice.getStatus()) && 
               !invoice.getLineItems().isEmpty() &&
               invoice.getTotalAmount().compareTo(BigDecimal.ZERO) > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canMarkAsPaid(UUID invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + invoiceId));

        return "SENT".equals(invoice.getStatus()) || "OVERDUE".equals(invoice.getStatus());
    }
}