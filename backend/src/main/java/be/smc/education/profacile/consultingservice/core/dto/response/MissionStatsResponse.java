package be.smc.education.profacile.consultingservice.core.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Mission statistics for company dashboard
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MissionStatsResponse {

    private UUID missionId;
    private String missionTitle;

    private Integer totalViews;
    private Integer totalApplications;
    private Integer pendingApplications;
    private Integer shortlistedApplications;
    private Integer rejectedApplications;

    private BigDecimal avgProposedRate;
    private BigDecimal minProposedRate;
    private BigDecimal maxProposedRate;

    private Integer daysActive;
    private Integer daysUntilExpiration;

    private LocalDateTime lastApplicationAt;
    private LocalDateTime mostRecentViewAt;
}
