package be.smc.education.profacile.consultingservice.core.dto.response;

import be.smc.education.profacile.consultingservice.core.entity.enums.MissionApplicationStatus;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Application card for consultant dashboard
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MissionApplicationCardResponse {

    private UUID id;
    private String reference;

    private String missionTitle;
    private String companyName;
    private String location;

    private MissionApplicationStatus status;
    private BigDecimal proposedRate;
    private String currency;

    private LocalDateTime appliedAt;
    private Integer daysAgo;

    private MissionType missionType;
    private LocalDate missionStartDate;
}
