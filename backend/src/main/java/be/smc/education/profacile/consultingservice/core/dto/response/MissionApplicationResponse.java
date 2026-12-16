package be.smc.education.profacile.consultingservice.core.dto.response;

import be.smc.education.profacile.consultingservice.core.entity.enums.MissionApplicationStatus;
import be.smc.education.profacile.consultingservice.core.entity.enums.RateType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Complete application response
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MissionApplicationResponse {

    private UUID id;

    // Mission info
    private UUID missionId;
    private String missionTitle;
    private String missionReference;
    private String companyName;

    // Consultant info
    private UUID consultantId;
    private String consultantName;
    private String consultantEmail;

    // Application details
    private MissionApplicationStatus status;
    private String coverMessage;
    private String motivation;
    private String relevantExperience;

    // Rate
    private RateType rateType;
    private BigDecimal proposedRate;
    private String currency;

    // Availability
    private LocalDateTime availableFrom;
    private Integer noticePeriodDays;

    // Attachments
    private String cvUrl;
    private String portfolioUrl;

    // Review
    private UUID reviewedBy;
    private LocalDateTime reviewedAt;
    private String reviewNotes;
    private String rejectionReason;

    // Audit
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime withdrawnAt;

    // Computed
    private Boolean isPending;
    private Boolean isFinal;
    private Boolean canWithdraw;
    private Integer daysActive;
}
