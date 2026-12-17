package be.smc.education.profacile.consultingservice.core.dto.criteria;

import be.smc.education.profacile.consultingservice.core.entity.enums.MissionStatus;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionType;
import be.smc.education.profacile.consultingservice.core.entity.enums.WorkMode;
import lombok.Data;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class MissionSearchCriteria {

    private String keyword;
    private List<String> skills;
    private MissionType missionType;
    private WorkMode workMode;
    private String location;
    private String city;
    private Boolean remoteAllowed;
    private MissionStatus status;
    private UUID companyId;
    private BigDecimal minRate;
    private BigDecimal maxRate;
    private LocalDate startDateFrom;
    private LocalDate startDateTo;
    private Integer minDurationMonths;
    private Integer maxDurationMonths;
    private Integer minYearsExperience;
    private Boolean isFeatured;
}