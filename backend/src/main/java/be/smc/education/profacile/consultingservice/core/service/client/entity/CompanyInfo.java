package be.smc.education.profacile.consultingservice.core.service.client.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class CompanyInfo {
    private UUID id;
    private String name;
    private String legalName;
    private String vatNumber;
    private String industry;
    private Integer employeeCount;
    private String contactEmail;
    private String contactPhone;
    private String city;
    private String countryCode;
    private boolean verified;
    private LocalDateTime verifiedAt;
}
