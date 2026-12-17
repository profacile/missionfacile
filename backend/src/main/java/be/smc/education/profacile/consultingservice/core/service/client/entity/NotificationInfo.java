package be.smc.education.profacile.consultingservice.core.service.client.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationInfo {
    private UUID userId;
    private String type;
    private String templateId;
    private String title;
    private String message;
    private Map<String, Object> data;
    private boolean urgent;
    private String language;
}
