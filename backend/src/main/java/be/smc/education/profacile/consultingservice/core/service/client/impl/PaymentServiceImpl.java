package be.smc.education.profacile.consultingservice.core.service.client.impl;

import be.smc.education.profacile.consultingservice.core.service.client.PaymentService;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final RestTemplate restTemplate;

    @Value("${app.integration.payment-service.url:http://localhost:8084/payment-service}")
    private String paymentServiceUrl;

    @Override
    public UUID createMissionPayment(UUID missionId, UUID companyId, UUID consultantId,
                                     BigDecimal amount, String description) {
        try {
            String url = paymentServiceUrl + "/api/payments";

            PaymentRequest request = PaymentRequest.builder()
                    .payerId(companyId)
                    .recipientId(consultantId)
                    .amount(amount)
                    .currency("EUR")
                    .paymentType("MISSION_PAYMENT")
                    .description(description)
                    .missionId(missionId)
                    .build();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<PaymentRequest> entity = new HttpEntity<>(request, headers);

            PaymentResponse response = restTemplate.postForObject(url, entity, PaymentResponse.class);

            if (response != null && response.getId() != null) {
                log.info("Created payment {} for mission {}", response.getId(), missionId);
                return response.getId();
            }

            return null;
        } catch (Exception e) {
            log.error("Failed to create payment for mission: {}", missionId, e);
            return null;
        }
    }

    @Override
    public boolean processConsultantPayout(UUID consultantId, BigDecimal amount, UUID missionId) {
        try {
            String url = paymentServiceUrl + "/api/payments/payout";

            Map<String, Object> payoutRequest = new HashMap<>();
            payoutRequest.put("recipientId", consultantId);
            payoutRequest.put("amount", amount);
            payoutRequest.put("currency", "EUR");
            payoutRequest.put("missionId", missionId);
            payoutRequest.put("paymentType", "CONSULTANT_PAYOUT");

            restTemplate.postForObject(url, payoutRequest, Map.class);
            log.info("Processed payout for consultant {} amount {}", consultantId, amount);
            return true;
        } catch (Exception e) {
            log.error("Failed to process payout for consultant: {}", consultantId, e);
            return false;
        }
    }

    @Override
    public String getPaymentStatus(UUID paymentId) {
        try {
            String url = paymentServiceUrl + "/api/payments/" + paymentId + "/status";
            Map response = restTemplate.getForObject(url, Map.class);
            return response != null ? (String) response.get("status") : "UNKNOWN";
        } catch (Exception e) {
            log.error("Failed to get payment status: {}", paymentId, e);
            return "UNKNOWN";
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    private static class PaymentRequest {
        private UUID payerId;
        private UUID recipientId;
        private BigDecimal amount;
        private String currency;
        private String paymentType;
        private String description;
        private UUID missionId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    private static class PaymentResponse {
        private UUID id;
        private String status;
        private BigDecimal amount;
        private String currency;
    }
}
