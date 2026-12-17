package be.smc.education.profacile.consultingservice.core.service.client.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class ConsultantInfo {
    private UUID id;
    private String firstName;
    private String lastName;
    private String email;
    private boolean verified;
    private BigDecimal rating;
    private Integer yearsOfExperience;
    private List<String> skills;
    private List<String> domains;
    private List<String> certifications;
    private String profilePictureUrl;
    private boolean available;
    private BigDecimal dailyRate;
    private LocalDate availableFrom;
}
