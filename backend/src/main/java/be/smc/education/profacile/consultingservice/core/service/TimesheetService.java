package be.smc.education.profacile.consultingservice.core.service;

import be.smc.education.profacile.consultingservice.core.dto.records.TimesheetSummary;
import be.smc.education.profacile.consultingservice.core.entity.Timesheet;
import be.smc.education.profacile.consultingservice.core.entity.enums.TimesheetStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service interface for Timesheet management operations
 */
public interface TimesheetService {

    // ========================================
    // CRUD OPERATIONS
    // ========================================

    /**
     * Create a new timesheet
     */
    Timesheet createTimesheet(Timesheet timesheet, UUID consultantId);

    /**
     * Update an existing timesheet
     */
    Timesheet updateTimesheet(UUID timesheetId, Timesheet updatedTimesheet, UUID consultantId);

    /**
     * Get timesheet by ID
     */
    Optional<Timesheet> getTimesheetById(UUID timesheetId);

    /**
     * Delete a timesheet
     */
    void deleteTimesheet(UUID timesheetId, UUID consultantId);

    // ========================================
    // WORKFLOW OPERATIONS
    // ========================================

    /**
     * Submit timesheet for approval
     */
    Timesheet submitTimesheet(UUID timesheetId, UUID consultantId);

    /**
     * Approve timesheet
     */
    Timesheet approveTimesheet(UUID timesheetId, UUID clientId, String comments);

    /**
     * Reject timesheet
     */
    Timesheet rejectTimesheet(UUID timesheetId, UUID clientId, String reason);

    // ========================================
    // SEARCH & RETRIEVAL
    // ========================================

    /**
     * Get consultant timesheets with optional filters
     */
    Page<Timesheet> getConsultantTimesheets(UUID consultantId, TimesheetStatus status,
                                            LocalDate startDate, LocalDate endDate,
                                            Pageable pageable);

    /**
     * Get timesheets pending approval for a client
     */
    Page<Timesheet> getTimesheetsPendingApproval(UUID clientId, Pageable pageable);

    /**
     * Get all timesheets for a contract
     */
    List<Timesheet> getTimesheetsForContract(UUID contractId);

    // ========================================
    // STATISTICS
    // ========================================

    /**
     * Get timesheet summary for a period
     */
    TimesheetSummary getTimesheetSummary(UUID consultantId, LocalDate startDate, LocalDate endDate);

    /**
     * Get monthly timesheet summary
     */
    TimesheetSummary getMonthlyTimesheetSummary(UUID consultantId, int year, int month);
}