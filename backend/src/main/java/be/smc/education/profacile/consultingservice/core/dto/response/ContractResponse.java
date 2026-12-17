package be.smc.education.profacile.consultingservice.core.dto.response;

import be.smc.education.profacile.consultingservice.core.entity.enums.ContractStatus;
import be.smc.education.profacile.consultingservice.core.entity.enums.RateType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractResponse {

    private UUID id;
    private String contractNumber;
    private UUID missionId;
    private UUID consultantId;
    private String consultantName;
    private UUID companyId;
    private String companyName;
    private LocalDate startDate;
    private LocalDate endDate;
    private ContractStatus status;
    private RateType rateType;
    private BigDecimal rate;
    private String currency;
    private Integer maxHoursPerWeek;
    private String terms;
    private String specialConditions;
    private LocalDateTime consultantSignedAt;
    private String consultantSignature;
    private LocalDateTime clientSignedAt;
    private String clientSignature;
    private LocalDateTime activatedAt;
    private LocalDateTime terminatedAt;
    private String terminationReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
