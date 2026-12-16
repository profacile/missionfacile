package be.smc.education.profacile.consultingservice.rest.mapper;


import be.smc.education.profacile.consultingservice.core.dto.request.CreateTimesheetRequest;
import be.smc.education.profacile.consultingservice.core.dto.request.UpdateTimesheetRequest;
import be.smc.education.profacile.consultingservice.core.dto.response.TimesheetResponse;
import be.smc.education.profacile.consultingservice.core.entity.Timesheet;

import java.util.List;

public interface TimesheetMapper {
    Timesheet toEntity(CreateTimesheetRequest request);
    Timesheet updateEntity(Timesheet existingTimesheet, UpdateTimesheetRequest request);
    TimesheetResponse toResponse(Timesheet timesheet);
    List<TimesheetResponse> toResponseList(List<Timesheet> timesheets);
}


