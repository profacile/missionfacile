package be.smc.education.profacile.consultingservice.core.entity.enums;

import lombok.Getter;

/**
 * Status of a consultant timesheet
 */
@Getter
public enum TimesheetStatus {
    
    DRAFT("Draft", "Timesheet is being drafted"),
    SUBMITTED("Submitted", "Timesheet submitted for approval"),
    APPROVED("Approved", "Timesheet approved by client"),
    REJECTED("Rejected", "Timesheet rejected"),
    PAID("Paid", "Timesheet has been paid");
    
    private final String label;
    private final String description;
    
    TimesheetStatus(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public boolean isFinal() {
        return this == APPROVED || this == PAID;
    }
    
    public boolean canBeEdited() {
        return this == DRAFT || this == REJECTED;
    }
}