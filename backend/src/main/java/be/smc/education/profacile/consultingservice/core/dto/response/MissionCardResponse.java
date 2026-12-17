package be.smc.education.profacile.consultingservice.core.dto.response;

import be.smc.education.profacile.consultingservice.core.entity.enums.MissionType;
import be.smc.education.profacile.consultingservice.core.entity.enums.WorkMode;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

/**
 * Mission card for public browsing
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MissionCardResponse {

    private UUID id;
    private String reference;
    private String title;
    private String companyName;
    private String location;

    private MissionType missionType;
    private WorkMode workMode;

    private LocalDate startDate;
    private Integer durationMonths;

    private BigDecimal minRate;
    private BigDecimal maxRate;
    private String currency;

    private Set<String> topSkills;  // Top 5 required skills
    private Integer minYearsExperience;

    private Integer applicationCount;
    private Boolean isFeatured;

    private LocalDateTime publishedAt;
    private Integer daysAgo;  // Days since publication
}
