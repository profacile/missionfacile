package be.smc.education.profacile.consultingservice.core.dto.request;

import be.smc.education.profacile.consultingservice.core.entity.enums.MissionStatus;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionType;
import be.smc.education.profacile.consultingservice.core.entity.enums.WorkMode;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

/**
 * DTO for searching/filtering missions
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MissionFilterRequest {

    // Search
    private String searchTerm;  // Search in title, description

    // Filters
    private Set<MissionType> missionTypes;
    private Set<WorkMode> workModes;
    private Set<MissionStatus> statuses;

    private String city;
    private String countryCode;
    private Boolean remoteOnly;

    // Budget range
    private BigDecimal minDailyRate;
    private BigDecimal maxDailyRate;

    // Duration
    private LocalDate startDateFrom;
    private LocalDate startDateTo;
    private Integer minDurationMonths;
    private Integer maxDurationMonths;

    // Skills
    private Set<String> requiredSkills;
    private Integer minYearsExperience;

    // Company
    private String companyName;

    // Sorting
    private String sortBy;  // createdAt, startDate, dailyRate, title
    private String sortDirection;  // ASC, DESC

    // Pagination
    @Min(value = 0)
    private Integer page;

    @Min(value = 1)
    @Max(value = 100)
    private Integer size;
}
