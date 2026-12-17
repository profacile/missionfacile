package be.smc.education.profacile.consultingservice.core.entity.enums;

import lombok.Getter;

@Getter
public enum SeniorityLevel {
    JUNIOR("Junior", "0-2 years of experience"),
    INTERMEDIATE("Intermediate", "2-5 years of experience"),
    SENIOR("Senior", "5-10 years of experience"),
    EXPERT("Expert", "10+ years of experience"),
    LEAD("Lead", "Leadership and technical expertise");
    
    private final String label;
    private final String description;
    
    SeniorityLevel(String label, String description) {
        this.label = label;
        this.description = description;
    }

}