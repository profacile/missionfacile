package be.smc.education.profacile.consultingservice.core.service.client;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Client interface for Payment Service communication.
 */
public interface PaymentService {

    UUID createMissionPayment(UUID missionId, UUID companyId, UUID consultantId,
                              BigDecimal amount, String description);

    boolean processConsultantPayout(UUID consultantId, BigDecimal amount, UUID missionId);

    String getPaymentStatus(UUID paymentId);
}
