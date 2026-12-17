package be.smc.education.profacile.consultingservice.core.service.impl;

import be.smc.education.profacile.consultingservice.core.dto.records.TimesheetSummary;
import be.smc.education.profacile.consultingservice.core.entity.Contract;
import be.smc.education.profacile.consultingservice.core.entity.Timesheet;

import be.smc.education.profacile.consultingservice.core.entity.enums.TimesheetStatus;
import be.smc.education.profacile.consultingservice.core.repository.ContractRepository;
import be.smc.education.profacile.consultingservice.core.repository.TimesheetRepository;
import be.smc.education.profacile.consultingservice.core.service.TimesheetService;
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

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TimesheetServiceImpl implements TimesheetService {

    private final TimesheetRepository timesheetRepository;
    private final ContractRepository contractRepository;

    // ========================================
    // CRUD OPERATIONS
    // ========================================

    @Override
    public Timesheet createTimesheet(Timesheet timesheet, UUID consultantId) {
        log.debug("Creating timesheet for consultant: {}", consultantId);

        // Validate contract exists
        Contract contract = contractRepository.findById(timesheet.getContract().getId())
                .orElseThrow(() -> new RuntimeException("Contract not found"));

        // Verify consultant owns this contract
        if (!contract.getConsultantId().equals(consultantId)) {
            throw new RuntimeException("Consultant does not own this contract");
        }

        // Check for duplicate timesheet for same period
        Optional<Timesheet> existing = timesheetRepository.findByContractAndPeriodStartAndPeriodEnd(
                contract, timesheet.getPeriodStart(), timesheet.getPeriodEnd());

        if (existing.isPresent()) {
            throw new RuntimeException("Timesheet already exists for this period");
        }

        timesheet.setConsultantId(consultantId);
        timesheet.setContract(contract);
        timesheet.setStatus("DRAFT");

        return timesheetRepository.save(timesheet);
    }

    @Override
    public Timesheet updateTimesheet(UUID timesheetId, Timesheet updatedTimesheet, UUID consultantId) {
        log.debug("Updating timesheet: {}", timesheetId);

        Timesheet existing = timesheetRepository.findById(timesheetId)
                .orElseThrow(() -> new RuntimeException("Timesheet not found"));

        // Verify ownership
        if (!existing.getConsultantId().equals(consultantId)) {
            throw new RuntimeException("Consultant does not own this timesheet");
        }

        // Only allow editing draft or rejected timesheets
        if (!existing.canBeEdited()) {
            throw new RuntimeException("Cannot edit timesheet in status: " + existing.getStatus());
        }

        // Update fields
        if (updatedTimesheet.getPeriodStart() != null) {
            existing.setPeriodStart(updatedTimesheet.getPeriodStart());
        }
        if (updatedTimesheet.getPeriodEnd() != null) {
            existing.setPeriodEnd(updatedTimesheet.getPeriodEnd());
        }
        if (updatedTimesheet.getTotalHours() != null) {
            existing.setTotalHours(updatedTimesheet.getTotalHours());
        }
        if (updatedTimesheet.getTotalDays() != null) {
            existing.setTotalDays(updatedTimesheet.getTotalDays());
        }
        if (updatedTimesheet.getNotes() != null) {
            existing.setNotes(updatedTimesheet.getNotes());
        }

        return timesheetRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Timesheet> getTimesheetById(UUID timesheetId) {
        log.debug("Fetching timesheet by ID: {}", timesheetId);
        return timesheetRepository.findById(timesheetId);
    }

    @Override
    public void deleteTimesheet(UUID timesheetId, UUID consultantId) {
        log.debug("Deleting timesheet: {}", timesheetId);

        Timesheet timesheet = timesheetRepository.findById(timesheetId)
                .orElseThrow(() -> new RuntimeException("Timesheet not found"));

        // Verify ownership
        if (!timesheet.getConsultantId().equals(consultantId)) {
            throw new RuntimeException("Consultant does not own this timesheet");
        }

        // Only allow deleting draft timesheets
        if (!"DRAFT".equals(timesheet.getStatus())) {
            throw new RuntimeException("Only draft timesheets can be deleted");
        }

        timesheetRepository.delete(timesheet);
    }

    // ========================================
    // WORKFLOW OPERATIONS
    // ========================================

    @Override
    public Timesheet submitTimesheet(UUID timesheetId, UUID consultantId) {
        log.debug("Submitting timesheet: {}", timesheetId);

        Timesheet timesheet = timesheetRepository.findById(timesheetId)
                .orElseThrow(() -> new RuntimeException("Timesheet not found"));

        // Verify ownership
        if (!timesheet.getConsultantId().equals(consultantId)) {
            throw new RuntimeException("Consultant does not own this timesheet");
        }

        timesheet.submit();
        return timesheetRepository.save(timesheet);
    }

    @Override
    public Timesheet approveTimesheet(UUID timesheetId, UUID clientId, String comments) {
        log.debug("Approving timesheet: {}", timesheetId);

        Timesheet timesheet = timesheetRepository.findById(timesheetId)
                .orElseThrow(() -> new RuntimeException("Timesheet not found"));

        // Verify client has access to this contract
        Contract contract = timesheet.getContract();
        if (!contract.getCompanyId().equals(clientId)) {
            throw new RuntimeException("Client does not have access to this timesheet");
        }

        timesheet.approve(clientId, null, comments);
        return timesheetRepository.save(timesheet);
    }

    @Override
    public Timesheet rejectTimesheet(UUID timesheetId, UUID clientId, String reason) {
        log.debug("Rejecting timesheet: {}", timesheetId);

        Timesheet timesheet = timesheetRepository.findById(timesheetId)
                .orElseThrow(() -> new RuntimeException("Timesheet not found"));

        // Verify client has access to this contract
        Contract contract = timesheet.getContract();
        if (!contract.getCompanyId().equals(clientId)) {
            throw new RuntimeException("Client does not have access to this timesheet");
        }

        timesheet.reject(clientId, reason);
        return timesheetRepository.save(timesheet);
    }

    // ========================================
    // SEARCH & RETRIEVAL
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public Page<Timesheet> getConsultantTimesheets(UUID consultantId, TimesheetStatus status,
                                                   LocalDate startDate, LocalDate endDate,
                                                   Pageable pageable) {
        log.debug("Fetching timesheets for consultant: {}", consultantId);

        // For now, simple implementation - you can enhance with Specifications
        if (status != null) {
            return timesheetRepository.findByConsultantIdAndStatus(
                    consultantId, status.name(), pageable);
        }
        return timesheetRepository.findByConsultantId(consultantId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Timesheet> getTimesheetsPendingApproval(UUID clientId, Pageable pageable) {
        log.debug("Fetching timesheets pending approval for client: {}", clientId);

        // Get all submitted timesheets for contracts where client is the company
        return timesheetRepository.findAll(
                (root, query, cb) -> cb.and(
                        cb.equal(root.get("status"), "SUBMITTED"),
                        cb.equal(root.get("contract").get("companyId"), clientId)
                ),
                pageable
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Timesheet> getTimesheetsForContract(UUID contractId) {
        log.debug("Fetching timesheets for contract: {}", contractId);
        return timesheetRepository.findByContractId(contractId);
    }

    // ========================================
    // STATISTICS
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public TimesheetSummary getTimesheetSummary(UUID consultantId, LocalDate startDate, LocalDate endDate) {
        log.debug("Calculating timesheet summary for consultant: {}", consultantId);

        List<Timesheet> timesheets = timesheetRepository.findTimesheetsInPeriod(startDate, endDate)
                .stream()
                .filter(t -> t.getConsultantId().equals(consultantId))
                .toList();

        BigDecimal totalHours = timesheets.stream()
                .map(Timesheet::getTotalHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDays = timesheets.stream()
                .map(Timesheet::getTotalDays)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal approvedHours = timesheets.stream()
                .filter(t -> TimesheetStatus.APPROVED.name().equals(t.getStatus()))
                .map(Timesheet::getTotalHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal pendingHours = timesheets.stream()
                .filter(t -> TimesheetStatus.SUBMITTED.name().equals(t.getStatus()))
                .map(Timesheet::getTotalHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal rejectedHours = timesheets.stream()
                .filter(t -> TimesheetStatus.REJECTED.name().equals(t.getStatus()))
                .map(Timesheet::getTotalHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new TimesheetSummary(
                consultantId,
                startDate,
                endDate,
                totalHours,
                totalDays,
                BigDecimal.ZERO, // billableHours - to calculate
                BigDecimal.ZERO, // nonBillableHours - to calculate
                approvedHours,
                pendingHours,
                rejectedHours,
                BigDecimal.ZERO, // totalAmount - to calculate
                BigDecimal.ZERO, // approvedAmount - to calculate
                BigDecimal.ZERO, // pendingAmount - to calculate
                (long) timesheets.size()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public TimesheetSummary getMonthlyTimesheetSummary(UUID consultantId, int year, int month) {
        log.debug("Calculating monthly timesheet summary for consultant: {}", consultantId);

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);

        return getTimesheetSummary(consultantId, startDate, endDate);
    }

}