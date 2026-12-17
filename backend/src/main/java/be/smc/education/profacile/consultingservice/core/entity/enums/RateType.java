package be.smc.education.profacile.consultingservice.core.entity.enums;

import lombok.Getter;

/**
 * Rate type for billing
 */
@Getter
public enum RateType {
    
    HOURLY("Hourly Rate", "Billed per hour"),
    DAILY("Daily Rate (TJM)", "Billed per day"),
    FIXED_PRICE("Fixed Price", "Fixed price for entire mission");
    
    private final String label;
    private final String description;
    
    RateType(String label, String description) {
        this.label = label;
        this.description = description;
    }

}