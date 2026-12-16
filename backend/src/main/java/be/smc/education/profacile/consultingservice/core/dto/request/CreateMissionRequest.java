// ============================================================
// MISSION REQUEST DTOs
// ============================================================

package be.smc.education.profacile.consultingservice.core.dto.request;


import be.smc.education.profacile.consultingservice.core.entity.enums.MissionType;
import be.smc.education.profacile.consultingservice.core.entity.enums.RateType;
import be.smc.education.profacile.consultingservice.core.entity.enums.WorkMode;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

/**
 * DTO for creating a new mission
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateMissionRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title cannot exceed 255 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 5000, message = "Description cannot exceed 5000 characters")
    private String description;

    @Size(max = 2000, message = "Requirements cannot exceed 2000 characters")
    private String requirements;

    @Size(max = 2000, message = "Responsibilities cannot exceed 2000 characters")
    private String responsibilities;

    @Size(max = 1000, message = "Deliverables cannot exceed 1000 characters")
    private String deliverables;

    // Mission Type & Mode
    @NotNull(message = "Mission type is required")
    private MissionType missionType;

    @NotNull(message = "Work mode is required")
    private WorkMode workMode;

    // Location
    @Size(max = 255, message = "Location cannot exceed 255 characters")
    private String location;

    @Size(max = 100, message = "City cannot exceed 100 characters")
    private String city;

    @Pattern(regexp = "^[A-Z]{2,3}$", message = "Invalid country code")
    private String countryCode;

    private Boolean remoteAllowed;

    // Duration & Dates
    @NotNull(message = "Start date is required")
    @Future(message = "Start date must be in the future")
    private LocalDate startDate;

    private LocalDate endDate;

    private Integer durationMonths;

    private Boolean isExtendable;

    // Budget & Rates
    @NotNull(message = "Rate type is required")
    private RateType rateType;

    @DecimalMin(value = "0.01", message = "Minimum rate must be positive")
    private BigDecimal minRate;

    @DecimalMin(value = "0.01", message = "Maximum rate must be positive")
    private BigDecimal maxRate;

    @Size(max = 3)
    private String currency;

    private BigDecimal totalBudget;

    // Skills
    @NotEmpty(message = "At least one required skill must be specified")
    private Set<String> requiredSkills;

    private Set<String> preferredSkills;

    @Min(value = 0, message = "Minimum years of experience cannot be negative")
    private Integer minYearsExperience;

    // Contact
    @Size(max = 255, message = "Contact name cannot exceed 255 characters")
    private String contactName;

    @Email(message = "Invalid contact email format")
    @Size(max = 255, message = "Contact email cannot exceed 255 characters")
    private String contactEmail;

    @Pattern(regexp = "^\\+?[0-9\\s\\-()]{7,20}$", message = "Invalid phone format")
    private String contactPhone;

    // Publication
    private Integer maxApplications;

    private Boolean isFeatured;
}


