package be.smc.education.profacile.consultingservice.rest.controller;

import be.smc.education.profacile.consultingservice.core.dto.request.*;
import be.smc.education.profacile.consultingservice.core.dto.response.ApiResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.InvoiceResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.PageResponse;
import be.smc.education.profacile.consultingservice.core.entity.Invoice;
import be.smc.education.profacile.consultingservice.core.service.InvoiceService;
import be.smc.education.profacile.consultingservice.rest.mapper.InvoiceMapper;
import be.smc.education.profacile.consultingservice.security.CanAccessResource;
import be.smc.education.profacile.consultingservice.security.IsClient;
import be.smc.education.profacile.consultingservice.security.IsConsultant;
import be.smc.education.profacile.consultingservice.security.SecurityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing invoices
 */
@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Invoices", description = "API for managing consultant invoices")
@SecurityRequirement(name = "bearerAuth")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final SecurityService securityService;
    private final InvoiceMapper invoiceMapper;

    // ========================================
    // INVOICE MANAGEMENT
    // ========================================

    @Operation(summary = "Create a new invoice")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Invoice created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Not authenticated")
    })
    @PostMapping
    @IsConsultant
    public ResponseEntity<ApiResponse<InvoiceResponse>> createInvoice(
            @Valid @RequestBody CreateInvoiceRequest request,
            Authentication authentication) {

        log.info("Creating invoice for contract: {}", request.getContractId());

        Invoice invoice = invoiceService.createInvoice(
                request.getContractId(),
                request.getTimesheetId(),
                request.getInvoiceDate(),
                request.getDueDate()
        );

        // Update additional fields if provided
        if (request.getNotes() != null || request.getTerms() != null) {
            Invoice updateData = invoiceMapper.toEntity(request);
            invoice = invoiceService.updateInvoice(invoice.getId(), updateData);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(invoiceMapper.toResponse(invoice),
                        "Invoice created successfully"));
    }

    @Operation(summary = "Get invoice by ID")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Invoice found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Invoice not found")
    })
    @GetMapping("/{invoiceId}")
    @CanAccessResource
    public ResponseEntity<ApiResponse<InvoiceResponse>> getInvoiceById(@PathVariable UUID invoiceId) {

        log.debug("Fetching invoice by ID: {}", invoiceId);

        return invoiceService.getInvoiceById(invoiceId)
                .map(invoice -> ResponseEntity.ok(ApiResponse.success(invoiceMapper.toResponse(invoice))))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Get invoice by invoice number")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Invoice found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Invoice not found")
    })
    @GetMapping("/number/{invoiceNumber}")
    public ResponseEntity<ApiResponse<InvoiceResponse>> getInvoiceByNumber(@PathVariable String invoiceNumber) {

        log.debug("Fetching invoice by number: {}", invoiceNumber);

        return invoiceService.getInvoiceByNumber(invoiceNumber)
                .map(invoice -> ResponseEntity.ok(ApiResponse.success(invoiceMapper.toResponse(invoice))))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Update an invoice")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Invoice updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PutMapping("/{invoiceId}")
    @IsConsultant
    public ResponseEntity<ApiResponse<InvoiceResponse>> updateInvoice(
            @PathVariable UUID invoiceId,
            @Valid @RequestBody UpdateInvoiceRequest request,
            Authentication authentication) {

        log.info("Updating invoice: {}", invoiceId);

        Invoice existingInvoice = invoiceService.getInvoiceById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        Invoice updatedInvoice = invoiceMapper.updateEntity(existingInvoice, request);
        Invoice result = invoiceService.updateInvoice(invoiceId, updatedInvoice);

        return ResponseEntity.ok(ApiResponse.success(invoiceMapper.toResponse(result),
                "Invoice updated successfully"));
    }

    @Operation(summary = "Delete an invoice")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Invoice deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @DeleteMapping("/{invoiceId}")
    @IsConsultant
    public ResponseEntity<ApiResponse<Void>> deleteInvoice(
            @PathVariable UUID invoiceId,
            Authentication authentication) {

        log.info("Deleting invoice: {}", invoiceId);

        invoiceService.deleteInvoice(invoiceId);

        return ResponseEntity.ok(ApiResponse.success(null, "Invoice deleted successfully"));
    }

    // ========================================
    // LINE ITEMS MANAGEMENT
    // ========================================

    @Operation(summary = "Add line item to invoice")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Line item added"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{invoiceId}/line-items")
    @IsConsultant
    public ResponseEntity<ApiResponse<InvoiceResponse>> addLineItem(
            @PathVariable UUID invoiceId,
            @Valid @RequestBody AddLineItemRequest request,
            Authentication authentication) {

        log.info("Adding line item to invoice: {}", invoiceId);

        Invoice updatedInvoice = invoiceService.addLineItem(
                invoiceId,
                request.getDescription(),
                request.getQuantity(),
                request.getUnit(),
                request.getUnitPrice()
        );

        return ResponseEntity.ok(ApiResponse.success(invoiceMapper.toResponse(updatedInvoice),
                "Line item added successfully"));
    }

    @Operation(summary = "Remove line item from invoice")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Line item removed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @DeleteMapping("/{invoiceId}/line-items/{lineItemId}")
    @IsConsultant
    public ResponseEntity<ApiResponse<InvoiceResponse>> removeLineItem(
            @PathVariable UUID invoiceId,
            @PathVariable UUID lineItemId,
            Authentication authentication) {

        log.info("Removing line item {} from invoice: {}", lineItemId, invoiceId);

        Invoice updatedInvoice = invoiceService.removeLineItem(invoiceId, lineItemId);

        return ResponseEntity.ok(ApiResponse.success(invoiceMapper.toResponse(updatedInvoice),
                "Line item removed successfully"));
    }

    @Operation(summary = "Recalculate invoice totals")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Totals recalculated")
    })
    @PostMapping("/{invoiceId}/recalculate")
    @IsConsultant
    public ResponseEntity<ApiResponse<InvoiceResponse>> recalculateTotals(
            @PathVariable UUID invoiceId,
            Authentication authentication) {

        log.info("Recalculating totals for invoice: {}", invoiceId);

        Invoice updatedInvoice = invoiceService.recalculateTotals(invoiceId);

        return ResponseEntity.ok(ApiResponse.success(invoiceMapper.toResponse(updatedInvoice),
                "Totals recalculated successfully"));
    }

    // ========================================
    // INVOICE LIFECYCLE
    // ========================================

    @Operation(summary = "Send invoice to client")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Invoice sent"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{invoiceId}/send")
    @IsConsultant
    public ResponseEntity<ApiResponse<InvoiceResponse>> sendInvoice(
            @PathVariable UUID invoiceId,
            @Valid @RequestBody SendInvoiceRequest request,
            Authentication authentication) {

        log.info("Sending invoice: {}", invoiceId);

        Invoice sentInvoice = invoiceService.sendInvoice(invoiceId, request.getEmail());

        return ResponseEntity.ok(ApiResponse.success(invoiceMapper.toResponse(sentInvoice),
                "Invoice sent successfully"));
    }

    @Operation(summary = "Mark invoice as paid")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Invoice marked as paid"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{invoiceId}/mark-paid")
    @IsClient
    public ResponseEntity<ApiResponse<InvoiceResponse>> markAsPaid(
            @PathVariable UUID invoiceId,
            @Valid @RequestBody MarkAsPaidRequest request,
            Authentication authentication) {

        log.info("Marking invoice as paid: {}", invoiceId);

        Invoice paidInvoice = invoiceService.markAsPaid(
                invoiceId,
                request.getAmount(),
                request.getPaymentReference(),
                request.getPaymentMethod()
        );

        return ResponseEntity.ok(ApiResponse.success(invoiceMapper.toResponse(paidInvoice),
                "Invoice marked as paid successfully"));
    }

    @Operation(summary = "Cancel invoice")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Invoice cancelled"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{invoiceId}/cancel")
    @CanAccessResource
    public ResponseEntity<ApiResponse<InvoiceResponse>> cancelInvoice(
            @PathVariable UUID invoiceId,
            Authentication authentication) {

        log.info("Cancelling invoice: {}", invoiceId);

        Invoice cancelledInvoice = invoiceService.cancelInvoice(invoiceId);

        return ResponseEntity.ok(ApiResponse.success(invoiceMapper.toResponse(cancelledInvoice),
                "Invoice cancelled successfully"));
    }

    @Operation(summary = "Generate PDF for invoice")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "PDF generated")
    })
    @PostMapping("/{invoiceId}/generate-pdf")
    @CanAccessResource
    public ResponseEntity<ApiResponse<String>> generatePdf(
            @PathVariable UUID invoiceId,
            Authentication authentication) {

        log.info("Generating PDF for invoice: {}", invoiceId);

        String pdfUrl = invoiceService.generateInvoicePdf(invoiceId);

        return ResponseEntity.ok(ApiResponse.success(pdfUrl, "PDF generated successfully"));
    }

    // ========================================
    // QUERIES
    // ========================================

    @Operation(summary = "Get my invoices (consultant)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Invoices retrieved")
    })
    @GetMapping("/my-invoices")
    @IsConsultant
    public ResponseEntity<ApiResponse<PageResponse<InvoiceResponse>>> getMyInvoices(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "invoiceDate") String sort,
            @RequestParam(defaultValue = "desc") String direction,
            Authentication authentication) {

        log.debug("Fetching consultant invoices");

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        Page<Invoice> results;
        if (status != null) {
            results = invoiceService.getInvoicesByConsultantAndStatus(consultantId, status, pageable);
        } else {
            results = invoiceService.getInvoicesByConsultant(consultantId, pageable);
        }

        PageResponse<InvoiceResponse> response = PageResponse.<InvoiceResponse>builder()
                .content(invoiceMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get invoices for company (client)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Invoices retrieved")
    })
    @GetMapping("/company-invoices")
    @IsClient
    public ResponseEntity<ApiResponse<PageResponse<InvoiceResponse>>> getCompanyInvoices(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        log.debug("Fetching company invoices");

        String currentUserId = securityService.getCurrentUserId();
        UUID companyId = UUID.fromString(currentUserId);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "invoiceDate"));

        Page<Invoice> results = invoiceService.getInvoicesByCompany(companyId, pageable);

        PageResponse<InvoiceResponse> response = PageResponse.<InvoiceResponse>builder()
                .content(invoiceMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get invoices for contract")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Invoices retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @GetMapping("/contract/{contractId}")
    @CanAccessResource
    public ResponseEntity<ApiResponse<PageResponse<InvoiceResponse>>> getInvoicesForContract(
            @PathVariable UUID contractId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        log.debug("Fetching invoices for contract: {}", contractId);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "invoiceDate"));
        Page<Invoice> results = invoiceService.getInvoicesByContract(contractId, pageable);

        PageResponse<InvoiceResponse> response = PageResponse.<InvoiceResponse>builder()
                .content(invoiceMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get overdue invoices")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Overdue invoices retrieved")
    })
    @GetMapping("/overdue")
    @IsClient
    public ResponseEntity<ApiResponse<List<InvoiceResponse>>> getOverdueInvoices(
            Authentication authentication) {

        log.debug("Fetching overdue invoices");

        List<InvoiceResponse> overdueInvoices = invoiceMapper.toResponseList(
                invoiceService.getOverdueInvoices());

        return ResponseEntity.ok(ApiResponse.success(overdueInvoices));
    }

    @Operation(summary = "Get unpaid invoices")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Unpaid invoices retrieved")
    })
    @GetMapping("/unpaid")
    @IsClient
    public ResponseEntity<ApiResponse<List<InvoiceResponse>>> getUnpaidInvoices(
            Authentication authentication) {

        log.debug("Fetching unpaid invoices");

        List<InvoiceResponse> unpaidInvoices = invoiceMapper.toResponseList(
                invoiceService.getUnpaidInvoices());

        return ResponseEntity.ok(ApiResponse.success(unpaidInvoices));
    }

    @Operation(summary = "Get invoices by date range")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Invoices retrieved")
    })
    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<InvoiceResponse>>> getInvoicesByDateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            Authentication authentication) {

        log.debug("Fetching invoices from {} to {}", startDate, endDate);

        List<InvoiceResponse> invoices = invoiceMapper.toResponseList(
                invoiceService.getInvoicesByDateRange(startDate, endDate));

        return ResponseEntity.ok(ApiResponse.success(invoices));
    }

    @Operation(summary = "Search invoices")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Search results")
    })
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<InvoiceResponse>>> searchInvoices(
            @RequestParam String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        log.debug("Searching invoices with term: {}", searchTerm);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "invoiceDate"));
        Page<Invoice> results = invoiceService.searchInvoices(searchTerm, pageable);

        PageResponse<InvoiceResponse> response = PageResponse.<InvoiceResponse>builder()
                .content(invoiceMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // ========================================
    // STATISTICS
    // ========================================

    @Operation(summary = "Get my invoice statistics (consultant)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Statistics retrieved")
    })
    @GetMapping("/my-stats")
    @IsConsultant
    public ResponseEntity<ApiResponse<InvoiceStatisticsResponse>> getMyInvoiceStats(
            Authentication authentication) {

        log.debug("Fetching invoice statistics for consultant");

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        BigDecimal totalInvoiced = invoiceService.getTotalInvoicedByConsultant(consultantId);
        BigDecimal totalPaid = invoiceService.getTotalPaidToConsultant(consultantId);
        Long invoiceCount = invoiceService.countInvoicesByConsultant(consultantId);

        InvoiceStatisticsResponse stats = InvoiceStatisticsResponse.builder()
                .consultantId(consultantId)
                .totalInvoiced(totalInvoiced)
                .totalPaid(totalPaid)
                .totalOutstanding(totalInvoiced.subtract(totalPaid))
                .invoiceCount(invoiceCount)
                .build();

        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @Operation(summary = "Get company outstanding amount")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Outstanding amount retrieved")
    })
    @GetMapping("/company-outstanding")
    @IsClient
    public ResponseEntity<ApiResponse<BigDecimal>> getCompanyOutstanding(
            Authentication authentication) {

        log.debug("Fetching company outstanding amount");

        String currentUserId = securityService.getCurrentUserId();
        UUID companyId = UUID.fromString(currentUserId);

        BigDecimal outstanding = invoiceService.getOutstandingAmountByCompany(companyId);

        return ResponseEntity.ok(ApiResponse.success(outstanding));
    }

    @Operation(summary = "Get average payment delay")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Average payment delay retrieved")
    })
    @GetMapping("/average-payment-delay")
    public ResponseEntity<ApiResponse<Double>> getAveragePaymentDelay() {

        log.debug("Fetching average payment delay");

        Double averageDelay = invoiceService.getAveragePaymentDelay();

        return ResponseEntity.ok(ApiResponse.success(averageDelay));
    }

    // ========================================
    // PRIVATE UTILITIES
    // ========================================

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class InvoiceStatisticsResponse {
        private UUID consultantId;
        private BigDecimal totalInvoiced;
        private BigDecimal totalPaid;
        private BigDecimal totalOutstanding;
        private Long invoiceCount;
    }
}