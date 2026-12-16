package be.smc.education.profacile.consultingservice.rest.controller;


import be.smc.education.profacile.consultingservice.core.dto.records.TimesheetSummary;
import be.smc.education.profacile.consultingservice.core.dto.request.ApproveTimesheetRequest;
import be.smc.education.profacile.consultingservice.core.dto.request.CreateTimesheetRequest;
import be.smc.education.profacile.consultingservice.core.dto.request.RejectTimesheetRequest;
import be.smc.education.profacile.consultingservice.core.dto.request.UpdateTimesheetRequest;
import be.smc.education.profacile.consultingservice.core.dto.response.ApiResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.PageResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.TimesheetResponse;
import be.smc.education.profacile.consultingservice.core.dto.response.TimesheetSummaryResponse;
import be.smc.education.profacile.consultingservice.core.entity.Timesheet;
import be.smc.education.profacile.consultingservice.core.entity.enums.TimesheetStatus;
import be.smc.education.profacile.consultingservice.core.service.TimesheetService;
import be.smc.education.profacile.consultingservice.core.service.impl.TimesheetServiceImpl;
import be.smc.education.profacile.consultingservice.rest.mapper.TimesheetMapper;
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

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing consultant timesheets
 */
@RestController
@RequestMapping("/api/timesheets")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Timesheets", description = "API for managing consultant timesheets")
@SecurityRequirement(name = "bearerAuth")
public class TimesheetController {

    private final TimesheetService timesheetService;
    private final SecurityService securityService;
    private final TimesheetMapper timesheetMapper;

    // ========================================
    // TIMESHEET MANAGEMENT
    // ========================================

    @Operation(summary = "Create a new timesheet")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Timesheet created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Not authenticated")
    })
    @PostMapping
    @IsConsultant
    public ResponseEntity<ApiResponse<TimesheetResponse>> createTimesheet(
            @Valid @RequestBody CreateTimesheetRequest request,
            Authentication authentication) {

        log.info("Creating timesheet for contract: {}", request.getContractId());

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        Timesheet timesheet = timesheetMapper.toEntity(request);
        Timesheet createdTimesheet = timesheetService.createTimesheet(timesheet, consultantId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(timesheetMapper.toResponse(createdTimesheet),
                        "Timesheet created successfully"));
    }

    @Operation(summary = "Get timesheet by ID")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Timesheet found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Timesheet not found")
    })
    @GetMapping("/{timesheetId}")
    @CanAccessResource
    public ResponseEntity<ApiResponse<TimesheetResponse>> getTimesheetById(@PathVariable UUID timesheetId) {

        log.debug("Fetching timesheet by ID: {}", timesheetId);

        return timesheetService.getTimesheetById(timesheetId)
                .map(timesheet -> ResponseEntity.ok(ApiResponse.success(timesheetMapper.toResponse(timesheet))))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Update a timesheet")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Timesheet updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PutMapping("/{timesheetId}")
    @IsConsultant
    public ResponseEntity<ApiResponse<TimesheetResponse>> updateTimesheet(
            @PathVariable UUID timesheetId,
            @Valid @RequestBody UpdateTimesheetRequest request,
            Authentication authentication) {

        log.info("Updating timesheet: {}", timesheetId);

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        Timesheet existingTimesheet = timesheetService.getTimesheetById(timesheetId)
                .orElseThrow(() -> new RuntimeException("Timesheet not found"));

        Timesheet updatedTimesheet = timesheetMapper.updateEntity(existingTimesheet, request);

        Timesheet result = timesheetService.updateTimesheet(timesheetId, updatedTimesheet, consultantId);

        return ResponseEntity.ok(ApiResponse.success(timesheetMapper.toResponse(result),
                "Timesheet updated successfully"));
    }

    @Operation(summary = "Delete a timesheet")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Timesheet deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @DeleteMapping("/{timesheetId}")
    @IsConsultant
    public ResponseEntity<ApiResponse<Void>> deleteTimesheet(
            @PathVariable UUID timesheetId,
            Authentication authentication) {

        log.info("Deleting timesheet: {}", timesheetId);

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        timesheetService.deleteTimesheet(timesheetId, consultantId);

        return ResponseEntity.ok(ApiResponse.success(null, "Timesheet deleted successfully"));
    }

    // ========================================
    // TIMESHEET WORKFLOW
    // ========================================

    @Operation(summary = "Submit timesheet for approval")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Timesheet submitted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{timesheetId}/submit")
    @IsConsultant
    public ResponseEntity<ApiResponse<TimesheetResponse>> submitTimesheet(
            @PathVariable UUID timesheetId,
            Authentication authentication) {

        log.info("Submitting timesheet: {}", timesheetId);

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        Timesheet submittedTimesheet = timesheetService.submitTimesheet(timesheetId, consultantId);

        return ResponseEntity.ok(ApiResponse.success(timesheetMapper.toResponse(submittedTimesheet),
                "Timesheet submitted successfully"));
    }

    @Operation(summary = "Approve timesheet (client)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Timesheet approved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{timesheetId}/approve")
    @IsClient
    public ResponseEntity<ApiResponse<TimesheetResponse>> approveTimesheet(
            @PathVariable UUID timesheetId,
            @Valid @RequestBody ApproveTimesheetRequest request,
            Authentication authentication) {

        log.info("Approving timesheet: {}", timesheetId);

        String currentUserId = securityService.getCurrentUserId();
        UUID clientId = UUID.fromString(currentUserId);

        Timesheet approvedTimesheet = timesheetService.approveTimesheet(
                timesheetId, clientId, request.getComments());

        return ResponseEntity.ok(ApiResponse.success(timesheetMapper.toResponse(approvedTimesheet),
                "Timesheet approved successfully"));
    }

    @Operation(summary = "Reject timesheet (client)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Timesheet rejected"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping("/{timesheetId}/reject")
    @IsClient
    public ResponseEntity<ApiResponse<TimesheetResponse>> rejectTimesheet(
            @PathVariable UUID timesheetId,
            @Valid @RequestBody RejectTimesheetRequest request,
            Authentication authentication) {

        log.info("Rejecting timesheet: {}", timesheetId);

        String currentUserId = securityService.getCurrentUserId();
        UUID clientId = UUID.fromString(currentUserId);

        Timesheet rejectedTimesheet = timesheetService.rejectTimesheet(
                timesheetId, clientId, request.getReason());

        return ResponseEntity.ok(ApiResponse.success(timesheetMapper.toResponse(rejectedTimesheet),
                "Timesheet rejected successfully"));
    }

    // ========================================
    // QUERIES
    // ========================================

    @Operation(summary = "Get my timesheets (consultant)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Timesheets retrieved")
    })
    @GetMapping("/my-timesheets")
    @IsConsultant
    public ResponseEntity<ApiResponse<PageResponse<TimesheetResponse>>> getMyTimesheets(
            @RequestParam(required = false) TimesheetStatus status,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "periodStart") String sort,
            @RequestParam(defaultValue = "desc") String direction,
            Authentication authentication) {

        log.debug("Fetching consultant timesheets");

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        Page<Timesheet> results = timesheetService.getConsultantTimesheets(
                consultantId, status, startDate, endDate, pageable);

        PageResponse<TimesheetResponse> response = PageResponse.<TimesheetResponse>builder()
                .content(timesheetMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get timesheets pending approval (client)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Timesheets retrieved")
    })
    @GetMapping("/pending-approval")
    @IsClient
    public ResponseEntity<ApiResponse<PageResponse<TimesheetResponse>>> getPendingApproval(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        log.debug("Fetching timesheets pending approval");

        String currentUserId = securityService.getCurrentUserId();
        UUID clientId = UUID.fromString(currentUserId);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "submittedAt"));
        Page<Timesheet> results = timesheetService.getTimesheetsPendingApproval(clientId, pageable);

        PageResponse<TimesheetResponse> response = PageResponse.<TimesheetResponse>builder()
                .content(timesheetMapper.toResponseList(results.getContent()))
                .page(results.getNumber())
                .size(results.getSize())
                .totalElements(results.getTotalElements())
                .totalPages(results.getTotalPages())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get timesheets for contract")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Timesheets retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @GetMapping("/contract/{contractId}")
    @CanAccessResource
    public ResponseEntity<ApiResponse<List<TimesheetResponse>>> getTimesheetsForContract(
            @PathVariable UUID contractId,
            Authentication authentication) {

        log.debug("Fetching timesheets for contract: {}", contractId);

        List<TimesheetResponse> timesheets = timesheetMapper.toResponseList(
                timesheetService.getTimesheetsForContract(contractId));

        return ResponseEntity.ok(ApiResponse.success(timesheets));
    }

    // ========================================
    // STATISTICS AND SUMMARIES
    // ========================================

    @Operation(summary = "Get timesheet summary for period")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Summary retrieved")
    })
    @GetMapping("/summary")
    @IsConsultant
    public ResponseEntity<ApiResponse<TimesheetSummaryResponse>> getTimesheetSummary(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            Authentication authentication) {

        log.debug("Fetching timesheet summary from {} to {}", startDate, endDate);

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        TimesheetServiceImpl.TimesheetSummary summary = timesheetService.getTimesheetSummary(consultantId, startDate, endDate);
        TimesheetSummaryResponse response = mapSummaryToResponse(summary);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get monthly timesheet summary")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Monthly summary retrieved")
    })
    @GetMapping("/summary/monthly")
    @IsConsultant
    public ResponseEntity<ApiResponse<TimesheetSummaryResponse>> getMonthlyTimesheetSummary(
            @RequestParam int year,
            @RequestParam int month,
            Authentication authentication) {

        log.debug("Fetching monthly timesheet summary for {}-{}", year, month);

        String currentUserId = securityService.getCurrentUserId();
        UUID consultantId = UUID.fromString(currentUserId);

        TimesheetSummary summary = timesheetService.getMonthlyTimesheetSummary(consultantId, year, month);
        TimesheetSummaryResponse response = mapSummaryToResponse(summary);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // ========================================
    // PRIVATE UTILITIES
    // ========================================

    private TimesheetSummaryResponse mapSummaryToResponse(TimesheetSummary summary) {
        return TimesheetSummaryResponse.builder()
                .consultantId(summary.consultantId())
                .periodStart(summary.periodStart())
                .periodEnd(summary.periodEnd())
                .totalHours(summary.totalHours())
                .totalDays(summary.totalDays())
                .billableHours(summary.billableHours())
                .nonBillableHours(summary.nonBillableHours())
                .approvedHours(summary.approvedHours())
                .pendingHours(summary.pendingHours())
                .rejectedHours(summary.rejectedHours())
                .totalAmount(summary.totalAmount())
                .approvedAmount(summary.approvedAmount())
                .pendingAmount(summary.pendingAmount())
                .timesheetCount(summary.timesheetCount())
                .build();
    }
}