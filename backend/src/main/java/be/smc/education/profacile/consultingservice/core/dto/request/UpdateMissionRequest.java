package be.smc.education.profacile.consultingservice.core.dto.request;

import be.smc.education.profacile.consultingservice.core.entity.enums.MissionType;
import be.smc.education.profacile.consultingservice.core.entity.enums.RateType;
import be.smc.education.profacile.consultingservice.core.entity.enums.WorkMode;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

/**
 * DTO for updating an existing mission
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateMissionRequest {

    @Size(max = 255, message = "Title cannot exceed 255 characters")
    private String title;

    @Size(max = 5000, message = "Description cannot exceed 5000 characters")
    private String description;

    @Size(max = 2000, message = "Requirements cannot exceed 2000 characters")
    private String requirements;

    @Size(max = 2000, message = "Responsibilities cannot exceed 2000 characters")
    private String responsibilities;

    @Size(max = 1000, message = "Deliverables cannot exceed 1000 characters")
    private String deliverables;

    private MissionType missionType;
    private WorkMode workMode;

    private String location;
    private String city;
    private String countryCode;
    private Boolean remoteAllowed;

    private LocalDate startDate;
    private LocalDate endDate;
    private Integer durationMonths;
    private Boolean isExtendable;

    private RateType rateType;
    private BigDecimal minRate;
    private BigDecimal maxRate;
    private String currency;
    private BigDecimal totalBudget;

    private Set<String> requiredSkills;
    private Set<String> preferredSkills;
    private Integer minYearsExperience;

    private String contactName;
    private String contactEmail;
    private String contactPhone;

    private Integer maxApplications;
    private Boolean isFeatured;
}
