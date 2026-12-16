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
 * Lightweight mission summary for listings
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MissionSummaryResponse {

    private UUID id;
    private String reference;
    private String title;
    private String companyName;

    private MissionType missionType;
    private WorkMode workMode;
    private MissionStatus status;

    private String city;
    private String countryCode;
    private Boolean remoteAllowed;

    private LocalDate startDate;
    private Integer durationMonths;

    private RateType rateType;
    private BigDecimal minRate;
    private BigDecimal maxRate;
    private String currency;

    private Set<String> requiredSkills;
    private Integer minYearsExperience;

    private Integer applicationCount;
    private Boolean isFeatured;

    private LocalDateTime publishedAt;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;

    private Boolean canReceiveApplications;
}
