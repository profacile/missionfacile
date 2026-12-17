package be.smc.education.profacile.consultingservice.core.dto.request;

import be.smc.education.profacile.consultingservice.core.entity.enums.WorkMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultantMissionFiltersRequest {

    private List<String> skills;
    private BigDecimal minDailyRate;
    private BigDecimal maxDailyRate;
    private List<WorkMode> locationTypes;
    private String city;
    private Integer minDuration;
    private Integer maxDuration;
}
