package be.smc.education.profacile.consultingservice.core.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateContractRequest {

    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal rate;
    private Integer maxHoursPerWeek;
    private String terms;
    private String specialConditions;
}
