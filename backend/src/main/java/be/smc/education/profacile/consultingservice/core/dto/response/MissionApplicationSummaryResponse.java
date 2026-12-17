package be.smc.education.profacile.consultingservice.core.dto.response;

import be.smc.education.profacile.consultingservice.core.entity.enums.MissionApplicationStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Application summary for listings
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MissionApplicationSummaryResponse {

    private UUID id;
    private String reference;

    private UUID missionId;
    private String missionTitle;
    private String companyName;

    private UUID consultantId;
    private String consultantName;
    private BigDecimal consultantRating;

    private MissionApplicationStatus status;
    private BigDecimal proposedDailyRate;
    private String currency;
    private LocalDate availableFrom;

    private LocalDateTime appliedAt;
    private LocalDateTime reviewedAt;

    private Boolean canWithdraw;
}
