package be.smc.education.profacile.consultingservice.core.dto.request;

import be.smc.education.profacile.consultingservice.core.entity.enums.RateType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateContractRequest {

    @NotNull(message = "Mission ID is required")
    private UUID missionId;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    private LocalDate endDate;

    @NotNull(message = "Rate type is required")
    private RateType rateType;

    @NotNull(message = "Rate is required")
    @Positive
    private BigDecimal rate;

    private String currency;
    private Integer maxHoursPerWeek;
    Map<String, Object> terms;
    private String specialConditions;
}
