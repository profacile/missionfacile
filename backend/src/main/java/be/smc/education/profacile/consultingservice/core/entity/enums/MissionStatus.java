package be.smc.education.profacile.consultingservice.core.entity.enums;

import lombok.Getter;

/**
 * Status of a consulting mission
 */
@Getter
public enum MissionStatus {
    
    DRAFT("Draft", "Mission is being drafted"),
    PUBLISHED("Published", "Mission is published and accepting applications"),
    IN_REVIEW("In Review", "Applications are being reviewed"),
    CONSULTANT_SELECTED("Consultant Selected", "Consultant has been selected"),
    CONTRACT_PENDING("Contract Pending", "Waiting for contract signature"),
    ACTIVE("Active", "Mission is currently active"),
    ON_HOLD("On Hold", "Mission is temporarily on hold"),
    COMPLETED("Completed", "Mission completed successfully"),
    CANCELLED("Cancelled", "Mission was cancelled"),
    EXPIRED("Expired", "Mission expired without selection");
    
    private final String label;
    private final String description;
    
    MissionStatus(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public boolean isFinal() {
        return this == COMPLETED || this == CANCELLED || this == EXPIRED;
    }
    
    public boolean isActive() {
        return this == ACTIVE;
    }
    
    public boolean canReceiveApplications() {
        return this == PUBLISHED || this == IN_REVIEW;
    }
    
    public boolean canTransitionTo(MissionStatus newStatus) {
        return switch (this) {
            case DRAFT -> newStatus == PUBLISHED || newStatus == CANCELLED;
            case PUBLISHED -> newStatus == IN_REVIEW || newStatus == EXPIRED || newStatus == CANCELLED;
            case IN_REVIEW -> newStatus == CONSULTANT_SELECTED || newStatus == PUBLISHED || newStatus == CANCELLED;
            case CONSULTANT_SELECTED -> newStatus == CONTRACT_PENDING || newStatus == CANCELLED;
            case CONTRACT_PENDING -> newStatus == ACTIVE || newStatus == CANCELLED;
            case ACTIVE -> newStatus == ON_HOLD || newStatus == COMPLETED || newStatus == CANCELLED;
            case ON_HOLD -> newStatus == ACTIVE || newStatus == CANCELLED;
            case COMPLETED, CANCELLED, EXPIRED -> false;
        };
    }
}