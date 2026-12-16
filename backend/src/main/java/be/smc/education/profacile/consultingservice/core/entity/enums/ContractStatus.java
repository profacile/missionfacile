package be.smc.education.profacile.consultingservice.core.entity.enums;

import lombok.Getter;

/**
 * Status of a consulting contract
 */
@Getter
public enum ContractStatus {
    
    DRAFT("Draft", "Contract is being drafted"),
    PENDING_SIGNATURE("Pending Signature", "Waiting for signatures"),
    ACTIVE("Active", "Contract is active"),
    ON_HOLD("On Hold", "Contract temporarily on hold"),
    COMPLETED("Completed", "Contract completed successfully"),
    TERMINATED("Terminated", "Contract terminated early"),
    EXPIRED("Expired", "Contract expired");
    
    private final String label;
    private final String description;
    
    ContractStatus(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public boolean isFinal() {
        return this == COMPLETED || this == TERMINATED || this == EXPIRED;
    }
    
    public boolean isActive() {
        return this == ACTIVE;
    }
}