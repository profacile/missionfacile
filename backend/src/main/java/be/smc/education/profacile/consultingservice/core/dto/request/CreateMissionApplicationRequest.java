package be.smc.education.profacile.consultingservice.core.dto.request;

import be.smc.education.profacile.consultingservice.core.entity.enums.RateType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for consultant applying to a mission
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateMissionApplicationRequest {

    @NotBlank(message = "Cover message is required")
    @Size(max = 2000, message = "Cover message cannot exceed 2000 characters")
    private String coverMessage;

    @Size(max = 1000, message = "Motivation cannot exceed 1000 characters")
    private String motivation;

    @Size(max = 1000, message = "Relevant experience cannot exceed 1000 characters")
    private String relevantExperience;

    @NotNull(message = "Rate type is required")
    private RateType rateType;

    @NotNull(message = "Proposed rate is required")
    @DecimalMin(value = "0.01", message = "Proposed rate must be positive")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal proposedRate;

    @Size(max = 3)
    private String currency;

    private LocalDateTime availableFrom;

    private Integer noticePeriodDays;

    @Size(max = 1000, message = "CV URL cannot exceed 1000 characters")
    private String cvUrl;

    @Size(max = 1000, message = "Portfolio URL cannot exceed 1000 characters")
    private String portfolioUrl;
}
