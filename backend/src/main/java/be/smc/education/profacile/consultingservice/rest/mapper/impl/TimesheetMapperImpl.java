package be.smc.education.profacile.consultingservice.rest.mapper.impl;

import be.smc.education.profacile.consultingservice.core.dto.request.CreateTimesheetRequest;
import be.smc.education.profacile.consultingservice.core.dto.request.UpdateTimesheetRequest;
import be.smc.education.profacile.consultingservice.core.dto.response.TimesheetResponse;
import be.smc.education.profacile.consultingservice.core.entity.Timesheet;
import be.smc.education.profacile.consultingservice.rest.mapper.TimesheetMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class TimesheetMapperImpl implements TimesheetMapper {

    @Override
    public Timesheet toEntity(CreateTimesheetRequest request) {
        return Timesheet.builder()
                .periodStart(request.getPeriodStart())
                .periodEnd(request.getPeriodEnd())
                .totalHours(request.getTotalHours())
                .notes(request.getNotes())
                .build();
    }

    @Override
    public Timesheet updateEntity(Timesheet existingTimesheet, UpdateTimesheetRequest request) {
        if (request.getPeriodStart() != null) {
            existingTimesheet.setPeriodStart(request.getPeriodStart());
        }
        if (request.getPeriodEnd() != null) {
            existingTimesheet.setPeriodEnd(request.getPeriodEnd());
        }
        if (request.getTotalHours() != null) {
            existingTimesheet.setTotalHours(request.getTotalHours());
        }
        if (request.getBillableHours() != null) {
            existingTimesheet.setBillableHours(request.getBillableHours());
        }
        if (request.getNotes() != null) {
            existingTimesheet.setNotes(request.getNotes());
        }
        return existingTimesheet;
    }

    @Override
    public TimesheetResponse toResponse(Timesheet timesheet) {
        return TimesheetResponse.builder()
                .id(timesheet.getId())
                .contractId(timesheet.getContract() != null ? timesheet.getContract().getId() : null)
                .consultantId(timesheet.getConsultantId())
                .companyId(timesheet.getCompanyId())
                .periodStart(timesheet.getPeriodStart())
                .periodEnd(timesheet.getPeriodEnd())
                .status(timesheet.getStatus())
                .totalHours(timesheet.getTotalHours())
                .billableHours(timesheet.getBillableHours())
                .totalAmount(timesheet.getTotalAmount())
                .notes(timesheet.getNotes())
                .submittedAt(timesheet.getSubmittedAt())
                .approvedAt(timesheet.getApprovedAt())
                .approvedBy(timesheet.getApprovedBy())
                .rejectedAt(timesheet.getRejectedAt())
                .rejectionReason(timesheet.getRejectionReason())
                .createdAt(timesheet.getCreatedAt())
                .updatedAt(timesheet.getUpdatedAt())
                .build();
    }

    @Override
    public List<TimesheetResponse> toResponseList(List<Timesheet> timesheets) {
        return timesheets.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}
