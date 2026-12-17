package be.smc.education.profacile.consultingservice.core.entity.enums;

import lombok.Getter;

/**
 * Status of a mission application
 */
@Getter
public enum MissionApplicationStatus {
    
    SUBMITTED("Submitted", "Application submitted"),
    UNDER_REVIEW("Under Review", "Application is being reviewed"),
    SHORTLISTED("Shortlisted", "Application shortlisted for interview"),
    INTERVIEW_SCHEDULED("Interview Scheduled", "Interview scheduled"),
    ACCEPTED("Accepted", "Application accepted - consultant selected"),
    REJECTED("Rejected", "Application rejected"),
    WITHDRAWN("Withdrawn", "Application withdrawn by consultant"),
    EXPIRED("Expired", "Application expired");
    
    private final String label;
    private final String description;
    
    MissionApplicationStatus(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public boolean isFinal() {
        return this == ACCEPTED || this == REJECTED || this == WITHDRAWN || this == EXPIRED;
    }
    
    public boolean isPending() {
        return this == SUBMITTED || this == UNDER_REVIEW || this == SHORTLISTED || this == INTERVIEW_SCHEDULED;
    }
}