package be.smc.education.profacile.consultingservice.core.entity.enums;

import lombok.Getter;

/**
 * Work mode for missions
 */
@Getter
public enum WorkMode {
    
    REMOTE("Remote", "100% remote work"),
    ON_SITE("On-site", "100% on-site at client location"),
    HYBRID("Hybrid", "Mix of remote and on-site");
    
    private final String label;
    private final String description;
    
    WorkMode(String label, String description) {
        this.label = label;
        this.description = description;
    }

}