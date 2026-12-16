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
class UserInfo {
    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private String role;
    private String status;
    private boolean emailVerified;
    private boolean phoneVerified;
    private String preferredLanguage;
    private String address;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;

    public String getFullName() {
        if (firstName == null && lastName == null) {
            return "User " + id;
        }
        return (firstName != null ? firstName : "") +
                (lastName != null ? " " + lastName : "").trim();
    }

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }
}
