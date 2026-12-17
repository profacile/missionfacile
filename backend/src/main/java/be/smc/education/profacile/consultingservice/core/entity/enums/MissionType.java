package be.smc.education.profacile.consultingservice.core.entity.enums;

import lombok.Getter;

/**
 * Types of consulting missions
 */
@Getter
public enum MissionType {
    
    FREELANCE("Freelance", "Independent contractor mission"),
    CONTRACT("Fixed-term Contract", "Fixed-term employment contract"),
    PERMANENT("Permanent Position", "Permanent employment offer"),
    INTERNSHIP("Internship", "Internship position"),
    PROJECT_BASED("Project-based", "Specific project with deliverables");
    
    private final String label;
    private final String description;
    
    MissionType(String label, String description) {
        this.label = label;
        this.description = description;
    }

}