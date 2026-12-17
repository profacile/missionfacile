package be.smc.education.profacile.consultingservice.core.dto.response;

import be.smc.education.profacile.consultingservice.core.entity.enums.MissionStatus;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionType;
import be.smc.education.profacile.consultingservice.core.entity.enums.RateType;
import be.smc.education.profacile.consultingservice.core.entity.enums.WorkMode;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

/**
 * Complete mission response with all details
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MissionResponse {

    private UUID id;
    private String reference;

    // Company info
    private UUID companyId;
    private String companyName;
    private Long createdBy;
    private String contactName;
    private String contactEmail;
    private String contactPhone;

    // Mission details
    private String title;
    private String description;
    private String requirements;
    private String responsibilities;
    private String deliverables;

    // Type & Mode
    private MissionType missionType;
    private WorkMode workMode;
    private MissionStatus status;

    // Location
    private String location;
    private String city;
    private String countryCode;
    private Boolean remoteAllowed;

    // Duration
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer durationMonths;
    private Boolean isExtendable;
    private Integer durationInDays;

    // Budget
    private RateType rateType;
    private BigDecimal minRate;
    private BigDecimal maxRate;
    private String currency;
    private BigDecimal totalBudget;

    // Skills
    private Set<String> requiredSkills;
    private Set<String> preferredSkills;
    private Integer minYearsExperience;

    // Statistics
    private Integer viewCount;
    private Integer applicationCount;
    private Integer shortlistCount;
    private UUID selectedConsultantId;

    // Publication
    private LocalDateTime publishedAt;
    private LocalDateTime expiresAt;
    private Integer maxApplications;
    private Boolean isFeatured;

    // Audit
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Long updatedBy;

    // Computed fields
    private Boolean canReceiveApplications;
    private Boolean isExpired;
    private Integer daysUntilStart;
    private Integer daysUntilExpiration;
}
