package be.smc.education.profacile.consultingservice.core.dto.request;


import be.smc.education.profacile.consultingservice.core.entity.enums.MissionApplicationStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

/**
 * DTO for filtering applications
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationFilterRequest {

    private Set<MissionApplicationStatus> statuses;
    private Long consultantId;
    private String consultantName;

    private BigDecimal minProposedRate;
    private BigDecimal maxProposedRate;

    private LocalDate appliedAfter;
    private LocalDate appliedBefore;

    private String sortBy;  // appliedAt, proposedRate, consultantRating
    private String sortDirection;

    @Min(value = 0)
    private Integer page;

    @Min(value = 1)
    @Max(value = 100)
    private Integer size;
}
