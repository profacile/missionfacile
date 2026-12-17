package be.smc.education.profacile.consultingservice.core.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Consultant performance on applications
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsultantApplicationStatsResponse {

    private Long consultantId;
    private String consultantName;

    private Integer totalApplications;
    private Integer pendingApplications;
    private Integer shortlistedApplications;
    private Integer acceptedApplications;
    private Integer rejectedApplications;

    private BigDecimal successRate;  // Percentage
    private BigDecimal avgResponseTime;  // Hours

    private LocalDateTime firstApplicationAt;
    private LocalDateTime lastApplicationAt;
}
